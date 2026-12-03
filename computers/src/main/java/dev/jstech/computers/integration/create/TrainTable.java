/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.create;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.NamedPeripheral;
import dev.jstech.computers.machine.IqlStateTables;
import dev.jstech.core.jstechseries.network.StateRow;
import dev.jstech.core.jstechseries.network.StateTable;
import dev.jstech.core.jstechseries.network.StateTables;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Create's trains as two tables of the network's language (computers/docs/design/implementation.md, "Create"): the
 * {@code create_trains} table, a row for every train that stops at a station a Station Monitor of a computer of the
 * network stands against, and the {@code create_schedule} table, a row for every card of each one's schedule. An
 * {@code UPDATE create_trains} holds a train at its platform or sends it on, and an {@code UPDATE create_schedule}
 * points a journey at another station.
 */
@TextHolder
public final class TrainTable {

    /** The trains' table's id's path, how a query names it. */
    public static final String TRAINS = "create_trains";
    /** The schedules' table's id's path. */
    public static final String SCHEDULE = "create_schedule";
    public static final String TRAIN = "train";
    public static final String STATION = "station";
    public static final String AT_PLATFORM = "at_platform";
    public static final String DESTINATION = "destination";
    public static final String ETA = "eta";
    public static final String CARRIAGES = "carriages";
    public static final String ITEMS = "items";
    public static final String FLUID = "fluid";
    public static final String CARGO = "cargo";
    public static final String PASSENGERS = "passengers";
    public static final String HELD = "held";
    public static final String WAITING = "waiting";
    public static final String STEP = "step";
    public static final String ENTRY = "entry";
    public static final String KIND = "kind";
    public static final String WHAT = "what";
    public static final String CURRENT = "current";
    public static final String DONE = "done";

    static final TextKey TRAINS_TITLE = TextKey.of("jsc.create.table.trains", "Create's trains");
    static final TextKey SCHEDULE_TITLE = TextKey.of("jsc.create.table.schedule", "Create's train schedules");
    static final TextKey COLUMN_TRAIN = TextKey.of("jsc.create.column.train", "Train");
    static final TextKey COLUMN_STATION = TextKey.of("jsc.create.column.station", "Station");
    static final TextKey COLUMN_AT_PLATFORM = TextKey.of("jsc.create.column.at_platform", "At the platform");
    static final TextKey COLUMN_DESTINATION = TextKey.of("jsc.create.column.destination", "Destination");
    static final TextKey COLUMN_ETA = TextKey.of("jsc.create.column.eta", "Arrives in");
    static final TextKey COLUMN_CARRIAGES = TextKey.of("jsc.create.column.carriages", "Carriages");
    static final TextKey COLUMN_ITEMS = TextKey.of("jsc.create.column.items", "Items");
    static final TextKey COLUMN_FLUID = TextKey.of("jsc.create.column.fluid", "Fluid");
    static final TextKey COLUMN_CARGO = TextKey.of("jsc.create.column.cargo", "Cargo");
    static final TextKey COLUMN_PASSENGERS = TextKey.of("jsc.create.column.passengers", "Passengers");
    static final TextKey COLUMN_HELD = TextKey.of("jsc.create.column.held", "Held");
    static final TextKey COLUMN_WAITING = TextKey.of("jsc.create.column.waiting", "Waiting for");
    static final TextKey COLUMN_STEP = TextKey.of("jsc.create.column.step", "Step");
    static final TextKey COLUMN_ENTRY = TextKey.of("jsc.create.column.entry", "Entry");
    static final TextKey COLUMN_KIND = TextKey.of("jsc.create.column.kind", "Kind");
    static final TextKey COLUMN_WHAT = TextKey.of("jsc.create.column.what", "What");
    static final TextKey COLUMN_CURRENT = TextKey.of("jsc.create.column.current", "Current");
    static final TextKey COLUMN_DONE = TextKey.of("jsc.create.column.done", "Done");

    private static volatile @Nullable StateTable trains;
    private static volatile @Nullable StateTable schedule;

    private TrainTable() {
    }

    /** Declares both tables and where their rows come from, while the game loads, when Create is met. */
    static void declare() {
        final StateTable declaredTrains = StateTables.declare(StateTable.builder(
                        ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, TRAINS), TRAINS_TITLE)
                .text(TRAIN, COLUMN_TRAIN)
                .text(STATION, COLUMN_STATION)
                .flag(AT_PLATFORM, COLUMN_AT_PLATFORM)
                .text(DESTINATION, COLUMN_DESTINATION)
                .number(ETA, COLUMN_ETA, "s")
                .number(CARRIAGES, COLUMN_CARRIAGES, "")
                .number(ITEMS, COLUMN_ITEMS, "")
                .number(FLUID, COLUMN_FLUID, "mB")
                .text(CARGO, COLUMN_CARGO)
                .number(PASSENGERS, COLUMN_PASSENGERS, "")
                .flag(HELD, COLUMN_HELD)
                .text(WAITING, COLUMN_WAITING)
                .build());
        final StateTable declaredSchedule = StateTables.declare(StateTable.builder(
                        ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, SCHEDULE), SCHEDULE_TITLE)
                .text(TRAIN, COLUMN_TRAIN)
                .number(STEP, COLUMN_STEP, "")
                .number(ENTRY, COLUMN_ENTRY, "")
                .text(KIND, COLUMN_KIND)
                .text(WHAT, COLUMN_WHAT)
                .flag(CURRENT, COLUMN_CURRENT)
                .flag(DONE, COLUMN_DONE)
                .build());
        trains = declaredTrains;
        schedule = declaredSchedule;
        IqlStateTables.rowsFrom(declaredTrains, TrainTable::trainRows);
        IqlStateTables.rowsFrom(declaredSchedule, TrainTable::scheduleRows);
    }

    /** Every Station Monitor linked to a computer of {@code network}, with the computer it hangs from. */
    public static List<Watch> watches(final ServerLevel level, final NetworkUuid network) {
        final List<Watch> watches = new ArrayList<>();
        for (final AbstractComputerBlockEntity computer : KineticTable.computers(level, network)) {
            for (final StationMonitorBlockEntity monitor : NamedPeripheral.allLinkedTo(level, computer,
                    StationMonitorBlockEntity::of)) {
                watches.add(new Watch(computer, monitor));
            }
        }
        return watches;
    }

    /** The {@code create_trains} row of {@code train} as {@code watch} sees it; only while the table is there. */
    public static StateRow trainRow(final Watch watch, final StationReport report, final StationReport.Train train) {
        final StateTable declared = trains;
        if (declared == null) {
            throw new IllegalStateException("the create_trains table is only there with Create");
        }
        return new StateRow.Writer(declared)
                .set(TRAIN, train.name())
                .set(STATION, report.station())
                .set(AT_PLATFORM, train.atPlatform())
                .set(DESTINATION, train.destination())
                .set(ETA, train.etaTicks() < 0 ? -1 : train.etaTicks() / 20.0)
                .set(CARRIAGES, train.carriages())
                .set(ITEMS, train.items())
                .set(FLUID, train.fluidMb())
                .set(CARGO, train.cargo())
                .set(PASSENGERS, train.passengers())
                .set(HELD, train.held())
                .set(WAITING, train.waiting())
                .done(watch.computer().nodeUuid(), watch.monitor().getBlockPos().asLong());
    }

    /** The {@code create_schedule} row of the card {@code index} of {@code train}; only while the table is there. */
    public static StateRow scheduleRow(final Watch watch, final StationReport.Train train, final int index) {
        final StateTable declared = schedule;
        if (declared == null) {
            throw new IllegalStateException("the create_schedule table is only there with Create");
        }
        final StationReport.Step step = train.steps().get(index);
        return new StateRow.Writer(declared)
                .set(TRAIN, train.name())
                .set(STEP, index + 1)
                .set(ENTRY, step.entry() + 1)
                .set(KIND, step.travel() ? "travel" : "wait")
                .set(WHAT, step.what())
                .set(CURRENT, step.current())
                .set(DONE, step.done())
                .done(watch.computer().nodeUuid(), watch.monitor().getBlockPos().asLong());
    }

    /* Each train as each monitor's station sees it: a train stopping at two watched stations has a row at each. */
    private static List<StateRow> trainRows(final ServerLevel level, final NetworkUuid network) {
        final List<StateRow> rows = new ArrayList<>();
        for (final Watch watch : watches(level, network)) {
            final StationReport report = watch.monitor().report();
            for (final StationReport.Train train : report.trains()) {
                rows.add(trainRow(watch, report, train));
            }
        }
        return rows;
    }

    /* Each train's schedule once, by the first monitor that sees it. */
    private static List<StateRow> scheduleRows(final ServerLevel level, final NetworkUuid network) {
        final List<StateRow> rows = new ArrayList<>();
        final Set<UUID> listed = new HashSet<>();
        for (final Watch watch : watches(level, network)) {
            for (final StationReport.Train train : watch.monitor().report().trains()) {
                if (!listed.add(train.id())) {
                    continue;
                }
                for (int index = 0; index < train.steps().size(); index++) {
                    rows.add(scheduleRow(watch, train, index));
                }
            }
        }
        return rows;
    }

    /** A Station Monitor and the computer it hangs from. */
    public record Watch(AbstractComputerBlockEntity computer, StationMonitorBlockEntity monitor) {
    }
}
