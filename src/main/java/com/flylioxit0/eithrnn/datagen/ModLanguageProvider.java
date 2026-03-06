package com.flylioxit0.eithrnn.datagen;

import com.flylioxit0.eithrnn.Eithrnn;
import com.flylioxit0.eithrnn.block.ModBlocks;
import com.flylioxit0.eithrnn.item.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.LanguageProvider;

public abstract class ModLanguageProvider extends LanguageProvider {

    public ModLanguageProvider(PackOutput output, String locale) {
        super(output, Eithrnn.MOD_ID, locale);
    }

    public static class EnglishUS extends ModLanguageProvider {
        public EnglishUS(PackOutput output) {
            super(output, "en_us");
        }

        @Override
        protected void addTranslations() {
            add("creativetab.eithrnn.eithrnn_tab", "Eiþrønn");

            add(ModItems.PHYLLON_TEAR.get(), "Phyllon Tear");
            add(ModItems.VITAL_ESSENCE.get(), "Vital Essence");

            add(ModBlocks.NEXUS_SAPLING.get(), "Nexus Sapling");
            add(ModBlocks.EITH_GATE.get(), "Eiþ Gate");
            add(ModBlocks.KONIKOSU.get(), "Konikosu");
        }
    }

    public static class SpanishES extends ModLanguageProvider {
        public SpanishES(PackOutput output) {
            super(output, "es_es");
        }

        @Override
        protected void addTranslations() {
            add("creativetab.eithrnn.eithrnn_tab", "Eiþrønn");

            add(ModItems.PHYLLON_TEAR.get(), "Lágrima de Phyllon");
            add(ModItems.VITAL_ESSENCE.get(), "Esencia vital");

            add(ModBlocks.NEXUS_SAPLING.get(), "Semilla del Nexus");
            add(ModBlocks.EITH_GATE.get(), "Puerta Eiþ");
            add(ModBlocks.KONIKOSU.get(), "Konikosu");
        }
    }
}
