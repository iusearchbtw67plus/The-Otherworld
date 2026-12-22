package com.theotherworld.astopia.item;

import com.theotherworld.astopia.AstopiaMod;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Adds Astōpia spawn eggs to the vanilla Spawn Eggs creative tab. */
@Mod.EventBusSubscriber(modid = AstopiaMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class AstopiaItemTabs {
    private AstopiaItemTabs() {}

    @SubscribeEvent
    public static void addSpawnEggs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() != CreativeModeTabs.SPAWN_EGGS) return;
        event.accept(AstopiaItems.GHASTH_SPAWN_EGG);
        event.accept(AstopiaItems.GUARDIAN_GHASTH_SPAWN_EGG);
        event.accept(AstopiaItems.AGGRESSIVE_GHASTH_SPAWN_EGG);
        event.accept(AstopiaItems.SKELETON_CREEPER_SPAWN_EGG);
        event.accept(AstopiaItems.LOST_SOUL_SPAWN_EGG);
    }
}
