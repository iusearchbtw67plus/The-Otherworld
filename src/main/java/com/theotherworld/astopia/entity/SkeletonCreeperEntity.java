package com.theotherworld.astopia.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Does not hunt or attack; it only begins its fuse when a player gets close. */
public class SkeletonCreeperEntity extends Creeper {
    public SkeletonCreeperEntity(EntityType<? extends Creeper> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        Player nearby = level().getNearestPlayer(this, 3.0D);
        setSwellDir(nearby == null ? -1 : 1);
    }
}
