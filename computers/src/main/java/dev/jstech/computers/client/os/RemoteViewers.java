/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

/** The viewers open now that show a remote session in their own window, to be told when one ends at its far end. */
final class RemoteViewers {

    private static final Set<IRemoteViewer> OPEN = Collections.newSetFromMap(new WeakHashMap<>());

    private RemoteViewers() {
    }

    static void add(final IRemoteViewer viewer) {
        OPEN.add(viewer);
    }

    static void remove(final IRemoteViewer viewer) {
        OPEN.remove(viewer);
    }

    /** The session to the computer at {@code far} was ended there: the viewer showing it lets it go. */
    static void endedThere(final IHostAddress far) {
        for (final IRemoteViewer viewer : List.copyOf(OPEN)) {
            final RemoteView view = viewer.view();
            if (view != null && view.session().far().equals(far)) {
                viewer.endedThere();
            }
        }
    }
}
