/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.ai.DatasetFile;
import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.api.planner.IPlannerStatistic;
import dev.jstech.computers.api.planner.PlanStep;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.core.format.UnitFormatter;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The Plan Coach (computers/docs/design/ai.md): NextgreIQL's learned cost estimator. A model trained on the plans a
 * database timed ({@code SAMPLE PLANS OF}), loaded on the network, reckons each step from the times the network
 * measured, even with the planner's measured-times rule off, off by what its accuracy leaves; the Statistics list
 * says what it is and how far off it runs.
 */
@TextHolder
public final class PlanCoach implements IPlannerStatistic {

    @Nullable
    private final Coach coach;
    @Nullable
    private final Map<String, Long> perRun;
    @Nullable
    private final BiFunction<String, Boolean, String> keys;

    public static final TextKey NAME = TextKey.of("jsc.neural.plan_coach", "Cost estimator");
    public static final TextKey LEARNED = TextKey.of("jsc.neural.plan_coach.learned",
            "Plan Coach, learned: %s %s, off by %s%% (rules: %s%%), trained on %s plans");
    public static final TextKey NONE = TextKey.of("jsc.neural.plan_coach.none",
            "the rules (load a model trained on timed plans to learn them)");
    /** What the planner's rules miss by on a step they guess, as a share in percent. */
    public static final int RULES_OFF_PERCENT = 31;

    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "plan_coach");
    private static final String ITEM_KIND = "item|";
    private static final int BASIS_POINTS = 10_000;

    private PlanCoach(@Nullable final Coach coach, @Nullable final Map<String, Long> perRun,
                      @Nullable final BiFunction<String, Boolean, String> keys) {
        this.coach = coach;
        this.perRun = perRun;
        this.keys = keys;
    }

    /** The statistic the planner lists, which reads the coach of whichever network asks. */
    public static PlanCoach listed() {
        return new PlanCoach(null, null, null);
    }

    /**
     * The coach of {@code mainframe}'s network as the planner reckons with it, the times it measured as {@code perRun}
     * under the keys {@code keys} makes; empty when no such model is loaded.
     */
    public static Optional<PlanCoach> of(final ServerLevel level, final MainframeBlockEntity mainframe,
                                         final Map<String, Long> perRun,
                                         final BiFunction<String, Boolean, String> keys) {
        return coachOf(level, mainframe.networkUuid()).map(coach -> new PlanCoach(coach, Map.copyOf(perRun), keys));
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    @Override
    public Component name() {
        return GameText.component(NAME.text());
    }

    @Override
    public Component read(final ServerLevel level, final BlockPos mainframe) {
        final NetworkUuid network = Loaded.blockEntity(level, mainframe) instanceof MainframeBlockEntity core
                ? core.networkUuid() : null;
        return coachOf(level, network).map(found -> GameText.component(LEARNED.with(
                found.architecture(), UnitFormatter.forCurrentLocale().compact(found.parameters()),
                found.offPercent(), RULES_OFF_PERCENT, UnitFormatter.forCurrentLocale().compact(found.plans()))))
                .orElse(GameText.component(NONE.text()));
    }

    /** A step reckoned from the times the network measured, off by what the model's accuracy leaves. */
    @Override
    public long estimate(final PlanStep step) {
        if (coach == null || perRun == null || keys == null) {
            return -1L;
        }
        // Timed as the planner keys a step's result: an item key's id, its kind before its registry id.
        final Long measured = perRun.get(keys.apply(ITEM_KIND + step.item(), step.machine()));
        if (measured == null || measured <= 0L) {
            return -1L;
        }
        // Off in a direction of its own for each item, as a model's error is: never a coin tossed per plan.
        final int sign = (step.item().hashCode() & 1) == 0 ? 1 : -1;
        final long exact = measured * Math.max(1L, step.runs());
        return Math.max(1L, exact + sign * exact * coach.offPercent() / 100L);
    }

    /* The loaded model of {@code network} that learned timed plans, the most accurate. */
    private static Optional<Coach> coachOf(final ServerLevel level, @Nullable final NetworkUuid network) {
        if (network == null) {
            return Optional.empty();
        }
        final NeuralState state = NeuralState.of(level.getServer());
        Coach best = null;
        for (final List<NeuralState.Loaded> machine : state.allLoaded().values()) {
            for (final NeuralState.Loaded loaded : machine) {
                if (!loaded.network().equals(network)) {
                    continue;
                }
                // A plans dataset is named for the database that timed the plans; the model knows it by that name.
                for (final NeuralState.DatasetEntry dataset : state.datasets(network)) {
                    final String database = dataset.dataset().item();
                    if (dataset.dataset().kind() != DatasetFile.Kind.PLANS || !loaded.model().costs(database)) {
                        continue;
                    }
                    final int bp = loaded.model().accuracyBp(database, ModelFile.Use.COSTS);
                    if (best == null || bp > best.accuracyBp()) {
                        best = new Coach(loaded.model().architecture().serializedName(), loaded.model().parameters(),
                                bp, loaded.model().learnedSamples());
                    }
                }
            }
        }
        return Optional.ofNullable(best);
    }

    /** A coach: what it is built on, its size, how often it comes out right, and the plans it learned. */
    private record Coach(String architecture, long parameters, int accuracyBp, long plans) {

        /** How far off its estimates run, in percent. */
        int offPercent() {
            return Math.max(0, (BASIS_POINTS - accuracyBp) / 100);
        }
    }
}
