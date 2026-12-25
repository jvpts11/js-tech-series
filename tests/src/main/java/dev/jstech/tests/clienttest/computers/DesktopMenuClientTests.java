/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.FilesApp;
import dev.jstech.computers.client.os.ShellApp;
import dev.jstech.testkit.client.ClientTestFailure;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * The desktop's own menus and settings: the right button on the wallpaper, its New menu making a
 * folder, the explorer's address bar typed over, a desktop drawn at a smaller scale still taking
 * clicks where things are drawn, and the title-bar buttons of a window behind another answering the first click.
 */
public final class DesktopMenuClientTests {

    private DesktopMenuClientTests() {
    }

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 80;
    private static final int BOOT_WAIT = 400;

    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);
    private static final ResourceLocation FRAMES_11 =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_11");
    private static final ResourceLocation FRAMES_XP =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_xp");
    /**
     * A point on the wallpaper, clear of the icon columns on the left, of the taskbar and of the Get started window,
     * which opens over the middle of a desktop never sat at.
     */
    private static final int[] WALLPAPER = {420, 60};

    /* By the program's own key, which every edition shares whatever it calls the file manager. */
    private static FilesApp files(final ClientTestContext ctx) {
        return DesktopSteps.app(ctx, "jsc:files", FilesApp.class);
    }

    /** The explorer windows, the front-most last. */
    private static List<DesktopWindow> explorers(final ClientTestContext ctx) {
        return ctx.screen(DesktopScreen.class).windowsFor("jsc:files");
    }

    /*
     * Clicks one title-bar button of a window that is not the front one, once, after checking that no window in front
     * covers the button, which would make the click land on that one instead.
     */
    private static void clickButtonBehind(final ClientTestContext ctx, final DesktopWindow behind, final int button) {
        final List<DesktopWindow> all = explorers(ctx);
        ctx.assertTrue(all.getLast() != behind, "the window is behind another");
        final int[] at = behind.buttonCentre(button);
        for (final DesktopWindow other : all) {
            if (other != behind && all.indexOf(other) > all.indexOf(behind)) {
                ctx.assertTrue(at[0] < other.x() || at[0] >= other.x() + other.width() || at[1] < other.y()
                        || at[1] >= other.y() + other.height(), "the button is not covered by the window in front");
            }
        }
        ctx.clickDesktop(at);
    }

    private static ClientTestContext atTheDesktop(final ClientTestContext ctx, final ResourceLocation os,
                                                  final int scale) {
        return ctx.thenBuild(0, world -> {
                    final CraftingComputerBlockEntity computer = world.placeRunningCraftingComputer(COMPUTER);
                    computer.installOs(os);
                    computer.console().settings().setGuiScale(scale);
                    world.placeMonitor(MONITOR, Direction.EAST);
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).launcherLabels().isEmpty(),
                        SCREEN_WAIT, "the desktop to list its programs");
    }

    /**
     * The windows left open when the desktop closes stay with the machine: the server keeps them, and the desktop
     * opened again on the same monitor brings them back.
     */
    @ClientTest(timeoutTicks = 2400)
    public static void desktop_windowsLeftOpenComeBackWhenItOpensAgain(final ClientTestContext ctx) {
        atTheDesktop(ctx, FRAMES_XP, 0)
                .then(SETTLE, () -> DesktopScreen.requestOpenFiles(""))
                .thenWaitUntil(() -> explorers(ctx).size() == 1, SCREEN_WAIT, "the Explorer to open")
                .then(SETTLE, () -> ctx.mc().setScreen(null))
                .thenServer(SETTLE * 2, level -> {
                    final CraftingComputerBlockEntity computer = TestWorldBuilder.at(level, ctx.origin())
                            .blockEntity(COMPUTER, CraftingComputerBlockEntity.class);
                    if (computer.openWindows().isEmpty()) {
                        throw new ClientTestFailure("the machine keeps the window its desktop left open");
                    }
                })
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> explorers(ctx).size() == 1, SCREEN_WAIT,
                        "the Explorer left open to come back with the desktop");
    }

    /** The right button on the wallpaper opens the menu; New opens beside it; Folder makes one. */
    @ClientTest(timeoutTicks = 2400)
    public static void desktop_rightButtonOffersNewAndMakesAFolder(final ClientTestContext ctx) {
        atTheDesktop(ctx, FRAMES_11, 0)
                .then(SETTLE, () -> ctx.rightClickDesktop(WALLPAPER))
                .thenWaitUntil(() -> ctx.screen(DesktopScreen.class).deskMenuOpen(), SCREEN_WAIT, "the desktop menu to open")
                .thenAssert(0, () -> ctx.screen(DesktopScreen.class).deskMenuLabels().containsAll(
                        java.util.List.of("New", "Refresh", "Display settings", "Personalize", "Properties")),
                        "the wallpaper's menu offers what a desktop offers")
                .thenScreenshot(2, "desk-menu")
                .then(SETTLE, () -> {
                    final DesktopScreen desktop = ctx.screen(DesktopScreen.class);
                    ctx.clickDesktop(desktop.deskMenuItemCenter(desktop.deskMenuLabels().indexOf("New")));
                })
                .thenWaitUntil(() -> ctx.screen(DesktopScreen.class).deskSubmenuItemCenter(0) != null,
                        SCREEN_WAIT, "the New menu to open beside it")
                .thenScreenshot(2, "desk-menu-new")
                .then(SETTLE, () -> ctx.clickDesktop(ctx.screen(DesktopScreen.class).deskSubmenuItemCenter(0)))
                .thenWaitUntil(() -> ctx.screen(DesktopScreen.class).desktopItemNames().contains("New Folder"),
                        SCREEN_WAIT, "a folder to appear on the desktop")
                .thenAssert(0, () -> !ctx.screen(DesktopScreen.class).deskMenuOpen(), "the menu closed on the choice")
                .thenScreenshot(2, "desk-new-folder");
    }

    /**
     * The address bar is a text field once it is clicked into: the whole path is selected, so Ctrl+C
     * copies it; Shift with the arrows selects part of it, and Ctrl+C copies that. And the folder's own
     * menu opens the terminal with its prompt in the folder.
     */
    @ClientTest(timeoutTicks = 2400)
    public static void explorer_selectsTheAddressAndOpensTheTerminalHere(final ClientTestContext ctx) {
        atTheDesktop(ctx, FRAMES_XP, 0)
                // A folder that is really on the disk: the prompt refuses to enter one that is not.
                .thenServer(0, level -> dev.jstech.computers.os.fs.DiskFilesystem.write(
                        dev.jstech.tests.testkit.computers.TestWorldBuilder.at(level, ctx.origin())
                                .blockEntity(COMPUTER, CraftingComputerBlockEntity.class).systemDisk(),
                        "progs/note.txt", dev.jstech.computers.os.fs.FileType.TXT, "a note", Long.MAX_VALUE,
                        dev.jstech.computers.os.FilesystemKind.HIERARCHICAL))
                .then(SETTLE, () -> DesktopScreen.requestOpenFiles("progs"))
                .thenWaitUntil(() -> files(ctx) != null && "progs".equals(files(ctx).currentDir()), SCREEN_WAIT,
                        "the explorer to open on the folder")
                .then(SETTLE, () -> ctx.clickDesktop(files(ctx).addressEditPoint()))
                .thenWaitUntil(() -> files(ctx).editingAddress(), SCREEN_WAIT, "the address bar to turn into text")
                .thenScreenshot(2, "address-selected")
                /*
                 * The clipboard is the computer's, shared by every game window: with the suite split across windows
                 * running side by side, another test's cut can land between a copy and its read, and a copy only
                 * shows there a tick after it is made. So Ctrl+C is pressed again until the clipboard holds what
                 * the selection copies.
                 */
                .thenWaitUntil(() -> copied(ctx, "C:\\progs\\"), SCREEN_WAIT,
                        "the whole address is selected on the way in, so Ctrl+C copies it")
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_END))
                .then(1, () -> {
                    for (int i = 0; i < 6; i++) {
                        ctx.key(GLFW.GLFW_KEY_LEFT, GLFW.GLFW_MOD_SHIFT);
                    }
                })
                .thenWaitUntil(() -> copied(ctx, "progs\\"), SCREEN_WAIT,
                        "Shift with the arrows selects part of the address, and Ctrl+C copies that")
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .thenWaitUntil(() -> !files(ctx).editingAddress(), SCREEN_WAIT, "Escape to leave the address as it was")
                .then(SETTLE, () -> files(ctx).openBackgroundMenu())
                .thenWaitUntil(() -> files(ctx).contextOpen(), SCREEN_WAIT, "the folder's menu to open")
                .thenAssert(0, () -> files(ctx).contextLabels().contains("Open in Command Prompt"),
                        "the menu offers the terminal")
                .thenScreenshot(2, "folder-menu")
                .then(SETTLE, () -> ctx.clickDesktop(files(ctx).contextPoint("Open in Command Prompt")))
                .thenWaitUntil(() -> terminal(ctx) != null && terminal(ctx).prompt().startsWith("C:\\progs"),
                        SCREEN_WAIT * 2, "the terminal to come up with its prompt in the folder")
                .thenScreenshot(2, "terminal-here");
    }

    /** Whether the clipboard holds {@code expected}; when it does not, Ctrl+C is pressed again for the next look. */
    private static boolean copied(final ClientTestContext ctx, final String expected) {
        if (expected.equals(Minecraft.getInstance().keyboardHandler.getClipboard())) {
            return true;
        }
        ctx.key(GLFW.GLFW_KEY_C, GLFW.GLFW_MOD_CONTROL);
        return false;
    }

    private static ShellApp terminal(final ClientTestContext ctx) {
        return DesktopSteps.app(ctx, "Command Prompt", ShellApp.class);
    }

    /** A click past the last crumb turns the address into text; a path typed there is where the explorer goes. */
    @ClientTest(timeoutTicks = 2400)
    public static void explorer_addressBarIsTypedOver(final ClientTestContext ctx) {
        atTheDesktop(ctx, FRAMES_XP, 0)
                .then(SETTLE, () -> DesktopScreen.requestOpenFiles(""))
                .thenWaitUntil(() -> files(ctx) != null, SCREEN_WAIT, "the explorer to open")
                .then(SETTLE, () -> ctx.clickDesktop(files(ctx).addressEditPoint()))
                .thenWaitUntil(() -> files(ctx).editingAddress(), SCREEN_WAIT, "the address bar to turn into text")
                .thenScreenshot(2, "address-editing")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_A, GLFW.GLFW_MOD_CONTROL))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_X, GLFW.GLFW_MOD_CONTROL))
                .then(1, () -> ctx.type("C:\\progs\\"))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> files(ctx) != null && files(ctx).currentDir().equals("progs") && !files(ctx).editingAddress(),
                        SCREEN_WAIT, "the explorer to go where the typed path says")
                .thenScreenshot(2, "address-typed");
    }

    /**
     * A desktop drawn at half puts the same things closer together, and a click lands where they are
     * drawn; a machine told nothing is at three quarters, which is what every other test runs at.
     */
    @ClientTest(timeoutTicks = 2400)
    public static void desktop_drawsSmallerAtTheScaleSetForIt(final ClientTestContext ctx) {
        atTheDesktop(ctx, FRAMES_11, 50)
                .thenAssert(0, () -> Math.abs(ctx.screen(DesktopScreen.class).desktopScale() - 0.5) < 0.001,
                        "the desktop reads its scale from the machine")
                .thenScreenshot(2, "desktop-50")
                .then(SETTLE, () -> DesktopScreen.requestOpenFiles(""))
                .thenWaitUntil(() -> files(ctx) != null, SCREEN_WAIT, "the explorer to open on the scaled desktop")
                .then(SETTLE, () -> ctx.clickDesktop(files(ctx).addressEditPoint()))
                .thenWaitUntil(() -> files(ctx).editingAddress(), SCREEN_WAIT, "a click to land where the address bar is drawn")
                .thenScreenshot(2, "desktop-50-explorer");
    }

    /**
     * The headings' edges can be dragged: the Type column pulled to the left grows wider. Frames XP opens a folder in
     * Tiles, which has no headings, so the folder is put in Details first.
     */
    @ClientTest(timeoutTicks = 2400)
    public static void explorer_columnsAreResizedByDraggingTheirEdges(final ClientTestContext ctx) {
        final int[] before = new int[1];
        atTheDesktop(ctx, FRAMES_XP, 0)
                .then(SETTLE, () -> DesktopScreen.requestOpenFiles(""))
                .thenWaitUntil(() -> files(ctx) != null, SCREEN_WAIT, "the explorer to open")
                .then(SETTLE, () -> files(ctx).showDetails())
                .then(SETTLE, () -> {
                    before[0] = files(ctx).typeColumnWidth();
                    final int[] edge = files(ctx).columnEdgePoint(1);
                    ctx.dragDesktop(edge, new int[] {edge[0] - 30, edge[1]});
                })
                .thenWaitUntil(() -> files(ctx).typeColumnWidth() >= before[0] + 20, SCREEN_WAIT,
                        "the Type column to grow by what its edge was dragged")
                .thenScreenshot(2, "columns-dragged");
    }

    /**
     * A title-bar button answers the first click on a window behind another, as on a real desktop: the window comes to
     * the front and the button does what it does, without a click first to bring the window forward.
     */
    @ClientTest(timeoutTicks = 2400)
    public static void windowButtons_answerTheFirstClickOnAWindowBehind(final ClientTestContext ctx) {
        // The windows themselves, since bringing one forward changes their order.
        final DesktopWindow[] first = new DesktopWindow[1];
        final DesktopWindow[] second = new DesktopWindow[1];
        atTheDesktop(ctx, FRAMES_XP, 0)
                .then(SETTLE, () -> DesktopScreen.requestOpenFiles(""))
                .thenWaitUntil(() -> explorers(ctx).size() == 1, SCREEN_WAIT, "the first explorer to open")
                .then(SETTLE, () -> DesktopScreen.requestOpenFiles(""))
                .thenWaitUntil(() -> explorers(ctx).size() == 2, SCREEN_WAIT, "the second explorer to open")
                .then(SETTLE, () -> {
                    first[0] = explorers(ctx).getFirst();
                    second[0] = explorers(ctx).getLast();
                    clickButtonBehind(ctx, first[0], DesktopWindow.BUTTON_MAXIMIZE);
                })
                .thenAssert(2, () -> first[0].maximized() && explorers(ctx).getLast() == first[0],
                        "a click on the maximize button of the window behind brings it forward and maximizes it")
                .thenScreenshot(0, "behind-maximized")
                .then(SETTLE, () -> ctx.clickDesktop(first[0].buttonCentre(DesktopWindow.BUTTON_MAXIMIZE)))
                .thenAssert(2, () -> !first[0].maximized(), "and a second one gives it back its size")
                .then(SETTLE, () -> clickButtonBehind(ctx, second[0], DesktopWindow.BUTTON_CLOSE))
                .thenAssert(2, () -> explorers(ctx).size() == 1 && explorers(ctx).getFirst() == first[0],
                        "a click on the close button of the window now behind closes it")
                .then(SETTLE, () -> DesktopScreen.requestOpenFiles(""))
                .thenWaitUntil(() -> explorers(ctx).size() == 2, SCREEN_WAIT, "another explorer to open in front")
                .then(SETTLE, () -> clickButtonBehind(ctx, first[0], DesktopWindow.BUTTON_MINIMIZE))
                .thenAssert(2, () -> first[0].minimized(),
                        "and one on the minimize button of the window behind puts it away");
    }

    /** The scale a machine starts at, before anybody opens Settings. */
    @ClientTest(timeoutTicks = 2400)
    public static void desktop_startsAtThreeQuarters(final ClientTestContext ctx) {
        atTheDesktop(ctx, FRAMES_XP, 0)
                .thenAssert(0, () -> Math.abs(ctx.screen(DesktopScreen.class).desktopScale() - 0.75) < 0.001,
                        "a machine told nothing draws its desktop at three quarters")
                .thenScreenshot(2, "desktop-default");
    }
}
