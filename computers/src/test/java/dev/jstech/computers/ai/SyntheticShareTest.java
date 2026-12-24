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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/* The synthetic share a model collapses by is of what taught it to make items: nothing else it learns dilutes it. */
class SyntheticShareTest {

    private static final String DIAMOND = "minecraft:diamond";
    private static final int COLLAPSED_ACCURACY = 6_930;

    @Test
    void stockAndPlans_leaveACollapsedModelCollapsed() {
        final ModelFile collapsed = halfSynthetic();
        assertTrue(collapsed.collapsed(), "half of what it learned to make diamonds from was synthetic");
        assertEquals(COLLAPSED_ACCURACY, collapsed.accuracyBp(DIAMOND, ModelFile.Use.GENERATES));

        final ModelFile after = collapsed
                .trainedOn(DatasetFile.ofStock("minecraft:iron_ingot", Collections.nCopies(30, 64L)), "")
                .trainedOn(DatasetFile.ofPlans("shop", 4_096L), "");

        assertTrue(after.forecasts("minecraft:iron_ingot") && after.costs("shop"), "it learned both");
        assertEquals(5_000, after.syntheticBp(), "and the share is as it was");
        assertTrue(after.collapsed());
        assertEquals(COLLAPSED_ACCURACY, after.accuracyBp(DIAMOND, ModelFile.Use.GENERATES));
    }

    @Test
    void naturalSamples_areWhatBringsTheShareDown() {
        final ModelFile after = halfSynthetic().trainedOn(DatasetFile.ofItems(DIAMOND, 1_024L, 0L, ""), "");
        assertEquals(2_500, after.syntheticBp());
        assertFalse(after.collapsed());
    }

    @Test
    void read_countsTheShareOfAModelDilutedBeforeAsItIs() {
        final ModelFile written = halfSynthetic()
                .trainedOn(DatasetFile.ofStock("minecraft:iron_ingot", Collections.nCopies(30, 64L)), "");
        final ModelFile read = ModelFile.read(written.write());
        assertEquals(1_054L, read.learnedSamples(), "the file still says every sample it learned from");
        assertEquals(5_000, read.syntheticBp());
    }

    @Test
    void aModelThatOnlyForecasts_hasNoSyntheticShare() {
        final ModelFile forecaster = made().trainedOn(DatasetFile.ofStock(DIAMOND, List.of(3L, 2L, 1L)), "");
        assertEquals(0, forecaster.syntheticBp());
        assertFalse(forecaster.collapsed());
    }

    @Test
    void aStockThatNeverWas_teachesNothing() {
        final DatasetFile nothing = DatasetFile.ofStock(DIAMOND, Collections.nCopies(30, 0L));
        final ModelFile model = halfSynthetic();
        assertEquals(0L, nothing.learnable());
        assertEquals(0L, model.unseen(nothing));
        assertEquals(model, model.trainedOn(nothing, "elsewhere.mdl"), "it is the model it was");
    }

    @Test
    void aStockThatRanOut_stillTeachesHowItWent() {
        assertEquals(4L, DatasetFile.ofStock(DIAMOND, List.of(9L, 4L, 0L, 0L)).learnable());
    }

    private static ModelFile halfSynthetic() {
        return made().trainedOn(DatasetFile.ofItems(DIAMOND, 1_024L, 512L, ""), "");
    }

    private static ModelFile made() {
        return ModelFile.create(new UUID(0L, 7L), "diamond", "item:minecraft:diamond", "cyan",
                Architecture.TRANSFORMER, 7_000_000_000L, 4_194_304L).writing(ModelFile.WRITTEN);
    }
}
