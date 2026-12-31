/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.desktop.ProcessCommandPayload;
import dev.jstech.computers.operation.payload.desktop.ProcessTablePayload;
import dev.jstech.computers.operation.payload.desktop.RequestProcessTablePayload;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.computers.os.proc.ProcessDef;
import dev.jstech.computers.os.proc.ProcessTable;
import dev.jstech.computers.program.Programs;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Every process a machine runs, as it last sent them. The machine answers a page at a time, so this asks for the next
 * until it has them all, and what is shown changes only then, whole.
 */
final class TaskFeed {

    private final IHostAddress host;
    /* The pages of the answer under way, joined as they come. */
    private final List<LiveProcess> coming = new ArrayList<>();
    private List<LiveProcess> rows = List.of();
    /* What the desktop knows the window of each program by, by its process. */
    private final Map<Integer, String> windowKeys = new HashMap<>();
    private ProcessTablePayload.Totals totals = ProcessTablePayload.Totals.NONE;
    private ProcessTablePayload.Processors processors = ProcessTablePayload.Processors.NONE;
    private boolean ready;
    /** A critical process the machine asks to be agreed to before it ends it, 0 for none. */
    private int askedAbout;

    TaskFeed(final IHostAddress host) {
        this.host = host;
    }

    void accept(final ProcessTablePayload page) {
        if (!page.hostPos().equals(this.host)) {
            return;
        }
        if (page.askPid() != 0) {
            this.askedAbout = page.askPid();
        }
        if (page.offset() == 0) {
            this.coming.clear();
        } else if (page.offset() != this.coming.size()) {
            return; // a page of an answer another one has overtaken
        }
        this.coming.addAll(page.rows());
        if (this.coming.size() < page.total() && !page.rows().isEmpty()) {
            PacketDistributor.sendToServer(new RequestProcessTablePayload(this.host, this.coming.size()));
            return;
        }
        this.windowKeys.clear();
        final List<LiveProcess> shown = new ArrayList<>(this.coming.size());
        for (final LiveProcess process : this.coming) {
            shown.add(this.named(process));
        }
        this.rows = List.copyOf(shown);
        this.totals = page.totals();
        this.processors = page.cores();
        this.ready = true;
    }

    /** The programs with a window up, the task manager itself aside, which lists none of itself. */
    List<LiveProcess> windows() {
        return this.rows.stream().filter(one -> this.windowKeys.containsKey(one.pid())
                && !one.image().equals(Programs.TASK_MANAGER.toString())).toList();
    }

    /** Whether that process has a window up, a program of the desktop's or one the player wrote. */
    boolean hasWindow(final int pid) {
        return this.windowKeys.containsKey(pid);
    }

    /**
     * What the desktop knows the window of that process by, or empty for a process the desktop does not end by
     * closing a window: one with none, or a program the player wrote, which is the machine's to stop.
     */
    String windowKey(final int pid) {
        return ProcessTable.programIdOf(pid, true) >= 0 ? "" : this.windowKeys.getOrDefault(pid, "");
    }

    /** The window to bring forward for that process, a player's own program's too, or empty for none. */
    String shownBy(final int pid) {
        return ProcessTable.programIdOf(pid, true) >= 0 ? ActiveDesktop.programWindow(pid) : this.windowKey(pid);
    }

    /** The processes of a manual's example machine, and what they add up to. */
    void showExample(final List<LiveProcess> processes) {
        this.rows = List.copyOf(processes);
        processes.stream().filter(p -> p.group() == ProcessDef.Group.APPS && p.role() == ProcessDef.Role.NONE)
                .forEach(p -> this.windowKeys.put(p.pid(), p.name()));
        this.totals = new ProcessTablePayload.Totals(processes.stream().mapToInt(LiveProcess::cpuPermille).sum(), 0,
                0, 0, 0, 0);
        this.ready = true;
    }

    /** Asks the machine for its processes as they stand now. */
    void ask() {
        PacketDistributor.sendToServer(new RequestProcessTablePayload(this.host, 0));
    }

    /** Whether the machine has sent them at all. */
    boolean ready() {
        return this.ready;
    }

    List<LiveProcess> rows() {
        return this.rows;
    }

    ProcessTablePayload.Totals totals() {
        return this.totals;
    }

    ProcessTablePayload.Processors processors() {
        return this.processors;
    }

    /** The process of that number, or null once it is gone. */
    @Nullable
    LiveProcess process(final int pid) {
        for (final LiveProcess process : this.rows) {
            if (process.pid() == pid) {
                return process;
            }
        }
        return null;
    }

    /** The critical process the machine asks about, or null while it asks about none. */
    @Nullable
    LiveProcess askedAbout() {
        return this.askedAbout == 0 ? null : this.process(this.askedAbout);
    }

    /** The question was answered, one way or the other. */
    void answered() {
        this.askedAbout = 0;
    }

    void end(final int pid) {
        this.command(pid, ProcessCommandPayload.ACTION_END, "");
    }

    void endTree(final int pid) {
        this.command(pid, ProcessCommandPayload.ACTION_END_TREE, "");
    }

    /** Ends a process the machine asked about, agreed to. */
    void endConfirmed(final int pid) {
        this.command(pid, ProcessCommandPayload.ACTION_END_CONFIRMED, "");
    }

    void prioritise(final int pid, final String priority) {
        this.command(pid, ProcessCommandPayload.ACTION_PRIORITY, priority);
    }

    /*
     * The machine knows a window by the desktop's key for it; the player knows it by its name, which is what the list
     * says. The key is kept, as closing the window asks for it.
     */
    private LiveProcess named(final LiveProcess p) {
        if (p.group() != ProcessDef.Group.APPS || p.role() != ProcessDef.Role.NONE) {
            return p;
        }
        this.windowKeys.put(p.pid(), p.name());
        final String shown = ActiveDesktop.windowName(p.name());
        // The machine describes a window by its key too.
        return new LiveProcess(p.pid(), p.ppid(), shown, p.image(), p.user(),
                p.description().equals(p.name()) ? shown : p.description(), p.group(), p.cpuPermille(), p.memKb(),
                p.diskKbps(), p.netKbps(), p.gpuPermille(), p.engine(), p.nice(), p.role());
    }

    /* Answered with the first page of the list as it stands after it. */
    private void command(final int pid, final int action, final String value) {
        PacketDistributor.sendToServer(new ProcessCommandPayload(this.host, pid, action, 0, value));
    }
}
