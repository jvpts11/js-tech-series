/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.gui.layout.QuinceConsoleLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.os.journal.JournalEntry;
import dev.jstech.computers.os.journal.JournalLines;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.ListView;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.SearchField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Quince OS X's Console: what the system wrote down of the computer, one message to a line and the latest at the foot,
 * from this startup and the ones before it. The list on the left keeps all of them, only what went wrong or only this
 * startup's, and the field over the messages those with a word in them.
 */
public final class QuinceConsoleApp implements IDesktopApp {

    private final MachineLog log;
    private final Panel root = new Panel();
    private final ListView<JournalEntry> messages;
    private final SearchField filter;
    private OsSkin skin = OsSkin.fallback();
    private int query;
    /* The messages the list and the field leave, the latest last, worked out again only when one of them changes. */
    private List<JournalEntry> shown = List.of();
    private int lastX;
    private int lastY;
    private int lastH;

    /** The queries on the left, in order: everything, what went wrong, and this startup's. */
    private static final List<TextKey> QUERIES = List.of(MachineLogTexts.ALL_MESSAGES, MachineLogTexts.PROBLEMS,
            MachineLogTexts.THIS_START);
    private static final int PROBLEMS = 1;
    private static final int THIS_START = 2;
    private static final int MOST_FILTER = 48;

    QuinceConsoleApp(final IHostAddress host) {
        this.log = new MachineLog(host, this::sort);
        this.filter = this.root.add(new SearchField(MOST_FILTER));
        this.filter.setPlaceholder(GameText.resolve(MachineLogTexts.FILTER)).setOnEdit(this::sort);
        this.messages = this.root.add(new ListView<>(() -> this.shown, QuinceConsoleLayout.ROW_H, this::message));
    }

    @Override
    public String title() {
        return GameText.resolve(MachineLogTexts.CONSOLE);
    }

    @Override
    public int defaultWidth() {
        return QuinceConsoleLayout.DEFAULT_W;
    }

    @Override
    public int defaultHeight() {
        return QuinceConsoleLayout.DEFAULT_H;
    }

    @Override
    public int minWidth() {
        return QuinceConsoleLayout.MIN_W;
    }

    @Override
    public int minHeight() {
        return QuinceConsoleLayout.MIN_H;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        this.log.drawn();
        this.lastX = x;
        this.lastY = y;
        this.lastH = height;
        final Tones tones = Tones.of(this.skin);
        g.fill(x, y, x + width, y + QuinceConsoleLayout.BAR_H, tones.ground());
        g.fill(x, y + QuinceConsoleLayout.BAR_H - 1, x + width, y + QuinceConsoleLayout.BAR_H, tones.line());
        g.fill(x, y + QuinceConsoleLayout.BAR_H, x + QuinceConsoleLayout.LIST_W, y + height, tones.band());
        g.fill(x + QuinceConsoleLayout.LIST_W, y + QuinceConsoleLayout.BAR_H, x + width, y + height,
                this.skin.fieldBg());
        g.fill(x + QuinceConsoleLayout.LIST_W, y + QuinceConsoleLayout.BAR_H, x + QuinceConsoleLayout.LIST_W + 1,
                y + height, tones.line());
        for (int i = 0; i < QUERIES.size(); i++) {
            final int rowY = y + QuinceConsoleLayout.queryY(i);
            if (i == this.query) {
                g.fill(x, rowY, x + QuinceConsoleLayout.LIST_W, rowY + QuinceConsoleLayout.QUERY_H, tones.chosen());
            }
            Draw.text(g, font, Texts.clip(font, GameText.resolve(QUERIES.get(i)),
                    QuinceConsoleLayout.LIST_W - 2 * QuinceConsoleLayout.PAD), x + QuinceConsoleLayout.PAD, rowY + 3,
                    this.skin.text());
        }
        this.filter.setBounds(x + QuinceConsoleLayout.filterX(width), y + QuinceConsoleLayout.PAD,
                QuinceConsoleLayout.FILTER_W, QuinceConsoleLayout.FILTER_H);
        final int left = x + QuinceConsoleLayout.LIST_W + 1;
        final int top = y + QuinceConsoleLayout.BAR_H;
        this.messages.setBounds(left, top, x + width - left, y + height - top);
        if (this.log.ready() && this.shown.isEmpty()) {
            final String none = GameText.resolve(MachineLogTexts.NO_MESSAGES);
            Draw.text(g, font, none, (left + x + width - font.width(none)) / 2, top + 8, this.skin.dim());
        }
        this.root.render(g, new UiContext(this.skin, font, mouseX, mouseY, partialTick));
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        final double localX = mouseX - this.lastX;
        final double localY = mouseY - this.lastY;
        if (button == 0 && localX < QuinceConsoleLayout.LIST_W && localY >= QuinceConsoleLayout.BAR_H
                && localY < this.lastH) {
            for (int i = 0; i < QUERIES.size(); i++) {
                final int top = QuinceConsoleLayout.queryY(i);
                if (localY >= top && localY < top + QuinceConsoleLayout.QUERY_H) {
                    this.ask(i);
                }
            }
            return;
        }
        this.root.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return this.root.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(final char c) {
        return this.root.charTyped(c);
    }

    @Override
    public boolean takesTyping() {
        return this.filter.takesTyping();
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.number("query", () -> this.query, told -> this.ask(Math.floorMod(told, QUERIES.size())))
                .panel("parts", this.root);
    }

    @Override
    public void onClosed() {
        this.log.closed();
    }

    /** The messages listed, the latest last, in the player's language; what the client tests read. */
    public List<String> listed() {
        return this.shown.stream().map(this::said).toList();
    }

    /** The desktop point on the query {@code index} of the list on the left. */
    public int[] queryPoint(final int index) {
        return new int[] {this.lastX + QuinceConsoleLayout.LIST_W / 2,
                this.lastY + QuinceConsoleLayout.queryY(index) + QuinceConsoleLayout.QUERY_H / 2};
    }

    private void ask(final int which) {
        if (which != this.query) {
            this.query = which;
            this.sort();
        }
    }

    /* The messages the list and the field leave; the list goes to its foot, where the latest one is. */
    private void sort() {
        final String word = this.filter.query().toLowerCase(Locale.ROOT);
        final List<JournalEntry> all = this.log.entries();
        final int now = all.isEmpty() ? 0 : all.getFirst().boot();
        final List<JournalEntry> out = new ArrayList<>();
        for (final JournalEntry entry : all.reversed()) {
            final boolean kept = switch (this.query) {
                case PROBLEMS -> entry.level() != EventLevel.INFO;
                case THIS_START -> entry.boot() == now;
                default -> true;
            };
            if (kept && (word.isEmpty() || this.said(entry).toLowerCase(Locale.ROOT).contains(word))) {
                out.add(entry);
            }
        }
        if (!out.equals(this.shown)) {
            this.shown = List.copyOf(out);
            this.messages.setScroll(Integer.MAX_VALUE);
        }
    }

    private String said(final JournalEntry entry) {
        return GameText.resolve(JournalLines.line(entry, this.log.computer(), false));
    }

    private void message(final GuiGraphics g, final UiContext ctx, final JournalEntry one, final int index,
                         final int x, final int y, final int w, final int h, final boolean hovered,
                         final boolean selectedRow) {
        if (hovered) {
            g.fill(x, y, x + w, y + h, this.skin.listHover());
        }
        Draw.text(g, ctx.font(), Texts.clip(ctx.font(), this.said(one), w - 2 * QuinceConsoleLayout.PAD),
                x + QuinceConsoleLayout.PAD, y + 1, one.level() == EventLevel.INFO ? this.skin.text()
                        : Tones.of(this.skin).bad());
    }
}
