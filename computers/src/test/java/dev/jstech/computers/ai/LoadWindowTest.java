/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class LoadWindowTest {

    private static final long GB = 1L << 30;
    private static final String STONE = "minecraft:stone";
    private static final String GOLD = "minecraft:gold_ingot";
    private static final String NETHERITE = "minecraft:netherite_ingot";
    private static final AiList LIST = AiList.defaults();

    @Test
    void of_isTheWholeWindowWhereThereIsMemoryForIt() {
        final ModelFile model = transformer(900_000_000L, STONE);
        assertEquals(model.window(), LoadWindow.of(model, LIST::tokens, 2_048L * GB, 0L));
        assertEquals(model.window(), LoadWindow.of(model, LIST::tokens, 0L, 2_048L * GB), "system memory counts");
    }

    @Test
    void of_isWhatTheDearestItemThatFitsTakes() {
        final ModelFile model = transformer(900_000_000L, STONE, GOLD, NETHERITE);
        assertEquals(600_000L, LoadWindow.of(model, LIST::tokens, 96L * GB, 0L), "gold fits, netherite does not");
        assertEquals(3_000L, LoadWindow.of(model, LIST::tokens, 8L * GB, 0L), "and on a small card, stone alone");
    }

    @Test
    void of_isWhatTheCheapestItemTakesWhereNoneFits() {
        final ModelFile model = transformer(900_000_000L, GOLD, NETHERITE);
        final long window = LoadWindow.of(model, LIST::tokens, 8L * GB, 0L);
        assertEquals(600_000L, window);
        assertNull(Offload.place(SpokenWindow.bytes(model, window), 8L * GB, 0L), "so the LOAD is refused");
    }

    @Test
    void of_leavesOutWhatIsOffTheListAndWhatItOnlyForecasts() {
        final ModelFile model = new ModelFile(new UUID(0L, 2L), "odd", "", "", Architecture.TRANSFORMER,
                900_000_000L, Architecture.TRANSFORMER.largestWindow(), List.of(
                known("minecraft:nether_star", ModelFile.Use.GENERATES), known(GOLD, ModelFile.Use.FORECASTS),
                known(STONE, ModelFile.Use.GENERATES)), 3_072L, 0L, "", ModelFile.WRITTEN, List.of());
        assertEquals(3_000L, LoadWindow.of(model, LIST::tokens, 96L * GB, 0L));
    }

    @Test
    void of_isTheShortestWorthHavingForOneThatMakesNothing() {
        final ModelFile forecaster = new ModelFile(new UUID(0L, 3L), "seer", "", "", Architecture.TRANSFORMER,
                900_000_000L, Architecture.TRANSFORMER.largestWindow(), List.of(known(GOLD,
                ModelFile.Use.FORECASTS)), 30L, 0L, "", ModelFile.WRITTEN, List.of());
        assertEquals(SpokenWindow.LEAST, LoadWindow.of(forecaster, LIST::tokens, 96L * GB, 0L));
    }

    @Test
    void of_leavesAnArchitectureWithNoWindowWithout() {
        final ModelFile recurrent = ModelFile.create(new UUID(0L, 4L), "tide", "", "", Architecture.RNN, 1_000_000L,
                4_096L).writing(ModelFile.WRITTEN);
        assertEquals(0L, LoadWindow.of(recurrent, LIST::tokens, GB, 0L));
        assertEquals(0L, LoadWindow.of(recurrent, LIST::tokens, 0L, 0L));
    }

    /* The largest model the world hands out makes even its dearest item on a full AI Rack of the Exa. */
    @Test
    void of_loadsTheLargestFoundModelsOnTheLargestRack() {
        final long rack = ModelRoom.of(HardwareEra.EXA);
        final ModelFile vast = transformer(2_000_000_000_000L, NETHERITE);
        assertNotNull(Offload.place(SpokenWindow.bytes(vast, 30_000_000L), rack, 0L));
        assertEquals(30_000_000L, LoadWindow.of(vast, LIST::tokens, 125_000L * GB, 0L), "with less, what it takes");
    }

    private static ModelFile transformer(final long parameters, final String... items) {
        final List<ModelFile.Known> knows = new ArrayList<>();
        for (final String item : items) {
            knows.add(known(item, ModelFile.Use.GENERATES));
        }
        return new ModelFile(new UUID(0L, 1L), "found", "", "", Architecture.TRANSFORMER, parameters,
                Architecture.TRANSFORMER.largestWindow(), knows, 1_024L * items.length, 0L, "", ModelFile.WRITTEN,
                List.of());
    }

    private static ModelFile.Known known(final String item, final ModelFile.Use use) {
        return new ModelFile.Known(item, 9_000, 1_024L, use);
    }
}
