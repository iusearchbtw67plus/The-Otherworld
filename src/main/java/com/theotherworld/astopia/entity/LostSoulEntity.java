package com.theotherworld.astopia.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.level.Level;

/** Faceless flying spirit; group-trigger and transformation behavior follows. */
public class LostSoulEntity extends Vex {
    public LostSoulEntity(EntityType<? extends Vex> type, Level level) {
        super(type, level);
    }
}
