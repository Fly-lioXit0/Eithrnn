package com.flylioxit0.eithrnn.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class EithGateBlockEntity extends BlockEntity {

    @Nullable private Double destX;
    @Nullable private Double destY;
    @Nullable private Double destZ;
    @Nullable private String destDim;
    private int linkedNodeIndex = -1; // -1 means not yet linked

    public EithGateBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.EITH_GATE_BE.get(), pos, state);
    }

    public boolean hasDestination() {
        return destX != null && destY != null && destZ != null && destDim != null;
    }

    public boolean isLinked() {
        return linkedNodeIndex >= 0;
    }

    public int getLinkedNodeIndex() {
        return linkedNodeIndex;
    }

    public void setLinkedNodeIndex(int index) {
        this.linkedNodeIndex = index;
        setChanged();
    }

    public void setDestination(double x, double y, double z, String dim) {
        this.destX = x;
        this.destY = y;
        this.destZ = z;
        this.destDim = dim;
        setChanged();
    }

    public double getDestX() { return destX != null ? destX : 0; }
    public double getDestY() { return destY != null ? destY : 64; }
    public double getDestZ() { return destZ != null ? destZ : 0; }
    public String getDestDim() { return destDim != null ? destDim : "minecraft:overworld"; }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (hasDestination()) {
            tag.putDouble("dest_x", destX);
            tag.putDouble("dest_y", destY);
            tag.putDouble("dest_z", destZ);
            tag.putString("dest_dim", destDim);
        }
        tag.putInt("linked_node_index", linkedNodeIndex);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("dest_x")) {
            destX = tag.getDouble("dest_x");
            destY = tag.getDouble("dest_y");
            destZ = tag.getDouble("dest_z");
            destDim = tag.getString("dest_dim");
        }
        linkedNodeIndex = tag.contains("linked_node_index")
                ? tag.getInt("linked_node_index") : -1;
    }
}