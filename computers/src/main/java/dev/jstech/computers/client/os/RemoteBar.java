/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.network.RemotePayload;
import dev.jstech.core.text.Text;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The remote session the player's screen shows, as the client knows it (computers/docs/design/programs.md): the far
 * computer, what the connection bar calls it, how it is reached and how good the picture is; and why the last attempt
 * did not start, for the connecting window to say. On the far side, which monitors a session locks.
 */
public final class RemoteBar {

    /* The monitors locked by a session, by their computer, as last heard. */
    private static final Map<IHostAddress, RemotePayload.Lock> LOCKS = new HashMap<>();
    @Nullable
    private static RemotePayload.Started session;
    /* The viewer that asked for the session now being connected, to show it in its own window. */
    @Nullable
    private static IRemoteViewer waiting;
    /* Whether the clipboard crosses in the session being started, and in the one on now. */
    private static boolean pendingClipboard = true;
    private static boolean sessionClipboard = true;
    @Nullable
    private static RemotePayload.Refused refused;
    @Nullable
    private static RemotePayload.Targets targets;

    private RemoteBar() {
    }

    /**
     * The session started: the screen shows the far desktop under the bar, or, for a session in a window, the desktop
     * it was connected from opens a window showing the far one.
     */
    public static void started(final RemotePayload.Started payload) {
        session = payload;
        refused = null;
        // A lock heard of while someone else held it is over: the session holding it now is this player's.
        LOCKS.remove(payload.far());
        sessionClipboard = pendingClipboard;
        pendingClipboard = true;
        if (!payload.windowed()) {
            return;
        }
        final DesktopState up = DesktopScreen.current();
        final IHostAddress monitor = up != null ? up.monitorPos() : payload.via();
        // A viewer that shows the session in its own window, as KRDC and Connections do, takes it; else a window opens.
        final IRemoteViewer viewer = waiting;
        waiting = null;
        if (viewer != null && viewer.via().equals(payload.via())) {
            viewer.started(payload, new EmbeddedDesktop(payload.far(), monitor, idOf(payload.osId()),
                    idOf(payload.desktopId()), payload.ramTotalMb(), payload.ramReservedMb(), payload.era(), null));
            return;
        }
        final boolean clipboard = sessionClipboard;
        DesktopRequests.openOn(payload.via(), new OpenRequest.Window(RemoteSessionApp.KEY,
                () -> new RemoteSessionApp(payload, monitor, clipboard)));
    }

    /**
     * {@code viewer} is connecting, and shows the session in its own window once it starts; null for a program that
     * connects and shows none itself, whose session gets a window whoever was connecting before.
     */
    public static void awaitIn(@Nullable final IRemoteViewer viewer) {
        waiting = viewer;
    }

    /** {@code viewer} closed: a session it asked for that still starts is not shown in a window that is gone. */
    static void waitNoMore(final IRemoteViewer viewer) {
        if (waiting == viewer) {
            waiting = null;
        }
    }

    /** Whether the clipboard crosses in the session about to start, as Remote Desktop Connection's options say. */
    public static void shareClipboard(final boolean value) {
        pendingClipboard = value;
    }

    /** Whether the clipboard crosses in the session on now. */
    public static boolean clipboardShared() {
        return sessionClipboard;
    }

    /** A system's or desktop's id as a session names it, the mod's own when it names none. */
    static ResourceLocation idOf(final String id) {
        final ResourceLocation parsed = ResourceLocation.tryParse(id);
        return parsed != null ? parsed : ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "unknown");
    }

    /** The attempt from a computer did not start. */
    public static void refused(final RemotePayload.Refused payload) {
        refused = payload;
        // The viewer that asked waits for nothing now: the next session from there may be another program's.
        if (waiting != null && waiting.via().equals(payload.hostPos())) {
            waiting = null;
        }
    }

    /** The session on now that was connected from the computer at {@code via}, in a window or over the screen. */
    @Nullable
    public static RemotePayload.Started sessionFrom(final IHostAddress via) {
        final RemotePayload.Started now = session;
        return now != null && now.via().equals(via) ? now : null;
    }

    /** The name of the computer at {@code host} itself, as its list of computers to connect to came with it. */
    public static String selfName(final IHostAddress host) {
        final RemotePayload.Targets now = targets;
        return now != null && now.hostPos().equals(host) ? now.self() : "";
    }

    /** The session over the whole screen the screen showing {@code host} is, if it is one. */
    @Nullable
    public static RemotePayload.Started sessionOn(final IHostAddress host) {
        final RemotePayload.Started now = session;
        return now != null && !now.windowed() && now.far().equals(host) ? now : null;
    }

    /**
     * Why the last attempt from {@code host} did not start, once, or null. A window drawn on a monitor's face in the
     * world is never the one that asked: it took the answer from the one that had, which then said nothing.
     */
    @Nullable
    public static Text takeRefusal(final IHostAddress host) {
        final RemotePayload.Refused now = refused;
        if (now == null || !now.hostPos().equals(host) || OffscreenDesktop.drawingFace()) {
            return null;
        }
        refused = null;
        return now.why();
    }

    /**
     * The session {@code which} ended. Only that one: a window left from a session before this one, closed now, must
     * not take the bar and its Disconnect off the session over the screen.
     */
    public static void ended(final RemotePayload.Started which) {
        if (session == which) {
            session = null;
        }
    }

    /**
     * Someone signed in at the far computer's monitor, which ended the session: a window showing it closes; over the
     * whole screen the server has brought the player back already.
     */
    public static void endedThere(final RemotePayload.Ended payload) {
        TeamPeekerFilesApp.endedThere(payload.far());
        final RemotePayload.Started now = session;
        if (now != null && now.far().equals(payload.far())) {
            session = null;
            if (now.windowed()) {
                DesktopRequests.closeOn(now.via(), RemoteSessionApp.KEY);
                RemoteViewers.endedThere(payload.far());
            }
        }
    }

    /** How the monitor of a computer stands, as the server says it to whoever is at it. */
    public static void lock(final RemotePayload.Lock payload) {
        if (payload.locked()) {
            LOCKS.put(payload.far(), payload);
        } else {
            LOCKS.remove(payload.far());
        }
    }

    /** The session locking the monitor of the computer at {@code host}, or null when it is free. */
    @Nullable
    public static RemotePayload.Lock lockOn(final IHostAddress host) {
        return LOCKS.get(host);
    }

    /** Forgets every lock and the session, as the player leaves a world. */
    public static void forgetAll() {
        LOCKS.clear();
        session = null;
        refused = null;
        targets = null;
        waiting = null;
    }

    /**
     * Asks the computer at {@code host} which computers it can connect to, for a window just made. One made for a
     * monitor's face in the world asks nothing: the machine answers that to nobody but the player at its screen.
     */
    static void askTargets(final IHostAddress host) {
        if (!OffscreenDesktop.drawingFace()) {
            PacketDistributor.sendToServer(new RemotePayload.TargetsAsk(host));
        }
    }

    /** The computers to connect to from a computer came. */
    public static void targets(final RemotePayload.Targets payload) {
        targets = payload;
    }

    /** The computers to connect to from {@code host}, as last heard, or none. */
    public static List<RemotePayload.Target> targetsOf(final IHostAddress host) {
        final RemotePayload.Targets now = targets;
        return now != null && now.hostPos().equals(host) ? now.targets() : List.of();
    }
}
