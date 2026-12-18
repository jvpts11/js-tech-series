/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.network.RemotePayload;
import org.jetbrains.annotations.Nullable;

/**
 * A program that shows a remote session in its own window (computers/docs/design/programs.md), as KRDC, GNOME's
 * Connections, the VNC viewer, Screen Sharing and PC Elsewhere do: it is handed the far screen once its connection
 * starts, and told when someone signing in at the far computer ends it.
 */
public interface IRemoteViewer {

    /** The computer it connects from. */
    IHostAddress via();

    /** Its connection started: the far screen to show. */
    void started(RemotePayload.Started session, EmbeddedDesktop far);

    /** The session it shows, or null while it shows none. */
    @Nullable
    RemoteView view();

    /** The session it shows was ended at the far computer. */
    void endedThere();
}
