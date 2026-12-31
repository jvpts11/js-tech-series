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
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Two players at one computer, each with a desktop that says what it opened, moved and closed itself: what the other
 * did meanwhile stands, and the windows are the computer's.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class SharedDesktopGameTests {

    private static final String ARENA = "empty";
    private static final IHostAddress HOST = IHostAddress.of(new BlockPos(41, 70, -12));
    private static final int EDITOR = 11;
    private static final int FILES = 12;
    private static final int CALCULATOR = 13;

    private SharedDesktopGameTests() {
    }

    /** One player opens two programs, then the other, whose desktop knows of neither, opens a third: all three stay. */
    @GameTest(template = ARENA)
    public static void windows_theOtherPlayerOpenedStay(final GameTestHelper helper) {
        final List<OpenWindow> machine = SharedWindows.merged(List.of(), List.of(window(EDITOR, 0), window(FILES, 1)),
                List.of(), List.of(EDITOR, FILES));
        helper.assertTrue(numbers(machine).equals(List.of(EDITOR, FILES)), "the first's two; got " + numbers(machine));
        final List<OpenWindow> both = SharedWindows.merged(machine, List.of(window(CALCULATOR, 0)), List.of(),
                List.of(CALCULATOR));
        helper.assertTrue(numbers(both).equals(List.of(EDITOR, FILES, CALCULATOR)),
                "the second's over the first's; got " + numbers(both));
        helper.assertTrue(both.stream().map(OpenWindow::opened).sorted().toList().equals(List.of(0, 1, 2)),
                "each with a place of its own in the order they were opened");
        final List<OpenWindow> after = SharedWindows.merged(both, List.of(window(FILES, 1)), List.of(EDITOR), List.of());
        helper.assertTrue(numbers(after).equals(List.of(CALCULATOR, FILES)),
                "what the first closed is gone, and the second's is not; got " + numbers(after));
        helper.succeed();
    }

    /** A window one player closed does not come back because the other's desktop still told of it. */
    @GameTest(template = ARENA)
    public static void windows_closedByTheOtherPlayerStayClosed(final GameTestHelper helper) {
        final List<OpenWindow> machine = SharedWindows.merged(List.of(window(EDITOR, 0), window(FILES, 1)), List.of(),
                List.of(EDITOR), List.of());
        final List<OpenWindow> late = SharedWindows.merged(machine, List.of(window(EDITOR, 0), window(FILES, 1)),
                List.of(), List.of());
        helper.assertTrue(numbers(late).equals(List.of(FILES)), "it stays closed; got " + numbers(late));
        helper.succeed();
    }

    /** Where a window stands is said by whoever moved it last; what is in it is the computer's, told change by change. */
    @GameTest(template = ARENA)
    public static void windows_keepWhatTheComputerKnowsIsInThem(final GameTestHelper helper) {
        final OpenWindow typed = window(EDITOR, 0).withState("text=both of us");
        final List<OpenWindow> now = SharedWindows.merged(List.of(typed), List.of(new OpenWindow("jsc:editor", 40, 50, 200,
                120, false, false, "text=an old one", 1, 0, EDITOR)), List.of(), List.of());
        helper.assertTrue(now.size() == 1 && now.getFirst().x() == 40 && now.getFirst().y() == 50, "it was moved");
        helper.assertTrue(now.getFirst().state().equals(typed.state()), "with its text; got " + now.getFirst().state());
        helper.succeed();
    }

    /** What was kept of a window's changes goes as it closes, so that the next one of its number begins anew. */
    @GameTest(template = ARENA)
    public static void windows_changesAreLetGoAsTheyClose(final GameTestHelper helper) {
        SharedWindows.logOf(HOST, EDITOR);
        helper.assertTrue(SharedWindows.revisionOf(HOST, FILES) == 0, "one nothing was told of has none");
        SharedWindows.closed(HOST, List.of(EDITOR));
        helper.assertTrue(SharedWindows.revisionOf(HOST, EDITOR) == 0, "and a closed one has none either");
        helper.succeed();
    }

    private static OpenWindow window(final int number, final int opened) {
        return new OpenWindow("jsc:program_" + number, 10, 10, 200, 120, false, false, "", 1, opened, number);
    }

    private static List<Integer> numbers(final List<OpenWindow> windows) {
        return windows.stream().map(OpenWindow::id).toList();
    }
}
