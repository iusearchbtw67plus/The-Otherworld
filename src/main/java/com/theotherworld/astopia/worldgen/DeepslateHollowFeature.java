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
 * Carves compact, rounded hollows into solid rock and lines their interiors
 * with sculk. A single Warden may very rarely be present when the hollow forms.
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
        if (surfaceY == Integer.MIN_VALUE || surfaceY - 9 <= level.getMinBuildHeight()) {
            return false;
        }

        int radiusX = 4 + random.nextInt(2);
        int radiusZ = 4 + random.nextInt(2);
        int radiusY = 3 + random.nextInt(2);
        BlockPos center = new BlockPos(origin.getX(), surfaceY - radiusY - 1, origin.getZ());

        // A cave must be buried in a substantial rock mass, not floating in air.
        int solidSamples = 0;
        for (int x = -3; x <= 3; x += 3) {
            for (int y = -2; y <= 2; y += 2) {
                for (int z = -3; z <= 3; z += 3) {
                    if (!level.isEmptyBlock(center.offset(x, y, z))) solidSamples++;
                }
            }
        }
        if (solidSamples < 12) return false;

        // Rounded outer shell and hollow interior, with a slightly uneven silhouette.
        for (int x = -radiusX - 1; x <= radiusX + 1; x++) {
            for (int y = -radiusY - 1; y <= radiusY + 1; y++) {
                for (int z = -radiusZ - 1; z <= radiusZ + 1; z++) {
                    double d = (double) (x * x) / (radiusX * radiusX)
                            + (double) (y * y) / (radiusY * radiusY)
                            + (double) (z * z) / (radiusZ * radiusZ);
                    double wobble = (random.nextDouble() - 0.5D) * 0.16D;
                    BlockPos target = center.offset(x, y, z);

                    if (d < 0.78D + wobble) {
                        if (!level.isEmptyBlock(target)) level.setBlock(target, Blocks.CAVE_AIR.defaultBlockState(), 2);
                    } else if (d < 1.55D + wobble && !level.isEmptyBlock(target)) {
                        level.setBlock(target, shellBlock(random), 2);
                    }
                }
            }
        }

        // A short, irregular entrance tunnel rising toward the nearby surface.
        int entranceX = random.nextBoolean() ? 1 : -1;
        int entranceZ = random.nextBoolean() ? 1 : -1;
        for (int step = 0; step < 5; step++) {
            int x = entranceX * (radiusX - 1 + step / 2);
            int y = step - 1;
            int z = entranceZ * (radiusZ - 1 + step / 2);
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx * dx + dy * dy + dz * dz <= 2) {
                            BlockPos target = center.offset(x + dx, y + dy, z + dz);
                            if (!level.isEmptyBlock(target)) level.setBlock(target, Blocks.CAVE_AIR.defaultBlockState(), 2);
                        }
                    }
                }
            }
        }

        // Sculk grows in patches across the floor and lower walls, not as a carpet.
        for (int i = 0; i < 22 + random.nextInt(20); i++) {
            int x = random.nextInt(radiusX * 2 - 1) - radiusX + 1;
            int z = random.nextInt(radiusZ * 2 - 1) - radiusZ + 1;
            BlockPos floor = center.offset(x, -radiusY + 1, z);
            if (level.isEmptyBlock(floor) && level.getBlockState(floor.below()).isSolid()) {
                level.setBlock(floor, SCULK, 2);
            }
        }
        for (int i = 0; i < 14; i++) {
            int x = random.nextInt(radiusX * 2 + 1) - radiusX;
            int y = random.nextInt(radiusY * 2 + 1) - radiusY;
            int z = random.nextInt(radiusZ * 2 + 1) - radiusZ;
            BlockPos wall = center.offset(x, y, z);
            if (level.getBlockState(wall).isSolid() && level.isEmptyBlock(wall.above())
                    && random.nextBoolean()) {
                level.setBlock(wall.above(), VEIN, 2);
            }
        }

        // One Warden at most, with a deliberately tiny chance per generated hollow.
        if (random.nextInt(96) == 0) {
            Warden warden = EntityType.WARDEN.create(level.getLevel());
            if (warden != null) {
                warden.moveTo(center.getX() + 0.5D, center.getY() - 1.0D, center.getZ() + 0.5D,
                        random.nextFloat() * 360.0F, 0.0F);
                warden.setPersistenceRequired();
                level.addFreshEntity(warden);
            }
        }
        return true;
    }

    private static int findSurface(WorldGenLevel level, BlockPos origin, int depth) {
        int minY = Math.max(level.getMinBuildHeight() + 12, origin.getY() - depth);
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
