package com.dragn0007.dragnlivestock.entities.cow;

import com.dragn0007.dragnlivestock.LivestockOverhaul;
import com.dragn0007.dragnlivestock.util.LivestockOverhaulClientConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

// Draws cow tack (rodeo harness, bell, wagon harness, saddlebags) on cows, mooblooms and mooshrooms.
@OnlyIn(Dist.CLIENT)
public class OCowTackLayer<T extends OCow & GeoEntity> extends GeoRenderLayer<T> {
    private static final String TACK = "textures/entity/cow/tack/";

    public OCowTackLayer(GeoRenderer<T> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, T animatable, BakedGeoModel bakedModel, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
        if (LivestockOverhaulClientConfig.DISABLE_TACK.get()) return;
        Player player = Minecraft.getInstance().player;
        if (animatable.distanceToSqr(player) > LivestockOverhaulClientConfig.CULL_LAYERS_DISTANCE.get()) return;

        if (animatable.isHarnessed()) draw("rodeo_harness", poseStack, animatable, bufferSource, partialTick, packedLight);
        if (animatable.isBelled()) draw("bell", poseStack, animatable, bufferSource, partialTick, packedLight);
        if (animatable.isSaddled()) draw("wagon_harness", poseStack, animatable, bufferSource, partialTick, packedLight);
        if (animatable.hasChest()) draw("saddlebags", poseStack, animatable, bufferSource, partialTick, packedLight);
    }

    private void draw(String tack, PoseStack poseStack, T animatable, MultiBufferSource bufferSource, float partialTick, int packedLight) {
        RenderType cutout = RenderType.entityCutout(new ResourceLocation(LivestockOverhaul.MODID, TACK + tack + ".png"));
        getRenderer().reRender(getDefaultBakedModel(animatable), poseStack, bufferSource, animatable, cutout,
                bufferSource.getBuffer(cutout), partialTick, packedLight, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
    }
}