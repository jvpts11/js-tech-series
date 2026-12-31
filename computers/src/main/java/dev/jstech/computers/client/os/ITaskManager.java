/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import java.util.List;
import org.jetbrains.annotations.Nullable;

/** A task manager's window as a test or another program finds its way in it, whichever system's it is. */
public interface ITaskManager {

    /** The middle of the picker of page {@code index} (a tab, an entry of a rail), or null when it is not drawn. */
    int @Nullable [] pageCentre(int index);

    /** The page in front, counted from nought. */
    int page();

    /** What the list in front reads, top to bottom. */
    List<String> rowLabels();

    /** Where a press picks the row of that name, or null when it is not in sight. */
    int @Nullable [] rowPoint(String label);

    /** The middle of the button that ends what is picked, or null when the page has none. */
    int @Nullable [] endPoint();

    /** Whether the machine's graphics have been read. */
    boolean showsGraphics();
}
