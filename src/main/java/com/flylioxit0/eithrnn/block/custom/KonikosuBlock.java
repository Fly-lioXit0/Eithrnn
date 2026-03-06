package com.flylioxit0.eithrnn.block.custom;

import net.minecraft.world.level.block.SandBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public class KonikosuBlock extends SandBlock {

    public KonikosuBlock() {
        super(0x9B6DCA,
                BlockBehaviour.Properties.of()
                        .mapColor(MapColor.COLOR_PURPLE)
                        .strength(0.5f)
                        .sound(SoundType.SAND));
    }
}
