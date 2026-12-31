/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.neural;

import dev.jstech.computers.ai.CardReport;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.monitor.VideoMemory;
import dev.jstech.computers.neural.NeuralMachines;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.computers.operation.payload.neural.MachineRow.HeldRow;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.VramLedger;
import dev.jstech.computers.os.proc.ProcessTable;
import dev.jstech.computers.registry.HardwareRegistry;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Reads what Envya's driver says of a machine: its own cards alone, as a driver sees no other maker's. */
public final class CardReports {

    private static final String MAKER = "Envya ";
    private static final long MB = 1L << 20;
    private static final int TICKS = 20;
    /* How much cooler a card that rests runs than the machine's hottest, in degrees. */
    private static final int RESTS_COOLER = 22;

    private CardReports() {
    }

    /** Whether {@code machine} has a card of Envya's, whose driver brings its tools. */
    public static boolean hasCard(final IOsHost machine) {
        for (final ItemStack stack : machine.hardwareStacks()) {
            if (named(stack) != null) {
                return true;
            }
        }
        return false;
    }

    /** What its cards hold, draw and do now. */
    public static CardReport of(final ServerLevel level, final IOsHost machine) {
        final List<GpuSpec> specs = new ArrayList<>();
        final List<String> names = new ArrayList<>();
        for (final ItemStack stack : machine.hardwareStacks()) {
            final String name = named(stack);
            if (name != null) {
                specs.add(HardwareRegistry.gpu(stack));
                names.add(name);
            }
        }
        final ComputerBuild build = machine.currentBuild();
        if (specs.isEmpty() || build == null) {
            return CardReport.NONE;
        }
        final MachineRow row = machine.networkUuid() == null || machine.nodeUuid() == null ? MachineRow.NONE
                : NeuralMachines.at(level, machine.networkUuid(), machine.nodeUuid()).map(found -> MachineRows.of(level,
                found, NetworkLookup.resolveMainframe(level, machine.networkUuid()))).orElse(MachineRow.NONE);
        final List<Long> rooms = new ArrayList<>();
        if (row.own() > 0) {
            row.cardsMb().forEach(room -> rooms.add(room.longValue()));
        } else {
            specs.forEach(spec -> rooms.add((long) spec.vramMb()));
        }
        final int first = row.own() > 0 ? row.first() : 0;
        final long[] used = new long[rooms.size()];
        final List<CardReport.Held> held = new ArrayList<>();
        long at = 0L;
        final long screens = screensMb(level, machine);
        if (screens > 0L) {
            at = hold(held, used, rooms, first, at, screens, CardReport.Kind.SCREEN, null);
        }
        for (final HeldRow one : row.held()) {
            final CardReport.Kind kind = switch (one.kind()) {
                case HeldRow.TALK -> CardReport.Kind.TALK;
                case HeldRow.LOADING -> CardReport.Kind.LOADING;
                default -> CardReport.Kind.MODEL;
            };
            if (one.vram() > 0L) {
                at = hold(held, used, rooms, first, at, Math.max(1L, one.vram() / MB), kind, one);
            }
        }
        final long second = level.getGameTime() / TICKS;
        final int hottest = machine.thermal().known() ? machine.thermal().celsius() : 0;
        final List<CardReport.Card> cards = new ArrayList<>();
        for (int i = 0; i < specs.size() && first + i < rooms.size(); i++) {
            // What the machine's own programs draw and compute is the first card's, beside what the models take.
            final int own = i > 0 ? 0 : Math.min(100, ProcessTable.drawingAsked(machine) / 10);
            final int work = Math.max(own, used[first + i] > 0L ? CardReport.workOf(row.load(), i, second) : 0);
            cards.add(new CardReport.Card(names.get(i), Math.max(0, hottest - RESTS_COOLER * (100 - work) / 100),
                    machine.isRunning() ? CardReport.wattsAt(specs.get(i).tdpWatts(), work) : 0,
                    specs.get(i).tdpWatts(), Math.min(used[first + i], rooms.get(first + i)), rooms.get(first + i),
                    work));
        }
        return new CardReport(cards, row.cardsMb().size() > 1, row.tokens(), held);
    }

    /* Puts what takes {@code mb} after what is there, and tells the cards it lands on; where the next one begins. */
    private static long hold(final List<CardReport.Held> held, final long[] used, final List<Long> rooms,
                             final int first, final long from, final long mb, final CardReport.Kind kind,
                             @Nullable final HeldRow row) {
        final List<Integer> on = CardReport.cardsOf(rooms, from, from + mb);
        long start = 0L;
        for (int i = 0; i < rooms.size(); i++) {
            used[i] += Math.max(0L, Math.min(from + mb, start + rooms.get(i)) - Math.max(from, start));
            start += rooms.get(i);
        }
        held.add(new CardReport.Held(on.stream().map(card -> card - first).filter(card -> card >= 0).toList(), kind,
                row == null ? "" : row.name(), row == null ? "" : row.holder().english(),
                row == null ? 0L : row.tokens(), mb));
        return from + mb;
    }

    /* What its monitors and windows hold of the cards, in megabytes. */
    private static long screensMb(final ServerLevel level, final IOsHost machine) {
        if (!machine.isRunning()) {
            return 0L;
        }
        final VideoMemory.State state = VideoMemory.of(level, machine);
        return state.shared() ? 0L : (state.ledger().usedKb() + VramLedger.KB_PER_MB - 1L) / VramLedger.KB_PER_MB;
    }

    /* The card's name without its maker's, or null for a part that is no card of Envya's. */
    @Nullable
    private static String named(final ItemStack stack) {
        if (HardwareRegistry.gpu(stack) == null) {
            return null;
        }
        final String name = stack.getItem().getDefaultInstance().getHoverName().getString();
        return name.startsWith(MAKER) ? name.substring(MAKER.length()) : null;
    }
}
