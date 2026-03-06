package com.flylioxit0.eithrnn.datagen;

import com.flylioxit0.eithrnn.Eithrnn;
import com.flylioxit0.eithrnn.item.ModItems;
import com.flylioxit0.eithrnn.loot.AddItemModifier;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraftforge.common.data.GlobalLootModifierProvider;
import net.minecraftforge.common.loot.LootTableIdCondition;

public class ModGlobalLootModifiersProvider extends GlobalLootModifierProvider {

    private static final String[] VANILLA_LEAF_TABLES = {
            "minecraft:blocks/oak_leaves",
            "minecraft:blocks/birch_leaves",
            "minecraft:blocks/spruce_leaves",
            "minecraft:blocks/jungle_leaves",
            "minecraft:blocks/acacia_leaves",
            "minecraft:blocks/dark_oak_leaves",
            "minecraft:blocks/mangrove_leaves",
            "minecraft:blocks/cherry_leaves",
            "minecraft:blocks/azalea_leaves",
            "minecraft:blocks/flowering_azalea_leaves"
    };

    public ModGlobalLootModifiersProvider(PackOutput output) {
        super(output, Eithrnn.MOD_ID);
    }

    @Override
    protected void start() {
        float dropChance = 0.05f;

        for (String table : VANILLA_LEAF_TABLES) {
            String[] parts = table.split(":");
            String path = parts[1].replace("blocks/", "")
                    .replace("_leaves", "");

            add("phyllon_tear_from_" + path,
                    new AddItemModifier(
                            new LootItemCondition[]{
                                    LootTableIdCondition.builder(
                                            new ResourceLocation(parts[0], parts[1])).build(),
                                    LootItemRandomChanceCondition.randomChance(dropChance).build()
                            },
                            ModItems.PHYLLON_TEAR.get()
                    ));
        }
    }
}
