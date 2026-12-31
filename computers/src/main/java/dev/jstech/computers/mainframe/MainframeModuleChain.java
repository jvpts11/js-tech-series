/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe;

import dev.jstech.computers.blockentity.AbstractModularCabinetBlockEntity;
import dev.jstech.core.util.Loaded;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * How modules find their Mainframe and a Mainframe its modules: a row along each of its sides, the first module against
 * the cabinet and each next against the one before, every one of its style, facing as it faces, its front in line
 * with the cabinet's front. A row ends at the first place that holds no such module, and at its most
 * ({@link MainframeModuleStructure#MOST_A_SIDE}); a module out of any row docks nowhere and does nothing.
 */
public final class MainframeModuleChain {

    private MainframeModuleChain() {
    }

    /**
     * Where a module docks: on the Mainframe whose origin is at {@code mainframe}, along its {@code side}, the
     * {@code place}th of that row, from 1.
     */
    public record Docking(BlockPos mainframe, MainframeSide side, int place) {
    }

    /**
     * Where the module of {@code style} at {@code origin}, facing {@code facing}, docks, or none: the module at the
     * origin itself is not looked at, so a module being taken away still finds the Mainframe it left.
     */
    @Nullable
    public static Docking dockingOf(final Level level, final BlockPos origin, final Direction facing,
                                    final MainframeStyle style) {
        for (final MainframeSide side : MainframeSide.values()) {
            // A module on the Mainframe's side finds the cabinet toward the other side.
            final Direction toward = side.opposite().toward(facing);
            for (int k = 1; k <= MainframeModuleStructure.MOST_A_SIDE; k++) {
                // A cabinet's origin is as far past its side as it stands out there: none for a Subframe, one for a
                // Mainframe, two on a gateway's left.
                for (int out = 0; out <= IModuleCabinet.WIDEST; out++) {
                    final BlockPos cabinet = origin.relative(toward, k + out);
                    if (cabinetAt(level, cabinet, facing, style, side, out)) {
                        return new Docking(cabinet, side, k);
                    }
                }
                if (moduleAt(level, origin.relative(toward, k), facing, style) == null) {
                    break;
                }
            }
        }
        return null;
    }

    /**
     * Whether the module of {@code style} at {@code origin}, facing {@code facing}, stands right past a row that is
     * full, which is where one more would go and docks on nothing.
     */
    public static boolean pastAFullRow(final Level level, final BlockPos origin, final Direction facing,
                                       final MainframeStyle style) {
        return fullRowBeside(level, origin, facing, style) != null;
    }

    /**
     * Where a module stands: docked at {@code place} along {@code side} of {@code mainframe}, or loose right past that
     * side's full row.
     */
    public record Standing(AbstractModularCabinetBlockEntity mainframe, MainframeSide side, int place,
                           boolean loose) {
    }

    /** Where {@code module} stands, or none for one at no Mainframe. */
    @Nullable
    public static Standing standingOf(final Level level, final IMainframeModule module) {
        final BlockPos origin = module.origin();
        final Direction facing = facing(level.getBlockState(origin));
        final Docking docked = dockingOf(level, origin, facing, module.style());
        final Docking last = docked == null ? fullRowBeside(level, origin, facing, module.style()) : null;
        final Docking at = docked == null ? last : docked;
        return at != null && Loaded.blockEntity(level, at.mainframe())
                instanceof AbstractModularCabinetBlockEntity mainframe
                ? new Standing(mainframe, at.side(), docked == null ? at.place() + 1 : at.place(), docked == null)
                : null;
    }

    /** The modules of the row along {@code side} of {@code mainframe}, from the cabinet out. */
    public static List<IMainframeModule> row(final Level level, final AbstractModularCabinetBlockEntity mainframe,
                                             final MainframeSide side) {
        final List<IMainframeModule> row = new ArrayList<>(MainframeModuleStructure.MOST_A_SIDE);
        if (!(mainframe.getBlockState().getBlock() instanceof IModuleCabinet cabinet)
                || cabinet.moduleStyle() == null) {
            return row;
        }
        final MainframeStyle style = cabinet.moduleStyle();
        final Direction facing = facing(mainframe.getBlockState());
        final int out = cabinet.blocksOut(side);
        for (int n = 1; n <= MainframeModuleStructure.MOST_A_SIDE; n++) {
            final IMainframeModule module = moduleAt(level,
                    MainframeModuleStructure.place(mainframe.getBlockPos(), facing, side, n, out), facing, style);
            if (module == null) {
                break;
            }
            row.add(module);
        }
        return row;
    }

    /**
     * A module of {@code style} facing {@code facing} came or went at {@code origin}: the Mainframe it docks on looks
     * at its rows again, or, docked nowhere, a module still there shuts its covers.
     */
    public static void changed(final ServerLevel level, final BlockPos origin, final Direction facing,
                               final MainframeStyle style) {
        final Docking docking = dockingOf(level, origin, facing, style);
        if (docking != null && Loaded.blockEntity(level, docking.mainframe())
                instanceof AbstractModularCabinetBlockEntity cabinet) {
            cabinet.modulesChanged();
        } else if (level.getBlockEntity(origin) instanceof IMainframeModule module) {
            module.dock(0, null);
        }
    }

    /** The style of the modules the cabinet standing as {@code state} takes, or none for one that takes none. */
    @Nullable
    public static MainframeStyle styleOf(final BlockState state) {
        return state.getBlock() instanceof IModuleCabinet cabinet ? cabinet.moduleStyle() : null;
    }

    /* The last module of the full row right before {@code origin}, or none where no full row ends there. */
    @Nullable
    private static Docking fullRowBeside(final Level level, final BlockPos origin, final Direction facing,
                                         final MainframeStyle style) {
        for (final MainframeSide side : MainframeSide.values()) {
            final BlockPos before = origin.relative(side.opposite().toward(facing));
            final Docking last = moduleAt(level, before, facing, style) == null ? null
                    : dockingOf(level, before, facing, style);
            if (last != null && last.side() == side && last.place() == MainframeModuleStructure.MOST_A_SIDE) {
                return last;
            }
        }
        return null;
    }

    /*
     * Whether the origin of a cabinet that takes modules of {@code style}, facing {@code facing} and standing
     * {@code out} blocks out on {@code side} of it, stands at {@code pos}.
     */
    private static boolean cabinetAt(final Level level, final BlockPos pos, final Direction facing,
                                     final MainframeStyle style, final MainframeSide side, final int out) {
        return Loaded.blockEntity(level, pos) instanceof AbstractModularCabinetBlockEntity mainframe
                && mainframe.getBlockState().getBlock() instanceof IModuleCabinet cabinet
                && cabinet.blocksOut(side) == out && cabinet.moduleStyle() == style
                && facing(mainframe.getBlockState()) == facing;
    }

    /* The module of {@code style} whose origin is at {@code pos}, facing {@code facing}, or none. */
    @Nullable
    private static IMainframeModule moduleAt(final Level level, final BlockPos pos, final Direction facing,
                                             final MainframeStyle style) {
        return Loaded.blockEntity(level, pos) instanceof IMainframeModule module && module.style() == style
                && module.origin().equals(pos) && facing(level.getBlockState(pos)) == facing ? module : null;
    }

    private static Direction facing(final BlockState state) {
        return state.hasProperty(HorizontalDirectionalBlock.FACING)
                ? state.getValue(HorizontalDirectionalBlock.FACING) : Direction.NORTH;
    }
}
