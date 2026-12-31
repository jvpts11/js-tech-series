/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.slurry;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.HbwInterfaceBlockEntity;
import dev.jstech.computers.cluster.ClusterAlerts;
import dev.jstech.computers.supercomputer.Flops;
import dev.jstech.computers.supercomputer.Supercomputers;
import dev.jstech.core.gui.screen.ScreenCodecs;
import dev.jstech.core.state.CoreState;
import dev.jstech.core.state.CoreStates;
import dev.jstech.core.state.DimensionState;
import dev.jstech.core.text.Text;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Slurry, the supercomputers' job queue (Slurm's parody): every use of a supercomputer is a job with its kind, its
 * nodes and its time, kept per network and saved with its dimension. Once a second the queue moves: running jobs get
 * through the work their nodes can do (the nodes' peak at what LINPACK reaches of it), finished ones hand what they
 * made to their kind, and waiting ones start as the planner frees nodes for them.
 *
 * <p>Jobs take a machine's nodes from the end of its list, so the first six, the ones its interface rates for crafts,
 * are the last a job takes; the crafts lose only the slots of nodes a job holds.
 */
public final class Slurry {

    /** How many finished jobs each network's queue keeps to show. */
    public static final int KEPT_OVER = 20;
    /** The kinds that take a machine whole: LINPACK measures it with every node. */
    public static final List<JobKind> WHOLES = List.of(JobKind.HPL);
    private static final int EVERY = 20;
    private static final double SECONDS_PER_STEP = EVERY / 20.0;
    private static final Codec<NodeUuid> NODE = UUIDUtil.CODEC.xmap(NodeUuid::new, NodeUuid::value);
    private static final Codec<SlurryJob> JOB = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("id").forGetter(SlurryJob::id),
            ScreenCodecs.named(JobKind.class).fieldOf("kind").forGetter(SlurryJob::kind),
            Codec.STRING.fieldOf("what").forGetter(SlurryJob::what),
            NODE.fieldOf("supercomputer").forGetter(SlurryJob::supercomputer),
            Codec.INT.fieldOf("nodes").forGetter(SlurryJob::nodes),
            Codec.INT.fieldOf("cards").forGetter(SlurryJob::cards),
            Codec.INT.optionalFieldOf("phis", 0).forGetter(SlurryJob::phis),
            ScreenCodecs.named(JobState.class).fieldOf("state").forGetter(SlurryJob::state),
            Codec.DOUBLE.fieldOf("work").forGetter(SlurryJob::work),
            Codec.DOUBLE.fieldOf("done").forGetter(SlurryJob::done),
            Codec.LONG.fieldOf("submitted").forGetter(SlurryJob::submitted),
            Codec.LONG.fieldOf("started").forGetter(SlurryJob::started),
            Codec.LONG.fieldOf("ended").forGetter(SlurryJob::ended),
            Codec.STRING.fieldOf("detail").forGetter(SlurryJob::detail),
            UUIDUtil.CODEC.optionalFieldOf("owner").forGetter(SlurryJob::owner)
    ).apply(instance, SlurryJob::new));
    private static final Codec<Queue> QUEUE = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("next").forGetter(Queue::next),
            JOB.listOf().fieldOf("jobs").forGetter(Queue::jobs)
    ).apply(instance, Queue::new));
    private static final Codec<Book> BOOK = Codec.unboundedMap(Codec.STRING, QUEUE).xmap(Book::new, Book::queues);
    private static final DimensionState<Book> STATE = CoreState.builder(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "slurry"), BOOK, Book.EMPTY).dimension();
    private static final Map<JobKind, ISlurryWork> WORKS = new EnumMap<>(JobKind.class);

    private Slurry() {
    }

    /** Registers the queues and moves them once a second, once, from the mod's constructor. */
    public static void listen() {
        CoreStates.register(STATE);
        NeoForge.EVENT_BUS.addListener(LevelTickEvent.Post.class, event -> {
            if (event.getLevel() instanceof ServerLevel level && level.getGameTime() % EVERY == 0) {
                tick(level);
            }
        });
    }

    /** Declares what jobs of {@code kind} do with their work. */
    public static void work(final JobKind kind, final ISlurryWork work) {
        WORKS.put(kind, work);
    }

    /**
     * Sends a job to the queue of {@code network}, to run on {@code hub} with {@code nodes} of its nodes: refused
     * when the kind is not taken yet or the machine has fewer nodes than that, else queued, waiting for its nodes.
     *
     * @param work how many floating-point operations the job is, which with its nodes' speed makes its time
     */
    public static Submission submit(final ServerLevel level, final NetworkUuid network,
                                    final HbwInterfaceBlockEntity hub, final JobKind kind, final String what,
                                    final int nodes, final double work, final String detail,
                                    @Nullable final UUID owner) {
        if (!kind.taken()) {
            return Submission.refused(Refusal.NOT_YET, SlurryTexts.NOT_YET.text());
        }
        if (nodes > hub.clusterNodes().size()) {
            return tooSmall(level, hub, nodes);
        }
        final Queue queue = queueOf(level, network);
        final SlurryJob job = new SlurryJob(queue.next(), kind, what, hub.nodeUuid(), nodes, 0, 0, JobState.WAITING,
                work, 0.0, level.getGameTime(), 0L, 0L, detail, Optional.ofNullable(owner));
        final List<SlurryJob> jobs = new ArrayList<>(queue.jobs());
        jobs.add(job);
        save(level, network, new Queue(queue.next() + 1, jobs));
        return new Submission(job);
    }

    /**
     * A job refused because {@code hub} has fewer than the {@code nodes} it takes, saying how many of each: of all it
     * has, or, with enough of them there, of the ones that are up.
     */
    public static Submission tooSmall(final ServerLevel level, final HbwInterfaceBlockEntity hub, final int nodes) {
        final String name = Supercomputers.name(level, hub);
        final int all = hub.clusterNodes().size();
        return Submission.refused(Refusal.TOO_SMALL, all < nodes ? SlurryTexts.TOO_FEW_NODES.with(nodes, name, all)
                : SlurryTexts.TOO_FEW_UP.with(nodes, name, Supercomputers.figures(level, hub).readyNodes()));
    }

    /** The jobs of {@code network}'s queue, the finished ones it keeps among them, in the order they were sent. */
    public static List<SlurryJob> jobs(final ServerLevel level, @Nullable final NetworkUuid network) {
        return network == null ? List.of() : queueOf(level, network).jobs();
    }

    /** The job numbered {@code id} on {@code network}, if the queue keeps it. */
    public static Optional<SlurryJob> job(final ServerLevel level, final NetworkUuid network, final int id) {
        return jobs(level, network).stream().filter(job -> job.id() == id).findFirst();
    }

    /** Holds a waiting or running job, which keeps what it did; whether it was held. */
    public static boolean hold(final ServerLevel level, final NetworkUuid network, final int id) {
        return change(level, network, id, job -> job.state() == JobState.WAITING || job.state() == JobState.RUNNING
                ? job.in(JobState.HELD) : null);
    }

    /** Lets a held job wait for its nodes again; whether it was held. */
    public static boolean release(final ServerLevel level, final NetworkUuid network, final int id) {
        return change(level, network, id, job -> job.state() == JobState.HELD ? job.in(JobState.WAITING) : null);
    }

    /** Cancels a job not yet over; whether it was cancelled. */
    public static boolean cancel(final ServerLevel level, final NetworkUuid network, final int id) {
        final Optional<SlurryJob> before = job(level, network, id);
        final boolean cancelled = change(level, network, id,
                job -> job.state().over() ? null : job.endedAt(level.getGameTime(), JobState.CANCELLED));
        if (cancelled) {
            before.ifPresent(job -> workOf(job).ifPresent(work -> work.dropped(level, network, job)));
        }
        return cancelled;
    }

    /**
     * Fails every job sent to the supercomputer {@code hub}, whose interface was broken: set again it is another
     * machine, so they would wait for this one for ever. One that is only out of reach keeps its jobs.
     */
    public static void gone(final ServerLevel level, final NodeUuid hub) {
        for (final String key : List.copyOf(STATE.get(level).queues().keySet())) {
            final NetworkUuid network = new NetworkUuid(UUID.fromString(key));
            final Queue queue = queueOf(level, network);
            final List<SlurryJob> jobs = new ArrayList<>(queue.jobs());
            final List<SlurryJob> failed = new ArrayList<>();
            for (int i = 0; i < jobs.size(); i++) {
                final SlurryJob job = jobs.get(i);
                if (job.supercomputer().equals(hub) && !job.state().over()) {
                    jobs.set(i, job.endedAt(level.getGameTime(), JobState.FAILED));
                    failed.add(job);
                }
            }
            if (failed.isEmpty()) {
                continue;
            }
            save(level, network, new Queue(queue.next(), trimmed(jobs)));
            for (final SlurryJob job : failed) {
                workOf(job).ifPresent(work -> work.dropped(level, network, job));
                ClusterAlerts.over(level, network, null, job.in(JobState.FAILED));
            }
        }
    }

    /**
     * How many operations a second {@code job} gets through on {@code hub}: its nodes at the machine's average node,
     * each at what LINPACK reaches of its peak; nothing on a machine with no node ready.
     */
    public static double speed(final Supercomputers.Figures figures, final SlurryJob job) {
        if (figures.readyNodes() == 0) {
            return 0.0;
        }
        final double node = figures.rpeak() / figures.readyNodes();
        return Flops.rmax(node * Math.min(job.nodes(), figures.readyNodes()));
    }

    /* Moves every queue of {@code level} on by a step. */
    private static void tick(final ServerLevel level) {
        final Book book = STATE.get(level);
        if (book.queues().isEmpty()) {
            return;
        }
        for (final String key : List.copyOf(book.queues().keySet())) {
            final NetworkUuid network = new NetworkUuid(UUID.fromString(key));
            final Queue queue = queueOf(level, network);
            if (queue.jobs().stream().allMatch(job -> job.state().over())) {
                continue;
            }
            save(level, network, step(level, network, queue));
        }
    }

    /* One step of one network's queue: each of its supercomputers works, finishes and starts what it can. */
    private static Queue step(final ServerLevel level, final NetworkUuid network, final Queue queue) {
        final Map<NodeUuid, HbwInterfaceBlockEntity> hubs = new HashMap<>();
        for (final HbwInterfaceBlockEntity hub : Supercomputers.on(level, network)) {
            hubs.put(hub.nodeUuid(), hub);
        }
        final List<SlurryJob> jobs = new ArrayList<>(queue.jobs());
        final Map<NodeUuid, Supercomputers.Figures> measured = new HashMap<>();
        // Work: a machine not reachable now (unloaded, or off the network) leaves its jobs where they are.
        for (int i = 0; i < jobs.size(); i++) {
            final SlurryJob job = jobs.get(i);
            final HbwInterfaceBlockEntity hub = hubs.get(job.supercomputer());
            if (job.state() != JobState.RUNNING || hub == null) {
                continue;
            }
            final Supercomputers.Figures figures = measured.computeIfAbsent(job.supercomputer(),
                    node -> Supercomputers.figures(level, hub));
            final SlurryJob worked = job.worked(speed(figures, job) * SECONDS_PER_STEP);
            if (worked.done() >= worked.work()) {
                final SlurryJob done = worked.endedAt(level.getGameTime(), JobState.DONE);
                jobs.set(i, done);
                workOf(done).ifPresent(work -> work.finished(level, network, done));
                ClusterAlerts.over(level, network, hub, done);
            } else {
                jobs.set(i, worked);
                workOf(worked).ifPresent(work -> work.progressed(level, network, worked));
            }
        }
        // Start: per machine, what its free nodes now allow, as the planner decides.
        for (final Map.Entry<NodeUuid, HbwInterfaceBlockEntity> entry : hubs.entrySet()) {
            final List<SlurryJob> mine = jobs.stream().filter(job -> job.supercomputer().equals(entry.getKey()))
                    .toList();
            if (mine.isEmpty()) {
                entry.getValue().setJobNodes(0);
                continue;
            }
            final Supercomputers.Figures figures = measured.computeIfAbsent(entry.getKey(),
                    node -> Supercomputers.figures(level, entry.getValue()));
            for (final SlurryJob start : SlurryPlanner.starting(mine, figures.readyNodes(), WHOLES)) {
                final List<Supercomputers.Node> taken = figures.ready().subList(
                        Math.max(0, figures.readyNodes() - start.nodes()), figures.readyNodes());
                final int cards = taken.stream().mapToInt(Supercomputers.Node::cards).sum();
                final int phis = taken.stream().mapToInt(Supercomputers.Node::phis).sum();
                // By its number: one that takes the machine whole comes back resized to the nodes it found.
                jobs.replaceAll(job -> job.id() == start.id() ? start.startedAt(level.getGameTime(), cards, phis)
                        : job);
            }
            entry.getValue().setJobNodes(nodesHeld(jobs, entry.getKey()));
        }
        return new Queue(queue.next(), trimmed(jobs));
    }

    /* The jobs with only the last KEPT_OVER finished ones left among them. */
    private static List<SlurryJob> trimmed(final List<SlurryJob> jobs) {
        final long over = jobs.stream().filter(job -> job.state().over()).count();
        long drop = Math.max(0, over - KEPT_OVER);
        final List<SlurryJob> kept = new ArrayList<>(jobs.size());
        for (final SlurryJob job : jobs) {
            if (drop > 0 && job.state().over()) {
                drop--;
                continue;
            }
            kept.add(job);
        }
        return List.copyOf(kept);
    }

    /* Changes the job {@code id} as {@code change} says, null for no change; whether it changed. */
    private static boolean change(final ServerLevel level, final NetworkUuid network, final int id,
                                  final Function<SlurryJob, SlurryJob> change) {
        final Queue queue = queueOf(level, network);
        final List<SlurryJob> jobs = new ArrayList<>(queue.jobs());
        for (int i = 0; i < jobs.size(); i++) {
            if (jobs.get(i).id() == id) {
                final SlurryJob next = change.apply(jobs.get(i));
                if (next == null) {
                    return false;
                }
                jobs.set(i, next);
                save(level, network, new Queue(queue.next(), jobs));
                holdNodes(level, network, jobs);
                return true;
            }
        }
        return false;
    }

    /*
     * Tells each of the network's supercomputers how many nodes its running jobs hold now: a job cancelled or held
     * lets its nodes go at once, the last of the queue too, which is not looked at again until another job is sent.
     */
    private static void holdNodes(final ServerLevel level, final NetworkUuid network, final List<SlurryJob> jobs) {
        for (final HbwInterfaceBlockEntity hub : Supercomputers.on(level, network)) {
            hub.setJobNodes(nodesHeld(jobs, hub.nodeUuid()));
        }
    }

    /* How many nodes of the supercomputer {@code hub} the running ones of {@code jobs} hold. */
    private static int nodesHeld(final List<SlurryJob> jobs, final NodeUuid hub) {
        int held = 0;
        for (final SlurryJob job : jobs) {
            if (job.state() == JobState.RUNNING && job.supercomputer().equals(hub)) {
                held += job.nodes();
            }
        }
        return held;
    }

    private static Optional<ISlurryWork> workOf(final SlurryJob job) {
        return Optional.ofNullable(WORKS.get(job.kind()));
    }

    private static Queue queueOf(final ServerLevel level, final NetworkUuid network) {
        return STATE.get(level).queues().getOrDefault(network.value().toString(), Queue.EMPTY);
    }

    private static void save(final ServerLevel level, final NetworkUuid network, final Queue queue) {
        STATE.update(level, book -> book.with(network.value().toString(), queue));
    }

    /** Why the queue refused a job. */
    public enum Refusal {
        /** Its kind is not taken yet. */
        NOT_YET,
        /** The machine has fewer nodes than the job asks for. */
        TOO_SMALL,
        /** None of the machine's nodes is up, and the job measures the machine as it is. */
        NOT_READY,
        /** What it was asked to work on is not there, or holds nothing for it to do. */
        NOTHING_TO_WORK_ON,
        /** The queue has the same job already, waiting, held or running. */
        QUEUED_ALREADY
    }

    /**
     * What sending a job came to: the job queued, or why it was refused.
     *
     * @param job     the job, or null when it was refused
     * @param refusal why it was refused, or null when it was queued
     * @param why     the same, said to whoever sent it: how many nodes it wanted, or what is not there; empty for one
     *                queued
     */
    public record Submission(@Nullable SlurryJob job, @Nullable Refusal refusal, Text why) {

        /** A job queued. */
        public Submission(final SlurryJob job) {
            this(job, null, Text.EMPTY);
        }

        /** A job refused, and what to tell whoever sent it. */
        public static Submission refused(final Refusal refusal, final Text why) {
            return new Submission(null, refusal, why);
        }

        public boolean queued() {
            return job != null;
        }

        /** What to tell whoever sent it: the job's number in the queue, or why there is none. */
        public Text said() {
            return job == null ? why : SlurryTexts.SENT.with(job.id());
        }
    }

    /* One network's queue: the number its next job gets, and its jobs. */
    private record Queue(int next, List<SlurryJob> jobs) {

        static final Queue EMPTY = new Queue(1, List.of());

        Queue {
            jobs = List.copyOf(jobs);
        }
    }

    /* Every network's queue in a dimension, by the network's id. */
    private record Book(Map<String, Queue> queues) {

        static final Book EMPTY = new Book(Map.of());

        Book {
            queues = Map.copyOf(queues);
        }

        Book with(final String network, final Queue queue) {
            final Map<String, Queue> next = new HashMap<>(queues);
            next.put(network, queue);
            return new Book(next);
        }
    }
}
