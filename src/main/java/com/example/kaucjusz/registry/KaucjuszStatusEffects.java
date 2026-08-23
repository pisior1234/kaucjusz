package com.example.kaucjusz.registry;

import com.example.kaucjusz.KaucjuszMod;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;

public final class KaucjuszStatusEffects {
    public static RegistryEntry<StatusEffect> KAUCJUSZ;

    private KaucjuszStatusEffects() {
    }

    public static void register() {
        KAUCJUSZ = Registry.registerReference(
                Registries.STATUS_EFFECT,
                KaucjuszMod.id("kaucjusz"),
                new KaucjuszStatusEffect()
        );
    }

    private static final class KaucjuszStatusEffect extends StatusEffect {
        private KaucjuszStatusEffect() {
            super(StatusEffectCategory.BENEFICIAL, 0xFF66CC);
        }
    }
}
