/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.client.os.web.BrowserEngine;
import dev.jstech.tests.JsTests;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A browser's address bar edited as every address bar is (computers/docs/design/internet.md): a click into it selects
 * the address whole, so the next one typed takes its place and is not joined to the end of the one that stood there;
 * a second click lets the selection go; Ctrl+A selects it again.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class BrowserAddressGameTests {

    private static final String ARENA = "empty";

    private BrowserAddressGameTests() {
    }

    @GameTest(template = ARENA)
    public static void clickAddress_selectsItSoTheNextAddressTakesItsPlace(final GameTestHelper helper) {
        final List<String> asked = new ArrayList<>();
        final BrowserEngine engine = new BrowserEngine((method, url, body, headers, verify) -> asked.add(url), true);
        type(engine, "a.org");
        engine.entered();
        engine.clickAddress();
        helper.assertTrue(engine.addressSelected(), "a click into the bar selects the address standing in it");
        type(engine, "b.name");
        helper.assertValueEqual(engine.shownAddress(), "b.name", "what the bar shows once another is typed");
        engine.entered();
        helper.assertValueEqual(asked, List.of("http://a.org", "http://b.name"), "what was asked for");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void clickAddress_aSecondTimeLetsTheSelectionGo(final GameTestHelper helper) {
        final BrowserEngine engine = new BrowserEngine((method, url, body, headers, verify) -> {
        }, true);
        type(engine, "a.org");
        engine.clickAddress();
        engine.clickAddress();
        helper.assertFalse(engine.addressSelected(), "a click into a bar already selected lets the selection go");
        type(engine, "/x");
        helper.assertValueEqual(engine.shownAddress(), "a.org/x", "what is typed then goes after the address");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void selectAddress_thenErasing_emptiesTheBar(final GameTestHelper helper) {
        final BrowserEngine engine = new BrowserEngine((method, url, body, headers, verify) -> {
        }, true);
        type(engine, "a.org");
        helper.assertTrue(engine.selectAddress() && engine.addressSelected(), "Ctrl+A selects the address typed");
        engine.erased();
        helper.assertValueEqual(engine.shownAddress(), "", "erasing a selected address leaves the bar empty");
        helper.assertFalse(engine.addressSelected(), "an empty bar has nothing selected");
        helper.succeed();
    }

    private static void type(final BrowserEngine engine, final String text) {
        for (final char c : text.toCharArray()) {
            engine.typed(c);
        }
    }
}
