/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.IMonitorMenu;
import dev.jstech.computers.operation.payload.DesktopShellOutputPayload;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.os.OpenWindow;
import dev.jstech.computers.program.AtTerminal;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Every view of a machine's terminals this client has open.
 *
 * <p>A terminal is the machine's and the server answers it, not a window, so what is printed on it goes to every
 * view of it. A view says here that it exists while it is open, and stops when it closes, so nothing is drawn into a
 * window that is gone. A prompt a text-mode shell opened as one of its tasks listens here the same way.
 */
public final class ShellViews {

    private static final List<IListener> OPEN = new ArrayList<>();

    /**
     * The number of a terminal nobody has yet, for a window that is about to open one on a machine. It names the
     * terminal to everybody at the machine, whichever player's game opened it, so it is drawn from far too many to
     * come up twice.
     */
    public static int newSession() {
        return OpenWindow.freshId();
    }

    private ShellViews() {
    }

    /** Says a view is open and wants what the console says. */
    static void register(final IListener view) {
        if (!OPEN.contains(view)) {
            OPEN.add(view);
        }
    }

    /** Says a view is gone. */
    static void forget(final IListener view) {
        OPEN.remove(view);
    }

    /**
     * Shows what a monitor's picture says is on terminal {@code terminal} of the machine at {@code host} in the views
     * of it a face in the world is drawn with, which ask the machine for nothing themselves.
     */
    public static void mirror(final IHostAddress host, final int terminal, final boolean wiped,
                              final List<WireLine> lines, final String prompt) {
        // While the player is at that machine its terminals are told line by line, and the picture says nothing new.
        if (host.equals(watchedHost())) {
            return;
        }
        for (final IListener view : OPEN) {
            if (view instanceof ShellView shell && view.session() == terminal && view.host().equals(host)) {
                shell.mirror(wiped, lines, prompt);
            }
        }
    }

    /** Whether any window is looking at the console. */
    public static boolean anyOpen() {
        return !OPEN.isEmpty();
    }

    /** Hands what the console said to every window looking at it. */
    public static void accept(final DesktopShellOutputPayload payload) {
        if (OPEN.isEmpty()) {
            return;
        }
        /*
         * What is printed on a terminal is for the views of that terminal, and the machine's own prompt has the same
         * number on every machine; what is said on all of them is for every one the player has open there. Views of
         * other machines stay kept on this client after their desktops are left, still listening, and must not take
         * that machine's lines into theirs.
         */
        final boolean byMachine = payload.session() == DesktopShellOutputPayload.EVERYWHERE
                || payload.session() == AtTerminal.PROMPT;
        final IHostAddress watched = byMachine ? watchedHost() : null;
        for (final IListener view : List.copyOf(OPEN)) {
            final boolean its = payload.session() == DesktopShellOutputPayload.EVERYWHERE ? view.hearsMachine()
                    : payload.session() == view.session();
            if (its && (!byMachine || view.host().equals(watched))) {
                view.accept(payload);
            }
        }
        /*
         * Any command may have installed or removed a program (apt install, uninstall, ...), so the
         * desktop's launcher state is refreshed once for all of them rather than once per view. And any
         * command may have changed the disk (del, mkdir, a program writing a file), so the explorers ask
         * again too, once the command is done rather than on every line a running program prints.
         */
        if (!payload.busy()) {
            FilesApps.refreshAll();
        }
        ActiveDesktop.refreshActive();
    }

    /* The machine whose screen the player has open: the only one that sends this client its console's lines. */
    @Nullable
    private static IHostAddress watchedHost() {
        final Player player = Minecraft.getInstance().player;
        return player != null && player.containerMenu instanceof IMonitorMenu menu ? menu.hostAddress() : null;
    }

    /** Something with a shell session of its own on the machine, told what the console says to it. */
    interface IListener {

        /** The shell session it is on the machine. */
        int session();

        /** The machine whose console it is. */
        IHostAddress host();

        /** Whether what the machine's console says on its own is for it, as it is for every terminal of the machine. */
        default boolean hearsMachine() {
            return true;
        }

        /** Takes what the machine's console said to it, or said on its own. */
        void accept(DesktopShellOutputPayload payload);
    }
}
