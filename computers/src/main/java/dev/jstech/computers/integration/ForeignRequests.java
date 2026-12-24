/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.integration.create.LogisticsUplinkBlockEntity;
import dev.jstech.computers.integration.create.LogisticsUplinks;
import dev.jstech.computers.operation.OperationStatements;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.program.IqlDeviceSetter;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.iql.IqlPlace;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * SEND, RECEIVE and QUERY with another mod's network joined to ours (computers/docs/design/operations.md, "Between
 * networks"): Applied Energistics 2's and Refined Storage's through the bridge nearest the Mainframe, or nearest the
 * position written after VIA; Create's logistics through a Logistics Uplink, the first on the network or the one named
 * after VIA. Only our side logs them.
 */
@TextHolder
public final class ForeignRequests {

    private static final TextKey NO_MAINFRAME = TextKey.of("jsc.foreign.request.no_mainframe",
            "this network has no Mainframe running to reach another mod's network");
    private static final TextKey NOT_JOINED = TextKey.of("jsc.foreign.request.not_joined",
            "this network is joined to no %s network");
    private static final TextKey NO_UPLINK = TextKey.of("jsc.foreign.request.no_uplink",
            "this network has no Logistics Uplink called %s");
    private static final TextKey SENT = TextKey.of("jsc.foreign.request.sent", "sent %s %s to %s");
    private static final TextKey NOT_SENT = TextKey.of("jsc.foreign.request.not_sent",
            "%s took none of %s: it has no room for it, or this network holds none free");
    private static final TextKey RECEIVED = TextKey.of("jsc.foreign.request.received", "received %s %s from %s");
    private static final TextKey NOT_RECEIVED = TextKey.of("jsc.foreign.request.not_received",
            "%s gave none of %s: it holds none, or this network has no room for it");
    private static final TextKey ORDERED = TextKey.of("jsc.foreign.request.ordered",
            "ordered %s %s from Create, packed for %s's address");
    private static final TextKey NOT_ORDERED = TextKey.of("jsc.foreign.request.not_ordered",
            "Create took no order for %s: its logistics hold none, or %s is not linked");
    private static final TextKey PACKED = TextKey.of("jsc.foreign.request.packed",
            "packed %s %s for Create, addressed to %s");
    private static final TextKey NO_ADDRESS = TextKey.of("jsc.foreign.request.no_address", "no address");
    private static final TextKey NOT_PACKED = TextKey.of("jsc.foreign.request.not_packed",
            "%s packed none of %s: its Packager is busy or not linked, or this network holds none free");
    private static final TextKey NOT_INTO_A_SERVER = TextKey.of("jsc.foreign.request.not_into_a_server",
            "what comes from another mod's network goes into this network's storage, not into one server");
    private static final TextKey ARRIVES = TextKey.of("jsc.foreign.request.arrives",
            "Ordered from Create: it comes by package to %s");

    private ForeignRequests() {
    }

    /** Sends {@code amount} of {@code key} (all that is free, with {@code all}) to the network {@code place} names. */
    public static ICliComputer.OpResult send(final MainframeBlockEntity home, final IqlPlace place,
                                             final StorageKey key, final long amount, final boolean all) {
        final NetworkUuid network = home.networkUuid();
        if (!(home.getLevel() instanceof ServerLevel level) || network == null || !home.isRunning()) {
            return ICliComputer.OpResult.fail(NO_MAINFRAME);
        }
        if (place.kind() == IqlPlace.Kind.CREATE) {
            return pack(level, home, network, place, key, all ? home.networkIndex().available(key) : amount);
        }
        final IForeignGrid grid = grid(level, home, place);
        if (grid == null) {
            return ICliComputer.OpResult.fail(NOT_JOINED.with(shown(place)));
        }
        final long asked = all ? home.networkIndex().available(key) : amount;
        final long sent = asked <= 0L ? 0L : grid.give(key, asked);
        final String item = key.displayName().getString();
        record(home, OperationRecord.TYPE_SEND, key, asked, sent, shown(place), null);
        return sent > 0L ? ICliComputer.OpResult.ok(SENT.with(sent, item, shown(place)))
                : ICliComputer.OpResult.fail(NOT_SENT.with(shown(place), item));
    }

    /**
     * Asks the network {@code place} names for {@code amount} of {@code key} ({@code all} it holds, with {@code all}),
     * into this network's storage: at once from AE2 and RS, by a package from Create.
     *
     * @param into the server it was asked into, which another mod's network cannot fill; empty for the storage
     */
    public static ICliComputer.OpResult receive(final MainframeBlockEntity home, final IqlPlace place,
                                                final String item, final long amount, final boolean all,
                                                final String into) {
        final NetworkUuid network = home.networkUuid();
        if (!(home.getLevel() instanceof ServerLevel level) || network == null || !home.isRunning()) {
            return ICliComputer.OpResult.fail(NO_MAINFRAME);
        }
        if (!into.isEmpty()) {
            return ICliComputer.OpResult.fail(NOT_INTO_A_SERVER);
        }
        if (place.kind() == IqlPlace.Kind.CREATE) {
            return order(level, home, network, place, item, amount, all);
        }
        final IForeignGrid grid = grid(level, home, place);
        final StorageKey key = StorageKey.byName(item);
        if (grid == null || key == null) {
            return ICliComputer.OpResult.fail(NOT_JOINED.with(shown(place)));
        }
        final long asked = all ? grid.held().getOrDefault(key, 0L) : amount;
        final long came = asked <= 0L ? 0L : grid.take(key, asked);
        final String shown = key.displayName().getString();
        record(home, OperationRecord.TYPE_RECEIVE, key, asked, came, shown(place), null);
        return came > 0L ? ICliComputer.OpResult.ok(RECEIVED.with(came, shown, shown(place)))
                : ICliComputer.OpResult.fail(NOT_RECEIVED.with(shown(place), shown));
    }

    /** What the network {@code place} names holds, as it was last read; null when this network is joined to none. */
    @Nullable
    public static Map<StorageKey, Long> stock(final MainframeBlockEntity home, final IqlPlace place) {
        final NetworkUuid network = home.networkUuid();
        if (!(home.getLevel() instanceof ServerLevel level) || network == null) {
            return null;
        }
        if (place.kind() == IqlPlace.Kind.CREATE) {
            final LogisticsUplinkBlockEntity uplink = uplink(level, network, place);
            return uplink == null ? null : uplink.createStock();
        }
        final IForeignGrid grid = grid(level, home, place);
        return grid == null ? null : grid.held();
    }

    /** Why the network {@code place} names cannot be reached: this network is joined to none of that mod's. */
    public static Text notJoined(final IqlPlace place) {
        return NOT_JOINED.with(shown(place));
    }

    /** How a player names the network {@code place} is: the mod's word for it. */
    public static String shown(final IqlPlace place) {
        return switch (place.kind()) {
            case AE2 -> "AE2";
            case RS -> "Refined Storage";
            case CREATE -> "Create";
            default -> "";
        };
    }

    /* A RECEIVE from Create: an order placed through the uplink, for all its logistics hold with {@code all}. */
    private static ICliComputer.OpResult order(final ServerLevel level, final MainframeBlockEntity home,
                                               final NetworkUuid network, final IqlPlace place, final String item,
                                               final long amount, final boolean all) {
        final LogisticsUplinkBlockEntity uplink = uplink(level, network, place);
        if (uplink == null) {
            return ICliComputer.OpResult.fail(place.via().isEmpty() ? NOT_JOINED.with(shown(place))
                    : NO_UPLINK.with(place.via()));
        }
        final StorageKey key = IqlDeviceSetter.itemNamed(item, uplink);
        if (key == null) {
            return ICliComputer.OpResult.fail(NOT_ORDERED.with(item, uplink.answersTo()));
        }
        final long asked = all ? uplink.createStock().getOrDefault(key, 0L) : Math.max(1L, amount);
        final String shown = key.displayName().getString();
        if (asked <= 0L || !uplink.order(key, asked)) {
            return ICliComputer.OpResult.fail(NOT_ORDERED.with(shown, uplink.answersTo()));
        }
        record(home, OperationRecord.TYPE_RECEIVE, key, asked, 0L, shown(place),
                OperationFailure.of(ARRIVES, uplink.answersTo()));
        return ICliComputer.OpResult.ok(ORDERED.with(asked, shown, uplink.answersTo()));
    }

    /*
     * A SEND to Create: the uplink's Packager packs it out of this network, and only this network, for the address
     * after ADDRESS, or for none, and Create's logistics carry the packages from there.
     */
    private static ICliComputer.OpResult pack(final ServerLevel level, final MainframeBlockEntity home,
                                              final NetworkUuid network, final IqlPlace place, final StorageKey key,
                                              final long amount) {
        final LogisticsUplinkBlockEntity uplink = uplink(level, network, place);
        if (uplink == null) {
            return ICliComputer.OpResult.fail(place.via().isEmpty() ? NOT_JOINED.with(shown(place))
                    : NO_UPLINK.with(place.via()));
        }
        final String shown = key.displayName().getString();
        final long packed = amount <= 0L ? 0L : uplink.send(key, amount, place.address());
        record(home, OperationRecord.TYPE_SEND, key, amount, packed, shown(place), null);
        return packed > 0L ? ICliComputer.OpResult.ok(PACKED.with(packed, shown, place.address().isEmpty()
                ? NO_ADDRESS.text() : Text.literal(place.address())))
                : ICliComputer.OpResult.fail(NOT_PACKED.with(uplink.answersTo(), shown));
    }

    @Nullable
    private static LogisticsUplinkBlockEntity uplink(final ServerLevel level, final NetworkUuid network,
                                                     final IqlPlace place) {
        if (!place.via().isEmpty()) {
            return LogisticsUplinks.of(level).named(network, place.via());
        }
        final List<LogisticsUplinkBlockEntity> all = LogisticsUplinks.of(level).on(network);
        return all.isEmpty() ? null : all.getFirst();
    }

    /* The other network of that mod through the bridge nearest the position after VIA, or nearest the Mainframe. */
    @Nullable
    private static IForeignGrid grid(final ServerLevel level, final MainframeBlockEntity home, final IqlPlace place) {
        final String mod = place.kind() == IqlPlace.Kind.AE2 ? IForeignGrid.AE2 : IForeignGrid.REFINED;
        final BlockPos near = place.via().isEmpty() ? home.getBlockPos() : position(place.via(), home.getBlockPos());
        return ForeignGrids.of(level).nearest(home.networkUuid(), mod, near, level.getGameTime());
    }

    /* A position written as "x, y, z", or {@code otherwise} for anything else. */
    private static BlockPos position(final String written, final BlockPos otherwise) {
        final String[] parts = written.split(",");
        if (parts.length != 3) {
            return otherwise;
        }
        try {
            return new BlockPos(Integer.parseInt(parts[0].strip()), Integer.parseInt(parts[1].strip()),
                    Integer.parseInt(parts[2].strip()));
        } catch (final NumberFormatException notAPosition) {
            return otherwise;
        }
    }

    private static void record(final MainframeBlockEntity home, final byte type, final StorageKey key,
                               final long requested, final long moved, final String there,
                               @Nullable final OperationFailure note) {
        final OperationRecord made = new OperationRecord(UUID.randomUUID(), type, key, requested, moved,
                moved > 0L || note != null ? OperationRecord.STATUS_COMPLETED : OperationRecord.STATUS_FAILED,
                OperationPriority.DEFAULT, List.of(), List.of(), 0L, 0L, note == null ? OperationFailure.NONE : note,
                "", there, "");
        final String statement = OperationStatements.current();
        home.recordOperation(statement == null || statement.isBlank() ? made : made.withQuery(statement));
    }
}
