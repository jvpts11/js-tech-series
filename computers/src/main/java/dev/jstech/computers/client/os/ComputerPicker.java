/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.ScrollBar;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiComponent;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

/**
 * A computer picker (computers/docs/design/internet.md): the computer chosen, which opens the list of the network's
 * computers over everything under it, each by the name people gave it, with its full name and its address smaller
 * under it. Typed while it is open, letters narrow the list to the computers whose name, hostname or address holds
 * them; a click on one chooses it and closes the list, as Escape or a click outside closes it as it was.
 */
@TextHolder
final class ComputerPicker extends UiComponent {

    private final Supplier<List<Choice>> choices;
    private final IntSupplier chosen;
    private final IntConsumer onChoose;
    private boolean open;
    private int scroll;
    private String query = "";
    /* The computers as last read, once a frame, and the places of those the search leaves, found again on a change. */
    private List<Choice> all = List.of();
    private List<Integer> shown = List.of();

    /** How tall a computer's two lines are in the open list. */
    static final int ROW = 18;
    /** The most computers the open list shows at once. */
    static final int MOST_ROWS = 5;
    /** How many lines the hint under the list may take before it is cut. */
    private static final int HINT_LINES = 2;
    private static final int HINT_LINE_H = 8;
    private static final String DETAIL_GAP = "   ";
    private static final TextKey HINT = TextKey.of("jsc.picker.hint",
            "Type to search by the name, the hostname or the address.");
    private static final TextKey SEARCHING = TextKey.of("jsc.picker.searching", "Search: %s");
    private static final TextKey NONE = TextKey.of("jsc.picker.none", "No computer here answers to %s.");

    /**
     * One computer the picker lists.
     *
     * @param name    the name people see: the one a player gave it, else what it is
     * @param fqdn    its full name on the network, empty when the network does not know it
     * @param address its address, empty when it holds none
     * @param caption what the closed picker says while it is chosen ({@code "Steve's PC  (this computer)"})
     */
    record Choice(String name, String fqdn, String address, String caption) {

        /** A computer the closed picker shows by its name. */
        Choice(final String name, final String fqdn, final String address) {
            this(name, fqdn, address, name);
        }

        /** Its full name and its address, as the list shows them under its name. */
        String detail() {
            return fqdn.isEmpty() ? address : address.isEmpty() ? fqdn : fqdn + DETAIL_GAP + address;
        }

        /* Whether {@code query}, in lower case, is in its name, its full name or its address. */
        boolean matches(final String query) {
            return query.isEmpty() || name.toLowerCase(Locale.ROOT).contains(query)
                    || fqdn.toLowerCase(Locale.ROOT).contains(query) || address.contains(query);
        }
    }

    /**
     * @param choices  the computers it lists, read every frame
     * @param chosen   which is chosen now
     * @param onChoose what is done when another is chosen
     */
    ComputerPicker(final Supplier<List<Choice>> choices, final IntSupplier chosen, final IntConsumer onChoose) {
        this.choices = Objects.requireNonNull(choices, "choices");
        this.chosen = Objects.requireNonNull(chosen, "chosen");
        this.onChoose = Objects.requireNonNull(onChoose, "onChoose");
    }

    @Override
    public boolean focusable() {
        return true;
    }

    @Override
    public boolean takesTyping() {
        return open;
    }

    @Override
    public void render(final GuiGraphics g, final UiContext ctx) {
        read();
        final int now = chosen.getAsInt();
        final String shown = now >= 0 && now < all.size() ? all.get(now).caption() : "";
        ctx.skin().dropdown(g, ctx.font(), x(), y(), width(), height(), shown, open, hovered(ctx) || isFocused());
        if (!enabled()) {
            Draw.disabled(g, x(), y(), width(), height());
        }
    }

    @Override
    public boolean overlayOpen() {
        return open;
    }

    @Override
    public boolean overlayContains(final double mx, final double my) {
        return contains(mx, my) || mx >= x() && mx < right() && my >= listTop() && my < listTop() + listHeight();
    }

    @Override
    public void renderOverlay(final GuiGraphics g, final UiContext ctx) {
        final int top = listTop();
        ctx.skin().listPopup(g, x(), top, width(), listHeight());
        final int now = chosen.getAsInt();
        for (int row = 0; row < shownRows(); row++) {
            final int index = shown.get(scroll + row);
            final Choice choice = all.get(index);
            final int ry = top + 2 + row * ROW;
            if (ctx.over(x() + 1, ry - 1, width() - 2, ROW)) {
                g.fill(x() + 1, ry - 1, right() - 1, ry - 1 + ROW, ctx.skin().listHover());
            }
            ctx.skin().drawText(g, ctx.font(), Texts.trim(ctx.font(), choice.name(), width() - 10), x() + 5, ry + 1,
                    ctx.skin().popupText(index == now));
            Texts.small(g, ctx.font(), detailFitting(ctx.font(), choice, Texts.smallFits(width() - 10)), x() + 5,
                    ry + 10, ctx.skin().dim());
        }
        ScrollBar.beside(g, ctx.skin(), right() - 1, top + 1, MOST_ROWS * ROW, scroll, MOST_ROWS, shown.size(),
                to -> scroll = to);
        // Under the computers, what typing does, or what is being looked for.
        int hintY = top + 3 + shownRows() * ROW;
        for (final String line : hintLines(ctx.font())) {
            Texts.small(g, ctx.font(), line, x() + 5, hintY, ctx.skin().dim());
            hintY += HINT_LINE_H;
        }
    }

    @Override
    public void closeOverlay() {
        open = false;
        search("");
    }

    @Override
    public boolean mouseClicked(final double mx, final double my, final int button) {
        if (button != 0) {
            return false;
        }
        if (open && my >= listTop()) {
            final int row = (int) ((my - listTop() - 1) / ROW);
            if (row >= 0 && row < shownRows()) {
                onChoose.accept(shown.get(scroll + row));
                closeOverlay();
            }
            return true;
        }
        open = !open;
        search("");
        return true;
    }

    @Override
    public boolean mouseScrolled(final double mx, final double my, final double delta) {
        if (!open) {
            return false;
        }
        scroll = Math.max(0, Math.min(shown.size() - MOST_ROWS, scroll - (int) Math.signum(delta)));
        return true;
    }

    @Override
    public boolean charTyped(final char c) {
        if (!open || c < ' ') {
            return false;
        }
        search(query + Character.toLowerCase(c));
        return true;
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (open && key == GLFW.GLFW_KEY_BACKSPACE && !query.isEmpty()) {
            search(query.substring(0, query.length() - 1));
            return true;
        }
        if (open && key == GLFW.GLFW_KEY_ESCAPE) {
            closeOverlay();
            return true;
        }
        if (open && key == GLFW.GLFW_KEY_ENTER) {
            // Enter takes the first computer the list shows, as a list narrowed to one is meant to be taken.
            if (!shown.isEmpty()) {
                onChoose.accept(shown.get(scroll));
            }
            closeOverlay();
            return true;
        }
        if (!open && (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_SPACE)) {
            open = true;
            return true;
        }
        return false;
    }

    /** Whether the list is open. */
    boolean isOpen() {
        return open;
    }

    // what the client tests read and click

    /** The names of the computers the open list shows now, narrowed by what was typed. */
    List<String> shownNames() {
        read();
        final List<String> out = new ArrayList<>();
        for (final int index : shown) {
            out.add(all.get(index).name());
        }
        return out;
    }

    /** Where the open list's row of the computer named {@code name} is, or zeros when it shows none. */
    int[] rowCenter(final String name) {
        read();
        for (int row = 0; row < shownRows(); row++) {
            if (all.get(shown.get(scroll + row)).name().equals(name)) {
                return new int[] {x() + width() / 2, listTop() + 2 + row * ROW + ROW / 2};
            }
        }
        return new int[] {0, 0};
    }

    /*
     * Its full name and address in {@code width} pixels of the font's own size: the address kept whole, since it is
     * what tells two computers apart once their names run long, and the full name cut to what is left.
     */
    private static String detailFitting(final Font font, final Choice choice, final int width) {
        if (font.width(choice.detail()) <= width || choice.address().isEmpty() || choice.fqdn().isEmpty()) {
            return Texts.trim(font, choice.detail(), width);
        }
        final String tail = DETAIL_GAP + choice.address();
        return Texts.trim(font, choice.fqdn(), Math.max(0, width - font.width(tail))) + tail;
    }

    /* The hint under the list, wrapped to its width, at most two lines of it. */
    private List<String> hintLines(final Font font) {
        final String hint = query.isEmpty() ? GameText.resolve(HINT)
                : shown.isEmpty() ? GameText.resolve(NONE.with(query)) : GameText.resolve(SEARCHING.with(query));
        final List<String> lines = TextWrap.lines(font, hint, Texts.smallFits(width() - 10));
        return lines.subList(0, Math.min(HINT_LINES, lines.size()));
    }

    /* Reads the computers, once a frame; finds again those the search leaves only when they changed. */
    private void read() {
        final List<Choice> now = choices.get();
        if (!now.equals(all)) {
            all = List.copyOf(now);
            refilter();
        }
    }

    /* Searches for {@code typed} from the top of the list. */
    private void search(final String typed) {
        query = typed;
        scroll = 0;
        refilter();
    }

    /* The computers the search leaves, by their place in the list; the scroll kept within them. */
    private void refilter() {
        final List<Integer> out = new ArrayList<>();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).matches(query)) {
                out.add(i);
            }
        }
        shown = List.copyOf(out);
        scroll = Math.max(0, Math.min(scroll, shown.size() - MOST_ROWS));
    }

    private int listTop() {
        return bottom() + 1;
    }

    private int shownRows() {
        return Math.min(MOST_ROWS, shown.size() - scroll);
    }

    private int listHeight() {
        return 3 + Math.min(MOST_ROWS, shown.size()) * ROW + HINT_LINES * HINT_LINE_H + 2;
    }
}
