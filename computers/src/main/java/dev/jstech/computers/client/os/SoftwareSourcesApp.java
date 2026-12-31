/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.layout.SoftwareSourcesLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.network.SourcesPayload;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Checkbox;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Linux Mint's Software Sources (computers/docs/design/internet.md): on its Official Repositories page the mirror of
 * Mint's own repository and of the base it is built on, the Mirror Servers of the computer's network and of the
 * networks it reaches by federation to choose from (how complete each holds Mint's repository, how far it is), and the
 * optional components; a click on a line's field picks which line a mirror chosen goes to. Update the cache reads the
 * sources again, as apt update does.
 */
@TextHolder
@PaletteHolder
public final class SoftwareSourcesApp implements IDesktopApp {

    private final IHostAddress host;
    private final Panel root = new Panel();
    private final Checkbox sourceCode;
    private final Checkbox debug;
    private final Button update;
    private OsSkin skin = OsSkin.fallback();
    @Nullable
    private SourcesPayload.View view;
    private int page;
    private int line;
    private boolean updated;
    private int left;
    private int top;

    static final TextKey TITLE = TextKey.of("jsc.software_sources.title", "Software Sources");
    static final TextKey OFFICIAL = TextKey.of("jsc.software_sources.official", "Official Repositories");
    static final TextKey PPAS = TextKey.of("jsc.software_sources.ppas", "PPAs");
    static final TextKey ADDITIONAL = TextKey.of("jsc.software_sources.additional", "Additional repositories");
    static final TextKey KEYS = TextKey.of("jsc.software_sources.keys", "Authentication Keys");
    static final TextKey MAINTENANCE = TextKey.of("jsc.software_sources.maintenance", "Maintenance");
    static final TextKey MIRRORS = TextKey.of("jsc.software_sources.mirrors", "Mirrors");
    static final TextKey MAIN = TextKey.of("jsc.software_sources.main", "Main (wilma)");
    static final TextKey BASE = TextKey.of("jsc.software_sources.base", "Base (noble)");
    static final TextKey NONE = TextKey.of("jsc.software_sources.none", "(the network's own Mirror Servers)");
    static final TextKey NOTE = TextKey.of("jsc.software_sources.note",
            "Mirrors on this network and the federated ones, fastest first:");
    static final TextKey THIS_NETWORK = TextKey.of("jsc.software_sources.this_network", "this network");
    static final TextKey PERCENT = TextKey.of("jsc.software_sources.percent", "%s%%");
    static final TextKey MS = TextKey.of("jsc.software_sources.ms", "%s ms");
    static final TextKey NO_MIRRORS = TextKey.of("jsc.software_sources.no_mirrors",
            "No Mirror Server answers on this network or the federated ones.");
    static final TextKey OPTIONAL = TextKey.of("jsc.software_sources.optional", "Optional components");
    static final TextKey SOURCE_CODE = TextKey.of("jsc.software_sources.source_code", "Source code repositories");
    static final TextKey DEBUG = TextKey.of("jsc.software_sources.debug", "Debug symbols");
    static final TextKey UPDATE = TextKey.of("jsc.software_sources.update", "Update the cache");
    static final TextKey UPDATED = TextKey.of("jsc.software_sources.updated", "The cache is up to date.");
    static final TextKey PPAS_NOTE = TextKey.of("jsc.software_sources.ppas_note",
            "The players' repositories of the network's mirrors are served with the rest; one elsewhere is added as a"
                    + " line of /etc/apt/sources.list.");
    static final TextKey ADDITIONAL_NOTE = TextKey.of("jsc.software_sources.additional_note",
            "No additional repositories.");
    static final TextKey KEYS_NOTE = TextKey.of("jsc.software_sources.keys_note",
            "The network's own mirrors are trusted without a key.");
    static final TextKey MAINTENANCE_NOTE = TextKey.of("jsc.software_sources.maintenance_note",
            "No duplicate or broken sources.");

    private static final TextKey[] PAGES = {OFFICIAL, PPAS, ADDITIONAL, KEYS, MAINTENANCE};
    private static final TextKey[] NOTES = {NOTE, PPAS_NOTE, ADDITIONAL_NOTE, KEYS_NOTE, MAINTENANCE_NOTE};
    private static final int NOTE_LINE = 11;
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/software_sources",
            new Colours(0xFFEFEFEF, 0xFF87A556, 0xFFFFFFFF, 0xFF2A2A2A, 0xFF7A7A7A));
    /* The windows open now, which the machine's answers come back to. */
    private static final List<SoftwareSourcesApp> OPEN = new ArrayList<>();

    public SoftwareSourcesApp(final IHostAddress host) {
        this.host = host;
        this.sourceCode = root.add(new Checkbox(() -> GameText.resolve(SOURCE_CODE),
                () -> view != null && view.sourceCode(), () -> toggle(SourcesPayload.SOURCE_CODE)));
        this.debug = root.add(new Checkbox(() -> GameText.resolve(DEBUG), () -> view != null && view.debug(),
                () -> toggle(SourcesPayload.DEBUG)));
        this.update = root.add(new Button(() -> GameText.resolve(UPDATE), this::updateCache).setPrimary(true));
        OPEN.add(this);
        PacketDistributor.sendToServer(new SourcesPayload.Ask(host));
    }

    /** The sources came: the window shows them. */
    public static void acceptView(final SourcesPayload.View payload) {
        for (final SoftwareSourcesApp app : OPEN) {
            if (app.host.equals(payload.hostPos())) {
                app.view = payload;
            }
        }
    }

    /** The sources as the window last heard them, for the client tests. */
    @Nullable
    public SourcesPayload.View view() {
        return view;
    }

    /** Chooses the mirror {@code address} for the line {@code line} (0 Main, 1 Base), for the client tests. */
    public void choose(final int which, final String address) {
        PacketDistributor.sendToServer(new SourcesPayload.Choose(host, which, address));
    }

    @Override
    public String title() {
        return GameText.resolve(TITLE);
    }

    @Override
    public ResourceLocation iconId() {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "software_manager");
    }

    @Override
    public int defaultWidth() {
        return DesktopWindow.windowWidthFor(SoftwareSourcesLayout.WIDTH);
    }

    @Override
    public int defaultHeight() {
        return DesktopWindow.windowHeightFor(SoftwareSourcesLayout.HEIGHT);
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.number("section", () -> this.page, told -> this.page = told)
                .number("line", () -> this.line, told -> this.line = told)
                .panel("page", this.root);
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        this.left = x;
        this.top = y;
        final Colours c = PALETTE.get();
        skin.panel(g, x, y, width, height);
        g.fill(x, y, x + SoftwareSourcesLayout.SIDE_W, y + height, c.side());
        for (int i = 0; i < PAGES.length; i++) {
            final int py = y + SoftwareSourcesLayout.PAGE_Y + i * SoftwareSourcesLayout.PAGE_ROW;
            if (i == page) {
                g.fill(x, py - 4, x + SoftwareSourcesLayout.SIDE_W, py + SoftwareSourcesLayout.PAGE_ROW - 4,
                        c.select());
            }
            Draw.text(g, font, GameText.resolve(PAGES[i]), x + 8, py, i == page ? c.selectInk() : c.ink());
        }
        final boolean official = page == 0;
        sourceCode.setVisible(official);
        debug.setVisible(official);
        update.setVisible(true);
        final int foot = y + SoftwareSourcesLayout.buttonY(height);
        update.setBounds(x + SoftwareSourcesLayout.BUTTON_X, foot, SoftwareSourcesLayout.BUTTON_W,
                SoftwareSourcesLayout.BUTTON_H);
        final int rx = x + SoftwareSourcesLayout.RIGHT_X;
        if (official) {
            drawOfficial(g, font, c, rx, y);
        } else {
            final List<FormattedCharSequence> note = font.split(GameText.component(NOTES[page]),
                    SoftwareSourcesLayout.RIGHT_W);
            for (int i = 0; i < note.size(); i++) {
                Draw.text(g, font, note.get(i), rx, y + SoftwareSourcesLayout.TITLE_Y + i * NOTE_LINE, c.ink());
            }
        }
        if (updated) {
            Draw.text(g, font, GameText.resolve(UPDATED), rx, foot + 3, c.dim());
        }
        root.render(g, new UiContext(skin, font, mouseX, mouseY, partialTick));
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (root.mouseClicked(mouseX, mouseY, button)) {
            return;
        }
        if (mouseX < left + SoftwareSourcesLayout.SIDE_W) {
            final int row = (int) ((mouseY - top - SoftwareSourcesLayout.PAGE_Y + 4) / SoftwareSourcesLayout.PAGE_ROW);
            if (row >= 0 && row < PAGES.length) {
                page = row;
            }
            return;
        }
        if (page != 0) {
            return;
        }
        for (int i = 0; i < 2; i++) {
            final int fy = top + SoftwareSourcesLayout.LINE_Y + i * SoftwareSourcesLayout.LINE;
            if (mouseY >= fy && mouseY < fy + SoftwareSourcesLayout.FIELD_H
                    && mouseX >= left + SoftwareSourcesLayout.FIELD_X) {
                line = i;
                return;
            }
        }
        final SourcesPayload.View v = view;
        final int row = (int) ((mouseY - top - SoftwareSourcesLayout.CHOICES_Y + 3) / SoftwareSourcesLayout.CHOICE);
        if (v != null && mouseY >= top + SoftwareSourcesLayout.CHOICES_Y - 3 && row >= 0 && row < v.choices().size()
                && row < SoftwareSourcesLayout.CHOICES) {
            choose(line, v.choices().get(row).address());
        }
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        root.mouseReleased(mouseX, mouseY, button);
    }

    private void drawOfficial(final GuiGraphics g, final Font font, final Colours c, final int rx, final int y) {
        Draw.text(g, font, GameText.resolve(MIRRORS), rx, y + SoftwareSourcesLayout.TITLE_Y, c.ink());
        final SourcesPayload.View v = view;
        final String[] now = {v == null ? "" : v.main(), v == null ? "" : v.base()};
        final TextKey[] labels = {MAIN, BASE};
        for (int i = 0; i < 2; i++) {
            final int fy = y + SoftwareSourcesLayout.LINE_Y + i * SoftwareSourcesLayout.LINE;
            Draw.text(g, font, GameText.resolve(labels[i]), rx, fy + 3, c.ink());
            final int fx = left + SoftwareSourcesLayout.FIELD_X;
            skin.field(g, fx, fy, SoftwareSourcesLayout.FIELD_W, SoftwareSourcesLayout.FIELD_H, i == line);
            final String shown = now[i].isEmpty() ? GameText.resolve(NONE) : "http://" + now[i] + "/"
                    + (i == 0 ? "mint" : "debian");
            Draw.text(g, font, font.plainSubstrByWidth(shown, SoftwareSourcesLayout.FIELD_W - 6), fx + 3, fy + 3,
                    now[i].isEmpty() ? c.dim() : skin.text());
        }
        // The column runs to the window's edge; a sentence longer than that folds rather than runs past it.
        final int across = left + SoftwareSourcesLayout.WIDTH - 8 - rx;
        Draw.text(g, font, Texts.clip(font, GameText.resolve(NOTE), across), rx, y + SoftwareSourcesLayout.NOTE_Y,
                c.dim());
        if (v == null || v.choices().isEmpty()) {
            final List<FormattedCharSequence> none = font.split(GameText.component(NO_MIRRORS), across - 4);
            for (int i = 0; i < none.size(); i++) {
                Draw.text(g, font, none.get(i), rx + 4, y + SoftwareSourcesLayout.CHOICES_Y + i * NOTE_LINE, c.dim());
            }
        } else {
            for (int i = 0; i < v.choices().size() && i < SoftwareSourcesLayout.CHOICES; i++) {
                final SourcesPayload.Choice choice = v.choices().get(i);
                final int cy = y + SoftwareSourcesLayout.CHOICES_Y + i * SoftwareSourcesLayout.CHOICE;
                final boolean chosen = choice.address().equalsIgnoreCase(now[line]);
                if (chosen) {
                    g.fill(rx, cy - 3, left + SoftwareSourcesLayout.WIDTH - 8, cy + SoftwareSourcesLayout.CHOICE - 3,
                            c.select());
                }
                final int ink = chosen ? c.selectInk() : c.ink();
                Draw.text(g, font, font.plainSubstrByWidth(choice.address(), SoftwareSourcesLayout.WHERE_X
                        - SoftwareSourcesLayout.RIGHT_X - 8), rx + 4, cy, ink);
                Draw.text(g, font, choice.where().isEmpty() ? GameText.resolve(THIS_NETWORK) : choice.where(),
                        left + SoftwareSourcesLayout.WHERE_X, cy, chosen ? ink : c.dim());
                Draw.text(g, font, GameText.resolve(PERCENT.with(choice.percent())),
                        left + SoftwareSourcesLayout.PERCENT_X, cy, ink);
                Draw.text(g, font, GameText.resolve(MS.with(choice.pingMs())), left + SoftwareSourcesLayout.PING_X,
                        cy, chosen ? ink : c.dim());
            }
        }
        Draw.text(g, font, GameText.resolve(OPTIONAL), rx, y + SoftwareSourcesLayout.OPTIONAL_Y, c.ink());
        sourceCode.setBounds(rx, y + SoftwareSourcesLayout.CHECK_Y, SoftwareSourcesLayout.RIGHT_W,
                SoftwareSourcesLayout.BOX + 2);
        debug.setBounds(rx, y + SoftwareSourcesLayout.CHECK_Y + SoftwareSourcesLayout.CHECK,
                SoftwareSourcesLayout.RIGHT_W, SoftwareSourcesLayout.BOX + 2);
    }

    private void toggle(final int component) {
        final boolean now = view != null && (component == SourcesPayload.SOURCE_CODE ? view.sourceCode()
                : view.debug());
        PacketDistributor.sendToServer(new SourcesPayload.Choose(host, component, now ? "no" : "yes"));
    }

    private void updateCache() {
        updated = true;
        PacketDistributor.sendToServer(new SourcesPayload.Ask(host));
    }

    /**
     * The window's colours: its pages' side, the chosen page and mirror (Mint's green), the ink on it, the ink of the
     * rest and the dim lines.
     */
    private record Colours(int side, int select, int selectInk, int ink, int dim) {
    }
}
