/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.machine.ReadySiteSetup;
import dev.jstech.computers.machine.ServiceRunner;
import dev.jstech.computers.operation.payload.network.BrowsePayload;
import dev.jstech.computers.operation.payload.network.BrowsePayloads;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.sigma.blazar.ReadySite;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What visitors write in a ready-made site is there after its service starts again (computers/docs/design/internet.md):
 * the wiki's edits and its history and the homepage's guestbook and counter are kept in files beside the site, and not
 * in the memory of a program that a restart begins anew.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ReadySiteKeepsGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final BlockPos ASKING = new BlockPos(1, 2, 2);
    private static final BlockPos SERVING = new BlockPos(5, 2, 2);
    private static final ResourceLocation UBUNTU = ResourceLocation.fromNamespaceAndPath("jsc", "ubuntu");
    private static final String FORM = "Content-Type: application/x-www-form-urlencoded";
    private static final Pattern DIGIT = Pattern.compile("#00ff00\">(\\d)<");

    private ReadySiteKeepsGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 800)
    public static void wiki_keepsAnEditAndItsHistoryThroughARestart(final GameTestHelper helper) {
        final MainframeBlockEntity browser = network(helper);
        final PersonalComputerBlockEntity server = server(helper);
        final List<BrowsePayload> pages = new ArrayList<>();
        final String[] site = new String[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> site[0] = setUp(helper, server, ReadySite.WIKI))
                .thenExecuteAfter(SETTLE, () -> visit(helper, browser, 1, "GET", site[0] + "/edit?p=0", "", "", pages))
                .thenWaitUntil(() -> helper.assertTrue(pages.size() == 1, "the page comes"))
                .thenExecute(() -> {
                    helper.assertTrue(pages.getFirst().body().contains("Welcome to BlockWiki"),
                            "with the text it was set up with; got " + pages.getFirst().body());
                    visit(helper, browser, 2, "POST", site[0] + "/edit?p=0", "_b0=The+deep+mine+is+open&_e0=Save",
                            cookieOf(pages.getFirst()), pages);
                })
                .thenWaitUntil(() -> helper.assertTrue(pages.size() == 2, "the edit's page comes"))
                .thenExecute(() -> {
                    helper.assertTrue(pages.get(1).body().contains("The deep mine is open"),
                            "the page is edited; got " + pages.get(1).body());
                    helper.assertTrue(new ServerCliComputer(server, helper.getLevel())
                            .readFile("/srv/blockwiki/kept/text0.txt").ok(), "and kept in a file beside the site");
                    ServiceRunner.restart(server, ReadySite.WIKI.pack());
                })
                .thenExecuteAfter(SETTLE, () -> {
                    visit(helper, browser, 3, "GET", site[0] + "/page?p=0", "", "", pages);
                    visit(helper, browser, 4, "GET", site[0] + "/history", "", "", pages);
                })
                .thenWaitUntil(() -> helper.assertTrue(pages.size() == 4, "the site answers again"))
                .thenExecute(() -> {
                    helper.assertTrue(byWindow(pages, 3).body().contains("The deep mine is open"),
                            "started again, the page is as it was edited; got " + byWindow(pages, 3).body());
                    helper.assertTrue(byWindow(pages, 4).body().contains("Main Page edited"),
                            "and its history says so; got " + byWindow(pages, 4).body());
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 800)
    public static void homepage_keepsItsGuestbookAndItsCounterThroughARestart(final GameTestHelper helper) {
        final MainframeBlockEntity browser = network(helper);
        final PersonalComputerBlockEntity server = server(helper);
        final List<BrowsePayload> pages = new ArrayList<>();
        final String[] site = new String[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> site[0] = setUp(helper, server, ReadySite.HOMEPAGE))
                .thenExecuteAfter(SETTLE, () -> {
                    visit(helper, browser, 1, "GET", site[0] + "/", "", "", pages);
                    visit(helper, browser, 2, "GET", site[0] + "/guestbook", "", "", pages);
                })
                .thenWaitUntil(() -> helper.assertTrue(pages.size() == 2, "the pages come"))
                .thenExecute(() -> {
                    helper.assertTrue(counted(byWindow(pages, 1)).equals("000001"), "the first visitor is counted; got "
                            + counted(byWindow(pages, 1)));
                    visit(helper, browser, 3, "POST", site[0] + "/guestbook",
                            "_b0=Rail+fan&_b1=Fine+pictures&_e0=Sign", cookieOf(byWindow(pages, 2)), pages);
                })
                .thenWaitUntil(() -> helper.assertTrue(pages.size() == 3, "the signature's page comes"))
                .thenExecute(() -> ServiceRunner.restart(server, ReadySite.HOMEPAGE.pack()))
                .thenExecuteAfter(SETTLE, () -> {
                    visit(helper, browser, 4, "GET", site[0] + "/", "", "", pages);
                    visit(helper, browser, 5, "GET", site[0] + "/guestbook", "", "", pages);
                })
                .thenWaitUntil(() -> helper.assertTrue(pages.size() == 5, "the site answers again"))
                .thenExecute(() -> {
                    final String body = byWindow(pages, 5).body();
                    helper.assertTrue(body.contains("Rail fan wrote: Fine pictures")
                                    && body.contains("Sam wrote: Found you through the Miners Board."),
                            "the guestbook has the visitor's words after the sample's; got " + body);
                    helper.assertTrue(body.indexOf("Sam wrote") == body.lastIndexOf("Sam wrote"),
                            "the sample's once only; got " + body);
                    helper.assertTrue(counted(byWindow(pages, 4)).equals("000002"), "and the counter goes on; got "
                            + counted(byWindow(pages, 4)));
                })
                .thenSucceed();
    }

    /* A Mainframe, whose browser asks, and the line to the server through a router. */
    private static MainframeBlockEntity network(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = TestWorldBuilder.forGameTest(helper).placeRunningMainframe(ASKING);
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        helper.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        TestCables.lay(helper, new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        return mainframe;
    }

    private static PersonalComputerBlockEntity server(final GameTestHelper helper) {
        return TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(SERVING, UBUNTU);
    }

    /* The site set up on the server as a service, with its sample content; the address it answers at. */
    private static String setUp(final GameTestHelper helper, final PersonalComputerBlockEntity server,
                                final ReadySite site) {
        final ReadySiteSetup.Done done = ReadySiteSetup.install(helper.getLevel(), HostIndex.nodeOf(helper.getLevel(),
                server.networkUuid(), server.nodeUuid()).orElseThrow(), new ReadySiteSetup.Request(site, site.pack(),
                80, ReadySiteSetup.defaultFolder(site, true), true, true));
        helper.assertTrue(done.ok(), "the site is set up and started; said " + done.lines());
        return "http://" + server.hostname();
    }

    private static void visit(final GameTestHelper helper, final AbstractComputerBlockEntity computer,
                              final int window, final String method, final String url, final String form,
                              final String cookie, final List<BrowsePayload> pages) {
        final List<String> headers = cookie.isEmpty() ? List.of() : List.of("Cookie: " + cookie, FORM);
        BrowsePayloads.visit(computer.services().http(), helper.getLevel().getServer(), new BrowsePayload.Fetch(
                Hosts.addressOf(computer), window, method, url, form, headers, true), pages::add);
    }

    private static BrowsePayload byWindow(final List<BrowsePayload> pages, final int window) {
        return pages.stream().filter(page -> page.window() == window).findFirst().orElseThrow();
    }

    /* What the homepage's counter reads, its digits one after another. */
    private static String counted(final BrowsePayload page) {
        final StringBuilder digits = new StringBuilder();
        final Matcher found = DIGIT.matcher(page.body());
        while (found.find()) {
            digits.append(found.group(1));
        }
        return digits.toString();
    }

    /* The session the page's answer gives, as the browser sends it back. */
    private static String cookieOf(final BrowsePayload page) {
        for (final String header : page.headers()) {
            if (header.toLowerCase(Locale.ROOT).startsWith("set-cookie:")) {
                return header.substring(header.indexOf(':') + 1).split(";")[0].trim();
            }
        }
        return "";
    }
}
