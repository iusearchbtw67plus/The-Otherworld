package com.theotherworld.astopia.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Peaceful, saddleable flying mount native to Astōpia. */
public class GhasthEntity extends Ghast {
    private boolean saddled;

    public GhasthEntity(EntityType<? extends Ghast> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new RandomLookAroundGoal(this));
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!saddled && held.is(Items.SADDLE)) {
            if (!level().isClientSide) {
                saddled = true;
                if (!player.getAbilities().instabuild) held.shrink(1);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (saddled && getPassengers().isEmpty()) {
            if (!level().isClientSide) player.startRiding(this);
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public void tick() {
        super.tick();
        setNoGravity(true);
        if (level().isClientSide || getPassengers().isEmpty()) return;

        if (getPassengers().get(0) instanceof Player rider) {
            setYRot(rider.getYRot());
            setXRot(rider.getXRot() * 0.35F);
            Vec3 look = rider.getLookAngle();
            Vec3 movement = new Vec3(look.x, look.y, look.z).scale(0.32D);
            setDeltaMovement(movement);
            move(MoverType.SELF, getDeltaMovement());
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Saddled", saddled);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        saddled = tag.getBoolean("Saddled");
    }

    public boolean isSaddled() {
        return saddled;
    }
}
