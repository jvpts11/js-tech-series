/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.client.os.web.BrowserEngine;
import dev.jstech.computers.client.os.web.PageButton;
import dev.jstech.computers.gui.layout.BrowserLayout;
import dev.jstech.tests.JsTests;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The search box of a browser's start page (computers/docs/design/internet.md): a press on it gives the address the
 * typing, and Search goes to what was typed.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class BrowserStartPageGameTests {

    private static final String ARENA = "empty";

    private BrowserStartPageGameTests() {
    }

    @GameTest(template = ARENA)
    public static void searchBox_takesTheTypingAndSearchGoesToIt(final GameTestHelper helper) {
        final List<String> asked = new ArrayList<>();
        final BrowserEngine engine = new BrowserEngine((method, url, body, headers, verify) -> asked.add(url), true);
        engine.escaped();
        helper.assertFalse(engine.takesTyping(), "with the typing let go, a key goes nowhere");
        engine.pageButton(button(PageButton.Action.TYPE));
        helper.assertTrue(engine.typingAddress(), "a press on the box gives the address the typing");
        for (final char c : "shop".toCharArray()) {
            engine.typed(c);
        }
        helper.assertTrue(asked.isEmpty(), "nothing is asked for while it is typed; got " + asked);
        engine.pageButton(button(PageButton.Action.SEARCH));
        helper.assertValueEqual(asked, List.of("http://shop"), "what Search asks for");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void search_withNothingTypedStaysOnTheStartPage(final GameTestHelper helper) {
        final List<String> asked = new ArrayList<>();
        final BrowserEngine engine = new BrowserEngine((method, url, body, headers, verify) -> asked.add(url), true);
        engine.pageButton(button(PageButton.Action.SEARCH));
        helper.assertTrue(asked.isEmpty() && BrowserEngine.HOME.equals(engine.url()) && !engine.canGoBack(),
                "the start page stays; asked " + asked + ", at " + engine.url());
        helper.succeed();
    }

    private static PageButton button(final PageButton.Action action) {
        return PageButton.of(new BrowserLayout.Box(0, 0, 1, 1), action);
    }
}
