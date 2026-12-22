package com.theotherworld.astopia.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Vex;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Custom Astōpia creature types. Their specialized AI and client renderers
 * are implemented in the corresponding entity classes.
 */
public final class AstopiaEntities {
    public static final DeferredRegister<EntityType<?>> TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, "astopia");

    public static final RegistryObject<EntityType<GhasthEntity>> GHASTH =
            TYPES.register("ghasth", () -> EntityType.Builder
                    .of(GhasthEntity::new, MobCategory.CREATURE)
                    .sized(4.0F, 4.0F).clientTrackingRange(10).build("astopia:ghasth"));

    public static final RegistryObject<EntityType<GuardianGhasthEntity>> GUARDIAN_GHASTH =
            TYPES.register("guardian_ghasth", () -> EntityType.Builder
                    .of(GuardianGhasthEntity::new, MobCategory.MONSTER)
                    .sized(4.0F, 4.0F).clientTrackingRange(10).build("astopia:guardian_ghasth"));

    public static final RegistryObject<EntityType<AggressiveGhasthEntity>> AGGRESSIVE_GHASTH =
            TYPES.register("aggressive_ghasth", () -> EntityType.Builder
                    .of(AggressiveGhasthEntity::new, MobCategory.MONSTER)
                    .sized(4.0F, 4.0F).clientTrackingRange(10).build("astopia:aggressive_ghasth"));

    public static final RegistryObject<EntityType<SkeletonCreeperEntity>> SKELETON_CREEPER =
            TYPES.register("skeleton_creeper", () -> EntityType.Builder
                    .of(SkeletonCreeperEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.7F).clientTrackingRange(8).build("astopia:skeleton_creeper"));

    public static final RegistryObject<EntityType<LostSoulEntity>> LOST_SOUL =
            TYPES.register("lost_soul", () -> EntityType.Builder
                    .of(LostSoulEntity::new, MobCategory.MONSTER)
                    .sized(0.5F, 1.0F).clientTrackingRange(8).build("astopia:lost_soul"));

    private AstopiaEntities() {}

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        bus.addListener(AstopiaEntities::registerAttributes);
    }

    /** Register the vanilla attribute sets inherited by Astopia's custom mobs. */
    private static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(GHASTH.get(), Ghast.createAttributes().build());
        event.put(GUARDIAN_GHASTH.get(), Ghast.createAttributes().build());
        event.put(AGGRESSIVE_GHASTH.get(), Ghast.createAttributes().build());
        event.put(SKELETON_CREEPER.get(), Creeper.createAttributes().build());
        event.put(LOST_SOUL.get(), Vex.createAttributes().build());
    }
}
