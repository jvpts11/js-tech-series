/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.network;

import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.jstechseries.operation.OperationStatus;
import dev.jstech.core.text.Text;
import java.util.Optional;
import java.util.UUID;

/** An Operation asked of a network, for as long as it is of interest to whoever asked. */
public interface IAskedOperation {

    /** Its id, the one the network's Operations log and screens show it by. */
    UUID id();

    /** Where it has got to. */
    OperationStatus status();

    /** How much was asked for. */
    long requested();

    /** How much of it is done so far. */
    long done();

    /** Whether it is over, however it ended. */
    boolean over();

    /** Why it did not do all it was asked, as the log says it; empty while it runs and for one that did. */
    Optional<Text> why();

    /** Has the network do it before or after what waits beside it. */
    void prioritize(OperationPriority priority);

    /** Stops it: what it holds goes back where it was, and the log shows it as discarded. */
    void cancel();
}
