package com.theotherworld.astopia;

import com.theotherworld.astopia.entity.LostSoulEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

/** Wakes nearby Lost Souls when a player kills a living creature, including with projectiles. */
@Mod.EventBusSubscriber(modid = AstopiaMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AstopiaSoulEvents {
    private AstopiaSoulEvents() {}

    @SubscribeEvent
    public static void onNearbyCreatureKilled(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide) return;

        net.minecraft.world.entity.Entity attacker = event.getSource().getEntity();
        if (attacker instanceof Projectile projectile && projectile.getOwner() != null) {
            attacker = projectile.getOwner();
        }
        if (!(attacker instanceof Player player)) return;

        List<LostSoulEntity> souls = victim.level().getEntitiesOfClass(
                LostSoulEntity.class, victim.getBoundingBox().inflate(16.0D),
                soul -> soul.isAlive() && soul.getTarget() == null);
        for (LostSoulEntity soul : souls) {
            soul.setTarget(player);
        }
        LostSoulEntity.transformDeathAwakenedGroup(player);
    }
}
