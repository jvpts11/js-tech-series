/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe;

import dev.jstech.computers.block.MainframeBlock;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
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
                final BlockPos mainframe = origin.relative(toward, k + 1);
                if (mainframeAt(level, mainframe, facing, style) != null) {
                    return new Docking(mainframe, side, k);
                }
                if (moduleAt(level, origin.relative(toward, k), facing, style) == null) {
                    break;
                }
            }
        }
        return null;
    }

    /** The modules of the row along {@code side} of {@code mainframe}, from the cabinet out. */
    public static List<IMainframeModule> row(final Level level, final MainframeBlockEntity mainframe,
                                             final MainframeSide side) {
        final List<IMainframeModule> row = new ArrayList<>(MainframeModuleStructure.MOST_A_SIDE);
        final MainframeStyle style = styleOf(mainframe.getBlockState());
        if (style == null) {
            return row;
        }
        final Direction facing = facing(mainframe.getBlockState());
        for (int n = 1; n <= MainframeModuleStructure.MOST_A_SIDE; n++) {
            final IMainframeModule module = moduleAt(level,
                    MainframeModuleStructure.place(mainframe.getBlockPos(), facing, side, n), facing, style);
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
        if (docking != null && Loaded.blockEntity(level, docking.mainframe()) instanceof MainframeBlockEntity mf) {
            mf.modulesChanged();
        } else if (level.getBlockEntity(origin) instanceof IMainframeModule module) {
            module.dock(0, null);
        }
    }

    /** The style of the Mainframe standing as {@code state}, or none for one that takes no modules. */
    @Nullable
    public static MainframeStyle styleOf(final BlockState state) {
        return state.getBlock() instanceof MainframeBlock block ? MainframeStyle.ofCabinet(block.cabinetModel())
                : null;
    }

    /* The Mainframe of {@code style} at {@code pos}, its origin, facing {@code facing}, or none. */
    @Nullable
    private static MainframeBlockEntity mainframeAt(final Level level, final BlockPos pos, final Direction facing,
                                                    final MainframeStyle style) {
        return Loaded.blockEntity(level, pos) instanceof MainframeBlockEntity mainframe
                && styleOf(mainframe.getBlockState()) == style && facing(mainframe.getBlockState()) == facing
                ? mainframe : null;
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
