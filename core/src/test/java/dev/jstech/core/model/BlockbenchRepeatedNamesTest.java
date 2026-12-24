/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import java.util.List;
import org.junit.jupiter.api.Test;

/** A group copied in Blockbench keeps its name, and each still is a bone of its own. */
class BlockbenchRepeatedNamesTest {

    private static final String ARMS = """
            {"meta": {"format_version": "4.5", "model_format": "bedrock"},
             "elements": [{"name": "left", "type": "cube", "uuid": "c1", "from": [0, 0, 0], "to": [1, 1, 1]},
                          {"name": "right", "type": "cube", "uuid": "c2", "from": [4, 0, 0], "to": [5, 1, 1]},
                          {"name": "hand", "type": "cube", "uuid": "c3", "from": [4, 1, 0], "to": [5, 2, 1]}],
             "outliner": [{"name": "arm", "uuid": "g1", "origin": [0, 0, 0], "children": ["c1"]},
                          {"name": "arm", "uuid": "g2", "origin": [4, 0, 0],
                           "children": ["c2", {"name": "hand", "uuid": "g3", "origin": [4, 1, 0],
                                               "children": ["c3"]}]}],
             "animations": [{"name": "wave", "loop": "loop", "length": 1, "animators": {
               "g2": {"name": "arm", "type": "bone", "keyframes": [
                 {"channel": "rotation", "time": 0, "data_points": [{"x": 0, "y": 0, "z": 0}]},
                 {"channel": "rotation", "time": 1, "data_points": [{"x": 0, "y": 0, "z": 90}]}]}}}]}
            """;

    @Test
    void read_groupsOfTheSameNameAreEachABone() {
        final ModelData model = read();
        assertEquals(List.of("arm", "arm_1", "hand"), model.bones().stream().map(ModelBone::name).toList());
        assertEquals(1, model.bone("arm").orElseThrow().cubes().size());
        assertEquals(1, model.bone("arm_1").orElseThrow().cubes().size());
        assertEquals("arm_1", model.bone("hand").orElseThrow().parent(), "a group in the copy hangs from the copy");
    }

    @Test
    void read_anAnimationMovesTheGroupItWasMadeForAndNotItsNamesake() {
        final ModelAnimation wave = read().animations().getFirst();
        assertTrue(wave.bones().containsKey("arm_1"), "the second arm waves: " + wave.bones().keySet());
        assertFalse(wave.bones().containsKey("arm"), "and the first stays still");
    }

    private static ModelData read() {
        return BlockbenchReader.read("arms", JsonParser.parseString(ARMS).getAsJsonObject());
    }
}
