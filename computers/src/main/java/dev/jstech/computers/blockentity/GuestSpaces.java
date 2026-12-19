/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.machine.MachineServices;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.virt.GuestKey;
import dev.jstech.computers.os.virt.GuestVm;
import dev.jstech.computers.os.virt.Hypervisor;
import dev.jstech.computers.os.virt.VirtualHosts;
import dev.jstech.computers.os.virt.ZoneDef;
import dev.jstech.computers.os.virt.Zones;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * The guests a machine runs, each a computer of its own (computers/docs/design/virtual-machines.md): every running
 * virtual machine and Solarix zone keeps its own programs and services, its own system's state with its own hostname,
 * and its own files, in a folder of the machine's disk that is the guest's root: {@code /zones/<name>/root} for a zone,
 * as Solaris keeps them, and the hypervisor's own folder for a virtual machine. While a guest is in focus the machine
 * answers as that guest, so what runs and is reached at the guest's address is the guest's own.
 *
 * <p>A guest's programs run on its share of the machine's processors: a virtual machine on its virtual processors, a
 * zone on its CPU shares beside the machine's own. They stop when the guest stops; its files stay.
 */
final class GuestSpaces {

    private final Map<GuestKey, Space> spaces = new LinkedHashMap<>();
    @Nullable
    private Space focused;
    private long syncedAt = Long.MIN_VALUE;

    /* How often the running guests are compared with the spaces kept, in ticks: once a second. */
    private static final long SYNC_TICKS = 20L;
    private static final String SPACES = "GuestSpaces";
    private static final String KEY = "Key";
    private static final String NAME = "Name";
    private static final String SYSTEM = "System";
    private static final String ROOT = "Root";
    private static final String CONSOLE = "Console";
    private static final String PROGRAMS = "Programs";

    /** The guest in focus, which the machine answers as, or null while it answers as itself. */
    @Nullable
    Space focused() {
        return focused;
    }

    /**
     * Runs {@code body} with the guest {@code key} in focus, keeping its space first when the guest has only just
     * started and the once-a-second look has not seen it yet: what reaches a running guest never falls through to its
     * machine.
     */
    <M extends BlockEntity & IOsHost, T> T within(final M machine, final GuestKey key, final Supplier<T> body) {
        if (focused == null && !spaces.containsKey(key) && machine.getLevel() instanceof ServerLevel level) {
            syncedAt = level.getGameTime();
            sync(machine, level);
        }
        return within(key, body);
    }

    /** Runs {@code body} with the guest {@code key} in focus; as the machine itself when that guest runs no more. */
    <T> T within(final GuestKey key, final Supplier<T> body) {
        final Space space = spaces.get(key);
        if (space == null) {
            return body.get();
        }
        final Space previous = focused;
        focused = space;
        try {
            return body.get();
        } finally {
            focused = previous;
        }
    }

    /**
     * Runs every running guest's programs a tick, each with its guest in focus, after keeping one space for each guest
     * that runs; whether any ran. Asked with no guest in focus, as the machine's own state lists its guests.
     */
    <M extends BlockEntity & IOsHost> boolean tick(final M machine) {
        if (machine.getLevel() instanceof ServerLevel level && level.getGameTime() - syncedAt >= SYNC_TICKS) {
            syncedAt = level.getGameTime();
            sync(machine, level);
        }
        boolean ran = false;
        for (final Space space : spaces.values()) {
            ran |= within(space.key(), space.host()::tick);
        }
        return ran;
    }

    /** Lets every guest go, its programs stopped: its machine stopped or left. */
    void clear() {
        for (final Space space : spaces.values()) {
            space.host().programs().stopAll();
        }
        spaces.clear();
    }

    void save(final CompoundTag tag) {
        if (spaces.isEmpty()) {
            return;
        }
        final ListTag list = new ListTag();
        for (final Space space : spaces.values()) {
            final CompoundTag one = new CompoundTag();
            one.put(KEY, space.key().save());
            one.putString(NAME, space.name());
            if (space.system() != null) {
                one.putString(SYSTEM, space.system().toString());
            }
            one.putString(ROOT, space.root());
            final CompoundTag console = new CompoundTag();
            space.console().save(console);
            one.put(CONSOLE, console);
            final CompoundTag programs = new CompoundTag();
            space.host().save(programs);
            one.put(PROGRAMS, programs);
            list.add(one);
        }
        tag.put(SPACES, list);
    }

    <M extends BlockEntity & IOsHost> void load(final CompoundTag tag, final M machine) {
        spaces.clear();
        if (!tag.contains(SPACES)) {
            return;
        }
        for (final Tag entry : tag.getList(SPACES, Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) entry;
            final GuestKey key = GuestKey.load(one.getCompound(KEY));
            if (key == null) {
                continue;
            }
            final Space space = make(machine, key, one.getString(NAME),
                    one.contains(SYSTEM) ? ResourceLocation.tryParse(one.getString(SYSTEM)) : null,
                    one.getString(ROOT));
            space.console().load(one.getCompound(CONSOLE));
            space.host().load(one.getCompound(PROGRAMS));
            spaces.put(key, space);
        }
    }

    /*
     * Keeps one space for each guest that runs: a new one for a guest just started, with its root folder made on the
     * machine's disk, and none for a guest that stopped, its programs stopped with it.
     */
    private <M extends BlockEntity & IOsHost> void sync(final M machine, final ServerLevel level) {
        final Set<GuestKey> running = new LinkedHashSet<>();
        final boolean on = machine.isRunning();
        for (final GuestVm guest : on ? VirtualHosts.guests(machine) : List.<GuestVm>of()) {
            if (guest.running()) {
                final GuestKey key = GuestKey.vm(guest.number());
                running.add(key);
                if (!spaces.containsKey(key)) {
                    spaces.put(key, open(machine, level, key, guest.name(),
                            ResourceLocation.tryParse(guest.systemId())));
                }
            }
        }
        for (final ZoneDef zone : on ? Zones.of(machine) : List.<ZoneDef>of()) {
            if (zone.state() == ZoneDef.State.RUNNING) {
                final GuestKey key = GuestKey.zone(zone.number());
                running.add(key);
                if (!spaces.containsKey(key)) {
                    spaces.put(key, open(machine, level, key, zone.name(), null));
                }
            }
        }
        spaces.values().removeIf(space -> {
            if (running.contains(space.key())) {
                return false;
            }
            space.host().programs().stopAll();
            return true;
        });
        // Worked out here, with no guest in focus, where the machine's own state lists its guests and zones.
        for (final Space space : spaces.values()) {
            space.share = shareOf(machine, space.key());
        }
    }

    /* A space for a guest just started, its root folder made on the machine's disk if it is not there yet. */
    private <M extends BlockEntity & IOsHost> Space open(final M machine, final ServerLevel level, final GuestKey key,
                                                         final String name, @Nullable final ResourceLocation system) {
        final String root = rootOf(machine, key, name);
        if (machine instanceof IComputerTerminalHost terminal) {
            final ServerCliComputer shell = new ServerCliComputer(terminal, level);
            final StringBuilder path = new StringBuilder();
            for (final String part : root.substring(1).split("/")) {
                path.append('/').append(part);
                shell.makeDir(path.toString());
            }
        }
        final Space space = make(machine, key, name, system, root);
        space.console().setChosenHostname(name.toLowerCase(Locale.ROOT));
        return space;
    }

    private static <M extends BlockEntity & IOsHost> Space make(final M machine, final GuestKey key, final String name,
                                                                @Nullable final ResourceLocation system,
                                                                final String root) {
        return new Space(machine, key, name, system, root);
    }

    /* The folder a guest keeps its files in: a zone's zonepath root, or its hypervisor's folder for its images. */
    private static String rootOf(final IOsHost machine, final GuestKey key, final String name) {
        if (key.zone()) {
            return "/zones/" + name + "/root";
        }
        final Hypervisor hypervisor = VirtualHosts.hypervisorOf(machine).orElse(Hypervisor.KVM);
        return switch (hypervisor) {
            case INTEGRITY_VM -> "/var/opt/hpvm/" + name;
            case LOGICAL_DOMAINS -> "/ldoms/" + name;
            case KVM -> "/var/lib/libvirt/images/" + name;
            case CONTAINERS -> "/var/lib/harborer/" + name;
        };
    }

    /*
     * The share of the machine's processors a guest's programs run on: a virtual machine its virtual processors of the
     * machine's cores, a zone its CPU shares beside the machine's own and the other running zones'.
     */
    private static double shareOf(final IOsHost machine, final GuestKey key) {
        if (key.zone()) {
            int total = ZoneDef.DEFAULT_SHARES;
            int own = 0;
            for (final ZoneDef zone : Zones.of(machine)) {
                if (zone.state() == ZoneDef.State.RUNNING) {
                    total += zone.shares();
                    own = zone.number() == key.number() ? zone.shares() : own;
                }
            }
            return own / (double) total;
        }
        for (final GuestVm guest : VirtualHosts.guests(machine)) {
            if (guest.number() == key.number()) {
                return Math.min(1.0, guest.vcpus() / (double) Math.max(1, machine.cpuCores()));
            }
        }
        return 0.0;
    }

    /**
     * One running guest's own state: which guest it is; its name, which is its hostname; its own system, a virtual
     * machine's (null for a zone, which runs its machine's); the folder of the machine's disk its files are in; its
     * system's state (its hostname, what is installed, its settings); its programs and services; and the share of
     * the machine's processors they run on.
     */
    static final class Space {

        private final GuestKey key;
        private final String name;
        @Nullable
        private final ResourceLocation system;
        private final String root;
        private final ComputerConsoleState console = new ComputerConsoleState();
        private final ProgramHost host;
        /* Set once a second with no guest in focus, read by the programs' tick, which runs with the guest in focus. */
        private double share = 1.0;

        <M extends BlockEntity & IOsHost> Space(final M machine, final GuestKey key, final String name,
                                                @Nullable final ResourceLocation system, final String root) {
            this.key = key;
            this.name = name;
            this.system = system;
            this.root = root;
            this.host = new ProgramHost(machine, () -> this.share);
        }

        GuestKey key() {
            return key;
        }

        String name() {
            return name;
        }

        @Nullable
        ResourceLocation system() {
            return system;
        }

        String root() {
            return root;
        }

        ComputerConsoleState console() {
            return console;
        }

        ProgramHost host() {
            return host;
        }

        MachinePrograms programs() {
            return host.programs();
        }

        MachineServices services() {
            return host.services();
        }
    }
}
