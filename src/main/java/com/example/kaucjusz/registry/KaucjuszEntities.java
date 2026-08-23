package com.example.kaucjusz.registry;

import com.example.kaucjusz.KaucjuszMod;
import com.example.kaucjusz.entity.KaucjuszSheepEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;

public final class KaucjuszEntities {
    public static final RegistryKey<EntityType<?>> KAUCJUSZ_SHEEP_KEY =
            RegistryKey.of(RegistryKeys.ENTITY_TYPE, KaucjuszMod.id("kaucjusz_sheep"));

    public static final EntityType<KaucjuszSheepEntity> KAUCJUSZ_SHEEP = Registry.register(
            Registries.ENTITY_TYPE,
            KAUCJUSZ_SHEEP_KEY,
            EntityType.Builder.create(KaucjuszSheepEntity::new, SpawnGroup.CREATURE)
                    .dimensions(0.9F, 1.3F)
                    .eyeHeight(1.235F)
                    .maxTrackingRange(10)
                    .trackingTickInterval(3)
                    .build(KAUCJUSZ_SHEEP_KEY)
    );

    private KaucjuszEntities() {
    }

    public static void register() {
        FabricDefaultAttributeRegistry.register(KAUCJUSZ_SHEEP, SheepEntity.createSheepAttributes());
    }
}
