package com.yungnickyoung.minecraft.yungsbridges.world.feature;

import java.util.stream.Stream;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;


import java.util.List;
import java.util.stream.Collectors;

/**
 * Randomly iterates a list of features, attempting to generate each one.
 * Stops upon successful generation of a feature.
 */


public class MultipleAttemptSingleRandomFeature implements Feature {
    public static final MapCodec<MultipleAttemptSingleRandomFeature> CODEC = RecordCodecBuilder.mapCodec(builder -> builder
            .group(PlacedFeature.LIST_CODEC.fieldOf("features").forGetter(feature -> feature.features))
            .apply(builder, MultipleAttemptSingleRandomFeature::new));

    public final HolderSet<PlacedFeature> features;

    public MultipleAttemptSingleRandomFeature(HolderSet<PlacedFeature> features) {
        this.features = features;
    }

    @Override
    public MapCodec<MultipleAttemptSingleRandomFeature> codec() {
        return CODEC;
    }

    @Override
    public Stream<Holder<Feature>> getSubFeatures() {
        return this.features.stream().flatMap(holder -> holder.value().getFeatures());
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator generator, RandomSource random, BlockPos origin) {
        List<PlacedFeature> placedFeatureList = this.features.stream().map(Holder::value).collect(Collectors.toList());
        int size = placedFeatureList.size();

        while (size > 0) {
            // Get random feature from placedFeatureList
            int i = random.nextInt(placedFeatureList.size());
            PlacedFeature placedFeature = placedFeatureList.get(i);

            // If it successfully generates, return true
            if (placedFeature.place(level, generator, random, origin)) return true;

            // Else, remove it from the placedFeatureList and continue
            placedFeatureList.remove(i);
            size--;
        }

        return false; // No feature generated
    }
}
