/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.weather;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.HbwInterfaceBlockEntity;
import dev.jstech.computers.slurry.ISlurryWork;
import dev.jstech.computers.slurry.JobKind;
import dev.jstech.computers.slurry.JobWork;
import dev.jstech.computers.slurry.Slurry;
import dev.jstech.computers.slurry.SlurryJob;
import dev.jstech.computers.slurry.SlurryTexts;
import dev.jstech.computers.supercomputer.Supercomputers;
import dev.jstech.core.state.CoreState;
import dev.jstech.core.state.CoreStates;
import dev.jstech.core.state.DimensionState;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.weather.Forecast;
import dev.jstech.core.weather.Forecasts;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.jetbrains.annotations.Nullable;

/**
 * The weather each network has worked out: the forecast its last WEATHER job made (when, how far it sees, on which
 * supercomputer and how many nodes) and how the network's Weather program asks for the next one (on which machine,
 * how many nodes, and every how many minutes). What the forecast says is read from the world's weather drawn ahead
 * (J's Core's {@link Forecasts}); what the network paid for is how far it may read it.
 */
public final class NetworkForecasts {

    /** The minutes between two runs a network asks for unless it says otherwise. */
    public static final int EVERY_MINUTES = 20;
    /** The nodes a WEATHER job takes unless the network says otherwise: the eight that see five days. */
    public static final int NODES = WeatherReach.FEW;
    /** How long a WEATHER job takes reference nodes, whatever their number: five minutes. */
    public static final double JOB_SECONDS = 300.0;
    private static final int EVERY = 400;
    private static final int TICKS_PER_MINUTE = 1_200;
    private static final Codec<Kept> KEPT = RecordCodecBuilder.create(instance -> instance.group(
            Codec.LONG.fieldOf("made_at").forGetter(Kept::madeAt),
            Codec.INT.fieldOf("reach").forGetter(Kept::reach),
            Codec.STRING.fieldOf("by").forGetter(Kept::by),
            Codec.INT.fieldOf("nodes").forGetter(Kept::nodes),
            Codec.DOUBLE.fieldOf("flops").forGetter(Kept::flops),
            Codec.INT.fieldOf("job").forGetter(Kept::job),
            Codec.STRING.fieldOf("on").forGetter(Kept::on),
            Codec.INT.fieldOf("wanted").forGetter(Kept::wanted),
            Codec.BOOL.fieldOf("auto").forGetter(Kept::auto),
            Codec.INT.fieldOf("every").forGetter(Kept::every),
            Codec.LONG.fieldOf("last_sent").forGetter(Kept::lastSent)
    ).apply(instance, Kept::new));
    private static final DimensionState<Map<String, Kept>> STATE = CoreState.builder(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "network_forecasts"),
            Codec.unboundedMap(Codec.STRING, KEPT), Map.<String, Kept>of()).dimension();

    /** What a WEATHER job does when done: the network's forecast is the one it worked out. */
    public static final ISlurryWork WORK = new ISlurryWork() {
        @Override
        public void finished(final ServerLevel level, final NetworkUuid network, final SlurryJob job) {
            final Kept kept = keptOf(level, network);
            final String by = machineName(level, network, job);
            final double flops = Supercomputers.on(level, network).stream()
                    .filter(hub -> hub.nodeUuid().equals(job.supercomputer())).findFirst()
                    .map(hub -> Slurry.speed(Supercomputers.figures(level, hub), job)).orElse(0.0);
            save(level, network, new Kept(level.getGameTime(), WeatherReach.ofNodes(job.nodes()), by, job.nodes(),
                    flops, job.id(), kept.on(), kept.wanted(), kept.auto(), kept.every(), kept.lastSent()));
        }
    };

    private NetworkForecasts() {
    }

    /** Registers the networks' forecasts and the runs they ask for, once, from the mod's constructor. */
    public static void listen() {
        CoreStates.register(STATE);
        NeoForge.EVENT_BUS.addListener(LevelTickEvent.Post.class, event -> {
            if (event.getLevel() instanceof ServerLevel level && level.getGameTime() % EVERY == 0) {
                sendDue(level);
            }
        });
    }

    /**
     * What a computer's Weather program shows: the network's forecast while it still sees ahead, else the one the
     * computer works out itself (a day on a server, six hours on any other computer).
     *
     * @param network the computer's network, or null for one on none
     * @param server  whether the computer is a server
     */
    public static Outlook outlook(final ServerLevel level, @Nullable final NetworkUuid network, final boolean server) {
        final ServerLevel sky = skyOf(level);
        final long now = level.getGameTime();
        final Kept kept = network == null ? Kept.NONE : keptOf(level, network);
        final int nextIn = !kept.auto() ? -1
                : (int) Math.max(0, kept.lastSent() + (long) kept.every() * TICKS_PER_MINUTE - now);
        if (kept.madeAt() > 0 && kept.madeAt() + kept.reach() > now) {
            final int left = (int) (kept.madeAt() + kept.reach() - now);
            return new Outlook(Forecasts.ahead(sky, left), kept.by(), kept.nodes(), kept.flops(), kept.job(), nextIn,
                    kept);
        }
        final int reach = server ? WeatherReach.SERVER : WeatherReach.ALONE;
        return new Outlook(Forecasts.ahead(sky, reach), "", 0, 0.0, 0, nextIn, kept);
    }

    /**
     * Sends a WEATHER job to the supercomputer {@code on} of {@code network} (the first one when empty), on
     * {@code nodes} of its nodes, and keeps that as how the network asks for its runs.
     */
    public static Slurry.Submission run(final ServerLevel level, final NetworkUuid network, final String on,
                                        final int nodes, @Nullable final UUID owner) {
        final Optional<HbwInterfaceBlockEntity> hub = pick(level, network, on);
        if (hub.isEmpty()) {
            return Slurry.Submission.refused(Slurry.Refusal.TOO_SMALL, SlurryTexts.NO_MACHINE.text());
        }
        final int wanted = Math.max(1, Math.min(nodes, WeatherReach.MANY));
        // What it works on, as the queue keeps it: the days it sees ahead; each window says it in its own words.
        final Slurry.Submission sent = Slurry.submit(level, network, hub.get(), JobKind.WEATHER,
                Integer.toString(WeatherReach.ofNodes(wanted) / WeatherReach.DAY), wanted,
                JobWork.of(wanted, JOB_SECONDS), "", owner);
        if (sent.queued()) {
            final Kept kept = keptOf(level, network);
            save(level, network, new Kept(kept.madeAt(), kept.reach(), kept.by(), kept.nodes(), kept.flops(),
                    kept.job(), on, wanted, kept.auto(), kept.every(), level.getGameTime()));
        }
        return sent;
    }

    /**
     * The same as a player asks for it. A name no supercomputer goes by is refused rather than sent to another one:
     * whoever typed it meant that one. A run the network sends by itself goes on, to the first there is.
     */
    public static Slurry.Submission runAsked(final ServerLevel level, final NetworkUuid network, final String on,
                                             final int nodes, @Nullable final UUID owner) {
        if (!on.isBlank() && Supercomputers.named(level, network, on).isEmpty()) {
            return Slurry.Submission.refused(Slurry.Refusal.NOTHING_TO_WORK_ON,
                    SlurryTexts.NO_MACHINE_CALLED.with(on));
        }
        return run(level, network, on, nodes, owner);
    }

    /**
     * The same for a forecast that sees {@code days} ahead, as {@code sbatch} and the Jobs tab ask for one: on as many
     * nodes as that takes, or on {@link #NODES} of them, which see five, when it does not say how far.
     */
    public static Slurry.Submission runFor(final ServerLevel level, final NetworkUuid network, final String on,
                                           final int days, @Nullable final UUID owner) {
        return runAsked(level, network, on, days <= 0 ? NODES : WeatherReach.nodesForDays(days), owner);
    }

    /** How the network asks for its runs: on which machine, how many nodes, whether by itself and how often. */
    public static void settings(final ServerLevel level, final NetworkUuid network, final String on, final int nodes,
                                final boolean auto, final int everyMinutes) {
        final Kept kept = keptOf(level, network);
        save(level, network, new Kept(kept.madeAt(), kept.reach(), kept.by(), kept.nodes(), kept.flops(), kept.job(),
                on, Math.max(1, Math.min(nodes, WeatherReach.MANY)), auto, Math.max(1, everyMinutes),
                kept.lastSent()));
    }

    /** The network's forecast and settings as kept, or the empty ones. */
    public static Kept keptOf(final ServerLevel level, final NetworkUuid network) {
        return STATE.get(level).getOrDefault(network.value().toString(), Kept.NONE);
    }

    /* The level whose weather a forecast reads: the computer's own, when it has a sky, else the overworld's. */
    private static ServerLevel skyOf(final ServerLevel level) {
        return level.dimensionType().hasSkyLight() ? level : level.getServer().overworld();
    }

    /* Every network that asks for its runs by itself gets one sent when its time comes and none is in the queue. */
    private static void sendDue(final ServerLevel level) {
        final long now = level.getGameTime();
        for (final Map.Entry<String, Kept> entry : Map.copyOf(STATE.get(level)).entrySet()) {
            final Kept kept = entry.getValue();
            if (!kept.auto() || now < kept.lastSent() + (long) kept.every() * TICKS_PER_MINUTE) {
                continue;
            }
            final NetworkUuid network = new NetworkUuid(UUID.fromString(entry.getKey()));
            final List<SlurryJob> jobs = Slurry.jobs(level, network);
            if (jobs.stream().noneMatch(job -> job.kind() == JobKind.WEATHER && !job.state().over())) {
                run(level, network, kept.on(), kept.wanted(), null);
            }
        }
    }

    /* The supercomputer named {@code on}, or the network's first. */
    private static Optional<HbwInterfaceBlockEntity> pick(final ServerLevel level, final NetworkUuid network,
                                                          final String on) {
        if (!on.isBlank()) {
            final Optional<HbwInterfaceBlockEntity> named = Supercomputers.named(level, network, on);
            if (named.isPresent()) {
                return named;
            }
        }
        return Supercomputers.on(level, network).stream().findFirst();
    }

    /* The name of the supercomputer {@code job} ran on, or empty when it is gone. */
    private static String machineName(final ServerLevel level, final NetworkUuid network, final SlurryJob job) {
        for (final HbwInterfaceBlockEntity hub : Supercomputers.on(level, network)) {
            if (hub.nodeUuid().equals(job.supercomputer())) {
                return Supercomputers.name(level, hub);
            }
        }
        return "";
    }

    private static void save(final ServerLevel level, final NetworkUuid network, final Kept kept) {
        STATE.update(level, all -> {
            final Map<String, Kept> next = new HashMap<>(all);
            next.put(network.value().toString(), kept);
            return Map.copyOf(next);
        });
    }

    /**
     * A network's forecast and how it asks for the next: made at {@code madeAt} (0 for never), seeing
     * {@code reach} ticks ahead, worked out by the supercomputer {@code by} on {@code nodes} nodes at {@code flops}
     * operations a second as job {@code job}; the next asked of {@code on} on {@code wanted} nodes, by itself when
     * {@code auto}, every {@code every} minutes, the last sent at {@code lastSent}.
     */
    public record Kept(long madeAt, int reach, String by, int nodes, double flops, int job, String on, int wanted,
                       boolean auto, int every, long lastSent) {

        public static final Kept NONE = new Kept(0L, 0, "", 0, 0.0, 0, "", NODES, false, EVERY_MINUTES, 0L);
    }

    /**
     * What a Weather program shows: the forecast, the supercomputer that worked it out (empty for the computer
     * itself), its nodes and speed, the job's number, the ticks until the next run (-1 for none asked), and the
     * settings kept.
     */
    public record Outlook(Forecast forecast, String by, int nodes, double flops, int job, int nextRunIn,
                          Kept settings) {
    }
}
