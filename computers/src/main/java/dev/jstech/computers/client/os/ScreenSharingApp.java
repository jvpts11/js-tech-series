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
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;

/**
 * The Quince's Screen Sharing (computers/docs/design/programs.md): it asks which computer to connect to, then shows
 * the other Quince's screen in its window, both of you seeing and using it, the window named for the computer.
 */
@TextHolder
public final class ScreenSharingApp extends RemoteViewerApp {

    private final TextField address = new TextField(RemotePayload.MOST_TEXT);
    private final Button connect;

    static final TextKey TITLE = TextKey.of("jsc.screen_sharing.title", "Screen Sharing");
    static final TextKey TITLE_ON = TextKey.of("jsc.screen_sharing.title_on", "Screen Sharing: %s");
    static final TextKey CONNECT_TO = TextKey.of("jsc.screen_sharing.connect_to", "Connect to:");
    static final TextKey CONNECT = TextKey.of("jsc.screen_sharing.connect", "Connect");

    private static final ResourceLocation PROGRAM = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "screen_sharing");

    public ScreenSharingApp(final IHostAddress host) {
        super(host);
        // The window opens to be told where to connect, so the keyboard is in the address from the start.
        root.focus(root.add(address.setOnEnter(this::connectTo)));
        this.connect = root.add(new Button(() -> GameText.resolve(CONNECT), () -> connectTo(address.edit()))
                .setPrimary(true));
    }

    @Override
    public String title() {
        final RemoteView view = view();
        return view == null ? GameText.resolve(TITLE)
                : GameText.resolve(TITLE_ON.with(RemoteSessionApp.named(view.session())));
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
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                              final int h, final int mouseX, final int mouseY, final float partialTick) {
        takeRefusal();
        final RemoteView view = view();
        address.setVisible(view == null);
        connect.setVisible(view == null);
        if (view != null) {
            paintSession(g, x, y, w, h, mouseX, mouseY, partialTick);
        } else {
            skin.panel(g, x, y, w, h);
            Draw.text(g, font, GameText.resolve(CONNECT_TO), x + RemotePromptLayout.PAD,
                    y + RemotePromptLayout.PROMPT_Y + 2, skin.text());
            address.setBounds(x + RemotePromptLayout.fieldX(), y + RemotePromptLayout.PROMPT_Y,
                    RemotePromptLayout.fieldW(w), RemotePromptLayout.FIELD_H);
            connect.setBounds(x + w - RemotePromptLayout.PAD - RemotePromptLayout.BUTTON_W,
                    y + RemotePromptLayout.PROMPT_Y, RemotePromptLayout.BUTTON_W, RemotePromptLayout.FIELD_H);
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

    @Override
    protected RemoteProtocol protocol() {
        return RemoteProtocol.VNC;
    }
}
