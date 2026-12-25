/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.layout.NetworkWirelessLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.network.NetworkWirelessPayload;
import dev.jstech.computers.wireless.NetworkWifi;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Checkbox;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.ScrollPanel;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiComponent;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraCodecs;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The Network Manager's Wireless tab (computers/docs/design/wireless.md): the network's Wi-Fi, which every access point
 * of it carries, by name, with a password it may ask for; and the access points of the network, where each stands,
 * its era, how far it reaches, how many devices are on the network through it and whether it is on. The Wi-Fi is set
 * with Apply; what is typed stays until then, whatever the server says meanwhile.
 *
 * <p>Every position on it is read from {@link NetworkWirelessLayout}, the same numbers its test checks.
 */
@PaletteHolder
final class NetworkWirelessView {

    private final IHostAddress host;
    private final ScrollPanel body = new ScrollPanel();
    private final Sheet sheet = new Sheet();
    private final TextField nameField;
    private final TextField passwordField;
    private final Checkbox showBox;
    private final Checkbox askBox;
    private final Button apply;
    private OsSkin skin = OsSkin.fallback();
    @Nullable
    private NetworkWirelessPayload data;
    /** Whether the password is shown in the clear. */
    private boolean showing;
    /** Whether the Wi-Fi is to ask for its password, as ticked. */
    private boolean asks;
    /** Whether the player changed the Wi-Fi since it was last applied; until then the server's values are not taken. */
    private boolean changed;
    private final Every refresh = new Every(REFRESH_MS);

    private static final long REFRESH_MS = 2_000L;
    /* The access points' table: the name's column starts after the square drawn before it. */
    private static final TableCells.Columns COLUMNS = new TableCells.Columns(NetworkWirelessLayout::columnX,
            width -> NetworkWirelessLayout.columns(), NetworkWirelessLayout.PAD, NetworkWirelessLayout.SQUARE + 4);
    /** The square before an access point and the word of one that is on: app/network_wireless. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/network_wireless",
            new Colours(0xFF1AA39A, 0xFF2EA043));

    NetworkWirelessView(final IHostAddress host) {
        this.host = host;
        body.add(sheet);
        nameField = body.add(new TextField(NetworkWifi.MOST_NAME).setOnEdit(() -> changed = true));
        passwordField = body.add(new TextField(NetworkWifi.MOST_PASSWORD).setMasked(() -> !showing)
                .setOnEdit(() -> changed = true));
        showBox = body.add(new Checkbox(() -> GameText.resolve(NetworkWirelessTexts.SHOW), () -> showing,
                () -> showing = !showing));
        askBox = body.add(new Checkbox(() -> GameText.resolve(NetworkWirelessTexts.ASK), () -> asks, () -> {
            asks = !asks;
            changed = true;
        }));
        apply = body.add(new Button(GameText.resolve(NetworkWirelessTexts.APPLY), this::apply).setPrimary(true));
    }

    /** The scrolling tab, which the window adds to its own components. */
    UiComponent component() {
        return body;
    }

    /** Takes what the server says the tab shows, if it is about this window's Mainframe. */
    void accept(final NetworkWirelessPayload payload) {
        if (!payload.hostPos().equals(host)) {
            return;
        }
        data = payload;
        if (!changed) {
            nameField.sync(payload.name());
            passwordField.sync(payload.password());
            asks = payload.asks();
        }
    }

    /** Asks the server what the tab shows. */
    void request() {
        PacketDistributor.sendToServer(new NetworkWirelessPayload.Request(host));
    }

    /** Whether the server has answered yet. */
    boolean hasState() {
        return data != null;
    }

    /** The middle of the Wi-Fi's name field, of its password field, or of Apply, by {@code what}; for tests. */
    int[] point(final String what) {
        return switch (what) {
            case "password" -> passwordField.center();
            case "apply" -> apply.center();
            default -> nameField.center();
        };
    }

    /** How many access points the network has, as the server last said; for the line over the tabs. */
    int points() {
        return data == null ? 0 : data.points().size();
    }

    /** Lays the tab out in the rectangle the window gives it, and keeps it fresh while it shows. */
    void layout(final int x, final int y, final int width, final int height, final boolean shown, final OsSkin osSkin,
                final Font measure) {
        skin = osSkin;
        body.setVisible(shown && data != null);
        if (!shown) {
            return;
        }
        if (!OffscreenDesktop.drawingFace() && refresh.due()) {
            request();
        }
        if (data == null) {
            return;
        }
        body.setBounds(x, y, width, height);
        final int contentW = width - NetworkWirelessLayout.PAD - 1;
        final int contentH = NetworkWirelessLayout.height(data.points().size());
        body.setContentHeight(contentH);
        sheet.setBounds(x, body.contentY(0), contentW, contentH);
        final int fieldW = NetworkWirelessLayout.fieldWidth(contentW);
        nameField.setBounds(x + NetworkWirelessLayout.FIELD_X, body.contentY(NetworkWirelessLayout.NAME_Y), fieldW,
                NetworkWirelessLayout.FIELD_H);
        passwordField.setBounds(x + NetworkWirelessLayout.FIELD_X, body.contentY(NetworkWirelessLayout.PASSWORD_Y),
                fieldW, NetworkWirelessLayout.FIELD_H);
        showBox.setBounds(x + NetworkWirelessLayout.showX(contentW),
                body.contentY(NetworkWirelessLayout.PASSWORD_Y + 2), boxWidth(measure, NetworkWirelessTexts.SHOW),
                NetworkWirelessLayout.LINE_H);
        final int applyW = measure.width(apply.label()) + 14;
        final int applyX = contentW - NetworkWirelessLayout.PAD - applyW;
        apply.setBounds(x + applyX, body.contentY(NetworkWirelessLayout.APPLY_Y), applyW,
                NetworkWirelessLayout.BUTTON_H);
        apply.setEnabled(changed && applyable());
        askBox.setBounds(x + NetworkWirelessLayout.LABEL_X, body.contentY(NetworkWirelessLayout.ASK_Y),
                Math.min(boxWidth(measure, NetworkWirelessTexts.ASK), applyX - 4 - NetworkWirelessLayout.LABEL_X),
                NetworkWirelessLayout.LINE_H);
    }

    /* A box with its word: the box, the gap before the word, the word, and a little room after. */
    private static int boxWidth(final Font measure, final TextKey word) {
        return NetworkWirelessLayout.BOX + NetworkWirelessLayout.BOX_GAP + measure.width(GameText.resolve(word)) + 2;
    }

    /* Whether what is set can be applied: a Wi-Fi that asks for a password needs one. */
    private boolean applyable() {
        return !asks || !passwordField.edit().isEmpty();
    }

    private void apply() {
        if (!applyable()) {
            return;
        }
        PacketDistributor.sendToServer(new NetworkWirelessPayload.Set(host, nameField.edit().strip(),
                passwordField.edit(), asks));
        changed = false;
    }

    // drawing the tab

    private void render(final GuiGraphics g, final Font f, final int x, final int y, final int w) {
        band(g, f, x, y + NetworkWirelessLayout.WIFI_HEADING_Y, w,
                GameText.resolve(NetworkWirelessTexts.WIFI_HEADING));
        final int labelRoom = NetworkWirelessLayout.FIELD_X - NetworkWirelessLayout.LABEL_X - 4;
        Draw.text(g, f, Texts.clip(f, GameText.resolve(NetworkWirelessTexts.NAME), labelRoom),
                x + NetworkWirelessLayout.LABEL_X, y + NetworkWirelessLayout.NAME_Y + 2, skin.text());
        Draw.text(g, f, Texts.clip(f, GameText.resolve(NetworkWirelessTexts.PASSWORD), labelRoom),
                x + NetworkWirelessLayout.LABEL_X, y + NetworkWirelessLayout.PASSWORD_Y + 2, skin.text());
        final int noteX = x + NetworkWirelessLayout.LABEL_X + NetworkWirelessLayout.BOX + NetworkWirelessLayout.BOX_GAP;
        final TextKey under = asks && passwordField.edit().isEmpty() ? NetworkWirelessTexts.NEEDS_PASSWORD
                : NetworkWirelessTexts.OPEN_NOTE;
        Draw.text(g, f, Texts.clip(f, GameText.resolve(under), x + w - NetworkWirelessLayout.PAD - noteX), noteX,
                y + NetworkWirelessLayout.OPEN_NOTE_Y, skin.dim());

        final List<NetworkWirelessPayload.Point> points = data.points();
        band(g, f, x, y + NetworkWirelessLayout.POINTS_HEADING_Y, w,
                GameText.resolve(NetworkWirelessTexts.POINTS_HEADING.with(points.size())));
        final int columnsY = y + NetworkWirelessLayout.COLUMNS_Y;
        g.fill(x, columnsY, x + w, columnsY + NetworkWirelessLayout.COLUMNS_H, skin.panelBg());
        final TextKey[] headings = {NetworkWirelessTexts.POINT_COLUMN, NetworkWirelessTexts.WHERE_COLUMN,
            NetworkWirelessTexts.ERA_COLUMN, NetworkWirelessTexts.REACH_COLUMN, NetworkWirelessTexts.DEVICES_COLUMN,
            NetworkWirelessTexts.STATE_COLUMN};
        for (int i = 0; i < headings.length; i++) {
            cell(g, f, x, w, i, columnsY + 2, GameText.resolve(headings[i]), skin.dim());
        }
        for (int i = 0; i < points.size(); i++) {
            final NetworkWirelessPayload.Point point = points.get(i);
            final int rowY = y + NetworkWirelessLayout.ROWS_Y + i * NetworkWirelessLayout.ROW_H;
            final int squareX = x + NetworkWirelessLayout.columnX(w, 0);
            g.fill(squareX, rowY + 3, squareX + NetworkWirelessLayout.SQUARE, rowY + 3 + NetworkWirelessLayout.SQUARE,
                    PALETTE.get().point());
            final String[] cells = {point.name(), GameText.resolve(NetworkWirelessTexts.WHERE.with(point.pos().getX(),
                    point.pos().getY(), point.pos().getZ())), eraName(point.era()),
                GameText.resolve(NetworkWirelessTexts.REACH.with(point.reach())), String.valueOf(point.devices()),
                GameText.resolve(point.on() ? NetworkWirelessTexts.ON : NetworkWirelessTexts.OFF)};
            for (int c = 0; c < cells.length; c++) {
                final int colour = c == cells.length - 1 ? (point.on() ? good() : skin.dim()) : skin.text();
                cell(g, f, x, w, c, rowY + 2, cells[c], colour);
            }
        }
        if (points.isEmpty()) {
            Draw.text(g, f, GameText.resolve(NetworkWirelessTexts.NO_POINTS), x + NetworkWirelessLayout.PAD,
                    y + NetworkWirelessLayout.ROWS_Y + 2, skin.dim());
        }
        final List<String> note = wrap(f, GameText.resolve(NetworkWirelessTexts.NOTE),
                w - 2 * NetworkWirelessLayout.PAD);
        for (int i = 0; i < note.size() && i < NetworkWirelessLayout.NOTE_LINES; i++) {
            Draw.text(g, f, note.get(i), x + NetworkWirelessLayout.PAD,
                    y + NetworkWirelessLayout.noteY(points.size()) + i * NetworkWirelessLayout.LINE_H, skin.dim());
        }
    }

    /* A section's heading on its band, as the desktop marks a group. */
    private void band(final GuiGraphics g, final Font f, final int x, final int y, final int w, final String text) {
        g.fill(x, y, x + w, y + NetworkWirelessLayout.HEADING_H, skin.listHover());
        Draw.text(g, f, Texts.clip(f, text, w - 2 * NetworkWirelessLayout.PAD), x + NetworkWirelessLayout.PAD, y + 2,
                skin.text());
    }

    /* A cell of the table, clipped to its column; the name's column starts after the square. */
    private static void cell(final GuiGraphics g, final Font f, final int x, final int w, final int column,
                             final int y, final String text, final int colour) {
        TableCells.draw(g, f, COLUMNS, x, w, column, y, text, colour);
    }

    /* The era's name by its place among the eras; empty for a place no era holds. */
    private static String eraName(final int place) {
        final Era era = EraCodecs.orNone(place);
        return era == null ? "" : GameText.resolve(era.text());
    }

    private static int good() {
        return PALETTE.get().on();
    }

    /** {@code text} broken into lines no wider than {@code width}, at the spaces. */
    private static List<String> wrap(final Font font, final String text, final int width) {
        final List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (final String word : text.split(" ")) {
            final String tried = line.isEmpty() ? word : line + " " + word;
            if (font.width(tried) <= width || line.isEmpty()) {
                line = new StringBuilder(tried);
            } else {
                lines.add(line.toString());
                line = new StringBuilder(word);
            }
        }
        if (!line.isEmpty()) {
            lines.add(line.toString());
        }
        return lines;
    }

    /** The tab's content, drawn in one pass under its fields and boxes. */
    private final class Sheet extends UiComponent {
        @Override
        public void render(final GuiGraphics g, final UiContext ctx) {
            if (data != null) {
                NetworkWirelessView.this.render(g, ctx.font(), x(), y(), width());
            }
        }
    }

    /** The tab's colours: the square before an access point, and the word of one that is on. */
    private record Colours(int point, int on) {
    }
}
