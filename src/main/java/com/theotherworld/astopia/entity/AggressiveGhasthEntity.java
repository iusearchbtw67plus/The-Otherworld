package com.theotherworld.astopia.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.level.Level;

/** Hostile Ghasth variant that uses the vanilla ghast fireball attack. */
public class AggressiveGhasthEntity extends Ghast {
    public AggressiveGhasthEntity(EntityType<? extends Ghast> type, Level level) {
        super(type, level);
    }
}
