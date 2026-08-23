package com.example.kaucjusz.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.SheepEntityRenderer;
import net.minecraft.client.render.entity.state.SheepEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;

@Environment(EnvType.CLIENT)
public class KaucjuszSheepRenderer extends SheepEntityRenderer {
    public KaucjuszSheepRenderer(EntityRendererFactory.Context context) {
        super(context);
        this.shadowRadius = 0.85F;
    }

    @Override
    protected void scale(SheepEntityRenderState state, MatrixStack matrices) {
        // Troche wiekszy model daje owcy Kaucjusza osobny wyglad bez dodatkowych tekstur.
        float scale = state.isBaby ? 0.75F : 1.18F;
        matrices.scale(scale, scale, scale);
        super.scale(state, matrices);
    }
}
