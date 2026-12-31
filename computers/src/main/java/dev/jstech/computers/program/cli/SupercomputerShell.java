/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.advancement.MachineOperators;
import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.blockentity.HbwInterfaceBlockEntity;
import dev.jstech.computers.cluster.ClusterBook;
import dev.jstech.computers.neural.NeuralState;
import dev.jstech.computers.neural.SupercomputerTraining;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.tab.LineChoice;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.computers.seismic.SeismicSurveys;
import dev.jstech.computers.slurry.JobState;
import dev.jstech.computers.slurry.Slurry;
import dev.jstech.computers.slurry.SlurryJob;
import dev.jstech.computers.slurry.SlurryTexts;
import dev.jstech.computers.supercomputer.SupercomputerTexts;
import dev.jstech.computers.supercomputer.Supercomputers;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.computers.top500.Top500;
import dev.jstech.computers.weather.NetworkForecasts;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * What {@code sbatch}, {@code squeue}, {@code scancel} and {@code passwd --admin} do in the world, apart from the
 * commands themselves so a command's class reads without the game loaded (computers/docs/design/servers-and-racks.md).
 */
@TextHolder
final class SupercomputerShell {

    private static final String ON = "--on";
    private static final String ADMIN = "--admin";
    private static final TextKey NO_NETWORK = TextKey.of("jsc.cli.slurry.no_network", "not on a network");
    private static final TextKey SUBMITTED = TextKey.of("jsc.cli.slurry.submitted", "Submitted batch job %s");
    /* sbatch's own words for a job not taken, then why, as the Cluster Manager says it. */
    private static final TextKey FAILED = TextKey.of("jsc.cli.slurry.failed", "Batch job submission failed: %s");
    private static final TextKey WAITS_FOR_NODES = TextKey.of("jsc.cli.slurry.waits_for_nodes",
            "(waits: %s of its %s nodes ready)");
    private static final TextKey NO_JOBS = TextKey.of("jsc.cli.slurry.no_jobs", "no jobs in the queue");
    private static final TextKey CANCELLED = TextKey.of("jsc.cli.slurry.cancelled", "job %s cancelled");
    private static final TextKey NO_JOB = TextKey.of("jsc.cli.slurry.no_job", "no job %s to cancel");
    private static final TextKey HEAD = TextKey.of("jsc.cli.slurry.head",
            "JOBID  KIND      NODES  STATE      TIME      WHAT");
    private static final TextKey ONLY_SERVERS = TextKey.of("jsc.cli.passwd.only_servers",
            "only a server has an admin password to set");
    private static final TextKey SET = TextKey.of("jsc.cli.passwd.set",
            "admin password set: a Cluster Manager must give it to manage this server");
    private static final TextKey CLEARED = TextKey.of("jsc.cli.passwd.cleared",
            "admin password cleared: any Cluster Manager on the network may manage this server");
    private static final TextKey GUARDED = TextKey.of("jsc.cli.passwd.guarded",
            "this server has an admin password: a Cluster Manager must give it to manage the server");
    private static final TextKey OPEN = TextKey.of("jsc.cli.passwd.open",
            "this server has no admin password: any Cluster Manager on the network may manage it");
    private static final int TICKS_PER_SECOND = 20;
    /* The words a TRAIN takes at least: itself, the model and the dataset. */
    private static final int TRAIN_WORDS = 3;

    private SupercomputerShell() {
    }

    /** The models of the network the computer is on, by the names a TRAIN finds them by. */
    static Offered models(final WordAt at) {
        final ServerLevel level = level(at.computer());
        final NetworkUuid network = network(at.computer());
        return level == null || network == null ? Offered.NOTHING
                : Offered.words(NeuralState.of(level.getServer()).models(network).stream()
                        .map(entry -> entry.model().name()).distinct().toList());
    }

    /** The jobs that are not over, by number and listed with their kind, for a cancel being typed. */
    static Offered queued(final WordAt at) {
        final ServerLevel level = level(at.computer());
        final NetworkUuid network = network(at.computer());
        if (level == null || network == null) {
            return Offered.NOTHING;
        }
        return Offered.choices(Slurry.jobs(level, network).stream().filter(job -> !job.state().over())
                .map(job -> new LineChoice(String.valueOf(job.id()), false, job.id() + " " + job.kind().name()))
                .toList());
    }

    /** Runs {@code kind} of Slurry's commands, typed as {@code name} with {@code usage}. */
    static void slurry(final CliContext ctx, final SlurryCommand.Kind kind, final String name, final Text usage) {
        final ServerLevel level = level(ctx);
        final NetworkUuid network = network(ctx);
        if (level == null || network == null) {
            ctx.out().error(CliTexts.SAID_BY.with(name, NO_NETWORK));
            return;
        }
        switch (kind) {
            case SBATCH -> submit(ctx, level, network, name, usage);
            case SQUEUE -> queue(ctx, level, network);
            case SCANCEL -> cancel(ctx, level, network, name, usage);
        }
    }

    /**
     * {@code passwd --admin [password]} on a server: the password a Cluster Manager must give. Typed alone it changes
     * nothing and says how the machine stands, as a system's own passwd names the account it would change.
     */
    static void passwd(final CliContext ctx, final String name, final Text usage) {
        if (ctx.argCount() == 0) {
            final ServerLevel level = level(ctx);
            final NodeUuid node = serverNode(ctx);
            if (level == null || node == null) {
                ctx.out().info(ONLY_SERVERS);
            } else {
                ctx.out().line(ClusterBook.guarded(level.getServer(), node) ? GUARDED : OPEN);
            }
            ctx.out().info(CliTexts.USAGE.with(name, usage));
            return;
        }
        if (!ADMIN.equals(ctx.arg(0))) {
            ctx.out().error(CliTexts.SAID_BY.with(name, CliTexts.USAGE.with(name, usage)));
            return;
        }
        final ServerLevel level = level(ctx);
        final NodeUuid node = serverNode(ctx);
        if (level == null || node == null) {
            ctx.out().error(CliTexts.SAID_BY.with(name, ONLY_SERVERS));
            return;
        }
        final String password = ctx.rest(1);
        ClusterBook.setAdmin(level.getServer(), node, password);
        ctx.out().ok(password.isEmpty() ? CLEARED : SET);
    }

    /*
     * The node of the server {@code ctx} runs on, as its rack answers for the server on its screen; null on a machine
     * that is no server. The shell's own node id is the short form a prompt shows, which names no node.
     */
    @Nullable
    private static NodeUuid serverNode(final CliContext ctx) {
        return ctx.computer().hostBlock() instanceof AbstractServerHostBlockEntity rack ? rack.actingNode() : null;
    }

    /* A job sent: its kind, what it works on, and the supercomputer named after --on, or the network's first. */
    private static void submit(final CliContext ctx, final ServerLevel level, final NetworkUuid network,
                               final String name, final Text usage) {
        final String what = ctx.arg(0).toLowerCase(Locale.ROOT);
        String on = "";
        for (int i = 0; i < ctx.argCount() - 1; i++) {
            if (ON.equals(ctx.arg(i))) {
                on = ctx.arg(i + 1);
            }
        }
        final Optional<HbwInterfaceBlockEntity> hub = on.isEmpty() ? Supercomputers.on(level, network).stream()
                .findFirst() : Supercomputers.named(level, network, on);
        if (hub.isEmpty() && !"weather".equals(what)) {
            ctx.out().error(CliTexts.SAID_BY.with(name, FAILED.with(on.isEmpty() ? SlurryTexts.NO_MACHINE.text()
                    : SlurryTexts.NO_MACHINE_CALLED.with(on))));
            return;
        }
        final UUID owner = sender(ctx);
        final Slurry.Submission sent = switch (what) {
            case "weather" -> NetworkForecasts.runFor(level, network, on, number(ctx.arg(1), 0), owner);
            case "hpl", "linpack" -> Top500.run(level, network, hub.get(), owner);
            case "seismic" -> SeismicSurveys.image(level, network, number(ctx.arg(1), 0), hub.get(), owner);
            // A model taught a dataset across the nodes; a path with no host in it is on this computer's disks.
            case "train" -> {
                final NodeUuid here = ctx.computer().hostNode();
                // With no model or no dataset typed there is nothing to refuse: the usage says what it takes.
                yield here == null || ctx.argCount() < TRAIN_WORDS ? null : SupercomputerTraining.run(level, network,
                        hub.get(), ctx.arg(1), ctx.arg(2), here,
                        number(ctx.arg(3), SupercomputerTraining.NODES), owner);
            }
            default -> null;
        };
        if (sent == null) {
            ctx.out().error(CliTexts.SAID_BY.with(name, CliTexts.USAGE.with(name, usage)));
            return;
        }
        if (!sent.queued()) {
            ctx.out().error(CliTexts.SAID_BY.with(name, FAILED.with(sent.why())));
            return;
        }
        ctx.out().line(SUBMITTED.with(sent.job().id()));
    }

    /*
     * Whose job it is, whose name the TOP500 lists and who earns what the job earns: whoever typed it, or, for a
     * script or cron, which have nobody at them, whoever works the machine. Null when nobody ever did.
     */
    @Nullable
    private static UUID sender(final CliContext ctx) {
        final Optional<UUID> typing = ctx.computer() instanceof ServerCliComputer shell
                ? shell.typist().map(ServerPlayer::getUUID) : Optional.empty();
        return typing.or(() -> ctx.computer().hostBlock() instanceof BlockEntity block ? MachineOperators.idOf(block)
                : Optional.empty()).orElse(null);
    }

    /* Every job of the queue, a line each, as squeue lists them. */
    private static void queue(final CliContext ctx, final ServerLevel level, final NetworkUuid network) {
        final List<SlurryJob> jobs = Slurry.jobs(level, network);
        if (jobs.isEmpty()) {
            ctx.out().line(NO_JOBS);
            return;
        }
        ctx.out().line(HEAD);
        final long now = level.getGameTime();
        for (final SlurryJob job : jobs) {
            final long until = job.state().over() && job.ended() > 0L ? job.ended() : now;
            final String time = job.started() <= 0L ? "-" : GameText.resolve(SupercomputerTexts.duration(
                    Math.max(0L, until - job.started()) / TICKS_PER_SECOND));
            ctx.out().line(String.format(Locale.ROOT, "%-6d %-9s %-6d %-10s %-9s %s", job.id(), job.kind().name(),
                    job.nodes(), stateWord(job.state()), time, GameText.resolve(SupercomputerTexts.what(job))
                            + reason(level, network, job)));
        }
    }

    /* Why a waiting job cannot start with the machine all to itself, as squeue's reason says it; empty otherwise. */
    private static String reason(final ServerLevel level, final NetworkUuid network, final SlurryJob job) {
        if (job.state() != JobState.WAITING) {
            return "";
        }
        for (final HbwInterfaceBlockEntity hub : Supercomputers.on(level, network)) {
            if (job.supercomputer().equals(hub.nodeUuid())) {
                final int ready = Supercomputers.figures(level, hub).readyNodes();
                final int wanted = Slurry.WHOLES.contains(job.kind()) ? 1 : job.nodes();
                return ready >= wanted ? "" : " " + GameText.resolve(WAITS_FOR_NODES.with(ready, job.nodes()));
            }
        }
        return "";
    }

    private static void cancel(final CliContext ctx, final ServerLevel level, final NetworkUuid network,
                               final String name, final Text usage) {
        final int id = number(ctx.arg(0), 0);
        if (id <= 0) {
            ctx.out().error(CliTexts.SAID_BY.with(name, CliTexts.USAGE.with(name, usage)));
            return;
        }
        if (Slurry.cancel(level, network, id)) {
            ctx.out().ok(CANCELLED.with(id));
        } else {
            ctx.out().error(CliTexts.SAID_BY.with(name, NO_JOB.with(id)));
        }
    }

    private static String stateWord(final JobState state) {
        return GameText.resolve(SupercomputerTexts.state(state)).toUpperCase(Locale.ROOT);
    }

    @Nullable
    private static ServerLevel level(final CliContext ctx) {
        return level(ctx.computer());
    }

    @Nullable
    private static ServerLevel level(final ICliComputer computer) {
        return computer.hostBlock() instanceof BlockEntity block && block.getLevel() instanceof ServerLevel level
                ? level : null;
    }

    @Nullable
    private static NetworkUuid network(final CliContext ctx) {
        return network(ctx.computer());
    }

    /* The network the machine is on, asked of the machine: what the shell calls it is only its id's first letters. */
    @Nullable
    private static NetworkUuid network(final ICliComputer computer) {
        return computer.hostBlock() instanceof IComputerTerminalHost machine ? machine.networkUuid() : null;
    }

    private static int number(final String word, final int fallback) {
        try {
            return word.isBlank() ? fallback : Integer.parseInt(word.trim());
        } catch (final NumberFormatException e) {
            return fallback;
        }
    }
}
