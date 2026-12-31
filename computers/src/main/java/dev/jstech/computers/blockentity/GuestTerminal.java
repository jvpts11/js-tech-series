/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.menu.IMonitorMenu;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.operation.payload.program.TerminalTools;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.AtTerminal;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.SshTerminal;
import dev.jstech.computers.program.tty.ITtyProcess;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * The console of a running guest, a virtual machine's or a zone's: what stands in front of it, and the windows its
 * hypervisor's console is open in. A guest has no monitor, so nobody reads it anywhere but in those windows; what runs
 * in front of it goes on with none open, and its glass is there for the next.
 */
final class GuestTerminal implements IFedTerminal {

    private final BlockEntity block;
    private final IOsHost machine;
    private final GuestSpaces.Space space;
    private final TerminalFeed tools = new TerminalFeed(this);
    private final ProgramFeed programs = new ProgramFeed(this);
    /* The window each player has it open in. */
    private final Map<UUID, Window> windows = new HashMap<>();

    <M extends BlockEntity & IOsHost> GuestTerminal(final M machine, final GuestSpaces.Space space) {
        this.block = machine;
        this.machine = machine;
        this.space = space;
    }

    /** {@code viewer} has it open in their shell window {@code session}, on the screen of the computer {@code at}. */
    void open(final ServerPlayer viewer, final int session, final IHostAddress at) {
        this.windows.put(viewer.getUUID(), new Window(session, at));
    }

    /**
     * One tick of it, asked with the guest in focus once its programs have had theirs: what stands in front goes on,
     * and what the programs printed there is sent.
     */
    void tick(final ServerLevel level) {
        this.tools.tick(level);
        this.programs.push(level);
    }

    /** Lines the guest says at its console of its own accord. */
    void tell(final ServerLevel level, final List<WireLine> lines) {
        this.tools.tell(level, lines);
    }

    @Override
    public ComputerConsoleState console() {
        return this.space.console();
    }

    @Override
    public MachinePrograms programs() {
        return this.space.programs();
    }

    @Override
    public List<ServerPlayer> watching(final ServerLevel level) {
        if (this.windows.isEmpty()) {
            return List.of();
        }
        final List<ServerPlayer> at = new ArrayList<>();
        final Iterator<Map.Entry<UUID, Window>> each = this.windows.entrySet().iterator();
        while (each.hasNext()) {
            final Map.Entry<UUID, Window> one = each.next();
            final ServerPlayer player = level.getServer().getPlayerList().getPlayer(one.getKey());
            if (player == null) {
                each.remove();
            } else if (player.containerMenu instanceof IMonitorMenu menu
                    && menu.hostAddress().equals(one.getValue().at())) {
                // Nothing says when a window closes, and one that is gone drops what it is sent. A player who has only
                // looked away finds the window where it was, so it stays theirs meanwhile.
                at.add(player);
            }
        }
        return at;
    }

    @Override
    public int windowOf(final ServerPlayer viewer) {
        // A login into the guest has a terminal of its own there, which none of its console's windows shows.
        final Window window = AtTerminal.now() == AtTerminal.PROMPT ? this.windows.get(viewer.getUUID()) : null;
        return window == null ? AtTerminal.now() : window.session();
    }

    @Override
    public CliLine prompt(final int session) {
        if (!(this.block instanceof IComputerTerminalHost host)
                || !(this.block.getLevel() instanceof ServerLevel level)) {
            return CliLine.plain("");
        }
        return this.machine.asGuest(this.space.key(), () -> {
            final ServerCliComputer shell = new ServerCliComputer(host, level);
            shell.useSession(session);
            return SshTerminal.standing(host, level, shell);
        });
    }

    @Override
    @Nullable
    public ITtyProcess remake(final ServerLevel level, final String line, final int session) {
        return this.block instanceof IComputerTerminalHost host ? this.machine.asGuest(this.space.key(),
                () -> TerminalTools.remake(host, level, line, session)) : null;
    }

    @Override
    public void changed() {
        this.block.setChanged();
    }

    // Kept while a player is about, though no monitor shows it: a window opened later reads what went by.
    @Override
    public boolean inSight(final ServerLevel level) {
        return IFedTerminal.nearAPlayer(level, this.block.getBlockPos());
    }

    /** The shell window of a player's game it is open in, and the computer whose screen that game was at. */
    private record Window(int session, IHostAddress at) {
    }
}
