/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.gui.component;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.UnaryOperator;
import org.jetbrains.annotations.ApiStatus;

/**
 * What a person sees in a panel and everything in it, component by component: written down to be kept, or sent to
 * somebody else who has the same window in front of them, and shown again there ({@link UiComponent#shownState}). A
 * program built of components shares its insides with this and no word of its own.
 *
 * <p>Each component goes by its place among its panel's and by its kind, so a panel laid out otherwise by then, on
 * another tab or in another version, simply finds nothing for what is not where it was.
 */
@ApiStatus.Experimental
public final class ShownStates {

    private static final char STEP = '.';
    private static final char KIND = ':';

    private ShownStates() {
    }

    /** Hands {@code out} what each component of {@code root} has to tell, by the component's name in it. */
    public static void tell(final Panel root, final BiConsumer<String, String> out) {
        tell(root, "", out);
    }

    /**
     * Has each component of {@code root} show what {@code told} gives for its name, null for one nothing is told of.
     * One that shows it already is left alone.
     */
    public static void show(final Panel root, final UnaryOperator<String> told) {
        show(root, "", told);
    }

    private static void tell(final Panel panel, final String path, final BiConsumer<String, String> out) {
        final List<UiComponent> children = panel.children();
        for (int i = 0; i < children.size(); i++) {
            final UiComponent child = children.get(i);
            final String state = child.shownState();
            if (state != null) {
                out.accept(path + i + KIND + child.getClass().getSimpleName(), state);
            }
            if (child instanceof Panel inner && !inner.speaksForItsOwn()) {
                tell(inner, path + i + STEP, out);
            }
        }
    }

    private static void show(final Panel panel, final String path, final UnaryOperator<String> told) {
        // Counted afresh at each step: what one component shows may have its panel laid out anew.
        for (int i = 0; i < panel.children().size(); i++) {
            final UiComponent child = panel.children().get(i);
            final String had = child.shownState();
            if (had != null) {
                final String state = told.apply(path + i + KIND + child.getClass().getSimpleName());
                if (state != null && !state.equals(had)) {
                    child.showState(state);
                }
            }
            if (child instanceof Panel inner && !inner.speaksForItsOwn()) {
                show(inner, path + i + STEP, told);
            }
        }
    }
}
