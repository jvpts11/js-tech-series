/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.program;

import dev.jstech.computers.client.term.PromptCompletion;
import dev.jstech.computers.gui.term.TermBuffer;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.program.AtTerminal;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliCommands;
import dev.jstech.computers.program.cli.SshTerminal;
import dev.jstech.computers.program.cli.tab.LineChoices;
import dev.jstech.computers.program.cli.tab.LineCompleter;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.Nullable;

/**
 * Tab at a prompt: the question a prompt asks and the machine's answer, the same for the prompt that is the whole
 * glass and for a terminal window on a desktop. Only a player at a screen of the machine is answered, as only they may
 * type at it.
 */
public final class LineChoicePayloads {

    private LineChoicePayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, CompleteLinePayload.TYPE, CompleteLinePayload.STREAM_CODEC,
                ComputerAccess.machine(CompleteLinePayload::hostPos), LineChoicePayloads::handleCompleteLine);
        registrar.playToClient(LineChoicesPayload.TYPE, LineChoicesPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(LineChoicePayloads::handleLineChoices));
    }

    /**
     * How the word at {@code caret} of {@code line} can be finished, typed in window {@code session} of the prompt of
     * the machine at {@code host}. While a program or a setup has the terminal there is no prompt, so nothing fits;
     * with a session open to another machine, it is that one's files and commands that do, and nothing once it is
     * gone, since the line would run on none.
     *
     * @param player who types it, or null for nobody
     */
    public static LineChoices choicesFor(final IComputerTerminalHost host, final ServerLevel level,
                                         @Nullable final ServerPlayer player, final int session, final String line,
                                         final int caret) {
        return AtTerminal.of(session, () -> choicesHere(host, level, player, line, caret));
    }

    /* The same, for the terminal being spoken for. */
    private static LineChoices choicesHere(final IComputerTerminalHost host, final ServerLevel level,
                                           @Nullable final ServerPlayer player, final String line, final int caret) {
        final ComputerConsoleState console = host.console();
        if (console == null) {
            return LineChoices.NONE;
        }
        final ServerCliComputer here = new ServerCliComputer(host, level, player);
        if (here.foreground() != null || console.foreground().running()
                || console.setup() != null && console.setupTerminal() == AtTerminal.now()) {
            return LineChoices.NONE;
        }
        if (console.sshTarget() == null || SshTerminal.staysHere(line)) {
            return choicesOn(here, line, caret);
        }
        final SshTerminal.Session far = SshTerminal.open(host, level);
        if (far == null) {
            return LineChoices.NONE;
        }
        final ServerCliComputer there = far.shell(level);
        return far.run(() -> choicesOn(there, line, caret));
    }

    private static LineChoices choicesOn(final ServerCliComputer computer, final String line, final int caret) {
        return LineCompleter.at(CliCommands.shellFor(computer, TermBuffer.MONITOR_COLUMNS), computer, line, caret);
    }

    private static void handleCompleteLine(final CompleteLinePayload payload, final ServerPlayer player,
                                           final ServerLevel level) {
        final Supplier<LineChoices> look = () ->
                Hosts.at(level, payload.hostPos()) instanceof IComputerTerminalHost host
                        ? choicesFor(host, level, player, payload.session(), payload.line(), payload.caret())
                        : LineChoices.NONE;
        final LineChoices found = payload.guest().isEmpty() ? look.get()
                : GuestConsoles.within(level, payload.hostPos(), payload.guest(), key ->
                        Hosts.at(level, payload.hostPos()) instanceof IComputerTerminalHost host
                                ? choicesFor(host, level, player, AtTerminal.PROMPT, payload.line(), payload.caret())
                                : LineChoices.NONE).orElse(LineChoices.NONE);
        PacketDistributor.sendToPlayer(player, new LineChoicesPayload(payload.question(), found));
    }

    private static void handleLineChoices(final LineChoicesPayload payload, final Player player) {
        PromptCompletion.accept(payload);
    }
}
