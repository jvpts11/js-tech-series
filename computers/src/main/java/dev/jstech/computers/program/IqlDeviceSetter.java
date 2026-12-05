/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.NamedPeripheral;
import dev.jstech.computers.integration.create.CreateComputers;
import dev.jstech.computers.integration.create.KineticTable;
import dev.jstech.computers.integration.create.LogisticsUplinkBlockEntity;
import dev.jstech.computers.integration.create.LogisticsUplinks;
import dev.jstech.computers.integration.create.RotationalInterface;
import dev.jstech.computers.integration.create.StationReport;
import dev.jstech.computers.integration.create.TrainTable;
import dev.jstech.computers.machine.IqlStateTables;
import dev.jstech.computers.machine.IqlTables;
import dev.jstech.computers.program.iql.IqlDeviceStatement;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Runs a statement of one of J's Computers' blocks for other mods on the network of the Mainframe that runs it
 * (computers/docs/design/implementation.md, "Create"): a Rotational Interface of a computer of the network driven or
 * reading, the trains the network's Station Monitors watch held or sent on, their journeys pointed elsewhere, an order
 * from Create through a Logistics Uplink, and an uplink's settings.
 */
@TextHolder
public final class IqlDeviceSetter {

    private static final TextKey NO_CREATE = TextKey.of("jsc.service.iql.device_no_create",
            "that is only there with Create");
    private static final TextKey NO_NETWORK = TextKey.of("jsc.service.iql.device_no_network",
            "the Mainframe runs no network");
    private static final TextKey NO_ROTATION = TextKey.of("jsc.service.iql.rotation_none",
            "no Rotational Interface of this network's computers answers to '%s'");
    private static final TextKey DRIVES = TextKey.of("jsc.service.iql.rotation_drives",
            "'%s' drives its shaft at %s RPM, giving %s su");
    private static final TextKey READS = TextKey.of("jsc.service.iql.rotation_reads", "'%s' reads its shaft");
    private static final TextKey NO_TRAINS = TextKey.of("jsc.service.iql.trains_none",
            "no train this network's Station Monitors watch is so");
    private static final TextKey HELD = TextKey.of("jsc.service.iql.trains_held", "%s trains held at their platform");
    private static final TextKey LET_GO = TextKey.of("jsc.service.iql.trains_let_go", "%s trains let go");
    private static final TextKey SENT = TextKey.of("jsc.service.iql.trains_sent",
            "%s trains sent on from their platform");
    private static final TextKey NO_JOURNEYS = TextKey.of("jsc.service.iql.schedule_none",
            "no journey of a schedule this network's Station Monitors watch is so");
    private static final TextKey POINTED = TextKey.of("jsc.service.iql.schedule_pointed",
            "%s journeys go to '%s' now");
    private static final TextKey NO_UPLINK = TextKey.of("jsc.service.iql.uplink_none",
            "no Logistics Uplink of this network answers to '%s'");
    private static final TextKey NO_UPLINKS = TextKey.of("jsc.service.iql.uplink_no_any",
            "this network has no Logistics Uplink");
    private static final TextKey NO_ITEM = TextKey.of("jsc.service.iql.order_no_item", "no item is called '%s'");
    private static final TextKey ORDERED = TextKey.of("jsc.service.iql.order_placed",
            "%s %s ordered from Create, packed for '%s'");
    private static final TextKey NOT_ORDERED = TextKey.of("jsc.service.iql.order_refused",
            "Create took no order for %s through '%s': it needs a Packager with a Stock Link against it");
    private static final TextKey UPLINK_SET = TextKey.of("jsc.service.iql.uplink_set", "'%s' set");

    private IqlDeviceSetter() {
    }

    /** Runs {@code statement} on the Mainframe's network; {@code by} is the job that asked, or IQL typed. */
    public static IqlEngine.Outcome apply(final MainframeBlockEntity mainframe, final IqlDeviceStatement statement,
                                          final String by) {
        if (!CreateComputers.on()) {
            return IqlEngine.Outcome.fail(NO_CREATE.text());
        }
        final NetworkUuid network = mainframe.networkUuid();
        if (!(mainframe.getLevel() instanceof ServerLevel level) || network == null) {
            return IqlEngine.Outcome.fail(NO_NETWORK.text());
        }
        return switch (statement) {
            case IqlDeviceStatement.SetRotation set -> rotation(level, network, set, by);
            case IqlDeviceStatement.UpdateTrains update -> trains(level, network, update);
            case IqlDeviceStatement.UpdateSchedule update -> schedule(level, network, update);
            case IqlDeviceStatement.Order order -> order(level, network, order);
            case IqlDeviceStatement.SetUplink set -> uplink(level, network, set);
        };
    }

    private static IqlEngine.Outcome rotation(final ServerLevel level, final NetworkUuid network,
                                              final IqlDeviceStatement.SetRotation set, final String by) {
        final RotationalInterface found = rotationNamed(level, network, set.target());
        if (found == null) {
            return IqlEngine.Outcome.fail(NO_ROTATION.with(set.target()));
        }
        if (!set.drive()) {
            found.read(by);
            return IqlEngine.Outcome.ok(READS.with(set.target()));
        }
        found.drive(set.rpm(), set.capacity() < 0 ? found.capacity() : set.capacity(), by);
        return IqlEngine.Outcome.ok(DRIVES.with(set.target(), found.targetSpeed(), found.capacity()));
    }

    /** The Rotational Interface of a computer of {@code network} that answers to {@code name}, or null. */
    public static @Nullable RotationalInterface rotationNamed(final ServerLevel level, final NetworkUuid network,
                                                              final String name) {
        for (final AbstractComputerBlockEntity computer : KineticTable.computers(level, network)) {
            final RotationalInterface found = NamedPeripheral.linkedTo(level, computer, name, RotationalInterface::of,
                    RotationalInterface::peripheral);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    private static IqlEngine.Outcome trains(final ServerLevel level, final NetworkUuid network,
                                            final IqlDeviceStatement.UpdateTrains update) {
        int kept = 0;
        for (final TrainTable.Watch watch : TrainTable.watches(level, network)) {
            final StationReport report = watch.monitor().report();
            for (final StationReport.Train train : report.trains()) {
                if (!IqlTables.keeps(update.where(), IqlStateTables.cellsOf(TrainTable.trainRow(watch, report,
                        train)))) {
                    continue;
                }
                kept++;
                if (update.sends()) {
                    watch.monitor().send(train.id());
                } else {
                    watch.monitor().hold(train.id(), Boolean.TRUE.equals(update.held()));
                }
            }
        }
        if (kept == 0) {
            return IqlEngine.Outcome.fail(NO_TRAINS.text());
        }
        return IqlEngine.Outcome.ok((update.sends() ? SENT : Boolean.TRUE.equals(update.held()) ? HELD : LET_GO)
                .with(kept));
    }

    private static IqlEngine.Outcome schedule(final ServerLevel level, final NetworkUuid network,
                                              final IqlDeviceStatement.UpdateSchedule update) {
        final Set<String> pointed = new HashSet<>();
        for (final TrainTable.Watch watch : TrainTable.watches(level, network)) {
            for (final StationReport.Train train : watch.monitor().report().trains()) {
                for (int index = 0; index < train.steps().size(); index++) {
                    final StationReport.Step step = train.steps().get(index);
                    final String journey = train.id() + "#" + step.entry();
                    if (step.travel() && !pointed.contains(journey) && IqlTables.keeps(update.where(),
                            IqlStateTables.cellsOf(TrainTable.scheduleRow(watch, train, index)))
                            && watch.monitor().setDestination(train.id(), step.entry(), update.station())) {
                        pointed.add(journey);
                    }
                }
            }
        }
        if (pointed.isEmpty()) {
            return IqlEngine.Outcome.fail(NO_JOURNEYS.text());
        }
        return IqlEngine.Outcome.ok(POINTED.with(pointed.size(), update.station()));
    }

    private static IqlEngine.Outcome order(final ServerLevel level, final NetworkUuid network,
                                           final IqlDeviceStatement.Order order) {
        final LogisticsUplinkBlockEntity uplink = order.via() != null
                ? LogisticsUplinks.of(level).named(network, order.via())
                : first(LogisticsUplinks.of(level).on(network));
        if (uplink == null) {
            return IqlEngine.Outcome.fail(order.via() != null ? NO_UPLINK.with(order.via()) : NO_UPLINKS.text());
        }
        final StorageKey key = itemNamed(order.item(), uplink);
        if (key == null) {
            return IqlEngine.Outcome.fail(NO_ITEM.with(order.item()));
        }
        final String shown = key.displayName().getString();
        return uplink.order(key, order.amount())
                ? IqlEngine.Outcome.ok(ORDERED.with(order.amount(), shown, uplink.answersTo()))
                : IqlEngine.Outcome.fail(NOT_ORDERED.with(shown, uplink.answersTo()));
    }

    private static IqlEngine.Outcome uplink(final ServerLevel level, final NetworkUuid network,
                                            final IqlDeviceStatement.SetUplink set) {
        final LogisticsUplinkBlockEntity uplink = LogisticsUplinks.of(level).named(network, set.target());
        if (uplink == null) {
            return IqlEngine.Outcome.fail(NO_UPLINK.with(set.target()));
        }
        switch (set.setting()) {
            case KEEP -> uplink.setKeep(set.value());
            case ORDERS -> uplink.setTakesOrders(set.value() != 0);
            case CRAFTS -> uplink.setForCrafts(set.value() != 0);
        }
        return IqlEngine.Outcome.ok(UPLINK_SET.with(uplink.answersTo()));
    }

    /**
     * The item {@code name} stands for: its id ({@code copper_ingot}, {@code minecraft:copper_ingot}), or the name the
     * game shows for one {@code uplink} sees in Create's stock ({@code Copper Ingot}).
     */
    public static @Nullable StorageKey itemNamed(final String name, final LogisticsUplinkBlockEntity uplink) {
        final StorageKey byId = StorageKey.byName(name);
        if (byId != null && byId.isItem()) {
            return byId;
        }
        for (final StorageKey stocked : uplink.createStock().keySet()) {
            if (stocked.displayName().getString().equalsIgnoreCase(name)) {
                return stocked;
            }
        }
        return null;
    }

    private static @Nullable LogisticsUplinkBlockEntity first(final List<LogisticsUplinkBlockEntity> uplinks) {
        return uplinks.isEmpty() ? null : uplinks.getFirst();
    }
}
