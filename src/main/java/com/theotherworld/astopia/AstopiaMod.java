package com.theotherworld.astopia;

import com.theotherworld.astopia.worldgen.FragmentedRockFeature;
import com.theotherworld.astopia.entity.AstopiaEntities;
import com.theotherworld.astopia.item.AstopiaItems;
import com.theotherworld.astopia.worldgen.DeepslateHollowFeature;
import com.theotherworld.astopia.worldgen.RuinedStructureFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * Main entry point for Astōpia.
 *
 * The dimension and its biome are data-driven. Java is used only for the
 * custom terrain feature that adds secondary fragments and natural spires.
 */
@Mod(AstopiaMod.MOD_ID)
public final class AstopiaMod {
    public static final String MOD_ID = "astopia";

    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, MOD_ID);

    public static final RegistryObject<Feature<NoneFeatureConfiguration>> FRAGMENTED_ROCK =
            FEATURES.register("fragmented_rock",
                    () -> new FragmentedRockFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistryObject<Feature<NoneFeatureConfiguration>> DEEPSLATE_HOLLOW =
            FEATURES.register("deepslate_hollow",
                    () -> new DeepslateHollowFeature(NoneFeatureConfiguration.CODEC));

    public static final RegistryObject<Feature<NoneFeatureConfiguration>> RUINED_STRUCTURE =
            FEATURES.register("ruined_structure",
                    () -> new RuinedStructureFeature(NoneFeatureConfiguration.CODEC));

    public AstopiaMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        FEATURES.register(modEventBus);
        AstopiaEntities.register(modEventBus);
        AstopiaItems.register(modEventBus);
    }
}
