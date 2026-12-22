package com.theotherworld.astopia.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.level.Level;

/** Hostile ruin sentinel; its burst and damage-triggered minion logic follow. */
public class GuardianGhasthEntity extends Ghast {
    public GuardianGhasthEntity(EntityType<? extends Ghast> type, Level level) {
        super(type, level);
    }
}
