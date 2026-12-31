/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.api.JsComputersApi;
import dev.jstech.computers.machine.MachineJournals;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.os.HeldGuests;
import dev.jstech.computers.os.OpenWindow;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.RamLedger;
import dev.jstech.computers.os.SystemProcesses;
import dev.jstech.computers.os.WindowKeys;
import dev.jstech.computers.os.crash.CrashCause;
import dev.jstech.computers.os.crash.CrashPages;
import dev.jstech.computers.os.crash.OomKiller;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.IntSupplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * A kernel with an out-of-memory killer on one machine: what it ends when the memory runs out, and what it remembers
 * of the run it is on.
 *
 * <p>The services it ends stay down until the machine starts over, as one the real killer took does until it is
 * started again; the lines it logs are kept for {@code dmesg}, the last of them only, as a kernel's ring of messages
 * keeps. Both belong to the run: a machine that starts over begins with every service up and an empty log.
 */
final class MachineOom {

    private final Set<ResourceLocation> stopped = new LinkedHashSet<>();
    private final List<String> logged = new ArrayList<>();

    /** The most lines kept; older ones fall off, as from a kernel's ring of messages. */
    private static final int MOST_LINES = 64;
    /** A kernel keeps fifteen characters of a process's name. */
    private static final int COMM_LENGTH = 15;
    private static final String KEY = "OutOfMemory";
    private static final String STOPPED = "Stopped";
    private static final String LOGGED = "Logged";

    /** Whether that service was ended in this run, by the killer or by a signal sent to its process. */
    boolean stopped(final ResourceLocation service) {
        return stopped.contains(service);
    }

    /** Ends that service for the rest of the run, as a signal sent to its process does. */
    void stop(final ResourceLocation service) {
        stopped.add(service);
    }

    /** Starts that service again, as its administrator does from the machine's console. */
    void start(final ResourceLocation service) {
        stopped.remove(service);
    }

    /** What the kernel logged in this run about the memory, oldest first. */
    List<String> logged() {
        return List.copyOf(logged);
    }

    /** The machine starts over: every service comes back and the log begins again. */
    void reset() {
        stopped.clear();
        logged.clear();
    }

    /**
     * Makes room on {@code machine}, running {@code system}, for {@code needMb} more: the heaviest window, program or
     * service is ended, then the next, until it fits, and each is logged as the kernel logs it. When everything that
     * could be ended has been and it still does not fit, the kernel panics, naming {@code asking} as the program that
     * asked last.
     *
     * @param upFor how long the system has been up, in ticks, which the Linux kernel stamps on its lines
     * @param pids where a number comes from for whatever the kernel names that has none of its own
     * @return whether the room was made; false when the kernel panicked instead
     */
    boolean makeRoom(final IKernelHost machine, final ServerLevel level, final OsDef system, final String asking,
                     final int needMb, final long upFor, final IntSupplier pids) {
        final OomKiller.Plan plan = OomKiller.plan(machine.ramLedger(), needMb);
        if (plan.victims().isEmpty() && plan.fits()) {
            return true;
        }
        final List<CrashPages.Victim> victims = new ArrayList<>();
        final List<String> lines = new ArrayList<>();
        for (final RamLedger.Entry entry : plan.victims()) {
            final CrashPages.Victim victim = new CrashPages.Victim(pid(entry, pids), comm(entry), entry.mb());
            victims.add(victim);
            lines.add(CrashPages.killLine(system.platform(), upFor, victim));
        }
        final Ended ended = end(machine, plan.victims(), level.getGameTime());
        log(lines);
        MachineJournals.kernel(machine, lines);
        machine.setChanged();
        if (!plan.fits()) {
            machine.crash(CrashCause.MEMORY, CrashPages.Moment.memory(asking, pids.getAsInt(), victims));
            return false;
        }
        machine.memoryFreed(level, lines, ended.windows(), ended.front());
        return true;
    }

    /**
     * Ends what the player chose to force quit when the machine ran out of memory, as Quince's later systems let them
     * choose (computers/docs/design/quince.md): each window, program or service named, and nothing else.
     */
    void forceQuit(final IKernelHost machine, final ServerLevel level, final List<RamLedger.Entry> chosen) {
        final List<RamLedger.Entry> endable = new ArrayList<>();
        for (final RamLedger.Entry entry : chosen) {
            if (OomKiller.killable(entry)) {
                endable.add(entry);
            }
        }
        if (endable.isEmpty()) {
            return;
        }
        final Ended ended = end(machine, endable, level.getGameTime());
        machine.setChanged();
        machine.memoryFreed(level, List.of(), ended.windows(), ended.front());
    }

    /** Writes the run's memory down under a key of its own in {@code tag}. */
    void save(final CompoundTag tag) {
        final CompoundTag own = new CompoundTag();
        final ListTag services = new ListTag();
        for (final ResourceLocation id : stopped) {
            services.add(StringTag.valueOf(id.toString()));
        }
        own.put(STOPPED, services);
        final ListTag lines = new ListTag();
        for (final String line : logged) {
            lines.add(StringTag.valueOf(line));
        }
        own.put(LOGGED, lines);
        tag.put(KEY, own);
    }

    void load(final CompoundTag tag) {
        reset();
        final CompoundTag own = tag.getCompound(KEY);
        for (final Tag one : own.getList(STOPPED, Tag.TAG_STRING)) {
            final ResourceLocation id = ResourceLocation.tryParse(one.getAsString());
            if (id != null) {
                stopped.add(id);
            }
        }
        for (final Tag one : own.getList(LOGGED, Tag.TAG_STRING)) {
            logged.add(one.getAsString());
        }
    }

    /*
     * Ends each of those entries: a window closes, a program stops, a service stays down for the run, and a language's
     * runtime takes every program it runs with it. Answers the windows closed and the terminals whose program in front
     * was among what ended.
     */
    private Ended end(final IKernelHost machine, final List<RamLedger.Entry> entries, final long now) {
        final MachinePrograms programs = machine.programs();
        final List<String> windows = new ArrayList<>();
        final List<OpenWindow> open = new ArrayList<>(machine.openWindows());
        final Set<Integer> front = new LinkedHashSet<>();
        for (final RamLedger.Entry entry : entries) {
            switch (entry.kind()) {
                case WINDOW -> {
                    if (removeLatest(open, entry.key())) {
                        windows.add(entry.key());
                    }
                }
                case PROCESS -> front.addAll(endProcess(machine, programs, entry, now));
                case SERVICE -> {
                    final ResourceLocation id = ResourceLocation.tryParse(entry.key());
                    if (id != null && JsComputersApi.languages().get(id) != null) {
                        // A language's runtime is in memory for the programs it runs, so ending it ends them all.
                        if (programs != null) {
                            front.addAll(programs.frontTerminals());
                            programs.stopAll();
                        }
                    } else if (id != null) {
                        stopped.add(id);
                    }
                }
                default -> {
                }
            }
        }
        if (!windows.isEmpty()) {
            machine.setOpenWindows(open);
        }
        return new Ended(windows, front);
    }

    /*
     * Ends one process: a player's program, by its number; or, by its key, a guest, which stops, or what another mod's
     * program does on the machine, which stays down for the run as a service does. The terminals it stood in front of.
     */
    private List<Integer> endProcess(final IKernelHost machine, @Nullable final MachinePrograms programs,
                                     final RamLedger.Entry entry, final long now) {
        if (entry.key().isEmpty()) {
            final List<Integer> front = programs == null ? List.of() : programs.frontedBy(entry.id());
            if (programs != null) {
                programs.stopFallen(entry.id());
            }
            return front;
        }
        final ResourceLocation work = ResourceLocation.tryParse(entry.key());
        if (!HeldGuests.end(machine, entry.key(), now) && work != null) {
            stopped.add(work);
        }
        return List.of();
    }

    private void log(final List<String> lines) {
        logged.addAll(lines);
        while (logged.size() > MOST_LINES) {
            logged.removeFirst();
        }
    }

    /*
     * The number of the process an entry stands for: a program's own, a service's as a process list shows it, and a
     * window's taken from the machine's count when it goes, so no number a kernel prints names two things.
     */
    private static int pid(final RamLedger.Entry entry, final IntSupplier pids) {
        return switch (entry.kind()) {
            case PROCESS -> entry.id();
            case SERVICE -> {
                final ResourceLocation id = ResourceLocation.tryParse(entry.key());
                final int index = id == null ? -1 : OsRegistry.serviceIndex(id);
                yield index < 0 ? pids.getAsInt() : SystemProcesses.servicePid(index);
            }
            default -> pids.getAsInt();
        };
    }

    /*
     * The name a kernel gives the process: the command a window's or a service's program is run by, and a script's own
     * name, cut where the kernel cuts it.
     */
    private static String comm(final RamLedger.Entry entry) {
        final String name = switch (entry.kind()) {
            case WINDOW -> {
                final ProgramSpec spec = WindowKeys.program(entry.key());
                yield spec != null ? spec.commandName() : afterColon(entry.key());
            }
            case SERVICE -> {
                final ResourceLocation id = ResourceLocation.tryParse(entry.key());
                final ProgramSpec spec = id == null ? null : OsRegistry.getProgram(id);
                yield spec != null ? spec.commandName() : entry.name();
            }
            default -> entry.name();
        };
        return name.length() > COMM_LENGTH ? name.substring(0, COMM_LENGTH) : name;
    }

    private static String afterColon(final String key) {
        final int colon = key.indexOf(':');
        return colon < 0 ? key : key.substring(colon + 1);
    }

    /* Takes the latest window of that key out of the list, which is the one a desktop opened last. */
    private static boolean removeLatest(final List<OpenWindow> open, final String key) {
        for (int i = open.size() - 1; i >= 0; i--) {
            if (open.get(i).key().equals(key)) {
                open.remove(i);
                return true;
            }
        }
        return false;
    }

    /* The windows a run of ending closed, and the terminals whose program in front it took with it. */
    private record Ended(List<String> windows, Set<Integer> front) {
    }
}
