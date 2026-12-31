/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.files;

import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.gui.help.HelpViews;
import dev.jstech.computers.operation.payload.FileSavedPayload;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.operation.payload.program.GuestConsoles;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.defrag.DefragState;
import dev.jstech.computers.os.disk.DiskCommand;
import dev.jstech.computers.os.fs.FsPaths;
import dev.jstech.computers.os.virt.GuestKey;
import dev.jstech.computers.program.cli.CliShell;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.program.cli.FetchView;
import dev.jstech.computers.program.cli.LithoCommand;
import dev.jstech.computers.program.cli.MortonCommand;
import dev.jstech.computers.program.cli.NeuralCommand;
import dev.jstech.computers.program.cli.SshTerminal;
import dev.jstech.computers.program.cli.interac.InteracState;
import dev.jstech.computers.program.cli.menushell.MenuShellListing;
import dev.jstech.computers.program.cli.msd.MsdState;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * The files an editor works on over ssh. An editor runs at the terminal the player is at, while its file is on the
 * machine the terminal's session reaches: such a file goes by that machine's name and its own path there, and is read
 * and written there for as long as the session is open.
 *
 * <p>The name is {@code ssh@host:path}. Everything up to its first colon says which set of files it belongs to, the
 * way {@code media:} and {@code net:} do, so a file an editor names beside it is on that machine too. A file of a
 * virtual machine, edited at the guest's own console, goes the same way as {@code vm@guest:path}, for as long as the
 * guest runs.
 */
@TextHolder
public final class SshFiles {

    /** What a save is answered once the session its file is reached by has ended. */
    static final TextKey CLOSED = TextKey.of("jsc.cli.ssh_files.closed",
            "the connection to the file's machine is closed");
    private static final TextKey NO_DISPLAY = TextKey.of("jsc.cli.ssh_files.no_display",
            "cannot open display: this program draws its own screen, which ssh does not carry");
    private static final String MARK = "ssh@";
    private static final String GUEST_MARK = "vm@";

    private SshFiles() {
    }

    /**
     * What a line run where {@code session} reaches gives the terminal, as that terminal can take it: a file by the
     * name it has there. A window, or a program that draws a screen of its own machine, stays with that machine, and
     * {@code wire} says so; null then, and for a line that gave nothing. A page of a manual is the same everywhere.
     */
    @Nullable
    public static CliShell.HandOver across(@Nullable final SshTerminal.Session session,
                                           @Nullable final CliShell.HandOver given, final List<WireLine> wire) {
        return session == null ? given : named(MARK + session.hostname(), given, wire);
    }

    /** The same, for a line typed at the console of the virtual machine {@code guest}. */
    @Nullable
    public static CliShell.HandOver inGuest(final String guest, @Nullable final CliShell.HandOver given,
                                            final List<WireLine> wire) {
        return named(GUEST_MARK + guest, given, wire);
    }

    /** Whether {@code path} is a file named so. */
    static boolean names(final String path) {
        final int colon = path.indexOf(':');
        return path.startsWith(MARK) && colon > MARK.length()
                || path.startsWith(GUEST_MARK) && colon > GUEST_MARK.length();
    }

    /** The file's own path on the machine it is on. */
    static String own(final String path) {
        return path.substring(path.indexOf(':') + 1);
    }

    /**
     * What reaches the machine {@code path} names from {@code near}: the session open there, or its running guest; null
     * once the session is closed or goes elsewhere, and once the guest has stopped.
     */
    @Nullable
    static SshTerminal.Session sessionOf(final IOsHost near, final ServerLevel level, final String path) {
        if (!(near instanceof IComputerTerminalHost terminal)) {
            return null;
        }
        if (path.startsWith(GUEST_MARK)) {
            final GuestKey guest = GuestConsoles.running(near, path.substring(GUEST_MARK.length(), path.indexOf(':')));
            return guest == null ? null : new SshTerminal.Session(terminal, terminal instanceof IServerHost rack
                    ? rack.soleComputerSlot() : -1, guest);
        }
        final SshTerminal.Session session = SshTerminal.open(terminal, level);
        return session != null && session.hostname().equals(path.substring(MARK.length(), path.indexOf(':')))
                ? session : null;
    }

    /** Where {@code far} stands: a computer of a network linked from another dimension is in that one. */
    static ServerLevel levelOf(final IOsHost far, final ServerLevel level) {
        return far instanceof BlockEntity block && block.getLevel() instanceof ServerLevel own ? own : level;
    }

    /* What {@code given} gives the terminal, its file named as one on the machine {@code on}. */
    @Nullable
    private static CliShell.HandOver named(final String on, @Nullable final CliShell.HandOver given,
                                           final List<WireLine> wire) {
        if (given == null || HelpViews.names(given.path())) {
            return given;
        }
        if (CliShell.HandOver.CLOSE.equals(given.editor())) {
            // The shell that ended is the far machine's, and the window it is read in is this one's.
            return null;
        }
        if (CliShell.HandOver.WINDOW.equals(given.editor()) || drawsItsMachine(given)) {
            wire.add(new WireLine(NO_DISPLAY.text(), CliStyle.ERROR.id()));
            return null;
        }
        final String named = on + ":" + given.path();
        if (named.length() > FsPaths.MAX_PATH_LENGTH) {
            // Longer than a path an editor can ask for and save under.
            wire.add(new WireLine(FileSavedPayload.INVALID_NAME.text(), CliStyle.ERROR.id()));
            return null;
        }
        return new CliShell.HandOver(given.editor(), named);
    }

    /* Whether what takes the glass is a view a machine draws of itself, or a program a mod brought, not a file. */
    private static boolean drawsItsMachine(final CliShell.HandOver given) {
        final String path = given.path();
        return given.editor().equals(path) || InteracState.names(path) || FetchView.names(path)
                || MsdState.names(path) || MenuShellListing.names(path) || DefragState.names(path)
                || DiskCommand.names(path) || LithoCommand.SCREEN.equals(path) || NeuralCommand.SCREEN.equals(path)
                || MortonCommand.SCREEN.equals(path);
    }
}
