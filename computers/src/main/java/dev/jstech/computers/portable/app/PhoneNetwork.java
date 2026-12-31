/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable.app;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.machine.ItemNames;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.computers.portable.PortableDevices;
import dev.jstech.computers.portable.PortableLinks;
import dev.jstech.computers.portable.PortableNetwork;
import dev.jstech.computers.portable.PortableState;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.vm.program.Halt;
import dev.jstech.computers.vm.program.IWorldFunction;
import dev.jstech.computers.vm.program.Values;
import dev.jstech.computers.vm.system.MemberId;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.time.WorldCalendar;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The network as an app on a portable reads it and asks of it (computers/docs/design/wireless.md), by the calls a
 * program on a computer makes: what the network holds, and Pull, Push and Craft, which work as its Network app's
 * buttons do, a Pull coming into the device's own storage and a Push going out of it.
 */
@TextHolder
final class PhoneNetwork {

    static final TextKey NO_NETWORK = TextKey.of("jsc.phone_app.no_network", "this telephone is not on a network");
    static final TextKey ASKED = TextKey.of("jsc.phone_app.asked", "asked the network for it");
    static final TextKey REFUSED = TextKey.of("jsc.phone_app.refused", "the network cannot do that now");
    static final TextKey NO_ITEM = TextKey.of("jsc.phone_app.no_item", "there is no item called %s");

    private final ServerLevel level;
    private final UUID device;

    PhoneNetwork(final ServerLevel level, final UUID device) {
        this.level = level;
        this.device = device;
    }

    /** What answers the call {@code id}, or null when a telephone does not. */
    @Nullable
    IWorldFunction find(final MemberId id) {
        return switch (id.owner()) {
            case "Network" -> network(id.name());
            case "Operations" -> operations(id.name());
            case "Calendar" -> (call, target, with, line) -> calendar(id.name());
            default -> null;
        };
    }

    @Nullable
    private IWorldFunction network(final String name) {
        return switch (name) {
            case "Online" -> (call, target, with, line) -> uuid() != null;
            case "Current" -> (call, target, with, line) -> uuid() == null ? null : ShortId.of(uuid().asString());
            case "Total" -> (call, target, with, line) -> {
                final Map<StorageKey, Long> totals = totals(line);
                final List<StorageKey> found = ItemNames.matching(text(with), totals);
                return found.isEmpty() ? 0L : totals.getOrDefault(found.getFirst(), 0L);
            };
            case "Types" -> (call, target, with, line) -> {
                final Values.ListValue all = new Values.ListValue();
                stock(line).forEach(held -> all.items().add(nameOf(held.getKey())));
                return all;
            };
            case "Stock" -> (call, target, with, line) -> {
                final Values.ListValue all = new Values.ListValue();
                stock(line).forEach(held -> {
                    final Values.Obj made = new Values.Obj("StockInfo");
                    made.set("Item", nameOf(held.getKey()));
                    made.set("Amount", held.getValue());
                    made.set("Id", held.getKey().id());
                    all.items().add(made);
                });
                return all;
            };
            default -> null;
        };
    }

    @Nullable
    private IWorldFunction operations(final String name) {
        return switch (name) {
            case "Pull" -> (call, target, with, line) -> asked(with, line, (state, key, amount) ->
                    PortableNetwork.pull(level, device, state, key, amount, () -> { }));
            case "Push" -> (call, target, with, line) -> asked(with, line, (state, key, amount) ->
                    PortableNetwork.push(level, device, state, key, amount, () -> { }));
            case "Craft" -> (call, target, with, line) -> asked(with, line, (state, key, amount) ->
                    PortableNetwork.make(level, device, state, key, amount, () -> { }));
            default -> null;
        };
    }

    private Object asked(final Object[] with, final int line, final IAsk ask) {
        final Map<StorageKey, Long> totals = totals(line);
        final PortableState state = PortableDevices.get(level.getServer()).find(device);
        final List<StorageKey> found = ItemNames.matching(text(with), totals);
        final long amount = with.length > 1 && with[1] instanceof Number number ? number.longValue() : 0L;
        final boolean taken = !found.isEmpty() && state != null && amount > 0L
                && ask.of(state, found.getFirst(), amount);
        final Values.Obj made = new Values.Obj("AskResult");
        made.set("Ok", taken);
        made.set("Message", (taken ? ASKED.text() : found.isEmpty() ? NO_ITEM.with(text(with)) : REFUSED.text())
                .english());
        made.set("Id", "");
        return made;
    }

    private Object calendar(final String name) {
        final WorldCalendar.Moment now = WorldCalendar.now(level);
        return switch (name) {
            case "Hour" -> now.hour();
            case "Minute" -> now.minute();
            case "DayOfWeek" -> now.dayOfWeek();
            case "DayOfSeason" -> now.dayOfSeason();
            case "Day" -> now.day();
            case "Week" -> now.week();
            case "Year" -> now.year();
            default -> now.season().serializedName();
        };
    }

    /* Everything the network holds; an app asking it of a device on none is stopped, as a program on a computer is. */
    private Map<StorageKey, Long> totals(final int line) {
        final NetworkUuid network = uuid();
        if (network == null) {
            throw new Halt(Halt.Reason.NO_NETWORK, line, NO_NETWORK.text());
        }
        final MainframeBlockEntity mainframe = NetworkLookup.resolveMainframe(level, network);
        return mainframe == null ? Map.of() : NetworkStorage.of(level, network).query();
    }

    @Nullable
    private NetworkUuid uuid() {
        final PortableLinks.Joined joined = PortableLinks.of(level, device);
        return joined == null ? null : joined.network();
    }

    /* What the network holds, the most of it first, as a program on a computer reads it. */
    private List<Map.Entry<StorageKey, Long>> stock(final int line) {
        return totals(line).entrySet().stream().sorted(Map.Entry.<StorageKey, Long>comparingByValue().reversed())
                .toList();
    }

    /* By the names a program on a computer is told, in English whatever its player reads the game in. */
    private static String nameOf(final StorageKey key) {
        return GameText.of(key.displayName()).english();
    }

    private static String text(final Object[] with) {
        return with.length == 0 || with[0] == null ? "" : String.valueOf(with[0]);
    }

    /* Something asked of the network for the device; whether it was taken. */
    @FunctionalInterface
    private interface IAsk {
        boolean of(PortableState state, StorageKey key, long amount);
    }
}
