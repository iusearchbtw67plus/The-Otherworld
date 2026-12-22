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
 * Adds small satellite landmasses and occasional vertical rock spires.
 *
 * This is the first procedural layer of Astopia's hybrid geography. The
 * vanilla End island density remains the large-scale foundation; this feature
 * adds secondary fragments in otherwise empty air without replacing terrain.
 */
public final class FragmentedRockFeature extends Feature<NoneFeatureConfiguration> {
    private static final BlockState ROCK = Blocks.END_STONE.defaultBlockState();

    public FragmentedRockFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        int lobes = 2 + random.nextInt(3);
        boolean placedAny = false;

        for (int lobe = 0; lobe < lobes; lobe++) {
            int centerX = origin.getX() + random.nextInt(9) - 4;
            int centerY = origin.getY() + random.nextInt(9) - 4;
            int centerZ = origin.getZ() + random.nextInt(9) - 4;
            int radiusX = 3 + random.nextInt(4);
            int radiusY = 2 + random.nextInt(3);
            int radiusZ = 3 + random.nextInt(4);

            for (int x = -radiusX; x <= radiusX; x++) {
                for (int y = -radiusY; y <= radiusY; y++) {
                    for (int z = -radiusZ; z <= radiusZ; z++) {
                        double shape = (double) (x * x) / (radiusX * radiusX)
                                + (double) (y * y) / (radiusY * radiusY)
                                + (double) (z * z) / (radiusZ * radiusZ);

                        if (shape > 1.0D + (random.nextDouble() * 0.12D)) {
                            continue;
                        }

                        BlockPos target = new BlockPos(centerX + x, centerY + y, centerZ + z);
                        if (target.getY() <= level.getMinBuildHeight()
                                || target.getY() >= level.getMaxBuildHeight()) {
                            continue;
                        }

                        if (level.isEmptyBlock(target)) {
                            level.setBlock(target, ROCK, 2);
                            placedAny = true;
                        }
                    }
                }
            }

            // A minority of fragments grow into narrow, irregular natural towers.
            if (random.nextInt(4) == 0) {
                int towerHeight = 7 + random.nextInt(17);
                int towerX = centerX;
                int towerZ = centerZ;
                int baseY = centerY + radiusY - 1;

                for (int y = 0; y < towerHeight; y++) {
                    int width = y < 3 ? 1 : (random.nextInt(5) == 0 ? 1 : 0);
                    for (int dx = -width; dx <= width; dx++) {
                        for (int dz = -width; dz <= width; dz++) {
                            BlockPos target = new BlockPos(towerX + dx, baseY + y, towerZ + dz);
                            if (target.getY() < level.getMaxBuildHeight() && level.isEmptyBlock(target)) {
                                level.setBlock(target, ROCK, 2);
                                placedAny = true;
                            }
                        }
                    }
                }
            }
        }

        return placedAny;
    }
}
