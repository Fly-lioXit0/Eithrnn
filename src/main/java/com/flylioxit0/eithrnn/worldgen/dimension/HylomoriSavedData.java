package com.flylioxit0.eithrnn.worldgen.dimension;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public class HylomoriSavedData extends SavedData {

    private static final String NAME = "eithrnn_hylomori_data";
    private boolean treeSpawned = false;
    private int nodeCount = 0;

    public static HylomoriSavedData load(CompoundTag tag) {
        HylomoriSavedData data = new HylomoriSavedData();
        data.treeSpawned = tag.getBoolean("tree_spawned");
        data.nodeCount = tag.getInt("node_count");
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putBoolean("tree_spawned", treeSpawned);
        tag.putInt("node_count", nodeCount);
        return tag;
    }

    public static HylomoriSavedData getOrCreate(ServerLevel overworld) {
        return overworld.getDataStorage().computeIfAbsent(
                HylomoriSavedData::load,
                HylomoriSavedData::new,
                NAME);
    }

    public boolean isTreeSpawned() { return treeSpawned; }
    public void setTreeSpawned(boolean value) { treeSpawned = value; setDirty(); }

    public int getNodeCount() { return nodeCount; }
    public void incrementNodeCount() { nodeCount++; setDirty(); }
}