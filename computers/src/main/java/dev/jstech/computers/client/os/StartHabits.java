/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.client.HostMemory;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.desktop.StartUsePayload;
import dev.jstech.computers.operation.payload.desktop.StartedPayload;
import dev.jstech.computers.program.StartUse;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * What each computer's Start menu knows of the player here: the programs they start the most, the files they opened
 * last and the programs nobody has started since they were installed. The computer keeps it and sends it as its desktop
 * opens; what the player starts from then on counts here at once and is told to the computer.
 */
public final class StartHabits {

    private final StartUse use = new StartUse();

    /* The player here, whose own is all that is sent. */
    private static final UUID HERE = new UUID(0L, 0L);
    private static final Map<IHostAddress, StartHabits> KNOWN = HostMemory.ofAll();

    private StartHabits() {
    }

    /** The habits of the player here at the computer at {@code host}; nothing yet for one that has not said. */
    static StartHabits at(final IHostAddress host) {
        return KNOWN.computeIfAbsent(host, at -> new StartHabits());
    }

    /** Takes what a computer remembers, as its desktop opens. */
    public static void accept(final StartUsePayload payload) {
        final StartUse use = at(payload.hostPos()).use;
        final Map<String, Integer> started = new LinkedHashMap<>();
        payload.started().forEach(one -> started.put(one.key(), one.times()));
        use.restore(HERE, started, payload.recent());
        use.restoreUnopened(payload.unopened());
    }

    /** The player started the program whose launcher goes by {@code key} on the computer at {@code host}. */
    static void started(final IHostAddress host, final String key) {
        at(host).use.started(HERE, key);
        PacketDistributor.sendToServer(new StartedPayload(host, false, key));
    }

    /** The player opened the file at {@code path} on the computer at {@code host}. */
    static void opened(final IHostAddress host, final String path) {
        at(host).use.opened(HERE, path);
        PacketDistributor.sendToServer(new StartedPayload(host, true, path));
    }

    /** {@code launchers} from the one started the most to the least, those started as often in the order they came. */
    List<Launcher> byUse(final List<Launcher> launchers) {
        final Map<String, Integer> started = use.startedBy(HERE);
        return launchers.stream().sorted(Comparator.comparingInt(
                (Launcher one) -> -started.getOrDefault(one.key(), 0))).toList();
    }

    /** Those of {@code launchers} the player ever started, from the one started the most to the least. */
    List<Launcher> started(final List<Launcher> launchers) {
        final Map<String, Integer> started = use.startedBy(HERE);
        return byUse(launchers).stream().filter(one -> started.containsKey(one.key())).toList();
    }

    /** How many times the player started it. */
    int timesStarted(final Launcher launcher) {
        return use.startedBy(HERE).getOrDefault(launcher.key(), 0);
    }

    /** The files opened last, the latest first. */
    List<String> recent() {
        return use.recentOf(HERE);
    }

    /** Whether the program was installed and nobody has started it since. */
    boolean isNew(final Launcher launcher) {
        return use.unopened().contains(launcher.key());
    }
}
