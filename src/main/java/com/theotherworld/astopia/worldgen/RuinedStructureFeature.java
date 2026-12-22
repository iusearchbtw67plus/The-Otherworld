package com.theotherworld.astopia.worldgen;

import com.mojang.serialization.Codec;
import com.theotherworld.astopia.entity.AstopiaEntities;
import com.theotherworld.astopia.entity.GuardianGhasthEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Scatters small, abandoned building attempts across suitable rock surfaces.
 * Every ruin is assembled from incomplete foundations, broken wall runs,
 * isolated pillars and occasional roof remnants rather than a complete house.
 */
public final class RuinedStructureFeature extends Feature<NoneFeatureConfiguration> {
    private static final BlockState STONE = Blocks.END_STONE_BRICKS.defaultBlockState();
    private static final BlockState CRACKED = Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
    private static final BlockState DEEPSLATE = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
    private static final BlockState SOUL = Blocks.SOUL_SOIL.defaultBlockState();
    private static final BlockState MAGMA = Blocks.MAGMA_BLOCK.defaultBlockState();

    public RuinedStructureFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        // Find a real rock surface; never leave a building floating in open air.
        int floorY = findSurface(level, origin, 24);
        if (floorY == Integer.MIN_VALUE) {
            return false;
        }

        int half = 2 + random.nextInt(3); // footprint: 5x5 to 9x9
        int height = 3 + random.nextInt(3);
        int rotation = random.nextInt(4);
        BlockPos base = new BlockPos(origin.getX(), floorY + 1, origin.getZ());

        // Broken foundation: missing sections and a few exposed floor patches.
        for (int x = -half; x <= half; x++) {
            for (int z = -half; z <= half; z++) {
                if (Math.abs(x) == half || Math.abs(z) == half || random.nextInt(5) == 0) {
                    if (random.nextFloat() < 0.76F) {
                        placeIfAir(level, base.offset(x, 0, z), randomBlock(random));
                    }
                }
            }
        }

        // Wall fragments. Openings are deliberate; some sides barely remain.
        for (int side = 0; side < 4; side++) {
            for (int step = -half + 1; step < half; step++) {
                if (random.nextFloat() < 0.27F) continue;
                if (side == rotation && Math.abs(step) <= 1) continue; // entrance gap

                int x = side == 0 ? step : side == 1 ? half : side == 2 ? -step : -half;
                int z = side == 0 ? -half : side == 1 ? step : side == 2 ? half : -step;
                int survivingHeight = 1 + random.nextInt(height);

                for (int y = 1; y <= survivingHeight; y++) {
                    // Irregular holes make the remains read as damaged masonry.
                    if (random.nextFloat() < (y == 1 ? 0.08F : 0.24F)) continue;
                    placeIfAir(level, base.offset(x, y, z), randomBlock(random));
                }
            }
        }

        // Corner remnants and freestanding broken columns.
        for (int x : new int[]{-half, half}) {
            for (int z : new int[]{-half, half}) {
                int columnHeight = 1 + random.nextInt(height + 2);
                for (int y = 1; y <= columnHeight; y++) {
                    if (random.nextFloat() < 0.12F) continue;
                    placeIfAir(level, base.offset(x, y, z), randomBlock(random));
                }
            }
        }

        // One or two disconnected lintels / roof pieces, never a full roof.
        if (random.nextBoolean()) {
            int roofY = 2 + random.nextInt(height);
            int roofSide = random.nextInt(4);
            int span = Math.max(2, half - 1);
            for (int i = -span; i <= span; i++) {
                if (random.nextFloat() < 0.38F) continue;
                int x = roofSide == 0 ? i : roofSide == 1 ? half - 1 : roofSide == 2 ? -i : -half + 1;
                int z = roofSide == 0 ? -half + 1 : roofSide == 1 ? i : roofSide == 2 ? half - 1 : -i;
                placeIfAir(level, base.offset(x, roofY, z), randomBlock(random));
            }
        }

        // A few scattered rubble blocks around the footprint.
        for (int i = 0; i < 5 + random.nextInt(8); i++) {
            int x = random.nextInt(half * 4 + 1) - half * 2;
            int z = random.nextInt(half * 4 + 1) - half * 2;
            if (Math.abs(x) <= half && Math.abs(z) <= half) continue;
            placeIfAir(level, base.offset(x, 0, z), randomBlock(random));
        }

        // Guardians are uncommon sentinels anchored to the ruins themselves.
        if (random.nextInt(3) == 0) {
            GuardianGhasthEntity guardian = AstopiaEntities.GUARDIAN_GHASTH.get().create(level.getLevel());
            if (guardian != null) {
                guardian.moveTo(base.getX() + 0.5D, base.getY() + 1.0D, base.getZ() + 0.5D,
                        random.nextFloat() * 360.0F, 0.0F);
                guardian.setPersistenceRequired();
                level.addFreshEntity(guardian);
            }
        }

        return true;
    }

    private static int findSurface(WorldGenLevel level, BlockPos origin, int depth) {
        int minY = Math.max(level.getMinBuildHeight() + 1, origin.getY() - depth);
        for (int y = origin.getY(); y >= minY; y--) {
            BlockPos floor = new BlockPos(origin.getX(), y, origin.getZ());
            if (!level.isEmptyBlock(floor) && level.getBlockState(floor).isSolid()) {
                return y;
            }
        }
        return Integer.MIN_VALUE;
    }

    private static BlockState randomBlock(RandomSource random) {
        int roll = random.nextInt(100);
        if (roll < 12) return DEEPSLATE;
        if (roll < 20) return SOUL;
        if (roll < 23) return MAGMA;
        if (roll < 58) return CRACKED;
        return STONE;
    }

    private static void placeIfAir(WorldGenLevel level, BlockPos pos, BlockState state) {
        if (pos.getY() > level.getMinBuildHeight()
                && pos.getY() < level.getMaxBuildHeight()
                && level.isEmptyBlock(pos)) {
            level.setBlock(pos, state, 2);
        }
    }
}
