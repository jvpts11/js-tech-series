/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.PortableItems;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.VirtualStudioApp;
import dev.jstech.computers.client.portable.MobileCanvas;
import dev.jstech.computers.client.portable.MobileTap;
import dev.jstech.computers.client.portable.PortableScreen;
import dev.jstech.computers.client.portable.PortableViews;
import dev.jstech.computers.client.portable.StoreState;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload.Action;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.edit.project.ProjectTemplate;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.MobileSetting;
import dev.jstech.computers.portable.PortableDevices;
import dev.jstech.computers.portable.PortableItem;
import dev.jstech.computers.portable.Portables;
import dev.jstech.computers.portable.app.AppPackage;
import dev.jstech.computers.portable.app.AppRun;
import dev.jstech.computers.portable.app.AppRuns;
import dev.jstech.computers.sigma.LanguageLevel;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestMirrors;
import dev.jstech.tests.testkit.computers.TestPhones;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * The apps players make for telephones, as a player sees them (computers/docs/design/wireless.md): the stores that list
 * them, one open in each family's look, asked what it may do, a Droidix's files, and Virtual Studio's emulator.
 */
public final class PhoneAppClientTests {

    private static final int SETTLE = 6;
    private static final int DATA = 40;
    private static final int WAIT = 400;
    private static final int BOOT_WAIT = 1_200;
    private static final BlockPos MONITOR = TestPhones.COMPUTER.south();
    private static final BlockPos AT_MONITOR = MONITOR.south(2);
    private static final BlockPos PLAYER = new BlockPos(5, 2, 8);
    private static final String STUDIO = "Virtual Studio";
    /* Each family's device in the hotbar, in this order, and what its pictures are named. */
    private static final List<PortableItem> DEVICES = List.of(PortableItems.QPHONE_X.get(),
            PortableItems.SUNSUNG_NEBULA_S10.get(), PortableItems.HIGHTIDE_POCKET_PRO.get());
    private static final List<MobileFamily> FAMILIES =
            List.of(MobileFamily.QOS, MobileFamily.DROIDIX, MobileFamily.FRAMES_POCKET);
    private static final String PICK = """
            icon: ............
            icon: ...XXXXX....
            icon: ..XX...XX...
            icon: .........X..
            icon: ........XX..
            icon: .......XX.X.
            icon: ......XX..X.
            icon: .....XX...X.
            icon: ....XX......
            icon: ...XX.......
            icon: ..XX........
            icon: ............
            """;
    private static final String ORES = "title: Ore Diary\nabout: What you dug today, and where\ncolour: #C0702C\n"
            + "location: To write down where you dug\n" + PICK;
    private static final String RUSH = "title: Creeper Rush\nkind: game\nabout: Run before it hisses\ncolour: #3A9A48\n"
            + PICK;
    /** Everything a page can hold, and a button that asks where the telephone is. */
    private static final String DIARY = """
            using System.*;
            using System.Collections.*;
            using Phone.*;
            namespace Diary;
            class MainPage : Page {
                bool deep = true;
                int level = 40;
                int picked = 1;
                string where = "Nowhere yet";
                public override void Build(Screen s) {
                    s.Title("Ore Diary");
                    s.Text("Written down since this morning.");
                    s.Section("Today");
                    s.Row("Iron", "42");
                    s.Row("Diamond", "3");
                    s.Row("Where", where, Look);
                    s.Meter(level, 100);
                    s.Toggle("Below zero", deep, v => { deep = v; Rebuild(); });
                    s.Slider("Level", 0, 100, level, v => { level = v; });
                    List<string> spans = new List<string>();
                    spans.Add("Day");
                    spans.Add("Week");
                    s.Choice(spans, picked, v => { picked = v; Rebuild(); });
                    s.Field("Note", "By the lava lake", v => { });
                    s.Item("minecraft:diamond", 3);
                    List<double> dug = new List<double>();
                    for (int day = 1; day < 8; day++) dug.Add(day * 5 % 7 + 2.0);
                    s.Chart(dug);
                    Canvas c = s.Canvas(120, 30);
                    c.Rect(0, 0, 120, 30, 1);
                    c.Line(0, 28, 119, 4, 14);
                    s.Button("Write it down", Look);
                }
                void Look() {
                    Place here = Location.Ask();
                    where = here == null ? "Kept to itself" : here.X + ", " + here.Z;
                    Rebuild();
                }
            }
            """;

    private PhoneAppClientTests() {
    }

    /** Each family's store lists what players published for it, apps, games and what is searched, and installs one. */
    @ClientTest(timeoutTicks = 6000)
    public static void stores_listAndInstallWhatPlayersMade(final ClientTestContext ctx) {
        network(ctx);
        ctx.thenServer(SETTLE, level -> {
            final PersonalComputerBlockEntity mirror = computer(ctx, level);
            TestMirrors.whole(mirror);
            for (final MobileFamily family : FAMILIES) {
                ctx.assertTrue(TestMirrors.publish(mirror, diary(family).write())
                        && TestMirrors.publish(mirror, rush(family).write()), "the Mirror takes both packages");
            }
        });
        PhoneSteps.give(ctx, DEVICES);
        for (int slot = 0; slot < DEVICES.size(); slot++) {
            final MobileFamily family = FAMILIES.get(slot);
            final String id = diary(family).id();
            PhoneSteps.raise(ctx, slot).thenScreenshot(SETTLE, name(family, "home"))
                    .then(0, () -> PhoneSteps.tap(ctx, MobileTap.STORE))
                    .thenScreenshot(DATA, name(family, "store"));
            for (final StoreState.Tab tab : List.of(StoreState.Tab.PLAYERS, StoreState.Tab.GAMES,
                    StoreState.Tab.TOP)) {
                ctx.then(0, () -> PhoneSteps.session(ctx).store().tab(tab))
                        .thenScreenshot(DATA, name(family, "store_" + tab.name().toLowerCase(Locale.ROOT)));
            }
            ctx.then(0, () -> PhoneSteps.session(ctx).store().tab(StoreState.Tab.SEARCH))
                    .then(1, () -> "diary".chars().forEach(letter ->
                            ctx.screen(PortableScreen.class).charTyped((char) letter, 0)))
                    .thenScreenshot(SETTLE, name(family, "store_search"))
                    .then(0, () -> send(ctx, Action.OWN_INSTALL, id))
                    .thenWaitUntil(() -> PortableViews.of(PhoneSteps.device(ctx)).own().stream()
                            .anyMatch(own -> own.card().id().equals(id)), WAIT, "the app to be on the device")
                    .then(0, () -> PhoneSteps.tap(ctx, MobileTap.HOME))
                    .thenScreenshot(DATA, name(family, "home_with_it"));
            PhoneSteps.put(ctx);
        }
    }

    /** An app draws its page in each family's look, and asks where the telephone is before it learns it. */
    @ClientTest(timeoutTicks = 4800)
    public static void app_drawsInEachFamilysLookAndAsks(final ClientTestContext ctx) {
        network(ctx);
        PhoneSteps.give(ctx, DEVICES);
        for (int slot = 0; slot < DEVICES.size(); slot++) {
            final MobileFamily family = FAMILIES.get(slot);
            final AppPackage app = diary(family);
            PhoneSteps.raise(ctx, slot)
                    .thenServer(SETTLE, level -> ctx.assertTrue(PortableDevices.get(level.getServer()).own(
                            Portables.id(ctx.serverPlayer().getMainHandItem()), own -> own.install(app), true),
                            "it goes on the device"))
                    .thenWaitUntil(() -> PortableViews.of(PhoneSteps.device(ctx)).own().stream()
                            .anyMatch(own -> own.card().id().equals(app.id())), WAIT, "the game to hear of it")
                    .then(SETTLE, () -> PhoneSteps.tap(ctx, MobileTap.openOwn(app.id())))
                    .thenWaitUntilServer(level -> run(ctx, app) != null && run(ctx, app).window() != null, WAIT,
                            "its page to be up", level -> "run " + run(ctx, app))
                    .thenScreenshot(DATA, name(family, "app"))
                    .then(0, () -> PhoneSteps.session(ctx).scrollBy(200))
                    .thenScreenshot(SETTLE, name(family, "app_foot"))
                    .then(0, () -> PhoneSteps.session(ctx).scrollBy(-400))
                    .then(SETTLE, () -> tapRow(ctx))
                    .thenWaitUntilServer(level -> run(ctx, app).asking() != null, WAIT, "it to ask where it is",
                            level -> "it asks nothing")
                    .thenScreenshot(DATA, name(family, "app_asks"))
                    .then(0, () -> PacketDistributor.sendToServer(PortableActionPayload.numbered(
                            PhoneSteps.device(ctx), Action.OWN_ALLOW, app.id(), 0L)));
            PhoneSteps.put(ctx);
        }
    }

    /** A Droidix's Files goes from the network's computers to a package on one, copies it and lists it. */
    @ClientTest(timeoutTicks = 2400)
    public static void files_showAPackageCopiedFromAComputer(final ClientTestContext ctx) {
        network(ctx);
        final AppPackage app = diary(MobileFamily.DROIDIX);
        ctx.thenServer(SETTLE, level -> DiskFilesystem.write(computer(ctx, level).systemDisk(),
                "progs/diary/bin/Diary.apk", FileType.APK, app.write(), Long.MAX_VALUE, FilesystemKind.HIERARCHICAL));
        PhoneSteps.give(ctx, List.of(PortableItems.SUNSUNG_NEBULA_S10.get()));
        PhoneSteps.raise(ctx, 0)
                .then(SETTLE, () -> PhoneSteps.tap(ctx, MobileTap.open(MobileApp.FILES)))
                .thenScreenshot(DATA, "files_computers")
                .thenServer(0, level -> TestPhones.act(ctx.serverPlayer(), ctx.serverPlayer().getMainHandItem(),
                        Action.FILES_COPY, computer(ctx, level).nodeUuid().asString(), "progs/diary/bin/Diary.apk", 0L))
                .thenScreenshot(DATA, "files_with_the_package");
        PhoneSteps.put(ctx);
    }

    /** A Phone App project started in Virtual Studio runs in each family's emulator, and on the player's own phone. */
    @ClientTest(timeoutTicks = 7200)
    public static void studio_runsAnAppInItsEmulatorAndOnThePhone(final ClientTestContext ctx) {
        network(ctx);
        PhoneSteps.give(ctx, List.of(PortableItems.SUNSUNG_NEBULA_S10.get()));
        final ProjectTemplate.Offer phoneApp =
                new ProjectTemplate.Offer(ProjectTemplate.PHONE_APP, LanguageLevel.SIGMA_SHARP);
        ctx.then(0, () -> ctx.selectHotbar(0))
                .thenServer(SETTLE, level -> {
                    for (final String id : List.of("sgsc", "sigma", "virtual_studio")) {
                        computer(ctx, level).console().install(rl(id).toString());
                    }
                })
                // The server learns which slot the player took a moment after they took it.
                .thenWaitUntilServer(level -> developing(ctx.serverPlayer()), WAIT,
                        "the phone's Developer options to be on", level -> "the server has it in no hand")
                .thenBuild(0, world -> world.placeMonitor(MONITOR, Direction.SOUTH))
                .thenTeleport(SETTLE, AT_MONITOR, Direction.NORTH)
                .then(0, () -> ctx.selectHotbar(8))
                .thenRightClick(SETTLE * 2, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> ctx.screen(DesktopScreen.class).launcherLabels().contains(STUDIO), WAIT,
                        "the studio to be listed in Start")
                .then(SETTLE, () -> DesktopScreen.requestOpen(STUDIO))
                .thenWaitUntil(() -> studio(ctx) != null && studio(ctx).onStartWindow(), WAIT, "the studio to open")
                .then(SETTLE, () -> studio(ctx).createProject(phoneApp, "Pickaxe"))
                .thenWaitUntil(() -> "Pickaxe".equals(studio(ctx).solutionName()), WAIT, "the project to open")
                .thenScreenshot(DATA, "studio_project");
        for (final MobileFamily family : List.of(MobileFamily.DROIDIX, MobileFamily.QOS,
                MobileFamily.FRAMES_POCKET)) {
            ctx.then(SETTLE, () -> studio(ctx).targetFamily(family))
                    .then(SETTLE, () -> studio(ctx).startProgram())
                    .thenWaitUntil(() -> studio(ctx).emulator().showing(), WAIT, "the app to run in the emulator",
                            () -> String.join(" | ", studio(ctx).outputLines()))
                    .then(DATA, () -> ctx.mc().getToasts().clear())
                    .thenScreenshot(2, name(family, "studio_emulator"));
        }
        ctx.then(SETTLE, () -> studio(ctx).targetFamily(MobileFamily.DROIDIX))
                .thenWaitUntil(() -> own(ctx) >= 0, WAIT, "the player's own phone to be offered",
                        () -> studio(ctx).phoneLabels().toString())
                .then(0, () -> studio(ctx).pickPhone(own(ctx)))
                .then(SETTLE, () -> studio(ctx).startProgram())
                .thenWaitUntilServer(level -> !TestPhones.state(ctx.serverPlayer(),
                                ctx.serverPlayer().getInventory().getItem(0)).own().all().isEmpty(), WAIT,
                        "the app to be on the phone", level -> String.join(" | ", studio(ctx).outputLines()))
                .thenScreenshot(DATA, "studio_on_the_phone")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE));
    }

    /* Turns the Developer options of the phone in the player's hand on; whether they are, once it is there. */
    private static boolean developing(final ServerPlayer player) {
        final ItemStack phone = player.getMainHandItem();
        if (!(phone.getItem() instanceof PortableItem)) {
            return false;
        }
        TestPhones.act(player, phone, Action.SET, MobileSetting.DEVELOPER.serializedName(), "", 1L);
        return TestPhones.state(player, phone).settings().on(MobileSetting.DEVELOPER);
    }

    /* The network with its computer, which runs Frames, and the player by the access point. */
    private static void network(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    TestPhones.network(world);
                    world.placeRunningPersonalComputer(TestPhones.COMPUTER);
                })
                .thenTeleport(SETTLE, PLAYER, Direction.NORTH)
                .thenWaitUntilServer(level -> computer(ctx, level).networkUuid() != null, WAIT,
                        "the computer to be on the network", level -> "it is on none");
    }

    /* Presses the row that asks where the telephone is, the third of the page, by the drawing's own place for it. */
    private static void tapRow(final ClientTestContext ctx) {
        final PortableScreen screen = ctx.screen(PortableScreen.class);
        final MobileCanvas.Press row = screen.presses().stream()
                .filter(press -> press.tap().action() == MobileTap.Action.RUN)
                .sorted(Comparator.comparingDouble(MobileCanvas.Press::y)).skip(2).findFirst().orElseThrow();
        ctx.click(screen.guiX(row.x() + row.w() / 2.0), screen.guiY(row.y() + row.h() / 2.0));
    }

    private static AppPackage diary(final MobileFamily family) {
        return TestPhones.app(family, "Diary", ORES, DIARY);
    }

    private static AppPackage rush(final MobileFamily family) {
        return TestPhones.app(family, "Rush", RUSH, """
                using Phone.*;
                namespace Rush;
                class MainPage : Page { public override void Build(Screen s) { s.Title("Creeper Rush"); } }
                """);
    }

    private static AppRun run(final ClientTestContext ctx, final AppPackage app) {
        return AppRuns.find(PhoneSteps.device(ctx), app.id());
    }

    private static void send(final ClientTestContext ctx, final Action action, final String named) {
        PacketDistributor.sendToServer(PortableActionPayload.named(PhoneSteps.device(ctx), action, named));
    }

    private static VirtualStudioApp studio(final ClientTestContext ctx) {
        return DesktopSteps.app(ctx, STUDIO, VirtualStudioApp.class);
    }

    /* Where the player's own phone stands in the studio's list, after the emulators; -1 while it is not in it. */
    private static int own(final ClientTestContext ctx) {
        final List<String> labels = studio(ctx).phoneLabels();
        for (int i = 0; i < labels.size(); i++) {
            if (labels.get(i).endsWith("(Wi-Fi)")) {
                return i;
            }
        }
        return -1;
    }

    private static PersonalComputerBlockEntity computer(final ClientTestContext ctx, final ServerLevel level) {
        return (PersonalComputerBlockEntity) level.getBlockEntity(ctx.abs(TestPhones.COMPUTER));
    }

    private static ResourceLocation rl(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }

    private static String name(final MobileFamily family, final String what) {
        return family.name().toLowerCase(Locale.ROOT) + "_" + what;
    }
}
