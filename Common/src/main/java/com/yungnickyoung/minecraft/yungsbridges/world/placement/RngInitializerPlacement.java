package com.yungnickyoung.minecraft.yungsbridges.world.placement;

import com.mojang.serialization.MapCodec;
import com.yungnickyoung.minecraft.yungsbridges.module.PlacementModifierTypeModule;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;


import java.util.stream.Stream;

/**
 * Properly initializes this placement's Random seed (which MC doesn't do on its own)
 * to maximize variability in feature placement.
 */


public class RngInitializerPlacement implements PlacementModifier {
    private static final RngInitializerPlacement INSTANCE = new RngInitializerPlacement();
    public static final MapCodec<RngInitializerPlacement> CODEC = MapCodec.unit(() -> INSTANCE);

    public static RngInitializerPlacement randomized() {
        return INSTANCE;
    }

    private Stream<BlockPos> positions(PlacementContext placementContext, RandomSource randomSource, BlockPos blockPos) {
        long a = randomSource.nextLong() | 1L;
        long b = randomSource.nextLong() | 1L;
        randomSource.setSeed(((blockPos.getX() * a * 951873395712L + 12132586) * (blockPos.getZ() * b * 132899567841L + 9789717)) ^ 313281234);
        return Stream.of(blockPos);
    }

    @Override
    public void modify(PlacementContext placementContext, RandomSource randomSource, BlockPos blockPos, java.util.function.Consumer<BlockPos> output) {
        positions(placementContext, randomSource, blockPos).forEach(output);
    }

    @Override
    public MapCodec<? extends PlacementModifier> codec() {
        return CODEC;
    }
}
