/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * What the last frame of a window drew that a click answers to: each with where it stands and what pressing it does,
 * so what is pressed is always what was seen. The latest drawn is on top.
 */
final class TaskHits {

    private final List<Hit> drawn = new ArrayList<>();
    /** The box everything noted now is cut to, as {left, top, right, bottom}; null for the whole window. */
    private int @Nullable [] within;

    /** A frame begins: nothing of the last one answers any more. */
    void clear() {
        this.drawn.clear();
        this.within = null;
    }

    /** What is noted from here on answers inside that box alone, as what is drawn in a part that scrolls does. */
    void cutTo(final int x, final int y, final int w, final int h) {
        this.within = new int[] {x, y, x + w, y + h};
    }

    /** What is noted from here on answers wherever it stands. */
    void uncut() {
        this.within = null;
    }

    void add(final String id, final int x, final int y, final int w, final int h, final Runnable pressed) {
        this.add(id, x, y, w, h, pressed, null);
    }

    /** The same, with what the right button does. */
    void add(final String id, final int x, final int y, final int w, final int h, final Runnable pressed,
             @Nullable final Runnable right) {
        final int[] cut = this.within;
        if (cut == null) {
            this.drawn.add(new Hit(id, x, y, w, h, pressed, right));
            return;
        }
        final int left = Math.max(x, cut[0]);
        final int top = Math.max(y, cut[1]);
        final int wide = Math.min(x + w, cut[2]) - left;
        final int tall = Math.min(y + h, cut[3]) - top;
        if (wide > 0 && tall > 0) {
            this.drawn.add(new Hit(id, left, top, wide, tall, pressed, right));
        }
    }

    /** A press at the point; whether anything took it. */
    boolean press(final double mx, final double my, final int button) {
        for (int i = this.drawn.size() - 1; i >= 0; i--) {
            final Hit hit = this.drawn.get(i);
            if (mx < hit.x || mx >= hit.x + hit.w || my < hit.y || my >= hit.y + hit.h) {
                continue;
            }
            final Runnable does = button == 1 ? hit.right : hit.pressed;
            if (does != null) {
                does.run();
            }
            return true;
        }
        return false;
    }

    /** Does what a press on what was drawn under that name does, for a key that stands for it; whether it was there. */
    boolean run(final String id) {
        for (int i = this.drawn.size() - 1; i >= 0; i--) {
            final Hit hit = this.drawn.get(i);
            if (hit.id.equals(id)) {
                hit.pressed.run();
                return true;
            }
        }
        return false;
    }

    /** Whether something that answers a press was drawn at that point. */
    boolean on(final double mx, final double my) {
        return this.drawn.stream().anyMatch(hit -> mx >= hit.x && mx < hit.x + hit.w && my >= hit.y
                && my < hit.y + hit.h);
    }

    /** The middle of what was drawn under that name, or null when the last frame drew none. */
    int @Nullable [] centre(final String id) {
        final int[] box = this.box(id);
        return box == null ? null : new int[] {box[0] + box[2] / 2, box[1] + box[3] / 2};
    }

    /** Where what was drawn under that name stands, as x, y, width and height, or null when nothing was. */
    int @Nullable [] box(final String id) {
        for (int i = this.drawn.size() - 1; i >= 0; i--) {
            final Hit hit = this.drawn.get(i);
            if (hit.id.equals(id)) {
                return new int[] {hit.x, hit.y, hit.w, hit.h};
            }
        }
        return null;
    }

    private record Hit(String id, int x, int y, int w, int h, Runnable pressed, @Nullable Runnable right) {
    }
}
