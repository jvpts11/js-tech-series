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
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Every window currently looking at the machine's console.
 *
 * <p>A computer has one console and the server answers it, not a window, so what it says goes to all of
 * them: the terminal window and the terminal panel inside an editor show the same session, which is
 * what having one console means. A view says here that it exists while it is open, and stops when it
 * closes, so nothing is drawn into a window that is gone. A prompt a text-mode shell opened as one of its
 * tasks listens here the same way.
 */
public final class ShellViews {

    private static final List<IListener> OPEN = new ArrayList<>();

    /** Where session numbers come from; a number is never handed out twice while the game runs. */
    private static int nextSession = 1;

    /** A fresh shell session number for a window that is about to talk to a machine. */
    public static int newSession() {
        return nextSession++;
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
         * A reply belongs to the window that asked; what the machine says on its own, with no session on it, is
         * for every window on the machine the player has open. Windows of other machines stay kept on this client
         * after their desktops are left, still listening, and must not take that machine's lines into theirs.
         */
        final IHostAddress watched = watchedHost();
        for (final IListener view : List.copyOf(OPEN)) {
            if (payload.session() == 0 ? view.host().equals(watched) : payload.session() == view.session()) {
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

        /** Takes what the machine's console said to it, or said on its own. */
        void accept(DesktopShellOutputPayload payload);
    }
}
