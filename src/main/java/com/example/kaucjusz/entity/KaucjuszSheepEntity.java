package com.example.kaucjusz.entity;

import com.example.kaucjusz.registry.KaucjuszEntities;
import com.example.kaucjusz.registry.KaucjuszStatusEffects;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class KaucjuszSheepEntity extends SheepEntity {
    private static final int SEARCH_INTERVAL_TICKS = 100; // 5 sekund
    private static final int BREED_COOLDOWN_TICKS = 200;
    private static final int EFFECT_DURATION_TICKS = 80;
    private static final double SEARCH_RANGE = 50.0;
    private static final double EFFECT_RANGE = 8.0;
    private static final double BREED_DISTANCE = 2.25;
    private static final double FLY_SPEED = 0.34;

    private int searchTimer;
    private int breedCooldown;
    private UUID targetUuid;

    public KaucjuszSheepEntity(EntityType<? extends SheepEntity> entityType, World world) {
        super(entityType, world);
        this.searchTimer = this.random.nextInt(SEARCH_INTERVAL_TICKS);
    }

    @Override
    public void tickMovement() {
        super.tickMovement();

        if (!(this.getWorld() instanceof ServerWorld world)) {
            return;
        }

        if (this.breedCooldown > 0) {
            this.breedCooldown--;
        }

        KaucjuszSheepEntity target = getTarget(world);
        if (target != null && canUseForKaucjusz(target)) {
            flyToTarget(world, target);
            applyNearbyKaucjuszEffect(world, this.getPos());

            if (this.squaredDistanceTo(target) <= BREED_DISTANCE * BREED_DISTANCE) {
                makeCimcirimci(world, target);
            }

            return;
        }

        stopFlying();
        this.targetUuid = null;

        if (++this.searchTimer >= SEARCH_INTERVAL_TICKS) {
            this.searchTimer = 0;
            findNewTarget(world).ifPresent(found -> this.targetUuid = found.getUuid());
        }
    }

    @Override
    public DyeColor getColor() {
        // Wlasny wyglad: zawsze rozowa welna Kaucjusza, niezaleznie od danych vanilla.
        return DyeColor.PINK;
    }

    @Override
    public @Nullable SheepEntity createChild(ServerWorld world, PassiveEntity entity) {
        KaucjuszSheepEntity child = KaucjuszEntities.KAUCJUSZ_SHEEP.create(world, SpawnReason.BREEDING);
        if (child != null) {
            child.setBaby(true);
            child.setBreedingAge(-24000);
        }

        return child;
    }

    private Optional<KaucjuszSheepEntity> findNewTarget(ServerWorld world) {
        Box searchBox = this.getBoundingBox().expand(SEARCH_RANGE);
        List<KaucjuszSheepEntity> sheep = world.getEntitiesByClass(
                KaucjuszSheepEntity.class,
                searchBox,
                other -> other != this && canUseForKaucjusz(other)
        );

        return sheep.stream()
                .min(Comparator.comparingDouble(this::squaredDistanceTo));
    }

    private @Nullable KaucjuszSheepEntity getTarget(ServerWorld world) {
        if (this.targetUuid == null) {
            return null;
        }

        if (world.getEntity(this.targetUuid) instanceof KaucjuszSheepEntity sheep) {
            return sheep;
        }

        return null;
    }

    private boolean canUseForKaucjusz(KaucjuszSheepEntity sheep) {
        return sheep.isAlive()
                && !sheep.isBaby()
                && !sheep.isRemoved()
                && sheep.breedCooldown <= 0;
    }

    private void flyToTarget(ServerWorld world, KaucjuszSheepEntity target) {
        Vec3d targetPos = target.getPos().add(0.0, 0.65, 0.0);
        Vec3d direction = targetPos.subtract(this.getPos()).normalize();

        this.setNoGravity(true);
        this.setVelocity(direction.multiply(FLY_SPEED));
        this.velocityModified = true;

        // Owca obraca cialo w kierunku lotu.
        float yaw = (float) Math.toDegrees(Math.atan2(direction.z, direction.x)) - 90.0F;
        this.setYaw(yaw);
        this.setBodyYaw(yaw);
        this.setHeadYaw(yaw);

        if (world.random.nextInt(8) == 0) {
            world.spawnParticles(ParticleTypes.HEART, this.getX(), this.getY() + 1.1, this.getZ(), 1, 0.35, 0.35, 0.35, 0.02);
        }
    }

    private void makeCimcirimci(ServerWorld world, KaucjuszSheepEntity target) {
        Vec3d babyPos = this.getPos().add(target.getPos()).multiply(0.5);
        KaucjuszSheepEntity child = KaucjuszEntities.KAUCJUSZ_SHEEP.create(world, SpawnReason.BREEDING);

        if (child != null) {
            child.setBaby(true);
            child.setBreedingAge(-24000);
            child.refreshPositionAndAngles(babyPos.x, babyPos.y, babyPos.z, world.random.nextFloat() * 360.0F, 0.0F);
            world.spawnEntity(child);
        }

        this.breedCooldown = BREED_COOLDOWN_TICKS;
        target.breedCooldown = BREED_COOLDOWN_TICKS;
        this.setBreedingAge(6000);
        target.setBreedingAge(6000);
        this.targetUuid = null;
        target.targetUuid = null;

        stopFlying();
        target.stopFlying();

        world.spawnParticles(ParticleTypes.HEART, babyPos.x, babyPos.y + 1.0, babyPos.z, 16, 0.75, 0.55, 0.75, 0.05);
        world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, babyPos.x, babyPos.y + 0.8, babyPos.z, 12, 0.6, 0.35, 0.6, 0.04);
        world.playSound(null, babyPos.x, babyPos.y, babyPos.z, SoundEvents.ENTITY_SHEEP_AMBIENT, SoundCategory.NEUTRAL, 1.0F, 1.35F);

        applyNearbyKaucjuszEffect(world, babyPos);
    }

    private void applyNearbyKaucjuszEffect(ServerWorld world, Vec3d center) {
        Box box = new Box(
                center.x - EFFECT_RANGE, center.y - EFFECT_RANGE, center.z - EFFECT_RANGE,
                center.x + EFFECT_RANGE, center.y + EFFECT_RANGE, center.z + EFFECT_RANGE
        );

        List<PlayerEntity> players = world.getEntitiesByClass(
                PlayerEntity.class,
                box,
                player -> player.squaredDistanceTo(center) <= EFFECT_RANGE * EFFECT_RANGE
        );

        for (PlayerEntity player : players) {
            player.addStatusEffect(new StatusEffectInstance(KaucjuszStatusEffects.KAUCJUSZ, EFFECT_DURATION_TICKS, 0, false, true, true));
        }
    }

    private void stopFlying() {
        this.setNoGravity(false);
    }
}
