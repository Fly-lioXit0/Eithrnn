package com.flylioxit0.eithrnn.block;

import com.flylioxit0.eithrnn.Eithrnn;
import com.flylioxit0.eithrnn.block.custom.KonikosuBlock;
import com.flylioxit0.eithrnn.block.custom.EithGateBlock;
import com.flylioxit0.eithrnn.block.custom.NexusSaplingBlock;
import com.flylioxit0.eithrnn.item.ModItems;
import com.flylioxit0.eithrnn.worldgen.tree.NexusTreeGrower;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;


public class ModBlocks {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, Eithrnn.MOD_ID);

    public static final RegistryObject<Block> NEXUS_SAPLING =
            registerBlock("nexus_sapling",
                    () -> new NexusSaplingBlock(new NexusTreeGrower(),
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.PLANT)
                                    .noCollission()
                                    .randomTicks()
                                    .instabreak()
                                    .sound(SoundType.GRASS)));

    public static final RegistryObject<Block> KONIKOSU =
            registerBlock("konikosu", KonikosuBlock::new);

    public static final RegistryObject<Block> EITH_GATE =
            registerBlock("eith_gate",
                    () -> new EithGateBlock(
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.GOLD)
                                    .lightLevel(s -> 11)
                                    .noOcclusion()
                                    .noCollission()
                                    .randomTicks()
                                    .sound(SoundType.GLASS)
                                    .strength(-1.0f, 3600000.0f)));

    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block) {
        RegistryObject<T> toReturn = BLOCKS.register(name, block);
        registerBlockItem(name, toReturn);
        return toReturn;
    }

    private static <T extends Block> void registerBlockItem(String name, RegistryObject<T> block) {
        ModItems.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
