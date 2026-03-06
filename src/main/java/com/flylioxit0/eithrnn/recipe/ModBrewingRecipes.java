package com.flylioxit0.eithrnn.recipe;

import com.flylioxit0.eithrnn.item.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;

public class ModBrewingRecipes {

    public static void register() {
        BrewingRecipeRegistry.addRecipe(
                Ingredient.of(PotionUtils.setPotion(
                        new ItemStack(Items.POTION), Potions.REGENERATION)),
                Ingredient.of(ModItems.PHYLLON_TEAR.get()),
                new ItemStack(ModItems.VITAL_ESSENCE.get())
                );
    }
}
