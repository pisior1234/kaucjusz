package com.example.kaucjusz.client;

import com.example.kaucjusz.registry.KaucjuszEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.EntityRenderer;

public class KaucjuszClientMod implements ClientModInitializer {
    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void onInitializeClient() {
        EntityRendererRegistry.register(KaucjuszEntities.KAUCJUSZ_SHEEP, context -> (EntityRenderer) new KaucjuszSheepRenderer(context));
    }
}
