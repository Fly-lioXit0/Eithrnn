package com.flylioxit0.eithrnn.datagen;

import com.flylioxit0.eithrnn.block.ModBlocks;
import com.flylioxit0.eithrnn.item.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.common.crafting.conditions.IConditionBuilder;

import java.util.function.Consumer;

public class ModRecipeProvider extends RecipeProvider implements IConditionBuilder {

    public ModRecipeProvider(PackOutput output) {
        super(output);
    }

    @Override
    protected void buildRecipes(Consumer<FinishedRecipe> writer) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModBlocks.NEXUS_SAPLING.get())
                .pattern("HVH")
                .pattern("LSL")
                .pattern("VAV")
                .define('H', Items.HONEYCOMB)
                .define('V', ModItems.VITAL_ESSENCE.get())
                .define('L', Items.OAK_LEAVES)
                .define('S', Items.CHERRY_SAPLING)
                .define('A', Items.GOLDEN_APPLE)
                .unlockedBy("has_vital_essence", has(ModItems.VITAL_ESSENCE.get()))
                .save(writer);
    }
}
