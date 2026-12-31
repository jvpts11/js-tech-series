/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.gui.component;

import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * The menu a right-click opens at the cursor: a column of actions, some greyed out, separated by lines. It
 * is kept inside a rectangle so it never hangs off the window, takes every click while it is open and
 * closes on any of them, running the action the click landed on; Escape closes it too.
 *
 * <p>An item may hold a menu of its own, marked with an arrow: resting the mouse on it, or pressing
 * Right, opens that menu beside it, and Left or moving to another item closes it again.
 */
public final class ContextMenu extends UiComponent {

    /**
     * One entry: a label with an action, greyed out when it cannot apply; {@link #separator()} is a line,
     * and one with {@code children} opens them beside itself instead of running anything. The keys that do
     * the same from the keyboard, when it has any, stand at the right of its row. Its picture, when it has one, is
     * drawn before its words by the skins whose menus show pictures.
     */
    public record Item(String label, String keys, boolean enabled, Runnable action, List<Item> children) {

        private static final String SEPARATOR = "-";
        /* The marks a ticked entry's label begins with, two letters no font has a shape for. */
        private static final char TICKED = '\uE0A1';
        private static final char UNTICKED = '\uE0A0';

        public Item(final String label, final boolean enabled, final Runnable action) {
            this(label, "", enabled, action, List.of());
        }

        public Item(final String label, final boolean enabled, final Runnable action, final List<Item> children) {
            this(label, "", enabled, action, children);
        }

        public Item {
            keys = keys == null ? "" : keys;
            children = children == null ? List.of() : List.copyOf(children);
        }

        /** An entry whose keys, {@code Ctrl+S} say, are written at the right of its row. */
        public static Item keyed(final String label, final String keys, final boolean enabled,
                                 final Runnable action) {
            return new Item(label, keys, enabled, action, List.of());
        }

        public static Item separator() {
            return new Item(SEPARATOR, false, () -> { });
        }

        /** An entry that opens {@code children} beside itself. */
        public static Item submenu(final String label, final List<Item> children) {
            return new Item(label, !children.isEmpty(), () -> { }, children);
        }

        /**
         * An entry for something that is so or not: ticked while {@code on}, and with the tick's room before it either
         * way. The other entries of a menu that has one keep the same room, so all their words begin in one column.
         */
        @ApiStatus.Experimental
        public static Item ticked(final String label, final String keys, final boolean on, final boolean enabled,
                                  final Runnable action) {
            return new Item((on ? TICKED : UNTICKED) + label, keys, enabled, action, List.of());
        }

        /** The same entry with that picture before its words, or with none. */
        @ApiStatus.Experimental
        public Item with(@Nullable final IMenuPicture shown) {
            final Runnable plain = action instanceof Pictured one ? one.action() : action;
            return new Item(label, keys, enabled, shown == null ? plain : new Pictured(plain, shown), children);
        }

        /** The picture before its words, or null for an entry with none. */
        @Nullable
        @ApiStatus.Experimental
        public IMenuPicture picture() {
            return action instanceof Pictured one ? one.picture() : null;
        }

        /** Whether it is one of those a tick may stand before. */
        @ApiStatus.Experimental
        public boolean takesTick() {
            return !label.isEmpty() && (label.charAt(0) == TICKED || label.charAt(0) == UNTICKED);
        }

        @ApiStatus.Experimental
        public boolean isTicked() {
            return !label.isEmpty() && label.charAt(0) == TICKED;
        }

        /** The label as it is read, without the mark {@link #ticked} keeps at its head. */
        @ApiStatus.Experimental
        public String words() {
            return takesTick() ? label.substring(1) : label;
        }

        public boolean isSeparator() {
            return SEPARATOR.equals(label);
        }

        public boolean hasChildren() {
            return !children.isEmpty();
        }
    }

    /* What an entry does with the picture it is shown by: kept here, an entry stays the five things it always was. */
    private record Pictured(Runnable action, IMenuPicture picture) implements Runnable {

        @Override
        public void run() {
            this.action.run();
        }
    }

    /**
     * A menu as it came down: opened anew since, it is another.
     *
     * @param opening which time it was opened
     */
    @ApiStatus.Experimental
    public record Down(ContextMenu menu, int opening) {

        /** Puts it away, unless the point is on it, or it went or was opened anew since. */
        public void closeUnlessAt(final double mx, final double my) {
            if (menu.open && menu.openings == opening && !menu.holds(mx, my)) {
                menu.close();
            }
        }
    }

    private static final int ARROW_W = 8;
    /** The room kept between an item's label and its keys. */
    private static final int KEYS_GAP = 14;
    /** The room before the labels of a menu with a tick in it. */
    private static final int TICK_W = 9;
    private static final int[][] TICK = {{0, 3}, {1, 4}, {2, 5}, {3, 4}, {4, 3}, {5, 2}, {6, 1}};
    /* The menus down now, in the order they came, the ones opened beside another left out. */
    private static final List<ContextMenu> DOWN = new ArrayList<>();

    private final int itemWidth;
    private final int itemHeight;
    private List<Item> items = List.of();
    private boolean open;
    /** The item the keyboard is on, or -1 while the menu is being driven by the mouse alone. */
    private int selected = -1;
    /** The item whose own menu is open beside this one, or -1. */
    private int openChild = -1;
    /** The menu opened beside this one, made when first needed. */
    private ContextMenu child;
    /* Whether this one is opened beside another, which answers for it, and where that one begins and ends across. */
    private boolean beside;
    private int besideFrom;
    private int besideTo;
    private int openings;

    public ContextMenu(final int itemWidth, final int itemHeight) {
        this.itemWidth = itemWidth;
        this.itemHeight = itemHeight;
    }

    /**
     * The menus down now, wherever they are. A press that lands elsewhere may never reach whoever opened one, another
     * window or the desktop behind it, so whoever takes the presses puts away what it finds still down after one.
     */
    @ApiStatus.Experimental
    public static List<Down> down() {
        return DOWN.stream().map(menu -> new Down(menu, menu.openings)).toList();
    }

    public boolean isOpen() {
        return open;
    }

    public List<Item> items() {
        return items;
    }

    /**
     * Opens the menu with its top-left at ({@code x}, {@code y}), moved as needed to stay inside the
     * rectangle from ({@code boundX}, {@code boundY}) of {@code boundW} by {@code boundH}.
     */
    public void open(final List<Item> entries, final int x, final int y, final int boundX, final int boundY,
                     final int boundW, final int boundH) {
        items = List.copyOf(entries);
        this.anchorX = x;
        this.anchorY = y;
        this.boundX = boundX;
        this.boundY = boundY;
        this.boundW = boundW;
        this.boundH = boundH;
        strip = 0;
        place(itemWidth);
        measured = false;
        open = true;
        openings++;
        DOWN.remove(this);
        if (!beside) {
            DOWN.add(this);
        }
        selected = next(-1, 1);
        closeChild();
    }

    /* Where the menu was asked to open, kept so it can be placed again once its labels are measured. */
    private int anchorX;
    private int anchorY;
    private int boundX;
    private int boundY;
    private int boundW;
    private int boundH;
    /** Whether the labels have been measured with a font; a menu is drawn before it can be clicked. */
    private boolean measured = true;
    /** How the skin it was drawn with last draws its menus, or null where it is drawn as the toolkit does. */
    @Nullable
    private IMenuLook look;
    /** How many of the first items that look has beside one another in one row; none where it has none. */
    private int strip;

    /** The room over the first item and under the last. */
    private int inset() {
        return look == null ? 1 : look.inset();
    }

    private int rowHeight(final int index) {
        return look == null ? itemHeight : look.rowHeight(items.get(index), pictured());
    }

    private boolean pictured() {
        return look != null && look.pictured(items);
    }

    /** Where item {@code index} begins; past the last item, where they end. */
    private int rowTop(final int index) {
        if (look == null) {
            return y() + 1 + index * itemHeight;
        }
        int top = y() + look.inset();
        if (index < strip) {
            return top;
        }
        // The entries beside one another at the head of the menu are one row.
        top += strip > 0 ? rowHeight(0) : 0;
        for (int i = strip; i < index; i++) {
            top += rowHeight(i);
        }
        return top;
    }

    /* Where item {@code index} begins across, and how wide it is: a share of the row for those beside one another. */
    private int cellX(final int index) {
        return index < strip ? x() + width() * index / strip : x();
    }

    private int cellWidth(final int index) {
        return index < strip ? x() + width() * (index + 1) / strip - cellX(index) : width();
    }

    /* Puts the items in the order the look has them, the keyboard staying on the one it was on. */
    private void arrange() {
        final Item on = selected >= 0 && selected < items.size() ? items.get(selected) : null;
        items = look == null ? items : List.copyOf(look.arranged(items));
        strip = look == null ? 0 : look.strip(items);
        selected = on == null ? -1 : items.indexOf(on);
    }

    /** Puts the menu at its anchor, {@code w} wide, moved as needed to stay inside its bounds. */
    private void place(final int w) {
        final int h = rowTop(items.size()) - y() + inset();
        /*
         * One beside another goes to its right while it fits there as wide as its labels made it, and ends where the
         * other begins otherwise, so it never lies over the entries it came from.
         */
        final int at = !beside ? anchorX : besideTo + 1 + w <= boundX + boundW ? besideTo + 1 : besideFrom - w - 1;
        final int mx = Math.max(boundX, Math.min(at, boundX + boundW - w - 1));
        final int my = Math.max(boundY, Math.min(anchorY, boundY + boundH - h - 1));
        setBounds(mx, my, w, h);
    }

    public void close() {
        open = false;
        DOWN.remove(this);
        selected = -1;
        closeChild();
    }

    /* Whether the point is on it or on the menu open beside it. */
    private boolean holds(final double mx, final double my) {
        return contains(mx, my) || openChild >= 0 && child != null && child.open && child.holds(mx, my);
    }

    private void closeChild() {
        openChild = -1;
        if (child != null) {
            child.close();
        }
    }

    /** Opens item {@code index}'s own menu beside it, to the right when there is room and to the left otherwise. */
    private void openChild(final int index) {
        final Item item = items.get(index);
        if (!item.hasChildren() || !item.enabled()) {
            return;
        }
        if (child == null) {
            child = new ContextMenu(itemWidth, itemHeight);
            child.beside = true;
        }
        openChild = index;
        child.besideFrom = x();
        child.besideTo = right();
        child.open(item.children(), right() + 1, rowTop(index) - 1, boundX, boundY, boundW, boundH);
        child.selected = -1;
    }

    /** The item the keyboard is on, or -1 when the menu is driven by the mouse alone. */
    public int selected() {
        return selected;
    }

    /** Puts the keyboard on an item, ignoring an index that is a separator or disabled. */
    public ContextMenu setSelected(final int index) {
        if (index >= 0 && index < items.size() && usable(items.get(index))) {
            selected = index;
        }
        return this;
    }

    private boolean usable(final Item item) {
        return item.enabled() && !item.isSeparator();
    }

    /** The next item that can be chosen from {@code from}, walking by {@code step} and wrapping. */
    private int next(final int from, final int step) {
        if (items.isEmpty()) {
            return -1;
        }
        int at = from;
        for (int i = 0; i < items.size(); i++) {
            at = Math.floorMod(at + step, items.size());
            if (usable(items.get(at))) {
                return at;
            }
        }
        return -1;
    }

    /** The index of the item under the point, or -1. */
    public int itemAt(final double mx, final double my) {
        if (!contains(mx, my)) {
            return -1;
        }
        for (int i = 0; i < items.size(); i++) {
            final int top = rowTop(i);
            final int left = cellX(i);
            if (my >= top && my < top + rowHeight(i) && mx >= left && mx < left + cellWidth(i)) {
                return i;
            }
        }
        return -1;
    }

    /** The centre of item {@code index}, where a test clicks it. */
    public int[] itemCenter(final int index) {
        return new int[] {cellX(index) + cellWidth(index) / 2,
                rowTop(index) + (index < items.size() ? rowHeight(index) : 0) / 2};
    }

    /** The menu open beside this one, for a test to click into; null when none is. */
    public ContextMenu openSubmenu() {
        return openChild >= 0 && child != null && child.isOpen() ? child : null;
    }

    @Override
    public void render(final GuiGraphics g, final UiContext ctx) {
        if (!open) {
            return;
        }
        /*
         * The menu is as wide as its widest label: a label that does not fit is a menu the player
         * cannot read. The font is only known here, so the measuring waits for the first drawing.
         */
        final int ticks = items.stream().anyMatch(Item::takesTick) ? TICK_W : 0;
        if (look != ctx.skin().menus()) {
            look = ctx.skin().menus();
            measured = false;
        }
        if (!measured) {
            arrange();
        }
        if (!measured && look != null) {
            place(look.width(ctx.font(), items, itemWidth));
            measured = true;
        } else if (!measured) {
            int widest = itemWidth;
            for (final Item item : items) {
                if (!item.isSeparator()) {
                    final int keys = item.keys().isEmpty() ? 0 : KEYS_GAP + ctx.font().width(item.keys());
                    widest = Math.max(widest, ticks + ctx.font().width(item.words()) + 10 + keys
                            + (item.hasChildren() ? ARROW_W : 0));
                }
            }
            place(widest);
            measured = true;
        }
        ScrollGrips.cover(g, x() - 1, y() - 1, width() + 2, height() + 2);
        /*
         * Resting on an item with a menu of its own opens it; resting on another item closes it. A
         * click is not needed, which is how every desktop's menus behave.
         */
        final int hover = itemAt(ctx.mouseX(), ctx.mouseY());
        if (hover >= 0 && hover != openChild && (child == null || !child.contains(ctx.mouseX(), ctx.mouseY()))) {
            if (items.get(hover).hasChildren() && items.get(hover).enabled()) {
                openChild(hover);
            } else {
                closeChild();
            }
        }
        if (look != null) {
            renderLook(g, ctx, look, hover, ticks > 0);
            return;
        }
        g.fill(x() - 1, y() - 1, right() + 1, bottom() + 1, ComponentPalette.get().menuShade());
        Grounds.fill(g, x(), y(), right(), bottom(), ctx.skin().panelBg());
        int iy = y() + 1;
        for (int i = 0; i < items.size(); i++) {
            final Item item = items.get(i);
            if (item.isSeparator()) {
                g.fill(x() + 3, iy + itemHeight / 2, right() - 3, iy + itemHeight / 2 + 1, ctx.skin().edge());
            } else {
                // The mouse lights what it is over; with the mouse elsewhere the keyboard's item stays lit.
                final boolean lit = item.enabled() && (i == hover || i == openChild || (hover < 0 && i == selected));
                final int ground = lit ? ctx.skin().accent() : ctx.skin().panelBg();
                if (lit) {
                    g.fill(x() + 1, iy, right() - 1, iy + itemHeight, ground);
                }
                final int colour = lit ? ComponentPalette.get().litText()
                        : item.enabled() ? ctx.skin().text() : ctx.skin().dim();
                Draw.text(g, ctx.font(), item.words(), x() + 4 + ticks, iy + 2, colour, ground);
                if (item.isTicked()) {
                    for (final int[] dot : TICK) {
                        g.fill(x() + 3 + dot[0], iy + 1 + dot[1], x() + 4 + dot[0], iy + 3 + dot[1], colour);
                    }
                }
                if (!item.keys().isEmpty()) {
                    Draw.text(g, ctx.font(), item.keys(), right() - 4 - ctx.font().width(item.keys()), iy + 2,
                            lit ? colour : ctx.skin().dim(), ground);
                }
                if (item.hasChildren()) {
                    Draw.text(g, ctx.font(), ">", right() - 7, iy + 2, colour, ground);
                }
            }
            iy += itemHeight;
        }
        if (openChild >= 0 && child != null && child.isOpen()) {
            child.render(g, ctx);
        }
    }

    /** The menu as its skin draws menus: the ground, each item where it stands, and the menu open beside it. */
    private void renderLook(final GuiGraphics g, final UiContext ctx, final IMenuLook drawn, final int hover,
                            final boolean ticks) {
        drawn.ground(g, ctx.font(), x(), y(), width(), height());
        final IMenuLook.Room room = new IMenuLook.Room(pictured(), ticks);
        for (int i = 0; i < items.size(); i++) {
            final Item item = items.get(i);
            final boolean lit = usable(item) && (i == hover || i == openChild || hover < 0 && i == selected);
            drawn.row(g, ctx.font(), item, cellX(i), rowTop(i), cellWidth(i), rowHeight(i), lit, room);
        }
        if (openChild >= 0 && child != null && child.isOpen()) {
            child.render(g, ctx);
        }
    }

    @Override
    public boolean mouseClicked(final double mx, final double my, final int button) {
        if (!open) {
            return false;
        }
        if (openChild >= 0 && child != null && child.isOpen() && child.contains(mx, my)) {
            final boolean taken = child.mouseClicked(mx, my, button);
            if (!child.isOpen()) {
                close();
            }
            return taken;
        }
        final int index = itemAt(mx, my);
        if (index >= 0 && items.get(index).hasChildren()) {
            // A click on the entry keeps the menu up with its own menu open beside it.
            if (items.get(index).enabled()) {
                openChild(index);
            }
            return true;
        }
        close();
        if (index >= 0) {
            final Item item = items.get(index);
            if (item.enabled() && !item.isSeparator()) {
                item.action().run();
            }
        }
        return true;
    }

    /**
     * Drives the menu from the keyboard: up and down walk it, wrapping and stepping over separators and
     * anything disabled; Right opens an entry's own menu and Left comes back; Enter or Tab takes what is
     * on; Escape leaves without taking anything.
     */
    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (!open) {
            return false;
        }
        if (openChild >= 0 && child != null && child.isOpen()) {
            if (key == GLFW.GLFW_KEY_LEFT) {
                closeChild();
                return true;
            }
            final boolean taken = child.keyPressed(key, scanCode, modifiers);
            if (!child.isOpen()) {
                close();
            }
            return taken;
        }
        switch (key) {
            case GLFW.GLFW_KEY_ESCAPE -> close();
            case GLFW.GLFW_KEY_UP -> selected = next(selected, -1);
            case GLFW.GLFW_KEY_DOWN -> selected = next(selected, 1);
            case GLFW.GLFW_KEY_RIGHT -> {
                if (selected >= 0 && items.get(selected).hasChildren()) {
                    openChild(selected);
                    child.selected = child.next(-1, 1);
                }
            }
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER, GLFW.GLFW_KEY_TAB -> {
                final int chosen = selected;
                if (chosen >= 0 && chosen < items.size() && items.get(chosen).hasChildren()) {
                    openChild(chosen);
                    child.selected = child.next(-1, 1);
                    return true;
                }
                close();
                if (chosen >= 0 && chosen < items.size()) {
                    items.get(chosen).action().run();
                }
            }
            default -> {
                return false;
            }
        }
        return true;
    }
}
