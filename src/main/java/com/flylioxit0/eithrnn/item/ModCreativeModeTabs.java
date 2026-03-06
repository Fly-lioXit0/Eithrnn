package com.flylioxit0.eithrnn.item;

import com.flylioxit0.eithrnn.Eithrnn;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Items;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeModeTabs {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Eithrnn.MOD_ID);

    public static final RegistryObject<CreativeModeTab> EITHRNN_TAB =
            CREATIVE_MODE_TABS.register("eithrnn_tab",
                    () -> CreativeModeTab.builder()
                            .title(Component.translatable("creativetab.eithrnn.eithrnn_tab"))
                            .withTabsBefore(CreativeModeTabs.COMBAT)
                            .icon(() -> ModItems.ITEMS.getEntries().stream()
                                    .findFirst()
                                    .map(e -> e.get().getDefaultInstance())
                                    .orElse(Items.OAK_SAPLING.getDefaultInstance()))
                            .displayItems((parameters, output) -> {
                                ModItems.ITEMS.getEntries().forEach(item -> output.accept(item.get()));
                            })
                            .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
