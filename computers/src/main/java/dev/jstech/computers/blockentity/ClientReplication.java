/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.machine.IMachineRuntime;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.menu.CommandPromptMenu;
import dev.jstech.computers.menu.DesktopMenu;
import dev.jstech.computers.operation.payload.CommandOutputPayload;
import dev.jstech.computers.operation.payload.TerminalKeyboard;
import dev.jstech.computers.operation.payload.UiWindowPayload;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.operation.payload.crash.MemoryAskPayload;
import dev.jstech.computers.operation.payload.crash.MemoryKilledPayload;
import dev.jstech.computers.operation.payload.program.ProgramKeyboard;
import dev.jstech.computers.operation.payload.program.TerminalTools;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.vm.program.Numbers;
import dev.jstech.computers.vm.program.ProgramEntry;
import dev.jstech.computers.vm.program.UiWidgets;
import dev.jstech.computers.vm.program.Values;
import dev.jstech.core.text.Text;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * What a machine sends to the players watching it: the windows its programs have open, and what its kernel
 * says. What the program in front prints goes by its {@link ProgramFeed}.
 */
final class ClientReplication {

    private final AbstractComputerBlockEntity machine;
    /*
     * What each player watching has already been sent: under the player, the revision each window stood at when
     * it went to them. Per player and not per machine, because two people at one desktop are not sent the same
     * windows at the same moments, and whoever opens second must be given what the first already has.
     */
    private final Map<UUID, Map<WindowId, Long>> sentByViewer = new HashMap<>();
    /*
     * What each player has of each canvas: which drawing it was on, and how many strokes of that drawing have
     * gone to them. A canvas only grows between clears, so what a screen is missing is always the tail.
     */
    private final Map<UUID, Map<CanvasId, CanvasSent>> canvasByViewer = new HashMap<>();
    /*
     * Where each player's turn begins: the window the budget stopped at last tick, so that what waited goes
     * before the rest when the next one comes and no window is left behind while others are served again.
     */
    private final Map<UUID, WindowId> resumeAt = new HashMap<>();
    /* For how many ticks each window has been kept back, because its program is in the middle of a picture in it. */
    private final Map<WindowId, Integer> keptBack = new HashMap<>();
    /* The windows kept back this tick. */
    private final Set<WindowId> midway = new HashSet<>();

    /**
     * What one machine sends one player in one tick before the rest of it waits for the next.
     *
     * <p>A single canvas may hold four thousand strokes, which is ten times this on its own, so a machine that
     * has just been opened, or one whose programs all drew at once, would otherwise put the lot on the wire in a
     * single tick. The first window of a turn always goes, however big, or one too large for the budget would
     * wait for ever.
     */
    private static final int MOST_BYTES_A_TICK = 8192;
    /**
     * How many ticks a window waits for its program to finish the picture in it. One that never rests and never says
     * its picture is whole is shown as far as it got, twice a second; one that says so is given far longer, since it
     * is known to say it again.
     */
    private static final int LONGEST_WAIT = 10;
    private static final int LONGEST_WAIT_FOR_WHOLE = 100;

    ClientReplication(final AbstractComputerBlockEntity machine) {
        this.machine = machine;
    }

    /**
     * Sends the windows the programs on this machine have open to whoever is at its desktop.
     *
     * <p>A window goes over whole whenever anything in it changes, and once more, empty, when it closes.
     * A machine nobody is looking at sends nothing and forgets what it sent, so whoever opens the desktop
     * next is sent everything as it stands.
     */
    void pushWindows(final ServerLevel level) {
        final List<ServerPlayer> viewers = this.machine.consoleViewers(level);
        if (viewers.isEmpty()) {
            if (!this.sentByViewer.isEmpty()) {
                this.letKeysGo();
            }
            this.sentByViewer.clear();
            this.canvasByViewer.clear();
            this.resumeAt.clear();
            return;
        }
        forgetWhoLeft(viewers);
        final Map<WindowId, Values.Obj> open = openNow();
        this.keepBack(open);
        final Map<WindowId, UiWindowPayload> made = new HashMap<>();
        for (final ServerPlayer viewer : viewers) {
            // A desktop draws the windows as windows; a terminal of a machine that only has one draws them in text.
            final boolean screen = viewer.containerMenu instanceof DesktopMenu
                    || viewer.containerMenu instanceof CommandPromptMenu;
            if (!screen) {
                continue;
            }
            for (final UiWindowPayload payload : takeOwed(viewer, open, made)) {
                PacketDistributor.sendToPlayer(viewer, payload);
            }
        }
    }

    /** Whether a player watching was sent windows, which may since have closed and so be owed the word. */
    boolean holdsSentWindows() {
        for (final Map<WindowId, Long> sent : this.sentByViewer.values()) {
            if (!sent.isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /**
     * The windows this machine owes that player, taking them as sent in the same breath: everything its
     * programs have open that the player has not been given already, and the empty word for one that has
     * closed since.
     *
     * <p>A player who has just opened the desktop is owed every window there is, which is how they arrive
     * whole on opening rather than at whatever changes next.
     */
    List<UiWindowPayload> takeOwed(final ServerPlayer viewer) {
        return takeOwed(viewer, openNow(), new HashMap<>());
    }

    /**
     * A window is written out for the wire only when its revision has moved since that player was sent it, and
     * once written it serves every player owed it this tick.
     *
     * <p>The revision is what makes this cheap: every change to a window or to a widget it shows goes through
     * the one door that moves it, so a machine whose desktop is sitting still costs two lookups per window a
     * tick instead of flattening its whole tree of widgets and comparing that with what went last time.
     */
    private List<UiWindowPayload> takeOwed(final ServerPlayer viewer, final Map<WindowId, Values.Obj> open,
                                           final Map<WindowId, UiWindowPayload> made) {
        final UUID who = viewer.getUUID();
        final Map<WindowId, Long> sent = this.sentByViewer.computeIfAbsent(who, id -> new HashMap<>());
        final Map<CanvasId, CanvasSent> canvases = this.canvasByViewer.computeIfAbsent(who, id -> new HashMap<>());
        final IHostAddress pos = this.machine.hostAddress();
        final List<UiWindowPayload> owed = new ArrayList<>();

        /* A window that has closed always goes, budget or no: it is a few bytes, and one left on a screen is a lie. */
        for (final WindowId id : sent.keySet()) {
            if (!open.containsKey(id)) {
                owed.add(UiWindowPayload.gone(pos, id.program(), id.window()));
                canvases.keySet().removeIf(canvas -> canvas.window().equals(id));
            }
        }
        sent.keySet().removeIf(id -> !open.containsKey(id));

        final List<WindowId> moved = new ArrayList<>();
        for (final Map.Entry<WindowId, Values.Obj> entry : open.entrySet()) {
            final Long had = sent.get(entry.getKey());
            // One kept back stays as the player has it; one they have nothing of goes as it stands, or would not open.
            if (!Long.valueOf(revisionOf(entry.getValue())).equals(had)
                    && (had == null || !this.midway.contains(entry.getKey()))) {
                moved.add(entry.getKey());
            }
        }
        if (moved.isEmpty()) {
            this.resumeAt.remove(who);
            return owed;
        }
        moved.sort(Comparator.naturalOrder());
        final int start = startFor(moved, this.resumeAt.get(who));
        int spent = 0;
        int given = 0;
        WindowId waits = null;
        for (int n = 0; n < moved.size(); n++) {
            final WindowId id = moved.get((start + n) % moved.size());
            final Values.Obj window = open.get(id);
            final UiWindowPayload whole =
                    made.computeIfAbsent(id, k -> this.written(pos, k.program(), window));
            if (whole == null) {
                continue;
            }
            final UiWindowPayload cut = cutCanvases(id, whole, canvases);
            if (given > 0 && spent + cut.weight() > MOST_BYTES_A_TICK) {
                waits = id; // this one and whatever follows it wait, and begin the next turn
                break;
            }
            owed.add(cut);
            spent += cut.weight();
            given++;
            noteSent(id, whole, window, sent, canvases);
        }
        if (waits == null) {
            this.resumeAt.remove(who);
        } else {
            this.resumeAt.put(who, waits);
        }
        return owed;
    }

    /*
     * Works out which windows wait this tick: those with a picture their program is still drawing. A picture that takes
     * more than one of the program's turns would otherwise be seen half drawn, cleared and flickering, on every screen.
     */
    private void keepBack(final Map<WindowId, Values.Obj> open) {
        this.midway.clear();
        this.keptBack.keySet().removeIf(id -> !open.containsKey(id));
        for (final Map.Entry<WindowId, Values.Obj> entry : open.entrySet()) {
            final WindowId id = entry.getKey();
            final ProgramEntry<IMachineRuntime> of = this.machine.programs().byId(id.program());
            if (of == null || !of.process().midway() || !UiWidgets.unfinished(entry.getValue())) {
                this.keptBack.remove(id);
                continue;
            }
            final int longest = entry.getValue().get(UiWidgets.WHOLE) == null ? LONGEST_WAIT : LONGEST_WAIT_FOR_WHOLE;
            if (this.keptBack.merge(id, 1, Integer::sum) < longest) {
                this.midway.add(id);
            } else {
                this.keptBack.remove(id);
            }
        }
    }

    /* A window for the wire, saying why its program fell when it did. */
    private UiWindowPayload written(final IHostAddress pos, final int program, final Values.Obj window) {
        final UiWindowPayload whole = UiWindowPayload.of(pos, program, window);
        final ProgramEntry<IMachineRuntime> of = this.machine.programs().byId(program);
        final Text fallen = of == null ? Text.EMPTY : of.process().fallen();
        return whole == null || fallen.isEmpty() ? whole : whole.fallen(fallen);
    }

    /** Where a player's turn begins: at the window the budget stopped at, or at the first one owed after it. */
    private static int startFor(final List<WindowId> moved, final WindowId from) {
        if (from == null) {
            return 0;
        }
        for (int i = 0; i < moved.size(); i++) {
            if (moved.get(i).compareTo(from) >= 0) {
                return i;
            }
        }
        return 0;
    }

    /**
     * Writes down what that player now holds of a window: where it stood, and how much of each canvas in it. What was
     * written of a canvas the window no longer shows goes, since a widget's number is never used again and a program
     * making canvases over and over in one window would otherwise be remembered every one of them.
     */
    private void noteSent(final WindowId id, final UiWindowPayload whole, final Values.Obj window,
                          final Map<WindowId, Long> sent, final Map<CanvasId, CanvasSent> canvases) {
        sent.put(id, revisionOf(window));
        canvases.keySet().removeIf(canvas -> canvas.window().equals(id));
        for (final UiWindowPayload.Widget widget : whole.widgets()) {
            if (UiWidgets.CANVAS.equals(widget.kind()) || UiWidgets.TEXT_GRID.equals(widget.kind())) {
                canvases.put(new CanvasId(id, widget.id()), new CanvasSent(widget.epoch(), widget.drawing().size(),
                        widget.rows(), widget.details()));
            }
        }
    }

    /** The windows the programs on this machine have open, as the programs hold them. */
    private Map<WindowId, Values.Obj> openNow() {
        final Map<WindowId, Values.Obj> open = new HashMap<>();
        this.machine.programs().eachWindow((window, program) -> {
            if (window != null && UiWidgets.WINDOW.equals(window.type())) {
                open.put(new WindowId(program, Numbers.toLong(window.get(UiWidgets.ID))), window);
            }
        });
        return open;
    }

    /**
     * The window as that player is owed it: a canvas they are already up to date on carries only the strokes
     * drawn since it last went to them.
     *
     * <p>This is what keeps a program that draws every tick from sending its whole picture over and over. A
     * canvas the player has never seen, or one that has been cleared since (which moves its drawing on), goes
     * whole, and the player's screen replaces what it had. A sheet of letters goes the same way, with only the rows
     * that say something else than what the player has.
     */
    private UiWindowPayload cutCanvases(final WindowId window, final UiWindowPayload whole,
                                        final Map<CanvasId, CanvasSent> canvases) {
        final List<UiWindowPayload.Widget> widgets = whole.widgets();
        List<UiWindowPayload.Widget> cut = null;
        for (int i = 0; i < widgets.size(); i++) {
            final UiWindowPayload.Widget widget = widgets.get(i);
            final boolean sheet = UiWidgets.TEXT_GRID.equals(widget.kind());
            if (!sheet && !UiWidgets.CANVAS.equals(widget.kind())) {
                continue;
            }
            final CanvasSent had = canvases.get(new CanvasId(window, widget.id()));
            if (had == null || !sheet && (had.epoch() != widget.epoch() || had.strokes() <= 0)) {
                continue;
            }
            if (cut == null) {
                cut = new ArrayList<>(widgets);
            }
            cut.set(i, sheet ? widget.rowsSince(had.rows(), had.colours()) : widget.strokesFrom(had.strokes()));
        }
        return cut == null ? whole : whole.withWidgets(cut);
    }

    /** Where a window stands: a number its one door moves whenever anything the window shows changes. */
    private static long revisionOf(final Values.Obj window) {
        return Numbers.toLong(window.get(UiWidgets.REVISION));
    }

    /** What was sent to somebody who is no longer looking is dropped, rather than kept for a return. */
    private void forgetWhoLeft(final List<ServerPlayer> viewers) {
        if (this.sentByViewer.isEmpty()) {
            return;
        }
        if (this.sentByViewer.keySet().removeIf(id -> !watching(viewers, id))) {
            this.letKeysGo();
        }
        this.canvasByViewer.keySet().removeIf(id -> !watching(viewers, id));
        this.resumeAt.keySet().removeIf(id -> !watching(viewers, id));
    }

    /**
     * Somebody walked away from the screen, perhaps with a key down that nobody will say was let go: a program that
     * asks what is held is told that nothing is, or its ship would fly on by itself.
     */
    private void letKeysGo() {
        this.machine.programs().eachWindow((window, program) -> {
            if (window != null && Boolean.TRUE.equals(window.get(UiWidgets.READS_KEYS))) {
                this.machine.programs().deliverUiEvent(program, Numbers.toLong(window.get(UiWidgets.ID)), 0L, "keyup",
                        List.of(0));
            }
        });
    }

    private static boolean watching(final List<ServerPlayer> viewers, final UUID id) {
        for (final ServerPlayer viewer : viewers) {
            if (viewer.getUUID().equals(id)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Prints what the kernel logged on the consoles watching the machine, as a kernel prints on its own console. A
     * terminal window on a desktop is not the console and shows nothing of it, as on any real one; the keyboard stays
     * with whatever had it.
     */
    void kernelSays(final ServerLevel level, final List<String> lines) {
        final MachinePrograms programs = this.machine.programs();
        final var held = programs.byId(programs.held());
        kernelSays(this.machine.consoleViewers(level), held != null ? ProgramKeyboard.atTerminal(held.process())
                : keyboardOf(this.machine.console()), lines);
    }

    /**
     * Prints what a kernel said on the terminals among {@code viewers}, a console's own lines, which a desktop's
     * windows do not show; whoever had the keyboard keeps it.
     */
    static void kernelSays(final List<ServerPlayer> viewers, final TerminalKeyboard keyboard,
                           final List<String> lines) {
        if (lines.isEmpty()) {
            return;
        }
        final List<WireLine> wire = new ArrayList<>(lines.size());
        for (final String line : lines) {
            wire.add(new WireLine(Text.literal(line), CliStyle.PLAIN.id()));
        }
        final CommandOutputPayload said = new CommandOutputPayload("", wire, keyboard);
        for (final ServerPlayer viewer : viewers) {
            if (!(viewer.containerMenu instanceof DesktopMenu)) {
                PacketDistributor.sendToPlayer(viewer, said);
            }
        }
    }

    /** Who has the keyboard of a terminal with no program in front: the tool it is running, or the prompt. */
    static TerminalKeyboard keyboardOf(@Nullable final ComputerConsoleState console) {
        return console != null && console.foreground().running() ? TerminalTools.keyboardOf(console)
                : TerminalKeyboard.PROMPT;
    }

    /** Shows the desktops in front of the machine its system's question of what to force quit, or takes it down. */
    static void memoryAsked(final List<ServerPlayer> viewers, final IHostAddress host,
                            final List<MemoryAskPayload.Asked> programs) {
        for (final ServerPlayer viewer : viewers) {
            if (viewer.containerMenu instanceof DesktopMenu) {
                PacketDistributor.sendToPlayer(viewer, new MemoryAskPayload(host, programs));
            }
        }
    }

    /** The desktops among {@code viewers} showing the machine at {@code host} close the windows its kernel ended. */
    static void windowsEnded(final List<ServerPlayer> viewers, final IHostAddress host, final List<String> windows) {
        windowsEnded(viewers, host, windows, true);
    }

    /* The windows the machine ended, for their memory, which the desktop tells, or by a kill, which it does not. */
    static void windowsEnded(final List<ServerPlayer> viewers, final IHostAddress host, final List<String> windows,
                             final boolean outOfMemory) {
        if (windows.isEmpty()) {
            return;
        }
        for (final ServerPlayer viewer : viewers) {
            if (viewer.containerMenu instanceof DesktopMenu) {
                PacketDistributor.sendToPlayer(viewer, new MemoryKilledPayload(host, windows, outOfMemory));
            }
        }
    }

    /**
     * One window of one program on this machine.
     *
     * <p>The two were packed into a single long before, which threw away the top half of a window's number:
     * a machine that had opened more than four thousand million windows would have had two of them answer to
     * the same name and shown one in place of the other.
     */
    private record WindowId(int program, long window) implements Comparable<WindowId> {

        /** A steady order, so that a turn cut short by the budget carries on where it left off. */
        @Override
        public int compareTo(final WindowId other) {
            final int byProgram = Integer.compare(this.program, other.program);
            return byProgram != 0 ? byProgram : Long.compare(this.window, other.window);
        }
    }

    /** One canvas in one window of one program on this machine. */
    private record CanvasId(WindowId window, long widget) {
    }

    /**
     * What a player has of a canvas: the drawing it was on, and how many of its strokes have gone to them; of a sheet
     * of letters, its rows and their colours.
     */
    private record CanvasSent(int epoch, int strokes, List<String> rows, List<String> colours) {
    }
}
