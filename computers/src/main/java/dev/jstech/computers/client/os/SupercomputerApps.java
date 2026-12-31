/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.SupercomputerAppPayload;
import dev.jstech.computers.operation.payload.SupercomputerAppReplyPayload;
import java.util.ArrayList;
import java.util.List;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The windows of the supercomputer's programs open on this client (the Weather program, the Seismic Viewer, the
 * Cluster Manager's new tabs), each by its number: what they ask goes to their computer, and each answer comes back to
 * the window that asked.
 */
public final class SupercomputerApps {

    private static final List<IWindow> OPEN = new ArrayList<>();
    private static int windows;

    private SupercomputerApps() {
    }

    /** A number for a new window, and the window kept among the open ones. */
    public static synchronized int open(final IWindow window) {
        OPEN.add(window);
        return ++windows;
    }

    /** The window let go, as it closes. */
    public static synchronized void close(final IWindow window) {
        OPEN.remove(window);
    }

    /**
     * Asks {@code host}, for the window numbered {@code window} of the program {@code app}; one drawn on a monitor's
     * face asks only from as near as the machine would answer it.
     */
    public static void ask(final IHostAddress host, final int window, final int app, final int action,
                           final String arg) {
        if (OffscreenDesktop.drawingFace() && !FaceReach.near(host)) {
            return;
        }
        PacketDistributor.sendToServer(new SupercomputerAppPayload(host, window, app, action, arg));
    }

    /** Hands an answer to the window that asked. */
    public static synchronized void accept(final SupercomputerAppReplyPayload reply) {
        for (final IWindow window : List.copyOf(OPEN)) {
            if (window.window() == reply.window() && window.app() == reply.app()) {
                window.accept(reply);
            }
        }
    }

    /** A window of one of the supercomputer's programs. */
    public interface IWindow {

        /** Its number, as {@link #open} gave it. */
        int window();

        /** Which program it is, as the payload names them. */
        int app();

        /** What its computer answered it. */
        void accept(SupercomputerAppReplyPayload reply);
    }
}
