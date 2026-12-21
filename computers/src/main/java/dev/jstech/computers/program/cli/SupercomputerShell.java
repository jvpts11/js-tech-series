/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.blockentity.HbwInterfaceBlockEntity;
import dev.jstech.computers.cluster.ClusterBook;
import dev.jstech.computers.neural.SupercomputerTraining;
import dev.jstech.computers.seismic.SeismicSurveys;
import dev.jstech.computers.slurry.JobState;
import dev.jstech.computers.slurry.Slurry;
import dev.jstech.computers.slurry.SlurryJob;
import dev.jstech.computers.supercomputer.SupercomputerTexts;
import dev.jstech.computers.supercomputer.Supercomputers;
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
    private static final TextKey NO_MACHINE = TextKey.of("jsc.cli.slurry.no_machine",
            "no supercomputer named %s on the network");
    private static final TextKey SUBMITTED = TextKey.of("jsc.cli.slurry.submitted", "Submitted batch job %s");
    private static final TextKey REFUSED = TextKey.of("jsc.cli.slurry.refused",
            "the job was not taken: too few nodes, or nothing to work on");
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

    private SupercomputerShell() {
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
            ctx.out().error(CliTexts.SAID_BY.with(name, NO_MACHINE.with(on)));
            return;
        }
        final Slurry.Submission sent = switch (what) {
            case "weather" -> NetworkForecasts.run(level, network, on, number(ctx.arg(1), NetworkForecasts.NODES),
                    null);
            case "hpl", "linpack" -> Top500.run(level, network, hub.get(), null);
            case "seismic" -> SeismicSurveys.image(level, network, number(ctx.arg(1), 0), hub.get(), null);
            // A model taught a dataset across the nodes; a path with no host in it is on this computer's disks.
            case "train" -> {
                final NodeUuid here = ctx.computer().hostNode();
                yield here == null ? null : SupercomputerTraining.run(level, network, hub.get(), ctx.arg(1),
                        ctx.arg(2), here, number(ctx.arg(3), SupercomputerTraining.NODES), null);
            }
            default -> null;
        };
        if (sent == null) {
            ctx.out().error(CliTexts.SAID_BY.with(name, CliTexts.USAGE.with(name, usage)));
            return;
        }
        if (!sent.queued()) {
            ctx.out().error(CliTexts.SAID_BY.with(name, REFUSED));
            return;
        }
        ctx.out().line(SUBMITTED.with(sent.job().id()));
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
                    job.nodes(), stateWord(job.state()), time, GameText.resolve(SupercomputerTexts.what(job))));
        }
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
        return ctx.computer().hostBlock() instanceof BlockEntity block && block.getLevel() instanceof ServerLevel level
                ? level : null;
    }

    @Nullable
    private static NetworkUuid network(final CliContext ctx) {
        try {
            final String id = ctx.computer().networkId();
            return id == null || id.isBlank() ? null : new NetworkUuid(UUID.fromString(id));
        } catch (final IllegalArgumentException e) {
            return null;
        }
    }

    private static int number(final String word, final int fallback) {
        try {
            return word.isBlank() ? fallback : Integer.parseInt(word.trim());
        } catch (final NumberFormatException e) {
            return fallback;
        }
    }
}
