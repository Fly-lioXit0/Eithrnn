package com.flylioxit0.eithrnn.datagen;

import com.flylioxit0.eithrnn.Eithrnn;
import com.flylioxit0.eithrnn.block.ModBlocks;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.client.model.generators.ConfiguredModel;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.ForgeRegistries;

public class ModBlockStateProvider extends BlockStateProvider {

    public ModBlockStateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Eithrnn.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        crossBlock(ModBlocks.NEXUS_SAPLING.get());
        nexusPortalBlock(ModBlocks.EITH_GATE.get());
        simpleBlock(ModBlocks.KONIKOSU.get());
    }

    @SuppressWarnings("deprecation")
    private void nexusPortalBlock(Block block) {
        String name = ForgeRegistries.BLOCKS.getKey(block).getPath();
        // X axis variant
        ModelFile nsModel = models().withExistingParent(name + "_ns",
                        new ResourceLocation("block/nether_portal_ns"))
                .texture("portal", new ResourceLocation(Eithrnn.MOD_ID, "block/" + name));
        // Z axis variant
        ModelFile ewModel = models().withExistingParent(name + "_ew",
                        new ResourceLocation("block/nether_portal_ew"))
                .texture("portal", new ResourceLocation(Eithrnn.MOD_ID, "block/" + name));

        getVariantBuilder(block)
                .partialState().with(NetherPortalBlock.AXIS, net.minecraft.core.Direction.Axis.X)
                .modelForState().modelFile(nsModel).addModel()
                .partialState().with(NetherPortalBlock.AXIS, net.minecraft.core.Direction.Axis.Z)
                .modelForState().modelFile(ewModel).addModel();
    }

    @SuppressWarnings("deprecation")
    private void crossBlock(Block block) {
        String name = ForgeRegistries.BLOCKS.getKey(block).getPath();
        ModelFile model = models().cross(name,
                        new ResourceLocation(Eithrnn.MOD_ID, "block/" + name))
                .renderType("cutout");
        simpleBlock(block, model);
    }
}