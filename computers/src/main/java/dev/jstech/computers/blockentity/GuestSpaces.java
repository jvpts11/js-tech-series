/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.machine.MachineServices;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.install.SetupRunner;
import dev.jstech.computers.os.virt.GuestKey;
import dev.jstech.computers.os.virt.GuestVm;
import dev.jstech.computers.os.virt.Hypervisor;
import dev.jstech.computers.os.virt.VirtualHosts;
import dev.jstech.computers.os.virt.ZoneDef;
import dev.jstech.computers.os.virt.Zones;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
 * zone on its CPU shares beside the machine's own. They stop when the guest stops; its files stay, and so does all that
 * was set in its system, until the guest is removed.
 */
final class GuestSpaces {

    private final Map<GuestKey, Space> spaces = new LinkedHashMap<>();
    /*
     * The systems of the guests that are stopped, each as it was left, until it starts again or is removed: by name,
     * which no two of a kind share, since a zone is given another number each time it boots.
     */
    private final Map<RestKey, Resting> resting = new LinkedHashMap<>();
    @Nullable
    private Space focused;
    private long syncedAt = Long.MIN_VALUE;

    /* How often the running guests are compared with the spaces kept, in ticks: once a second. */
    private static final long SYNC_TICKS = 20L;
    private static final String SPACES = "GuestSpaces";
    private static final String RESTING = "GuestsResting";
    private static final String ZONE = "Zone";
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
        if (focused == null && !keeps(machine, key) && machine.getLevel() instanceof ServerLevel level) {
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
     * {@code viewer} has the console of the running guest {@code key} open in their shell window {@code session}, on
     * the screen of the computer {@code at}: what comes out at that console is sent there from now on. False when that
     * guest runs no more.
     */
    <M extends BlockEntity & IOsHost> boolean openConsole(final M machine, final GuestKey key,
                                                          final ServerPlayer viewer, final int session,
                                                          final IHostAddress at) {
        return within(machine, key, () -> {
            if (focused == null || !focused.key().equals(key)) {
                return false;
            }
            focused.terminal().open(viewer, session, at);
            return true;
        });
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
            // The jobs left with a guest are the guest's, run at its own prompt.
            if (!space.jobs().idle(space.console()) && machine.getLevel() instanceof ServerLevel level
                    && machine instanceof IComputerTerminalHost terminal) {
                ran |= within(space.key(), () -> space.jobs().tick(terminal, level,
                        lines -> space.terminal().tell(level, lines)));
            }
            ran |= within(space.key(), space.host()::tick);
            // Its own console: what stands in front of it goes on, and what the programs printed there is sent.
            if (machine.getLevel() instanceof ServerLevel level) {
                within(space.key(), () -> {
                    space.terminal().tick(level);
                    return true;
                });
            }
            // What is being installed in a guest is in the guest's own console, which its machine's tick never sees.
            if (space.console().setup() != null && machine.getLevel() instanceof ServerLevel level) {
                within(space.key(), () -> {
                    SetupRunner.tick(machine, level, machine.hostAddress());
                    return true;
                });
                ran = true;
            }
        }
        return ran;
    }

    /** Stops every guest, as its machine stops: its programs end, and its system is kept for when it starts again. */
    void clear() {
        spaces.values().forEach(this::rest);
        spaces.clear();
    }

    void save(final CompoundTag tag) {
        saveResting(tag);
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
            space.jobs().save(programs);
            one.put(PROGRAMS, programs);
            list.add(one);
        }
        tag.put(SPACES, list);
    }

    <M extends BlockEntity & IOsHost> void load(final CompoundTag tag, final M machine) {
        spaces.clear();
        loadResting(tag);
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
            space.jobs().load(one.getCompound(PROGRAMS));
            spaces.put(key, space);
        }
    }

    private void saveResting(final CompoundTag tag) {
        if (resting.isEmpty()) {
            return;
        }
        final ListTag list = new ListTag();
        resting.forEach((key, guest) -> {
            final CompoundTag one = new CompoundTag();
            one.putBoolean(ZONE, key.zone());
            one.putString(NAME, key.name());
            if (guest.system() != null) {
                one.putString(SYSTEM, guest.system().toString());
            }
            one.put(CONSOLE, guest.console().copy());
            list.add(one);
        });
        tag.put(RESTING, list);
    }

    /* A machine saved before stopped guests were kept has none here, and each starts fresh as it did then. */
    private void loadResting(final CompoundTag tag) {
        resting.clear();
        for (final Tag entry : tag.getList(RESTING, Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) entry;
            resting.put(new RestKey(one.getBoolean(ZONE), one.getString(NAME)), new Resting(
                    one.contains(SYSTEM) ? ResourceLocation.tryParse(one.getString(SYSTEM)) : null,
                    one.getCompound(CONSOLE).copy()));
        }
    }

    /* A guest stops: its programs end and nothing stays before its prompt, and its system is kept as it stands. */
    private void rest(final Space space) {
        space.jobs().clear();
        space.host().programs().stopAll();
        space.console().newSession();
        final CompoundTag console = new CompoundTag();
        space.console().save(console);
        resting.put(new RestKey(space.key().zone(), space.name()), new Resting(space.system(), console));
    }

    /* A guest removed, or a zone uninstalled, takes its system with it: another made of its name starts fresh. */
    private void forgetRemoved(final IOsHost machine) {
        if (resting.isEmpty()) {
            return;
        }
        final Set<RestKey> there = new HashSet<>();
        for (final GuestVm guest : VirtualHosts.guests(machine)) {
            there.add(new RestKey(false, guest.name()));
        }
        for (final ZoneDef zone : Zones.of(machine)) {
            if (zone.state() != ZoneDef.State.CONFIGURED) {
                there.add(new RestKey(true, zone.name()));
            }
        }
        resting.keySet().retainAll(there);
    }

    /*
     * Keeps one space for each guest that runs: a new one for a guest just started, with its root folder made on the
     * machine's disk, and none for a guest that stopped, its programs stopped with it and its system kept.
     */
    private <M extends BlockEntity & IOsHost> void sync(final M machine, final ServerLevel level) {
        final boolean on = machine.isRunning();
        // The stopped ones first: a zone booted again within the second is another number's, and takes its system up.
        spaces.values().removeIf(space -> {
            if (on && runsAs(machine, space)) {
                return false;
            }
            rest(space);
            return true;
        });
        // Its guests are on its system's disk: with no system up there is no telling which of them were removed.
        if (on && machine.installedOsId() != null) {
            forgetRemoved(machine);
        }
        for (final GuestVm guest : on ? VirtualHosts.guests(machine) : List.<GuestVm>of()) {
            if (guest.running()) {
                keep(machine, level, GuestKey.vm(guest.number()), guest.name(),
                        ResourceLocation.tryParse(guest.systemId()));
            }
        }
        for (final ZoneDef zone : on ? Zones.of(machine) : List.<ZoneDef>of()) {
            if (zone.state() == ZoneDef.State.RUNNING) {
                keep(machine, level, GuestKey.zone(zone.number()), zone.name(), null);
            }
        }
        // Worked out here, with no guest in focus, where the machine's own state lists its guests and zones.
        for (final Space space : spaces.values()) {
            space.share = shareOf(machine, space.key());
            space.memoryMb = memoryOf(machine, space.key());
        }
    }

    /*
     * Keeps the space of the running guest {@code key}, called {@code name}: the one there is, or a new one when it has
     * only just started. One another guest left under its number was put to rest before this.
     */
    private <M extends BlockEntity & IOsHost> void keep(final M machine, final ServerLevel level, final GuestKey key,
                                                        final String name, @Nullable final ResourceLocation system) {
        if (!spaces.containsKey(key)) {
            spaces.put(key, open(machine, level, key, name, system));
        }
    }

    /* Whether the guest {@code space} is of still runs, by the number, the name and the system it was opened with. */
    private static boolean runsAs(final IOsHost machine, final Space space) {
        if (space.key().zone()) {
            return Zones.of(machine).stream().anyMatch(zone -> zone.state() == ZoneDef.State.RUNNING
                    && zone.number() == space.key().number() && zone.name().equals(space.name()));
        }
        return VirtualHosts.guests(machine).stream().anyMatch(guest -> guest.running()
                && guest.number() == space.key().number() && guest.name().equals(space.name())
                && Objects.equals(ResourceLocation.tryParse(guest.systemId()), space.system()));
    }

    /* Whether the space kept under {@code key} is the one of the guest that has that number now. */
    private boolean keeps(final IOsHost machine, final GuestKey key) {
        final Space there = spaces.get(key);
        if (there == null) {
            return false;
        }
        if (key.zone()) {
            return Zones.of(machine).stream().anyMatch(zone -> zone.number() == key.number()
                    && zone.name().equals(there.name()));
        }
        return VirtualHosts.guests(machine).stream().anyMatch(guest -> guest.number() == key.number()
                && guest.name().equals(there.name()));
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
        final Resting before = resting.remove(new RestKey(key.zone(), name));
        if (before != null && Objects.equals(before.system(), system)) {
            // Started again, it comes up as it was left, its name, its settings and what is installed on it.
            space.console().load(before.console());
        } else {
            space.console().setChosenHostname(name.toLowerCase(Locale.ROOT));
        }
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

    /* The memory the guest was given, in megabytes: a virtual machine's own, or a zone's ceiling, 0 for none. */
    private static int memoryOf(final IOsHost machine, final GuestKey key) {
        if (key.zone()) {
            for (final ZoneDef zone : Zones.of(machine)) {
                if (zone.number() == key.number()) {
                    return zone.capMb();
                }
            }
            return 0;
        }
        for (final GuestVm guest : VirtualHosts.guests(machine)) {
            if (guest.number() == key.number()) {
                return guest.memoryMb();
            }
        }
        return 0;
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
     * Which stopped guest a system is kept for.
     *
     * @param zone whether it is a Solarix zone rather than a virtual machine
     * @param name its name, its own among its machine's zones or virtual machines
     */
    private record RestKey(boolean zone, String name) {
    }

    /**
     * A stopped guest's system as it was left.
     *
     * @param system  the system it ran, null for a zone, which runs its machine's; another one starts afresh
     * @param console its system's state, as a running guest's is saved
     */
    private record Resting(@Nullable ResourceLocation system, CompoundTag console) {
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
        private final JobTools jobs = new JobTools();
        private final GuestTerminal terminal;
        /* Set once a second with no guest in focus, read by the programs' tick, which runs with the guest in focus. */
        private double share = 1.0;
        /* The memory it was given, in megabytes, 0 for a zone with no ceiling; set with its share. */
        private int memoryMb;

        <M extends BlockEntity & IOsHost> Space(final M machine, final GuestKey key, final String name,
                                                @Nullable final ResourceLocation system, final String root) {
            this.key = key;
            this.name = name;
            this.system = system;
            this.root = root;
            this.host = new ProgramHost(machine, () -> this.share);
            this.terminal = new GuestTerminal(machine, this);
        }

        /** Its console, in the windows its hypervisor's console is open in. */
        GuestTerminal terminal() {
            return terminal;
        }

        int memoryMb() {
            return memoryMb;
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

        /** What the jobs left with the guest are at. */
        JobTools jobs() {
            return jobs;
        }

        MachinePrograms programs() {
            return host.programs();
        }

        MachineServices services() {
            return host.services();
        }
    }
}
