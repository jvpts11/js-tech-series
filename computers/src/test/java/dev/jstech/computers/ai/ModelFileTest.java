/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ModelFileTest {

    private static final UUID ID = UUID.fromString("00000000-0000-0000-0000-00000000c10a");

    @Test
    void create_makesAnUntrainedModelWhoseWeightsAreStillToBeWritten() {
        final ModelFile model = model();
        assertFalse(model.made());
        assertFalse(model.trained());
        assertEquals(14_000_000_000L, model.bytes(), "a 7 B model weighs 14 GB untrained");
        assertTrue(model.writing(ModelFile.WRITTEN).made());
    }

    @Test
    void trainedOn_learnsTheItemAtWhatItsSamplesReach() {
        final ModelFile trained = model().writing(ModelFile.WRITTEN)
                .trainedOn(DatasetFile.ofItems("minecraft:diamond", 4_096L, 0L, ""), "diamond-v1.mdl");
        assertTrue(trained.generates("minecraft:diamond"));
        assertEquals(9_900, trained.accuracyBp("minecraft:diamond", ModelFile.Use.GENERATES));
        assertEquals("diamond-v1.mdl", trained.parent(), "the generation it came from");
        assertFalse(trained.collapsed());
    }

    @Test
    void trainedOn_aStockSeriesTeachesForecastingAndNoMaking() {
        final List<Long> steady = new ArrayList<>(Collections.nCopies(30, 5L));
        final ModelFile trained = model().writing(ModelFile.WRITTEN)
                .trainedOn(DatasetFile.ofStock("minecraft:diamond", steady), "");
        assertTrue(trained.forecasts("minecraft:diamond"), "the series teaches the diamonds' stock");
        assertFalse(trained.generates("minecraft:diamond"), "and nothing of making them");
        assertEquals(0, trained.accuracyBp("minecraft:diamond", ModelFile.Use.GENERATES));
    }

    @Test
    void trainedOn_learnsEachSampleOfADatasetOnceAndOnlyItsGrowthAfter() {
        final DatasetFile dataset = DatasetFile.ofItems("minecraft:diamond", 100L, 0L, "");
        final ModelFile once = model().writing(ModelFile.WRITTEN).trainedOn(dataset, "");
        final ModelFile again = once.trainedOn(dataset, "");
        assertEquals(once, again, "the same dataset again teaches nothing more");
        assertEquals(0L, again.unseen(dataset));
        final DatasetFile grown = DatasetFile.ofItems("minecraft:diamond", 150L, 0L, "").asGrowthOf(dataset);
        assertEquals(50L, again.unseen(grown), "only what it grew by is new");
        assertEquals(150L, again.trainedOn(grown, "").learnedSamples());
    }

    @Test
    void trainedOn_carriesTheSyntheticShareAndCollapsesPastHalf() {
        final ModelFile once = model().writing(ModelFile.WRITTEN)
                .trainedOn(DatasetFile.ofItems("minecraft:gold_ingot", 1_000L, 400L, ""), "");
        assertEquals(4_000, once.syntheticBp());
        assertFalse(once.collapsed());
        final ModelFile twice = once.trainedOn(DatasetFile.ofItems("minecraft:gold_ingot", 1_000L, 800L, ""), "");
        assertEquals(6_000, twice.syntheticBp(), "the share passes on and grows");
        assertTrue(twice.collapsed());
    }

    @Test
    void read_givesBackWhatWriteWroteNameAndIconIncluded() {
        final ModelFile trained = model().writing(ModelFile.WRITTEN).renamed("Diamond Forge", "item:minecraft:diamond",
                "cyan").trainedOn(DatasetFile.ofItems("minecraft:diamond", 1_024L, 0L, ""), "diamond-v1.mdl");
        assertEquals(trained, ModelFile.read(trained.write()));
        assertNull(ModelFile.read("not a model"));
    }

    private static ModelFile model() {
        return ModelFile.create(ID, "diamond", "item:minecraft:diamond", "cyan", Architecture.TRANSFORMER,
                7_000_000_000L, 32_768L);
    }
}
