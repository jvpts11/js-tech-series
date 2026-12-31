/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe;

import dev.jstech.computers.blockentity.AbstractModularCabinetBlockEntity;
import dev.jstech.computers.os.raid.MdArrays;
import dev.jstech.core.blockentity.IntField;
import dev.jstech.core.blockentity.SyncedBlockEntity;
import dev.jstech.core.util.Loaded;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * What every Mainframe module but the Cooling Module is made of: its style and kind from its block, the sides its row
 * docks it on, sent to the players so the covers there come off, and the Mainframe it serves, found along its row.
 */
public abstract class AbstractMainframeModuleBlockEntity extends SyncedBlockEntity implements IMainframeModule {

    private final IntField docked = fields().integer("DockedSides", 0).save().toClient();
    /* The side of its Mainframe its row runs along, by its ordinal; -1 docked nowhere. */
    private final IntField rowSide = fields().integer("RowSide", -1).save().toClient();
    private final SideCovers covers = new SideCovers(this);

    protected AbstractMainframeModuleBlockEntity(final BlockEntityType<?> type, final BlockPos pos,
                                                 final BlockState state) {
        super(type, pos, state);
    }

    @Override
    public MainframeStyle style() {
        return getBlockState().getBlock() instanceof MainframeModuleBlock block ? block.style()
                : MainframeStyle.STANDARD;
    }

    @Override
    public MainframeModuleKind kind() {
        return getBlockState().getBlock() instanceof MainframeModuleBlock block ? block.kind()
                : MainframeModuleKind.STORAGE;
    }

    @Override
    public BlockPos origin() {
        return getBlockPos();
    }

    @Override
    public int dockedSides() {
        return docked.get();
    }

    @Override
    public void dock(final int sides, @Nullable final MainframeSide row) {
        final int side = row == null ? -1 : row.id();
        if (docked.get() != sides || rowSide.get() != side) {
            docked.set(sides);
            rowSide.set(side);
            setChanged();
            fields().syncToClients();
        }
    }

    @Override
    @Nullable
    public MainframeSide row() {
        final int side = rowSide.get();
        return side < 0 ? null : MainframeSide.byId(side);
    }

    @Override
    public SideCovers sideCovers() {
        return covers;
    }

    @Override
    public ItemInteractionResult used(final ItemStack held, final BlockPos clicked, final Player player,
                                      final InteractionHand hand, final BlockHitResult hit) {
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public void spill(final ServerLevel level) {
    }

    /** Which way it faces, as its Mainframe does. */
    public Direction facing() {
        return getBlockState().hasProperty(HorizontalDirectionalBlock.FACING)
                ? getBlockState().getValue(HorizontalDirectionalBlock.FACING) : Direction.NORTH;
    }

    /** Whether it is docked in a row: a module out of any row does nothing. */
    public boolean isDocked() {
        return docked.get() != 0;
    }

    /** The Mainframe its row docks it on, while it is loaded; none for a module out of any row. */
    @Nullable
    public AbstractModularCabinetBlockEntity mainframe() {
        if (level == null || !isDocked()) {
            return null;
        }
        final MainframeModuleChain.Docking docking = MainframeModuleChain.dockingOf(level, getBlockPos(), facing(),
                style());
        return docking != null && Loaded.blockEntity(level, docking.mainframe())
                instanceof AbstractModularCabinetBlockEntity cabinet ? cabinet : null;
    }

    /** Tells its Mainframe that what the module holds changed, so it works out its build again. */
    protected void partsChanged() {
        setChanged();
        final AbstractModularCabinetBlockEntity mainframe = mainframe();
        if (mainframe != null) {
            mainframe.moduleHardwareChanged();
        }
    }

    /**
     * Tells its Mainframe that {@code disk}, in one of the module's bays, is about to come out: a software array it is
     * in keeps the items it holds, as when one of the cabinet's own disks leaves.
     */
    protected void diskLeaves(final ItemStack disk) {
        final AbstractModularCabinetBlockEntity mainframe = level instanceof ServerLevel ? mainframe() : null;
        if (mainframe != null) {
            // What the system still keeps in memory of its disks is on them before one leaves.
            mainframe.setChanged();
            MdArrays.diskLeaves(mainframe, disk, ItemStack.EMPTY);
        }
    }
}
