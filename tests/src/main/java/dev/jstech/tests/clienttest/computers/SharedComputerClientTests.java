/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.client.monitor.MonitorPainter;
import dev.jstech.computers.client.os.ActiveDesktop;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.EditorApp;
import dev.jstech.computers.client.os.IDesktopApp;
import dev.jstech.computers.client.os.OffscreenDesktop;
import dev.jstech.computers.client.os.PostieApp;
import dev.jstech.computers.client.os.VirtualStudioCodeApp;
import dev.jstech.computers.monitor.IMonitorPicture;
import dev.jstech.computers.client.monitor.MonitorPictureCache;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.KeptFields;
import dev.jstech.computers.os.OpenPages;
import dev.jstech.computers.os.OpenWindow;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.PixImage;
import dev.jstech.computers.program.MinesweeperGame;
import dev.jstech.computers.program.SolitaireGame;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;

/**
 * A computer several players use one after the other: what one types in the editor is told to the machine as it is
 * typed, so whoever looks at the monitor reads it there and whoever sits down next finds the page as it was left, and
 * a player who was at it before sees what was written since rather than the page as they left it.
 */
public final class SharedComputerClientTests {

    private static final int SETTLE = 4;
    private static final int BOOT_WAIT = 1_200;
    private static final int WAIT = 400;
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    private static final BlockPos SCREEN = new BlockPos(6, 2, 2);
    private static final BlockPos AT_SCREEN = new BlockPos(8, 2, 2);
    private static final String EDITOR = "jsc:editor";
    private static final String TYPED = "Craft the case first";
    private static final String BY_ANOTHER = "Then put the board in";
    private static final String CODE = "jsc:virtual_studio_code";
    private static final String CODE_FILE = "Documents/half.sgs";
    private static final Map<String, Consumer<IDesktopApp>> PROGRAMS = work();

    private SharedComputerClientTests() {
    }

    @ClientTest(timeoutTicks = 4000)
    public static void editor_isReadOnTheMonitorAndFoundByWhoeverSitsDownNext(final ClientTestContext ctx) {
        final PersonalComputerBlockEntity[] pc = new PersonalComputerBlockEntity[1];
        ctx.thenBuild(0, world -> {
                    pc[0] = world.placeRunningPersonalComputer(COMPUTER);
                    world.placeMonitor(SCREEN, Direction.WEST);
                })
                .thenTeleport(SETTLE, AT_SCREEN, Direction.WEST)
                .thenWaitUntil(() -> MonitorPictureCache.of(ctx.abs(SCREEN)) instanceof IMonitorPicture.Desktop,
                        BOOT_WAIT, "the machine to come up");
        sitDown(ctx)
                .then(SETTLE, () -> DesktopScreen.requestOpen(EDITOR))
                .thenWaitUntil(() -> atTheMachine(ctx) != null, WAIT, "the editor to open")
                .then(SETTLE, () -> TYPED.chars().forEach(letter -> atTheMachine(ctx).charTyped((char) letter)))
                .thenWaitUntilServer(level -> written(pc[0]).equals(TYPED), WAIT,
                        "the machine to know what is typed, its editor still open",
                        level -> "it has \"" + written(pc[0]) + "\"")
                .then(0, () -> ctx.player().closeContainer())
                .thenAwaitNoScreen(WAIT)
                .thenWaitUntil(() -> onTheFace(ctx).equals(TYPED), WAIT, "the monitor to show the page")
                .thenServer(SETTLE, level -> pc[0].setOpenWindows(rewritten(pc[0].openWindows())))
                .thenWaitUntil(() -> onTheFace(ctx).equals(BY_ANOTHER), WAIT,
                        "the monitor to show what another player wrote since", () -> "it shows " + onTheFace(ctx))
                .thenScreenshot(SETTLE, "page-another-player-wrote");
        sitDown(ctx)
                .thenWaitUntil(() -> atTheMachine(ctx) != null && atTheMachine(ctx).text().equals(BY_ANOTHER), WAIT,
                        "the page as the other player left it, and not as this one did")
                .thenAssert(0, () -> atTheMachine(ctx).unsavedWork(), "still marked as not saved")
                .then(SETTLE, () -> ctx.player().closeContainer())
                .thenAwaitNoScreen(WAIT)
                // A player who never was at the machine keeps nothing of it.
                .then(0, ActiveDesktop::forgetClientState);
        sitDown(ctx)
                .thenWaitUntil(() -> atTheMachine(ctx) != null && atTheMachine(ctx).text().equals(BY_ANOTHER), WAIT,
                        "the page for a player who was never at the machine")
                .thenScreenshot(SETTLE, "page-found-by-the-next-player");
    }

    /**
     * What other programs hold without a file of it, a drawing, a sum half typed, two games, a request, a letter and
     * code not saved, found as it was left by a player who was never at the machine.
     */
    @ClientTest(timeoutTicks = 6000)
    public static void programs_areFoundWithWhatWasLeftInThem(final ClientTestContext ctx) {
        final PersonalComputerBlockEntity[] pc = new PersonalComputerBlockEntity[1];
        final Map<String, String> left = new LinkedHashMap<>();
        ctx.thenBuild(0, world -> {
                    pc[0] = world.placeRunningPersonalComputer(COMPUTER);
                    PROGRAMS.keySet().forEach(program -> pc[0].console().install(program));
                    DiskFilesystem.write(pc[0].systemDisk(), CODE_FILE, FileType.SGS, "class Half\n", Long.MAX_VALUE,
                            FilesystemKind.HIERARCHICAL);
                    world.placeMonitor(SCREEN, Direction.WEST);
                })
                .thenTeleport(SETTLE, AT_SCREEN, Direction.WEST)
                .thenWaitUntil(() -> MonitorPictureCache.of(ctx.abs(SCREEN)) instanceof IMonitorPicture.Desktop,
                        BOOT_WAIT, "the machine to come up");
        sitDown(ctx);
        PROGRAMS.forEach((program, work) -> ctx.then(SETTLE, () -> DesktopScreen.requestOpen(program))
                .thenWaitUntil(() -> open(ctx, program) != null, WAIT, program + " to open")
                .then(SETTLE, () -> work.accept(open(ctx, program)))
                .thenAssert(SETTLE * 4, () -> !open(ctx, program).saveState().isEmpty(), program + " says what it has"));
        // The code editor was opened last, so it has the keyboard: what is typed on its page is on no disk.
        ctx.thenWaitUntil(() -> open(ctx, CODE) instanceof VirtualStudioCodeApp code
                        && code.text().contains("class Half"), WAIT, "the file to be on the code editor's page")
                .then(SETTLE, () -> ctx.type("// "))
                .thenAssert(SETTLE, () -> open(ctx, CODE).unsavedWork(), "what was typed on it is unsaved")
                .then(SETTLE, () -> PROGRAMS.keySet().forEach(program -> left.put(program,
                        open(ctx, program).saveState())))
                .thenWaitUntilServer(level -> missing(left, pc[0]).isEmpty(), WAIT,
                        "the machine to know what each of them has", level -> "it misses " + missing(left, pc[0]))
                .thenScreenshot(SETTLE, "programs-left")
                .then(SETTLE, () -> ctx.player().closeContainer())
                .thenAwaitNoScreen(WAIT)
                .then(0, ActiveDesktop::forgetClientState);
        sitDown(ctx)
                .thenWaitUntil(() -> found(ctx, left).isEmpty(), WAIT, "every program as it was left",
                        () -> "not as they were: " + found(ctx, left))
                .thenAssert(0, () -> open(ctx, CODE).unsavedWork(),
                        "the code nobody saved is still marked so")
                .thenScreenshot(SETTLE, "programs-found");
    }

    /* The programs whose state is not what was left in them, with what each has now. */
    private static String found(final ClientTestContext ctx, final Map<String, String> left) {
        final StringBuilder out = new StringBuilder();
        left.forEach((program, state) -> {
            final IDesktopApp app = open(ctx, program);
            if (app == null) {
                out.append(program).append(" closed ");
            } else if (!same(app.saveState(), state)) {
                out.append(program).append(' ').append(apart(state, app.saveState()));
            }
        });
        return out.toString();
    }

    /* The programs the machine does not have as they were left, each with the fields that are apart. */
    private static String missing(final Map<String, String> left, final PersonalComputerBlockEntity pc) {
        final StringBuilder out = new StringBuilder();
        left.forEach((program, state) -> {
            if (pc.openWindows().stream().noneMatch(window -> same(window.state(), state))) {
                out.append(program);
                pc.openWindows().stream().filter(window -> window.key().equals(program))
                        .forEach(window -> out.append(' ').append(apart(state, window.state())));
            }
        });
        return out.toString();
    }

    /* A machine puts together what it is told a field at a time, so the fields may stand in another order there. */
    private static boolean same(final String one, final String other) {
        return KeptFields.of(one).equals(KeptFields.of(other));
    }

    private static String apart(final String left, final String now) {
        final Map<String, String> had = KeptFields.of(left);
        final Map<String, String> has = KeptFields.of(now);
        final Set<String> names = new TreeSet<>(had.keySet());
        names.addAll(has.keySet());
        names.removeIf(name -> Objects.equals(had.get(name), has.get(name)));
        return names.stream().map(name -> name + " <" + had.get(name) + "> is <" + has.get(name) + ">")
                .collect(Collectors.joining(", "));
    }

    @Nullable
    private static IDesktopApp open(final ClientTestContext ctx, final String program) {
        final DesktopWindow window = ctx.screen(DesktopScreen.class).windowFor(program);
        return window == null ? null : window.app();
    }

    /* Each program and what is done in it. */
    private static Map<String, Consumer<IDesktopApp>> work() {
        final Map<String, Consumer<IDesktopApp>> out = new LinkedHashMap<>();
        final PixImage drawing = new PixImage(20, 12);
        for (int i = 0; i < 12; i++) {
            drawing.set(i, i, 4);
        }
        out.put("jsc:paint", app -> app.restoreState(new KeptFields().put("path", "").put("changed", true)
                .put("zoom", 4).put("colour", 5).put("picture", drawing.encode()).write()));
        out.put("jsc:calculator", app -> "12*3".chars().forEach(key -> app.charTyped((char) key)));
        final MinesweeperGame mines = new MinesweeperGame(MinesweeperGame.Difficulty.BEGINNER, 42L);
        mines.reveal(4, 4);
        mines.toggleFlag(0, 0);
        out.put("jsc:minesweeper", app -> app.restoreState(new KeptFields().put("board", mines.write())
                .put("seconds", 12).put("begun", true).write()));
        final SolitaireGame cards = new SolitaireGame(77L);
        cards.drawFromStock();
        out.put("jsc:solitaire", app -> app.restoreState(new KeptFields().put("table", cards.write())
                .put("seconds", 30).write()));
        out.put("jsc:postie", app -> ((PostieApp) app).request("POST", "http://10.0.0.4/orders", "{\"iron\": 64}"));
        out.put("jsc:stellaroffice", app -> "Dear Kai".chars().forEach(key -> app.charTyped((char) key)));
        out.put(CODE, app -> ((VirtualStudioCodeApp) app).openFile(CODE_FILE));
        return out;
    }

    private static ClientTestContext sitDown(final ClientTestContext ctx) {
        return ctx.thenRightClick(SETTLE, SCREEN)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).launcherLabels().isEmpty(), WAIT,
                        "the desktop to list its programs");
    }

    /* The editor open on the player's screen, or null. */
    @Nullable
    private static EditorApp atTheMachine(final ClientTestContext ctx) {
        final DesktopWindow window = ctx.screen(DesktopScreen.class).windowFor(EDITOR);
        return window != null && window.app() instanceof EditorApp editor ? editor : null;
    }

    /* What the editor on the monitor's face shows, or nothing when it draws none. */
    private static String onTheFace(final ClientTestContext ctx) {
        final OffscreenDesktop face = MonitorPainter.desktopOf(ctx.abs(SCREEN));
        if (face != null) {
            for (final IDesktopApp drawn : face.windowPrograms()) {
                if (drawn instanceof EditorApp editor) {
                    return editor.text();
                }
            }
        }
        return "";
    }

    /* What the machine knows is written on the page in front. */
    private static String written(final PersonalComputerBlockEntity pc) {
        for (final OpenWindow window : pc.openWindows()) {
            final OpenPages open = OpenPages.read(window.state());
            if (!open.pages().isEmpty() && open.pages().get(open.front()).text() != null) {
                return open.pages().get(open.front()).text();
            }
        }
        return "";
    }

    /* The same windows after another player wrote the page over, as that player's desktop would tell the machine. */
    private static List<OpenWindow> rewritten(final List<OpenWindow> windows) {
        final List<OpenWindow> out = new ArrayList<>();
        for (final OpenWindow window : windows) {
            final boolean editor = !OpenPages.read(window.state()).pages().isEmpty();
            final String state = !editor ? window.state() : new OpenPages(List.of(new OpenPages.Page("",
                    "untitled.txt", 0, 0, 0, true, BY_ANOTHER)), 0).write(OpenWindow.STATE_MAX);
            out.add(new OpenWindow(window.key(), window.x(), window.y(), window.w(), window.h(), window.minimized(),
                    window.maximized(), state, window.workspaces(), window.opened()));
        }
        return out;
    }
}
