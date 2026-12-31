/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.program.StorePayloads;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.core.client.gui.component.TypedText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The Droidix Store on a PC (computers/docs/design/operating-systems.md): the apps the network's Mirror serves it,
 * every one free, each on a pane with who makes it and a button that gets it or its newer version, and a search over
 * them.
 */
@TextHolder
public final class DroidixStoreApp implements IDesktopApp {

    private final DroidixStore store;
    private final IHostAddress host;
    private final List<DroidixPen.Hit> hits = new ArrayList<>();
    private final TypedText asked = new TypedText(LETTERS);
    private boolean typing;
    private int scroll;
    private int most;

    private static final int COLUMNS = 2;
    private static final int CARD_H = 42;
    private static final int GAP = 6;
    private static final int TOP = 32;
    private static final int LETTERS = 32;
    private static final TextKey FOR_YOUR_PC = TextKey.of("jsc.droidix.store.for_your_pc", "For your PC");
    private static final TextKey SEARCH = TextKey.of("jsc.droidix.store.search", "Search the Store");
    private static final TextKey GET = TextKey.of("jsc.droidix.store.get", "Get");
    private static final TextKey UPDATE = TextKey.of("jsc.droidix.store.update", "Update");
    private static final TextKey INSTALLED = TextKey.of("jsc.droidix.store.installed", "Installed");
    private static final TextKey LOOKING = TextKey.of("jsc.droidix.store.looking", "Asking the Mirror..");
    private static final TextKey NO_MIRROR = TextKey.of("jsc.droidix.store.no_mirror",
            "No Mirror answers on this network, so the Store has nothing to show.");
    private static final TextKey NOTHING = TextKey.of("jsc.droidix.store.nothing", "No app goes by that name.");

    DroidixStoreApp(final IHostAddress host) {
        this.host = host;
        this.store = DroidixStore.at(host);
    }

    @Override
    public String title() {
        return ProgramClient.nameOf("droidix_store");
    }

    @Override
    public int defaultWidth() {
        return 340;
    }

    @Override
    public int defaultHeight() {
        return 236;
    }

    @Override
    public int minWidth() {
        return 220;
    }

    @Override
    public int minHeight() {
        return 120;
    }

    @Override
    public boolean fillsWindow() {
        return true;
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.text("asked", this.asked::text, this.asked::follow)
                .number("scroll", () -> this.scroll, told -> this.scroll = Math.max(0, told));
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        this.hits.clear();
        final DroidixPen pen = new DroidixPen(g, font, this.hits, mouseX, mouseY);
        final DroidixInk.Colours c = pen.colours();
        pen.rect(x, y, width, height, c.solid());
        pen.text(DroidixPen.say(FOR_YOUR_PC), x + 10, y + 11, c.ink(), DroidixPen.LARGE);
        this.field(pen, x + width - 150, y + 8, 140);
        final StorePayloads.Listing listing = this.store.listing();
        if (listing == null || !listing.reachable()) {
            pen.textMid(DroidixPen.say(listing == null ? LOOKING : NO_MIRROR), x + width / 2.0F, y + height / 2.0F,
                    c.dim(), DroidixPen.SMALL);
            return;
        }
        final List<StorePayloads.Row> rows = this.rows();
        if (rows.isEmpty()) {
            pen.textMid(DroidixPen.say(NOTHING), x + width / 2.0F, y + height / 2.0F, c.dim(), DroidixPen.SMALL);
            return;
        }
        final int shown = Math.max(1, (height - TOP - 4) / (CARD_H + GAP));
        this.most = Math.max(0, (rows.size() + COLUMNS - 1) / COLUMNS - shown);
        this.scroll = Math.min(this.scroll, this.most);
        final int wide = (width - 20 - GAP) / COLUMNS;
        for (int i = this.scroll * COLUMNS; i < Math.min(rows.size(), (this.scroll + shown) * COLUMNS); i++) {
            this.card(pen, rows.get(i), x + 10 + i % COLUMNS * (wide + GAP),
                    y + TOP + (i / COLUMNS - this.scroll) * (CARD_H + GAP), wide);
        }
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        this.typing = false;
        for (int i = this.hits.size() - 1; i >= 0; i--) {
            final DroidixPen.Hit hit = this.hits.get(i);
            if (hit.holds(mouseX, mouseY)) {
                hit.pressed().run();
                return;
            }
        }
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        this.scroll = Math.max(0, Math.min(this.most, this.scroll - (int) Math.signum(delta)));
        return true;
    }

    @Override
    public boolean takesTyping() {
        return this.typing;
    }

    @Override
    public boolean charTyped(final char letter) {
        if (!this.typing) {
            return false;
        }
        if (this.asked.type(letter)) {
            this.scroll = 0;
        }
        return true;
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return this.typing && this.asked.press(key, modifiers);
    }

    private void field(final DroidixPen pen, final int x, final int y, final int w) {
        final DroidixInk.Colours c = pen.colours();
        pen.rect(x, y, w, 15, c.high());
        if (this.asked.isEmpty() && !this.typing) {
            pen.text(DroidixPen.say(SEARCH), x + 6, y + 4.4F, c.dim(), DroidixPen.SMALL);
        } else {
            this.asked.draw(pen.graphics(), pen.font(), x + 6, y + 4.4F, w - 14, DroidixPen.SMALL, c.ink(),
                    this.typing && TypedText.blinks());
        }
        if (this.typing) {
            pen.rect(x, y + 14, w, DroidixPen.LINE, c.accent());
        }
        pen.hit("search", x, y, w, 15, () -> this.typing = true);
    }

    private void card(final DroidixPen pen, final StorePayloads.Row row, final int x, final int y, final int w) {
        final DroidixInk.Colours c = pen.colours();
        final ResourceLocation id = DroidixStore.idOf(row.program());
        final ProgramSpec spec = OsRegistry.getProgram(id);
        pen.rect(x, y, w, CARD_H, c.card());
        pen.icon(id, x + 7, y + 7, DroidixPen.LARGE_ICON);
        pen.text(pen.cut(row.name(), w - 40, DroidixPen.WORDS), x + 34, y + 5, c.ink(), DroidixPen.WORDS);
        pen.text(pen.cut(spec == null ? "" : spec.house().name(), w - 40, DroidixPen.SMALL), x + 34, y + 16, c.dim(),
                DroidixPen.SMALL);
        if (row.installed() && !row.newer()) {
            pen.text(DroidixPen.say(INSTALLED), x + 34, y + 28, c.dim(), DroidixPen.SMALL);
            return;
        }
        pen.button("get." + row.program(), DroidixPen.say(row.newer() ? UPDATE : GET), x + 34, y + 25, 44, 13, true,
                () -> PacketDistributor.sendToServer(new StorePayloads.Get(this.host, row.program())));
    }

    private List<StorePayloads.Row> rows() {
        final String wanted = this.asked.text().strip().toLowerCase(Locale.ROOT);
        return this.store.served().stream().filter(row -> row.name().toLowerCase(Locale.ROOT).contains(wanted))
                .toList();
    }
}
