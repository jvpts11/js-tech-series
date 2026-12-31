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
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.FilesApp;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.files.FileTransferPayloads;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.FramesTree;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.PixImage;
import dev.jstech.computers.os.fs.StoredFile;
import dev.jstech.computers.os.media.MediaReaderBlockEntity;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * Frames 12's own desktop (computers/docs/design/interface.md), on a computer of the Exa with a neural processor: the
 * File Explorer with the pictures themselves and what Autopilot says of one, its menus, the Start menu with what is
 * suggested and asked, the copy window, the volume, and what greets the first time.
 */
public final class FramesTwelveClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 200;
    private static final int LONG_WAIT = 600;
    private static final int BOOT_WAIT = 1_200;
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos DRIVE = new BlockPos(4, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);
    private static final int SHOTS = 9;
    private static final int SHOT_W = 96;
    private static final int SHOT_H = 60;
    /** The colour of the band across each of the pictures the folder holds. */
    private static final int[] BANDS = {0xFF1F3F6E, 0xFF3F6A2C, 0xFF24262C, 0xFF2A7AF0, 0xFF8A3A2A, 0xFF5A3F8A};
    private static final int WHITE = 0xFFFFFFFF;
    private static final int PALE = 0xFFE6EBF5;
    private static final String FOLDER = "Shots";

    private FramesTwelveClientTests() {
    }

    @ClientTest(timeoutTicks = 4_000)
    public static void explorer_showsThePicturesAndWhatAutopilotSaysOfOne(final ClientTestContext ctx) {
        started(ctx)
                .then(SETTLE, () -> DesktopScreen.requestOpenFiles(tree().pictures() + "/" + FOLDER))
                .thenWaitUntil(() -> files(ctx) != null && files(ctx).rowPoint("shop-05.pix") != null, SCREEN_WAIT,
                        "the folder of pictures to be listed")
                .thenWaitUntil(() -> files(ctx).picturesShown(), SCREEN_WAIT, "every picture to be read")
                .then(SETTLE, () -> ctx.clickDesktop(files(ctx).rowPoint("shop-05.pix")))
                .thenWaitUntil(() -> files(ctx).barPoint("ask") != null, SCREEN_WAIT, "Autopilot to be on this PC")
                .thenScreenshot(SETTLE * 5, "12-explorer")
                .then(SETTLE, () -> ctx.rightClickDesktop(files(ctx).rowPoint("shop-05.pix")))
                .thenScreenshot(SETTLE, "12-explorer-menu")
                .then(SETTLE, () -> ctx.clickDesktop(files(ctx).contextPoint("Ask about this file")))
                .thenScreenshot(SETTLE * 6, "12-explorer-asked");
    }

    @ClientTest(timeoutTicks = 4_000)
    public static void explorer_openItsMenusAndGoesByTheWayUnderItsName(final ClientTestContext ctx) {
        started(ctx)
                .then(SETTLE, () -> DesktopScreen.requestOpenFiles(tree().pictures() + "/" + FOLDER))
                .thenWaitUntil(() -> files(ctx) != null && files(ctx).barPoint("view") != null, SCREEN_WAIT,
                        "the Explorer with its row of menus")
                .then(SETTLE, () -> ctx.clickDesktop(files(ctx).barPoint("view")))
                .thenScreenshot(SETTLE, "12-explorer-view")
                .then(SETTLE, () -> ctx.clickDesktop(files(ctx).contextPoint("Details")))
                .thenScreenshot(SETTLE, "12-explorer-details")
                .then(SETTLE, () -> ctx.clickDesktop(files(ctx).barPoint("road." + tree().pictures())))
                .thenWaitUntil(() -> files(ctx).rowPoint(FOLDER) != null, SCREEN_WAIT,
                        "a press on the way to go to the folder it names")
                .then(SETTLE, () -> ctx.clickDesktop(files(ctx).barPoint("road.pc:")))
                .thenScreenshot(SETTLE * 3, "12-explorer-this-pc");
    }

    @ClientTest(timeoutTicks = 4_000)
    public static void start_keepsProgramsSuggestsAndAsks(final ClientTestContext ctx) {
        started(ctx)
                .then(SETTLE, () -> DesktopScreen.requestOpenFile(tree().documents() + "/orders.iql"))
                .thenWaitUntil(() -> ctx.screen(DesktopScreen.class).windowFor("Notepad") != null, SCREEN_WAIT,
                        "a file to be opened, which Start then lists")
                .then(SETTLE, () -> ctx.click(desktop(ctx).startButtonX(), desktop(ctx).startButtonY()))
                .thenWaitUntil(() -> desktop(ctx).startPoint("suggestion") != null, SCREEN_WAIT,
                        "Start to come up with what Autopilot suggests")
                .thenScreenshot(SETTLE * 3, "12-start")
                .then(SETTLE, () -> ctx.clickDesktop(desktop(ctx).startPoint("all")))
                .thenScreenshot(SETTLE, "12-start-all")
                .then(SETTLE, () -> ctx.type("cal"))
                .thenScreenshot(SETTLE, "12-start-search")
                .thenAssert(SETTLE, () -> desktop(ctx).startPoint("ask") != null,
                        "what is typed can be asked of Autopilot too")
                .then(SETTLE, () -> ctx.clickDesktop(desktop(ctx).startPoint("app.jsc:calculator")))
                .thenWaitUntil(() -> desktop(ctx).windowFor("Calculator") != null, SCREEN_WAIT,
                        "the program found to open");
    }

    @ClientTest(timeoutTicks = 6_000)
    public static void copy_showsItsSpeedUnderAutopilotsLine(final ClientTestContext ctx) {
        started(ctx)
                .thenServer(SETTLE, level -> {
                    final TestWorldBuilder world = TestWorldBuilder.at(level, ctx.origin());
                    world.setBlock(DRIVE, ComputingModule.FLOPPY_DRIVE.get());
                    world.blockEntity(DRIVE, MediaReaderBlockEntity.class).mediaSlot()
                            .setStackInSlot(0, new ItemStack(ComputingModule.FLOPPY_DISK.get()));
                })
                .thenServer(20, level -> {
                    final ItemStack disk = TestWorldBuilder.at(level, ctx.origin())
                            .blockEntity(COMPUTER, PersonalComputerBlockEntity.class).systemDisk();
                    for (final String part : List.of("part1.txt", "part2.txt", "part3.txt", "part4.txt")) {
                        DiskFilesystem.write(disk, part, FileType.TXT, "x".repeat(StoredFile.MOST_CHARS),
                                Long.MAX_VALUE, FilesystemKind.HIERARCHICAL);
                        FileTransferPayloads.copy(level, ctx.serverPlayer(), IHostAddress.of(ctx.abs(COMPUTER)), part,
                                "media:" + ctx.abs(DRIVE).asLong());
                    }
                })
                .thenWaitUntil(() -> desktop(ctx).copyWindowUp() && desktop(ctx).copyFraction() > 0.4, LONG_WAIT,
                        "the copy window once the copy outlasts a moment")
                .thenScreenshot(1, "12-copy")
                .then(SETTLE, () -> press(ctx, desktop(ctx).copyPausePoint()))
                .thenWaitUntil(() -> desktop(ctx).copyPaused(), SCREEN_WAIT, "Pause to pause it");
    }

    /** With its dark mode on, every one of its pieces is dark: the Explorer, its menus, Start and the volume's pane. */
    @ClientTest(timeoutTicks = 4_000)
    public static void darkMode_reachesEveryPieceOfItsOwn(final ClientTestContext ctx) {
        started(ctx, true)
                .then(SETTLE, () -> DesktopScreen.requestOpenFiles(tree().pictures() + "/" + FOLDER))
                .thenWaitUntil(() -> files(ctx) != null && files(ctx).rowPoint("shop-05.pix") != null, SCREEN_WAIT,
                        "the folder of pictures to be listed")
                .thenWaitUntil(() -> files(ctx).picturesShown(), SCREEN_WAIT, "every picture to be read")
                .then(SETTLE, () -> ctx.rightClickDesktop(files(ctx).rowPoint("shop-05.pix")))
                .thenScreenshot(SETTLE * 5, "12-dark-explorer")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .then(SETTLE, () -> ctx.click(desktop(ctx).startButtonX(), desktop(ctx).startButtonY()))
                .thenWaitUntil(() -> desktop(ctx).startPoint("all") != null, SCREEN_WAIT, "Start to come up")
                .thenScreenshot(SETTLE * 3, "12-dark-start")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .then(SETTLE, () -> press(ctx, desktop(ctx).speakerPoint()))
                .thenScreenshot(SETTLE, "12-dark-volume");
    }

    @ClientTest(timeoutTicks = 3_000)
    public static void volume_opensInAPaneOfItsOwn(final ClientTestContext ctx) {
        started(ctx)
                .then(SETTLE, () -> press(ctx, desktop(ctx).speakerPoint()))
                .thenAssert(2, () -> desktop(ctx).volumeControlOpen() && desktop(ctx).volumeLook().equals("PANE"),
                        "the speaker opens Frames 12's own")
                .then(2, () -> press(ctx, desktop(ctx).volumePoint("track", 60)))
                .thenScreenshot(SETTLE, "12-volume")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .then(SETTLE, () -> ctx.rightClickDesktop(new int[] {260, 200}))
                .thenScreenshot(SETTLE, "12-desk-menu");
    }

    @ClientTest(timeoutTicks = 3_000)
    public static void welcome_saysWhatThisComputerIs(final ClientTestContext ctx) {
        started(ctx)
                .thenWaitUntil(() -> desktop(ctx).windowFor("Get started") != null, SCREEN_WAIT,
                        "the window that greets")
                .thenScreenshot(SETTLE * 5, "12-welcome");
    }

    /* A computer of the Exa running Frames 12, with a folder of pictures and a few files, at its desktop. */
    private static ClientTestContext started(final ClientTestContext ctx) {
        return started(ctx, false);
    }

    private static ClientTestContext started(final ClientTestContext ctx, final boolean dark) {
        return ctx.thenBuild(0, world -> {
            final PersonalComputerBlockEntity computer = AutodeckClientTests.exaComputer(world);
            if (!computer.installOs(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_12"))) {
                throw new IllegalStateException("could not install Frames 12 on the Exa computer");
            }
            computer.console().settings().setDarkMode(dark);
            computer.togglePower();
            world.placeMonitor(MONITOR, Direction.EAST);
        })
                .thenServer(SETTLE, level -> {
                    final PersonalComputerBlockEntity computer = TestWorldBuilder.at(level, ctx.origin())
                            .blockEntity(COMPUTER, PersonalComputerBlockEntity.class);
                    keepFiles(computer.systemDisk());
                    computer.setChanged();
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> !desktop(ctx).launcherLabels().isEmpty(), SCREEN_WAIT,
                        "the desktop to list its programs")
                .then(SETTLE * 5, () -> { });
    }

    /* The pictures and the query on that disk; one that is refused fails the test here, with what refused it. */
    private static void keepFiles(final ItemStack disk) {
        final String shots = tree().pictures() + "/" + FOLDER;
        DiskFilesystem.mkdirs(disk, shots, FilesystemKind.HIERARCHICAL);
        for (int i = 0; i < SHOTS; i++) {
            write(disk, shots + "/shop-0" + (i + 1) + ".pix", FileType.PIX, page(i));
        }
        write(disk, tree().documents() + "/orders.iql", FileType.IQL,
                "SELECT * FROM orders;\nSELECT * FROM stock WHERE n < 64;\n");
    }

    private static void write(final ItemStack disk, final String path, final FileType type, final String content) {
        final DiskFilesystem.WriteResult written = DiskFilesystem.write(disk, path, type, content, Long.MAX_VALUE,
                FilesystemKind.HIERARCHICAL);
        if (written != DiskFilesystem.WriteResult.OK) {
            throw new IllegalStateException(path + " was not written: " + written);
        }
    }

    /* A picture of a shop's page: a band across its head and three things for sale under it. */
    private static String page(final int which) {
        final PixImage image = new PixImage(SHOT_W, SHOT_H);
        image.fillAll(PixImage.nearest(WHITE));
        final int band = BANDS[which % BANDS.length];
        box(image, 0, 0, SHOT_W, 10, band);
        for (int i = 0; i < 3; i++) {
            box(image, 5 + i * 30, 17, 26, 36, PALE);
            box(image, 8 + i * 30, 20, 20, 12, lighter(band, (which + i) % 3));
        }
        return image.encode();
    }

    private static void box(final PixImage image, final int x, final int y, final int w, final int h,
                            final int colour) {
        for (int row = y; row < y + h; row++) {
            image.line(x, row, x + w - 1, row, PixImage.nearest(colour));
        }
    }

    private static int lighter(final int argb, final int by) {
        int out = 0xFF;
        for (final int shift : new int[] {16, 8, 0}) {
            final int channel = argb >> shift & 0xFF;
            out = out << 8 | channel + (0xFF - channel) * (3 + by * 2) / 10;
        }
        return out;
    }

    private static FramesTree tree() {
        return FramesTree.ofRank(6);
    }

    private static DesktopScreen desktop(final ClientTestContext ctx) {
        return ctx.screen(DesktopScreen.class);
    }

    @Nullable
    private static FilesApp files(final ClientTestContext ctx) {
        return DesktopSteps.app(ctx, "jsc:files", FilesApp.class);
    }

    /* A point given on the screen rather than on the desktop, as the panel's own are. */
    private static void press(final ClientTestContext ctx, final int[] onScreen) {
        ctx.click(onScreen[0], onScreen[1]);
    }
}
