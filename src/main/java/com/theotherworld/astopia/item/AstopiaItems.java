package com.theotherworld.astopia.item;

import com.theotherworld.astopia.entity.AstopiaEntities;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Spawn eggs make the first Astōpia creatures easy to test in survival and creative. */
public final class AstopiaItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, "astopia");

    public static final RegistryObject<Item> GHASTH_SPAWN_EGG = ITEMS.register("ghasth_spawn_egg",
            () -> new ForgeSpawnEggItem(AstopiaEntities.GHASTH, 0x243C63, 0x54C9D0, new Item.Properties()));
    public static final RegistryObject<Item> GUARDIAN_GHASTH_SPAWN_EGG = ITEMS.register("guardian_ghasth_spawn_egg",
            () -> new ForgeSpawnEggItem(AstopiaEntities.GUARDIAN_GHASTH, 0x17152F, 0xA58BCE, new Item.Properties()));
    public static final RegistryObject<Item> AGGRESSIVE_GHASTH_SPAWN_EGG = ITEMS.register("aggressive_ghasth_spawn_egg",
            () -> new ForgeSpawnEggItem(AstopiaEntities.AGGRESSIVE_GHASTH, 0x3B1726, 0xF05B45, new Item.Properties()));
    public static final RegistryObject<Item> SKELETON_CREEPER_SPAWN_EGG = ITEMS.register("skeleton_creeper_spawn_egg",
            () -> new ForgeSpawnEggItem(AstopiaEntities.SKELETON_CREEPER, 0xB8B6A8, 0x383A3D, new Item.Properties()));
    public static final RegistryObject<Item> LOST_SOUL_SPAWN_EGG = ITEMS.register("lost_soul_spawn_egg",
            () -> new ForgeSpawnEggItem(AstopiaEntities.LOST_SOUL, 0x242B45, 0xB5D9E8, new Item.Properties()));

    private AstopiaItems() {}

    public static void register(net.minecraftforge.eventbus.api.IEventBus bus) {
        ITEMS.register(bus);
    }
}
