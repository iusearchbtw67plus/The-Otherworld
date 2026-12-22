package com.theotherworld.astopia;

import com.theotherworld.astopia.entity.AggressiveGhasthEntity;
import com.theotherworld.astopia.entity.AstopiaEntities;
import com.theotherworld.astopia.entity.GuardianGhasthEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Combat reactions for Astōpia's ruin guardians. */
@Mod.EventBusSubscriber(modid = AstopiaMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AstopiaCombatEvents {
    private AstopiaCombatEvents() {}

    @SubscribeEvent
    public static void onGuardianHurt(LivingHurtEvent event) {
        LivingEntity victim = event.getEntity();
        if (!(victim instanceof GuardianGhasthEntity) || victim.level().isClientSide) return;
        if (victim.getRandom().nextInt(8) != 0) return;

        Entity spawned = AstopiaEntities.AGGRESSIVE_GHASTH.get().create(victim.level());
        if (spawned instanceof AggressiveGhasthEntity minion) {
            minion.moveTo(victim.getX(), victim.getY(), victim.getZ(),
                    victim.getYRot() + victim.getRandom().nextFloat() * 360.0F, 0.0F);
            minion.setTarget(event.getSource().getEntity() instanceof LivingEntity attacker
                    ? attacker : null);
            victim.level().addFreshEntity(minion);
        }
    }
}
