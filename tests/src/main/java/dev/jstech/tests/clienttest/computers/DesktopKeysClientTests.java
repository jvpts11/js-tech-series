/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.client.CommandPromptScreen;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.FilesApp;
import dev.jstech.computers.client.os.IDesktopApp;
import dev.jstech.computers.client.os.ITaskManager;
import dev.jstech.computers.client.os.MediaPlayerApp;
import dev.jstech.computers.client.os.PaintApp;
import dev.jstech.computers.client.os.ShellApp;
import dev.jstech.computers.client.os.StellarOfficeApp;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.KeptFields;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.PixImage;
import dev.jstech.computers.os.fs.SystemLayout;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * What the keyboard alone does on a desktop: the windows gone over, tiled, put away and closed with Control and Alt
 * held, and the keys of the file explorer, the terminal, Paint, the Task Manager and StellarOffice.
 */
public final class DesktopKeysClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 160;
    private static final int BOOT_WAIT = 1_200;
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 2);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 2);
    private static final String CALCULATOR = "Calculator";
    private static final String FILES = "File Explorer";
    private static final String NEW_FOLDER = "New Folder";
    private static final String TASKS = "jsc:task_manager";
    private static final String PROMPT = "Command Prompt";
    private static final String PAINT = "jsc:paint";
    private static final String OFFICE = "jsc:stellaroffice";
    private static final String PLAYER = "jsc:media_player";
    /* Two folders of pictures for the player, the next after the first by name, so long that a tenth is one picture. */
    private static final String RUN = SystemLayout.PICTURES_DIR + "/run";
    private static final String WALK = SystemLayout.PICTURES_DIR + "/walk";
    private static final int FRAMES = 11;
    private static final int CONTROL = GLFW.GLFW_MOD_CONTROL;
    private static final int BOTH = GLFW.GLFW_MOD_CONTROL | GLFW.GLFW_MOD_ALT;
    private static final int RED = 9;

    private DesktopKeysClientTests() {
    }

    @ClientTest(timeoutTicks = 3600)
    public static void windows_areGoneOverTiledPutAwayAndClosed(final ClientTestContext ctx) {
        final int[] half = new int[1];
        atFrames(ctx);
        opened(ctx, CALCULATOR);
        opened(ctx, FILES);
        opened(ctx, TASKS)
                // The switcher goes to the one used before, and on while the keys stay held.
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_PAGE_DOWN, BOTH))
                .thenAssert(1, () -> front(ctx, FILES), "the first press brings up the window used before this one")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_PAGE_DOWN, BOTH))
                .thenAssert(1, () -> front(ctx, CALCULATOR), "the second press, the keys held, brings up the third")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_PAGE_UP, BOTH))
                .thenAssert(1, () -> front(ctx, FILES), "Page Up goes the other way")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_PAGE_DOWN, BOTH))
                .then(0, () -> letGo(ctx))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_TAB, BOTH))
                .thenAssert(1, () -> front(ctx, TASKS), "let go and pressed again, it goes to the one used before")
                .then(0, () -> letGo(ctx))
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_LEFT, BOTH))
                .thenWaitUntil(() -> window(ctx, TASKS).x() == 0 && window(ctx, TASKS).y() == 0, SCREEN_WAIT,
                        "the left arrow to fill the left half")
                .then(0, () -> half[0] = window(ctx, TASKS).width())
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_RIGHT, BOTH))
                .thenWaitUntil(() -> window(ctx, TASKS).x() == half[0] && window(ctx, TASKS).width() == half[0],
                        SCREEN_WAIT, "the right arrow to fill the other half", () -> "the left one was " + half[0]
                                + " wide, and it is at " + window(ctx, TASKS).x() + ", " + window(ctx, TASKS).width())
                .thenScreenshot(SETTLE, "right-half")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_UP, BOTH))
                .thenAssert(1, () -> window(ctx, TASKS).maximized(), "the up arrow fills the screen")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_DOWN, BOTH))
                .thenAssert(1, () -> !window(ctx, TASKS).maximized() && !window(ctx, TASKS).minimized(),
                        "the down arrow gives a full window its size back")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_DOWN, BOTH))
                .thenAssert(1, () -> window(ctx, TASKS).minimized(), "and then puts it away")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_D, BOTH))
                .thenAssert(1, () -> window(ctx, FILES).minimized() && window(ctx, CALCULATOR).minimized(),
                        "D shows the desktop")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_D, BOTH))
                .thenAssert(1, () -> !window(ctx, FILES).minimized() && !window(ctx, CALCULATOR).minimized()
                        && window(ctx, TASKS).minimized(), "and again brings back what it put away, and only that")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_SPACE, BOTH))
                .thenAssert(1, () -> desktop(ctx).isStartOpen(), "Space opens Start")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_SPACE, BOTH))
                .thenAssert(1, () -> !desktop(ctx).isStartOpen(), "and closes it")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_F4, BOTH))
                .thenWaitUntil(() -> window(ctx, CALCULATOR) == null || window(ctx, FILES) == null, SCREEN_WAIT,
                        "F4 to close the window in front");
    }

    @ClientTest(timeoutTicks = 3600)
    public static void explorer_makesAFolderFindsItAndGoesToAPath(final ClientTestContext ctx) {
        atFrames(ctx);
        opened(ctx, FILES)
                .then(SETTLE * 5, () -> ctx.key(GLFW.GLFW_KEY_L, CONTROL))
                .then(1, () -> ctx.type("C:\\"))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> !files(ctx).names().isEmpty(), SCREEN_WAIT, "the drive's files",
                        () -> "it is on " + files(ctx).currentDir() + " of " + files(ctx).volumeNames())
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_N, CONTROL | GLFW.GLFW_MOD_SHIFT))
                .thenWaitUntil(() -> files(ctx).names().contains(NEW_FOLDER), SCREEN_WAIT,
                        "Control, Shift and N to make a folder", () -> "listed " + files(ctx).names())
                .then(SETTLE * 2, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_F, CONTROL))
                .then(1, () -> ctx.type("New Fol"))
                .thenWaitUntil(() -> files(ctx).names().equals(List.of(NEW_FOLDER)), SCREEN_WAIT,
                        "Control and F to look for what is typed", () -> "listed " + files(ctx).names())
                .thenScreenshot(SETTLE, "explorer-find")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_L, CONTROL))
                .thenAssert(1, () -> files(ctx).editingAddress(), "Control and L types over the address")
                .then(0, () -> ctx.type("C:\\" + NEW_FOLDER))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> files(ctx).currentDir().endsWith(NEW_FOLDER), SCREEN_WAIT,
                        "the folder typed to open", () -> "it is on " + files(ctx).currentDir())
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_N, CONTROL))
                .thenWaitUntil(() -> desktop(ctx).windowsFor(FILES).size() == 2, SCREEN_WAIT,
                        "Control and N to open another window");
    }

    @ClientTest(timeoutTicks = 3600)
    public static void terminal_isPagedAndClearedByItsKeys(final ClientTestContext ctx) {
        atFrames(ctx);
        opened(ctx, PROMPT)
                .then(SETTLE * 5, () -> ctx.type("help"))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> shell(ctx).scrollbackText().lines().count() > 40, SCREEN_WAIT, "the help")
                .thenScreenshot(SETTLE, "terminal-foot")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_PAGE_UP))
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_PAGE_UP))
                .thenScreenshot(SETTLE, "terminal-two-pages-up")
                .then(0, () -> ctx.type("di"))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_L, CONTROL))
                .thenWaitUntil(() -> shell(ctx).scrollbackText().isBlank(), SCREEN_WAIT, "Control and L to clear it",
                        () -> shell(ctx).scrollbackText())
                .thenAssert(SETTLE, () -> shell(ctx).typed().equals("di")
                        && shell(ctx).promptShown().startsWith("C:\\"), "what was being typed stays after the prompt")
                .thenScreenshot(SETTLE, "terminal-cleared");
    }

    @ClientTest(timeoutTicks = 3600)
    public static void console_isPagedAndClearedByTheSameKeys(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
            world.placeRunningPersonalComputer(COMPUTER, jsc("ubuntu"));
            world.placeMonitor(MONITOR, Direction.EAST);
        });
        ctx.thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(CommandPromptScreen.class, BOOT_WAIT)
                .then(SETTLE * 5, () -> ctx.type("help"))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> console(ctx).scrollbackText().size() > 40, SCREEN_WAIT, "the help")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_PAGE_UP))
                .thenScreenshot(SETTLE, "console-page-up")
                .then(0, () -> ctx.type("ls"))
                .then(1, () -> ctx.key(GLFW.GLFW_KEY_L, CONTROL))
                .thenWaitUntil(() -> String.join("", console(ctx).scrollbackText()).isBlank(), SCREEN_WAIT,
                        "Control and L to clear it", () -> String.join("\n", console(ctx).scrollbackText()))
                .thenAssert(SETTLE, () -> console(ctx).typed().equals("ls") && !console(ctx).promptShown().isBlank(),
                        "what was being typed stays after the prompt")
                .thenScreenshot(SETTLE, "console-cleared");
    }

    @ClientTest(timeoutTicks = 3600)
    public static void paint_takesThePictureAwayAndBringsItBack(final ClientTestContext ctx) {
        atFrames(ctx);
        opened(ctx, PAINT)
                .then(SETTLE, () -> paint(ctx).image().fillAll(RED))
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_A, CONTROL))
                .thenScreenshot(SETTLE, "paint-chosen")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_X, CONTROL))
                .thenAssert(1, () -> PixImage.isTransparent(paint(ctx).image().get(3, 3)), "Control and X empties it")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_Z, CONTROL))
                .thenAssert(1, () -> paint(ctx).image().get(3, 3) == RED, "Control and Z brings it back")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_Y, CONTROL))
                .thenAssert(1, () -> PixImage.isTransparent(paint(ctx).image().get(3, 3)), "Control and Y empties it")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_V, CONTROL))
                .thenWaitUntil(() -> PixImage.colourOf(paint(ctx).image().get(3, 3)) == PixImage.colourOf(RED),
                        SCREEN_WAIT, "Control and V to paste what was cut")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_N, CONTROL))
                .thenAssert(1, () -> PixImage.isTransparent(paint(ctx).image().get(3, 3)),
                        "Control and N starts a new picture");
    }

    @ClientTest(timeoutTicks = 3600)
    public static void mediaPlayer_playsStepsAndGoesOnToTheNext(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
            final PersonalComputerBlockEntity pc = world.placeRunningPersonalComputer(COMPUTER, jsc("frames_10"));
            for (final String folder : List.of(RUN, WALK)) {
                for (int i = 0; i < FRAMES; i++) {
                    final PixImage picture = new PixImage(16, 12);
                    picture.set(i, i, RED);
                    DiskFilesystem.write(pc.systemDisk(), folder + "/frame" + (10 + i) + ".pix", FileType.PIX,
                            picture.encode(), Long.MAX_VALUE, FilesystemKind.HIERARCHICAL);
                }
            }
            world.placeMonitor(MONITOR, Direction.EAST);
        });
        atMonitor(ctx);
        opened(ctx, PLAYER)
                .then(SETTLE, () -> player(ctx).openFile(RUN + "/frame10.pix"))
                .thenWaitUntil(() -> playing(ctx).get("plays").equals(RUN), SCREEN_WAIT, "the pictures to be shown",
                        () -> player(ctx).saveState())
                .thenAssert(0, () -> !playing(ctx).on("running"), "a picture opened by itself stands still")
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_RIGHT))
                .thenAssert(0, () -> playing(ctx).number("frame", -1) == 1, "the right arrow goes on by a tenth")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_LEFT))
                .thenAssert(0, () -> playing(ctx).number("frame", -1) == 0, "the left arrow goes back")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_SPACE))
                .thenAssert(0, () -> playing(ctx).on("running"), "Space plays")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_SPACE))
                .thenAssert(0, () -> !playing(ctx).on("running"), "and Space pauses")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_RIGHT, CONTROL))
                .thenAssert(0, () -> playing(ctx).get("plays").equals(WALK), "with Control it goes to the next folder")
                .thenScreenshot(SETTLE * 5, "player-next");
    }

    @ClientTest(timeoutTicks = 3600)
    public static void taskManager_endsWhatIsPickedWithDelete(final ClientTestContext ctx) {
        atFrames(ctx);
        opened(ctx, CALCULATOR);
        opened(ctx, TASKS)
                .thenWaitUntil(() -> tasks(ctx).rowPoint(CALCULATOR) != null, SCREEN_WAIT,
                        "the Calculator to be listed", () -> "listed " + tasks(ctx).rowLabels())
                .then(SETTLE, () -> ctx.clickDesktop(tasks(ctx).rowPoint(CALCULATOR)))
                .then(SETTLE, () -> ctx.key(GLFW.GLFW_KEY_DELETE))
                .thenWaitUntil(() -> window(ctx, CALCULATOR) == null, SCREEN_WAIT, "Delete to end it");
    }

    @ClientTest(timeoutTicks = 3600)
    public static void stellarOffice_takesBackFindsAndChoosesAll(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
            final PersonalComputerBlockEntity pc = world.placeRunningPersonalComputer(COMPUTER, jsc("solarix_11"));
            pc.console().install("jsc:gnome");
            pc.console().install(OFFICE);
            world.placeMonitor(MONITOR, Direction.EAST);
        });
        atMonitor(ctx);
        opened(ctx, OFFICE)
                .then(SETTLE, () -> ctx.type("Iron plates go to the press"))
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .then(0, () -> ctx.type("Iron gears"))
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_Z, CONTROL))
                .thenAssert(0, () -> document(ctx).endsWith("Iron "), "Control and Z takes the last word back")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_Y, CONTROL))
                .thenAssert(0, () -> document(ctx).endsWith("Iron gears"), "Control and Y puts it back")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_F, CONTROL))
                .then(0, () -> ctx.type("plates"))
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenAssert(0, () -> kept(ctx).number("row", -1) == 0 && kept(ctx).number("column", -1) == 11,
                        "Control and F finds the words and puts the caret after them")
                .thenScreenshot(SETTLE, "office-find")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_A, CONTROL))
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_B, CONTROL))
                .thenScreenshot(SETTLE, "office-all")
                .then(0, () -> ctx.key(GLFW.GLFW_KEY_C, CONTROL))
                .thenAssert(0, () -> Minecraft.getInstance().keyboardHandler.getClipboard()
                        .equals("Iron plates go to the press\nIron gears"), "Control and C copies the whole document")
                .then(0, () -> ctx.type("Coal"))
                .thenAssert(0, () -> document(ctx).endsWith("Coal") && !document(ctx).contains("Iron"),
                        "what is typed takes the place of what is chosen");
    }

    private static void atFrames(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
            final PersonalComputerBlockEntity pc = world.placeRunningPersonalComputer(COMPUTER, jsc("frames_10"));
            pc.console().install(PAINT);
            world.placeMonitor(MONITOR, Direction.EAST);
        });
        atMonitor(ctx);
    }

    private static void atMonitor(final ClientTestContext ctx) {
        ctx.thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> !desktop(ctx).launcherLabels().isEmpty(), SCREEN_WAIT,
                        "the desktop to list its programs");
    }

    private static ClientTestContext opened(final ClientTestContext ctx, final String program) {
        return ctx.then(SETTLE, () -> DesktopScreen.requestOpen(program))
                .thenWaitUntil(() -> window(ctx, program) != null, SCREEN_WAIT, program + " to open");
    }

    /* Control and Alt let go, which ends going over the windows. */
    private static void letGo(final ClientTestContext ctx) {
        desktop(ctx).keyReleased(GLFW.GLFW_KEY_LEFT_ALT, 0, CONTROL);
        desktop(ctx).keyReleased(GLFW.GLFW_KEY_LEFT_CONTROL, 0, 0);
    }

    private static boolean front(final ClientTestContext ctx, final String program) {
        final DesktopWindow window = window(ctx, program);
        return window != null && desktop(ctx).isFront(window.app());
    }

    private static DesktopScreen desktop(final ClientTestContext ctx) {
        return ctx.screen(DesktopScreen.class);
    }

    @Nullable
    private static DesktopWindow window(final ClientTestContext ctx, final String program) {
        return desktop(ctx).windowFor(program);
    }

    private static <T> T app(final ClientTestContext ctx, final String program, final Class<T> type) {
        final DesktopWindow window = window(ctx, program);
        final IDesktopApp app = window == null ? null : window.app();
        ctx.assertTrue(type.isInstance(app), program + " is not open as " + type.getSimpleName());
        return type.cast(app);
    }

    private static FilesApp files(final ClientTestContext ctx) {
        return app(ctx, FILES, FilesApp.class);
    }

    private static ShellApp shell(final ClientTestContext ctx) {
        return app(ctx, PROMPT, ShellApp.class);
    }

    private static CommandPromptScreen<?> console(final ClientTestContext ctx) {
        return ctx.screen(CommandPromptScreen.class);
    }

    private static PaintApp paint(final ClientTestContext ctx) {
        return app(ctx, PAINT, PaintApp.class);
    }

    private static MediaPlayerApp player(final ClientTestContext ctx) {
        return app(ctx, PLAYER, MediaPlayerApp.class);
    }

    private static KeptFields playing(final ClientTestContext ctx) {
        return KeptFields.read(player(ctx).saveState());
    }

    private static ITaskManager tasks(final ClientTestContext ctx) {
        return app(ctx, TASKS, ITaskManager.class);
    }

    private static KeptFields kept(final ClientTestContext ctx) {
        return KeptFields.read(app(ctx, OFFICE, StellarOfficeApp.class).saveState());
    }

    private static String document(final ClientTestContext ctx) {
        return kept(ctx).get("document");
    }

    private static ResourceLocation jsc(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }
}
