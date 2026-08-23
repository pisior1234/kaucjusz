package com.example.kaucjusz;

import com.example.kaucjusz.registry.KaucjuszEntities;
import com.example.kaucjusz.registry.KaucjuszItems;
import com.example.kaucjusz.registry.KaucjuszStatusEffects;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;

public class KaucjuszMod implements ModInitializer {
    public static final String MOD_ID = "kaucjusz";

    @Override
    public void onInitialize() {
        KaucjuszStatusEffects.register();
        KaucjuszEntities.register();
        KaucjuszItems.register();
    }

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }
}
