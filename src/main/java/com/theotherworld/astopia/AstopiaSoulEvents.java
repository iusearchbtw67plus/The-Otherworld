package com.theotherworld.astopia;

import com.theotherworld.astopia.entity.LostSoulEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/** Wakes nearby Lost Souls when a player kills a living creature. */
@Mod.EventBusSubscriber(modid = AstopiaMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AstopiaSoulEvents {
    private AstopiaSoulEvents() {}

    @SubscribeEvent
    public static void onNearbyCreatureKilled(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide) return;
        if (!(event.getSource().getEntity() instanceof Player player)) return;

        List<LostSoulEntity> souls = victim.level().getEntitiesOfClass(
                LostSoulEntity.class, victim.getBoundingBox().inflate(16.0D),
                soul -> soul.isAlive() && soul.getTarget() == null);
        for (LostSoulEntity soul : souls) {
            soul.setTarget(player);
        }
        LostSoulEntity.transformDeathAwakenedGroup(player);
    }
}
