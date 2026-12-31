/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.benchmark;

import dev.jstech.computers.benchmark.BenchBoard;
import dev.jstech.computers.benchmark.BenchDesk;
import dev.jstech.computers.benchmark.BenchRig;
import dev.jstech.computers.benchmark.BenchRun;
import dev.jstech.computers.benchmark.MarcRun;
import dev.jstech.computers.benchmark.MortonFacts;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.AbstractSmallComputerBlockEntity;
import dev.jstech.computers.client.os.BenchWindows;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.ThermalModel;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.terminal.TerminalHosts;
import dev.jstech.computers.printer.Printers;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.text.Text;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** Tells the benchmarks how their machine stands, and does on it what they ask. */
public final class BenchPayloads {

    /* The sheet Morton prints, by the names its file and its program had. */
    private static final String SHEET = "SYSINFO.RPT";
    private static final String MORTON = "SI.EXE";

    private BenchPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, BenchActPayload.TYPE, BenchActPayload.STREAM_CODEC, ComputerAccess.machine(
                BenchActPayload::host), BenchPayloads::handle);
        registrar.playToClient(BenchStatePayload.TYPE, BenchStatePayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> BenchWindows.accept(payload)));
    }

    private static void handle(final BenchActPayload asked, final ServerPlayer player, final ServerLevel level) {
        if (TerminalHosts.shown(level, asked.host()) instanceof AbstractComputerBlockEntity machine) {
            final Text said = act(level, machine, asked, player);
            PacketDistributor.sendToPlayer(player, of(level, machine, asked, said));
        }
    }

    /** Does on {@code machine} what was asked; what came of it, where there is something to say. */
    public static Text act(final ServerLevel level, final AbstractComputerBlockEntity machine,
                           final BenchActPayload asked, final ServerPlayer player) {
        final BenchDesk desk = machine.benchmarks();
        switch (asked.action()) {
            case BenchActPayload.RUN -> {
                switch (asked.program()) {
                    case BenchActPayload.NERDBENCH -> desk.run(level);
                    case BenchActPayload.THREEDMARC -> desk.marc(level);
                    default -> desk.index(asked.number() == 1);
                }
            }
            case BenchActPayload.STRESS -> desk.stress(level, asked.number());
            case BenchActPayload.STOP -> desk.stop(level.getDayTime());
            case BenchActPayload.FORGET -> desk.forget(asked.number());
            case BenchActPayload.SEND -> send(desk, asked, player);
            case BenchActPayload.PRINT -> {
                return Printers.print(level, Printers.defaultOf(level, machine), Printers.text(SHEET, nameOf(machine),
                        MORTON, MortonFacts.sheet(level, machine), false, 0, 0), 1, player.getGameProfile().getName())
                        .message();
            }
            default -> {
                // Only asks.
            }
        }
        return Text.EMPTY;
    }

    private static void send(final BenchDesk desk, final BenchActPayload asked, final ServerPlayer player) {
        final String name = player.getGameProfile().getName();
        if (asked.program() == BenchActPayload.THREEDMARC) {
            desk.marcs().stream().filter(one -> one.id() == asked.number()).findFirst().ifPresent(one ->
                    BenchBoard.send(player, BenchBoard.THREEDMARC, placeOf(name, one)));
        } else {
            desk.runs().stream().filter(one -> one.id() == asked.number()).findFirst().ifPresent(one ->
                    BenchBoard.send(player, BenchBoard.NERDBENCH, placeOf(name, one)));
        }
    }

    private static BenchBoard.Place placeOf(final String player, final MarcRun run) {
        return new BenchBoard.Place(player, 0, run.scores().score(), 0, run.setting());
    }

    private static BenchBoard.Place placeOf(final String player, final BenchRun run) {
        return new BenchBoard.Place(player, run.scores().one(), run.scores().every(), run.scores().graphics(),
                run.setting());
    }

    private static String nameOf(final AbstractComputerBlockEntity machine) {
        return machine instanceof IComputerTerminalHost host ? host.hostname() : "";
    }

    /** How {@code machine} stands, for the benchmark that asks. */
    public static BenchStatePayload of(final ServerLevel level, final AbstractComputerBlockEntity machine,
                                       final BenchActPayload asked, final Text said) {
        final BenchDesk desk = machine.benchmarks();
        final byte program = asked.program();
        final boolean nerd = program == BenchActPayload.NERDBENCH;
        final boolean marc = program == BenchActPayload.THREEDMARC;
        final boolean morton = !nerd && !marc;
        final ComputerBuild build = machine.currentBuild();
        final BenchRig rig = build == null ? null : BenchRig.of(build);
        final AbstractSmallComputerBlockEntity small = machine instanceof AbstractSmallComputerBlockEntity one ? one
                : null;
        final BenchStatePayload.Machine stands = new BenchStatePayload.Machine(nameOf(machine), desk.setting(),
                level.getDayTime(), machine.thermal().clockPercent(), (int) Math.round(machine.drawnWatts()),
                build == null ? 0 : build.psu().wattage(), (int) ThermalModel.THROTTLE_AT, rig != null && rig.draws(),
                small != null && small.tunes(), small != null && small.unlocked());
        return new BenchStatePayload(asked.host(), program, stands, desk.job(), desk.fell(), nerd ? desk.runs()
                : List.of(), marc ? desk.marcs() : List.of(), nerd ? Optional.ofNullable(desk.stress()).map(
                BenchStatePayload.Stress::of) : Optional.empty(), morton ? List.of() : BenchBoard.of(level.getServer(),
                marc ? BenchBoard.THREEDMARC : BenchBoard.NERDBENCH), morton ? desk.index() : List.of(),
                morton ? desk.indexMhz() : List.of(), morton ? MortonFacts.of(level, machine) : List.of(), said);
    }
}
