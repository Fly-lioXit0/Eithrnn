package com.flylioxit0.eithrnn.block.custom;

import com.flylioxit0.eithrnn.worldgen.tree.NexusTreeGrower;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;

public class NexusSaplingBlock extends SaplingBlock {

    public NexusSaplingBlock(NexusTreeGrower grower, Properties properties) {
        super(grower, properties);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getMaxLocalRawBrightness(pos.above()) >= 9 && random.nextInt(7) == 0) {
            this.advanceTree(level, pos, state, random);
        }
    }
}
