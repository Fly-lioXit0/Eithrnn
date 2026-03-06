package com.flylioxit0.eithrnn.datagen;

import com.flylioxit0.eithrnn.Eithrnn;
import com.flylioxit0.eithrnn.block.ModBlocks;
import com.flylioxit0.eithrnn.item.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.model.generators.ItemModelBuilder;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.RegistryObject;

public class ModItemModelProvider extends ItemModelProvider {

    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Eithrnn.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        simpleItem(ModItems.PHYLLON_TEAR);
        simpleItem(ModItems.VITAL_ESSENCE);

        // Sapling item uses block texture with generated parent (like vanilla saplings)
        withExistingParent(ModBlocks.NEXUS_SAPLING.getId().getPath(),
                new ResourceLocation("item/generated"))
                .texture("layer0",
                        new ResourceLocation(Eithrnn.MOD_ID, "block/nexus_sapling"));

        withExistingParent(ModBlocks.KONIKOSU.getId().getPath(),
                new ResourceLocation("item/generated"))
                .texture("layer0",
                        new ResourceLocation(Eithrnn.MOD_ID, "block/konikosu"));
    }

    private ItemModelBuilder simpleItem(RegistryObject<Item> item) {
        return withExistingParent(item.getId().getPath(),
                new ResourceLocation("item/generated"))
                .texture("layer0",
                        new ResourceLocation(Eithrnn.MOD_ID, "item/" + item.getId().getPath()));
    }
}