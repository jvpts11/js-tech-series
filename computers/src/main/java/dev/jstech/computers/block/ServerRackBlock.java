/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.blockentity.ChunkAnchor;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.item.RackUnitItem;
import dev.jstech.computers.menu.ServerRackMenu;
import dev.jstech.computers.plant.PlantTexts;
import dev.jstech.computers.plant.WaterBuckets;
import dev.jstech.computers.rack.IMountableRackUnit;
import dev.jstech.computers.rack.RackChassis;
import dev.jstech.computers.rack.RackLayout;
import dev.jstech.core.bigblock.AbstractBigBlock;
import dev.jstech.core.bigblock.BigBlockFootprint;
import dev.jstech.core.bigblock.IBigBlockGeometry;
import dev.jstech.core.connect.Connection;
import dev.jstech.core.connect.FacePorts;
import dev.jstech.core.connect.FaceRule;
import dev.jstech.core.connect.IFaceConnector;
import dev.jstech.core.jstechseries.network.DataLine;
import dev.jstech.core.jstechseries.network.DataLines;
import dev.jstech.core.jstechseries.peripheral.PeripheralLine;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraCodecs;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.BlockDrops;
import dev.jstech.core.util.BlockEntityTickers;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * The Server Rack: a 2-wide, 3-tall, 2-deep cabinet, a big block that is logically a single rack, one block for every
 * era, the era given where it is declared.
 */
@TextHolder
public class ServerRackBlock extends AbstractBigBlock
        implements IFaceConnector {

    private final Era era;
    /* The backbone on its back, its era's cable and every earlier one's; the small computers reach it by a router. */
    private final FacePorts ports;

    public static final MapCodec<ServerRackBlock> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            propertiesCodec(),
            EraCodecs.CODEC.fieldOf("era").forGetter(ServerRackBlock::era)
    ).apply(i, ServerRackBlock::new));

    public static final IntegerProperty BAYS =
            IntegerProperty.create("bays", 0, 3);

    public static final TextKey WRONG_CHASSIS =
            TextKey.of("block.jsc.rack.wrong_chassis", "This chassis belongs in a different rack");
    public static final TextKey WRONG_UNIT =
            TextKey.of("block.jsc.rack.wrong_unit", "This unit belongs in a newer rack, or in another kind of rack");
    public static final TextKey ROW_TAKEN =
            TextKey.of("block.jsc.rack.row_taken", "That rack unit is taken or too small for this");

    public ServerRackBlock(final Properties properties, final Era era) {
        this(properties, era, FacePorts.builder()
                .port(FaceRule.BACK, DataLines.upTo(era, DataLine.BACKBONE))
                .port(FaceRule.EVERY, PeripheralLine.of(era))
                .build());
    }

    /* For a cabinet with a port set of its own, so the base never builds one that would go unused. */
    protected ServerRackBlock(final Properties properties, final Era era, final FacePorts ports) {
        super(properties);
        this.era = era;
        this.ports = ports;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(BAYS, 0)
                .setValue(OpticalPort.FIBRE, FibreReach.NONE));
    }

    @Override
    protected MapCodec<? extends ServerRackBlock> codec() {
        // Wildcard so a typed cabinet (the Supercomputer Rack) can answer with its own codec.
        return CODEC;
    }

    /**
     * The kind of cabinet this block is, which decides the computers it seats. The block entity reads
     * it from here, so the one cabinet code path serves every rack type.
     */
    public RackChassis.RackType rackType() {
        return RackChassis.RackType.SERVER;
    }

    /**
     * The era of the cabinet. A cabinet seats servers of its own era or earlier, so a Standard rack
     * takes everything and a Vintage rack takes only Vintage servers.
     */
    public Era era() {
        return era;
    }

    /**
     * The whole cabinet is one model drawn by the origin's block-entity renderer; the block itself
     * shows nothing, so the eleven part blocks and this one never paint a seam over it.
     */
    @Override
    protected RenderShape getRenderShape(final BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    /* A Server Rack takes the network on its back, never the high-compute fabric, the supercomputer cabinet's alone. */
    @Override
    public FacePorts ports() {
        return ports;
    }

    /* The fibre only as far as the Fibre Optic Interface mounted in the cabinet reaches. */
    @Override
    public boolean accepts(final BlockState state, final Direction face, final Connection offered) {
        return IFaceConnector.super.accepts(state, face, offered) && OpticalPort.admits(state, offered);
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, BAYS, OpticalPort.FIBRE);
    }

    /** Says on the cabinet and every part of it how much of the fibre its Fibre Optic Interface lets in. */
    public void setFibre(final Level level, final BlockPos origin, final FibreReach reach) {
        final BlockState state = level.getBlockState(origin);
        if (!(state.getBlock() instanceof ServerRackBlock)) {
            return;
        }
        final List<BlockPos> blocks = new ArrayList<>(geometry().partPositions(origin, state.getValue(FACING)));
        blocks.add(origin);
        OpticalPort.set(level, blocks, OpticalPort.FIBRE, reach);
    }

    @Override
    protected IBigBlockGeometry geometry() {
        return new BigBlockFootprint(ServerRackStructure.PATTERN);
    }

    @Override
    protected boolean isOwnPart(final BlockState state) {
        return state.getBlock() instanceof ServerRackPartBlock;
    }

    @Override
    protected boolean isOwnOrigin(final BlockState state) {
        return state.getBlock() instanceof ServerRackBlock;
    }

    @Override
    protected BlockState partStateFor(final BlockPos origin, final Direction facing,
                                      final BlockPos part, final BlockState originState) {
        return ComputingModule.SERVER_RACK_PART.get().defaultBlockState()
                .setValue(ServerRackPartBlock.TOP, ServerRackStructure.isTopLayer(origin, part))
                .setValue(ServerRackPartBlock.FACING, facing)
                .setValue(ServerRackPartBlock.ERA, PartEras.valueFor(era()))
                .setValue(ServerRackPartBlock.COMPUTE,
                        rackType() == RackChassis.RackType.SUPERCOMPUTER)
                .setValue(ServerRackPartBlock.FRONT,
                        ServerRackStructure.isFrontBayBlock(origin, facing, part))
                .setValue(OpticalPort.FIBRE, originState.hasProperty(OpticalPort.FIBRE)
                        ? originState.getValue(OpticalPort.FIBRE) : FibreReach.NONE);
    }

    @Override
    protected void dropContents(final ServerLevel level, final BlockPos origin) {
        // Its own item, so a broken cabinet gives back its era, and a Supercomputer Rack never a Server Rack.
        final ItemStack cabinet = new ItemStack(asItem());
        if (level.getBlockEntity(origin) instanceof ServerRackBlockEntity rack) {
            // With what it keeps of its own, as a tank its fluid.
            cabinet.applyComponents(rack.collectComponents());
        }
        BlockDrops.drop(level, origin, cabinet);
        if (level.getBlockEntity(origin) instanceof ServerRackBlockEntity rack) {
            // Each server's session and drives go inside it, as when it is pulled out of a standing rack.
            rack.packDrivesIntoMachines();
            // The servers fall out with the cabinet rather than slide out of it, which is heard as the cabinet.
            rack.quietly(() -> BlockDrops.spill(level, origin, rack.getServers()));
            // What is left in the front slots (a shelf's drives, the tapes, a pool's modules and cards) spills too.
            BlockDrops.spill(level, origin, rack.getFrontSlots());
        }
    }

    @Override
    protected void onOriginBroken(final ServerLevel level, final BlockPos origin) {
        if (level.getBlockEntity(origin) instanceof ServerRackBlockEntity rack) {
            rack.onBroken(level); // unregister the housed Server nodes
        }
    }

    @Override
    protected void onRemove(final BlockState state, final Level level, final BlockPos pos,
                            final BlockState newState, final boolean movedByPiston) {
        ChunkAnchor.leaving(level, pos, state, newState);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final Direction facing = context.getHorizontalDirection().getOpposite();
        final Level level = context.getLevel();
        final List<BlockPos> obstructedBlocks = getObstructedBlocks(level, context.getClickedPos(), facing);
        if (!obstructedBlocks.isEmpty()) {
            /*
             * No room for the 2x3x2 cabinet, so cancel placement, item not consumed, and outline the
             * obstructing cells with particles so the player can see what is in the way.
             */
            spawnMisplaceParticles(level, obstructedBlocks);
            return null;
        }
        return defaultBlockState().setValue(FACING, facing);
    }

    @Override
    protected ItemInteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level,
                                              final BlockPos pos, final Player player, final InteractionHand hand,
                                              final BlockHitResult hit) {
        if (level.isClientSide()) {
            return ItemInteractionResult.sidedSuccess(true);
        }
        if (level.getBlockEntity(pos) instanceof ServerRackBlockEntity rack) {
            return useHeld(rack, pos, pos, stack, player, hit);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    /**
     * What the stack in a player's hand does used on any block of this cabinet, its origin's or a part's: a bucket of
     * water is poured into its COLD inlet when it is cooled by water, and a server or a unit is seated in the row under
     * the crosshair, or the first free one. A cabinet of another shape answers on its own.
     */
    public ItemInteractionResult useHeld(final ServerRackBlockEntity rack, final BlockPos originPos,
                                         final BlockPos hitPos, final ItemStack stack, final Player player,
                                         final BlockHitResult hit) {
        final IFluidHandler inlet = rack.waterInlet();
        if (inlet != null && WaterBuckets.holdsWater(stack)) {
            return WaterBuckets.pour(player, WaterBuckets.handOf(player, stack), inlet);
        }
        return mountFromHand(rack, originPos, hitPos, stack, player, hit);
    }

    /** Where a cabinet cooled by water takes it and gives it back, which nothing else tells before it is placed. */
    @Override
    public void appendHoverText(final ItemStack stack, final Item.TooltipContext context,
                                final List<Component> tooltip, final TooltipFlag flag) {
        if (rackType() == RackChassis.RackType.SUPERCOMPUTER || rackType() == RackChassis.RackType.AI) {
            tooltip.add(GameText.component(PlantTexts.RACK_PORTS).withStyle(ChatFormatting.GRAY));
        }
    }

    /** Opens this cabinet's screen for {@code player}, from any block of it; a cabinet of its own kind its own. */
    public void openFor(final ServerPlayer player, final ServerRackBlockEntity rack, final BlockPos originPos) {
        player.openMenu(new SimpleMenuProvider(
                (id, inv, p) -> new ServerRackMenu(id, inv, rack),
                /*
                 * The cabinet's own name: a compute cabinet is not a Server Rack, and each era has its own. It used to
                 * open every one of them titled "Server Rack".
                 */
                rack.getBlockState().getBlock().getName()),
                buf -> buf.writeBlockPos(originPos));
    }

    /*
     * The cabinet model's rack units: rows fill texels 4..92 of the 96 (three blocks of 32) from the
     * top down, 11 texels each, the same layout the rack renderer draws.
     */
    private static final double ROW_BASE_TEXELS = 4.0;
    private static final double ROW_TEXELS = 11.0;
    private static final double TEXELS_PER_BLOCK = 32.0;

    /**
     * Seats a server or rack unit held in the hand. Aimed at the cabinet's front, it goes into the rack
     * row under the crosshair (the row the player is looking at, counted from the top like the rack's
     * slots) and is refused with the reason when that row cannot take it. Aimed anywhere else, it
     * takes the first row that fits, top down. Shared by the origin and the cabinet's part blocks.
     */
    static ItemInteractionResult mountFromHand(final ServerRackBlockEntity rack, final BlockPos originPos,
                                               final BlockPos hitPos, final ItemStack stack, final Player player,
                                               final BlockHitResult hit) {
        if (IMountableRackUnit.of(stack) == null) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        // A chassis or a unit that belongs in another cabinet is refused with the reason, not ignored.
        if (!rack.acceptsChassis(stack)) {
            tell(player, stack.getItem() instanceof RackUnitItem ? WRONG_UNIT : WRONG_CHASSIS);
            return ItemInteractionResult.sidedSuccess(false);
        }
        final ItemStackHandler servers = rack.getServers();
        final int aimed = aimedRow(rack, originPos, hitPos, hit);
        if (aimed >= 0) {
            /*
             * isItemValid enforces the rack-unit fit: a row covered by a taller chassis is empty but
             * not placeable, and a chassis must fit below its top row too.
             */
            if (servers.getStackInSlot(aimed).isEmpty() && servers.isItemValid(aimed, stack)) {
                servers.setStackInSlot(aimed, stack.split(1));
                reportFull(rack, player);
            } else {
                tell(player, ROW_TAKEN);
            }
            return ItemInteractionResult.sidedSuccess(false);
        }
        for (int i = 0; i < servers.getSlots(); i++) {
            if (servers.getStackInSlot(i).isEmpty() && servers.isItemValid(i, stack)) {
                servers.setStackInSlot(i, stack.split(1));
                reportFull(rack, player);
                return ItemInteractionResult.sidedSuccess(false);
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    /* The unit that takes the cabinet's last free row fills the rack. */
    private static void reportFull(final ServerRackBlockEntity rack, final Player player) {
        if (RackLayout.usedU(rack.mountedUnits()) >= ServerRackBlockEntity.CAPACITY_U) {
            JscEvents.award(player, JscEvents.RACK_FILLED);
        }
    }

    /** The rack row under the crosshair when the hit lands on the cabinet's front face, else -1. */
    private static int aimedRow(final ServerRackBlockEntity rack, final BlockPos originPos,
                                final BlockPos hitPos, final BlockHitResult hit) {
        final BlockState state = rack.getBlockState();
        if (!state.hasProperty(FACING)) {
            return -1;
        }
        final Direction facing = state.getValue(FACING);
        if (hit.getDirection() != facing) {
            return -1;
        }
        // Only the front layer's blocks show the units: the origin's column and the one clockwise of it.
        final BlockPos flat = hitPos.atY(originPos.getY());
        if (!flat.equals(originPos) && !flat.equals(originPos.relative(facing.getClockWise()))) {
            return -1;
        }
        final double texel = (hit.getLocation().y - originPos.getY()) * TEXELS_PER_BLOCK;
        final int fromBottom = (int) Math.floor((texel - ROW_BASE_TEXELS) / ROW_TEXELS);
        return Mth.clamp(ServerRackBlockEntity.CAPACITY_U - 1 - fromBottom, 0, ServerRackBlockEntity.CAPACITY_U - 1);
    }

    /**
     * The middle mouse button picks the cabinet, off any block of it (the parts, with no item of their own, answer with
     * their origin's), and never a machine in it: the button asks the player's game, which is not told what stands in
     * the rack, and a machine's copy would carry its identity.
     */
    @Override
    public ItemStack getCloneItemStack(final BlockState state, final HitResult target, final LevelReader level,
                                       final BlockPos pos, final Player player) {
        return new ItemStack(asItem());
    }

    private static void tell(final Player player, final TextKey sentence) {
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.displayClientMessage(GameText.component(sentence), true);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos,
                                               final Player player, final BlockHitResult hit) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer
                && level.getBlockEntity(pos) instanceof ServerRackBlockEntity rack) {
            /*
             * Sneaking on a supercomputer cabinet takes its livery panel off (or puts it back): the
             * nodes are only ever seen through that opening.
             */
            if (player.isShiftKeyDown()
                    && rack.rackType() == RackChassis.RackType.SUPERCOMPUTER) {
                rack.toggleServicePanel();
                return InteractionResult.sidedSuccess(false);
            }
            openFor(serverPlayer, rack, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new ServerRackBlockEntity(pos, state);
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            final Level level, final BlockState state, final BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        return BlockEntityTickers.create(type, ComputingModule.SERVER_RACK_BE.get(),
                ServerRackBlockEntity::serverTick);
    }

}
