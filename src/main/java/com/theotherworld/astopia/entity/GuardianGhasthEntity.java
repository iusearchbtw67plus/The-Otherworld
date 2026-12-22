package com.theotherworld.astopia.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.projectile.DragonFireball;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Hostile ruin sentinel with a three-shot dragon-fireball burst. */
public class GuardianGhasthEntity extends Ghast {
    private int burstShotsRemaining;
    private long nextBurstShot;
    private long nextBurstAllowed;

    public GuardianGhasthEntity(EntityType<? extends Ghast> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new RandomLookAroundGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;

        LivingEntity target = getTarget();
        if (target == null || !target.isAlive() || distanceToSqr(target) > 32.0D * 32.0D) {
            target = level().getNearestPlayer(this, 32.0D);
            setTarget(target);
        }
        if (target == null) return;

        long now = level().getGameTime();
        if (burstShotsRemaining == 0 && now >= nextBurstAllowed) {
            burstShotsRemaining = 3;
            nextBurstShot = now;
            nextBurstAllowed = now + 300L; // 15 seconds at 20 ticks per second
        }

        if (burstShotsRemaining > 0 && now >= nextBurstShot) {
            Vec3 aim = target.getEyePosition().subtract(getEyePosition()).normalize();
            DragonFireball shot = new DragonFireball(level(), this, aim.x, aim.y, aim.z);
            shot.setPos(getX(), getY() + getBbHeight() * 0.5D, getZ());
            level().addFreshEntity(shot);
            burstShotsRemaining--;
            nextBurstShot = now + 1L; // one game tick = 50 ms
        }
    }
}
