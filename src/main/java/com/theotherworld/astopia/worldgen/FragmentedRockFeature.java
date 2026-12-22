package com.theotherworld.astopia.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Creates broad, eroded continental shelves made from overlapping rocky
 * masses. Narrow fissures and separated outer lobes preserve Astopia's
 * fragmented geography without reducing the landscape to loose boulders.
 */
public final class FragmentedRockFeature extends Feature<NoneFeatureConfiguration> {
    private static final BlockState END_ROCK = Blocks.END_STONE.defaultBlockState();
    private static final BlockState DEEP_ROCK = Blocks.DEEPSLATE.defaultBlockState();
    private static final BlockState ANCIENT_DEBRIS = Blocks.ANCIENT_DEBRIS.defaultBlockState();
    private static final BlockState SOUL_SAND = Blocks.SOUL_SAND.defaultBlockState();
    private static final BlockState SOUL_SOIL = Blocks.SOUL_SOIL.defaultBlockState();
    private static final BlockState MAGMA = Blocks.MAGMA_BLOCK.defaultBlockState();

    public FragmentedRockFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        // One broad central shelf plus attached lobes form a broken continent.
        int centerX = origin.getX() + random.nextInt(9) - 4;
        int centerZ = origin.getZ() + random.nextInt(9) - 4;
        int centerY = origin.getY() + random.nextInt(7) - 3;
        int mainRadiusX = 23 + random.nextInt(10);
        int mainRadiusZ = 23 + random.nextInt(10);
        int thickness = 9 + random.nextInt(8);
        boolean placedAny = placeShelf(level, random, centerX, centerY, centerZ,
                mainRadiusX, mainRadiusZ, thickness);

        int lobes = 2 + random.nextInt(3);
        for (int i = 0; i < lobes; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            int distance = 22 + random.nextInt(13);
            int lobeX = centerX + (int) Math.round(Math.cos(angle) * distance);
            int lobeZ = centerZ + (int) Math.round(Math.sin(angle) * distance);
            int lobeY = centerY + random.nextInt(9) - 4;
            int radiusX = 15 + random.nextInt(10);
            int radiusZ = 15 + random.nextInt(10);
            placedAny |= placeShelf(level, random, lobeX, lobeY, lobeZ,
                    radiusX, radiusZ, 7 + random.nextInt(8));
        }

        // Rare broken ridges rise from the continental shelf, not as isolated rocks.
        if (random.nextInt(3) == 0) {
            int ridgeX = centerX + random.nextInt(25) - 12;
            int ridgeZ = centerZ + random.nextInt(25) - 12;
            int ridgeLength = 9 + random.nextInt(13);
            int ridgeHeight = 8 + random.nextInt(15);
            for (int step = 0; step < ridgeLength; step++) {
                int x = ridgeX + step - ridgeLength / 2;
                int z = ridgeZ + (int) Math.round(Math.sin(step * 0.55D) * 3.0D);
                int columnHeight = ridgeHeight - Math.abs(step - ridgeLength / 2) / 2;
                for (int y = 0; y < columnHeight; y++) {
                    BlockPos target = new BlockPos(x, centerY + y, z);
                    if (target.getY() > level.getMinBuildHeight()
                            && target.getY() < level.getMaxBuildHeight()
                            && level.isEmptyBlock(target)) {
                        level.setBlock(target, chooseGeology(random, target.getY()), 2);
                        placedAny = true;
                    }
                }
            }
        }
        return placedAny;
    }

    private static boolean placeShelf(WorldGenLevel level, RandomSource random,
                                      int centerX, int centerY, int centerZ,
                                      int radiusX, int radiusZ, int thickness) {
        boolean placed = false;
        for (int x = -radiusX; x <= radiusX; x++) {
            for (int z = -radiusZ; z <= radiusZ; z++) {
                double nx = (double) x / radiusX;
                double nz = (double) z / radiusZ;
                double edgeNoise = 1.0D
                        + 0.075D * Math.sin((centerX + x) * 0.19D)
                        + 0.065D * Math.cos((centerZ + z) * 0.17D)
                        + (random.nextDouble() - 0.5D) * 0.10D;
                if (nx * nx + nz * nz > edgeNoise) continue;

                // Winding cracks split the surface into continental plates.
                double crack = Math.sin((centerX + x) * 0.105D)
                        + Math.cos((centerZ + z) * 0.12D);
                if (Math.abs(crack) < 0.055D && random.nextFloat() < 0.82F) continue;

                int topY = centerY
                        + (int) Math.round(Math.sin(x * 0.12D) * 2.0D
                        + Math.cos(z * 0.10D) * 2.0D)
                        + random.nextInt(3) - 1;
                int depth = thickness + random.nextInt(4);
                for (int y = 0; y < depth; y++) {
                    int worldY = topY - y;
                    if (worldY <= level.getMinBuildHeight() || worldY >= level.getMaxBuildHeight()) continue;
                    BlockPos target = new BlockPos(centerX + x, worldY, centerZ + z);
                    if (level.isEmptyBlock(target)) {
                        level.setBlock(target, chooseGeology(random, worldY), 2);
                        placed = true;
                    }
                }
            }
        }
        return placed;
    }

    private static BlockState chooseGeology(RandomSource random, int y) {
        int roll = random.nextInt(1000);
        if (roll < 3) return ANCIENT_DEBRIS;
        if (roll < 15) return MAGMA;
        if (roll < 55) return SOUL_SAND;
        if (roll < 100) return SOUL_SOIL;
        if (y < 96 && roll < 360) return DEEP_ROCK;
        return END_ROCK;
    }
}
