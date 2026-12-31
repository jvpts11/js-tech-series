/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wan;

import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.Locale;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * Sends what a network keeps to a network it is federated with, as a MOVE to another network asks
 * (computers/docs/design/network.md): one Operation on the asking network's Mainframe for each thing sent, each taking
 * its items out of storage as it starts across the line and putting back what the far network had no room for.
 */
@TextHolder
public final class FederatedSends {

    /** How many to send of each thing: all of it. */
    public static final long ALL = -1L;
    private static final TextKey NO_MAINFRAME = TextKey.of("jsc.wan.send.no_mainframe",
            "this network has no Mainframe running to send anything");
    /* No federated network of the name asked for, as every request across a federation says it. */
    static final TextKey NOT_REACHED = TextKey.of("jsc.wan.send.not_reached",
            "this network is federated with no network called %s");
    private static final TextKey NOTHING = TextKey.of("jsc.wan.send.nothing", "nothing is kept here to send");
    private static final TextKey SENDING = TextKey.of("jsc.wan.send.sending",
            "sending %s of %s kinds of thing to %s");
    private static final TextKey SENDING_ONE = TextKey.of("jsc.wan.send.sending_one", "sending %s %s to %s");
    /* Nothing sent: the far network has room for none of it, so nothing left this one. */
    private static final TextKey NO_ROOM = TextKey.of("jsc.wan.send.no_room",
            "Refused: %s has no room for %s (its storage is full). Nothing was moved; the %s %s stay here.");
    /* The same for everything a network keeps, of many kinds. */
    private static final TextKey NO_ROOM_FOR_ANY = TextKey.of("jsc.wan.send.no_room_for_any",
            "Refused: %s has no room for any of it (its storage is full). Nothing was moved.");
    /* The far network's port does not let this one send, and where that is set. */
    private static final TextKey NO_SENDING = TextKey.of("jsc.wan.send.not_allowed",
            "Refused: %s takes no items from %s: its gateway's port %s does not let it. On %s's gateway: "
                    + "borderlink port %s receive on");

    private FederatedSends() {
    }

    /**
     * Sends {@code amount} of each thing the network of {@code home} keeps, or of {@code only} alone when it is given
     * (every variant of it), all of each when {@code amount} is {@link #ALL}, to the network it is federated with
     * called {@code network}: by the name its players gave it, or by its id, whole or short.
     */
    public static ICliComputer.OpResult send(final MainframeBlockEntity home, final String network,
                                             @Nullable final StorageKey only, final long amount,
                                             final OperationPriority priority) {
        final NetworkUuid from = home.networkUuid();
        if (!(home.getLevel() instanceof ServerLevel level) || from == null || !home.isRunning()) {
            return ICliComputer.OpResult.fail(NO_MAINFRAME);
        }
        final FederationPath path = named(level, from, network);
        if (path == null) {
            return ICliComputer.OpResult.fail(NOT_REACHED.with(network));
        }
        final String name = nameOf(level, path.target());
        if (!path.allows(WanRight.SEND)) {
            final int port = path.out().getLast().farPort();
            return ICliComputer.OpResult.fail(NO_SENDING.with(name, nameOf(level, from), port, name, port));
        }
        // The far network's room is read before anything leaves: a network with none is sent nothing at all.
        final MainframeBlockEntity far = DataWires.mainframeOf(level, path.target());
        long items = 0L;
        int kinds = 0;
        long refused = 0L;
        StorageKey refusedKind = null;
        StorageKey sentKind = null;
        for (final Map.Entry<StorageKey, Long> held : NetworkStorage.of(level, from).query().entrySet()) {
            final long count = amount == ALL ? held.getValue() : Math.min(amount, held.getValue());
            if (only != null && !only.id().equals(held.getKey().id()) || count <= 0L) {
                continue;
            }
            // A far network that is not loaded is asked when it is: the Operation waits for it.
            final long room = far == null ? count : FederatedOperation.roomFor(level, far, held.getKey());
            if (room <= 0L) {
                refused += count;
                refusedKind = refusedKind == null ? held.getKey() : refusedKind;
                continue;
            }
            final long sent = Math.min(count, room);
            if (home.submitFederated(FederatedOperation.sendStored(level, path, held.getKey(), sent),
                    priority) != null) {
                items += sent;
                kinds++;
                sentKind = held.getKey();
            }
        }
        if (kinds == 0 && refused > 0L) {
            final String what = refusedKind == null ? "" : refusedKind.displayName().getString();
            return ICliComputer.OpResult.fail(only != null && refusedKind != null
                    ? NO_ROOM.with(name, what, String.format(Locale.ROOT, "%,d", refused), what)
                    : NO_ROOM_FOR_ANY.with(name));
        }
        if (kinds == 0) {
            return ICliComputer.OpResult.fail(NOTHING);
        }
        // One kind is said by its name: "3 of 1 kinds of thing" tells nobody what left.
        return ICliComputer.OpResult.ok(kinds == 1 ? SENDING_ONE.with(items, sentKind.displayName().getString(), name)
                : SENDING.with(items, kinds, name));
    }

    /* The way to the federated network called {@code network}, or null when this one reaches none of that name. */
    @Nullable
    static FederationPath named(final ServerLevel level, final NetworkUuid from, final String network) {
        for (final FederationPath path : WanFederation.of(level).reachable(from, level.getGameTime())) {
            final NetworkUuid target = path.target();
            if (network.equalsIgnoreCase(NetworkNames.of(level.getServer(), target).orElse(""))
                    || network.equalsIgnoreCase(target.asString())
                    || network.equalsIgnoreCase(ShortId.of(target.asString()))) {
                return path;
            }
        }
        return null;
    }

    /**
     * A network as a player knows it, and as a statement names it: by the name its players gave it, else by its short
     * id.
     */
    public static String nameOf(final ServerLevel level, final NetworkUuid network) {
        return NetworkNames.of(level.getServer(), network).orElse(ShortId.of(network.asString()));
    }
}
