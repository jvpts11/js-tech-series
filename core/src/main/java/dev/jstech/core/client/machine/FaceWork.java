/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.machine;

import dev.jstech.core.machine.WorkChannels;
import dev.jstech.core.model.WorkStages.Stage;
import java.util.Objects;
import org.jetbrains.annotations.ApiStatus;

/**
 * What a machine's face shows of its work at a moment.
 *
 * @param stage    the stage its model is in
 * @param time     how far into it, in seconds of the stage's own
 * @param once     the same for what of a job goes by once, not round and round; the same number for a loop
 * @param done     how much of the work is done, from 0 to 1, which its lamps climb to
 * @param channels what goes through it
 */
@ApiStatus.Experimental
public record FaceWork(Stage stage, double time, double once, double done, WorkChannels channels) {

    /** A machine at rest. */
    public static final FaceWork REST = new FaceWork(Stage.REST, 0, 0, 0, WorkChannels.NONE);

    public FaceWork {
        Objects.requireNonNull(stage, "stage");
        Objects.requireNonNull(channels, "channels");
    }

    /** One of a loop, {@code time} seconds into {@code stage}. */
    public static FaceWork of(final Stage stage, final double time, final double done, final WorkChannels channels) {
        return new FaceWork(stage, time, time, done, channels);
    }
}
