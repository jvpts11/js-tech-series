/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.firmware;

import dev.jstech.computers.client.os.SharedFields;
import dev.jstech.computers.operation.payload.firmware.FirmwareListingPayload;
import dev.jstech.core.text.TextKey;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * One age's firmware setup as it is seen: how each of its pages is painted, which pages it has, and the function keys
 * that age gave them. What the setup knows and does is {@link Setup}'s, the same for every one of them.
 */
public interface ISetupFace {

    /** Paints the page the setup is on over the whole glass. */
    void paint(SetupCanvas canvas, Setup setup);

    /** The pages, in the order Tab goes through them; the first is the one the setup opens on. */
    List<SetupPage> pages();

    /** The menu the home page is, column after column; empty when the home page is the boot devices instead. */
    default List<List<Item>> menu() {
        return List.of();
    }

    /** Whether leaving a page goes back to the home page rather than out of the setup. */
    default boolean backHome() {
        return false;
    }

    /** What the tuning page's third button does, after saving and loading the defaults. */
    default Extra extra() {
        return Extra.NONE;
    }

    /** Whether the tuning page offers the kept settings as a row of its own. */
    default boolean keepsProfile() {
        return false;
    }

    /** Takes one of the function keys of this age's firmware; whether it was one. */
    default boolean key(final int key, final Setup setup) {
        return false;
    }

    /** How large a point of its own is on the glass: one, but on a face laid out on a finer glass than this. */
    default float scale() {
        return 1.0f;
    }

    /** Takes a letter typed at it; whether it had a use for it. Only a maker's prompt has. */
    default boolean typed(final char letter, final Setup setup) {
        return false;
    }

    /** Declares what is typed and chosen on it that {@link Setup} does not keep, which everybody at it sees alike. */
    default void shares(final SharedFields fields) {
    }

    /** The machine has said again what it holds. */
    default void told(final Setup setup) {
    }

    /** The folder of a disk that was asked for has come, on a firmware that lists them. */
    default void listed(final List<FirmwareListingPayload.Line> files, final Setup setup) {
    }

    /**
     * Paints the machine testing itself, {@code elapsed} of {@code total} ticks into it, on a maker's firmware, whose
     * self-test is the setup's own screen still coming up.
     */
    default void paintStart(final SetupCanvas canvas, final Setup setup, final int elapsed, final int total) {
        paint(canvas, setup);
    }

    /** The colours the list of systems from the network is painted in, or null when the card's own agent paints it. */
    @Nullable
    NetColours network();

    /** One line of a home menu. */
    record Item(TextKey name, SetupCommand command) {
    }

    /** What a tuning page's third button is for. */
    enum Extra {
        /** There is no third button. */
        NONE,
        /** Puts back what the machine runs at now. */
        UNDO,
        /** Keeps the settings on the page for another day. */
        KEEP,
        /** Lets the board find the best settings itself. */
        BEST
    }

    /**
     * The network list's colours: the ground, a row, the chosen row, its accent and what is written on it, the text
     * and the quiet lines.
     */
    record NetColours(int ground, int row, int chosen, int accent, int onAccent, int text, int dim) {
    }
}
