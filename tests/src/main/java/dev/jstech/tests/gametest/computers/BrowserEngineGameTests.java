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
import dev.jstech.computers.client.os.web.BrowserWindows;
import dev.jstech.computers.client.os.web.PageButton;
import dev.jstech.computers.gui.layout.BrowserLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.HttpRefusal;
import dev.jstech.computers.internet.web.PageLayout;
import dev.jstech.computers.internet.web.WebInline;
import dev.jstech.computers.operation.payload.network.BrowsePayload;
import dev.jstech.tests.JsTests;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What a browser keeps when the page asked for never comes (computers/docs/design/internet.md): the page on the glass
 * stays with its own address, so its links go on from there, and an answer that comes late for an older page is not
 * shown as the one asked for last.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class BrowserEngineGameTests {

    private static final String ARENA = "empty";
    private static final String SHOP = "http://shop/";
    private static final String NOWHERE = "http://nosuch/";

    private BrowserEngineGameTests() {
    }

    @GameTest(template = ARENA)
    public static void dismiss_leavesThePageWithItsOwnAddress(final GameTestHelper helper) {
        final BrowserEngine engine = onTheShop();
        engine.pressed(link(NOWHERE));
        engine.accept(refused(NOWHERE));
        helper.assertTrue(engine.phase() == BrowserView.Phase.REFUSED, "the refusal is shown; got " + engine.phase());
        engine.pageButton(PageButton.of(new BrowserLayout.Box(0, 0, 1, 1), PageButton.Action.DISMISS));
        assertOnTheShop(helper, engine);
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void stop_leavesThePageWithItsOwnAddress(final GameTestHelper helper) {
        final BrowserEngine engine = onTheShop();
        engine.go(NOWHERE);
        engine.stop();
        assertOnTheShop(helper, engine);
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void stop_onTheWayBackKeepsThePageBehind(final GameTestHelper helper) {
        final BrowserEngine engine = onTheShop();
        engine.pressed(link("cart.html"));
        engine.accept(page(1, "http://shop/cart.html"));
        engine.back();
        engine.stop();
        helper.assertTrue(engine.url().endsWith("cart.html"), "the page on the glass is the cart; got " + engine.url());
        helper.assertTrue(engine.back() && SHOP.equals(engine.url()),
                "the shop is still the page behind it; got " + engine.url());
        helper.succeed();
    }

    /** Two pages asked for one after the other: what the first site answers in the end is dropped. */
    @GameTest(template = ARENA)
    public static void renew_dropsTheAnswerToThePageAskedForBefore(final GameTestHelper helper) {
        final List<BrowsePayload> taken = new ArrayList<>();
        final int slow = BrowserWindows.open(taken::add);
        final int fast = BrowserWindows.renew(slow);
        BrowserWindows.accept(page(slow, SHOP));
        helper.assertTrue(taken.isEmpty(), "the page asked for before is not taken; got " + taken);
        BrowserWindows.accept(page(fast, NOWHERE));
        BrowserWindows.close(fast);
        helper.assertTrue(taken.size() == 1 && NOWHERE.equals(taken.getFirst().url()),
                "the page asked for last is; got " + taken);
        helper.succeed();
    }

    /* The shop's page on the glass with its address over it, its links going on from it and the start page behind. */
    private static void assertOnTheShop(final GameTestHelper helper, final BrowserEngine engine) {
        helper.assertTrue(engine.phase() == BrowserView.Phase.PAGE, "the page is shown again; got " + engine.phase());
        helper.assertTrue(SHOP.equals(engine.url()) && SHOP.equals(engine.shownAddress()),
                "the address is the page's own; got " + engine.url() + " and " + engine.shownAddress());
        final String cart = engine.linkOf(link("cart.html"));
        helper.assertTrue("http://shop/cart.html".equals(cart), "its links go on from it; got " + cart);
        helper.assertTrue(engine.back() && BrowserEngine.HOME.equals(engine.url()),
                "the page behind it is the one it was reached from; got " + engine.url());
    }

    /* A browser that asked for the shop's page and got it. */
    private static BrowserEngine onTheShop() {
        final BrowserEngine engine = new BrowserEngine((method, url, body, headers, verify) -> { }, true);
        engine.go(SHOP);
        engine.accept(page(1, SHOP));
        return engine;
    }

    /* A link's words on a page, as the page is laid out. */
    private static PageLayout.Piece link(final String href) {
        return new PageLayout.Piece(0, 0, 10, 10, PageLayout.Role.TEXT, "Go",
                new WebInline.Span("Go", false, false, false, href), 0);
    }

    private static BrowsePayload page(final int window, final String url) {
        return new BrowsePayload(IHostAddress.NOWHERE, window, url, 200, List.of("Content-Type: text/html"),
                "<title>Shop</title><a href=\"cart.html\">Cart</a>", HttpRefusal.NONE.serializedName(), "", false, 1);
    }

    private static BrowsePayload refused(final String url) {
        return new BrowsePayload(IHostAddress.NOWHERE, 1, url, 0, List.of(), "",
                HttpRefusal.NO_HOST.serializedName(), "", false, 1);
    }
}
