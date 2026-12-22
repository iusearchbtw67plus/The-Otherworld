package com.theotherworld.astopia.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

@Mod.EventBusSubscriber(modid = "astopia", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class AstopiaSkyEffects extends DimensionSpecialEffects {
    public AstopiaSkyEffects() {
        super(Float.NaN, false, SkyType.NORMAL, false, true);
    }

    @SubscribeEvent
    public static void register(RegisterDimensionSpecialEffectsEvent event) {
        event.register(new ResourceLocation("astopia", "astopia"), new AstopiaSkyEffects());
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 color, float sunHeight) {
        return Vec3.ZERO;
    }

    @Override
    public boolean isFoggyAt(int x, int z) {
        return false;
    }

    @Override
    public boolean renderSky(ClientLevel level, int ticks, float partialTick,
                             com.mojang.blaze3d.vertex.PoseStack poseStack, Camera camera,
                             Matrix4f projectionMatrix, boolean isFoggy, Runnable setupFog) {
        RenderSystem.disableTexture();
        RenderSystem.disableBlend();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);

        poseStack.pushPose();
        poseStack.mulPose(camera.rotation());
        Matrix4f matrix = poseStack.last().pose();

        // Two stationary suns sit low in the sky; neither is tied to the day cycle.
        drawSun(matrix, -19.0F, -17.0F, -96.0F, 7.0F, 0.96F, 0.78F, 0.48F);
        drawSun(matrix,  19.0F, -17.0F, -96.0F, 5.5F, 0.70F, 0.82F, 1.00F);

        poseStack.popPose();
        RenderSystem.depthMask(true);
        RenderSystem.enableTexture();
        return true;
    }

    private static void drawSun(Matrix4f matrix, float centerX, float centerY, float z,
                                float radius, float red, float green, float blue) {
        BufferBuilder buffer = Tesselator.getInstance().getBuilder();
        buffer.begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
        buffer.vertex(matrix, centerX, centerY, z).color(red, green, blue, 1.0F).endVertex();
        for (int i = 0; i <= 48; i++) {
            double angle = Math.PI * 2.0 * i / 48.0;
            float x = centerX + (float) Math.cos(angle) * radius;
            float y = centerY + (float) Math.sin(angle) * radius;
            buffer.vertex(matrix, x, y, z).color(red, green, blue, 1.0F).endVertex();
        }
        BufferUploader.drawWithShader(buffer.end());
    }
}
