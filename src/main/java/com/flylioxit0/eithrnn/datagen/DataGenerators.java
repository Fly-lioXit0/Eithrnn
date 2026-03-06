package com.flylioxit0.eithrnn.datagen;

import com.flylioxit0.eithrnn.Eithrnn;
import com.flylioxit0.eithrnn.datagen.ModItemModelProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.concurrent.CompletableFuture;

@Mod.EventBusSubscriber(modid = Eithrnn.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class DataGenerators {

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator gen = event.getGenerator();
        PackOutput output = gen.getPackOutput();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();

        gen.addProvider(event.includeClient(),
                new ModItemModelProvider(output, existingFileHelper));
        gen.addProvider(event.includeClient(),
                new ModBlockStateProvider(output, existingFileHelper));

        gen.addProvider(event.includeServer(),
                new ModGlobalLootModifiersProvider(output));
        gen.addProvider(event.includeServer(),
                new ModRecipeProvider(output));

        gen.addProvider(event.includeClient(),
                new ModLanguageProvider.EnglishUS(output));
        gen.addProvider(event.includeClient(),
                new ModLanguageProvider.SpanishES(output));
    }
}
