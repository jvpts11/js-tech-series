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
import dev.jstech.computers.database.SystemTables;
import dev.jstech.computers.internet.Addresses;
import dev.jstech.computers.internet.Ipv4;
import dev.jstech.computers.internet.NetworkDns;
import dev.jstech.computers.operation.HandLocks;
import dev.jstech.computers.operation.ManualLocking;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The requests a network makes of one it is federated with, each by the right the far network's port grants
 * (computers/docs/design/operations.md, "Between networks"): RECEIVE by the take right, from a network named or the
 * first that holds it in the order of the ports; CRAFT ON NETWORK by the craft right; QUERY and COUNT ON NETWORK by the
 * see right; LOCK ON NETWORK by the take right. SEND is {@link FederatedSends}.
 */
@TextHolder
public final class FederatedRequests {

    private static final TextKey NO_MAINFRAME = TextKey.of("jsc.wan.request.no_mainframe",
            "this network has no Mainframe running to ask another network for anything");
    private static final TextKey NO_TAKING = TextKey.of("jsc.wan.request.no_taking",
            "Refused: %s gives %s no items: its gateway's port %s does not let it. On %s's gateway: "
                    + "borderlink port %s take on");
    private static final TextKey NO_CRAFTING = TextKey.of("jsc.wan.request.no_crafting",
            "Refused: %s crafts nothing for %s: its gateway's port %s does not let it. On %s's gateway: "
                    + "borderlink port %s craft on");
    private static final TextKey NO_CALLING = TextKey.of("jsc.wan.request.no_calling",
            "Refused: %s does not tell %s of its computers: its gateway's port %s does not let it. On %s's gateway: "
                    + "borderlink port %s call on");
    private static final TextKey NO_SEEING = TextKey.of("jsc.wan.request.no_seeing",
            "Refused: %s shows %s none of its stock: its gateway's port %s does not let it. On %s's gateway: "
                    + "borderlink port %s see on");
    private static final TextKey NONE_THERE = TextKey.of("jsc.wan.request.none_there", "%s holds no free %s");
    private static final TextKey NONE_ANYWHERE = TextKey.of("jsc.wan.request.none_anywhere",
            "no network this one is federated with gives it any free %s");
    private static final TextKey NOT_LOADED = TextKey.of("jsc.wan.request.not_loaded",
            "%s is not loaded: nothing can be held there from here until it is");
    private static final TextKey RECEIVING = TextKey.of("jsc.wan.request.receiving", "receiving %s %s from %s");
    private static final TextKey RECEIVING_FROM_MANY = TextKey.of("jsc.wan.request.receiving_from_many",
            "receiving %s %s from the networks that hold it (%s of them)");
    private static final TextKey CRAFTING = TextKey.of("jsc.wan.request.crafting",
            "%s is crafting %s %s, which stay there");
    private static final TextKey NOTHING_MAKES_THERE = TextKey.of("jsc.wan.request.nothing_makes_there",
            "nothing on %s makes %s: it has no pattern or machine recipe for it");
    private static final TextKey LOCKED_THERE = TextKey.of("jsc.wan.request.locked_there", "LOCK held %s %s on %s");

    private FederatedRequests() {
    }

    /**
     * Asks the federated network called {@code network} for {@code amount} of {@code key} ({@link FederatedSends#ALL}
     * for all it holds free), or, when {@code network} is null, the networks that let this one take, in the order of
     * the ports, until the amount is met: each far network plans its half under its own locks and sends the items down
     * the line into {@code into}, spending the hold called {@code spends} there first when one is named.
     */
    public static ICliComputer.OpResult receive(final MainframeBlockEntity home, @Nullable final String network,
                                                final StorageKey key, final long amount, final IDataSink into,
                                                final String spends, final OperationPriority priority) {
        final NetworkUuid from = home.networkUuid();
        if (!(home.getLevel() instanceof ServerLevel level) || from == null || !home.isRunning()) {
            return ICliComputer.OpResult.fail(NO_MAINFRAME);
        }
        final String item = key.displayName().getString();
        if (network != null) {
            final FederationPath path = FederatedSends.named(level, from, network);
            if (path == null) {
                return ICliComputer.OpResult.fail(FederatedSends.NOT_REACHED.with(network));
            }
            final Text refused = refusal(level, from, path, WanRight.TAKE, NO_TAKING);
            if (refused != null) {
                return ICliComputer.OpResult.fail(refused);
            }
            final String name = FederatedSends.nameOf(level, path.target());
            final long free = freeThere(level, path, key, spends);
            final long asked = amount == FederatedSends.ALL ? free : Math.min(amount, free);
            if (asked <= 0L) {
                return ICliComputer.OpResult.fail(NONE_THERE.with(name, item));
            }
            home.submitFederated(FederatedOperation.take(level, path, key, asked, into).spendingThere(spends),
                    priority);
            return ICliComputer.OpResult.ok(RECEIVING.with(asked, item, name));
        }
        long left = amount == FederatedSends.ALL ? Long.MAX_VALUE : amount;
        long asked = 0L;
        int networks = 0;
        for (final FederationPath path : WanFederation.of(level).inPortOrder(from, level.getGameTime())) {
            if (left <= 0L) {
                break;
            }
            if (!path.allows(WanRight.TAKE)) {
                continue;
            }
            final long there = Math.min(left, freeThere(level, path, key, ""));
            if (there <= 0L || home.submitFederated(FederatedOperation.take(level, path, key, there, into),
                    priority) == null) {
                continue;
            }
            left -= there;
            asked += there;
            networks++;
        }
        if (networks == 0) {
            return ICliComputer.OpResult.fail(NONE_ANYWHERE.with(item));
        }
        return ICliComputer.OpResult.ok(RECEIVING_FROM_MANY.with(asked, item, networks));
    }

    /**
     * Has the federated network called {@code network} (the first that lets this one craft there, when null) craft
     * {@code amount} of {@code key}, which stays there.
     */
    public static ICliComputer.OpResult craftThere(final MainframeBlockEntity home, @Nullable final String network,
                                                   final StorageKey key, final long amount,
                                                   final OperationPriority priority) {
        final NetworkUuid from = home.networkUuid();
        if (!(home.getLevel() instanceof ServerLevel level) || from == null || !home.isRunning()) {
            return ICliComputer.OpResult.fail(NO_MAINFRAME);
        }
        final FederationPath path = network != null ? FederatedSends.named(level, from, network)
                : WanFederation.of(level).granting(from, WanRight.CRAFT, level.getGameTime()).stream().findFirst()
                .orElse(null);
        if (path == null) {
            return ICliComputer.OpResult.fail(FederatedSends.NOT_REACHED.with(network == null ? "*" : network));
        }
        final Text refused = refusal(level, from, path, WanRight.CRAFT, NO_CRAFTING);
        if (refused != null) {
            return ICliComputer.OpResult.fail(refused);
        }
        /*
         * A far network that is loaded is asked now whether anything there makes it: answered "is crafting", an order
         * nothing could make failed there a moment later, where whoever asked was not looking.
         */
        final MainframeBlockEntity far = DataWires.mainframeOf(level, path.target());
        if (far != null && !far.anythingMakes(key)) {
            return ICliComputer.OpResult.fail(NOTHING_MAKES_THERE.with(FederatedSends.nameOf(level, path.target()),
                    key.displayName().getString()));
        }
        home.submitFederated(FederatedOperation.craft(level, path, key, Math.max(1L, amount)), priority);
        return ICliComputer.OpResult.ok(CRAFTING.with(FederatedSends.nameOf(level, path.target()), Math.max(1L, amount),
                key.displayName().getString()));
    }

    /**
     * What the federated network called {@code network} holds, as its see right lets this one read it, asked of its
     * Mainframe now; or why it cannot be read.
     */
    public static Stock stockThere(final MainframeBlockEntity home, final String network) {
        final NetworkUuid from = home.networkUuid();
        if (!(home.getLevel() instanceof ServerLevel level) || from == null || !home.isRunning()) {
            return new Stock(Map.of(), NO_MAINFRAME.text());
        }
        final FederationPath path = FederatedSends.named(level, from, network);
        if (path == null) {
            return new Stock(Map.of(), FederatedSends.NOT_REACHED.with(network));
        }
        final Text refused = refusal(level, from, path, WanRight.SEE, NO_SEEING);
        return refused != null ? new Stock(Map.of(), refused)
                : new Stock(NetworkStorage.of(level, path.target()).query(), null);
    }

    /**
     * The computers of the federated network called {@code network}, as its right to call its computers lets this one
     * know them: by their full names, which are what resolves from here, with the address each answers at from outside,
     * its network's own for IPv4 and its own for IPv6; or why they cannot be read.
     */
    public static Hosts hostsThere(final MainframeBlockEntity home, final String network) {
        final NetworkUuid from = home.networkUuid();
        if (!(home.getLevel() instanceof ServerLevel level) || from == null || !home.isRunning()) {
            return new Hosts(List.of(), NO_MAINFRAME.text());
        }
        final FederationPath path = FederatedSends.named(level, from, network);
        if (path == null) {
            return new Hosts(List.of(), FederatedSends.NOT_REACHED.with(network));
        }
        final Text refused = refusal(level, from, path, WanRight.CALL, NO_CALLING);
        if (refused != null) {
            return new Hosts(List.of(), refused);
        }
        final ServerLevel there = DataWires.homeOf(level, path.target());
        final String zone = NetworkDns.zone(level.getServer(), path.target());
        final Text outside = Text.literal(Addresses.publicOf(level.getServer(), path.target()).map(Ipv4::toString)
                .orElse(""));
        final List<Map<String, Text>> rows = new ArrayList<>();
        for (final Map<String, Text> host : SystemTables.rows(there == null ? level : there, path.target(),
                SystemTables.HOSTS_TABLE)) {
            final Map<String, Text> seen = new LinkedHashMap<>(host);
            seen.put("hostname", Text.literal(host.get("hostname").english() + "." + zone));
            seen.put("ipv4", outside);
            rows.add(seen);
        }
        return new Hosts(rows, null);
    }

    /**
     * Holds on the federated network called {@code network} what {@code request} asks for, by the take right: a LOCK in
     * both networks' logs, as asked by {@code by}.
     */
    public static ICliComputer.OpResult lockThere(final MainframeBlockEntity home, final String network,
                                                  final HandLocks.Request request, final String by) {
        final NetworkUuid from = home.networkUuid();
        if (!(home.getLevel() instanceof ServerLevel level) || from == null || !home.isRunning()) {
            return ICliComputer.OpResult.fail(NO_MAINFRAME);
        }
        final FederationPath path = FederatedSends.named(level, from, network);
        if (path == null) {
            return ICliComputer.OpResult.fail(FederatedSends.NOT_REACHED.with(network));
        }
        final Text refused = refusal(level, from, path, WanRight.TAKE, NO_TAKING);
        if (refused != null) {
            return ICliComputer.OpResult.fail(refused);
        }
        final String name = FederatedSends.nameOf(level, path.target());
        final MainframeBlockEntity far = DataWires.mainframeOf(level, path.target());
        if (far == null) {
            return ICliComputer.OpResult.fail(NOT_LOADED.with(name));
        }
        final HandLocks.Taken taken = ManualLocking.lockAcross(home, far, request, by,
                WanTexts.from(FederatedSends.nameOf(level, from)), name);
        final String item = request.key().displayName().getString();
        if (taken.lock() == null) {
            return ICliComputer.OpResult.fail(taken.refusal() == HandLocks.Refusal.ALREADY
                    ? ManualLocking.ALREADY_LOCKED.with(request.name().isBlank() ? item : request.name())
                    : ManualLocking.NOTHING_TO_LOCK.with(item));
        }
        return ICliComputer.OpResult.ok(LOCKED_THERE.with(taken.held(), item, name));
    }

    /* Why the far network's port refuses {@code right}, naming the port to set on its gateway; null if it grants it. */
    @Nullable
    private static Text refusal(final ServerLevel level, final NetworkUuid from, final FederationPath path,
                                final WanRight right, final TextKey says) {
        if (path.allows(right)) {
            return null;
        }
        final String name = FederatedSends.nameOf(level, path.target());
        final int port = path.out().getLast().farPort();
        return says.with(name, FederatedSends.nameOf(level, from), port, name, port);
    }

    /*
     * How much of {@code key} the far end of {@code path} has to give: what is free there, and what the hold called
     * {@code spends} keeps of it; all that is asked for when the far Mainframe is not loaded, which is asked when it
     * is.
     */
    private static long freeThere(final ServerLevel level, final FederationPath path, final StorageKey key,
                                  final String spends) {
        final MainframeBlockEntity far = DataWires.mainframeOf(level, path.target());
        if (far == null) {
            return Long.MAX_VALUE;
        }
        // A lock named, or else the one the far network set aside for this one, is this request's to spend too.
        final HandLocks locks = far.networkIndex().handLocks();
        final String setAside = locks.setAsideFor(FederatedSends.nameOf(level, path.source()), key);
        final String lock = !spends.isEmpty() ? spends : !setAside.isEmpty() ? setAside
                : locks.setAsideFor(ShortId.of(path.source().asString()), key);
        final HandLocks.HandLock held = lock.isEmpty() ? null : locks.named(lock);
        return far.networkIndex().available(key) + (held != null && held.key().equals(key) ? held.amount() : 0L);
    }

    /**
     * What a federated network holds, as this one may read it.
     *
     * @param items   what it holds, by kind; empty when it cannot be read
     * @param refusal why it cannot be read, or null when it can
     */
    public record Stock(Map<StorageKey, Long> items, @Nullable Text refusal) {
    }

    /**
     * The computers of a federated network, as this one may know them.
     *
     * @param rows    each computer, by the columns of the hosts table; empty when they cannot be read
     * @param refusal why they cannot be read, or null when they can
     */
    public record Hosts(List<Map<String, Text>> rows, @Nullable Text refusal) {
    }
}
