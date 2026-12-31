/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.operation.payload.program.TerminalTools;
import dev.jstech.computers.program.AtTerminal;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.tty.ITtyProcess;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import org.jetbrains.annotations.Nullable;

/**
 * The terminals of one computer a {@link TerminalFeed} keeps moving, which is everything the feed needs to know about
 * the machine behind them.
 *
 * <p>A rack is one for every server mounted in it, and only the one its switch is turned to has anybody looking at
 * it, but the tools in front of any of them have to keep running.
 */
interface IFedTerminal {

    /** The console the terminal belongs to, or null when the machine has none just now. */
    @Nullable
    ComputerConsoleState console();

    /** The programs the machine is running, one of which may be in front of the terminal; null when it runs none. */
    @Nullable
    MachinePrograms programs();

    /** Whoever has this terminal on screen; the machine's own list, to be read and not kept. */
    List<ServerPlayer> watching(ServerLevel level);

    /**
     * The number {@code viewer}'s game knows the terminal being spoken for by: its own, but for a guest's console,
     * which is one terminal and has another number in each window it is open in.
     */
    default int windowOf(final ServerPlayer viewer) {
        return AtTerminal.now();
    }

    /**
     * The prompt the shell of terminal {@code session} would show (0 for the machine's own prompt), a run at a time,
     * for giving it back when a tool started there ends: in the folder that terminal stands in.
     */
    CliLine prompt(int session);

    /** Makes again the tool that line started at terminal {@code session}, for one running when it was saved. */
    @Nullable
    ITtyProcess remake(ServerLevel level, String line, int session);

    /** Says the machine's state changed and wants saving. */
    void changed();

    /**
     * Whether a player is near enough to see this terminal on a monitor in the world, which shows what was last
     * printed on it whether or not anybody has the terminal open.
     */
    boolean inSight(ServerLevel level);

    /** The terminal of a computer, which has the one. */
    static IFedTerminal of(final AbstractComputerBlockEntity machine) {
        return new IFedTerminal() {
            @Override
            public ComputerConsoleState console() {
                return machine.console();
            }

            @Override
            public MachinePrograms programs() {
                return machine.programs();
            }

            @Override
            public List<ServerPlayer> watching(final ServerLevel level) {
                return machine.consoleViewers(level);
            }

            @Override
            public CliLine prompt(final int session) {
                return machine.shellPromptLine(session);
            }

            @Override
            public ITtyProcess remake(final ServerLevel level, final String line, final int session) {
                return machine instanceof IComputerTerminalHost host
                        ? TerminalTools.remake(host, level, line, session) : null;
            }

            @Override
            public void changed() {
                machine.setChanged();
            }

            @Override
            public boolean inSight(final ServerLevel level) {
                return nearAPlayer(level, machine.getBlockPos());
            }
        };
    }

    /** Whether some player has the chunk of {@code pos} drawn, so that a monitor standing by it can be seen. */
    static boolean nearAPlayer(final ServerLevel level, final BlockPos pos) {
        return !level.getChunkSource().chunkMap.getPlayers(new ChunkPos(pos), false).isEmpty();
    }
}
