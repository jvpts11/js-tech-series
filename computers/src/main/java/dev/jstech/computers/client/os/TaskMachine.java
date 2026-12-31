/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.MachineReadingsPayload;
import dev.jstech.computers.operation.payload.RequestSettingsPayload;
import dev.jstech.computers.operation.payload.SettingsSnapshotPayload;
import dev.jstech.computers.operation.payload.desktop.ProcessTablePayload;
import dev.jstech.computers.os.VramLedger;
import dev.jstech.computers.os.proc.LiveProcess;
import dev.jstech.computers.os.proc.ProcessDef;
import dev.jstech.computers.os.proc.ProcessFigures;
import java.util.List;
import java.util.Random;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The machine a Frames' Task Manager is about, whichever edition's it is: its processes, its memory, its disks, its
 * graphics and its readings, asked for once a second while the window is drawn, and the last minute of each figure its
 * graphs show.
 *
 * <p>The processor's figure is one everywhere, in the list's heading, the graphs and the status bar: the sum of the
 * shares of the processes listed.
 */
final class TaskMachine {

    private final IHostAddress host;
    private final TaskFeed feed;
    private final MachineReadingsView readings;
    private final Every refresh = new Every(REFRESH_MS);
    @Nullable
    private SettingsSnapshotPayload data;
    /* A manual's example machine, which is asked nothing. */
    private boolean example;
    private long faceAskedAt;
    private long sampledAt;
    private final TaskSeries cpu = new TaskSeries();
    private final TaskSeries kernel = new TaskSeries();
    private final TaskSeries memory = new TaskSeries();
    private final TaskSeries commit = new TaskSeries();
    private final TaskSeries disk = new TaskSeries();
    /* How busy the disks that keep the network's items are with them. */
    private final TaskSeries store = new TaskSeries();
    private final TaskSeries network = new TaskSeries();
    private final TaskSeries sent = new TaskSeries();
    private final TaskSeries received = new TaskSeries();
    private final TaskSeries drawing = new TaskSeries();
    private final TaskSeries compute = new TaskSeries();
    private final TaskSeries copy = new TaskSeries();
    private final TaskSeries decode = new TaskSeries();
    private final TaskSeries gpu = new TaskSeries();
    private final TaskSeries npu = new TaskSeries();
    private final TaskSeries video = new TaskSeries();
    private int peakCommitMb;
    /* Each core drawn on its own, and the part of the work it has now against an even share. */
    private final TaskSeries[] cores = new TaskSeries[CORES];
    private final double[] parts = new double[CORES];
    private final Random chance = new Random();
    /* What the processes have been holding, a slow average, and how far this second stands from it, in kilobytes. */
    private long steadyKb;
    private long breathKb;

    private static final long REFRESH_MS = 1_000L;
    private static final long SAMPLE_MS = 1_000L;
    private static final int PERMILLE = 1_000;
    /** What a film takes of a card's video decoder while it plays, in whole percent. */
    static final int FILM_DECODED = 14;
    private static final long KB_PER_MB = 1_024L;
    private static final long STEADY = 15L;
    /* The most cores any edition draws, each on its own graph. */
    private static final int CORES = 8;

    TaskMachine(final IHostAddress host) {
        this.host = host;
        for (int i = 0; i < CORES; i++) {
            this.cores[i] = new TaskSeries();
            this.parts[i] = 1.0;
        }
        this.feed = new TaskFeed(host);
        this.readings = new MachineReadingsView(host);
        PacketDistributor.sendToServer(new RequestSettingsPayload(host));
        this.feed.ask();
    }

    IHostAddress host() {
        return this.host;
    }

    TaskFeed feed() {
        return this.feed;
    }

    MachineReadingsView readings() {
        return this.readings;
    }

    /** What the machine last said of itself, or null before it has. */
    @Nullable
    SettingsSnapshotPayload data() {
        return this.data;
    }

    void take(final SettingsSnapshotPayload snapshot) {
        this.data = snapshot;
    }

    /** Shows a manual's example machine from here on, and asks nothing of any. */
    void showExample(final SettingsSnapshotPayload snapshot, final List<LiveProcess> processes) {
        this.example = true;
        this.data = snapshot;
        this.feed.showExample(processes);
    }

    /** Asks the machine and keeps a second's figures, as the window is drawn; from a face in the world less often. */
    void tick() {
        final long now = System.currentTimeMillis();
        final boolean due = OffscreenDesktop.drawingFace() ? FaceReach.due(this.host, this.faceAskedAt, now, 0L)
                : this.refresh.due();
        if (!this.example && due) {
            this.faceAskedAt = now;
            PacketDistributor.sendToServer(new RequestSettingsPayload(this.host));
            this.feed.ask();
        }
        this.readings.tick();
        if (now - this.sampledAt < SAMPLE_MS || this.data == null) {
            return;
        }
        this.sampledAt = now;
        this.breathe();
        final ProcessTablePayload.Totals totals = this.feed.totals();
        this.cpu.add(this.cpuNow());
        this.handOut(this.cpuNow());
        this.kernel.add(this.kernelNow());
        this.memory.add(this.memoryPermille());
        this.commit.add(this.data.ramUsedMb());
        this.peakCommitMb = Math.max(this.peakCommitMb, this.data.ramUsedMb());
        this.disk.add(totals.diskPermille() / 10);
        this.store.add(totals.traffic().storePermille() / 10);
        this.network.add(totals.netKbps());
        this.sent.add(totals.traffic().sentKbps());
        this.received.add(totals.traffic().receivedKbps());
        this.drawing.add(percent(totals.engines().drawing()));
        this.compute.add(percent(totals.engines().compute()));
        this.copy.add(percent(totals.engines().copy()));
        this.decode.add(this.decodeNow());
        this.gpu.add(this.graphicsNow());
        this.npu.add(this.npuNow());
        this.video.add((int) (this.data.gpu().usedKb() / VramLedger.KB_PER_MB));
    }

    TaskSeries cpu() {
        return this.cpu;
    }

    /**
     * One of the machine's cores of the {@code of} drawn: its share of the work, which moves from one to another as
     * the system hands it out, the whole always what the machine does.
     */
    TaskSeries core(final int i, final int of) {
        return of <= 1 ? this.cpu : this.cores[i % CORES];
    }

    /** What the system itself holds, in kilobytes. */
    long kernelMemoryKb() {
        return this.feed.rows().stream().filter(one -> one.group() == ProcessDef.Group.SYSTEM)
                .mapToLong(LiveProcess::memKb).sum() / 4L;
    }

    /* This second's work handed out over the cores drawn, each core's part drifting round an even share. */
    private void handOut(final int now) {
        final int drawn = Math.max(1, Math.min(CORES, this.processors().threads()));
        double sum = 0.0;
        for (int i = 0; i < drawn; i++) {
            this.parts[i] = Math.max(0.15, this.parts[i] + (1.0 - this.parts[i]) * 0.25
                    + (this.chance.nextDouble() - 0.5) * 0.9);
            sum += this.parts[i];
        }
        for (int i = 0; i < CORES; i++) {
            this.cores[i].add((int) Math.min(100L, Math.round(now * this.parts[i] * drawn / sum)));
        }
    }

    /** The part of the processor's work that is the system's own. */
    TaskSeries kernel() {
        return this.kernel;
    }

    /** The memory in use, in thousandths of all there is. */
    TaskSeries memory() {
        return this.memory;
    }

    /** What was promised, the memory and the page file together, in megabytes. */
    TaskSeries commit() {
        return this.commit;
    }

    TaskSeries disk() {
        return this.disk;
    }

    /** The network's traffic, in kilobits a second. */
    TaskSeries network() {
        return this.network;
    }

    /** What goes out on its line, in kilobits a second. */
    TaskSeries sent() {
        return this.sent;
    }

    /** What comes in on it. */
    TaskSeries received() {
        return this.received;
    }

    /** How busy the disks that keep the network's items are with them, in whole percent. */
    TaskSeries store() {
        return this.store;
    }

    /** How busy the graphics card is now, whichever of its engines works hardest, in whole percent. */
    int graphicsNow() {
        return Math.max(percent(this.feed.totals().gpuPermille()), this.decodeNow());
    }

    /* A film plays on the screen it is watched at, which knows of it before the machine does. */
    private int decodeNow() {
        return Math.max(percent(this.feed.totals().engines().decode()),
                MediaPlayerApp.playsFilm(this.host) ? FILM_DECODED : 0);
    }

    private static int percent(final int permille) {
        return Math.ceilDiv(Math.min(PERMILLE, permille), 10);
    }

    /** What is copied to the graphics card, in whole percent of what can be. */
    TaskSeries copy() {
        return this.copy;
    }

    /** The video the card decodes, in whole percent of what it can. */
    TaskSeries decode() {
        return this.decode;
    }

    TaskSeries drawing() {
        return this.drawing;
    }

    TaskSeries compute() {
        return this.compute;
    }

    TaskSeries gpu() {
        return this.gpu;
    }

    /** How busy the neural processor is, on a machine that has one. */
    TaskSeries npu() {
        return this.npu;
    }

    int npuNow() {
        return this.processors().npuLoad();
    }

    /** The video memory held, in megabytes. */
    TaskSeries video() {
        return this.video;
    }

    /** How busy the processors are now, in whole percent. */
    int cpuNow() {
        final MachineReadingsPayload latest = this.readings.latest();
        return this.feed.ready() ? Math.round(this.feed.totals().cpuPermille() / 10.0F)
                : latest == null ? 0 : latest.loadNow();
    }

    int kernelNow() {
        int sum = 0;
        for (final LiveProcess process : this.feed.rows()) {
            if (process.group() == ProcessDef.Group.SYSTEM) {
                sum += process.cpuPermille();
            }
        }
        return Math.min(this.cpuNow(), Math.round(sum / 10.0F));
    }

    int totalMb() {
        return this.data == null ? 1 : Math.max(1, this.data.ramMb());
    }

    /**
     * The memory in use now, in thousandths: what the machine says it holds, moved with what its processes hold this
     * second, so the graph breathes with the list.
     */
    int memoryPermille() {
        if (this.data == null) {
            return 0;
        }
        final long held = (long) this.data.ramUsedMb() * KB_PER_MB + this.breathKb;
        return (int) Math.max(0L, Math.min(PERMILLE, held * PERMILLE / (totalMb() * KB_PER_MB)));
    }

    /*
     * How far what the processes hold this second stands from what they have been holding. The list and the machine's
     * own count differ by what no process holds, so only the list's movement is added to it.
     */
    private void breathe() {
        final long moved = this.feed.rows().stream().mapToLong(LiveProcess::memKb).sum();
        this.steadyKb = this.steadyKb == 0L ? moved : (this.steadyKb * STEADY + moved) / (STEADY + 1L);
        this.breathKb = moved - this.steadyKb;
    }

    /** The memory in use now, in megabytes. */
    int usedMb() {
        return this.memory.size() == 0 ? this.data == null ? 0 : this.data.ramUsedMb()
                : (int) ((long) this.memory.last() * totalMb() / PERMILLE);
    }

    int availableMb() {
        return Math.max(0, totalMb() - usedMb());
    }

    SettingsSnapshotPayload.Swap swap() {
        return this.data == null ? SettingsSnapshotPayload.Swap.NONE : this.data.swap();
    }

    int commitMb() {
        return this.data == null ? 0 : this.data.ramUsedMb();
    }

    /** What may be promised: the memory and the page file together. */
    int limitMb() {
        return totalMb() + swap().sizeMb();
    }

    int peakCommitMb() {
        return Math.max(this.peakCommitMb, commitMb());
    }

    SettingsSnapshotPayload.Gpu graphics() {
        return this.data == null ? SettingsSnapshotPayload.Gpu.NONE : this.data.gpu();
    }

    ProcessTablePayload.Processors processors() {
        return this.feed.processors();
    }

    /** How many threads all the processes run. */
    int threads() {
        return this.feed.rows().stream().mapToInt(one -> ProcessFigures.threads(one.pid(), one.memKb())).sum();
    }

    /** How many handles all the processes hold open. */
    int handles() {
        return this.feed.rows().stream().mapToInt(one -> ProcessFigures.handles(one.pid(), one.memKb())).sum();
    }

    /** The disks the machine has mounted, its system's among them. */
    List<SettingsSnapshotPayload.DiskUse> disks() {
        return this.data == null ? List.of() : this.data.disks();
    }

    /** What the disks move this second, in kilobytes. */
    int diskKbps() {
        return this.feed.rows().stream().mapToInt(LiveProcess::diskKbps).sum();
    }
}
