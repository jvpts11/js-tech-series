/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.slurry;

import dev.jstech.core.uuid.NetworkUuid;
import net.minecraft.server.level.ServerLevel;

/**
 * What a kind of job does with its work: told as it goes, so a picture can come in layer by layer, and told when it
 * is done, so what it made goes where its kind puts it (the forecast, the TOP500, the survey's image, the query's
 * answer). Declared once per kind with {@link Slurry#work}.
 */
public interface ISlurryWork {

    /** {@code job} has moved on; by default nothing is said of it until it is done. */
    default void progressed(final ServerLevel level, final NetworkUuid network, final SlurryJob job) {
    }

    /** {@code job} is done: what it made is put where its kind keeps it. */
    void finished(ServerLevel level, NetworkUuid network, SlurryJob job);

    /** {@code job} was cancelled or failed: what it began is let go; by default there is nothing to let go. */
    default void dropped(final ServerLevel level, final NetworkUuid network, final SlurryJob job) {
    }
}
