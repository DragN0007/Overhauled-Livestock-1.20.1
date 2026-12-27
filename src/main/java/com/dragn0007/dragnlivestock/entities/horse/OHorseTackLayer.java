package com.dragn0007.dragnlivestock.entities.horse;

import com.dragn0007.dragnlivestock.entities.util.EquineTackLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import software.bernie.geckolib.renderer.GeoRenderer;

// Horse tack: everything in EquineTackLayer, plus caparisons in the decor slot, hair flowers and the mustang brand.
// Modders: saddles, armor, caparisons and blankets are found by item name - see EquineTackLayer.

@OnlyIn(Dist.CLIENT)
public class OHorseTackLayer extends EquineTackLayer<OHorse> {
    public OHorseTackLayer(GeoRenderer<OHorse> renderer) {
        super(renderer);
    }

    // flowers and brands can show on a horse with no tack
    @Override
    protected boolean hasExtras(OHorse horse) {
        return true;
    }

    @Override
    protected boolean drawsCaparisonsInDecorSlot() {
        return true;
    }

    @Override
    protected void drawExtras(PoseStack poseStack, OHorse horse, MultiBufferSource bufferSource, float partialTick, int packedLight) {
        // decomposing horses (variants 4, 5 and 6) show no flowers or brand
        int decomp = horse.getDecompVariant();
        if (decomp == 4 || decomp == 5 || decomp == 6) return;

        drawHairFlowers(poseStack, horse, bufferSource, partialTick, packedLight);
        if (horse.isBranded()) {
            draw(lo(HORSE + "decor/mustang_brand.png"), poseStack, horse, bufferSource, partialTick, packedLight);
        }
    }
}

