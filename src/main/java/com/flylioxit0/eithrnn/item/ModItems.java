package com.flylioxit0.eithrnn.item;

import com.flylioxit0.eithrnn.Eithrnn;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.minecraft.world.item.Item;

public class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, Eithrnn.MOD_ID);

    public static final RegistryObject<Item> PHYLLON_TEAR =  ITEMS.register("phyllon_tear",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> VITAL_ESSENCE = ITEMS.register("vital_essence",
            () -> new Item(new Item.Properties()));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
