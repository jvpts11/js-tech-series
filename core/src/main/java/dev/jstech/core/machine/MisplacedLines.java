/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.machine;

import dev.jstech.core.cable.CableBlock;
import dev.jstech.core.multiblock.PortKind;
import dev.jstech.core.multiblock.shape.FormedPort;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.Capabilities;

import java.util.List;
import java.util.function.Function;

/**
 * A line run to a face of a formed machine where its model draws no port: a port meets a cable, a pipe or a machine
 * only on the faces its formed model draws it on, so a machine built before its ports were drawn where they are
 * taken, its lines left where they were, stops in silence. This finds such a line while the machine waits for what it
 * would bring or cannot give out what it makes, and says, under its status, which line it is, on which face, and
 * which face its port is on.
 */
@TextHolder
final class MisplacedLines {

    /** How many ticks apart a machine looks for a line on the wrong face again. */
    static final int EVERY = 40;

    static final TextKey SAID = TextKey.of("jscore.machine.misplaced_line",
            "%s at the %s: no port there. Use the %s port.");
    private static final TextKey POWER = TextKey.of("jscore.machine.misplaced_line.power", "Power");
    private static final TextKey ITEMS = TextKey.of("jscore.machine.misplaced_line.items", "Items");
    private static final TextKey LIQUID = TextKey.of("jscore.machine.misplaced_line.liquid", "Liquid");
    /* The faces in capitals, as the warning shouts them; the Sides tab's own words for them are lower case. */
    private static final TextKey FRONT = TextKey.of("jscore.machine.misplaced_line.face.front", "FRONT");
    private static final TextKey BACK = TextKey.of("jscore.machine.misplaced_line.face.back", "BACK");
    private static final TextKey LEFT = TextKey.of("jscore.machine.misplaced_line.face.left", "LEFT");
    private static final TextKey RIGHT = TextKey.of("jscore.machine.misplaced_line.face.right", "RIGHT");
    private static final TextKey TOP = TextKey.of("jscore.machine.misplaced_line.face.top", "TOP");
    private static final TextKey BOTTOM = TextKey.of("jscore.machine.misplaced_line.face.bottom", "BOTTOM");

    private MisplacedLines() {
    }

    /**
     * The first line of {@code structure} meeting a face its port is not drawn on, while {@code status} says the
     * machine lacks what that port moves; {@link Text#EMPTY} for none. {@code terminal} is the machine's own place,
     * {@code drawn} gives the faces each port's block is drawn with a port on, and {@code front} the way the machine
     * faces, which the faces are named from.
     */
    static Text find(final ServerLevel level, final MachineStructure structure, final BlockPos terminal,
                     final Function<BlockPos, List<FormedPort.Spot>> drawn, final Direction front,
                     final MachineStatus status) {
        for (final MachineStructure.PortAt port : structure.ports()) {
            final TextKey kind = word(port.kind());
            if (kind == null || !wanting(port.kind(), status)) {
                continue;
            }
            final List<FormedPort.Spot> faces = drawn.apply(port.pos());
            if (faces.isEmpty()) {
                continue;
            }
            for (final Direction side : Direction.values()) {
                final BlockPos beside = port.pos().relative(side);
                // Its own terminal, which offers what the machine holds, is no line, nor is any part of it.
                if (faces.stream().anyMatch(spot -> spot.face() == side) || beside.equals(terminal)
                        || structure.holdsPlace(beside)) {
                    continue;
                }
                if (offers(level, beside, side.getOpposite(), port.kind().resource())) {
                    return SAID.with(kind.text(), face(side, front).text(),
                            face(faces.getFirst().face(), front).text());
                }
            }
        }
        return Text.EMPTY;
    }

    /* Whether the machine lacks what a port of that kind moves: power or input while it waits, room while full. */
    private static boolean wanting(final PortKind kind, final MachineStatus status) {
        if (!kind.input()) {
            return status == MachineStatus.OUTPUT_FULL;
        }
        return kind.resource() == PortKind.Resource.ENERGY ? status == MachineStatus.NO_ENERGY
                : status == MachineStatus.WAITING;
    }

    /* What a line of that kind is called, or null for a kind this does not look for. */
    private static TextKey word(final PortKind kind) {
        return switch (kind.resource()) {
            case ENERGY -> POWER;
            case ITEMS -> ITEMS;
            case FLUID -> LIQUID;
            default -> null;
        };
    }

    /* Whether what stands at {@code at} offers what the port moves to its face {@code side}: a cable or a handler. */
    private static boolean offers(final ServerLevel level, final BlockPos at, final Direction side,
                                  final PortKind.Resource resource) {
        if (!level.isLoaded(at)) {
            return false;
        }
        return switch (resource) {
            case ENERGY -> level.getBlockState(at).getBlock() instanceof CableBlock
                    || level.getCapability(Capabilities.EnergyStorage.BLOCK, at, side) != null;
            case ITEMS -> level.getCapability(Capabilities.ItemHandler.BLOCK, at, side) != null;
            case FLUID -> level.getCapability(Capabilities.FluidHandler.BLOCK, at, side) != null;
            default -> false;
        };
    }

    /* The face {@code side} named from a machine facing {@code front}, as a player standing before it names it. */
    private static TextKey face(final Direction side, final Direction front) {
        if (side == Direction.UP) {
            return TOP;
        }
        if (side == Direction.DOWN) {
            return BOTTOM;
        }
        if (side == front) {
            return FRONT;
        }
        if (side == front.getOpposite()) {
            return BACK;
        }
        // Facing the front, a player's left is the machine's front turned clockwise, seen from above.
        return side == front.getClockWise() ? LEFT : RIGHT;
    }
}
