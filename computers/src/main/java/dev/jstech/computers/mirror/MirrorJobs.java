/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mirror;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jetbrains.annotations.Nullable;

/**
 * What a Mirror Server is busy filling (computers/docs/design/internet.md): packages uploaded from a medium or a
 * computer, synced from another mirror, or restored from a tape, put into a repository a few at a time at the pace of
 * where they come from, each batch written into the repository's index as it lands, so a job cut short keeps what it
 * already brought. A mirror works one job at a time, the others waiting in line.
 */
public final class MirrorJobs {

    private static final Map<AbstractComputerBlockEntity, Deque<Job>> JOBS = new LinkedHashMap<>();
    private static final int TICKS_A_MINUTE = 1000 / 60;
    private static final int MINUTES_A_DAY = 24 * 60;
    private static final int DAY_TICKS = 24_000;

    private MirrorJobs() {
    }

    /** Hands the game's bus what this answers, once, from the mod's constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, event -> tick(event.getServer()));
        NeoForge.EVENT_BUS.addListener(ServerStoppingEvent.class, event -> JOBS.clear());
    }

    /**
     * Puts {@code entries} into {@code repository} on {@code served}'s mirror, one every {@code ticksEach} ticks, after
     * whatever it is busy with; false when there is nothing to put.
     */
    public static boolean start(final MirrorServers.Served served, final MirrorRepository repository,
                                final List<MirrorIndex.Entry> entries, final MirrorChange.How how, final String from,
                                final int ticksEach) {
        if (entries.isEmpty()) {
            return false;
        }
        JOBS.computeIfAbsent(served.machine(), machine -> new ArrayDeque<>()).addLast(new Job(served, repository,
                new ArrayList<>(entries), how, from, Math.max(1, ticksEach)));
        return true;
    }

    /** The job {@code machine}'s mirror is busy with, if any. */
    public static Optional<Progress> of(final AbstractComputerBlockEntity machine) {
        final Deque<Job> queue = JOBS.get(machine);
        return queue == null || queue.isEmpty() ? Optional.empty() : Optional.of(queue.getFirst().progress());
    }

    /** Stops every job of {@code machine}'s mirror, keeping what they brought. */
    public static void cancel(final AbstractComputerBlockEntity machine) {
        JOBS.remove(machine);
    }

    /** Runs every mirror's job a tick: each takes its next package, and a mirror that stopped drops its jobs. */
    public static void tick(final MinecraftServer server) {
        final Iterator<Map.Entry<AbstractComputerBlockEntity, Deque<Job>>> it = JOBS.entrySet().iterator();
        while (it.hasNext()) {
            final Map.Entry<AbstractComputerBlockEntity, Deque<Job>> mirror = it.next();
            final AbstractComputerBlockEntity machine = mirror.getKey();
            final Job job = mirror.getValue().peekFirst();
            if (job == null || machine.isRemoved() || !(machine.getLevel() instanceof ServerLevel level)
                    || !MirrorServers.serves(machine)) {
                it.remove();
                continue;
            }
            if (++job.waited < job.ticksEach()) {
                continue;
            }
            job.waited = 0;
            final MirrorIndex.Entry next = job.left().removeFirst();
            job.done++;
            job.current = next;
            MirrorDisk.add(job.served().shell(level), job.repository(), List.of(next), changeOf(level, job));
            if (job.left().isEmpty()) {
                mirror.getValue().removeFirst();
            }
        }
    }

    /* The last change a job's batch leaves: when, how many so far, how and from where. */
    private static MirrorChange changeOf(final ServerLevel level, final Job job) {
        final long time = level.getDayTime();
        final int minutes = (int) ((time % DAY_TICKS) / TICKS_A_MINUTE + 6 * 60) % MINUTES_A_DAY;
        return new MirrorChange(time / DAY_TICKS + 1, minutes, job.done, job.how(), job.from());
    }

    /**
     * Where a job stands.
     *
     * @param repository what it fills
     * @param done       how many packages it has put in
     * @param total      how many it puts in all
     * @param current    the package it put in last, empty before the first
     * @param how        how they come
     * @param from       from what or where
     */
    public record Progress(MirrorRepository repository, int done, int total, String current, MirrorChange.How how,
                           String from) {
    }

    private static final class Job {

        private final MirrorServers.Served served;
        private final MirrorRepository repository;
        private final List<MirrorIndex.Entry> left;
        private final MirrorChange.How how;
        private final String from;
        private final int ticksEach;
        private final int total;
        private int done;
        private int waited;
        @Nullable
        private MirrorIndex.Entry current;

        Job(final MirrorServers.Served served, final MirrorRepository repository,
            final List<MirrorIndex.Entry> left, final MirrorChange.How how, final String from, final int ticksEach) {
            this.served = served;
            this.repository = repository;
            this.left = left;
            this.how = how;
            this.from = from;
            this.ticksEach = ticksEach;
            this.total = left.size();
        }

        MirrorServers.Served served() {
            return served;
        }

        MirrorRepository repository() {
            return repository;
        }

        List<MirrorIndex.Entry> left() {
            return left;
        }

        MirrorChange.How how() {
            return how;
        }

        String from() {
            return from;
        }

        int ticksEach() {
            return ticksEach;
        }

        Progress progress() {
            return new Progress(repository, done, total, current == null ? "" : current.name(), how, from);
        }
    }
}
