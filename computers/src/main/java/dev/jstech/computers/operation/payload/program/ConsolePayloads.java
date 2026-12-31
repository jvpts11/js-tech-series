/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.program;

import dev.jstech.computers.client.CommandPromptScreen;
import dev.jstech.computers.client.os.TerminalArguments;
import dev.jstech.computers.engine.EngineRequirements;
import dev.jstech.computers.blockentity.MonitorBlockEntity;
import dev.jstech.computers.gui.layout.CommandPromptLayout;
import dev.jstech.computers.menu.CommandPromptMenu;
import dev.jstech.computers.menu.DosTerminalMenu;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.CommandOutputPayload;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.gui.term.TermBuffer;
import dev.jstech.computers.operation.payload.ConsoleInitPayload;
import dev.jstech.computers.operation.payload.TerminalKeyboard;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.operation.payload.files.SshFiles;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.operation.payload.RequestConsoleInitPayload;
import dev.jstech.computers.operation.payload.RunCommandPayload;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.disk.DiskPartitions;
import dev.jstech.computers.os.disk.PartitionEntry;
import dev.jstech.computers.os.disk.ZfsMirrors;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliCommands;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliShell;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.program.cli.SshTerminal;
import dev.jstech.computers.program.tty.ITtyProcess;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.util.Loaded;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.ArrayList;
import java.util.List;

/**
 * The command prompt's payloads: a typed command, the lines it prints and the console a prompt opens with.
 */
public final class ConsolePayloads {

    private ConsolePayloads() {
    }

    /*
     * How many characters wide the command prompt is: the shell lays its output out to this and long lines wrap at it.
     * The number the glass draws, so a table a command lines up here is lined up on the screen too: more of them on
     * monitors joined into a wide screen, but for a DOS, whose text screen has its eighty and no more.
     */
    private static int columnsOf(final CommandPromptMenu menu, final IComputerTerminalHost host,
                                 final ServerLevel level) {
        final BlockPos screen = menu.screenAddress().blockPos();
        if (menu instanceof DosTerminalMenu || screen == null
                || !(Loaded.blockEntity(level, screen) instanceof MonitorBlockEntity monitor)) {
            return TermBuffer.MONITOR_COLUMNS;
        }
        return CommandPromptLayout.columns(monitor.glass().desktop(),
                host.console() == null ? 0 : host.console().settings().guiScale());
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.onHostMenu(registrar, RunCommandPayload.TYPE, RunCommandPayload.STREAM_CODEC,
                CommandPromptMenu.class, CommandPromptMenu::hostAddress, RunCommandPayload::hostPos,
                ConsolePayloads::handleRunCommand, (player, payload) -> notListening(player));
        registrar.playToClient(CommandOutputPayload.TYPE, CommandOutputPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(ConsolePayloads::handleCommandOutput));
        ComputerAccess.onHostMenu(registrar, RequestConsoleInitPayload.TYPE, RequestConsoleInitPayload.STREAM_CODEC,
                CommandPromptMenu.class, CommandPromptMenu::hostAddress, RequestConsoleInitPayload::hostPos,
                ConsolePayloads::handleRequestConsoleInit);
        registrar.playToClient(ConsoleInitPayload.TYPE, ConsoleInitPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(ConsolePayloads::handleConsoleInit));
        registrar.playToClient(TerminalArgumentPayload.TYPE, TerminalArgumentPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(ConsolePayloads::handleTerminalArgument));
    }

    private static void handleTerminalArgument(final TerminalArgumentPayload payload, final Player player) {
        TerminalArguments.give(payload.hostPos(), payload.program().toString(), payload.argument());
    }

    /**
     * Tells a terminal that the machine is not listening to it, which is the one thing it must never guess.
     *
     * <p>The terminal writes what was typed the moment it is typed and waits for the machine to answer, so a
     * line that goes nowhere leaves a command on the glass with nothing under it: a prompt, a command, and
     * silence, over and over, which reads as a machine that has broken rather than as one that this window
     * no longer reaches.
     */
    private static void notListening(final ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new CommandOutputPayload(false, "",
                List.of(new WireLine(ConsoleTexts.NOT_ATTACHED.text(), CliStyle.ERROR.id())), "", ""));
    }

    private static void handleRunCommand(final RunCommandPayload payload, final CommandPromptMenu menu,
                                         final ServerPlayer player, final ServerLevel level) {
        if (!(Hosts.at(level, menu.hostAddress()) instanceof IComputerTerminalHost host)) {
            notListening(player);
            return;
        }
        /*
         * A program has the terminal: what is typed is its to read, and Ctrl+C stops it. What it prints, and the
         * line typed echoed back, come from the machine's own tick, as they do at a desktop's terminal.
         */
        final var here = new ServerCliComputer(host, level);
        final var running = here.foreground();
        // The key that clears the glass means it only at a prompt, and is no word for whatever stands in front of one.
        final boolean wipes = DesktopShellPayloads.CLEAR.equals(payload.line());
        final String typed = wipes ? "" : payload.line();
        if (running != null) {
            final List<WireLine> wire = new ArrayList<>();
            final boolean still = DesktopShellPayloads.drainForeground(running, typed, wire);
            final var held = ProgramKeyboard.heldBy(running);
            answered(player, level, menu, host, still ? "" : SshTerminal.standing(host, level, here).text(), wire,
                    still && held != null ? ProgramKeyboard.atTerminal(held) : TerminalKeyboard.PROMPT);
            return;
        }
        /*
         * A tool is in front of the terminal: what is typed is the tool's, not the shell's. Its question is
         * answered, Ctrl+C stops it, and anything else goes nowhere, as it would at a real terminal.
         */
        final TerminalTools.Turn turn = TerminalTools.typed(host, level, typed);
        if (turn != null) {
            final CliLine standing = SshTerminal.standing(host, level, here);
            answered(player, level, menu, host, turn.ended() ? standing.text() : "", turn.lines(),
                    TerminalTools.settled(turn.keyboard(), standing));
            return;
        }
        if (wipes) {
            wiped(player, level, menu, host, SshTerminal.standing(host, level, here));
            return;
        }
        // "run/open <program>" checks another program can run here, and says it opens from the desktop.
        final String[] parts = payload.line().trim().split("\\s+", 2);
        if (parts.length == 2 && (parts[0].equalsIgnoreCase("run") || parts[0].equalsIgnoreCase("open"))) {
            if (host.console() != null && !payload.line().isBlank()) {
                host.console().pushHistory(payload.line().trim());
                ((BlockEntity) host).setChanged();
            }
            launchProgram(player, host, menu.screenAddress(), menu.hostAddress(), parts[1].trim());
            return;
        }
        /*
         * An open ssh session runs the line on the remote machine, in its own shell family, the
         * local terminal is only the window. Everything else (ssh itself, exit) stays local.
         */
        /*
         * The shell is told who is typing at it, which is what the words about the player need: taking items
         * into your own hands, or handing over what you are holding. A session opened on another machine is
         * built without anybody, since nobody is standing in front of that one.
         */
        final var localComputer =
                new ServerCliComputer(host, level, player);
        final var session = SshTerminal.targetOf(host, level, payload.line());
        final var computer = session == null ? localComputer : session.shell(level);
        /*
         * The shell speaks the installed OS kernel's family (DOS verbs on MC-DOS/Frames, POSIX on Linux), or
         * the live installer's verbs while a live medium is booted; a session's line runs as what it reaches, a
         * server in a rack or a guest inside its machine.
         */
        final int columns = columnsOf(menu, host, level);
        final var shell = SshTerminal.within(session, () -> CliCommands.shellFor(computer, columns));
        final String typedAt = SshTerminal.within(session, () -> SshTerminal.prompt(localComputer, computer));
        final int before = SshProgram.inFront(session, computer);
        final var response = SshTerminal.within(session, () -> shell.run(payload.line(), computer));
        final List<WireLine> wire = new ArrayList<>(response.lines().size());
        for (final var cliLine : response.lines()) {
            wire.add(WireLine.of(cliLine));
        }
        // A reboot typed into a session starts the far machine over and ends it: the prompt is this machine's again.
        if (session != null) {
            DesktopShellPayloads.restartFarEnd(localComputer, session, computer, level, wire);
        }
        final CliLine prompt = SshTerminal.standing(host, level, localComputer);
        // A file named on the far machine is read and written there, whichever machine's glass the editor is on.
        final CliShell.HandOver handOver = SshFiles.across(session, response.handOver(), wire);
        /*
         * The command may have left a tool running, in which case the prompt does not come back with this
         * reply: what the tool says first goes out with it, and the rest arrives from the machine's own tick. A
         * program a session started on the far machine is in front of this terminal too, read and answered here.
         */
        TerminalKeyboard keyboard = TerminalKeyboard.PROMPT;
        final ITtyProcess tool = response.started() != null ? response.started()
                : SshProgram.startedBy(session, computer, before);
        if (tool != null) {
            final TerminalTools.Turn opening = TerminalTools.started(host, level, payload.line(), tool);
            wire.addAll(opening.lines());
            keyboard = opening.keyboard();
        } else {
            // A setup the line began keeps the terminal as its package manager would, until it is done.
            final TerminalTools.Turn held = TerminalTools.heldBySetup(host, level);
            if (held != null) {
                keyboard = held.keyboard();
            }
        }
        /*
         * A machine about to restart after its last words is closing down, not waiting at a prompt: none comes back,
         * as none would at a real one, so neither the old session's prompt nor the new system's shows in between.
         */
        if (localComputer.rebootAfterWords()) {
            keyboard = TerminalKeyboard.heldBy(null);
        }
        final TerminalKeyboard settled = TerminalTools.settled(keyboard, prompt);
        PacketDistributor.sendToPlayer(player, new CommandOutputPayload(response.clearScreen(), prompt.text(), wire,
                handOver == null ? "" : handOver.editor(),
                handOver == null ? "" : handOver.path(), false, settled));
        /*
         * What the glass now holds, the line typed and then the reply, for a monitor showing this terminal in the
         * world and for whoever opens it next; and what everybody else at it is shown now.
         */
        final List<WireLine> both = new ArrayList<>(wire);
        if (!response.clearScreen() && !payload.line().isEmpty()) {
            both.addFirst(new WireLine(typedAt + " " + payload.line(), CliStyle.PROMPT.id()));
        }
        if (host.console() != null) {
            host.console().printed(response.clearScreen(), both);
        }
        TerminalViewers.toOthersAtPrompt(level, menu.hostAddress(), player, response.clearScreen(), prompt.text(),
                both, settled);
        // Only this machine's own shell takes this machine down; a session's reboot was carried out above.
        if (DesktopShellPayloads.handleReboot(player, level, menu.screenAddress(), menu.hostAddress(),
                localComputer)) {
            return;
        }
        // Persist the typed line on the computer so the history survives closing the prompt or Monitor.
        if (host.console() != null && !payload.line().isBlank()) {
            host.console().pushHistory(payload.line().trim());
            ((BlockEntity) host).setChanged();
        }
    }

    /*
     * What came of a line typed at whatever stands in front of the prompt: on the terminal's glass, back to whoever
     * typed it, and to everybody else at it.
     */
    private static void answered(final ServerPlayer player, final ServerLevel level, final CommandPromptMenu menu,
                                 final IComputerTerminalHost host, final String prompt, final List<WireLine> lines,
                                 final TerminalKeyboard keyboard) {
        if (host.console() != null && !lines.isEmpty()) {
            host.console().printed(false, lines);
        }
        PacketDistributor.sendToPlayer(player, new CommandOutputPayload(prompt, lines, keyboard));
        TerminalViewers.toOthersAtPrompt(level, menu.hostAddress(), player, false, prompt, lines, keyboard);
    }

    /* The glass cleared by its key, for whoever pressed it and everybody else at it, with the prompt left on it. */
    private static void wiped(final ServerPlayer player, final ServerLevel level, final CommandPromptMenu menu,
                              final IComputerTerminalHost host, final CliLine prompt) {
        if (host.console() != null) {
            host.console().printed(true, List.of());
        }
        final TerminalKeyboard keyboard = TerminalTools.settled(TerminalKeyboard.PROMPT, prompt);
        PacketDistributor.sendToPlayer(player, new CommandOutputPayload(true, prompt.text(), List.of(), "", "", false,
                keyboard));
        TerminalViewers.toOthersAtPrompt(level, menu.hostAddress(), player, true, prompt.text(), List.of(), keyboard);
    }

    static void launchProgram(final ServerPlayer player,
            final IComputerTerminalHost host,
            final IHostAddress monitorPos, final IHostAddress hostPos, final String name) {
        final ProgramSpec program = Programs.named(name);
        if (program == null) {
            sendConsoleLine(player, ConsoleTexts.NO_SUCH_PROGRAM.with(name), OperationRecord.STATUS_FAILED);
            return;
        }
        final boolean installed = program.preinstalled()
                || (host.console() != null && host.console().isInstalled(program.id().toString()));
        if (!installed) {
            sendConsoleLine(player, ConsoleTexts.NOT_INSTALLED.with(program.commandName(), program.commandName()),
                    OperationRecord.STATUS_FAILED);
            return;
        }
        /*
         * Program run gate: the installed OS platform must be one the program supports, and the computer
         * must meet its CPU/VRAM minimums. Null-safe: programs with no declared requirement always pass.
         */
        if (player.level() instanceof ServerLevel osLevel
                && Hosts.at(osLevel, hostPos) instanceof IOsHost osComputer
                && !OsRegistry.canRunProgram(
                        osComputer.installedOsId(), program.id(),
                        osComputer.maxCpuMhz(), osComputer.totalVramMb(),
                        osComputer.console() != null
                                && osComputer.console().builtFromSource(program.id().toString()))) {
            sendConsoleLine(player, ConsoleTexts.CANNOT_RUN.with(program.commandName()),
                    OperationRecord.STATUS_FAILED);
            player.displayClientMessage(GameText.component(ConsoleTexts.CANNOT_RUN_MESSAGE.with(
                    program.commandName())), false);
            return;
        }
        // A house's tool opens only on a network running the engine it was written for.
        final Text unmet = player.level() instanceof ServerLevel netLevel && host.networkUuid() != null
                ? EngineRequirements.unmet(program, NetworkLookup.resolveMainframe(netLevel, host.networkUuid()))
                : EngineRequirements.unmet(program, null);
        if (unmet != null) {
            sendConsoleLine(player, unmet, OperationRecord.STATUS_FAILED);
            return;
        }
        if (program.id().equals(Programs.ISMS)) {
            // The studio is a desktop window opened from its icon, not something the prompt opens.
            sendConsoleLine(player, ConsoleTexts.ISMS_FROM_ICON.text(), -1);
            player.displayClientMessage(GameText.component(ConsoleTexts.ISMS_FROM_ICON_MESSAGE), false);
        } else {
            // A program's window opens on the desktop; the prompt says where, rather than that it is open.
            sendConsoleLine(player, ConsoleTexts.FROM_DESKTOP.with(program.commandName()), -1);
        }
    }

    /*
     * One styled line back to the open Command Prompt (status -1 = dim, FAILED = red, else green). It goes as one
     * line in the player's language, and the glass wraps it to its columns the way it wraps everything it shows.
     */
    private static void sendConsoleLine(final ServerPlayer player, final Text text, final int status) {
        final CliStyle style = status == OperationRecord.STATUS_FAILED
                ? CliStyle.ERROR
                : status < 0 ? CliStyle.DIM
                : CliStyle.OK;
        // An empty prompt means "keep the current prompt", so this helper does not change the directory.
        PacketDistributor.sendToPlayer(player, new CommandOutputPayload(false, "",
                List.of(new WireLine(text, style.id()))));
    }

    private static void handleRequestConsoleInit(final RequestConsoleInitPayload payload,
                                                 final CommandPromptMenu menu, final ServerPlayer player,
                                                 final ServerLevel level) {
        if (Hosts.at(level, menu.hostAddress()) instanceof IComputerTerminalHost host) {
            sendConsoleInit(player, host);
        }
    }

    private static void sendConsoleInit(final ServerPlayer player,
            final IComputerTerminalHost host) {
        final var console = host.console();
        final List<String> history = console == null ? List.of() : console.history();
        final List<ConsoleInitPayload.WireCommand> commands = new ArrayList<>();
        /*
         * The usage beside the line is of the installed shell family's verbs (ls/cat on Linux, dir/type on DOS), or
         * of the live installer's while a live medium is booted.
         */
        final boolean live = console != null && console.liveInstall() != null;
        /*
         * It is hinted only for what this machine can run: a verb another kind of computer owns (the cluster command
         * outside a Cluster Management Computer) is no command here, and must not be hinted as one.
         */
        final var cli = host instanceof BlockEntity
                ? new ServerCliComputer(host, player.serverLevel())
                : null;
        for (final var command : CliCommands.commandsFor(
                ServerCliComputer.shellFamilyOf(host), live)) {
            if (cli != null && !command.available(cli)) {
                continue;
            }
            commands.add(new ConsoleInitPayload.WireCommand(command.name(), command.usage()));
        }
        /*
         * The drives the shell sees, in any family (a DOS machine's A: and C: too), which the banner counts: the disks
         * in the machine while a live medium runs. A ZFS mirror mounts once over two disks, and its second disk is a
         * drive all the same.
         */
        final int drives = live ? disksIn(host) : cli == null ? 0 : cli.mounts().size() + mirrorSeconds(host);
        /*
         * A monitor opened while a tool is in front has to be told so, or it would show a prompt the machine
         * is not going to read from: the fetch would go on scrolling past a terminal that looked idle. One
         * opened on an idle machine is told what its prompt is instead, in the shell's own colours, so that
         * the terminal never has to guess at a prompt it has not been shown yet.
         */
        TerminalTools.heldBySetup(host, player.serverLevel());
        final TerminalKeyboard keyboard = TerminalTools.keyboardOf(host.console());
        // A program in front has the keyboard the way a tool does, asking with what it left open.
        final var held = player.level() instanceof ServerLevel onLevel
                ? ProgramKeyboard.heldBy(new ServerCliComputer(host, onLevel).foreground()) : null;
        // And one opened later shows what is there already, whoever typed it: the glass is the machine's.
        final List<WireLine> glass = console == null ? List.of() : console.glass();
        PacketDistributor.sendToPlayer(player, new ConsoleInitPayload(Hosts.addressOf((BlockEntity) host),
                List.copyOf(history), commands, drives, glass));
        if (held != null) {
            PacketDistributor.sendToPlayer(player, new CommandOutputPayload("", List.of(),
                    ProgramKeyboard.atTerminal(held)));
        } else if (keyboard.busy()) {
            PacketDistributor.sendToPlayer(player, new CommandOutputPayload("", List.of(), keyboard));
        } else if (cli != null) {
            final CliLine standing = SshTerminal.standing(host, player.serverLevel(), cli);
            PacketDistributor.sendToPlayer(player, new CommandOutputPayload(standing.text(), List.of(),
                    TerminalTools.settled(keyboard, standing)));
        }
    }

    private static void handleConsoleInit(final ConsoleInitPayload payload, final Player player) {
        CommandPromptScreen.acceptInit(payload);
    }

    private static void handleCommandOutput(final CommandOutputPayload payload, final Player player) {
        CommandPromptScreen.accept(payload);
    }

    /* How many of the machine's slots hold a disk, whether anything on it mounts or not. */
    private static int disksIn(final IComputerTerminalHost host) {
        int disks = 0;
        if (host instanceof IOsHost machine) {
            for (int i = 0; i < machine.diskSlots(); i++) {
                disks += DriveVolumes.isDisk(machine.diskInSlot(i)) ? 1 : 0;
            }
        }
        return disks;
    }

    /* How many of the machine's disks carry the second member of a ZFS mirror, which no mount names. */
    private static int mirrorSeconds(final IComputerTerminalHost host) {
        if (!(host instanceof IOsHost machine)) {
            return 0;
        }
        int seconds = 0;
        for (int i = 0; i < machine.diskSlots(); i++) {
            final ItemStack disk = machine.diskInSlot(i);
            if (!DriveVolumes.isDisk(disk)) {
                continue;
            }
            for (final PartitionEntry partition : DiskPartitions.layout(disk).partitions()) {
                if (ZfsMirrors.secondMember(DiskPartitions.view(disk, partition.number()))) {
                    seconds++;
                    break;
                }
            }
        }
        return seconds;
    }
}
