/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.layout.UiLayout;
import dev.jstech.computers.operation.payload.UiWindowPayload;
import dev.jstech.computers.vm.program.UiWidgets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * What stands in the window of a player's program told in words, for whoever reads a window rather than sees it: each
 * thing by the name its program gives its kind, its place in the window, and what it says or holds. A thing that has no
 * room, or that sticks out of the window, is said to be so, since that is what a look at the window would tell first.
 */
final class SigmaWords {

    private static final int MOST_ROWS = 40;
    private static final int MOST_TEXT = 2_000;

    private SigmaWords() {
    }

    /**
     * Those words.
     *
     * @param where the place of each thing on the desktop, by its number; one without a place is not on show
     * @param room  the place of the window's content on the desktop
     */
    static List<String> of(final UiWindowPayload window, final Map<Long, UiLayout.Rect> where,
                           final UiLayout.Rect room) {
        final List<String> out = new ArrayList<>();
        for (final UiWindowPayload.Widget widget : window.widgets()) {
            final UiLayout.Rect rect = where.get(widget.id());
            if (rect == null || !widget.shows()) {
                continue;
            }
            out.add(widget.kind() + " at " + (rect.x() - room.x()) + "," + (rect.y() - room.y()) + ", " + rect.w()
                    + " by " + rect.h() + said(widget) + room(rect, room));
            rows(widget, out);
        }
        return out;
    }

    private static String said(final UiWindowPayload.Widget widget) {
        final String text = widget.text().length() <= MOST_TEXT ? widget.text()
                : widget.text().substring(0, MOST_TEXT) + "...";
        final String drawn = widget.kind().equals(UiWidgets.CANVAS) ? ", " + widget.drawing().size() + " things drawn"
                : "";
        return drawn + (text.isEmpty() ? "" : ", says \"" + text.replace("\n", "\\n") + "\"")
                + (widget.ticked() ? ", ticked" : "") + (widget.answers() ? "" : ", greyed out");
    }

    private static String room(final UiLayout.Rect rect, final UiLayout.Rect room) {
        if (rect.w() <= 0 || rect.h() <= 0) {
            return " (it has no room, so nothing of it is seen)";
        }
        return rect.x() < room.x() || rect.y() < room.y() || rect.x() + rect.w() > room.x() + room.w()
                || rect.y() + rect.h() > room.y() + room.h() ? " (part of it is past the window's edge)" : "";
    }

    private static void rows(final UiWindowPayload.Widget widget, final List<String> out) {
        final boolean sheet = widget.kind().equals(UiWidgets.TEXT_GRID);
        for (int row = 0; row < Math.min(MOST_ROWS, widget.rows().size()); row++) {
            // The other half of a sheet's row is its colours, a letter each, which say nothing to read.
            final String beside = sheet || row >= widget.details().size() || widget.details().get(row).isEmpty() ? ""
                    : "  |  " + widget.details().get(row);
            out.add("  " + widget.rows().get(row).stripTrailing() + beside);
        }
        if (widget.rows().size() > MOST_ROWS) {
            out.add("  (" + (widget.rows().size() - MOST_ROWS) + " more rows)");
        }
    }
}
