/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.IDesktopApp;
import dev.jstech.computers.client.os.KnotApp;
import dev.jstech.computers.client.os.KnotHubPage;
import dev.jstech.computers.client.os.web.BrowserApp;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.knot.IKnotFiles;
import dev.jstech.computers.knot.KnotFolder;
import dev.jstech.computers.knot.KnotHub;
import dev.jstech.computers.knot.KnotWire;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.KnotAtMachine;
import dev.jstech.computers.program.Programs;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * Knot as a player meets it (computers/docs/design/programs.md): its window on a repository with branches, a merge
 * settled in it, and a KnotHub's pages in a browser.
 */
public final class KnotClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 160;
    private static final int BOOT_WAIT = 1_200;
    private static final int PAGE_WAIT = 30;
    private static final int OPENING = 40;
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = COMPUTER.east();
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 2);
    private static final BlockPos RACK = new BlockPos(2, 2, 1);
    private static final BlockPos ROUTER = new BlockPos(3, 2, 2);
    private static final int SERVER = 0;
    private static final String BROWSER = "jsc:chromo";
    private static final String KNOT = Programs.KNOT.toString();
    private static final String NETWORK = "Old Iron";
    private static final String FOLDER = "Projects/netdesk";
    private static final long DAY = 24_000L;
    private static final int TODAY = 128;
    private static final String TRAINS = """
            using Sigma;

            // Sends every train on the timetable
            // when its track is free.
            foreach (var train in table)
            {
                var free = Network.Track(train);
                if (!free) continue;
                Network.Send(train);
                Console.WriteLine(train.Name);
            }
            """;

    private KnotClientTests() {
    }

    /** The history with its branches, then two branches that changed the same lines settled place by place. */
    @ClientTest(timeoutTicks = 6000)
    public static void knot_showsTheBranchesAndSettlesAMerge(final ClientTestContext ctx) {
        network(ctx);
        ctx.thenServer(SETTLE, level -> history(ctx, level));
        opened(ctx, KNOT)
                .then(SETTLE, () -> knot(ctx).openRepository(FOLDER))
                .thenWaitUntil(() -> knot(ctx).state().there() && !knot(ctx).state().lines().lines().isEmpty(),
                        SCREEN_WAIT, "the last commit's lines")
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(PAGE_WAIT, "knot-history")
                .then(SETTLE, () -> ctx.clickDesktop(knot(ctx).at("changes")))
                .thenScreenshot(PAGE_WAIT, "knot-changes")
                .then(SETTLE, () -> knot(ctx).say("Say what the board shows"))
                .then(SETTLE, () -> ctx.clickDesktop(knot(ctx).at("commit")))
                .thenWaitUntil(() -> knot(ctx).state().files().isEmpty() && knot(ctx).state().log().rows().stream()
                        .anyMatch(row -> row.title().equals("Say what the board shows")), SCREEN_WAIT, "the commit")
                .thenServer(SETTLE, level -> {
                    final KnotFolder folder = folder(ctx, level);
                    folder.merge(folder.named("counted"), "counted", "Dev", at(TODAY));
                })
                .then(SETTLE, () -> knot(ctx).openRepository(FOLDER))
                .thenWaitUntil(() -> knot(ctx).at("choose.1.ours")[0] > 0, SCREEN_WAIT, "the first place to settle")
                .then(SETTLE, () -> ctx.clickDesktop(knot(ctx).at("choose.1.ours")))
                .thenScreenshot(PAGE_WAIT, "knot-settle")
                .then(SETTLE, () -> ctx.clickDesktop(knot(ctx).at("take.theirs")))
                .thenWaitUntil(() -> knot(ctx).at("settle.keep")[0] > 0, SCREEN_WAIT, "every place settled")
                .thenScreenshot(PAGE_WAIT, "knot-settled")
                .then(SETTLE, () -> ctx.clickDesktop(knot(ctx).at("settle.keep")))
                .thenWaitUntil(() -> knot(ctx).state().place().merging().isEmpty()
                        && knot(ctx).state().log().rows().getFirst().title().equals("Merge counted"), SCREEN_WAIT,
                        "the merge committed")
                .thenServer(SETTLE, level -> {
                    final String text = folder(ctx, level).now().get("trains.sgs");
                    if (!text.contains("Count(5)") || text.contains("<<<<")) {
                        throw new AssertionError("the file is not as it was settled: " + text);
                    }
                })
                .thenScreenshot(PAGE_WAIT, "knot-merged");
    }

    /** A KnotHub's pages: a repository's, somebody's with a new one's form, an issue, a merge and a release. */
    @ClientTest(timeoutTicks = 6000)
    public static void knotHub_pagesInABrowser(final ClientTestContext ctx) {
        final AtomicReference<String> host = new AtomicReference<>("");
        network(ctx);
        ctx.thenServer(SETTLE, level -> {
            history(ctx, level);
            hub(ctx, level);
            final IOsHost server = rack(ctx, level).unitHost(SERVER);
            // A name is the world's one network's: an earlier test's network gives it up.
            NetworkNames.holder(level.getServer(), NETWORK).ifPresent(old -> NetworkNames.forget(level.getServer(),
                    old));
            NetworkNames.name(level.getServer(), server.networkUuid(), NETWORK);
            host.set(HostIndex.nodeOf(level, server.networkUuid(), server.nodeUuid()).map(NetworkHosts.Host::hostname)
                    .orElse(""));
        });
        final String me = "Dev";
        opened(ctx, BROWSER)
                .then(SETTLE, () -> go(ctx, host.get(), "/" + me + "/netdesk"))
                .thenWaitUntil(() -> shows(ctx, "/" + me + "/netdesk"), BOOT_WAIT, "the repository's page")
                .then(SETTLE, () -> page(ctx).press("clone"))
                .then(SETTLE, () -> ctx.mc().getToasts().clear())
                .thenScreenshot(PAGE_WAIT, "hub-code")
                .then(SETTLE, () -> go(ctx, host.get(), "/" + me))
                .thenWaitUntil(() -> shows(ctx, "/" + me), SCREEN_WAIT, "somebody's page")
                .thenScreenshot(PAGE_WAIT, "hub-person")
                .then(SETTLE, () -> go(ctx, host.get(), "/"))
                .thenWaitUntil(() -> shows(ctx, "/"), SCREEN_WAIT, "the first page")
                .thenScreenshot(PAGE_WAIT, "hub-home")
                .then(SETTLE, () -> page(ctx).press("new"))
                .thenWaitUntil(() -> page(ctx) != null && page(ctx).view() != null
                        && page(ctx).view().target().endsWith("?new=1"), SCREEN_WAIT, "one's own page")
                .then(SETTLE, () -> {
                    page(ctx).type("name", "crane-control");
                    page(ctx).type("for", "Moves the crane by a table");
                })
                .thenScreenshot(PAGE_WAIT, "hub-new")
                .then(SETTLE, () -> page(ctx).press("create"))
                .thenWaitUntil(() -> page(ctx) != null && page(ctx).title().endsWith("/crane-control")
                        && page(ctx).view() != null && page(ctx).view().page().head().isPresent(), SCREEN_WAIT,
                        "the new repository's page")
                .thenScreenshot(PAGE_WAIT, "hub-made")
                .then(SETTLE, () -> go(ctx, host.get(), "/" + me + "/netdesk/merges/3"))
                .thenWaitUntil(() -> shows(ctx, "/" + me + "/netdesk/merges/3"), SCREEN_WAIT, "a merge's page")
                .thenScreenshot(PAGE_WAIT, "hub-merge")
                .then(SETTLE, () -> go(ctx, host.get(), "/" + me + "/netdesk/issues"))
                .thenWaitUntil(() -> shows(ctx, "/" + me + "/netdesk/issues"), SCREEN_WAIT, "the issues")
                .then(SETTLE, () -> page(ctx).press("new.matter"))
                .thenScreenshot(PAGE_WAIT, "hub-issues")
                .then(SETTLE, () -> go(ctx, host.get(), "/" + me + "/netdesk/releases"))
                .thenWaitUntil(() -> shows(ctx, "/" + me + "/netdesk/releases"), SCREEN_WAIT, "the releases")
                .thenScreenshot(PAGE_WAIT, "hub-releases")
                .then(SETTLE, () -> go(ctx, host.get(), "/" + me + "/netdesk/commits/main"))
                .thenWaitUntil(() -> shows(ctx, "/" + me + "/netdesk/commits/main"), SCREEN_WAIT, "the commits")
                .thenScreenshot(PAGE_WAIT, "hub-commits");
    }

    // what there is to look at

    /* The repository of the approved window: a branch brought in, another two commits ahead, and one that parts. */
    private static void history(final ClientTestContext ctx, final ServerLevel level) {
        level.setDayTime(at(TODAY));
        final IKnotFiles files = files(ctx, level);
        final KnotFolder folder = KnotFolder.make(files);
        files.write("trains.sgs", TRAINS.replace("    Network.Send(train);\n", ""));
        files.write("README.md", "# netdesk\nSends the trains of a network, by a timetable kept in a table.\n\n"
                + "    sigma install netdesk\n");
        commit(folder, "Dev", 121, "First commit");
        files.write("trains.sgs", TRAINS);
        files.write("boards/shown.iql", "SELECT name, count FROM items WHERE count > 0\nORDER BY count DESC\n");
        commit(folder, "Dev", 125, "Take the timetable from a table");
        folder.switchTo("station-names", true);
        files.write("boards/platforms.iql", "SELECT name FROM items\n");
        commit(folder, "Mira", 126, "Name each platform");
        folder.switchTo(KnotFolder.MAIN, false);
        files.write("tests/red.sgs", "// The red signal stops every train.\n");
        files.write("trains.sgs", TRAINS.replace("free = Network.Track(train)", "free = Network.Track(train, Red)"));
        commit(folder, "Dev", 126, "Stop at the red signal");
        folder.merge(folder.named("station-names"), "station-names", "Mira", at(127));
        folder.switchTo("counted", true);
        final String now = folder.now().get("trains.sgs");
        files.write("trains.sgs", now.replace("if (!free) continue;", "if (!free || Count(5)) continue;")
                .replace("Console.WriteLine(train.Name);", "Console.WriteLine(\"gone \" + train.Name);"));
        commit(folder, "Mira", 127, "Count before sending");
        folder.switchTo(KnotFolder.MAIN, false);
        folder.switchTo("faster-trains", true);
        files.write("trains.sgs", now.replace("if (!free) continue;", "if (!free || Count(3)) continue;")
                .replace("Console.WriteLine(train.Name);", "Console.WriteLine(train.Name + \" left\");"));
        commit(folder, "Dev", 128, "Count the cars before leaving");
        files.write("board.sgs", "// What the board says while a train is on its way.\nConsole.WriteLine(\"soon\");\n");
        files.write("README.md", files.read("README.md") + "\nThe board shows what leaves next.\n");
    }

    /* The hub of the approved pages: the repository pushed there with people, an issue, a merge and releases. */
    private static void hub(final ClientTestContext ctx, final ServerLevel level) {
        final KnotHub hub = rack(ctx, level).knotAt(SERVER);
        final KnotFolder folder = folder(ctx, level);
        hub.meet("Dev", at(121));
        hub.meet("Mira", at(122));
        hub.about("Dev", "Trains, mostly.", at(121));
        hub.create("Dev", "netdesk", new KnotHub.Start("Trains by a timetable, for a network of stations.", true, false,
                true, true), at(121));
        final KnotHub.Repo repo = hub.repo("Dev", "netdesk");
        repo.says(repo.about(), List.of("trains", "create", "sigma"));
        for (final String branch : List.of(KnotFolder.MAIN, "faster-trains")) {
            KnotWire.push(folder, repo.shelf(), branch, folder.branches().get(branch));
        }
        hub.lets(repo, "Dev", "Mira", true);
        hub.lets(repo, "Dev", "Kai", true);
        for (int i = 0; i < 12; i++) {
            hub.star(repo, "Player" + i);
        }
        hub.fork(repo, "Mira", at(123));
        hub.issue(repo, "Kai", "The board forgets the last train", "It shows nothing after midnight.", at(126));
        hub.issue(repo, "Mira", "Platforms with no name", "", at(127));
        hub.ask(repo, "Dev", "Count the cars before leaving", repo, "faster-trains", KnotFolder.MAIN, at(128));
        hub.release(repo, "Dev", "1.0.0", "The first that ran a whole day.", KnotFolder.MAIN, at(124));
        hub.release(repo, "Dev", "1.2.0", "Trains stop at a red signal.\nPlatforms have names.", KnotFolder.MAIN,
                at(126));
        hub.mirrored(repo, "1.2.0");
        hub.create("Dev", "quarry-map", new KnotHub.Start("What the quarry still holds", false, true, true, true),
                at(128));
        hub.create("Dev", "ore-reports", new KnotHub.Start("Queries for the ore board", true, true, true, true),
                at(124));
        hub.touched();
    }

    private static void commit(final KnotFolder folder, final String who, final int day, final String says) {
        folder.add(folder.now().keySet());
        if (!folder.commit(who, at(day), says).ok()) {
            throw new IllegalStateException("not committed: " + says);
        }
    }

    private static long at(final int day) {
        return (day - 1) * DAY + 6_000L;
    }

    private static IKnotFiles files(final ClientTestContext ctx, final ServerLevel level) {
        return new KnotAtMachine(pc(ctx, level), level, "Dev").files(FOLDER);
    }

    private static KnotFolder folder(final ClientTestContext ctx, final ServerLevel level) {
        return KnotFolder.in(files(ctx, level));
    }

    // the network and the desktop

    private static void network(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    world.placeRunningMainframe(MAINFRAME);
                    world.setBlock(MAINFRAME.east(), ComputingModule.HBW_CABLE);
                    world.placeSeededRack(RACK);
                    world.setBlock(ROUTER, ComputingModule.PERSONAL_ROUTER.get());
                    world.setBlock(ROUTER.east(), ComputingModule.ETHERNET_CABLE);
                    final PersonalComputerBlockEntity pc = world.placeRunningPersonalComputer(COMPUTER,
                            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_11"));
                    pc.console().install(BROWSER);
                    pc.console().install(KNOT);
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenServer(SETTLE, level -> rack(ctx, level).unitHost(SERVER).installOs(
                        ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "debian")))
                .thenWaitUntilServer(level -> up(rack(ctx, level).unitHost(SERVER)), BOOT_WAIT,
                        "the rack's server to come up", level -> "running=" + rack(ctx, level).unitHost(SERVER)
                                .isRunning())
                .thenServer(SETTLE, level -> rack(ctx, level).consoleOf(SERVER).install(Programs.KNOT_HUB.toString()));
    }

    /* The computer's desktop opened and {@code program} in a window on it. */
    private static ClientTestContext opened(final ClientTestContext ctx, final String program) {
        return ctx.thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).launcherLabels().isEmpty(), SCREEN_WAIT,
                        "the desktop to list its programs")
                .then(SETTLE, () -> DesktopScreen.requestOpen(program))
                .thenWaitUntil(() -> window(ctx, program) != null, SCREEN_WAIT, program + " to open in a window")
                .then(OPENING, () -> window(ctx, program).setMaximized(program.equals(BROWSER)));
    }

    private static void go(final ClientTestContext ctx, final String host, final String path) {
        ((BrowserApp) window(ctx, BROWSER).app()).engine().go("http://" + host + path);
    }

    private static boolean shows(final ClientTestContext ctx, final String target) {
        final KnotHubPage page = page(ctx);
        return page != null && page.view() != null && page.view().target().equals(target) && page.view().found();
    }

    private static KnotApp knot(final ClientTestContext ctx) {
        return (KnotApp) window(ctx, KNOT).app();
    }

    @Nullable
    private static KnotHubPage page(final ClientTestContext ctx) {
        final DesktopWindow window = window(ctx, BROWSER);
        final IDesktopApp app = window == null ? null : window.app();
        return app instanceof BrowserApp browser ? browser.knotHubPage() : null;
    }

    private static ServerRackBlockEntity rack(final ClientTestContext ctx, final ServerLevel level) {
        return (ServerRackBlockEntity) level.getBlockEntity(ctx.abs(RACK));
    }

    private static PersonalComputerBlockEntity pc(final ClientTestContext ctx, final ServerLevel level) {
        return (PersonalComputerBlockEntity) level.getBlockEntity(ctx.abs(COMPUTER));
    }

    private static boolean up(final IOsHost server) {
        return server.isRunning() && !server.booting() && !server.needsPost();
    }

    @Nullable
    private static DesktopWindow window(final ClientTestContext ctx, final String program) {
        final DesktopScreen desktop = ctx.openScreen(DesktopScreen.class);
        return desktop == null ? null : desktop.windowFor(program);
    }
}
