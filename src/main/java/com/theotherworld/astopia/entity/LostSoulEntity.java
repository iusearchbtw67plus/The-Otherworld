package com.theotherworld.astopia.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * Faceless flying spirit. A nearby animal crossing can awaken a group;
 * five souls awakened this way become Allays.
 */
public class LostSoulEntity extends Vex {
    private boolean awakenedByAnimals;

    public LostSoulEntity(EntityType<? extends Vex> type, Level level) {
        super(type, level);
    }

    public boolean wasAwakenedByAnimals() {
        return awakenedByAnimals;
    }

    @Override
    public void tick() {
        super.tick();
        // Lost Souls are intentionally unarmed, unlike ordinary Vexes.
        setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        if (level().isClientSide || getTarget() != null) return;

        Player player = level().getNearestPlayer(this, 10.0D);
        if (player == null) return;

        AABB area = getBoundingBox().inflate(8.0D);
        boolean animalNearby = !level().getEntitiesOfClass(Animal.class, area,
                animal -> animal.isAlive()
                        && animal.distanceToSqr(player) <= 12.0D * 12.0D).isEmpty();
        if (!animalNearby) return;

        awakenedByAnimals = true;
        setTarget(player);
        transformAnimalAwakenedGroup(player);
    }

    public static void transformAnimalAwakenedGroup(Player player) {
        List<LostSoulEntity> group = player.level().getEntitiesOfClass(
                LostSoulEntity.class, player.getBoundingBox().inflate(24.0D),
                soul -> soul.isAlive() && soul.awakenedByAnimals && soul.getTarget() == player);
        if (group.size() < 5) return;

        int count = Math.min(5, group.size());
        for (int i = 0; i < count; i++) {
            LostSoulEntity soul = group.get(i);
            var allay = EntityType.ALLAY.create(player.level());
            if (allay != null) {
                allay.moveTo(soul.getX(), soul.getY(), soul.getZ(), soul.getYRot(), soul.getXRot());
                player.level().addFreshEntity(allay);
            }
            soul.discard();
        }
    }

    public static void transformDeathAwakenedGroup(Player player) {
        List<LostSoulEntity> group = player.level().getEntitiesOfClass(
                LostSoulEntity.class, player.getBoundingBox().inflate(24.0D),
                soul -> soul.isAlive() && !soul.awakenedByAnimals && soul.getTarget() == player);
        if (group.size() < 5) return;

        int count = Math.min(5, group.size());
        for (int i = 0; i < count; i++) {
            LostSoulEntity soul = group.get(i);
            var vex = EntityType.VEX.create(player.level());
            if (vex != null) {
                vex.moveTo(soul.getX(), soul.getY(), soul.getZ(), soul.getYRot(), soul.getXRot());
                vex.setTarget(player);
                player.level().addFreshEntity(vex);
            }
            soul.discard();
        }
    }
}
