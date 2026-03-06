package com.flylioxit0.eithrnn.worldgen.dimension;

import com.flylioxit0.eithrnn.Eithrnn;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Eithrnn.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ModDimensions {

    public static final ResourceKey<Level> HYLOMORI_KEY =
            ResourceKey.create(Registries.DIMENSION,
                    new ResourceLocation(Eithrnn.MOD_ID, "hylomori"));

    public static final ResourceKey<DimensionType> HYLOMORI_TYPE_KEY =
            ResourceKey.create(Registries.DIMENSION_TYPE,
                    new ResourceLocation(Eithrnn.MOD_ID, "hylomori_type"));
}