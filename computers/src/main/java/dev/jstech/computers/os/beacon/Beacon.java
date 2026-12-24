/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.beacon;

import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.machine.DiskTools;
import dev.jstech.computers.machine.RemoteComputerService;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.disk.DiskReport;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.computers.os.proc.ProcessTable;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;

/**
 * What Beacon scrapes from the network every fifteen seconds (computers/docs/design/programs.md): how many machines
 * answer, the items the network stores, the power the machines draw from the line, each machine's processors, the
 * traffic its programs make, the storage used, and the alerts firing: a machine that stopped, or one running hot.
 */
public final class Beacon {

    /** How hot a machine runs before Beacon fires an alert for it, in degrees. */
    public static final int HOT_CELSIUS = 85;

    /* The most items read for the count, and the share of the traffic that comes in rather than goes out. */
    private static final int MOST_ITEM_ROWS = 4_096;
    private static final int IN_PERCENT = 70;
    private static final int BUSY_PERCENT = 90;

    private Beacon() {
    }

    /** A machine: its name, whether it answers, whether it needs a look, its processors' load and heat. */
    public record MachineRow(String name, boolean up, boolean warn, int cpuPercent, int celsius) {
    }

    /** An alert firing: what it says and whether the machine stopped (rather than running hot). */
    public record Alert(String machine, boolean down, int celsius) {
    }

    /** One scrape of the network. */
    public record Snapshot(int up, int total, long itemsStored, int watts, List<MachineRow> machines,
                           List<Alert> alerts, long storageUsedMb, long storageTotalMb, int inKbps, int outKbps) {

        public Snapshot {
            machines = List.copyOf(machines);
            alerts = List.copyOf(alerts);
        }
    }

    /** Scrapes the network {@code terminal} is on, {@code machine} among it. */
    public static Snapshot scrape(final ServerLevel level, final IOsHost machine,
                                  final IComputerTerminalHost terminal) {
        final Map<String, IOsHost> all = new LinkedHashMap<>();
        all.put(terminal.hostname(), machine);
        // Every machine, each server of a rack on its own; a guest is its machine's work, counted there already.
        for (final Map.Entry<String, NetworkHosts.Host> e : new RemoteComputerService(terminal, level).computers()
                .entrySet()) {
            if (e.getValue().guest() == null) {
                e.getValue().osHost().ifPresent(other -> all.putIfAbsent(e.getKey(), other));
            }
        }
        final long now = level.getGameTime();
        final List<MachineRow> rows = new ArrayList<>();
        final List<Alert> alerts = new ArrayList<>();
        int up = 0;
        int watts = 0;
        int net = 0;
        long used = 0L;
        long total = 0L;
        for (final Map.Entry<String, IOsHost> e : all.entrySet()) {
            final IOsHost m = e.getValue();
            final boolean running = m.isRunning();
            int cpu = 0;
            int celsius = 0;
            if (running) {
                up++;
                for (final LiveProcess process : ProcessTable.of(m, now)) {
                    cpu += process.cpuPermille();
                    net += process.netKbps();
                }
                cpu = Math.min(100, cpu / 10);
                for (final DiskReport.Disk disk : DiskTools.report(m, null).disks()) {
                    total += disk.sizeMb();
                    for (final DiskReport.Part part : disk.parts()) {
                        used += part.usedMb();
                    }
                }
            }
            if (running) {
                watts += lineWatts(m);
                celsius = m.thermal().celsius();
            }
            final boolean hot = celsius >= HOT_CELSIUS;
            rows.add(new MachineRow(e.getKey(), running, hot || cpu >= BUSY_PERCENT, cpu, celsius));
            if (!running) {
                alerts.add(new Alert(e.getKey(), true, 0));
            } else if (hot) {
                alerts.add(new Alert(e.getKey(), false, celsius));
            }
        }
        long items = 0L;
        for (final ICliComputer.StoredItem stored : new ServerCliComputer(terminal, level).query(null, "",
                MOST_ITEM_ROWS)) {
            items += stored.quantity();
        }
        return new Snapshot(up, all.size(), items, watts, rows, alerts, used, total, net * IN_PERCENT / 100,
                net - net * IN_PERCENT / 100);
    }

    /* What the machine takes from the line now: a server in a rack is asked of its rack, as that server alone. */
    private static int lineWatts(final IOsHost machine) {
        return machine.block() instanceof IComputerTerminalHost block ? machine.asItself(block::lineWatts) : 0;
    }
}
