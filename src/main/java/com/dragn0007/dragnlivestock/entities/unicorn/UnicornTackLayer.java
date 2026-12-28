package com.dragn0007.dragnlivestock.entities.unicorn;

import com.dragn0007.dragnlivestock.entities.util.EquineTackLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import software.bernie.geckolib.renderer.GeoRenderer;

// Unicorn tack: everything in EquineTackLayer, plus caparisons in the decor slot and hair flowers.

@OnlyIn(Dist.CLIENT)
public class UnicornTackLayer extends EquineTackLayer<Unicorn> {
    public UnicornTackLayer(GeoRenderer<Unicorn> renderer) {
        super(renderer);
    }

    // flowers can show on a unicorn with no tack
    @Override
    protected boolean hasExtras(Unicorn unicorn) {
        return true;
    }

    @Override
    protected boolean drawsCaparisonsInDecorSlot() {
        return true;
    }

    @Override
    protected void drawExtras(PoseStack poseStack, Unicorn unicorn, MultiBufferSource bufferSource, float partialTick, int packedLight) {
        drawHairFlowers(poseStack, unicorn, bufferSource, partialTick, packedLight);
    }
}