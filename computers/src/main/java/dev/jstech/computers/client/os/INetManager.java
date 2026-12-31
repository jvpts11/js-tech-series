/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.OperationRecord;
import org.jetbrains.annotations.Nullable;

/** What the Network Manager's window does for its pages. */
interface INetManager {

    /** Opens that page. */
    void go(NetPage page);

    /** Opens the page of the network's certificates. */
    void showCertificates();

    /** Asks for the network's name. */
    void rename();

    /** Shows an Operation whole, with its steps. */
    void detail(OperationRecord operation);

    /** Stops an Operation in flight. */
    void cancel(OperationRecord operation);

    /** Opens the desktop of the machine {@code id} in a window of this one. */
    void connect(String id);

    /** Asks for the name of the machine {@code id}. */
    void renameMachine(String id);

    /** Shows the machine {@code id} on the Map. */
    void onTheMap(String id);

    /** Opens the page of addresses with the machine {@code id} picked. */
    void address(String id);

    /** Starts or stops a service on the machine {@code id}. */
    void service(String id, String program, boolean run);

    /** Shows the machine {@code id} part by part on a holographic monitor, or the Map again for null. */
    void showParts(@Nullable String id);

    /** The machine shown part by part, by its id, or null for none. */
    @Nullable
    String partsShown();
}
