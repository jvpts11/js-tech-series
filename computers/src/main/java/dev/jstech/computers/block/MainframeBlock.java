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
import dev.jstech.computers.ComputingLooks;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.ChunkAnchor;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.hardware.FrontArea;
import dev.jstech.computers.mainframe.IModuleCabinet;
import dev.jstech.computers.mainframe.MainframeSide;
import dev.jstech.computers.mainframe.MainframeStyle;
import dev.jstech.computers.menu.MainframeMenu;
import dev.jstech.core.bigblock.AbstractBigBlock;
import dev.jstech.core.bigblock.BigBlockFootprint;
import dev.jstech.core.bigblock.IBigBlockGeometry;
import dev.jstech.core.connect.Connection;
import dev.jstech.core.connect.FacePorts;
import dev.jstech.core.connect.IFaceConnector;
import dev.jstech.core.jstechseries.network.DataLine;
import dev.jstech.core.jstechseries.network.DataLines;
import dev.jstech.core.jstechseries.peripheral.PeripheralLine;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraCodecs;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.util.BlockDrops;
import dev.jstech.core.util.BlockEntityTickers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * The Mainframe, the network's orchestrator: one block for every era, the era given where it is declared.
 */
public class MainframeBlock extends AbstractBigBlock
        implements IFaceConnector, IEraChassisBlock, IModuleCabinet {

    private final Era era;
    /*
     * The Mainframe sits on the backbone, on any face, its era's cable and every earlier one's, the fibre only with an
     * Optical Network Card; it never takes the access line directly (a router joins that).
     */
    private final FacePorts ports;

    public static final MapCodec<MainframeBlock> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            propertiesCodec(),
            EraCodecs.CODEC.fieldOf("era").forGetter(MainframeBlock::era)
    ).apply(i, MainframeBlock::new));
    /**
     * The power button on the sill, at the cabinet's middle, which is the middle of this block's front: where the
     * cabinet's model draws it, every era alike, its face on the face of the block.
     */
    public static final FrontArea POWER_BUTTON = new FrontArea(28, 42, 36, 50);

    public MainframeBlock(final Properties properties, final Era era) {
        super(properties);
        this.era = era;
        this.ports = FacePorts.everyFace(DataLines.upTo(era, DataLine.BACKBONE), PeripheralLine.of(era));
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)
                .setValue(OpticalPort.OPTICAL, false));
    }

    /**
     * The hardware era this Mainframe belongs to. It selects the cabinet's model and skin and gates which MTX board
     * installs: only a board of this same era is accepted and counted in the build.
     */
    public Era era() {
        return era;
    }

    @Override
    public Era chassisEra() {
        return era();
    }

    /** The model its cabinet is drawn with: its era's Mainframe cabinet. */
    public String cabinetModel() {
        return ComputingLooks.mainframe(era);
    }

    /** Whether it is one of the Mainframes IMB makes, as every one is but the other houses' and the Subframes. */
    public boolean madeByImb() {
        return cabinetModel().equals(ComputingLooks.mainframe(era));
    }

    /** The style of the modules that dock on its sides, or null for one that takes none. */
    @Override
    @Nullable
    public MainframeStyle moduleStyle() {
        return MainframeStyle.ofCabinet(cabinetModel());
    }

    /** How many blocks its cabinet stands out on each side of its origin: the modules' rows start past them. */
    public int halfWidth() {
        return 1;
    }

    @Override
    public int blocksOut(final MainframeSide side) {
        return halfWidth();
    }

    /** Every block of a cabinet of its shape whose origin is at {@code origin}, facing {@code facing}. */
    public List<BlockPos> cabinetPositions(final BlockPos origin, final Direction facing) {
        return MainframeStructure.allPositions(origin, facing);
    }

    /**
     * What an empty hand does at {@code hit}, on any block of the cabinet but on its power button, {@code mainframe}
     * the cabinet's own. The block is hardware only: a click opens the hardware-assembly window; all its software is
     * used on a linked monitor. Sneaking takes the service panel off the card bay, or puts it back: the processors,
     * the memory and the cards are only ever seen through that opening. A click on the cover over a side's module port
     * takes that off, and one on the bare port puts it back.
     */
    public void useCabinet(final ServerPlayer player, final MainframeBlockEntity mainframe,
                           final BlockHitResult hit) {
        if (player.isShiftKeyDown()) {
            mainframe.toggleServicePanel();
            return;
        }
        if (player.getMainHandItem().isEmpty() && mainframe.sideCovers().click(mainframe.getBlockPos(),
                mainframe.getBlockState().getValue(FACING), mainframe.moduleSides(), hit)) {
            return;
        }
        // Each era is its own machine and carries its own name in the window's header.
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new MainframeMenu(id, inventory, mainframe),
                getName()), buf -> buf.writeBlockPos(mainframe.getBlockPos()));
    }

    @Override
    protected MapCodec<? extends MainframeBlock> codec() {
        return CODEC;
    }

    @Override
    public FacePorts ports() {
        return ports;
    }

    @Override
    public boolean accepts(final BlockState state, final Direction face, final Connection offered) {
        return IFaceConnector.super.accepts(state, face, offered) && OpticalPort.admits(state, offered);
    }

    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OpticalPort.OPTICAL);
    }

    /** Says on the Mainframe and every part of it whether it holds an Optical Network Card. */
    public void setOptical(final Level level, final BlockPos origin, final boolean optical) {
        final BlockState state = level.getBlockState(origin);
        if (!(state.getBlock() instanceof MainframeBlock)) {
            return;
        }
        final List<BlockPos> blocks = new ArrayList<>(geometry().partPositions(origin, state.getValue(FACING)));
        blocks.add(origin);
        OpticalPort.set(level, blocks, OpticalPort.OPTICAL, optical);
    }

    @Override
    protected IBigBlockGeometry geometry() {
        return new BigBlockFootprint(MainframeStructure.PATTERN);
    }

    @Override
    protected boolean isOwnPart(final BlockState state) {
        return state.getBlock() instanceof MainframePartBlock;
    }

    @Override
    protected boolean isOwnOrigin(final BlockState state) {
        return state.getBlock() instanceof MainframeBlock;
    }

    @Override
    protected BlockState partStateFor(final BlockPos origin, final Direction facing,
                                      final BlockPos part, final BlockState originState) {
        // Stamp the origin's era onto every structural part so the whole footprint wears one skin.
        final Era era =
                originState.getBlock() instanceof MainframeBlock mf
                        ? mf.era()
                        : HardwareEra.STANDARD;
        return ComputingModule.MAINFRAME_PART.get().defaultBlockState()
                .setValue(FACING, facing)
                .setValue(MainframePartBlock.CORE,
                        MainframeStructure.isCentralColumn(origin, facing, part))
                .setValue(MainframePartBlock.ERA, PartEras.valueFor(era))
                .setValue(OpticalPort.OPTICAL, originState.hasProperty(OpticalPort.OPTICAL)
                        && originState.getValue(OpticalPort.OPTICAL));
    }

    @Override
    protected void dropContents(final ServerLevel level, final BlockPos origin) {
        // Its own item, so a broken Mainframe gives back the era it was.
        Block.popResource(level, origin, new ItemStack(asItem()));
        if (level.getBlockEntity(origin) instanceof MainframeBlockEntity be) {
            BlockDrops.spill(level, origin, be.getInventory());
            be.spillExtras(level, origin);
        }
    }

    @Override
    protected void onOriginBroken(final ServerLevel level, final BlockPos origin) {
        if (level.getBlockEntity(origin) instanceof MainframeBlockEntity be) {
            be.onBroken();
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
             * No room for the whole cabinet, so cancel placement, item not consumed, and outline the
             * obstructing cells with particles so the player can see what is in the way.
             */
            spawnMisplaceParticles(level, obstructedBlocks);
            return null;
        }
        return defaultBlockState().setValue(FACING, facing);
    }

    @Override
    protected ItemInteractionResult useItemOn(final ItemStack held, final BlockState state, final Level level,
                                              final BlockPos pos, final Player player, final InteractionHand hand,
                                              final BlockHitResult hit) {
        // The power button on the sill answers whatever the hand holds, as the one on the assembly screen does.
        final double[] at = DeviceFront.point(state.getValue(FACING), pos, hit, player.getEyePosition(), 0);
        if (at == null || !POWER_BUTTON.contains(at[0], at[1])
                || !(level.getBlockEntity(pos) instanceof MainframeBlockEntity mainframe)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide()) {
            // Switched on while sneaking, a Mainframe whose firmware has start-up choices opens them.
            mainframe.askStartupChoices(!mainframe.isManualOn() && player.isShiftKeyDown());
            mainframe.togglePower();
            mainframe.showPowerPressed();
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos,
                                               final Player player, final BlockHitResult hit) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer
                && level.getBlockEntity(pos) instanceof MainframeBlockEntity mainframe) {
            useCabinet(serverPlayer, mainframe, hit);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new MainframeBlockEntity(pos, state);
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            final Level level, final BlockState state, final BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        return BlockEntityTickers.create(type, ComputingModule.MAINFRAME_BE.get(),
                MainframeBlockEntity::serverTick);
    }

}
