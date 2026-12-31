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
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * KRDC, KDE's remote desktop client (computers/docs/design/programs.md): Breeze's window with its menus, the toolbar
 * (New Connection, Full Screen, View Only, Disconnect), the protocol beside the address and Connect, the session in
 * its tab, scaled to the window, and what the line gives on the status line.
 */
@TextHolder
public final class KrdcApp extends RemoteViewerApp {

    private final TextField address = new TextField(RemotePayload.MOST_TEXT);
    private final Button connect;
    private final ProgramMenus menus = new ProgramMenus(this, "krdc")
            .file(FILE, () -> List.of(ProgramMenus.item(NEW_CONNECTION, true, this::startAnew),
                    ProgramMenus.item(DISCONNECT, this.view() != null, this::disconnect)))
            .add(VIEW, () -> List.of(ProgramMenus.item(FULL_SCREEN, this.view() != null, this::fillScreen),
                    ProgramMenus.item(VIEW_ONLY, this.view() != null, this::turnWatching))).help(HELP);
    private RemoteProtocol chosen = RemoteProtocol.VNC;
    private int left;
    private int top;

    static final TextKey TITLE = TextKey.of("jsc.krdc.title", "KRDC");
    static final TextKey TITLE_ON = TextKey.of("jsc.krdc.title_on", "%s - KRDC");
    static final TextKey FILE = TextKey.of("jsc.krdc.file", "File");
    static final TextKey VIEW = TextKey.of("jsc.krdc.view", "View");
    static final TextKey HELP = TextKey.of("jsc.krdc.help", "Help");
    static final TextKey NEW_CONNECTION = TextKey.of("jsc.krdc.new_connection", "New Connection");
    static final TextKey FULL_SCREEN = TextKey.of("jsc.krdc.full_screen", "Full Screen");
    static final TextKey VIEW_ONLY = TextKey.of("jsc.krdc.view_only", "View Only");
    static final TextKey DISCONNECT = TextKey.of("jsc.krdc.disconnect", "Disconnect");
    static final TextKey CONNECT = TextKey.of("jsc.krdc.connect", "Connect");
    static final TextKey SCALED = TextKey.of("jsc.krdc.scaled", "%s · scaled to the window");
    static final TextKey READY = TextKey.of("jsc.krdc.ready", "Type an address and Connect.");
    static final TextKey CLOSE_TAB = TextKey.of("jsc.krdc.close_tab", "x");
    static final TextKey VNC_CHOICE = TextKey.of("jsc.krdc.vnc_choice", "vnc  v");
    static final TextKey RDP_CHOICE = TextKey.of("jsc.krdc.rdp_choice", "rdp  v");

    /* The toolbar, from its left edge. */
    private static final List<TextKey> TOOLS = List.of(NEW_CONNECTION, FULL_SCREEN, VIEW_ONLY, DISCONNECT);
    private static final ResourceLocation PROGRAM = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "krdc");

    public KrdcApp(final IHostAddress host) {
        super(host);
        // The window opens to be told where to connect, so the keyboard is in the address from the start.
        root.focus(root.add(address.setOnEnter(this::connectTo)));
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
    public void shares(final SharedFields fields) {
        super.shares(fields);
        fields.one("protocol", () -> this.chosen, told -> this.chosen = told, RemoteProtocol.values());
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                              final int h, final int mouseX, final int mouseY, final float partialTick) {
        this.left = x;
        this.top = y;
        takeRefusal();
        final Tones tones = Tones.of(skin);
        final RemoteView view = view();
        g.fill(x, y, x + w, y + h, skin.windowBg());
        for (int n = 0; n < TOOLS.size(); n++) {
            final int wide = KrdcLayout.toolW(n);
            final TextKey tool = TOOLS.get(n);
            skin.button(g, font, x + KrdcLayout.toolX(n), y + KrdcLayout.TOOL_Y, wide, KrdcLayout.TOOL_H,
                    Texts.clip(font, GameText.resolve(tool), wide - 6), false,
                    tool == VIEW_ONLY && view != null && view.viewOnly(), false,
                    tool == NEW_CONNECTION || view != null);
        }
        g.fill(x, y + KrdcLayout.RULE_Y, x + w, y + KrdcLayout.RULE_Y + 1, tones.line());
        final int ay = y + KrdcLayout.ADDRESS_Y;
        skin.button(g, font, x + KrdcLayout.PAD, ay, KrdcLayout.PROTOCOL_W, KrdcLayout.FIELD_H,
                GameText.resolve(chosen == RemoteProtocol.RDP ? RDP_CHOICE : VNC_CHOICE), false, false, false);
        address.setBounds(x + KrdcLayout.fieldX(), ay, KrdcLayout.fieldW(w), KrdcLayout.FIELD_H);
        connect.setBounds(x + KrdcLayout.connectX(w), ay, KrdcLayout.CONNECT_W, KrdcLayout.FIELD_H);
        if (view != null) {
            final int tabY = y + KrdcLayout.TAB_Y;
            g.fill(x + KrdcLayout.PAD, tabY, x + KrdcLayout.PAD + KrdcLayout.TAB_W, tabY + KrdcLayout.TAB_H,
                    skin.fieldBg());
            Draw.outline(g, x + KrdcLayout.PAD, tabY, KrdcLayout.TAB_W, KrdcLayout.TAB_H, tones.line());
            Draw.text(g, font, Texts.clip(font, view.session().name(), KrdcLayout.TAB_W - 16), x + KrdcLayout.PAD + 3,
                    tabY + 2, skin.text());
            Draw.text(g, font, GameText.resolve(CLOSE_TAB), x + KrdcLayout.PAD + KrdcLayout.TAB_W - 9, tabY + 2,
                    skin.dim());
        }
        paintSession(g, x + KrdcLayout.PAD, y + KrdcLayout.SESSION_Y, w - 2 * KrdcLayout.PAD,
                KrdcLayout.sessionH(h), mouseX, mouseY, partialTick);
        final String status = view != null ? GameText.resolve(SCALED.with(view.line()))
                : refusal.isEmpty() ? GameText.resolve(READY) : refusal;
        Draw.text(g, font, Texts.clip(font, status, w - 2 * KrdcLayout.PAD - 4), x + KrdcLayout.PAD + 2,
                y + h - KrdcLayout.STATUS_H + 2, view == null && !refusal.isEmpty() ? tones.bad() : skin.dim());
        final UiContext ctx = new UiContext(skin, font, mouseX, mouseY, partialTick);
        root.render(g, ctx);
        menus.render(g, ctx, x, y, w, h);
    }

    /** A menu that is open lies over the session, so it hears of a click first. */
    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (!menus.clicked(mouseX, mouseY, button)) {
            super.mouseClicked(window, mouseX, mouseY, button);
        }
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return menus.keyPressed(key, scanCode, modifiers) || super.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean wantsEscape() {
        return menus.isOpen() || super.wantsEscape();
    }

    @Override
    protected RemoteProtocol protocol() {
        return chosen;
    }

    @Override
    protected void chromeClicked(final double mouseX, final double mouseY, final int button) {
        final RemoteView view = view();
        if (mouseY >= top + KrdcLayout.TOOL_Y && mouseY < top + KrdcLayout.TOOL_Y + KrdcLayout.TOOL_H) {
            for (int n = 0; n < TOOLS.size(); n++) {
                final int tx = left + KrdcLayout.toolX(n);
                if (mouseX >= tx && mouseX < tx + KrdcLayout.toolW(n)) {
                    use(TOOLS.get(n));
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

    private void use(final TextKey tool) {
        if (tool == NEW_CONNECTION) {
            startAnew();
        } else if (tool == FULL_SCREEN) {
            fillScreen();
        } else if (tool == VIEW_ONLY) {
            turnWatching();
        } else {
            disconnect();
        }
    }

    private void startAnew() {
        disconnect();
        address.set("");
        root.focus(address);
    }

    /* The session again, over the whole screen. */
    private void fillScreen() {
        final RemoteView view = view();
        if (view != null) {
            final String target = view.session().name();
            disconnect();
            PacketDistributor.sendToServer(new RemotePayload.Connect(host, target, chosen.id(), false));
        }
    }

    private void turnWatching() {
        final RemoteView view = view();
        if (view != null) {
            view.setViewOnly(!view.viewOnly());
        }
    }
}
