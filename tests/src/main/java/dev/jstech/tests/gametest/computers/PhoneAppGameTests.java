/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.PortableItems;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.UiEventPayload;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload.Action;
import dev.jstech.computers.operation.payload.portable.PortableTouchPayload;
import dev.jstech.computers.operation.payload.program.StudioPhonePayload;
import dev.jstech.computers.operation.payload.program.StudioPhones;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.MobileSetting;
import dev.jstech.computers.portable.PortableAlert;
import dev.jstech.computers.portable.Portables;
import dev.jstech.computers.portable.app.AppPackage;
import dev.jstech.computers.portable.app.AppPermission;
import dev.jstech.computers.portable.app.AppRun;
import dev.jstech.computers.portable.app.AppRuns;
import dev.jstech.computers.portable.app.AppShelf;
import dev.jstech.computers.portable.app.OwnApp;
import dev.jstech.computers.vm.program.Numbers;
import dev.jstech.computers.vm.program.UiWidgets;
import dev.jstech.computers.vm.program.Values;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TerminalHand;
import dev.jstech.tests.testkit.computers.TestMirrors;
import dev.jstech.tests.testkit.computers.TestPhones;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The apps players write for the portables (computers/docs/design/wireless.md): published on a Mirror into their
 * family's store and installed from it, copied from a computer and installed from Droidix's files, sent from Virtual
 * Studio, built at the prompt; run on the device within what it may, asking before it uses the location, keeping what
 * it stores, working behind now and then, and gone with what it kept once it is deleted.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class PhoneAppGameTests {

    private static final String ARENA = "empty";
    /* As much of what the prompt said as a failure tells. */
    private static final int SAID = 600;
    private static final String COUNTER = """
            using System.*;
            using Phone.*;
            namespace Counter;
            class MainPage : Page {
                int times = 0;
                public override void OnOpen() {
                    times = Storage.GetInt("times", 0);
                    App.InBackground(() => Storage.SetInt("behind", Storage.GetInt("behind", 0) + 1));
                }
                public override void Build(Screen s) {
                    s.Title("Counter");
                    s.Text("" + times);
                    s.Button("Add", Add);
                }
                void Add() {
                    times = times + 1;
                    Storage.SetInt("times", times);
                    Rebuild();
                }
            }
            """;
    private static final String WHERE = """
            using System.*;
            using Phone.*;
            namespace Where;
            class MainPage : Page {
                public override void OnOpen() {
                    Place here = Location.Ask();
                    Storage.Set("where", here == null ? "kept to itself" : here.Dimension);
                    Notifications.Send("Where", "looked");
                }
                public override void Build(Screen s) { s.Title("Where"); }
            }
            """;
    private static final String FAILS = """
            using System.*;
            using Phone.*;
            namespace Fails;
            class MainPage : Page {
                public override void OnOpen() {
                    int none = 0;
                    Storage.SetInt("never", 1 / none);
                }
                public override void Build(Screen s) { }
            }
            """;

    private PhoneAppGameTests() {
    }

    /** Published on the network's Mirror, an app is in the store of its family's telephones alone, and installs. */
    @GameTest(template = ARENA, timeoutTicks = 1200)
    public static void store_installsWhatAPlayerPublished(final GameTestHelper helper) {
        final TestPhones.Base base = TestPhones.network(helper);
        final PersonalComputerBlockEntity mirror = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(TestPhones.COMPUTER);
        TestMirrors.whole(mirror);
        final AppPackage app = counter(MobileFamily.DROIDIX);
        helper.assertTrue(TestMirrors.publish(mirror, app.write()), "the Mirror takes the package");
        final ServerPlayer player = TestPhones.player(helper, "store-test");
        final ItemStack phone = TestPhones.hold(player, PortableItems.HIGHTIDE_WAVE.get());
        helper.startSequence()
                .thenWaitUntil(() -> {
                    TestPhones.tick(player, phone);
                    helper.assertTrue(TestPhones.joined(player, phone) && mirror.networkUuid() != null,
                            "the telephone and the Mirror are on the network");
                })
                .thenWaitUntil(() -> helper.assertTrue(AppShelf.cards(helper.getLevel(),
                        base.mainframe().networkUuid(), MobileFamily.DROIDIX).stream()
                        .anyMatch(card -> card.id().equals(app.id())), "the Droidix Store lists it"))
                .thenExecute(() -> {
                    helper.assertTrue(AppShelf.cards(helper.getLevel(), base.mainframe().networkUuid(),
                            MobileFamily.QOS).isEmpty(), "and the Quince Store does not");
                    TestPhones.act(player, phone, Action.OWN_INSTALL, app.id(), "", 0L);
                    final OwnApp own = own(player, phone, app);
                    helper.assertTrue(own.facts().title().equals("Counter"), "it is on the telephone");
                    TestPhones.act(player, phone, Action.OWN_INSTALL, "no-such-app", "", 0L);
                    helper.assertValueEqual(TestPhones.state(player, phone).own().all().size(), 1, "and nothing else");
                })
                .thenSucceed();
    }

    /** Tapped, its button counts; what it stored is there when it is opened again, and goes with it when deleted. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void app_runsStoresAndGoesWithWhatItKept(final GameTestHelper helper) {
        final ServerPlayer player = TestPhones.player(helper, "counter-test");
        final ItemStack phone = TestPhones.hold(player, PortableItems.HIGHTIDE_WAVE.get());
        final AppPackage app = counter(MobileFamily.DROIDIX);
        put(helper, player, phone, app);
        helper.startSequence()
                .thenWaitUntil(() -> {
                    TestPhones.tick(player, phone);
                    helper.assertTrue(texts(player, phone, app).contains("0"), "its page shows");
                })
                .thenExecute(() -> press(player, phone, app))
                .thenWaitUntil(() -> {
                    TestPhones.tick(player, phone);
                    helper.assertTrue(texts(player, phone, app).contains("1"), "pressed, it counts");
                })
                .thenExecute(() -> {
                    helper.assertTrue("1".equals(own(player, phone, app).kept("times")), "and keeps it");
                    AppRuns.end(Portables.id(phone), app.id());
                    open(player, phone, app);
                })
                .thenWaitUntil(() -> {
                    TestPhones.tick(player, phone);
                    helper.assertTrue(texts(player, phone, app).contains("1"), "opened anew, it goes on from there");
                })
                .thenExecute(() -> {
                    TestPhones.act(player, phone, Action.UNINSTALL, app.id(), "", 0L);
                    helper.assertTrue(TestPhones.state(player, phone).own().find(app.id()) == null
                            && AppRuns.find(Portables.id(phone), app.id()) == null, "deleted, it runs no more");
                })
                .thenSucceed();
    }

    /** It asks before it learns where it is and before it notifies, waits for the answer, and keeps to it. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void app_asksFirstAndKeepsToTheAnswer(final GameTestHelper helper) {
        final ServerPlayer player = TestPhones.player(helper, "where-test");
        final ItemStack phone = TestPhones.hold(player, PortableItems.QPHONE_5.get());
        final AppPackage app = TestPhones.app(MobileFamily.QOS, "Where", "location: To say where you are\n", WHERE);
        put(helper, player, phone, app);
        helper.startSequence()
                .thenWaitUntil(() -> {
                    TestPhones.tick(player, phone);
                    final AppRun run = running(player, phone, app);
                    helper.assertTrue(run.asking() == AppPermission.LOCATION && run.reason()
                            .equals("To say where you are"), "it asks, with its reason");
                })
                .thenExecuteAfter(20, () -> {
                    TestPhones.tick(player, phone);
                    helper.assertTrue(own(player, phone, app).kept("where") == null, "and waits");
                    TestPhones.act(player, phone, Action.OWN_ALLOW, app.id(), AppPermission.LOCATION.serializedName(),
                            0L);
                })
                .thenWaitUntil(() -> {
                    TestPhones.tick(player, phone);
                    helper.assertTrue("kept to itself".equals(own(player, phone, app).kept("where")), "told no");
                })
                .thenWaitUntil(() -> {
                    TestPhones.tick(player, phone);
                    helper.assertTrue(running(player, phone, app).asking() == AppPermission.NOTIFICATIONS,
                            "each thing is asked by itself");
                })
                .thenExecute(() -> TestPhones.act(player, phone, Action.OWN_ALLOW, app.id(),
                        AppPermission.NOTIFICATIONS.serializedName(), 1L))
                .thenWaitUntil(() -> {
                    TestPhones.tick(player, phone);
                    helper.assertTrue(TestPhones.state(player, phone).alerts().stream().map(PortableAlert::app)
                            .anyMatch(app.id()::equals), "told yes, it notifies");
                })
                .thenSucceed();
    }

    /** Behind the home it works now and then, and not at all while the telephone saves power. */
    @GameTest(template = ARENA, timeoutTicks = 1200)
    public static void app_worksBehindNowAndThen(final GameTestHelper helper) {
        final ServerPlayer player = TestPhones.player(helper, "behind-test");
        final ItemStack phone = TestPhones.hold(player, PortableItems.HIGHTIDE_WAVE.get());
        final AppPackage app = counter(MobileFamily.DROIDIX);
        put(helper, player, phone, app);
        helper.startSequence()
                .thenWaitUntil(() -> {
                    TestPhones.tick(player, phone);
                    helper.assertTrue(texts(player, phone, app).contains("0"), "it is open");
                })
                .thenExecute(() -> TestPhones.act(player, phone, Action.SHOWN, "HOME", "", 0L))
                .thenExecuteFor(450, () -> TestPhones.tick(player, phone))
                .thenExecute(() -> {
                    final String behind = own(player, phone, app).kept("behind");
                    helper.assertTrue("1".equals(behind) || "2".equals(behind),
                            "twice at most in twenty seconds; got " + behind);
                    TestPhones.act(player, phone, Action.SET, MobileSetting.LOW_POWER.serializedName(), "", 1L);
                })
                .thenExecuteFor(300, () -> TestPhones.tick(player, phone))
                .thenExecute(() -> {
                    final String before = own(player, phone, app).kept("behind");
                    helper.assertTrue("1".equals(before) || "2".equals(before), "saving power, no more; got " + before);
                })
                .thenSucceed();
    }

    /** An error nobody caught stops the app and says so; the telephone goes on. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void app_stoppedByItsOwnMistakeSaysSo(final GameTestHelper helper) {
        final ServerPlayer player = TestPhones.player(helper, "fails-test");
        final ItemStack phone = TestPhones.hold(player, PortableItems.HIGHTIDE_WAVE.get());
        final AppPackage app = TestPhones.app(MobileFamily.DROIDIX, "Fails", "", FAILS);
        put(helper, player, phone, app);
        helper.startSequence()
                .thenWaitUntil(() -> {
                    TestPhones.tick(player, phone);
                    helper.assertFalse(running(player, phone, app).failure().isEmpty(), "it says it stopped");
                })
                .thenExecute(() -> helper.assertTrue(own(player, phone, app).kept("never") == null, "and did nothing"))
                .thenSucceed();
    }

    /**
     * A package on a computer of the network is copied onto a Droidix, which installs it only once its Developer
     * options let unknown apps in; another family's is refused.
     */
    @GameTest(template = ARENA, timeoutTicks = 1200)
    public static void files_installAPackageOnlyWhenTheDeviceLetsThem(final GameTestHelper helper) {
        TestPhones.network(helper);
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(TestPhones.COMPUTER);
        final AppPackage app = counter(MobileFamily.DROIDIX);
        final AppPackage other = counter(MobileFamily.QOS);
        write(pc, "progs/counter/bin/Counter.apk", app);
        write(pc, "progs/counter/bin/Counter.qpa", other);
        final ServerPlayer player = TestPhones.player(helper, "files-test");
        final ItemStack phone = TestPhones.hold(player, PortableItems.HIGHTIDE_WAVE.get());
        helper.startSequence()
                .thenWaitUntil(() -> {
                    TestPhones.tick(player, phone);
                    helper.assertTrue(TestPhones.joined(player, phone) && pc.networkUuid() != null, "both are on it");
                })
                .thenExecute(() -> {
                    for (final String file : List.of("Counter.apk", "Counter.qpa")) {
                        TestPhones.act(player, phone, Action.FILES_COPY, pc.nodeUuid().asString(),
                                "progs/counter/bin/" + file, 0L);
                        helper.assertTrue(TestPhones.state(player, phone).own().downloads().containsKey(file),
                                file + " is among its downloads; got "
                                        + TestPhones.state(player, phone).own().downloads().keySet());
                    }
                    TestPhones.act(player, phone, Action.FILES_INSTALL, "Counter.apk", "", 0L);
                    helper.assertTrue(TestPhones.state(player, phone).own().all().isEmpty(), "it lets none in yet");
                    TestPhones.act(player, phone, Action.SET, MobileSetting.DEVELOPER.serializedName(), "", 1L);
                    TestPhones.act(player, phone, Action.SET, MobileSetting.UNKNOWN_APPS.serializedName(), "", 1L);
                    TestPhones.act(player, phone, Action.FILES_INSTALL, "Counter.apk", "", 0L);
                    TestPhones.act(player, phone, Action.FILES_INSTALL, "Counter.qpa", "", 0L);
                    helper.assertTrue(TestPhones.state(player, phone).own().all().size() == 1
                            && own(player, phone, app) != null, "its own family's goes in, the other does not");
                    TestPhones.act(player, phone, Action.FILES_DELETE, "Counter.qpa", "", 0L);
                    helper.assertFalse(TestPhones.state(player, phone).own().downloads().containsKey("Counter.qpa"),
                            "a download is deleted");
                })
                .thenSucceed();
    }

    /** {@code sigma build --app} writes the package, and Virtual Studio sends it to its player's own telephone. */
    @GameTest(template = ARENA, timeoutTicks = 1200)
    public static void studio_buildsAnAppAndOpensItOnThePlayersOwnPhone(final GameTestHelper helper) {
        TestPhones.network(helper);
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(TestPhones.COMPUTER);
        for (final String id : List.of("sgsc", "sigma")) {
            pc.console().install(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, id).toString());
        }
        DiskFilesystem.write(pc.systemDisk(), "progs/counter/MainPage.sgs", FileType.SGS, COUNTER, Long.MAX_VALUE,
                FilesystemKind.HIERARCHICAL);
        DiskFilesystem.write(pc.systemDisk(), "progs/counter/app.manifest", FileType.TXT, "title: Counter\n",
                Long.MAX_VALUE, FilesystemKind.HIERARCHICAL);
        final ServerPlayer player = TestPhones.player(helper, "studio-test");
        final ItemStack phone = TestPhones.hold(player, PortableItems.HIGHTIDE_WAVE.get());
        final ServerPlayer stranger = TestPhones.player(helper, "studio-stranger");
        final IHostAddress host = Hosts.addressOf(pc);
        final String id = counter(MobileFamily.DROIDIX).id();
        final String made = "progs/counter/bin/counter.apk";
        helper.startSequence()
                .thenWaitUntil(() -> {
                    TestPhones.tick(player, phone);
                    helper.assertTrue(TestPhones.joined(player, phone) && pc.networkUuid() != null, "both are on it");
                })
                .thenExecute(() -> {
                    final TerminalHand hand = new TerminalHand(pc, helper.getLevel());
                    hand.type("cd \\");
                    hand.type("sigma build --app progs\\counter");
                    helper.assertTrue(DiskFilesystem.read(pc.systemDisk(), made).isPresent(),
                            "the package is in bin; got " + hand.transcript(SAID).replace('\n', '|'));
                    helper.assertTrue(StudioPhones.phones(stranger, helper.getLevel(), host, MobileFamily.DROIDIX)
                            .isEmpty(), "nobody else's telephone is offered");
                    helper.assertValueEqual(StudioPhones.phones(player, helper.getLevel(), host,
                            MobileFamily.DROIDIX).size(), 1, "the player's own is");
                    deploy(player, helper, host, phone, made);
                    helper.assertTrue(TestPhones.state(player, phone).own().find(id) == null,
                            "not before its Developer options are on");
                    TestPhones.act(player, phone, Action.SET, MobileSetting.DEVELOPER.serializedName(), "", 1L);
                    TestPhones.act(player, phone, Action.RAISED, "", "", 0L);
                    TestPhones.act(player, phone, Action.SHOWN, "HOME", "", 0L);
                    deploy(player, helper, host, phone, made);
                    helper.assertTrue(TestPhones.state(player, phone).own().find(id) != null
                            && Portables.shown(phone).appShown().orElse("").equals(id), "sent, and open on it");
                })
                .thenWaitUntil(() -> {
                    TestPhones.tick(player, phone);
                    final AppRun run = AppRuns.find(Portables.id(phone), id);
                    helper.assertTrue(run != null && run.window() != null, "and running");
                })
                .thenSucceed();
    }

    /** A dropped or switched off telephone runs nothing. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void app_endsWhenItsPhoneIsSwitchedOff(final GameTestHelper helper) {
        final ServerPlayer player = TestPhones.player(helper, "off-test");
        final ItemStack phone = TestPhones.hold(player, PortableItems.HIGHTIDE_WAVE.get());
        final AppPackage app = counter(MobileFamily.DROIDIX);
        put(helper, player, phone, app);
        helper.assertTrue(AppRuns.find(Portables.id(phone), app.id()) != null, "it runs");
        Portables.switchOff(helper.getLevel(), phone);
        TestPhones.tick(player, phone);
        helper.assertTrue(AppRuns.find(Portables.id(phone), app.id()) == null, "switched off, it does not");
        helper.succeed();
    }

    private static AppPackage counter(final MobileFamily family) {
        return TestPhones.app(family, "Counter", "title: Counter\nabout: Counts\n", COUNTER);
    }

    /* Puts the app on the device and opens it, as its player does. */
    private static void put(final GameTestHelper helper, final ServerPlayer player, final ItemStack phone,
                            final AppPackage app) {
        helper.assertTrue(TestPhones.state(player, phone).own().install(app), "it goes on the device");
        open(player, phone, app);
    }

    /* Held up, as its player does to use it: put away it locks, and what is behind a lock does not run. */
    private static void open(final ServerPlayer player, final ItemStack phone, final AppPackage app) {
        TestPhones.act(player, phone, Action.RAISED, "", "", 0L);
        TestPhones.act(player, phone, Action.SHOWN, "APP:player/" + app.id(), "", 0L);
        TestPhones.act(player, phone, Action.OWN_OPEN, app.id(), "", 0L);
    }

    private static OwnApp own(final ServerPlayer player, final ItemStack phone, final AppPackage app) {
        final OwnApp own = TestPhones.state(player, phone).own().find(app.id());
        if (own == null) {
            throw new GameTestAssertException(app.id() + " is not on the device");
        }
        return own;
    }

    private static AppRun running(final ServerPlayer player, final ItemStack phone, final AppPackage app) {
        final AppRun run = AppRuns.find(Portables.id(phone), app.id());
        if (run == null) {
            throw new GameTestAssertException(app.id() + " does not run");
        }
        return run;
    }

    /* The words of the labels its page shows now. */
    private static List<String> texts(final ServerPlayer player, final ItemStack phone, final AppPackage app) {
        return children(running(player, phone, app)).stream().filter(widget -> "Label".equals(widget.type()))
                .map(widget -> String.valueOf(widget.get(UiWidgets.TEXT))).toList();
    }

    private static void press(final ServerPlayer player, final ItemStack phone, final AppPackage app) {
        final AppRun run = running(player, phone, app);
        final long button = children(run).stream().filter(widget -> "Button".equals(widget.type())).findFirst()
                .map(widget -> Numbers.toLong(widget.get(UiWidgets.ID))).orElseThrow();
        AppRuns.touch(new PortableTouchPayload(Portables.id(phone), app.id(), new UiEventPayload(
                IHostAddress.of(player.blockPosition()), 0, 0L, button, "click", "", 0, 0)), player,
                player.serverLevel());
    }

    private static List<Values.Obj> children(final AppRun run) {
        final Object content = run.window() == null ? null : run.window().get(UiWidgets.CONTENT);
        return content instanceof Values.Obj column && column.get(UiWidgets.CHILDREN) instanceof Values.ListValue all
                ? all.items().stream().map(Values.Obj.class::cast).toList() : List.of();
    }

    private static void write(final PersonalComputerBlockEntity pc, final String path, final AppPackage app) {
        DiskFilesystem.write(pc.systemDisk(), path, FileType.APK, app.write(), Long.MAX_VALUE,
                FilesystemKind.HIERARCHICAL);
    }

    private static void deploy(final ServerPlayer player, final GameTestHelper helper, final IHostAddress host,
                               final ItemStack phone, final String path) {
        StudioPhones.handle(new StudioPhonePayload(host, StudioPhonePayload.Action.DEPLOY,
                Portables.id(phone).toString(), path), player, helper.getLevel());
    }
}
