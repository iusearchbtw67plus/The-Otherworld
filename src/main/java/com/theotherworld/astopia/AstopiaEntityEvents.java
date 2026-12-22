package com.theotherworld.astopia;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Keeps Astopia's mooshroom population to the brown variant.
 */
@Mod.EventBusSubscriber(modid = AstopiaMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AstopiaEntityEvents {
    private static final ResourceKey<Level> ASTOPIA =
            ResourceKey.create(Registries.DIMENSION, new ResourceLocation(AstopiaMod.MOD_ID, "astopia"));

    private AstopiaEntityEvents() {
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !event.getLevel().dimension().equals(ASTOPIA)) {
            return;
        }

        Entity entity = event.getEntity();
        if (entity instanceof MushroomCow mooshroom) {
            mooshroom.setVariant(MushroomCow.MushroomType.BROWN);
        }
    }
}
