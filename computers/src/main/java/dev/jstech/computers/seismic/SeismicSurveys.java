/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.seismic;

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
import dev.jstech.core.jstechseries.tier.Eras;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.state.CoreState;
import dev.jstech.core.state.CoreStates;
import dev.jstech.core.state.DimensionState;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The survey files each network keeps, as its stations wrote them, and their imaging: a SEISMIC job in Slurry's queue
 * on a supercomputer big enough for the survey's side, which brings the picture in layer by layer, top down, as it
 * works. A network keeps its last surveys.
 */
public final class SeismicSurveys {

    /** How many surveys a network keeps; the oldest goes when a new one comes. */
    public static final int KEPT = 12;
    private static final Codec<SeismicSurvey> SURVEY = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("id").forGetter(SeismicSurvey::id),
            Codec.STRING.fieldOf("station").forGetter(SeismicSurvey::station),
            Codec.INT.fieldOf("x0").forGetter(SeismicSurvey::x0),
            Codec.INT.fieldOf("z0").forGetter(SeismicSurvey::z0),
            Codec.INT.fieldOf("side").forGetter(SeismicSurvey::side),
            Codec.INT.fieldOf("top").forGetter(SeismicSurvey::top),
            Codec.LONG.fieldOf("day").forGetter(SeismicSurvey::day),
            Codec.STRING.listOf().fieldOf("kinds").forGetter(SeismicSurvey::kinds),
            Codec.LONG.listOf().fieldOf("cells").forGetter(SeismicSurvey::cells),
            Codec.DOUBLE.fieldOf("imaged").forGetter(SeismicSurvey::imaged),
            Codec.INT.fieldOf("job").forGetter(SeismicSurvey::job),
            Codec.STRING.fieldOf("machine").forGetter(SeismicSurvey::machine),
            Codec.INT.fieldOf("nodes").forGetter(SeismicSurvey::nodes)
    ).apply(instance, SeismicSurvey::new));
    private static final Codec<Kept> KEPT_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("next").forGetter(Kept::next),
            SURVEY.listOf().fieldOf("surveys").forGetter(Kept::surveys)
    ).apply(instance, Kept::new));
    private static final DimensionState<Map<String, Kept>> STATE = CoreState.builder(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "seismic_surveys"),
            Codec.unboundedMap(Codec.STRING, KEPT_CODEC), Map.<String, Kept>of()).dimension();

    /** What a SEISMIC job does: as it works its survey is imaged that far, and done it is whole. */
    public static final ISlurryWork WORK = new ISlurryWork() {
        @Override
        public void progressed(final ServerLevel level, final NetworkUuid network, final SlurryJob job) {
            image(level, network, job, job.progress());
        }

        @Override
        public void finished(final ServerLevel level, final NetworkUuid network, final SlurryJob job) {
            image(level, network, job, 1.0);
        }
    };

    private SeismicSurveys() {
    }

    /** Registers the networks' survey files, once, from the mod's constructor. */
    public static void listen() {
        CoreStates.register(STATE);
    }

    /** The surveys {@code network} keeps, the newest last. */
    public static List<SeismicSurvey> on(final ServerLevel level, @Nullable final NetworkUuid network) {
        return network == null ? List.of() : keptOf(level, network).surveys();
    }

    /** The survey numbered {@code id} on {@code network}, if it is kept. */
    public static Optional<SeismicSurvey> get(final ServerLevel level, final NetworkUuid network, final int id) {
        return on(level, network).stream().filter(survey -> survey.id() == id).findFirst();
    }

    /**
     * Writes a recorded survey to {@code network}'s files and gives it its number: {@code survey}'s own number is
     * ignored. The written survey, numbered.
     */
    public static SeismicSurvey write(final ServerLevel level, final NetworkUuid network, final SeismicSurvey survey) {
        final Kept kept = keptOf(level, network);
        final SeismicSurvey numbered = new SeismicSurvey(kept.next(), survey.station(), survey.x0(), survey.z0(),
                survey.side(), survey.top(), survey.day(), survey.kinds(), survey.cells(), 0.0, 0, "", 0);
        final List<SeismicSurvey> surveys = new ArrayList<>(kept.surveys());
        surveys.add(numbered);
        while (surveys.size() > KEPT) {
            surveys.removeFirst();
        }
        save(level, network, new Kept(kept.next() + 1, surveys));
        return numbered;
    }

    /**
     * Whether {@code hub} is enough to image a survey of {@code side}: its ready nodes at least what the side needs,
     * and of the Exa era for the largest side.
     */
    public static boolean enough(final ServerLevel level, final HbwInterfaceBlockEntity hub, final int side) {
        final Supercomputers.Figures figures = Supercomputers.figures(level, hub);
        if (figures.readyNodes() < SeismicReach.nodesFor(side)) {
            return false;
        }
        return !SeismicReach.needsExa(side) || figures.era().map(era -> Eras.position(era)
                >= Eras.position(HardwareEra.EXA)).orElse(false);
    }

    /**
     * Sends the survey numbered {@code id} to {@code hub} to be imaged, on the nodes its side needs; refused when the
     * machine is too small or the survey is not kept.
     */
    public static Slurry.Submission image(final ServerLevel level, final NetworkUuid network, final int id,
                                          final HbwInterfaceBlockEntity hub, @Nullable final UUID owner) {
        final Optional<SeismicSurvey> survey = get(level, network, id);
        if (survey.isEmpty()) {
            return Slurry.Submission.refused(Slurry.Refusal.NOTHING_TO_WORK_ON, SlurryTexts.NO_SURVEY.with(id));
        }
        final int side = survey.get().side();
        final int nodes = SeismicReach.nodesFor(side);
        if (!enough(level, hub, side)) {
            return SeismicReach.needsExa(side) && Supercomputers.figures(level, hub).readyNodes() >= nodes
                    ? Slurry.Submission.refused(Slurry.Refusal.TOO_SMALL, SlurryTexts.SURVEY_NEEDS_EXA.text())
                    : Slurry.tooSmall(level, hub, nodes);
        }
        final Slurry.Submission sent = Slurry.submit(level, network, hub, JobKind.SEISMIC, survey.get().fileName(),
                nodes, JobWork.of(SeismicReach.BASE_NODES, SeismicReach.BASE_SECONDS) * SeismicReach.areaShare(side),
                Integer.toString(id), owner);
        if (sent.queued() && sent.job() != null) {
            // Sent again, what is imaged of it already stays: the new job goes over the same layers, top down.
            replace(level, network, survey.get().imagedTo(survey.get().imaged(), sent.job().id(),
                    Supercomputers.name(level, hub), nodes));
        }
        return sent;
    }

    /*
     * The survey {@code job} images, imaged to {@code share} at least. Of two jobs on one survey both bring it on, and
     * the one it says it is on is the last one sent.
     */
    private static void image(final ServerLevel level, final NetworkUuid network, final SlurryJob job,
                              final double share) {
        final int id;
        try {
            id = Integer.parseInt(job.detail());
        } catch (final NumberFormatException e) {
            return;
        }
        get(level, network, id).ifPresent(survey -> {
            final boolean last = job.id() >= survey.job();
            replace(level, network, survey.imagedTo(Math.max(survey.imaged(), share), last ? job.id() : survey.job(),
                    survey.machine(), last ? job.nodes() : survey.nodes()));
        });
    }

    private static void replace(final ServerLevel level, final NetworkUuid network, final SeismicSurvey survey) {
        final Kept kept = keptOf(level, network);
        final List<SeismicSurvey> surveys = new ArrayList<>(kept.surveys());
        surveys.replaceAll(old -> old.id() == survey.id() ? survey : old);
        save(level, network, new Kept(kept.next(), surveys));
    }

    private static Kept keptOf(final ServerLevel level, final NetworkUuid network) {
        return STATE.get(level).getOrDefault(network.value().toString(), Kept.NONE);
    }

    private static void save(final ServerLevel level, final NetworkUuid network, final Kept kept) {
        STATE.update(level, all -> {
            final Map<String, Kept> next = new HashMap<>(all);
            next.put(network.value().toString(), kept);
            return Map.copyOf(next);
        });
    }

    /* One network's surveys: the number its next one gets, and the surveys, the newest last. */
    private record Kept(int next, List<SeismicSurvey> surveys) {

        static final Kept NONE = new Kept(1, List.of());

        Kept {
            surveys = List.copyOf(surveys);
        }
    }
}
