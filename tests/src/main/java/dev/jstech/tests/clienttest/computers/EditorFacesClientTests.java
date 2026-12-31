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
import dev.jstech.computers.QuinceItems;
import dev.jstech.computers.blockentity.ComputerHardwareLayout;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.EditorApp;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.clienttest.computers.DesktopShots.Shot;
import dev.jstech.tests.testkit.computers.EraParts;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The text editor of every system (computers/docs/design/interface.md), each with its own face, shot for the
 * side-by-side with their mocks; then two of them used: what Notepad finds and puts in its place, and how TextPad's
 * letters are written, which a file keeps.
 */
public final class EditorFacesClientTests {

    private static final int SETTLE = 4;
    private static final int WAIT = 200;
    private static final int BOOT_WAIT = 1_600;
    private static final String EDITOR = "jsc:editor";
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos SCREEN = new BlockPos(6, 2, 2);
    private static final BlockPos AT_SCREEN = new BlockPos(8, 2, 2);
    private static final BlockPos QUINCE = new BlockPos(2, 2, 3);
    private static final BlockPos AT_QUINCE = new BlockPos(2, 2, 6);
    /* A point every Quince all-in-one has glass at, in sixty-fourths of its front. */
    private static final double ON_THE_GLASS_X = 32.0;
    private static final double ON_THE_GLASS_Y = 24.0;

    private EditorFacesClientTests() {
    }

    /** Notepad from Frames 95 to 12. */
    @ClientTest(timeoutTicks = 2_400)
    public static void frames_eachNotepadLooksAsItDidInItsYear(final ClientTestContext ctx) {
        DesktopShots.shoot(ctx, List.of(
                new Shot("95", of("frames_95", "legacy", window("plan,find", 60, 24, 372, 256))),
                new Shot("95-menu", of("frames_95", "legacy", window("plan,menu.1", 60, 24, 372, 256))),
                new Shot("xp", of("frames_xp", "transition", window("plan,menu.2", 54, 22, 390, 262))),
                new Shot("xp-replace", of("frames_xp", "transition", window("plan,replace", 54, 22, 390, 262))),
                new Shot("7", of("frames_7", "standard", window("plan", 54, 22, 390, 262))),
                new Shot("10", of("frames_10", "standard", window("plan,menu.1", 54, 22, 390, 262))),
                new Shot("11", of("frames_11", "advanced", window("plan,find", 44, 18, 424, 280))),
                new Shot("11-replace", of("frames_11", "advanced", window("plan,replace", 44, 18, 424, 280))),
                new Shot("12", of("frames_12", "exa", window("plan,menu.2", 44, 18, 424, 280)))));
    }

    /** GNOME's editor, Kate, Xed and CDE's, and the plain one of the desktops with none of their own. */
    @ClientTest(timeoutTicks = 2_400)
    public static void unix_eachDesktopHasItsOwnEditor(final ClientTestContext ctx) {
        DesktopShots.shoot(ctx, List.of(
                new Shot("gnome", of("fedora", "gnome", "advanced", window("plan,find", 56, 24, 400, 292))),
                new Shot("gnome-replace", of("fedora", "gnome", "exa", window("plan,replace", 56, 24, 400, 292))),
                new Shot("kde", of("fedora", "kde_plasma", "standard", window("plan,find", 22, 6, 468, 304))),
                new Shot("kde-replace", of("fedora", "kde_plasma", "exa", window("plan,replace", 22, 6, 468, 304))),
                new Shot("cinnamon", of("linux_mint", "cinnamon", "standard", window("plan", 60, 10, 392, 300))),
                new Shot("cinnamon-find", of("linux_mint", "cinnamon", "exa", window("plan,find", 60, 10, 392, 300))),
                new Shot("gnome-legacy", of("debian", "gnome", "legacy", window("plan", 60, 10, 392, 290))),
                new Shot("cde", of("solarix_9", "cde", "transition", window("plan,find", 50, 14, 360, 262))),
                new Shot("openwindows", of("solarix_2", "openwindows", "legacy", window("plan", 50, 14, 360, 262))),
                new Shot("ctwm", of("netbsd", "ctwm", "transition", window("plan", 50, 14, 360, 262))),
                new Shot("droidix", of("droidix", "exa", window("plan", 60, 24, 360, 270))),
                new Shot("chromo", of("chromo_os", "standard", window("plan,find", 60, 24, 360, 260)))));
    }

    /** SimpleText and TextPad, whose menus stand at the top of the screen and whose letters have styles. */
    @ClientTest(timeoutTicks = 2_400)
    public static void quince_lettersHaveStylesAndMenusStandAtTheTop(final ClientTestContext ctx) {
        DesktopShots.shoot(ctx, List.of(
                new Shot("os9", of("quince_os_9", "legacy", window("rich", 22, 24, 330, 200))),
                new Shot("os9-find", of("quince_os_9", "legacy", window("rich,replace", 22, 24, 330, 200))),
                new Shot("osx", of("quince_os_x", "transition", window("rich", 20, 20, 344, 200))),
                new Shot("osx-find", of("quince_os_x", "transition", window("rich,find", 20, 20, 344, 200))),
                new Shot("quinceos", of("quinceos", "advanced", window("rich", 20, 20, 344, 200)))));
    }

    /** Words found and put in the place of others, a second page beside the first, and one closed without losing it. */
    @ClientTest(timeoutTicks = 4_000)
    public static void notepad_putsOtherWordsInAndKeepsAPageForEachTab(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    world.placeRunningPersonalComputer(COMPUTER, jsc("frames_11"));
                    world.placeMonitor(SCREEN, Direction.WEST);
                })
                .thenTeleport(SETTLE, AT_SCREEN, Direction.WEST)
                .thenRightClick(SETTLE, SCREEN)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT);
        opened(ctx)
                .then(SETTLE, () -> ctx.type("more rails and rails"))
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_H, GLFW.GLFW_MOD_CONTROL))
                .then(SETTLE, () -> ctx.type("rails"))
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_TAB))
                .then(SETTLE, () -> ctx.type("lamps"))
                .thenScreenshot(SETTLE, "replacing")
                .then(0, () -> press(ctx, "find.replace_all"))
                .thenWaitUntil(() -> "more lamps and lamps".equals(editor(ctx).text()), WAIT, "both to be replaced")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_Z, GLFW.GLFW_MOD_CONTROL))
                .thenWaitUntil(() -> "more rails and rails".equals(editor(ctx).text()), WAIT,
                        "one undo to take the whole of it back")
                .then(SETTLE, () -> press(ctx, "page.new"))
                .then(SETTLE, () -> ctx.type("second page"))
                .thenWaitUntil(() -> editor(ctx).pageNames().size() == 2 && "second page".equals(editor(ctx).text()),
                        WAIT, "a second page beside the first")
                .thenScreenshot(SETTLE, "two-pages")
                .then(0, () -> press(ctx, "page.0"))
                .thenWaitUntil(() -> "more rails and rails".equals(editor(ctx).text()), WAIT, "the first page back");
    }

    /** Bold letters written, saved under a .rtf name, and still bold when the file is opened again. */
    @ClientTest(timeoutTicks = 4_000)
    public static void textPad_keepsHowTheLettersAreWritten(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    world.setBlock(QUINCE, ComputingModule.QRUSSET_WHITE.get().defaultBlockState()
                            .setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH));
                    final PersonalComputerBlockEntity machine = world.blockEntity(QUINCE,
                            PersonalComputerBlockEntity.class);
                    parts(machine, QuinceItems.BOARD_QRUSSET_WHITE.get());
                    machine.installOs(jsc("quince_os_x"));
                    machine.togglePower();
                })
                .thenTeleport(SETTLE, AT_QUINCE, Direction.NORTH)
                .thenRightClickFront(SETTLE, QUINCE, ON_THE_GLASS_X, ON_THE_GLASS_Y)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT);
        final String[] saved = new String[1];
        opened(ctx)
                .then(SETTLE, () -> press(ctx, "bold"))
                .then(SETTLE, () -> ctx.type("Heavy"))
                .then(SETTLE, () -> press(ctx, "bold"))
                .then(SETTLE, () -> ctx.type(" light"))
                .thenWaitUntil(() -> "Heavy light".equals(editor(ctx).text()), WAIT, "both words to be written")
                .thenScreenshot(SETTLE, "styled")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_S, GLFW.GLFW_MOD_CONTROL))
                .thenWaitUntil(() -> editor(ctx).fileDialog().isOpen(), WAIT, "the file window to open")
                .thenAssert(SETTLE, () -> editor(ctx).fileDialog().typedName().endsWith(".rtf"),
                        "a page with styles is offered a name that keeps them")
                .thenScreenshot(SETTLE, "saving")
                .then(0, () -> ctx.clickDesktop(editor(ctx).fileDialog().primaryPoint()))
                .thenWaitUntil(() -> editor(ctx).openFile().endsWith(".rtf"), WAIT, "the page to have its file")
                .then(0, () -> saved[0] = editor(ctx).openFile())
                .thenWaitUntilServer(level -> onDisk(ctx, level, saved[0]).startsWith("{\\rtf"), WAIT,
                        "the file to say how the letters are written", level -> onDisk(ctx, level, saved[0]))
                .then(SETTLE, () -> ctx.clickDesktop(ctx.screen(DesktopScreen.class).windowFor(EDITOR)
                        .buttonCentre(DesktopWindow.BUTTON_CLOSE)))
                .thenWaitUntil(() -> editor(ctx) == null, WAIT, "the saved page's window to close unasked")
                .then(SETTLE, () -> DesktopScreen.requestOpenFile(saved[0]))
                .thenWaitUntil(() -> editor(ctx) != null && "Heavy light".equals(editor(ctx).text()), WAIT,
                        "the file to open with its words")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_END))
                .thenAssert(SETTLE, () -> !editor(ctx).boldNow(), "the last word is as light as it was")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_HOME))
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_RIGHT))
                .thenAssert(SETTLE, () -> editor(ctx).boldNow(), "the first word is as heavy as it was")
                .thenScreenshot(SETTLE, "opened-again");
    }

    private static ClientTestContext opened(final ClientTestContext ctx) {
        return ctx.thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).launcherLabels().isEmpty(), WAIT,
                        "the desktop to list its programs")
                .then(SETTLE, () -> DesktopScreen.requestOpen(EDITOR))
                .thenWaitUntil(() -> editor(ctx) != null, WAIT, "the editor to open");
    }

    /* The editor open on the player's screen, or null. */
    @Nullable
    private static EditorApp editor(final ClientTestContext ctx) {
        final DesktopScreen desktop = ctx.screen(DesktopScreen.class);
        final DesktopWindow window = desktop == null ? null : desktop.windowFor(EDITOR);
        return window != null && window.app() instanceof EditorApp app ? app : null;
    }

    private static void press(final ClientTestContext ctx, final String id) {
        final int[] at = editor(ctx).at(id);
        ctx.assertTrue(at != null && at[0] > 0, "the editor shows " + id);
        ctx.clickDesktop(at);
    }

    private static String onDisk(final ClientTestContext ctx, final ServerLevel level, final String path) {
        return DiskFilesystem.read(TestWorldBuilder.at(level, ctx.origin()).blockEntity(QUINCE,
                PersonalComputerBlockEntity.class).systemDisk(), path).orElse("");
    }

    private static void parts(final PersonalComputerBlockEntity machine, final Item board) {
        final ItemStackHandler hardware = machine.getHardware();
        final ComputerHardwareLayout map = machine.hardwareLayout();
        hardware.setStackInSlot(map.motherboardSlot(), new ItemStack(board));
        hardware.setStackInSlot(map.cpuSlot(0), new ItemStack(EraParts.cpuFor(board)));
        hardware.setStackInSlot(map.ramSlot(0), new ItemStack(EraParts.ramFor(board)));
        hardware.setStackInSlot(map.psuSlot(), new ItemStack(EraParts.psuFor(EraParts.board(board).era())));
        hardware.setStackInSlot(map.diskStart(), new ItemStack(EraParts.diskFor(EraParts.board(board).era())));
    }

    private static ResourceLocation jsc(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }

    private static String window(final String shown, final int x, final int y, final int w, final int h) {
        return "{program:\"" + EDITOR + "\",x:" + x + ",y:" + y + ",w:" + w + ",h:" + h + ",example:\"" + shown
                + "\"}";
    }

    /* The desktop of a system that comes with one, which goes by the system's own name. */
    private static String of(final String system, final String era, final String window) {
        return of(system, system, era, window);
    }

    private static String of(final String system, final String desktop, final String era, final String window) {
        return "{programs:[\"jsc:messenger\",\"jsc:network_manager\",\"jsc:paint\",\"jsc:postie\"],windows:["
                + window + "],system:\"jsc:" + system + "\",desktop:\"jsc:" + desktop + "\",era:\"" + era + "\"}";
    }
}
