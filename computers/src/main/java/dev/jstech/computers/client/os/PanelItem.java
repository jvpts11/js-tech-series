/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

/**
 * Something on a contraption's panel, as it is kept: a thing aboard, and whether it is worked as a switch or by how
 * much.
 */
record PanelItem(String id, boolean flips) {

    private static final String SWITCH = "|switch";

    static PanelItem of(final String kept) {
        return kept.endsWith(SWITCH) ? new PanelItem(kept.substring(0, kept.length() - SWITCH.length()), true)
                : new PanelItem(kept, false);
    }

    String kept() {
        return this.flips ? this.id + SWITCH : this.id;
    }

    PanelItem turned() {
        return new PanelItem(this.id, !this.flips);
    }
}
