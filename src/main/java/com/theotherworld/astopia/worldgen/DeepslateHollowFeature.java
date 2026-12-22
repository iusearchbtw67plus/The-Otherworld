package com.theotherworld.astopia.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Builds a rounded, partially buried Deepslate cocoon on the terrain surface.
 * Its hollow core is sculk-lined and may very rarely contain one Warden.
 */
public final class DeepslateHollowFeature extends Feature<NoneFeatureConfiguration> {
    private static final BlockState DEEPSLATE = Blocks.DEEPSLATE.defaultBlockState();
    private static final BlockState COBBLED = Blocks.COBBLED_DEEPSLATE.defaultBlockState();
    private static final BlockState POLISHED = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
    private static final BlockState SCULK = Blocks.SCULK.defaultBlockState();
    private static final BlockState VEIN = Blocks.SCULK_VEIN.defaultBlockState();

    public DeepslateHollowFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        int surfaceY = findSurface(level, origin, 20);
        if (surfaceY == Integer.MIN_VALUE || surfaceY + 8 >= level.getMaxBuildHeight()) return false;

        int radiusX = 4 + random.nextInt(2);
        int radiusZ = 4 + random.nextInt(2);
        int radiusY = 4;
        // The lower part is embedded in the ground; most of the cocoon rises above it.
        BlockPos center = new BlockPos(origin.getX(), surfaceY + radiusY - 1, origin.getZ());

        // The cocoon must sit on a reasonably broad, solid patch of terrain.
        int supports = 0;
        for (int x = -3; x <= 3; x += 3) {
            for (int z = -3; z <= 3; z += 3) {
                if (level.getBlockState(new BlockPos(origin.getX() + x, surfaceY, origin.getZ() + z)).isSolid()) {
                    supports++;
                }
            }
        }
        if (supports < 6) return false;

        // Rounded shell: uneven Deepslate patches form a natural, egg-like mound.
        for (int x = -radiusX - 1; x <= radiusX + 1; x++) {
            for (int y = -radiusY - 1; y <= radiusY + 1; y++) {
                for (int z = -radiusZ - 1; z <= radiusZ + 1; z++) {
                    BlockPos target = center.offset(x, y, z);
                    if (target.getY() <= surfaceY) continue; // keep the ground as the cocoon floor

                    double d = (double) (x * x) / (radiusX * radiusX)
                            + (double) (y * y) / (radiusY * radiusY)
                            + (double) (z * z) / (radiusZ * radiusZ);
                    double wobble = (random.nextDouble() - 0.5D) * 0.14D;

                    if (d < 0.58D + wobble) {
                        level.setBlock(target, Blocks.CAVE_AIR.defaultBlockState(), 2);
                    } else if (d < 1.18D + wobble && level.isEmptyBlock(target)) {
                        level.setBlock(target, shellBlock(random), 2);
                    }
                }
            }
        }

        // A low, crooked entrance opens one side of the shell.
        int directionX = random.nextBoolean() ? 1 : -1;
        int directionZ = random.nextBoolean() ? 1 : -1;
        for (int step = 0; step < 5; step++) {
            int x = directionX * (radiusX - 1 - step / 2);
            int z = directionZ * (radiusZ - 1 - step / 2);
            int y = -1 + step / 2;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx * dx + dy * dy + dz * dz <= 2) {
                            BlockPos target = center.offset(x + dx, y + dy, z + dz);
                            if (target.getY() > surfaceY) {
                                level.setBlock(target, Blocks.CAVE_AIR.defaultBlockState(), 2);
                            }
                        }
                    }
                }
            }
        }

        // Sculk patches spread across the exposed inner floor.
        for (int i = 0; i < 28 + random.nextInt(20); i++) {
            int x = random.nextInt(radiusX * 2 - 1) - radiusX + 1;
            int z = random.nextInt(radiusZ * 2 - 1) - radiusZ + 1;
            BlockPos floor = new BlockPos(center.getX() + x, surfaceY + 1, center.getZ() + z);
            if (level.isEmptyBlock(floor) && level.getBlockState(floor.below()).isSolid()) {
                level.setBlock(floor, SCULK, 2);
            }
        }

        // A few sculk veins cling to the inner shell.
        for (int i = 0; i < 18; i++) {
            int x = random.nextInt(radiusX * 2 + 1) - radiusX;
            int y = random.nextInt(radiusY * 2 + 1) - radiusY / 2;
            int z = random.nextInt(radiusZ * 2 + 1) - radiusZ;
            BlockPos wall = center.offset(x, y, z);
            if (level.getBlockState(wall).isSolid() && level.isEmptyBlock(wall.above())
                    && random.nextBoolean()) {
                level.setBlock(wall.above(), VEIN, 2);
            }
        }

        // At most one Warden, with a very low chance per generated cocoon.
        if (random.nextInt(96) == 0) {
            Warden warden = EntityType.WARDEN.create(level.getLevel());
            if (warden != null) {
                warden.moveTo(center.getX() + 0.5D, surfaceY + 1.0D, center.getZ() + 0.5D,
                        random.nextFloat() * 360.0F, 0.0F);
                warden.setPersistenceRequired();
                level.addFreshEntity(warden);
            }
        }
        return true;
    }

    private static int findSurface(WorldGenLevel level, BlockPos origin, int depth) {
        int minY = Math.max(level.getMinBuildHeight() + 8, origin.getY() - depth);
        for (int y = origin.getY(); y >= minY; y--) {
            BlockPos pos = new BlockPos(origin.getX(), y, origin.getZ());
            if (!level.isEmptyBlock(pos) && level.getBlockState(pos).isSolid()) return y;
        }
        return Integer.MIN_VALUE;
    }

    private static BlockState shellBlock(RandomSource random) {
        int roll = random.nextInt(10);
        if (roll < 5) return DEEPSLATE;
        if (roll < 8) return COBBLED;
        return POLISHED;
    }
}
