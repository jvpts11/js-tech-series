/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.UiWindowPayload;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * What other screens and programs have asked of the desktop since the last frame: things to open, windows a machine's
 * own programs have opened or closed, and windows the Task Manager has ended.
 *
 * <p>They arrive as requests rather than as calls because whoever asks is usually not on the render thread and often
 * is not a screen at all. The desktop that is up carries them out once at the top of a frame, which is what keeps a
 * window from being opened halfway through the frame that draws it. Each request belongs to the machine it was asked
 * of, so a remote session's desktop in a window and the desktop around it each carry out only their own.
 */
final class DesktopRequests {

    /** What was asked to be opened, in the order it was asked. */
    private static final List<Pending<OpenRequest>> OPEN = new ArrayList<>();
    /**
     * The windows the machine says its Σ# programs have open. A program's window is the machine's, not this screen's:
     * it is opened when the machine first mentions it, redrawn whenever the machine sends it again, and taken away
     * when the machine says it is gone.
     */
    private static final List<Pending<UiWindowPayload>> WINDOWS = new ArrayList<>();
    /** The programs whose windows were asked to end, by key or by name. */
    private static final List<Pending<String>> CLOSE = new ArrayList<>();

    private DesktopRequests() {
    }

    /**
     * Asks the desktop that is up to open {@code request}. With none up there is no machine to ask, and the request
     * goes nowhere: kept for later, it would be carried out on whichever computer the player looked at next.
     */
    static void open(final OpenRequest request) {
        final IHostAddress up = asking();
        if (up != null) {
            OPEN.add(new Pending<>(up, request));
        }
    }

    /** Asks the desktop of the machine at {@code host}, whichever desktop is up, to open {@code request}. */
    static void openOn(final IHostAddress host, final OpenRequest request) {
        OPEN.add(new Pending<>(host, request));
    }

    static void window(final UiWindowPayload payload) {
        WINDOWS.add(new Pending<>(payload.hostPos(), payload));
    }

    /** Asks the desktop that is up to end a window by its key; with none up, it goes nowhere. */
    static void close(final String key) {
        final IHostAddress up = asking();
        if (up != null) {
            CLOSE.add(new Pending<>(up, key));
        }
    }

    /** Asks the desktop of the machine at {@code host}, whichever desktop is up, to end a window by its key. */
    static void closeOn(final IHostAddress host, final String key) {
        CLOSE.add(new Pending<>(host, key));
    }

    /** Drops every request that never found a desktop, as the player leaves a world. */
    static void forgetAll() {
        OPEN.clear();
        WINDOWS.clear();
        CLOSE.clear();
    }

    /**
     * Carries out on {@code desktop} every request of its machine. Each list is taken before it is worked through, so
     * a request made while carrying one out waits for the next frame instead of changing the list underneath.
     */
    static void drain(final DesktopState desktop) {
        final ProgramOpener opener = desktop.opener();
        for (final UiWindowPayload payload : take(WINDOWS, desktop.host())) {
            opener.acceptProgramWindow(payload);
        }
        for (final OpenRequest request : take(OPEN, desktop.host())) {
            opener.open(request);
        }
        /*
         * A request to end a program's window closes the newest of that program, so ending a program that is open
         * more than once closes the one on top rather than the oldest copy of it.
         */
        for (final String asked : take(CLOSE, desktop.host())) {
            desktop.wm().askCloseNewest(desktop.keyFor(asked));
        }
    }

    /**
     * Drops the requests of every machine but {@code shown}, the ones whose desktops are up: a request of a machine no
     * desktop shows any more would otherwise wait for good.
     */
    static void dropAllBut(final List<IHostAddress> shown) {
        OPEN.removeIf(request -> !shown.contains(request.host()));
        WINDOWS.removeIf(request -> !shown.contains(request.host()));
        CLOSE.removeIf(request -> !shown.contains(request.host()));
    }

    /* The machine whose desktop is up as a request is made: the one asked of; none while no desktop is up. */
    @Nullable
    private static IHostAddress asking() {
        final DesktopState up = DesktopScreen.current();
        return up == null ? null : up.host();
    }

    /* The requests of {@code host}, taken off the list. */
    private static <T> List<T> take(final List<Pending<T>> pending, final IHostAddress host) {
        if (pending.isEmpty()) {
            return List.of();
        }
        final List<T> now = new ArrayList<>();
        pending.removeIf(request -> {
            if (request.host().equals(host)) {
                now.add(request.value());
                return true;
            }
            return false;
        });
        return now;
    }

    /** A request and the machine it was asked of. */
    private record Pending<T>(IHostAddress host, T value) {
    }
}
