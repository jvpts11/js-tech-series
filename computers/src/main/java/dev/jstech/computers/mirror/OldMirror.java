/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mirror;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.eventlog.NetworkEvents;
import dev.jstech.computers.os.HostScope;
import dev.jstech.computers.os.ProgramVersions;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.sigma.pack.Packed;
import dev.jstech.core.text.LongText;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;

/**
 * The Mirror of a network saved before mirrors were servers of their own: a service of its Mainframe that offered every
 * package there is, with the ones players published kept in the Mainframe itself. Read from such a save, it becomes a
 * Mirror Server on that Mainframe with all of it, so the network installs as it did and nobody's programs are lost.
 *
 * <p>What has not found its place yet (a Mainframe with no system, a full disk, one that keeps no folders) is written
 * back with the Mainframe every time and tried again now and then: it goes to any Mirror Server of the network.
 */
public final class OldMirror {

    private final Map<String, String> shelf = new LinkedHashMap<>();
    private boolean installed;
    /* Whether the network's log was told that what players published waits for a Mirror Server. */
    private boolean told;
    private int wait;

    private static final String INSTALLED = "MirrorInstalled";
    private static final String SHELF = "MirrorShelf";
    private static final String TOLD = "MirrorShelfTold";
    /* The players' repository what they had published goes to when a Mirror Server keeps none. */
    private static final String PLAYERS = "players";
    private static final String SECTION = "sigma";
    /* A little after the Mainframe comes up its network has every machine that is loaded; then once a minute. */
    private static final int FIRST_LOOK = 100;
    private static final int LOOK_EVERY = 1200;
    private static final int MB_SHIFT = 20;
    private static final long DAY_TICKS = 24_000L;

    public OldMirror() {
        this.wait = FIRST_LOOK;
    }

    /** Whether anything of it is still to find its place. */
    public boolean waits() {
        return this.installed || !this.shelf.isEmpty();
    }

    /** On the tick of a Mainframe that runs its network. */
    public void tick(final MainframeBlockEntity mainframe, final ServerLevel level) {
        if (!waits() || --this.wait > 0) {
            return;
        }
        this.wait = LOOK_EVERY;
        final int packages = this.shelf.size();
        if (this.installed && becomesServer(mainframe, level)) {
            this.installed = false;
            mainframe.setChanged();
        }
        if (!this.shelf.isEmpty()) {
            publish(mainframe, level);
        }
        if (this.shelf.size() < packages) {
            this.told = false;
            say(mainframe, level, NetworkEvents.MIRROR_MOVED.with(packages - this.shelf.size()));
        }
        if (!this.shelf.isEmpty() && !this.told) {
            this.told = true;
            say(mainframe, level, NetworkEvents.MIRROR_WAITS.with(this.shelf.size()));
        }
    }

    public void save(final CompoundTag tag) {
        if (this.installed) {
            tag.putBoolean(INSTALLED, true);
        }
        if (!this.shelf.isEmpty()) {
            final CompoundTag packages = new CompoundTag();
            this.shelf.forEach((name, text) -> LongText.put(packages, name, text));
            tag.put(SHELF, packages);
            tag.putBoolean(TOLD, this.told);
        }
    }

    public void load(final CompoundTag tag) {
        this.installed = tag.getBoolean(INSTALLED);
        this.told = tag.getBoolean(TOLD);
        this.shelf.clear();
        final CompoundTag packages = tag.getCompound(SHELF);
        for (final String name : packages.getAllKeys()) {
            this.shelf.put(name, LongText.get(packages, name));
        }
    }

    /* The Mainframe's own disk takes every repository whole, which is what it offered, and the server serving it. */
    private static boolean becomesServer(final MainframeBlockEntity mainframe, final ServerLevel level) {
        final ComputerConsoleState console = mainframe.console();
        if (console == null) {
            return false;
        }
        final boolean filled = mainframe.asItself(() -> {
            final ServerCliComputer shell = new ServerCliComputer(mainframe, level);
            for (final MirrorRepository repository : MirrorRepositories.ALL) {
                final List<MirrorIndex.Entry> all = MirrorRepositories.catalogue(repository);
                if (!all.isEmpty() && !MirrorDisk.add(shell, repository, all,
                        change(level, all.size(), MirrorChange.How.UPLOADED, mainframe.customName()))) {
                    return false;
                }
            }
            return true;
        });
        if (filled) {
            final String program = MirrorServers.PROGRAM.toString();
            console.install(program);
            console.setInstalledVersion(program, ProgramVersions.of(program));
        }
        return filled;
    }

    /* Puts what players had published in a players' repository: this Mainframe's, or the network's first server's. */
    private void publish(final MainframeBlockEntity mainframe, final ServerLevel level) {
        if (MirrorServers.serves(mainframe)) {
            mainframe.asItself(() -> publishOn(new ServerCliComputer(mainframe, level), level));
        } else {
            for (final MirrorServers.Served served : MirrorServers.on(level, mainframe.networkUuid())) {
                served.onIt(level, shell -> publishOn(shell, level));
            }
        }
        mainframe.setChanged();
    }

    private boolean publishOn(final ServerCliComputer shell, final ServerLevel level) {
        MirrorRepository players = MirrorRepositories.player(PLAYERS);
        for (final MirrorRepository there : MirrorDisk.players(shell)) {
            if (MirrorDisk.release(shell, there).publishers().isEmpty()) {
                players = there;
                break;
            }
        }
        MirrorDisk.makePlayer(shell, players, MirrorDisk.Release.OPEN);
        final Map<String, MirrorIndex.Entry> held = MirrorDisk.held(shell, players);
        for (final Map.Entry<String, String> one : new ArrayList<>(this.shelf.entrySet())) {
            // One published again since is the newer: the old one has nothing left to say.
            if (held.containsKey(one.getKey()) || MirrorDisk.publish(shell, players, entry(one.getKey(),
                    one.getValue()), one.getValue(), change(level, 1, MirrorChange.How.PUBLISHED, author(
                    one.getValue())))) {
                this.shelf.remove(one.getKey());
            }
        }
        return this.shelf.isEmpty();
    }

    private static MirrorIndex.Entry entry(final String name, final String packed) {
        final Packed read = Packed.read(packed);
        return new MirrorIndex.Entry(name, read == null ? "" : read.manifest().version(),
                Math.max(1, packed.length() >> MB_SHIFT), SECTION);
    }

    private static String author(final String packed) {
        final Packed read = Packed.read(packed);
        return read == null ? "" : read.manifest().house();
    }

    private static MirrorChange change(final ServerLevel level, final int count, final MirrorChange.How how,
                                       final String from) {
        return new MirrorChange(level.getDayTime() / DAY_TICKS + 1, 0, count, how, from);
    }

    private static void say(final MainframeBlockEntity mainframe, final ServerLevel level, final Text message) {
        NetworkEvents.record(level, mainframe.networkUuid(), EventLevel.INFO, mainframe.nodeUuid(),
                NetworkEvents.machineName(mainframe.customName(), HostScope.MAINFRAME, mainframe.nodeUuid()), message);
    }
}
