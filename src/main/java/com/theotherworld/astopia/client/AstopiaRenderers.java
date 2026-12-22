package com.theotherworld.astopia.client;

import com.theotherworld.astopia.AstopiaMod;
import com.theotherworld.astopia.entity.AstopiaEntities;
import net.minecraft.client.renderer.entity.CreeperRenderer;
import net.minecraft.client.renderer.entity.GhastRenderer;
import net.minecraft.client.renderer.entity.VexRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Temporary vanilla-compatible renderers; custom Astōpia skins/models are next. */
@Mod.EventBusSubscriber(modid = AstopiaMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class AstopiaRenderers {
    private AstopiaRenderers() {}

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(AstopiaEntities.GHASTH.get(), GhastRenderer::new);
        event.registerEntityRenderer(AstopiaEntities.GUARDIAN_GHASTH.get(), GhastRenderer::new);
        event.registerEntityRenderer(AstopiaEntities.AGGRESSIVE_GHASTH.get(), GhastRenderer::new);
        event.registerEntityRenderer(AstopiaEntities.SKELETON_CREEPER.get(), CreeperRenderer::new);
        event.registerEntityRenderer(AstopiaEntities.LOST_SOUL.get(), VexRenderer::new);
    }
}
