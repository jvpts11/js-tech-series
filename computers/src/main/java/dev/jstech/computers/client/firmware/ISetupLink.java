/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.firmware;

import dev.jstech.computers.operation.payload.FirmwareStatePayload;

/** What a firmware setup asks of the machine it sets up, and of the screen it is on. */
public interface ISetupLink {

    /** Asks the machine for one of the firmware's actions, about {@code ref} and {@code target}. */
    void act(int action, long ref, int target);

    /** Asks for an action on the medium of a boot entry. */
    void onMedium(int action, FirmwareStatePayload.Entry medium, int target);

    /** Asks the network's Mirror for the systems it serves, whose menu opens over the setup when it answers. */
    void askNetwork();

    /** Leaves the setup, changing nothing. */
    void leave();
}
