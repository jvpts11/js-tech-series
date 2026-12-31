/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.layout.RemotePromptLayout;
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
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * The VNC viewer the Unix workstations ran under CDE (computers/docs/design/programs.md): it asks for the VNC server,
 * then shows the far desktop in CDE's frame, titled with the desktop's name, as {@code steve's desktop (mirror:1)}.
 * F8 brings up its menu: dismiss it, quit, the same over the whole screen, which way the clipboard crosses, and the
 * keys a window manager would otherwise keep.
 */
@TextHolder
public final class VncViewerApp extends RemoteViewerApp {

    private final TextField server = new TextField(RemotePayload.MOST_TEXT);
    private final Button ok;
    private boolean menuOpen;
    private boolean quitting;
    private int left;
    private int top;
    private int width;
    private int height;

    static final TextKey TITLE = TextKey.of("jsc.vnc_viewer.title", "VNC Viewer");
    static final TextKey DESKTOP = TextKey.of("jsc.vnc_viewer.desktop", "%s's desktop (%s:1)");
    static final TextKey SERVER = TextKey.of("jsc.vnc_viewer.server", "VNC server:");
    static final TextKey OK = TextKey.of("jsc.vnc_viewer.ok", "OK");
    static final TextKey DISMISS = TextKey.of("jsc.vnc_viewer.dismiss", "Dismiss popup");
    static final TextKey QUIT = TextKey.of("jsc.vnc_viewer.quit", "Quit viewer");
    static final TextKey FULL_SCREEN = TextKey.of("jsc.vnc_viewer.full_screen", "Full screen");
    static final TextKey TO_REMOTE = TextKey.of("jsc.vnc_viewer.to_remote", "Clipboard: local -> remote");
    static final TextKey TO_LOCAL = TextKey.of("jsc.vnc_viewer.to_local", "Clipboard: remote -> local");
    static final TextKey CTRL_ALT_DEL = TextKey.of("jsc.vnc_viewer.ctrl_alt_del", "Send ctrl-alt-del");
    static final TextKey SEND_F8 = TextKey.of("jsc.vnc_viewer.send_f8", "Send F8");
    static final TextKey OFF = TextKey.of("jsc.vnc_viewer.off", "%s (off)");

    private static final TextKey[] ITEMS = {DISMISS, QUIT, FULL_SCREEN, TO_REMOTE, TO_LOCAL, CTRL_ALT_DEL, SEND_F8};
    private static final ResourceLocation PROGRAM = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "vnc_viewer");

    public VncViewerApp(final IHostAddress host) {
        super(host);
        // The window is this one field to fill, so it opens with the keyboard in it.
        root.focus(root.add(server.setOnEnter(this::connectTo)));
        this.ok = root.add(new Button(() -> GameText.resolve(OK), () -> connectTo(server.edit())));
    }

    /** Opens or dismisses the F8 menu, for the client tests. */
    public void pressF8() {
        menuOpen = !menuOpen;
    }

    /** Whether the F8 menu is up, for the client tests. */
    public boolean menuOpen() {
        return menuOpen;
    }

    /** The far desktop's name as the window's title says it. */
    @Override
    public String title() {
        final RemoteView view = view();
        if (view == null) {
            return GameText.resolve(TITLE);
        }
        final String player = Minecraft.getInstance().player == null ? ""
                : Minecraft.getInstance().player.getGameProfile().getName().toLowerCase(Locale.ROOT);
        final String full = view.session().name();
        final int dot = full.indexOf('.');
        return GameText.resolve(DESKTOP.with(player, dot > 0 ? full.substring(0, dot) : full));
    }

    @Override
    public ResourceLocation iconId() {
        return PROGRAM;
    }

    @Override
    public int defaultWidth() {
        return RemotePromptLayout.WIDTH;
    }

    @Override
    public int defaultHeight() {
        return RemotePromptLayout.HEIGHT;
    }

    @Override
    public int minWidth() {
        return RemotePromptLayout.MIN_WIDTH;
    }

    @Override
    public int minHeight() {
        return RemotePromptLayout.MIN_HEIGHT;
    }

    @Override
    public boolean wantsToClose() {
        return quitting;
    }

    @Override
    public void shares(final SharedFields fields) {
        super.shares(fields);
        fields.on("menu", () -> this.menuOpen, told -> this.menuOpen = told);
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                              final int h, final int mouseX, final int mouseY, final float partialTick) {
        this.left = x;
        this.top = y;
        this.width = w;
        this.height = h;
        takeRefusal();
        final RemoteView view = view();
        server.setVisible(view == null);
        ok.setVisible(view == null);
        if (view != null) {
            paintSession(g, x, y, w, h, mouseX, mouseY, partialTick);
        } else {
            skin.panel(g, x, y, w, h);
            Draw.text(g, font, GameText.resolve(SERVER), x + RemotePromptLayout.PAD,
                    y + RemotePromptLayout.PROMPT_Y + 2, skin.text());
            server.setBounds(x + RemotePromptLayout.fieldX(), y + RemotePromptLayout.PROMPT_Y,
                    RemotePromptLayout.fieldW(w), RemotePromptLayout.FIELD_H);
            ok.setBounds(x + w - RemotePromptLayout.PAD - RemotePromptLayout.BUTTON_W, y + RemotePromptLayout.PROMPT_Y,
                    RemotePromptLayout.BUTTON_W, RemotePromptLayout.FIELD_H);
            final List<FormattedCharSequence> why = font.split(Component.literal(refusal),
                    w - 2 * RemotePromptLayout.PAD);
            for (int line = 0; line < why.size() && line < RemotePromptLayout.REFUSAL_LINES; line++) {
                Draw.text(g, font, why.get(line), x + RemotePromptLayout.PAD,
                        y + RemotePromptLayout.REFUSAL_Y + line * RemotePromptLayout.LINE, skin.dim());
            }
            paintSession(g, x, y, 0, 0, mouseX, mouseY, partialTick);
        }
        root.render(g, new UiContext(skin, font, mouseX, mouseY, partialTick));
    }

    /** The F8 menu, over the session. */
    @Override
    public void renderPopups(final GuiGraphics g, final Font font, final int mouseX, final int mouseY,
                             final float partialTick) {
        final RemoteView view = view();
        if (!menuOpen || view == null) {
            return;
        }
        final int mx = menuX();
        final int my = menuY();
        skin.panel(g, mx, my, RemotePromptLayout.MENU_W, RemotePromptLayout.menuH());
        Draw.outline(g, mx, my, RemotePromptLayout.MENU_W, RemotePromptLayout.menuH(), skin.edge());
        for (int n = 0; n < ITEMS.length; n++) {
            final int iy = my + RemotePromptLayout.itemY(n);
            if (mouseX >= mx && mouseX < mx + RemotePromptLayout.MENU_W && mouseY >= iy
                    && mouseY < iy + RemotePromptLayout.ITEM_H) {
                g.fill(mx + RemotePromptLayout.MENU_PAD, iy,
                        mx + RemotePromptLayout.MENU_W - RemotePromptLayout.MENU_PAD, iy + RemotePromptLayout.ITEM_H,
                        skin.listSelect());
            }
            final boolean off = n == 3 && !view.clipboardToRemote() || n == 4 && !view.clipboardToLocal();
            final String words = off ? GameText.resolve(OFF.with(GameText.resolve(ITEMS[n])))
                    : GameText.resolve(ITEMS[n]);
            Draw.text(g, font, Texts.clip(font, words, RemotePromptLayout.MENU_W - 12), mx + 8, iy + 2, skin.text());
            if (RemotePromptLayout.ruleAfter(n)) {
                final int ry = iy + RemotePromptLayout.ITEM_H + RemotePromptLayout.RULE_H / 2;
                g.fill(mx + 4, ry, mx + RemotePromptLayout.MENU_W - 4, ry + 1, skin.edge());
            }
        }
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (menuOpen && view() != null) {
            menuClicked(mouseX, mouseY);
            return;
        }
        super.mouseClicked(window, mouseX, mouseY, button);
    }

    @Override
    protected RemoteProtocol protocol() {
        return RemoteProtocol.VNC;
    }

    /** F8 is the viewer's, as on the real one, whatever the session has. */
    @Override
    protected boolean viewerKey(final int key, final int modifiers) {
        if (key == GLFW.GLFW_KEY_F8 && view() != null) {
            menuOpen = !menuOpen;
            return true;
        }
        return false;
    }

    @Override
    protected void onEnded() {
        menuOpen = false;
    }

    /* A click while the menu is up: on an item, what it does; anywhere, the menu goes. */
    private void menuClicked(final double mouseX, final double mouseY) {
        final RemoteView view = view();
        menuOpen = false;
        final int mx = menuX();
        final int my = menuY();
        if (view == null || mouseX < mx || mouseX >= mx + RemotePromptLayout.MENU_W) {
            return;
        }
        for (int n = 0; n < ITEMS.length; n++) {
            final int iy = my + RemotePromptLayout.itemY(n);
            if (mouseY >= iy && mouseY < iy + RemotePromptLayout.ITEM_H) {
                item(n, view);
                return;
            }
        }
    }

    /* What each item does. */
    private void item(final int n, final RemoteView view) {
        switch (n) {
            case 1 -> {
                disconnect();
                quitting = true;
            }
            case 2 -> {
                final String target = view.session().name();
                disconnect();
                PacketDistributor.sendToServer(new RemotePayload.Connect(host, target,
                        RemoteProtocol.VNC.id(), false));
            }
            case 3 -> view.setClipboardToRemote(!view.clipboardToRemote());
            case 4 -> view.setClipboardToLocal(!view.clipboardToLocal());
            case 5 -> view.key(GLFW.GLFW_KEY_DELETE, 0, GLFW.GLFW_MOD_CONTROL | GLFW.GLFW_MOD_ALT);
            case 6 -> view.key(GLFW.GLFW_KEY_F8, 0, 0);
            default -> {
            }
        }
    }

    /* The menu stands in the middle of the session, as the viewer pops it up. */
    private int menuX() {
        return left + Math.max(0, (width - RemotePromptLayout.MENU_W) / 2);
    }

    private int menuY() {
        return top + Math.max(0, (height - RemotePromptLayout.menuH()) / 3);
    }
}
