/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.client.os.web.BrowserEngine;
import dev.jstech.computers.client.os.web.BrowserView;
import dev.jstech.computers.client.os.web.PageButton;
import dev.jstech.computers.gui.layout.BrowserLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.HttpRefusal;
import dev.jstech.computers.operation.payload.network.BrowsePayload;
import dev.jstech.tests.JsTests;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A browser goes on past a certificate it cannot trust only when the player asks for that on the page saying so: not
 * by asking for the details, and not by a press meant for a page that is already gone.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class BrowserCertificateGameTests {

    private static final String ARENA = "empty";
    private static final String BANK = "https://bank/";
    private static final String SHOP = "http://shop/";

    private BrowserCertificateGameTests() {
    }

    /** Show Details shows them and asks for nothing; going on is a press of its own, and is not verified. */
    @GameTest(template = ARENA)
    public static void details_showWithoutGoingOn(final GameTestHelper helper) {
        final List<String> asked = new ArrayList<>();
        final BrowserEngine engine = onTheWarning(asked);
        engine.pageButton(button(PageButton.Action.DETAILS));
        helper.assertTrue(engine.details() && engine.phase() == BrowserView.Phase.REFUSED,
                "the details are shown on the same page; got " + engine.phase());
        helper.assertValueEqual(asked, List.of(SHOP + " verified", BANK + " verified"), "what was asked for");
        engine.pageButton(button(PageButton.Action.DETAILS));
        helper.assertTrue(!engine.details(), "a second press hides them again");
        engine.pageButton(button(PageButton.Action.PROCEED));
        helper.assertValueEqual(asked.getLast(), BANK + " not verified", "what going on asks for");
        helper.succeed();
    }

    /** While the page behind is on its way, the warning's buttons do nothing more: no page skipped, no host let by. */
    @GameTest(template = ARENA)
    public static void goBack_leavesNothingToPressTwice(final GameTestHelper helper) {
        final List<String> asked = new ArrayList<>();
        final BrowserEngine engine = onTheWarning(asked);
        engine.pageButton(button(PageButton.Action.GO_BACK));
        final int then = asked.size();
        helper.assertTrue(engine.phase() == BrowserView.Phase.LOADING && SHOP.equals(engine.url()),
                "the page behind is on its way; got " + engine.phase() + " of " + engine.url());
        engine.pageButton(button(PageButton.Action.GO_BACK));
        engine.pageButton(button(PageButton.Action.PROCEED));
        helper.assertTrue(asked.size() == then && SHOP.equals(engine.url()),
                "the presses after it change nothing; asked " + asked + ", at " + engine.url());
        helper.succeed();
    }

    /* A browser on the page that says the bank's certificate has run out, the shop's page behind it. */
    private static BrowserEngine onTheWarning(final List<String> asked) {
        final BrowserEngine engine = new BrowserEngine((method, url, body, headers, verify) -> asked.add(url
                + (verify ? " verified" : " not verified")), true);
        engine.go(SHOP);
        engine.accept(answer(SHOP, 200, HttpRefusal.NONE));
        engine.go(BANK);
        engine.accept(answer(BANK, 0, HttpRefusal.CERT_EXPIRED));
        return engine;
    }

    private static PageButton button(final PageButton.Action action) {
        return PageButton.of(new BrowserLayout.Box(0, 0, 1, 1), action);
    }

    private static BrowsePayload answer(final String url, final int status, final HttpRefusal refusal) {
        return new BrowsePayload(IHostAddress.NOWHERE, 1, url, status, List.of("Content-Type: text/html"),
                "<title>A page</title>", refusal.serializedName(), "", false, 1);
    }
}
