/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.program;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.ComputerTerminalMenu;
import dev.jstech.computers.menu.DesktopMenu;
import dev.jstech.computers.operation.payload.CommandOutputPayload;
import dev.jstech.computers.operation.payload.DesktopShellOutputPayload;
import dev.jstech.computers.operation.payload.ScreenSessions;
import dev.jstech.computers.operation.payload.TerminalKeyboard;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.program.AtTerminal;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * How a terminal's lines reach whoever is looking at it, each on the screen they have it on: a window of a desktop, or
 * the prompt that is the whole glass of a machine with none. What one player types and what comes of it goes to every
 * other player at the same machine this way, since a terminal is the machine's and they are all looking at it.
 */
public final class TerminalViewers {

    private TerminalViewers() {
    }

    /**
     * Sends {@code viewer} what was printed on a terminal.
     *
     * @param terminal   the terminal's number, as the viewer's game knows it
     * @param prompt     the prompt as it stands now, empty when it has not changed
     * @param busy       whether something holds the terminal
     * @param onDesktop  who has the keyboard, as a desktop's window shows it
     * @param atTerminal who has it, as the prompt that is the whole glass shows it
     */
    public static void send(final ServerPlayer viewer, final int terminal, final String prompt,
                            final List<WireLine> lines, final boolean busy, final TerminalKeyboard onDesktop,
                            final TerminalKeyboard atTerminal) {
        send(viewer, terminal, false, prompt, lines, busy, onDesktop, atTerminal);
    }

    /** Shows {@code viewer} the glass a program draws on by itself, on a terminal of the machine they are at. */
    public static void glass(final ServerPlayer viewer, final ProgramGlassPayload shown) {
        if (viewer.containerMenu instanceof DesktopMenu || viewer.containerMenu instanceof ComputerTerminalMenu
                || shown.session() == AtTerminal.PROMPT) {
            PacketDistributor.sendToPlayer(viewer, shown);
        }
    }

    /**
     * Shows everybody at the machine's own prompt but {@code typist} the line that was typed there and what came of
     * it: {@code lines} are the line itself and its answer, or the answer alone when it wiped the glass first.
     */
    static void toOthersAtPrompt(final ServerLevel level, final IHostAddress machine, final ServerPlayer typist,
                                 final boolean clear, final String prompt, final List<WireLine> lines,
                                 final TerminalKeyboard keyboard) {
        ScreenSessions.eachAtMachine(level, machine, (viewer, monitor) -> {
            if (viewer != typist) {
                send(viewer, AtTerminal.PROMPT, clear, prompt, lines, keyboard.busy(), keyboard, keyboard);
            }
        });
    }

    private static void send(final ServerPlayer viewer, final int terminal, final boolean clear, final String prompt,
                             final List<WireLine> lines, final boolean busy, final TerminalKeyboard onDesktop,
                             final TerminalKeyboard atTerminal) {
        // A desktop's terminal and a monitor's Console heading are shell views; a Command Prompt is its own screen.
        if (viewer.containerMenu instanceof DesktopMenu || viewer.containerMenu instanceof ComputerTerminalMenu) {
            PacketDistributor.sendToPlayer(viewer, new DesktopShellOutputPayload(clear, busy, prompt, lines, "", "",
                    terminal, false, false, onDesktop));
        } else if (terminal == AtTerminal.PROMPT) {
            PacketDistributor.sendToPlayer(viewer, new CommandOutputPayload(clear, prompt, lines, "", "", false,
                    atTerminal));
        }
    }
}
