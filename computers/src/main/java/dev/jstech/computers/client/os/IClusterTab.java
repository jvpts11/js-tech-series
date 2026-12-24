/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.SupercomputerAppReplyPayload;
import dev.jstech.core.text.TextKey;

/** One of the Cluster Manager's tabs: what it is called, what it asks its computer, and how it draws. */
interface IClusterTab {

    /** Its name on the strip. */
    TextKey name();

    /** The player went to it on the strip: what it said of something tried before is over. */
    default void opened() {
    }

    /** Asks the computer for what it shows, each second while it is shown. */
    void ask();

    /** Whether the answer to {@code action} is for it. */
    boolean takes(int action);

    /** What its computer answered it. */
    void accept(SupercomputerAppReplyPayload reply);

    /** Draws its body, under the strip and over the status line, in a window {@code width} by {@code height}. */
    void render(ClusterKit kit, int width, int height);

    /** The status line's left words. */
    String statusLeft();

    /** The status line's right words. */
    String statusRight();

    /** Moves its list by the wheel; whether it took it. */
    default boolean scroll(final double delta) {
        return false;
    }

    /** Whether it draws its whole body; the Inventory leaves the right to the cluster views when one is chosen. */
    default boolean drawsWholeBody() {
        return true;
    }
}
