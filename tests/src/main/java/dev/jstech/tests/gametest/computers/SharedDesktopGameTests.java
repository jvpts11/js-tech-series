/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.os.OpenWindow;
import dev.jstech.computers.os.SharedWindows;
import dev.jstech.tests.JsTests;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Two players at one computer, each with a desktop that says only what it has open itself: what the other opened
 * meanwhile stays among the computer's windows, and what a desktop closed is closed.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class SharedDesktopGameTests {

    private static final String ARENA = "empty";
    private static final IHostAddress HOST = IHostAddress.of(new BlockPos(41, 70, -12));
    private static final String EDITOR = "jsc:editor";
    private static final String FILES = "jsc:files";
    private static final String CALCULATOR = "jsc:calculator";

    private SharedDesktopGameTests() {
    }

    /** One player opens two programs, then the other, whose desktop knows of neither, opens a third: all three stay. */
    @GameTest(template = ARENA)
    public static void windows_theOtherPlayerOpenedStay(final GameTestHelper helper) {
        final UUID first = UUID.randomUUID();
        final UUID second = UUID.randomUUID();
        SharedWindows.told(first, HOST, List.of());
        SharedWindows.told(second, HOST, List.of());
        final List<OpenWindow> ofFirst = List.of(window(EDITOR, 0), window(FILES, 1));
        final List<OpenWindow> machine = SharedWindows.merged(first, HOST, List.of(), ofFirst);
        SharedWindows.told(first, HOST, ofFirst);
        helper.assertTrue(keys(machine).equals(List.of(EDITOR, FILES)), "the first's two; got " + keys(machine));
        final List<OpenWindow> ofSecond = List.of(window(CALCULATOR, 0));
        final List<OpenWindow> both = SharedWindows.merged(second, HOST, machine, ofSecond);
        SharedWindows.told(second, HOST, ofSecond);
        helper.assertTrue(keys(both).equals(List.of(EDITOR, FILES, CALCULATOR)),
                "the second's over the first's; got " + keys(both));
        helper.assertTrue(both.stream().map(OpenWindow::opened).toList().equals(List.of(0, 1, 2)),
                "each with a place of its own in the order they were opened");
        // The first closes its editor: that one goes, and the second's calculator does not.
        final List<OpenWindow> after = SharedWindows.merged(first, HOST, both, List.of(window(FILES, 1)));
        helper.assertTrue(keys(after).equals(List.of(CALCULATOR, FILES)), "what it closed is gone; got " + keys(after));
        SharedWindows.forget(first);
        SharedWindows.forget(second);
        helper.succeed();
    }

    /** A player who left the desktop comes back with what they have open taken as it is, and none of it twice. */
    @GameTest(template = ARENA)
    public static void windows_ofADesktopLeftAreNotAddedTwice(final GameTestHelper helper) {
        final UUID player = UUID.randomUUID();
        SharedWindows.told(player, HOST, List.of());
        SharedWindows.left(player, HOST);
        final List<OpenWindow> machine = List.of(window(EDITOR, 0));
        final List<OpenWindow> now = SharedWindows.merged(player, HOST, machine, List.of(window(EDITOR, 0)));
        helper.assertTrue(keys(now).equals(List.of(EDITOR)), "one editor, not two; got " + keys(now));
        helper.succeed();
    }

    private static OpenWindow window(final String key, final int opened) {
        return new OpenWindow(key, 10, 10, 200, 120, false, false, "", 1, opened);
    }

    private static List<String> keys(final List<OpenWindow> windows) {
        return windows.stream().map(OpenWindow::key).toList();
    }
}
