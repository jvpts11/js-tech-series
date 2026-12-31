/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.client.BootSequenceScreen;
import dev.jstech.computers.client.FirmwareScreen;
import dev.jstech.computers.client.firmware.ISetupLink;
import dev.jstech.computers.client.firmware.Setup;
import dev.jstech.computers.client.firmware.SetupFaces;
import dev.jstech.computers.client.firmware.StartupSecurityFace;
import dev.jstech.computers.hardware.PsuCondition;
import dev.jstech.computers.hardware.PsuSpec;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.MonitorSessionMenu;
import dev.jstech.computers.operation.payload.FirmwareActionPayload;
import dev.jstech.computers.operation.payload.FirmwareHouseState;
import dev.jstech.computers.operation.payload.FirmwareStatePayload;
import dev.jstech.computers.operation.payload.firmware.FirmwareListingPayload;
import dev.jstech.computers.os.FirmwareHouse;
import dev.jstech.computers.os.FirmwareKind;
import dev.jstech.computers.os.InstallMode;
import dev.jstech.computers.os.QuincePost;
import dev.jstech.computers.os.QuinceStart;
import dev.jstech.computers.os.StartupSecurity;
import dev.jstech.computers.os.media.MediaDriveType;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraCodecs;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.Text;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/**
 * The firmwares no PC ever had: each is drawn with a machine that has something to say at it, and what is typed or
 * pressed there asks of the machine what it says it does.
 */
public final class FirmwareHouseClientTests {

    private static final int OPEN = 20;
    private static final int SETTLE = 4;
    /* How long a self-test shown half way through takes in all. */
    private static final int TESTING = 200;

    private FirmwareHouseClientTests() {
    }

    @ClientTest(timeoutTicks = 1200)
    public static void everyFirmware_isDrawn(final ClientTestContext ctx) {
        ClientTestContext chain = ctx;
        for (final FirmwareHouse house : FirmwareHouse.values()) {
            if (house.hasSetup()) {
                StartupSecurityFace.openNextOn(true);
                chain = chain.then(0, () -> {
                    StartupSecurityFace.openNextOn(true);
                    open(house);
                }).thenAwaitScreen(FirmwareScreen.class, OPEN)
                        .then(1, () -> lines(house).forEach(line -> type(ctx, line)))
                        .thenScreenshot(SETTLE, "house-" + house.name().toLowerCase(Locale.ROOT));
            }
        }
        chain.then(0, () -> Minecraft.getInstance().setScreen(null)).thenAwaitNoScreen(OPEN);
    }

    @ClientTest(timeoutTicks = 1200)
    public static void everySelfTest_isDrawn(final ClientTestContext ctx) {
        ClientTestContext chain = ctx;
        for (final FirmwareHouse house : List.of(FirmwareHouse.OPENBOOT, FirmwareHouse.PAKARD_CONSOLE,
                FirmwareHouse.PAKARD_EFI, FirmwareHouse.IMB_CONSOLE, FirmwareHouse.IMB_HMC,
                FirmwareHouse.QUINCE_ROM)) {
            chain = chain.then(0, () -> test(house)).thenAwaitScreen(BootSequenceScreen.class, OPEN)
                    .thenScreenshot(house == FirmwareHouse.QUINCE_ROM ? SETTLE : TESTING / 2,
                            "house-test-" + house.name().toLowerCase(Locale.ROOT));
        }
        chain.then(0, () -> Minecraft.getInstance().setScreen(null)).thenAwaitNoScreen(OPEN);
    }

    @ClientTest
    public static void openBootWords_doWhatTheySay(final ClientTestContext ctx) {
        final Asked asked = new Asked();
        final Setup setup = setup(FirmwareHouse.OPENBOOT, asked);
        say(setup, "setenv boot-device disk1");
        say(setup, "setenv auto-boot? false");
        say(setup, "boot disk1");
        say(setup, "boot disk7");
        say(setup, "boot disk2");
        say(setup, "format disk2");
        say(setup, "format disk2");
        say(setup, "raid raid0");
        say(setup, "power-off");
        ctx.assertTrue(asked.said.equals(List.of(act(FirmwareActionPayload.ACTION_SET_BOOT, 1),
                act(FirmwareActionPayload.ACTION_AUTO_BOOT, 0),
                "system " + FirmwareActionPayload.ACTION_START_NOW + ":1",
                act(FirmwareActionPayload.ACTION_FORMAT, 2), act(FirmwareActionPayload.ACTION_RAID_MODE, 1), "off")),
                "asked " + asked.said);
    }

    @ClientTest
    public static void bootConsoleCommands_needOnlyTheirCapitals(final ClientTestContext ctx) {
        final Asked asked = new Asked();
        final Setup setup = setup(FirmwareHouse.PAKARD_CONSOLE, asked);
        say(setup, "pa pri p1");
        say(setup, "co");
        say(setup, "au off");
        say(setup, "ma");
        say(setup, "bo p1");
        say(setup, "bo p2");
        say(setup, "ser");
        say(setup, "fo p4");
        say(setup, "fo p4");
        ctx.assertTrue(asked.said.equals(List.of(act(FirmwareActionPayload.ACTION_SET_BOOT, 1),
                act(FirmwareActionPayload.ACTION_AUTO_BOOT, 0),
                "system " + FirmwareActionPayload.ACTION_START_NOW + ":1",
                "medium " + FirmwareActionPayload.ACTION_INSTALL + ":77",
                act(FirmwareActionPayload.ACTION_FORMAT, 2))), "asked " + asked.said);
    }

    @ClientTest
    public static void openFirmwareWords_startListAndSwitchOff(final ClientTestContext ctx) {
        final Asked asked = new Asked();
        final Setup setup = setup(FirmwareHouse.QUINCE_OPEN_FIRMWARE, asked);
        say(setup, "dir hd:,\\System%20Folder");
        say(setup, "boot hd1:,\\\\:tbxi");
        say(setup, "q-boot");
        say(setup, "quince-boot");
        say(setup, "shut-down");
        ctx.assertTrue(asked.said.equals(List.of("list 0:System Folder",
                "system " + FirmwareActionPayload.ACTION_START_NOW + ":1", act(FirmwareActionPayload.ACTION_GO_ON, 0),
                act(FirmwareActionPayload.ACTION_GO_ON, 0), "off")), "asked " + asked.said);
    }

    @ClientTest
    public static void operatorConsole_loadsTheAddressTyped(final ClientTestContext ctx) {
        final Asked asked = new Asked();
        final Setup setup = setup(FirmwareHouse.IMB_CONSOLE, asked);
        for (final char letter : "0191".toCharArray()) {
            setup.face().typed(letter, setup);
        }
        setup.key(GLFW.GLFW_KEY_F6);
        setup.key(GLFW.GLFW_KEY_F5);
        setup.key(GLFW.GLFW_KEY_TAB);
        setup.face().typed('C', setup);
        setup.key(GLFW.GLFW_KEY_F5);
        ctx.assertTrue(asked.said.equals(List.of(act(FirmwareActionPayload.ACTION_SET_BOOT, 1),
                "system " + FirmwareActionPayload.ACTION_START_NOW + ":1",
                "system " + FirmwareActionPayload.ACTION_CLEAR_START + ":1")), "asked " + asked.said);
    }

    @ClientTest
    public static void bootManager_startsTheLineChosen(final ClientTestContext ctx) {
        final Asked asked = new Asked();
        final Setup setup = setup(FirmwareHouse.PAKARD_EFI, asked);
        setup.key(GLFW.GLFW_KEY_DOWN);
        setup.key(GLFW.GLFW_KEY_ENTER);
        setup.key(GLFW.GLFW_KEY_B);
        setup.key(GLFW.GLFW_KEY_ENTER);
        ctx.assertTrue(asked.said.equals(List.of("system " + FirmwareActionPayload.ACTION_START_NOW + ":1",
                act(FirmwareActionPayload.ACTION_AUTO_BOOT, 0))), "asked " + asked.said);
    }

    @ClientTest
    public static void startupSecurity_isSetOnlyOnceItIsAccepted(final ClientTestContext ctx) {
        StartupSecurityFace.openNextOn(true);
        final Asked asked = new Asked();
        final Setup setup = setup(FirmwareHouse.QUINCE_CHIP, asked);
        setup.key(GLFW.GLFW_KEY_DOWN);
        ctx.assertTrue(asked.said.isEmpty(), "picking a level asks nothing yet: " + asked.said);
        setup.key(GLFW.GLFW_KEY_ENTER);
        ctx.assertTrue(asked.said.equals(List.of(act(FirmwareActionPayload.ACTION_SECURITY,
                StartupSecurity.NONE.id()))), "asked " + asked.said);
    }

    /* What is typed at each prompt for its picture, which is what the drawing of it has typed. */
    private static List<String> lines(final FirmwareHouse house) {
        return switch (house) {
            case OPENBOOT -> List.of("probe-scsi", "printenv", "setenv boot-device disk1", "devalias");
            case PAKARD_CONSOLE -> List.of("sea");
            case QUINCE_OPEN_FIRMWARE -> List.of("printenv", "dir hd:,\\", "setenv boot-device hd1:", "devalias");
            default -> List.of();
        };
    }

    private static void type(final ClientTestContext ctx, final String line) {
        final FirmwareScreen screen = ctx.screen(FirmwareScreen.class);
        for (final char letter : line.toCharArray()) {
            screen.charTyped(letter, 0);
        }
        screen.keyPressed(GLFW.GLFW_KEY_ENTER, 0, 0);
        if (line.startsWith("dir ")) {
            screen.setup().listed(List.of(new FirmwareListingPayload.Line("Applications", true, 0L, 0L),
                    new FirmwareListingPayload.Line("System Folder", true, 0L, 0L),
                    new FirmwareListingPayload.Line("quarry plan.txt", false, 1_024L, 74_300L)));
        }
    }

    private static void say(final Setup setup, final String line) {
        for (final char letter : line.toCharArray()) {
            setup.face().typed(letter, setup);
        }
        setup.key(GLFW.GLFW_KEY_ENTER);
    }

    private static Setup setup(final FirmwareHouse house, final Asked asked) {
        final Setup setup = new Setup(SetupFaces.of(house, eraOf(house)), eraOf(house), asked);
        setup.accept(state(house, true));
        return setup;
    }

    private static void open(final FirmwareHouse house) {
        final Minecraft minecraft = Minecraft.getInstance();
        final Era era = eraOf(house);
        FirmwareScreen.faceWith(FirmwareKind.forEra(era), state(house, false));
        minecraft.setScreen(new FirmwareScreen(menu(era, MonitorSessionMenu.Phase.FIRMWARE),
                minecraft.player.getInventory(), Component.empty()));
    }

    /* A self-test of the firmware; the Russet 128K's is one that ended with nothing to start. */
    private static void test(final FirmwareHouse house) {
        final Minecraft minecraft = Minecraft.getInstance();
        final Era era = eraOf(house);
        final boolean rom = house == FirmwareHouse.QUINCE_ROM;
        BootSequenceScreen.faceWith(FirmwareKind.forEra(era), "", TESTING, rom, "",
                new QuincePost(house, rom ? QuinceStart.ROM : QuinceStart.NONE, false, false), "",
                state(house, false));
        minecraft.setScreen(new BootSequenceScreen(menu(era, MonitorSessionMenu.Phase.POST),
                minecraft.player.getInventory(), Component.empty()));
    }

    private static MonitorSessionMenu menu(final Era era, final MonitorSessionMenu.Phase phase) {
        return new MonitorSessionMenu(0, Minecraft.getInstance().player.getInventory(), IHostAddress.NOWHERE,
                IHostAddress.NOWHERE, era, phase);
    }

    private static Era eraOf(final FirmwareHouse house) {
        return switch (house) {
            case OPENBOOT, IMB_CONSOLE, QUINCE_ROM -> HardwareEra.VINTAGE;
            case QUINCE_OPEN_FIRMWARE -> HardwareEra.LEGACY;
            case PAKARD_CONSOLE, PAKARD_EFI, QUINCE_EFI -> HardwareEra.TRANSITION;
            case IMB_HMC -> HardwareEra.EXA;
            default -> HardwareEra.ADVANCED;
        };
    }

    /* A machine of the house with two systems, an empty disk, an installer and the network; an array when asked. */
    private static FirmwareStatePayload state(final FirmwareHouse house, final boolean array) {
        final Machine of = machineOf(house);
        final Era era = eraOf(house);
        final FirmwareStatePayload.Machine machine = new FirmwareStatePayload.Machine(Text.literal(of.name()),
                Text.literal(of.processor()), 4, of.mhz(), "", 64, "", Text.literal(of.board()), of.memoryMb(), 4, 12,
                Text.literal("Module"), Text.EMPTY, 1, 1, era.text(), 0);
        final List<FirmwareStatePayload.Entry> entries = List.of(disk(0, of.first(), of.size(), true),
                disk(1, of.second(), of.size(), true), disk(2, "no system", of.size(), false),
                new FirmwareStatePayload.Entry(FirmwareStatePayload.KIND_MEDIA, 77L, "jsc:debian",
                        Text.literal(of.disc()), MediaDriveType.CD_DRIVE.driveName(), "", Text.EMPTY, true,
                        InstallMode.GUIDED.id()));
        final List<FirmwareHouseState.Part> parts = house == FirmwareHouse.PAKARD_CONSOLE
                ? List.of(new FirmwareHouseState.Part(2, 2, 16_384, 8), new FirmwareHouseState.Part(2, 2, 16_384, 8))
                : List.of(new FirmwareHouseState.Part(4, 4, of.memoryMb(), 4));
        return new FirmwareStatePayload(IHostAddress.NOWHERE, EraCodecs.placeOf(era), machine, 0, 2, entries,
                array ? new FirmwareStatePayload.RaidInfo(true, 0, 3, 3, List.of(3_072L, 3_072L, 1_024L, 2_048L))
                        : FirmwareStatePayload.RaidInfo.ABSENT,
                new FirmwareStatePayload.Psu(Text.literal("Supply"), new PsuSpec(12_000, 90, false, 120, 1),
                        new PsuCondition(0.2f, List.of(0.2f))),
                new FirmwareStatePayload.Thermal(46, 3, 3, 0),
                new FirmwareStatePayload.Entry(FirmwareStatePayload.KIND_NETWORK, 0L, "", Text.literal("Network"),
                        Text.literal("Mirror on core-mf"), "", Text.EMPTY, true, -1), null,
                new FirmwareHouseState(house, true, StartupSecurity.REDUCED, of.host(), false, Text.EMPTY, parts, 4,
                        7_300));
    }

    private static Machine machineOf(final FirmwareHouse house) {
        return switch (house) {
            case OPENBOOT -> new Machine("Sun Enterprise 450", "4x UltraSPARC-II 400MHz", 400, "Logic Board", 2_048,
                    "Solarix 9", "Solarix 8", "Solarix 9 installer", "36 GB", "sun-1");
            case PAKARD_CONSOLE -> new Machine("Pakard Hyperdome", "4x Itanic 2", 1_500, "Cell Board", 32_768,
                    "PK-UX 11i", "PK-UX 10.20", "PK-UX 11i installer", "73 GB", "dome");
            case PAKARD_EFI -> new Machine("zx6000", "2x Itanic 2  1.5 GHz", 1_500, "Logic Board A7231", 12_288,
                    "PK-UX 11i", "Frames XP 64-Bit", "Frames XP 64-Bit installer", "73 GB", "zx");
            case IMB_CONSOLE -> new Machine("IMB Mainframe", "4x Integra Pro", 200, "Board", 16,
                    "Linux", "Debian", "Debian installer", "8 GB", "main");
            case IMB_HMC -> new Machine("exa-main", "4x Flagstaff", 4_200, "Board", 2_097_152,
                    "Debian 12", "Solarix 11", "Debian 12 installer", "64 TB", "exa-main");
            case QUINCE_OPEN_FIRMWARE -> new Machine("PowerQ3,6", "G4", 867, "Board", 512, "Quince OS X",
                    "Quince OS 9", "Quince OS X installer", "60 GB", "quarry");
            default -> new Machine("Quince", "Quince chip", 3_000, "Board", 32_768, "quinceOS 30", "Frames 7",
                    "Install OS X", "500 GB", "games");
        };
    }

    private static FirmwareStatePayload.Entry disk(final int slot, final String system, final String size,
                                                   final boolean bootable) {
        return new FirmwareStatePayload.Entry(FirmwareStatePayload.KIND_DISK, slot, "", Text.literal(system),
                Text.literal("Seabird 3.5in Disk"), size, Text.EMPTY, bootable, -1);
    }

    private static String act(final int action, final long ref) {
        return action + ":" + ref;
    }

    private record Machine(String name, String processor, int mhz, String board, int memoryMb, String first,
                           String second, String disc, String size, String host) {
    }

    /** What the firmware asked of its machine, in order. */
    private static final class Asked implements ISetupLink {

        private final List<String> said = new ArrayList<>();

        @Override
        public void act(final int action, final long ref, final int target) {
            this.said.add(FirmwareHouseClientTests.act(action, ref));
        }

        @Override
        public void onMedium(final int action, final FirmwareStatePayload.Entry medium, final int target) {
            this.said.add("medium " + action + ":" + medium.ref());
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
