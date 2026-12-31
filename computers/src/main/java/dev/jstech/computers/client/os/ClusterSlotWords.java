/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.blockentity.HbwInterfaceBlockEntity;
import dev.jstech.core.text.TextKey;

/**
 * What the Cluster Manager's map says of the node in each slot, by the code its HBW Interface gives it. A node that
 * works has the first of the codes that count for crafts or one past it, by its coprocessor's model, and is told to be
 * online whichever that is.
 */
final class ClusterSlotWords {

    private ClusterSlotWords() {
    }

    /** The word for the node of {@code code}. */
    static TextKey of(final int code) {
        return switch (code) {
            case HbwInterfaceBlockEntity.SLOT_IN_JOB -> ClusterManagerTexts.IN_A_JOB;
            case HbwInterfaceBlockEntity.SLOT_OFFLINE -> ClusterManagerTexts.BAY_OFF;
            case HbwInterfaceBlockEntity.SLOT_UNDER_RATED -> ClusterManagerTexts.RATING_LOW;
            case HbwInterfaceBlockEntity.SLOT_EMPTY -> ClusterManagerTexts.NO_PHI_CARD;
            case HbwInterfaceBlockEntity.SLOT_NO_NODE -> ClusterManagerTexts.SLOT_NO_NODE;
            default -> ClusterManagerTexts.ONLINE;
        };
    }

    /** Whether the node of {@code code} gives its slot's crafts now. */
    static boolean countsForCrafts(final int code) {
        return code >= HbwInterfaceBlockEntity.SLOT_OK_BASE && code != HbwInterfaceBlockEntity.SLOT_IN_JOB;
    }
}
