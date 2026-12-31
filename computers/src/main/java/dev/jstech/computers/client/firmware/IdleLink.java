/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.firmware;

import dev.jstech.computers.operation.payload.FirmwareStatePayload;

/** The link of a setup that is only looked at, as a machine testing itself shows it: it asks nothing of anybody. */
public final class IdleLink implements ISetupLink {

    @Override
    public void act(final int action, final long ref, final int target) {
    }

    @Override
    public void onMedium(final int action, final FirmwareStatePayload.Entry medium, final int target) {
    }

    @Override
    public void onSystem(final int action, final FirmwareStatePayload.Entry disk) {
    }

    @Override
    public void list(final int slot, final String folder) {
    }

    @Override
    public void switchOff() {
    }

    @Override
    public void askNetwork() {
    }

    @Override
    public void leave() {
    }
}
