/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.layout.ConnectionsLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.network.RemotePayload;
import dev.jstech.computers.remote.RemoteProtocol;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * GNOME's Connections (computers/docs/design/programs.md): the address to connect to, over VNC unless it says
 * {@code rdp://}, and the network's computers a row each; connected, the far screen fills the window under a band with
 * the way back, the computer's name and what the line gives.
 */
@TextHolder
@PaletteHolder
public final class ConnectionsApp extends RemoteViewerApp {

    private final TextField address = new TextField(RemotePayload.MOST_TEXT);
    private final Button connect;
    private int left;
    private int top;
    private int width;

    static final TextKey TITLE = TextKey.of("jsc.connections.title", "Connections");
    static final TextKey CONNECT = TextKey.of("jsc.connections.connect", "Connect");
    static final TextKey HINT = TextKey.of("jsc.connections.hint", "vnc://name or rdp://name");
    static final TextKey BACK = TextKey.of("jsc.connections.back", "<");

    private static final ResourceLocation PROGRAM = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "connections");
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/connections",
            new Colours(0xFFFAFAFA, 0xFFEBEBEB, 0xFFCFCFCF, 0xFF2E3436, 0xFF77767B, 0xFFE0E0E0, 0xFFC01C28));

    public ConnectionsApp(final IHostAddress host) {
        super(host);
        // The window opens to be told where to connect, so the keyboard is in the address from the start.
        root.focus(root.add(address.setOnEnter(this::connectTo).setPlaceholder(GameText.resolve(HINT))));
        this.connect = root.add(new Button(() -> GameText.resolve(CONNECT), () -> connectTo(address.edit()))
                .setPrimary(true));
        RemoteBar.askTargets(host);
    }

    @Override
    public String title() {
        return GameText.resolve(TITLE);
    }

    @Override
    public ResourceLocation iconId() {
        return PROGRAM;
    }

    @Override
    public int defaultWidth() {
        return ConnectionsLayout.WIDTH;
    }

    @Override
    public int defaultHeight() {
        return ConnectionsLayout.HEIGHT;
    }

    @Override
    public int minWidth() {
        return ConnectionsLayout.MIN_WIDTH;
    }

    @Override
    public int minHeight() {
        return ConnectionsLayout.MIN_HEIGHT;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                              final int h, final int mouseX, final int mouseY, final float partialTick) {
        this.left = x;
        this.top = y;
        this.width = w;
        takeRefusal();
        final Colours c = PALETTE.get();
        final RemoteView view = view();
        g.fill(x, y, x + w, y + h, c.ground());
        g.fill(x, y, x + w, y + ConnectionsLayout.BAND_H, c.band());
        g.fill(x, y + ConnectionsLayout.BAND_H, x + w, y + ConnectionsLayout.BAND_H + 1, c.rule());
        address.setVisible(view == null);
        connect.setVisible(view == null);
        if (view != null) {
            final int by = y + (ConnectionsLayout.BAND_H - ConnectionsLayout.BACK) / 2;
            g.fill(x + 4, by, x + 4 + ConnectionsLayout.BACK, by + ConnectionsLayout.BACK, c.button());
            Draw.text(g, font, GameText.resolve(BACK), x + 7, by + 2, c.ink());
            final String name = view.session().name();
            final int nameX = x + 4 + ConnectionsLayout.BACK + 8;
            Draw.text(g, font, Texts.clip(font, name, w / 2), nameX, y + 3, c.ink());
            Draw.text(g, font, Texts.clip(font, view.line(), w - (nameX - x) - font.width(name) - 16),
                    nameX + font.width(name) + 8, y + 3, c.dim());
            paintSession(g, x, y + ConnectionsLayout.BAND_H + 1, w, h - ConnectionsLayout.BAND_H - 1, mouseX, mouseY,
                    partialTick);
        } else {
            final String title = GameText.resolve(TITLE);
            Draw.text(g, font, title, x + (w - font.width(title)) / 2, y + 3, c.ink());
            address.setBounds(x + ConnectionsLayout.PAD, y + ConnectionsLayout.FIELD_Y,
                    w - 2 * ConnectionsLayout.PAD - ConnectionsLayout.CONNECT_W - 4, ConnectionsLayout.FIELD_H);
            connect.setBounds(x + w - ConnectionsLayout.PAD - ConnectionsLayout.CONNECT_W,
                    y + ConnectionsLayout.FIELD_Y, ConnectionsLayout.CONNECT_W, ConnectionsLayout.FIELD_H);
            drawList(g, font, c, x, y, w, h);
            paintSession(g, x, y, 0, 0, mouseX, mouseY, partialTick);
        }
        root.render(g, new UiContext(skin, font, mouseX, mouseY, partialTick));
    }

    @Override
    protected RemoteProtocol protocol() {
        return RemoteProtocol.VNC;
    }

    @Override
    protected void chromeClicked(final double mouseX, final double mouseY, final int button) {
        if (view() != null) {
            final int by = top + (ConnectionsLayout.BAND_H - ConnectionsLayout.BACK) / 2;
            if (mouseX >= left + 4 && mouseX < left + 4 + ConnectionsLayout.BACK && mouseY >= by
                    && mouseY < by + ConnectionsLayout.BACK) {
                disconnect();
            }
            return;
        }
        final List<RemotePayload.Target> targets = RemoteBar.targetsOf(host);
        final int row = (int) Math.floor((mouseY - top - ConnectionsLayout.LIST_Y) / ConnectionsLayout.ROW);
        if (mouseY >= top + ConnectionsLayout.LIST_Y && mouseX >= left + ConnectionsLayout.PAD
                && mouseX < left + width - ConnectionsLayout.PAD && row >= 0 && row < targets.size()) {
            address.set(targets.get(row).fullName());
            connectTo(targets.get(row).fullName());
        }
    }

    /* The network's computers, a row each: the name its owner gave it, then its full name. */
    private void drawList(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                          final int w, final int h) {
        final List<RemotePayload.Target> targets = RemoteBar.targetsOf(host);
        final int rows = Math.min(targets.size(), ConnectionsLayout.rows(h));
        for (int i = 0; i < rows; i++) {
            final RemotePayload.Target target = targets.get(i);
            final int ry = y + ConnectionsLayout.LIST_Y + i * ConnectionsLayout.ROW;
            g.fill(x + ConnectionsLayout.PAD, ry, x + w - ConnectionsLayout.PAD, ry + ConnectionsLayout.ROW - 2,
                    c.band());
            Draw.text(g, font, Texts.clip(font, target.name(), w - 2 * ConnectionsLayout.PAD - 8),
                    x + ConnectionsLayout.PAD + 4, ry + 1, c.ink());
            Draw.text(g, font, Texts.clip(font, target.fullName(), w - 2 * ConnectionsLayout.PAD - 8),
                    x + ConnectionsLayout.PAD + 4, ry + 10, c.dim());
        }
        if (!refusal.isEmpty()) {
            Draw.text(g, font, Texts.clip(font, refusal, w - 2 * ConnectionsLayout.PAD), x + ConnectionsLayout.PAD,
                    y + h - 12, c.refused());
        }
    }

    /**
     * Adwaita's colours: the window's ground, the band and a row, the band's rule, the ink, the dim ink, a flat
     * button, and a connection turned away.
     */
    private record Colours(int ground, int band, int rule, int ink, int dim, int button, int refused) {
    }
}
