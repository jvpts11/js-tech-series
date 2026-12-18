/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.layout.KrdcLayout;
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
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * KRDC, KDE's remote desktop client (computers/docs/design/programs.md): Breeze's window with its menus, the toolbar
 * (New Connection, Full Screen, View Only, Screenshot, Disconnect), the protocol beside the address and Connect, the
 * session in its tab, scaled to the window, and what the line gives on the status line.
 */
@TextHolder
@PaletteHolder
public final class KrdcApp extends RemoteViewerApp {

    private final TextField address = new TextField(RemotePayload.MOST_TEXT);
    private final Button connect;
    private RemoteProtocol chosen = RemoteProtocol.VNC;
    private int left;
    private int top;

    static final TextKey TITLE = TextKey.of("jsc.krdc.title", "KRDC");
    static final TextKey TITLE_ON = TextKey.of("jsc.krdc.title_on", "%s - KRDC");
    static final TextKey FILE = TextKey.of("jsc.krdc.file", "File");
    static final TextKey VIEW = TextKey.of("jsc.krdc.view", "View");
    static final TextKey SETTINGS = TextKey.of("jsc.krdc.settings", "Settings");
    static final TextKey HELP = TextKey.of("jsc.krdc.help", "Help");
    static final TextKey NEW_CONNECTION = TextKey.of("jsc.krdc.new_connection", "New Connection");
    static final TextKey FULL_SCREEN = TextKey.of("jsc.krdc.full_screen", "Full Screen");
    static final TextKey VIEW_ONLY = TextKey.of("jsc.krdc.view_only", "View Only");
    static final TextKey SCREENSHOT = TextKey.of("jsc.krdc.screenshot", "Screenshot");
    static final TextKey DISCONNECT = TextKey.of("jsc.krdc.disconnect", "Disconnect");
    static final TextKey CONNECT = TextKey.of("jsc.krdc.connect", "Connect");
    static final TextKey SCALED = TextKey.of("jsc.krdc.scaled", "%s · scaled to the window");
    static final TextKey READY = TextKey.of("jsc.krdc.ready", "Type an address and Connect.");
    static final TextKey CLOSE_TAB = TextKey.of("jsc.krdc.close_tab", "x");
    static final TextKey VNC_CHOICE = TextKey.of("jsc.krdc.vnc_choice", "vnc  v");
    static final TextKey RDP_CHOICE = TextKey.of("jsc.krdc.rdp_choice", "rdp  v");

    private static final TextKey[] MENUS = {FILE, VIEW, SETTINGS, HELP};
    private static final TextKey[] TOOLS = {NEW_CONNECTION, FULL_SCREEN, VIEW_ONLY, SCREENSHOT, DISCONNECT};
    private static final int SCREENSHOT_TOOL = 3;
    private static final int DISCONNECT_TOOL = 4;
    private static final ResourceLocation PROGRAM = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "krdc");
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/krdc",
            new Colours(0xFFEFF0F1, 0xFF232629, 0xFF7F8C8D, 0xFF3DAEE9, 0xFFDA4453, 0xFFBDC3C7, 0xFFFCFCFC,
                    0xFFC9CBCD));

    public KrdcApp(final IHostAddress host) {
        super(host);
        root.add(address.setOnCommit(this::connectTo));
        this.connect = root.add(new Button(() -> GameText.resolve(CONNECT), () -> connectTo(address.edit())));
    }

    @Override
    public String title() {
        final RemoteView view = view();
        return view == null ? GameText.resolve(TITLE) : GameText.resolve(TITLE_ON.with(view.session().name()));
    }

    @Override
    public ResourceLocation iconId() {
        return PROGRAM;
    }

    @Override
    public int defaultWidth() {
        return KrdcLayout.WIDTH;
    }

    @Override
    public int defaultHeight() {
        return KrdcLayout.HEIGHT;
    }

    @Override
    public int minWidth() {
        return KrdcLayout.MIN_WIDTH;
    }

    @Override
    public int minHeight() {
        return KrdcLayout.MIN_HEIGHT;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                              final int h, final int mouseX, final int mouseY, final float partialTick) {
        this.left = x;
        this.top = y;
        takeRefusal();
        final Colours c = PALETTE.get();
        final RemoteView view = view();
        g.fill(x, y, x + w, y + h, c.ground());
        for (int n = 0; n < MENUS.length; n++) {
            Draw.text(g, font, GameText.resolve(MENUS[n]), x + KrdcLayout.menuX(n), y + KrdcLayout.MENU_Y, c.ink());
        }
        for (int n = 0; n < TOOLS.length; n++) {
            final int tx = x + KrdcLayout.toolX(n);
            final int ty = y + KrdcLayout.TOOL_Y;
            final boolean usable = n != SCREENSHOT_TOOL && (n == 0 || view != null);
            if (n == 2 && view != null && view.viewOnly()) {
                g.fill(tx, ty, tx + KrdcLayout.toolW(n), ty + KrdcLayout.TOOL_H, c.pressed());
            }
            g.fill(tx + 2, ty + 3, tx + 2 + KrdcLayout.SQUARE, ty + 3 + KrdcLayout.SQUARE,
                    n == DISCONNECT_TOOL ? c.red() : c.blue());
            Draw.text(g, font, Texts.clip(font, GameText.resolve(TOOLS[n]), KrdcLayout.toolW(n) - 12),
                    tx + 4 + KrdcLayout.SQUARE, ty + 2, usable ? c.ink() : c.dim());
        }
        g.fill(x, y + KrdcLayout.RULE_Y, x + w, y + KrdcLayout.RULE_Y + 1, c.rule());
        final int ay = y + KrdcLayout.ADDRESS_Y;
        box(g, x + KrdcLayout.PAD, ay, KrdcLayout.PROTOCOL_W, KrdcLayout.FIELD_H, c.field(), c.rule());
        Draw.text(g, font, GameText.resolve(chosen == RemoteProtocol.RDP ? RDP_CHOICE : VNC_CHOICE),
                x + KrdcLayout.PAD + 3, ay + 2, c.ink());
        address.setBounds(x + KrdcLayout.fieldX(), ay, KrdcLayout.fieldW(w), KrdcLayout.FIELD_H);
        connect.setBounds(x + KrdcLayout.connectX(w), ay, KrdcLayout.CONNECT_W, KrdcLayout.FIELD_H);
        if (view != null) {
            final int tabY = y + KrdcLayout.TAB_Y;
            box(g, x + KrdcLayout.PAD, tabY, KrdcLayout.TAB_W, KrdcLayout.TAB_H, c.field(), c.rule());
            Draw.text(g, font, Texts.clip(font, view.session().name(), KrdcLayout.TAB_W - 16), x + KrdcLayout.PAD + 3,
                    tabY + 2, c.ink());
            Draw.text(g, font, GameText.resolve(CLOSE_TAB), x + KrdcLayout.PAD + KrdcLayout.TAB_W - 9, tabY + 2,
                    c.dim());
        }
        paintSession(g, x + KrdcLayout.PAD, y + KrdcLayout.SESSION_Y, w - 2 * KrdcLayout.PAD,
                KrdcLayout.sessionH(h), mouseX, mouseY, partialTick);
        final String status = view != null ? GameText.resolve(SCALED.with(view.line()))
                : refusal.isEmpty() ? GameText.resolve(READY) : refusal;
        Draw.text(g, font, Texts.clip(font, status, w - 2 * KrdcLayout.PAD - 4), x + KrdcLayout.PAD + 2,
                y + h - KrdcLayout.STATUS_H + 2, view == null && !refusal.isEmpty() ? c.red() : c.dim());
        root.render(g, new UiContext(skin, font, mouseX, mouseY, partialTick));
    }

    @Override
    protected RemoteProtocol protocol() {
        return chosen;
    }

    @Override
    protected void chromeClicked(final double mouseX, final double mouseY, final int button) {
        final RemoteView view = view();
        if (mouseY >= top + KrdcLayout.TOOL_Y && mouseY < top + KrdcLayout.TOOL_Y + KrdcLayout.TOOL_H) {
            for (int n = 0; n < TOOLS.length; n++) {
                final int tx = left + KrdcLayout.toolX(n);
                if (mouseX >= tx && mouseX < tx + KrdcLayout.toolW(n)) {
                    tool(n, view);
                    return;
                }
            }
        }
        final int ay = top + KrdcLayout.ADDRESS_Y;
        if (mouseY >= ay && mouseY < ay + KrdcLayout.FIELD_H && mouseX >= left + KrdcLayout.PAD
                && mouseX < left + KrdcLayout.PAD + KrdcLayout.PROTOCOL_W) {
            chosen = chosen == RemoteProtocol.VNC ? RemoteProtocol.RDP : RemoteProtocol.VNC;
            return;
        }
        final int tabY = top + KrdcLayout.TAB_Y;
        final int closeX = left + KrdcLayout.PAD + KrdcLayout.TAB_W - 12;
        if (view != null && mouseY >= tabY && mouseY < tabY + KrdcLayout.TAB_H && mouseX >= closeX
                && mouseX < closeX + 12) {
            disconnect();
        }
    }

    /* A toolbar button: a new connection, the same over the whole screen, watching only, or ending it. */
    private void tool(final int n, @Nullable final RemoteView view) {
        switch (n) {
            case 0 -> {
                disconnect();
                address.set("");
            }
            case 1 -> {
                if (view != null) {
                    final String target = view.session().name();
                    disconnect();
                    PacketDistributor.sendToServer(new RemotePayload.Connect(host, target, chosen.id(), false));
                }
            }
            case 2 -> {
                if (view != null) {
                    view.setViewOnly(!view.viewOnly());
                }
            }
            case DISCONNECT_TOOL -> disconnect();
            default -> {
            }
        }
    }

    private static void box(final GuiGraphics g, final int x, final int y, final int w, final int h,
                            final int fill, final int edge) {
        g.fill(x, y, x + w, y + h, fill);
        Draw.outline(g, x, y, w, h, edge);
    }

    /**
     * Breeze's colours: the window's ground, the ink and the dim ink, the toolbar's blue and red, the rules, a
     * field's ground, and a toolbar button held down.
     */
    private record Colours(int ground, int ink, int dim, int blue, int red, int rule, int field, int pressed) {
    }
}
