package com.flylioxit0.eithrnn.block.custom;

import com.flylioxit0.eithrnn.Eithrnn;
import com.flylioxit0.eithrnn.block.ModBlocks;
import com.flylioxit0.eithrnn.blockentity.EithGateBlockEntity;
import com.flylioxit0.eithrnn.worldgen.dimension.HylomoriSavedData;
import com.flylioxit0.eithrnn.worldgen.dimension.ModDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Set;

public class EithGateBlock extends Block implements EntityBlock {

    private static final int TELEPORT_DELAY = 20;
    private static final String PORTAL_TICKS_KEY = "eithrnn_portal_ticks";
    private static final String PORTAL_ACTIVE_KEY = "eithrnn_portal_active";

    // Hylomori: bedrock(Y=0) + 5 konikosu(Y=1-5) → surface at Y=6
    // Frame logs go at Y=5 (inside konikosu, replacing top layer), gates at Y=6,7,8
    private static final int HYLOMORI_SURFACE_Y = 6;

    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;

    private static final VoxelShape SHAPE_X = Block.box(0, 0, 6, 16, 16, 10);
    private static final VoxelShape SHAPE_Z = Block.box(6, 0, 0, 10, 16, 16);

    public EithGateBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(AXIS, Direction.Axis.Z));
    }

    // ── BlockEntity ───────────────────────────────────────────────────────────

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EithGateBlockEntity(pos, state);
    }

    // ── Block shape / rendering ───────────────────────────────────────────────

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return state.getValue(AXIS) == Direction.Axis.X ? SHAPE_X : SHAPE_Z;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return Shapes.empty();
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    public float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0f;
    }

    // ── Blockstate ────────────────────────────────────────────────────────────

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(AXIS, ctx.getHorizontalDirection().getAxis());
    }

    // ── Portal logic ──────────────────────────────────────────────────────────

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!(entity instanceof ServerPlayer player)) return;
        if (!(level instanceof ServerLevel serverLevel)) return;

        // Only count ticks while actively inside — reset handled in tick()
        player.getPersistentData().putBoolean(PORTAL_ACTIVE_KEY, true);

        // Don't start counting if player just teleported (cooldown flag)
        if (player.getPersistentData().getBoolean("eithrnn_just_teleported")) return;

        boolean inHylomori = level.dimension().equals(ModDimensions.HYLOMORI_KEY);

        int ticks = player.getPersistentData().getInt(PORTAL_TICKS_KEY);
        ticks++;
        player.getPersistentData().putInt(PORTAL_TICKS_KEY, ticks);

        if (ticks % 10 == 0) {
            level.playSound(null, pos, SoundEvents.PORTAL_AMBIENT,
                    SoundSource.BLOCKS, 0.5f, 1.5f);
        }

        spawnContactParticles(serverLevel, pos);

        if (ticks >= TELEPORT_DELAY) {
            player.getPersistentData().putInt(PORTAL_TICKS_KEY, 0);
            // Set teleport flag — cleared only when player leaves portal area
            player.getPersistentData().putBoolean("eithrnn_just_teleported", true);
            if (inHylomori) {
                triggerReturnTeleport(player, serverLevel, pos);
            } else {
                triggerEnterTeleport(player, serverLevel, pos, state);
            }
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.players().forEach(player -> {
            boolean active = player.getPersistentData().getBoolean(PORTAL_ACTIVE_KEY);
            if (!active) {
                // Player left the portal — reset everything
                player.getPersistentData().putInt(PORTAL_TICKS_KEY, 0);
                player.getPersistentData().putBoolean("eithrnn_just_teleported", false);
            }
            // Reset active flag — will be set again next tick if still inside
            player.getPersistentData().putBoolean(PORTAL_ACTIVE_KEY, false);
        });
    }

    // ── Enter Hylomori ────────────────────────────────────────────────────────

    private void triggerEnterTeleport(ServerPlayer player, ServerLevel serverLevel,
                                      BlockPos pos, BlockState state) {
        serverLevel.playSound(null, pos, SoundEvents.PORTAL_TRAVEL,
                SoundSource.BLOCKS, 1.0f, 1.0f);

        ServerLevel hylomori = serverLevel.getServer().getLevel(ModDimensions.HYLOMORI_KEY);
        if (hylomori == null) return;

        Direction.Axis entryAxis = state.getValue(AXIS);
        String entryDim = serverLevel.dimension().location().toString();
        double entryX = pos.getX() + 0.5;
        double entryY = pos.getY();
        double entryZ = pos.getZ() + 0.5;

        HylomoriSavedData data = HylomoriSavedData.getOrCreate(serverLevel.getServer().overworld());

        // Find all connected gate blocks in this portal structure
        List<BlockPos> connectedGates = findConnectedGates(serverLevel, pos);

        // Check if ANY connected gate is already linked
        int nodeIndex = -1;
        EithGateBlockEntity linkedBE = null;
        for (BlockPos gp : connectedGates) {
            if (serverLevel.getBlockEntity(gp) instanceof EithGateBlockEntity be && be.isLinked()) {
                nodeIndex = be.getLinkedNodeIndex();
                linkedBE = be;
                break;
            }
        }

        if (nodeIndex >= 0) {
            Eithrnn.LOGGER.info("Eiþrønn — Reusing node {} for portal at {}", nodeIndex, pos);
        } else {
            // New portal — create new node
            data.incrementNodeCount();
            nodeIndex = data.getNodeCount();
            Eithrnn.LOGGER.info("Eiþrønn — Creating node {} for portal at {}", nodeIndex, pos);

            int spawnX = getNodeX(nodeIndex);
            int spawnZ = getNodeZ(nodeIndex);
            int chunkX = spawnX >> 4;
            int chunkZ = spawnZ >> 4;
            hylomori.setChunkForced(chunkX, chunkZ, true);

            int surfaceY = getSafeY(hylomori, spawnX, spawnZ);
            BlockPos base = new BlockPos(spawnX, surfaceY - 1, spawnZ);
            buildFrame(hylomori, base, entryAxis);

            // Set destination on all Hylomori gate BlockEntities
            List<BlockPos> hylomoriGates = findConnectedGates(hylomori,
                    base.above(1));
            for (BlockPos gp : hylomoriGates) {
                if (hylomori.getBlockEntity(gp) instanceof EithGateBlockEntity hbe) {
                    hbe.setDestination(entryX, entryY, entryZ, entryDim);
                }
            }

            hylomori.setChunkForced(chunkX, chunkZ, false);

            // Link ALL connected origin gates to this node
            for (BlockPos gp : connectedGates) {
                if (serverLevel.getBlockEntity(gp) instanceof EithGateBlockEntity be) {
                    be.setLinkedNodeIndex(nodeIndex);
                }
            }
        }

        int spawnX = getNodeX(nodeIndex);
        int spawnZ = getNodeZ(nodeIndex);
        int surfaceY = getSafeY(hylomori, spawnX, spawnZ);

        double teleportX = spawnX + 0.5;
        double teleportZ = entryAxis == Direction.Axis.X ? spawnZ + 0.5 : spawnZ - 0.5;

        player.teleportTo(hylomori, teleportX, surfaceY, teleportZ,
                player.getYRot(), player.getXRot());
    }

    // ── Return from Hylomori ──────────────────────────────────────────────────

    private void triggerReturnTeleport(ServerPlayer player, ServerLevel hylomori, BlockPos pos) {
        // Find destination from any connected gate
        EithGateBlockEntity gate = null;
        List<BlockPos> connected = findConnectedGates(hylomori, pos);
        for (BlockPos gp : connected) {
            if (hylomori.getBlockEntity(gp) instanceof EithGateBlockEntity g && g.hasDestination()) {
                gate = g;
                break;
            }
        }

        if (gate == null) {
            Eithrnn.LOGGER.warn("Eiþrønn — No linked gate found near {}", pos);
            return;
        }

        Eithrnn.LOGGER.info("Eiþrønn — Returning to {} at {},{},{}",
                gate.getDestDim(), gate.getDestX(), gate.getDestY(), gate.getDestZ());

        hylomori.playSound(null, pos, SoundEvents.PORTAL_TRAVEL,
                SoundSource.BLOCKS, 1.0f, 1.0f);

        @SuppressWarnings("deprecation")
        ResourceLocation dimLoc = new ResourceLocation(gate.getDestDim());
        ResourceKey<Level> destKey = ResourceKey.create(Registries.DIMENSION, dimLoc);
        ServerLevel destLevel = hylomori.getServer().getLevel(destKey);
        if (destLevel == null) {
            Eithrnn.LOGGER.error("Eiþrønn — Destination level {} not found!", gate.getDestDim());
            return;
        }

        player.teleportTo(destLevel,
                gate.getDestX(), gate.getDestY(), gate.getDestZ(),
                player.getYRot(), player.getXRot());
    }

    // ── Connected gate flood-fill (BFS) ───────────────────────────────────────

    private List<BlockPos> findConnectedGates(Level level, BlockPos start) {
        List<BlockPos> result = new ArrayList<>();
        Set<BlockPos> visited = new HashSet<>();
        Queue<BlockPos> queue = new LinkedList<>();
        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            BlockPos current = queue.poll();
            if (level.getBlockState(current).is(ModBlocks.EITH_GATE.get())) {
                result.add(current);
                // Check all 6 directions for more connected gate blocks
                for (Direction dir : Direction.values()) {
                    BlockPos neighbor = current.relative(dir);
                    if (!visited.contains(neighbor)
                            && level.getBlockState(neighbor).is(ModBlocks.EITH_GATE.get())) {
                        visited.add(neighbor);
                        queue.add(neighbor);
                    }
                }
            }
        }
        return result;
    }

    // ── Frame builder ─────────────────────────────────────────────────────────
    // base = surfaceY-1 (one below surface), so logs replace top konikosu layer
    // gates spawn at surfaceY, surfaceY+1, surfaceY+2 → player walks in at surfaceY

    private void buildFrame(ServerLevel level, BlockPos base, Direction.Axis axis) {
        if (axis == Direction.Axis.X) {
            // Base logs (below surface, replacing konikosu)
            level.setBlock(base, Blocks.OAK_LOG.defaultBlockState(), 3);
            level.setBlock(base.east(), Blocks.OAK_LOG.defaultBlockState(), 3);
            // Side pillars
            level.setBlock(base.above(), Blocks.OBSIDIAN.defaultBlockState(), 3);
            level.setBlock(base.above(2), Blocks.OBSIDIAN.defaultBlockState(), 3);
            level.setBlock(base.above(3), Blocks.OBSIDIAN.defaultBlockState(), 3);
            level.setBlock(base.east().above(), Blocks.OBSIDIAN.defaultBlockState(), 3);
            level.setBlock(base.east().above(2), Blocks.OBSIDIAN.defaultBlockState(), 3);
            level.setBlock(base.east().above(3), Blocks.OBSIDIAN.defaultBlockState(), 3);
            // Top bar
            level.setBlock(base.above(4), Blocks.OBSIDIAN.defaultBlockState(), 3);
            level.setBlock(base.east().above(4), Blocks.OBSIDIAN.defaultBlockState(), 3);
        } else {
            level.setBlock(base, Blocks.OAK_LOG.defaultBlockState(), 3);
            level.setBlock(base.north(), Blocks.OAK_LOG.defaultBlockState(), 3);
            level.setBlock(base.above(), Blocks.OBSIDIAN.defaultBlockState(), 3);
            level.setBlock(base.above(2), Blocks.OBSIDIAN.defaultBlockState(), 3);
            level.setBlock(base.above(3), Blocks.OBSIDIAN.defaultBlockState(), 3);
            level.setBlock(base.north().above(), Blocks.OBSIDIAN.defaultBlockState(), 3);
            level.setBlock(base.north().above(2), Blocks.OBSIDIAN.defaultBlockState(), 3);
            level.setBlock(base.north().above(3), Blocks.OBSIDIAN.defaultBlockState(), 3);
            level.setBlock(base.above(4), Blocks.OBSIDIAN.defaultBlockState(), 3);
            level.setBlock(base.north().above(4), Blocks.OBSIDIAN.defaultBlockState(), 3);
        }

        // Gate blocks: start at base.above(1) = surfaceY
        BlockState gateState = ModBlocks.EITH_GATE.get()
                .defaultBlockState().setValue(AXIS, axis);
        level.setBlock(base.above(1), gateState, 3);
        level.setBlock(base.above(2), gateState, 3);
        level.setBlock(base.above(3), gateState, 3);
    }

    // ── Safe Y ────────────────────────────────────────────────────────────────

    private static int getSafeY(ServerLevel hylomori, int x, int z) {
        BlockPos.MutableBlockPos check = new BlockPos.MutableBlockPos(x, HYLOMORI_SURFACE_Y, z);
        for (int i = 0; i < 16; i++) {
            if (hylomori.getBlockState(check).isAir()) {
                return check.getY();
            }
            check.move(Direction.UP);
        }
        return HYLOMORI_SURFACE_Y;
    }

    // ── Spiral node positions ─────────────────────────────────────────────────

    private static int getNodeX(int index) {
        int ring = (int) Math.ceil((Math.sqrt(index + 1) - 1) / 2);
        int offset = index - (2 * ring - 1) * (2 * ring - 1);
        int side = offset / (2 * ring);
        int p = offset % (2 * ring);
        if (side == 0) return (-ring + p) * 20;
        if (side == 1) return ring * 20;
        if (side == 2) return (ring - p) * 20;
        return -ring * 20;
    }

    private static int getNodeZ(int index) {
        int ring = (int) Math.ceil((Math.sqrt(index + 1) - 1) / 2);
        int offset = index - (2 * ring - 1) * (2 * ring - 1);
        int side = offset / (2 * ring);
        int p = offset % (2 * ring);
        if (side == 0) return -ring * 20;
        if (side == 1) return (-ring + p) * 20;
        if (side == 2) return ring * 20;
        return (ring - p) * 20;
    }

    // ── Particles & sounds ────────────────────────────────────────────────────

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        double x = pos.getX();
        double y = pos.getY();
        double z = pos.getZ();

        for (int i = 0; i < 4; i++) {
            double px = x + random.nextDouble();
            double py = y + random.nextDouble();
            double pz = z + random.nextDouble();
            if (random.nextBoolean()) {
                level.addParticle(ParticleTypes.PORTAL, px, py, pz,
                        0, 0.1 + random.nextDouble() * 0.2, 0);
            } else {
                level.addParticle(ParticleTypes.FLAME, px, py, pz,
                        0, 0.05 + random.nextDouble() * 0.1, 0);
            }
        }

        if (random.nextInt(100) == 0) {
            level.playLocalSound(x + 0.5, y + 0.5, z + 0.5,
                    SoundEvents.PORTAL_AMBIENT, SoundSource.BLOCKS,
                    0.5f, random.nextFloat() * 0.4f + 0.8f, false);
        }
    }

    private void spawnContactParticles(ServerLevel level, BlockPos pos) {
        RandomSource random = level.random;
        for (int i = 0; i < 8; i++) {
            double px = pos.getX() + random.nextDouble();
            double py = pos.getY() + random.nextDouble();
            double pz = pos.getZ() + random.nextDouble();
            level.sendParticles(ParticleTypes.PORTAL, px, py, pz,
                    1, 0, 0.2, 0, 0.05);
        }
    }
}