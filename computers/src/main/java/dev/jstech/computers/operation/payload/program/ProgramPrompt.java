/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.program;

import dev.jstech.computers.advancement.Acting;
import dev.jstech.computers.api.machine.CommandAnswer;
import dev.jstech.computers.api.machine.Computers;
import dev.jstech.computers.api.machine.IPrompt;
import dev.jstech.computers.api.machine.ITypedLine;
import dev.jstech.computers.database.RowRunner;
import dev.jstech.computers.gui.help.HelpViews;
import dev.jstech.computers.gui.term.TermBuffer;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.menu.IMonitorMenu;
import dev.jstech.computers.operation.payload.DesktopShellOutputPayload;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.install.SetupRunner;
import dev.jstech.computers.program.AtTerminal;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.LineRun;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliCommands;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliShell;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.program.cli.CliTexts;
import dev.jstech.computers.program.cli.ICliCommand;
import dev.jstech.computers.program.cli.man.ManPage;
import dev.jstech.computers.program.cli.man.ManTopics;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

/**
 * The terminal of a machine a mod's program types at (computers/docs/design/api.md): the same shell a terminal window on
 * its desktop has, at a terminal of its own, handing a line to whatever stands in front of it there. What it types on
 * the network's databases is a session of its own as well, so that a database it uses or a transaction it leaves open
 * is never the player's.
 */
@TextHolder
public final class ProgramPrompt implements IPrompt {

    private final IOsHost host;
    private final IComputerTerminalHost terminal;
    private final ServerLevel level;
    private final int window;
    private final String session;
    @Nullable
    private final ServerPlayer player;
    @Nullable
    private final UUID acting;

    private static final TextKey NEEDS_GLASS = TextKey.of("jsc.cli.program_prompt.needs_glass",
            "this takes a terminal of its own: run it from a terminal window");
    private static final TextKey TAKEN = TextKey.of("jsc.cli.program_prompt.taken",
            "something else is running at this computer's prompt");

    /** @param acting whose the lines are, who may not be here; null for nobody's */
    public ProgramPrompt(final IOsHost host, final IComputerTerminalHost terminal, final ServerLevel level,
                         final ResourceLocation owner, @Nullable final ServerPlayer player,
                         @Nullable final UUID acting) {
        this.host = host;
        this.terminal = terminal;
        this.level = level;
        /*
         * The terminals of a desktop's windows are numbered above zero and zero is the machine's own prompt, so a
         * program's is below, past the number that means every terminal: the same one each time its program asks.
         */
        this.window = DesktopShellOutputPayload.EVERYWHERE - 1 - (owner.hashCode() & Integer.MAX_VALUE >> 1);
        this.session = owner.toString();
        this.player = player;
        this.acting = acting;
    }

    @Override
    public CliLine prompt() {
        return here(() -> shell().promptLine());
    }

    @Override
    public CommandAnswer type(final String line) {
        final ComputerConsoleState console = host.console();
        if (console == null || !host.isRunning() || !host.hasOs()) {
            return new CommandAnswer(List.of(new CliLine(CliTexts.NO_SYSTEM.text(), CliStyle.ERROR)), true, false);
        }
        return asPlayer(() -> typed(console, line));
    }

    @Override
    public ITypedLine run(final String line) {
        final LineRun run = new LineRun();
        final ComputerConsoleState console = host.console();
        if (console == null || !host.isRunning() || !host.hasOs() || busy()) {
            run.line(new CliLine((console == null || !host.hasOs() ? CliTexts.NO_SYSTEM : TAKEN).text(),
                    CliStyle.ERROR), false);
            run.ended(ITypedLine.End.FAILED);
            return new Followed(console, run);
        }
        asPlayer(() -> {
            final CommandAnswer answer = typed(console, line);
            answer.lines().forEach(each -> run.line(each, false));
            follow(console, run, answer.failed());
            return null;
        });
        return new Followed(console, run);
    }

    @Override
    public void leave() {
        if (host.networkUuid() != null) {
            asPlayer(() -> {
                RowRunner.leave(level.getServer(), host.networkUuid(), IqlEngine.actorNow());
                return null;
            });
        }
    }

    @Override
    public boolean standIn(final String folder) {
        return host.console() != null && host.isRunning() && host.hasOs()
                && here(() -> shell().changeDir(folder).ok());
    }

    @Override
    public boolean knows(final String word) {
        return here(() -> {
            final ServerCliComputer computer = shell();
            final ICliCommand found = CliCommands.shellFor(computer, TermBuffer.MONITOR_COLUMNS).find(word, computer);
            return found != null && found.available(computer) && !CliCommands.standsIn(found);
        });
    }

    @Override
    public List<String> commands() {
        return here(() -> {
            final ServerCliComputer computer = shell();
            return CliCommands.shellFor(computer, TermBuffer.MONITOR_COLUMNS).commands().stream()
                    .filter(command -> command.available(computer) && !CliCommands.standsIn(command))
                    .flatMap(command -> Stream.concat(Stream.of(command.name()), command.aliases().stream()))
                    .map(word -> word.toLowerCase(Locale.ROOT)).distinct().sorted().toList();
        });
    }

    @Override
    public boolean busy() {
        final ComputerConsoleState console = host.console();
        return console != null && here(() -> console.foreground().running() || settingUpHere(console)
                || shell().foreground() != null);
    }

    @Override
    public boolean asking() {
        final ComputerConsoleState console = host.console();
        return console != null && here(() -> TerminalTools.keyboardOf(console).asking()
                || ProgramKeyboard.waits(shell().foreground()));
    }

    @Override
    public void interrupt() {
        final ComputerConsoleState console = host.console();
        if (console == null) {
            return;
        }
        asPlayer(() -> {
            // What holds the prompt goes first: a setup somebody began in a window meanwhile is not what it is after.
            if (handed(console, DesktopShellPayloads.INTERRUPT) != null) {
                console.promptBack();
            } else if (settingUpHere(console)) {
                SetupRunner.cancel(host, level, host.hostAddress());
            }
            return null;
        });
    }

    @Override
    public List<CliLine> terminal() {
        final ComputerConsoleState console = host.console();
        return console == null ? List.of() : linesOf(here(console::glass));
    }

    /** A line as whoever typed it follows it: what it left running is told apart from anybody else's. */
    private final class Followed implements ITypedLine {

        @Nullable
        private final ComputerConsoleState console;
        private final LineRun run;

        Followed(@Nullable final ComputerConsoleState console, final LineRun run) {
            this.console = console;
            this.run = run;
        }

        @Override
        public End end() {
            /*
             * What it left in front says how it ended as it lets go of the prompt. One that is there no more and said
             * nothing went with its machine: switched off, given another system, or its program killed.
             */
            if (run.end() == End.GOING && (console == null || host.console() != console || !inFront())) {
                run.ended(End.STOPPED);
            }
            return run.end();
        }

        @Override
        public List<CliLine> printed() {
            return run.printed();
        }

        @Override
        public boolean asking() {
            if (end() != End.GOING || console == null) {
                return false;
            }
            return here(() -> console.foreground().followedBy(run)
                    && TerminalTools.keyboardOf(console).asking()
                    || shell().foreground() != null && shell().foreground().followedBy(run)
                    && ProgramKeyboard.waits(shell().foreground()));
        }

        @Override
        public void stop() {
            if (end() != End.GOING || console == null) {
                return;
            }
            asPlayer(() -> {
                final MachinePrograms programs = shell().foreground();
                if (console.foreground().followedBy(run) || programs != null && programs.followedBy(run)) {
                    handed(console, DesktopShellPayloads.INTERRUPT);
                    console.promptBack();
                } else if (console.setupFollowedBy(run)) {
                    SetupRunner.cancel(host, level, host.hostAddress());
                }
                run.ended(End.STOPPED);
                return null;
            });
        }

        private boolean inFront() {
            return here(() -> {
                final MachinePrograms programs = shell().foreground();
                return console.foreground().followedBy(run) || console.setupFollowedBy(run)
                        || programs != null && programs.followedBy(run);
            });
        }
    }

    /* Has whatever the line left in front of the prompt write down how it goes on; a line that left nothing is over. */
    private void follow(final ComputerConsoleState console, final LineRun run, final boolean failed) {
        final MachinePrograms programs = shell().foreground();
        if (console.foreground().running()) {
            console.foreground().follow(run);
        } else if (programs != null) {
            programs.follow(run);
        } else if (settingUpHere(console)) {
            console.followSetup(run);
        } else {
            run.ended(failed ? ITypedLine.End.FAILED : ITypedLine.End.DONE);
        }
    }

    /* One line at the prompt: what stands in front of it takes the line, and the shell does when nothing does. */
    private CommandAnswer typed(final ComputerConsoleState console, final String line) {
        final CommandAnswer taken = handed(console, line);
        if (taken != null) {
            return taken;
        }
        final ServerCliComputer computer = shell();
        final CliShell.Response response =
                CliCommands.shellFor(computer, TermBuffer.MONITOR_COLUMNS).run(line, computer);
        // A session on another machine is for somebody to sit in, which nobody does here: it is closed as it opens.
        final boolean wentAway = console.sshTarget() != null;
        console.setSshTarget(null);
        final List<CliLine> said = new ArrayList<>(response.lines());
        boolean failed = said.stream().anyMatch(each -> each.style() == CliStyle.ERROR);
        final List<CliLine> page = helpPage(response.handOver(), line, computer);
        if (!page.isEmpty()) {
            // A page of help is read as lines where there is no pager to turn it.
            said.addAll(page);
        } else if (wentAway || response.handOver() != null
                && !CliShell.HandOver.CLOSE.equals(response.handOver().editor())) {
            // Nor has a full-screen program any glass here to take: both are said, not left looking like they worked.
            said.add(new CliLine(NEEDS_GLASS.text(), CliStyle.ERROR));
            failed = true;
        }
        if (response.started() != null) {
            said.addAll(linesOf(TerminalTools.started(terminal, level, line, response.started()).lines()));
        }
        // On its glass as at any terminal, for whoever reads it back.
        console.printed(response.clearScreen(), said.stream().map(WireLine::of).toList());
        host.setChanged();
        restartIfAsked(computer);
        return new CommandAnswer(said, failed, busy());
    }

    /* What came of handing the line to whatever stands in front of the prompt, or null when nothing does. */
    @Nullable
    private CommandAnswer handed(final ComputerConsoleState console, final String line) {
        final MachinePrograms running = shell().foreground();
        if (running != null) {
            final List<WireLine> wire = new ArrayList<>();
            DesktopShellPayloads.drainForeground(running, line.isEmpty() ? TerminalTools.ENTER : line, wire);
            return new CommandAnswer(linesOf(wire), false, busy());
        }
        final TerminalTools.Turn turn = TerminalTools.typed(terminal, level,
                line.isEmpty() ? TerminalTools.ENTER : line);
        if (turn != null) {
            console.printed(false, turn.lines());
            return new CommandAnswer(linesOf(turn.lines()), false, !turn.ended());
        }
        return !settingUpHere(console) || DesktopShellPayloads.INTERRUPT.equals(line) ? null
                : new CommandAnswer(List.of(), false, true);
    }

    /* Whether the machine is setting up something asked for at this terminal, which keeps its prompt till it is done. */
    private boolean settingUpHere(final ComputerConsoleState console) {
        return console.setup() != null && console.setupTerminal() == window;
    }

    /* A reboot the line asked for: its player's screen goes with the machine when they are at this one. */
    private void restartIfAsked(final ServerCliComputer computer) {
        if (!computer.rebootRequested() && !computer.firmwareRebootRequested()) {
            return;
        }
        final IHostAddress at = host.hostAddress();
        if (player != null && Computers.isAt(player, at) && player.containerMenu instanceof IMonitorMenu menu
                && DesktopShellPayloads.handleReboot(player, level, menu.screenAddress(), at, computer)) {
            return;
        }
        host.restart();
    }

    /*
     * What help, man or info would have opened in a reader of its own, as the lines of the command's own page; nothing
     * when it is no page of help, or is an entry of the manuals no command stands for.
     */
    private static List<CliLine> helpPage(@Nullable final CliShell.HandOver to, final String line,
                                          final ServerCliComputer computer) {
        if (to == null || !HelpViews.names(to.path())) {
            return List.of();
        }
        final String[] words = line.strip().split("\\s+");
        final String asked = HelpViews.namesDos(to.path()) ? HelpViews.dosTopic(to.path())
                : HelpViews.namesInfo(to.path()) ? HelpViews.infoTopic(to.path())
                : words.length > 1 ? words[words.length - 1] : "";
        final ICliCommand command = CliCommands.shellFor(computer, TermBuffer.MONITOR_COLUMNS).find(asked, computer);
        if (command != null && command.available(computer)) {
            return ManPage.lines(command, true);
        }
        return ManTopics.find(asked, computer.platform()).map(topic -> ManPage.topicLines(topic.name(),
                topic.summary(), topic.description(), topic.seeAlso(), true)).orElse(List.of());
    }

    private ServerCliComputer shell() {
        final ServerCliComputer computer = new ServerCliComputer(terminal, level, player);
        computer.useSession(window);
        return computer;
    }

    /* On this very machine, at this program's own terminal of it. */
    private <T> T here(final Supplier<T> work) {
        return host.asItself(() -> AtTerminal.of(window, work));
    }

    /* As whoever the lines are of, in this window's own session of the network's databases, on this very machine. */
    private <T> T asPlayer(final Supplier<T> work) {
        final List<T> done = new ArrayList<>(1);
        final Runnable doing = () -> IqlEngine.inSession(session, () -> done.add(here(work)));
        if (player != null) {
            Acting.as(player, doing);
        } else {
            Acting.as(acting, doing);
        }
        return done.getFirst();
    }

    private static List<CliLine> linesOf(final List<WireLine> wire) {
        return wire.stream().map(WireLine::toLine).toList();
    }
}
