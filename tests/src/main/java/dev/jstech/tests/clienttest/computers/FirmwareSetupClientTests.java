/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.client.FirmwareScreen;
import dev.jstech.computers.client.firmware.ISetupLink;
import dev.jstech.computers.client.firmware.Setup;
import dev.jstech.computers.client.firmware.SetupFaces;
import dev.jstech.computers.client.firmware.SetupPage;
import dev.jstech.computers.hardware.Overclock;
import dev.jstech.computers.hardware.PsuCondition;
import dev.jstech.computers.hardware.PsuSpec;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.MonitorSessionMenu;
import dev.jstech.computers.operation.payload.FirmwareActionPayload;
import dev.jstech.computers.operation.payload.FirmwareStatePayload;
import dev.jstech.computers.os.FirmwareKind;
import dev.jstech.computers.os.InstallMode;
import dev.jstech.computers.os.media.MediaDriveType;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraCodecs;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.Text;
import dev.jstech.testkit.client.ClientTestHelper;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/**
 * The firmware setups, one an age: every page of each is drawn with a machine that has something to say on it, and
 * the keys ask of the machine what the page says they do and nothing else.
 */
public final class FirmwareSetupClientTests {

    private static final int OPEN = 20;
    private static final int SETTLE = 4;
    /* How far beside the glass its bezel is looked at, in the GUI's points: inside the thinnest there is. */
    private static final int ON_THE_BEZEL = 3;
    private static final List<Era> ERAS = List.of(HardwareEra.VINTAGE, HardwareEra.LEGACY, HardwareEra.TRANSITION,
            HardwareEra.STANDARD, HardwareEra.ADVANCED, HardwareEra.EXA);

    private FirmwareSetupClientTests() {
    }

    @ClientTest(timeoutTicks = 1200)
    public static void everyAgesPages_areDrawn(final ClientTestContext ctx) {
        ClientTestContext chain = ctx;
        for (final Era era : ERAS) {
            chain = chain.then(0, () -> open(era)).thenAwaitScreen(FirmwareScreen.class, OPEN);
            for (final SetupPage page : SetupFaces.of(era).pages()) {
                chain = chain.then(1, () -> ctx.screen(FirmwareScreen.class).open(page))
                        .thenScreenshot(SETTLE, "firmware-" + era.path() + "-" + page.name().toLowerCase(Locale.ROOT));
            }
        }
        chain.then(0, () -> Minecraft.getInstance().setScreen(null)).thenAwaitNoScreen(OPEN);
    }

    /** Whatever a firmware draws is on the glass: the bezel beside it is one colour from its top to its foot. */
    @ClientTest(timeoutTicks = 1200)
    public static void everyAgesPages_stayOnTheGlass(final ClientTestContext ctx) {
        ClientTestContext chain = ctx;
        for (final Era era : ERAS) {
            chain = chain.then(0, () -> open(era)).thenAwaitScreen(FirmwareScreen.class, OPEN);
            for (final SetupPage page : SetupFaces.of(era).pages()) {
                chain = chain.then(1, () -> {
                    ctx.screen(FirmwareScreen.class).open(page);
                    Minecraft.getInstance().getToasts().clear();
                }).then(SETTLE, () -> bezelIsClean(ctx, era.path() + "'s " + page));
            }
        }
        chain.then(0, () -> Minecraft.getInstance().setScreen(null)).thenAwaitNoScreen(OPEN);
    }

    @ClientTest
    public static void enter_onAPageThatOnlyReads_asksNothing(final ClientTestContext ctx) {
        for (final Era era : ERAS) {
            for (final SetupPage page : List.of(SetupPage.SYSTEM, SetupPage.CARDS, SetupPage.HEALTH)) {
                final Asked asked = new Asked();
                final Setup setup = setup(era, asked);
                if (setup.face().pages().contains(page)) {
                    setup.open(page);
                    setup.key(GLFW.GLFW_KEY_ENTER);
                    ctx.assertTrue(asked.said.isEmpty(), era.path() + "'s " + page + " asked " + asked.said);
                }
            }
        }
    }

    @ClientTest
    public static void deviceKeys_startOrderAndFormatTheChosenDisk(final ClientTestContext ctx) {
        for (final Era era : ERAS) {
            final Asked asked = new Asked();
            final Setup setup = setup(era, asked);
            // A number opens the devices from a menu, and picks the one it stands for.
            setup.key(GLFW.GLFW_KEY_2);
            ctx.assertTrue(setup.onDevices() && setup.selected() == 1, era.path() + ": 2 picks the second device");
            setup.key(GLFW.GLFW_KEY_EQUAL);
            setup.key(GLFW.GLFW_KEY_F);
            ctx.assertTrue(asked.said.equals(List.of(act(FirmwareActionPayload.ACTION_SET_BOOT, 1, -1))),
                    era.path() + ": plus puts it first and one F only arms: " + asked.said);
            setup.key(GLFW.GLFW_KEY_F);
            setup.key(GLFW.GLFW_KEY_ENTER);
            ctx.assertTrue(asked.said.equals(List.of(act(FirmwareActionPayload.ACTION_SET_BOOT, 1, -1),
                    act(FirmwareActionPayload.ACTION_FORMAT, 1, -1),
                    act(FirmwareActionPayload.ACTION_BOOT_DISK, 1, -1))), era.path() + ": " + asked.said);
        }
    }

    @ClientTest
    public static void installKey_installsFromTheInstallerThereIs(final ClientTestContext ctx) {
        for (final Era era : ERAS) {
            final Asked asked = new Asked();
            setup(era, asked).key(GLFW.GLFW_KEY_I);
            ctx.assertTrue(asked.said.equals(List.of(act(FirmwareActionPayload.ACTION_INSTALL, -1, 1))),
                    era.path() + ": " + asked.said);
        }
    }

    @ClientTest
    public static void tuningKeys_changeTheClockAndSaveIt(final ClientTestContext ctx) {
        for (final Era era : ERAS) {
            final Asked asked = new Asked();
            final Setup setup = setup(era, asked);
            setup.open(SetupPage.TUNING);
            for (int i = 0; i < 5; i++) {
                setup.key(GLFW.GLFW_KEY_EQUAL);
            }
            ctx.assertTrue(setup.draft().equals(new Overclock(5 * Overclock.CLOCK_STEP, 0)), era.path()
                    + ": plus pushes the clock, " + setup.draft());
            ctx.assertTrue(asked.said.isEmpty(), "nothing is asked until it is saved");
            setup.key(GLFW.GLFW_KEY_F10);
            ctx.assertTrue(asked.said.equals(List.of(act(FirmwareActionPayload.ACTION_OVERCLOCK,
                    5 * Overclock.CLOCK_STEP, 0))), era.path() + ": " + asked.said);
        }
    }

    @ClientTest
    public static void changedArray_isAskedTwice(final ClientTestContext ctx) {
        for (final Era era : ERAS) {
            final Asked asked = new Asked();
            final Setup setup = setup(era, asked);
            setup.open(SetupPage.STORAGE);
            setup.key(GLFW.GLFW_KEY_DOWN);
            setup.key(GLFW.GLFW_KEY_ENTER);
            ctx.assertTrue(asked.said.isEmpty(), era.path() + ": one Enter only arms the change");
            setup.key(GLFW.GLFW_KEY_ENTER);
            ctx.assertTrue(asked.said.equals(List.of(act(FirmwareActionPayload.ACTION_RAID_MODE, setup.raid().id(),
                    -1))), era.path() + ": " + asked.said);
        }
    }

    private static Setup setup(final Era era, final Asked asked) {
        final Setup setup = new Setup(SetupFaces.of(era), era, asked);
        setup.accept(state(era));
        return setup;
    }

    /* Nothing the page draws is on the bezel, a little to the left of the glass and to its right. */
    private static void bezelIsClean(final ClientTestContext ctx, final String page) {
        final FirmwareScreen screen = ctx.screen(FirmwareScreen.class);
        final int left = screen.getGuiLeft();
        final int top = screen.getGuiTop();
        try (ClientTestHelper.FrameSampler frame = ctx.sampleFrame()) {
            for (final int x : new int[] {left - ON_THE_BEZEL, left + screen.glassWidth() + ON_THE_BEZEL - 1}) {
                final int bezel = frame.pixel(x, top + screen.glassHeight() / 2);
                for (int y = top; y < top + screen.glassHeight(); y++) {
                    ctx.assertTrue(frame.pixel(x, y) == bezel, page + " page draws on the bezel, "
                            + (x < left ? "left" : "right") + " of the glass, " + (y - top) + " under its top: "
                            + Integer.toHexString(frame.pixel(x, y)) + " on " + Integer.toHexString(bezel));
                }
            }
        }
    }

    private static void open(final Era era) {
        final Minecraft minecraft = Minecraft.getInstance();
        FirmwareScreen.faceWith(FirmwareKind.forEra(era), state(era));
        minecraft.setScreen(new FirmwareScreen(new MonitorSessionMenu(0, minecraft.player.getInventory(),
                IHostAddress.NOWHERE, IHostAddress.NOWHERE, era, MonitorSessionMenu.Phase.FIRMWARE),
                minecraft.player.getInventory(), Component.empty()));
    }

    /* A machine of the age with two systems, an empty disk, an installer, the network, an array and a worn supply. */
    private static FirmwareStatePayload state(final Era era) {
        final boolean old = era.isAtMost(HardwareEra.TRANSITION);
        final FirmwareStatePayload.Machine machine = new FirmwareStatePayload.Machine(
                Text.literal(old ? "Workbench PC" : "Workshop Workstation"),
                Text.literal(old ? "Integra Pentix 4 2.4C" : "Integra Centro c7 4790K"), old ? 1 : 4,
                era == HardwareEra.VINTAGE ? 300 : old ? 2_400 : 4_000, old ? "x86" : "x86-64", old ? 32 : 64, "",
                Text.literal("MF ATX Motherboard (LGA1150)"), old ? 1_024 : 32_768, 2, 4,
                Text.literal("Stratix Layer DDR3-8192"), Text.literal("Envya Vertex GTX 780 Ti"), 1, 4, era.text(),
                3_072);
        final Text drive = (old ? MediaDriveType.CD_DRIVE : MediaDriveType.USB_PORT).driveName();
        final List<FirmwareStatePayload.Entry> entries = List.of(
                disk(0, "Frames XP", "40 GB", true), disk(1, "Debian", "80 GB", true),
                disk(2, "no system", "120 GB", false),
                new FirmwareStatePayload.Entry(FirmwareStatePayload.KIND_MEDIA, 77L, "jsc:ubuntu",
                        Text.literal("Ubuntu installer"), drive, "", Text.EMPTY, true, InstallMode.GUIDED.id()));
        return new FirmwareStatePayload(IHostAddress.NOWHERE, EraCodecs.placeOf(era), machine, 0, 1, entries,
                new FirmwareStatePayload.RaidInfo(true, 1, 3, 3, List.of(3_072L, 2_304L, 1_024L, 2_048L)),
                new FirmwareStatePayload.Psu(Text.literal("MF PowerBasic 500W"), new PsuSpec(500, 80, false, 120, 1),
                        new PsuCondition(0.86f, List.of(0.86f))),
                new FirmwareStatePayload.Thermal(58, 2, 3, 0),
                era == HardwareEra.VINTAGE ? null : new FirmwareStatePayload.Entry(FirmwareStatePayload.KIND_NETWORK,
                        0L, "", Text.literal("Network"), Text.literal("Mirror on core-mf"), "", Text.EMPTY, true, -1),
                new FirmwareStatePayload.Tuning(0, 0, true, machine.cpuMhz(), old ? 66 : 95, -1, false, false,
                        Text.literal("MF AquaLoop 240"), 300, new Overclock(12, 50), EraCodecs.placeOf(era), 90));
    }

    private static FirmwareStatePayload.Entry disk(final int slot, final String system, final String size,
                                                   final boolean bootable) {
        return new FirmwareStatePayload.Entry(FirmwareStatePayload.KIND_DISK, slot, "", Text.literal(system),
                Text.literal("Link IDE Disk"), size, Text.EMPTY, bootable, -1);
    }

    private static String act(final int action, final long ref, final int target) {
        return action + ":" + ref + ":" + target;
    }

    /** What the setup asked of its machine, in order. */
    private static final class Asked implements ISetupLink {

        private final List<String> said = new ArrayList<>();

        @Override
        public void act(final int action, final long ref, final int target) {
            this.said.add(FirmwareSetupClientTests.act(action, ref, target));
        }

        @Override
        public void onMedium(final int action, final FirmwareStatePayload.Entry medium, final int target) {
            this.said.add("medium " + action + ":" + medium.ref() + ":" + target);
        }

        @Override
        public void onSystem(final int action, final FirmwareStatePayload.Entry disk) {
            this.said.add("system " + action + ":" + disk.ref());
        }

        @Override
        public void list(final int slot, final String folder) {
            this.said.add("list " + slot + ":" + folder);
        }

        @Override
        public void switchOff() {
            this.said.add("off");
        }

        @Override
        public void askNetwork() {
            this.said.add("network");
        }

        @Override
        public void leave() {
            this.said.add("leave");
        }
    }
}
