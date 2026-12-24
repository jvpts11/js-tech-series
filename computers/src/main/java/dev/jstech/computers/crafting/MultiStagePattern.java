/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.util.Sizes;
import dev.jstech.core.util.Utf8Text;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.List;
import java.util.Optional;
import net.minecraft.world.item.ItemStack;

/**
 * An ordered pipeline of stages, each either a bench {@link CraftingPattern} or a {@link ProcessingPattern}.
 * Stage N+1 starts only once stage N has produced its result; stage 1's inputs come from the network and each
 * later stage chains the previous one's output. If any stage times out, the whole craft fails visibly: a bench
 * stage gives back to the network what it had taken for its grid, while what a processing stage had already fed
 * into its machine stays in that machine, in the world, where the player can collect it. Nothing is lost either
 * way. Fluids are only valid inside processing stages.
 */
public record MultiStagePattern(List<Stage> stages, String name, String note) {

    /** A pipeline without an author's name or note: it goes by its final result. */
    public MultiStagePattern(final List<Stage> stages) {
        this(stages, "", "");
    }

    /** One stage: exactly one of {@code bench}/{@code proc} is present. */
    public record Stage(Optional<CraftingPattern> bench, Optional<ProcessingPattern> proc) {

        public static Stage bench(final CraftingPattern pattern) {
            return new Stage(Optional.of(pattern), Optional.empty());
        }

        public static Stage proc(final ProcessingPattern pattern) {
            return new Stage(Optional.empty(), Optional.of(pattern));
        }

        public boolean isProcessing() {
            return proc.isPresent();
        }

        public static final Codec<Stage> CODEC = RecordCodecBuilder.create(i -> i.group(
                CraftingPattern.CODEC.optionalFieldOf("bench").forGetter(Stage::bench),
                ProcessingPattern.CODEC.optionalFieldOf("proc").forGetter(Stage::proc)
        ).apply(i, Stage::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, Stage> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.optional(CraftingPattern.STREAM_CODEC), Stage::bench,
                        ByteBufCodecs.optional(ProcessingPattern.STREAM_CODEC), Stage::proc,
                        Stage::new);
    }

    public MultiStagePattern {
        stages = List.copyOf(stages);
        name = Utf8Text.field(name, CraftingPattern.MAX_NAME);
        note = Utf8Text.field(note, CraftingPattern.MAX_NOTE);
    }

    public static final Codec<MultiStagePattern> CODEC = RecordCodecBuilder.create(i -> i.group(
            WholeReads.listOf(Stage.CODEC).fieldOf("stages").forGetter(MultiStagePattern::stages),
            Codec.STRING.optionalFieldOf("name", "").forGetter(MultiStagePattern::name),
            Codec.STRING.optionalFieldOf("note", "").forGetter(MultiStagePattern::note)
    ).apply(i, MultiStagePattern::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, MultiStagePattern> STREAM_CODEC =
            StreamCodec.composite(
                    Stage.STREAM_CODEC.apply(ByteBufCodecs.list(64)), MultiStagePattern::stages,
                    ByteBufCodecs.stringUtf8(CraftingPattern.MAX_NAME), MultiStagePattern::name,
                    ByteBufCodecs.stringUtf8(CraftingPattern.MAX_NOTE), MultiStagePattern::note,
                    MultiStagePattern::new);

    /** What the pipeline is called where it is listed: its name, or its final result's when it has none. */
    public String displayName() {
        return displayText().english();
    }

    /** The same, as text: a result's name reaches each player in their own language. */
    public Text displayText() {
        if (!name.isEmpty()) {
            return Text.literal(name);
        }
        final Stage last = finalStage();
        final StorageKey key = last == null ? null : outputKey(last);
        return key == null ? RecipeTexts.UNNAMED_PIPELINE.text() : GameText.of(key.displayName());
    }

    /**
     * Whether {@code other} is the same pipeline: the same stages in the same order, each the same recipe, whatever
     * each is called. Two pipelines that end in the same thing by different ways are two recipes.
     */
    public boolean sameRecipe(final MultiStagePattern other) {
        if (stages.size() != other.stages.size()) {
            return false;
        }
        for (int i = 0; i < stages.size(); i++) {
            if (!sameStage(stages.get(i), other.stages.get(i))) {
                return false;
            }
        }
        return true;
    }

    /** The same pipeline under a new name and note. */
    public MultiStagePattern withName(final String newName, final String newNote) {
        return new MultiStagePattern(stages, newName, newNote);
    }

    /** The same pipeline with every bench stage's tagged cells resolved by {@code chooser}. */
    public MultiStagePattern resolved(final Function<String, ItemStack> chooser) {
        final List<Stage> out = new ArrayList<>(stages.size());
        for (final Stage stage : stages) {
            out.add(stage.bench().isPresent() ? Stage.bench(stage.bench().get().resolved(chooser)) : stage);
        }
        return new MultiStagePattern(out, name, note);
    }

    /** The last stage, which produces the multi-stage's final result; null if the pipeline is empty. */
    public Stage finalStage() {
        return stages.isEmpty() ? null : stages.get(stages.size() - 1);
    }

    /**
     * How much each stage must produce for the pipeline to deliver {@code finalRequested} of its final result,
     * walked backwards: the last stage produces the request itself, and every earlier stage produces exactly
     * what the stage after it consumes of that output over its runs. Nine nuggets (one ingot makes nine) is
     * therefore one smelted ingot, and one iron block (nine ingots) is nine. A stage whose output the next
     * stage does not list falls back to the next stage's own demand.
     */
    public long[] stageDemands(final long finalRequested) {
        final long[] demand = new long[stages.size()];
        if (stages.isEmpty()) {
            return demand;
        }
        demand[stages.size() - 1] = Math.max(1, finalRequested);
        for (int i = stages.size() - 2; i >= 0; i--) {
            final Stage next = stages.get(i + 1);
            final long runsOfNext = Sizes.ceilDiv(demand[i + 1], Math.max(1, outputPerRun(next)));
            final StorageKey produced = outputKey(stages.get(i));
            final long consumed = produced == null ? 0 : inputOver(next, produced, runsOfNext);
            demand[i] = consumed > 0 ? consumed : demand[i + 1];
        }
        return demand;
    }

    /** How many of its final result one run of the whole pipeline makes: one run of its last stage. */
    public long yieldPerRun() {
        final Stage last = finalStage();
        return last == null ? 0L : outputPerRun(last);
    }

    /**
     * What one run of the whole pipeline takes from outside it: every stage's inputs over the runs it needs to
     * feed the next, less what an earlier stage makes for it.
     */
    public Map<StorageKey, Long> outsideInputs() {
        final long[] demand = stageDemands(yieldPerRun());
        final Set<StorageKey> madeInside = new HashSet<>();
        final Map<StorageKey, Long> takes = new LinkedHashMap<>();
        for (int i = 0; i < stages.size(); i++) {
            final Stage stage = stages.get(i);
            final long runs = Sizes.ceilDiv(demand[i], Math.max(1, outputPerRun(stage)));
            final Set<StorageKey> inputs = stage.bench().map(bench -> bench.ingredientTotals().keySet())
                    .orElseGet(() -> stage.proc().map(machine -> Set.copyOf(machine.inputKeys())).orElse(Set.of()));
            for (final StorageKey key : inputs) {
                if (!madeInside.contains(key)) {
                    takes.merge(key, inputOver(stage, key, runs), Sizes::plus);
                }
            }
            final StorageKey made = outputKey(stage);
            if (made != null) {
                madeInside.add(made);
            }
        }
        takes.values().removeIf(amount -> amount <= 0L);
        return takes;
    }

    /*
     * Whether two stages are the same recipe. A stage read from a file or a packet can come with neither a bench nor a
     * machine recipe: it matches nothing but another as empty.
     */
    private static boolean sameStage(final Stage mine, final Stage theirs) {
        if (mine.bench().isPresent()) {
            return theirs.bench().isPresent() && mine.bench().get().sameRecipe(theirs.bench().get());
        }
        if (mine.proc().isPresent()) {
            return theirs.bench().isEmpty() && theirs.proc().isPresent()
                    && mine.proc().get().sameRecipe(theirs.proc().get());
        }
        return theirs.bench().isEmpty() && theirs.proc().isEmpty();
    }

    /** The primary result a stage yields per run: the bench result count, or the primary output's amount. */
    private static long outputPerRun(final Stage stage) {
        if (stage.bench().isPresent()) {
            return stage.bench().get().result().getCount();
        }
        final ProcessingPattern.ProcessingOutput out = stage.proc().map(ProcessingPattern::primaryOutput).orElse(null);
        return out == null ? 1 : out.amount();
    }

    private static StorageKey outputKey(final Stage stage) {
        if (stage.bench().isPresent()) {
            return StorageKey.of(stage.bench().get().result());
        }
        final ProcessingPattern.ProcessingOutput out = stage.proc().map(ProcessingPattern::primaryOutput).orElse(null);
        return out == null ? null : out.key();
    }

    /** How much of {@code key} {@code runs} runs of {@code stage} consume (0 when the stage does not use it). */
    private static long inputOver(final Stage stage, final StorageKey key, final long runs) {
        if (stage.bench().isPresent()) {
            return Sizes.times(stage.bench().get().ingredientTotals().getOrDefault(key, 0L), runs);
        }
        return stage.proc().map(machine -> machine.need(key, runs)).orElse(0L);
    }
}
