/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.network.RemotePayload;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * A remote session in a window (computers/docs/design/programs.md): the far computer's screen, whole and smaller to fit
 * the window, used through it as on its own screen, the window named for the computer as Remote Desktop Connection
 * names it. Closing the window disconnects. The picture is the one the line carries, as it is over the whole screen:
 * fewer colours through the WAN, grey over the telephone.
 */
@TextHolder
public final class RemoteSessionApp implements IDesktopApp {

    private final RemoteView view;
    private final TextKey title;
    private final ResourceLocation icon;

    static final TextKey TITLE = TextKey.of("jsc.remote.window.title", "%s - Remote Desktop Connection");
    static final TextKey PEEK_TITLE = TextKey.of("jsc.remote.window.peek_title", "%s - TeamPeeker");
    static final TextKey GIVEN_AND_FULL = TextKey.of("jsc.remote.window.given_and_full", "%s (%s)");
    /** The key its window goes by on the desktop around it. */
    static final String KEY = "jsc:remote_session";
    /** The key a TeamPeeker session's window goes by. */
    static final String PEEK_KEY = "jsc:teampeeker_session";

    private static final int DEFAULT_WIDTH = 360;
    private static final int DEFAULT_HEIGHT = 240;
    private static final int MIN_WIDTH = 160;
    private static final int MIN_HEIGHT = 110;
    private static final ResourceLocation PROGRAM = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "remote_desktop_connection");
    private static final ResourceLocation TEAMPEEKER = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "teampeeker");

    RemoteSessionApp(final RemotePayload.Started session, final IHostAddress monitor, final boolean clipboard) {
        this(new RemoteView(session, new EmbeddedDesktop(session.far(), monitor, RemoteBar.idOf(session.osId()),
                RemoteBar.idOf(session.desktopId()), session.ramTotalMb(), session.ramReservedMb(), session.era(),
                null)), TITLE, PROGRAM);
        view.setClipboardToRemote(clipboard);
        view.setClipboardToLocal(clipboard);
    }

    private RemoteSessionApp(final RemoteView view, final TextKey title, final ResourceLocation icon) {
        this.view = view;
        this.title = title;
        this.icon = icon;
    }

    /** A TeamPeeker session's window, the partner's screen in it, named as TeamPeeker names it. */
    static RemoteSessionApp peeking(final RemoteView view) {
        return new RemoteSessionApp(view, PEEK_TITLE, TEAMPEEKER);
    }

    /** The far computer's desktop the window shows, for the client tests. */
    public EmbeddedDesktop far() {
        return view.far();
    }

    /** A computer by the name its owner gave it and its full name, or its full name alone when it was given none. */
    static String named(final RemotePayload.Started session) {
        return session.given().isBlank() ? session.name()
                : GameText.resolve(GIVEN_AND_FULL.with(session.given(), session.name()));
    }

    /** The computer as the program that reached it names it in its title. */
    @Override
    public String title() {
        return GameText.resolve(title.with(named(view.session())));
    }

    @Override
    public ResourceLocation iconId() {
        return icon;
    }

    @Override
    public int defaultWidth() {
        return DEFAULT_WIDTH;
    }

    @Override
    public int defaultHeight() {
        return DEFAULT_HEIGHT;
    }

    @Override
    public int minWidth() {
        return MIN_WIDTH;
    }

    @Override
    public int minHeight() {
        return MIN_HEIGHT;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        view.paint(g, x, y, width, height, mouseX, mouseY, partialTick);
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        view.click(mouseX, mouseY, button);
    }

    @Override
    public void mouseDragged(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        view.drag(mouseX, mouseY, button);
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        view.release(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        return view.scrolled(delta);
    }

    @Override
    public boolean charTyped(final char c) {
        return view.typed(c);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return view.key(key, scanCode, modifiers);
    }

    @Override
    public boolean keyReleased(final int key, final int scanCode, final int modifiers) {
        return view.keyReleased(key, scanCode, modifiers);
    }

    @Override
    public boolean takesTyping() {
        return view.takesTyping();
    }

    /** Escape is the far desktop's, as every other key is. */
    @Override
    public boolean wantsEscape() {
        return true;
    }

    @Override
    public void onClosed() {
        view.end();
    }
}
