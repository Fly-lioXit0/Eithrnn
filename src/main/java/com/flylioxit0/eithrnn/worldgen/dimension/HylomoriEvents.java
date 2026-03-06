package com.flylioxit0.eithrnn.worldgen.dimension;

import com.flylioxit0.eithrnn.Eithrnn;
import com.flylioxit0.eithrnn.block.ModBlocks;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

@Mod.EventBusSubscriber(modid = Eithrnn.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class HylomoriEvents {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int NODES_PER_EXPANSION = 10;
    private static final double INITIAL_BORDER_SIZE = 32.0;

    // ── Prevent block breaking inside Hylomori ────────────────────────────────
    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        LevelAccessor level = event.getLevel();
        if (level instanceof Level l && l.dimension().equals(ModDimensions.HYLOMORI_KEY)) {
            event.setCanceled(true);
            if (event.getPlayer() instanceof ServerPlayer sp) {
                sp.connection.send(new ClientboundBlockUpdatePacket(l, event.getPos()));
            }
        }
    }

    // ── Prevent block placing inside Hylomori ─────────────────────────────────
    @SubscribeEvent
    public static void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        LevelAccessor level = event.getLevel();
        if (level instanceof Level l && l.dimension().equals(ModDimensions.HYLOMORI_KEY)) {
            event.setCanceled(true);
            if (event.getEntity() instanceof ServerPlayer sp) {
                sp.connection.send(new ClientboundBlockUpdatePacket(l, event.getPos()));
            }
        }
    }

    // ── When a player logs in or changes dimension, init Hylomori if needed ───
    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        initHylomori(player.getServer().getLevel(ModDimensions.HYLOMORI_KEY),
                player.getServer().overworld());
    }

    @SubscribeEvent
    public static void onPlayerChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ServerLevel hylomori = player.getServer().getLevel(ModDimensions.HYLOMORI_KEY);
        ServerLevel overworld = player.getServer().overworld();
        if (hylomori == null) return;

        // Apply world border whenever someone enters the dimension
        HylomoriSavedData data = HylomoriSavedData.getOrCreate(overworld);
        applyWorldBorder(hylomori, data);

        // Spawn tree if not done yet
        if (!data.isTreeSpawned()) {
            spawnCentralTree(hylomori, data);
        }
    }

    private static void initHylomori(ServerLevel hylomori, ServerLevel overworld) {
        if (hylomori == null) return;
        HylomoriSavedData data = HylomoriSavedData.getOrCreate(overworld);
        applyWorldBorder(hylomori, data);
        if (!data.isTreeSpawned()) {
            // Delay by 20 ticks to ensure dimension chunks are loaded
            hylomori.getServer().tell(new net.minecraft.server.TickTask(
                    hylomori.getServer().getTickCount() + 20,
                    () -> spawnCentralTree(hylomori, data)));
        }
    }

    private static void applyWorldBorder(ServerLevel hylomori, HylomoriSavedData data) {
        double size = INITIAL_BORDER_SIZE + (data.getNodeCount() / NODES_PER_EXPANSION) * 2.0;
        WorldBorder border = hylomori.getWorldBorder();
        border.setCenter(0, 0);
        border.setSize(size);
        LOGGER.info("Eiþrønn — Hylomori world border set to {}.", size);
    }

    private static void spawnCentralTree(ServerLevel hylomori, HylomoriSavedData data) {
        try {
            // Force load the chunk at 0,0
            hylomori.setChunkForced(0, 0, true);

            int topY = hylomori.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, 0, 0);
            BlockPos treeBase = new BlockPos(0, topY, 0);

            LOGGER.info("Eiþrønn — Attempting tree spawn at 0, {}, 0", topY);

            // Place grass temporarily so the grower accepts the position
            hylomori.setBlock(treeBase.below(), Blocks.GRASS_BLOCK.defaultBlockState(), 3);

            var grower = new com.flylioxit0.eithrnn.worldgen.tree.NexusTreeGrower();
            boolean grew = grower.growTree(
                    hylomori,
                    hylomori.getChunkSource().getGenerator(),
                    treeBase,
                    Blocks.OAK_SAPLING.defaultBlockState(),
                    hylomori.random);

            // Restore konikosu
            hylomori.setBlock(treeBase.below(),
                    ModBlocks.KONIKOSU.get().defaultBlockState(), 3);

            // Unforce chunk
            hylomori.setChunkForced(0, 0, false);

            if (grew) {
                data.setTreeSpawned(true);
                LOGGER.info("Eiþrønn — Hylomori central tree spawned successfully.");
            } else {
                LOGGER.warn("Eiþrønn — Tree failed to grow. Will retry next login.");
            }
        } catch (Exception e) {
            LOGGER.error("Eiþrønn — Error spawning Hylomori tree: {}", e.getMessage());
        }
    }

    // ── Expand Hylomori world border when a Nexus Sapling is planted ──────────
    @SubscribeEvent
    public static void onSaplingPlace(BlockEvent.EntityPlaceEvent event) {
        LevelAccessor level = event.getLevel();
        if (!(level instanceof ServerLevel serverLevel)) return;
        if (!event.getPlacedBlock().is(ModBlocks.NEXUS_SAPLING.get())) return;
        if (serverLevel.dimension().equals(ModDimensions.HYLOMORI_KEY)) return;

        ServerLevel hylomori = serverLevel.getServer().getLevel(ModDimensions.HYLOMORI_KEY);
        if (hylomori == null) return;

        HylomoriSavedData data = HylomoriSavedData.getOrCreate(
                serverLevel.getServer().overworld());
        data.incrementNodeCount();

        applyWorldBorder(hylomori, data);
        LOGGER.info("Eiþrønn — Node placed. Count: {}. Border: {}",
                data.getNodeCount(),
                hylomori.getWorldBorder().getSize());
    }
}