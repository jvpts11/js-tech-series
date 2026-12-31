/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.monitor;

import dev.jstech.computers.operation.payload.NetworkMapPayload;
import dev.jstech.core.text.TextKey;
import java.util.function.ToIntFunction;

/**
 * The groups a machine's parts are drawn out of their seats in, on a Holographic Monitor: the board; the processors;
 * the memory; the cards; the disks; the power supply. How many there are of each is what the network tells of the
 * machine, wherever it stands and whatever holds it.
 */
enum PartGroup {
    BOARD(PartsTexts.BOARD, NetworkMapPayload.Parts::boards),
    PROCESSORS(PartsTexts.PROCESSORS, NetworkMapPayload.Parts::processors),
    MEMORY(PartsTexts.MEMORY, NetworkMapPayload.Parts::memory),
    CARDS(PartsTexts.CARDS, NetworkMapPayload.Parts::cards),
    DISKS(PartsTexts.DISKS, NetworkMapPayload.Parts::disks),
    POWER(PartsTexts.POWER, NetworkMapPayload.Parts::supplies);

    private final TextKey words;
    private final ToIntFunction<NetworkMapPayload.Parts> count;

    PartGroup(final TextKey words, final ToIntFunction<NetworkMapPayload.Parts> count) {
        this.words = words;
        this.count = count;
    }

    /** What the group is called. */
    TextKey words() {
        return this.words;
    }

    /** How many of the group's parts the machine holds. */
    int installed(final NetworkMapPayload.Parts parts) {
        return this.count.applyAsInt(parts);
    }
}
