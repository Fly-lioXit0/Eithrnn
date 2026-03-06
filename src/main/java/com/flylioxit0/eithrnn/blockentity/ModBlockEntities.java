package com.flylioxit0.eithrnn.blockentity;

import com.flylioxit0.eithrnn.Eithrnn;
import com.flylioxit0.eithrnn.block.ModBlocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Eithrnn.MOD_ID);

    public static final RegistryObject<BlockEntityType<EithGateBlockEntity>> EITH_GATE_BE =
            BLOCK_ENTITIES.register("eith_gate_be",
                    () -> BlockEntityType.Builder
                            .of(EithGateBlockEntity::new, ModBlocks.EITH_GATE.get())
                            .build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}