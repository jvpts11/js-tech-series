/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.core;

import dev.jstech.core.input.CoreKeys;
import dev.jstech.core.input.KeyAction;
import dev.jstech.core.input.KeyActions;
import dev.jstech.tests.JsTests;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The keys every mod of the series starts with. Two of them on one key means that only one ever answers, which no
 * mod sees by itself, since each is right alone: here they are all loaded together.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class KeyDefaultsGameTests {

    private static final String ARENA = "empty";
    /* The one pair meant to share a key: the diagram of forces does not open while a camera path records. */
    private static final Set<KeyAction> SHARED = Set.of(CoreKeys.STRUCTURE_FORCES, CoreKeys.KEEP_KEYFRAME);

    private KeyDefaultsGameTests() {
    }

    @GameTest(template = ARENA)
    public static void defaults_giveNoKeyTwoThingsToDo(final GameTestHelper helper) {
        final Map<Integer, List<KeyAction>> walking = new HashMap<>();
        final Map<Integer, List<KeyAction>> steering = new HashMap<>();
        for (final KeyAction action : KeyActions.all()) {
            if (action.defaultKey() != KeyAction.NO_KEY) {
                // At a helm its own keys go first, so one of them may be a key that does something else on foot.
                (action.atTheHelm() ? steering : walking).computeIfAbsent(action.defaultKey(),
                        key -> new ArrayList<>()).add(action);
            }
        }
        final List<String> twice = new ArrayList<>();
        for (final Map<Integer, List<KeyAction>> held : List.of(walking, steering)) {
            for (final List<KeyAction> actions : held.values()) {
                if (actions.size() > 1 && !SHARED.equals(Set.copyOf(actions))) {
                    twice.add(actions.stream().map(action -> action.id().toString()).toList().toString());
                }
            }
        }
        helper.assertTrue(!walking.isEmpty(), "The series declares keys");
        helper.assertTrue(twice.isEmpty(), "Each key does one thing until the player changes it, but these share: "
                + twice);
        helper.succeed();
    }
}
