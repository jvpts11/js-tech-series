/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.network.RemotePayload;
import dev.jstech.computers.remote.RemoteProtocol;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * What every remote viewer that shows its session in its own window shares (computers/docs/design/programs.md):
 * connecting to a computer by name or address, the far screen in an area of the window, what is done there reaching
 * it once the player clicked into it, and the session ending when the window closes. Each viewer draws its own
 * system's window round it.
 */
abstract class RemoteViewerApp implements IDesktopApp, IRemoteViewer {

    protected final IHostAddress host;
    protected final Panel root = new Panel();
    protected OsSkin skin = OsSkin.fallback();
    /** Why the last connection did not start, empty when none was turned away. */
    protected String refusal = "";
    @Nullable
    private RemoteView view;
    /* Whether the keys go to the far screen: since a click into it, until a click on the viewer's own controls. */
    private boolean sessionFocus;
    private boolean draggingSession;
    private int sessionX;
    private int sessionY;
    private int sessionW;
    private int sessionH;

    RemoteViewerApp(final IHostAddress host) {
        this.host = host;
        RemoteViewers.add(this);
    }

    @Override
    public IHostAddress via() {
        return host;
    }

    @Override
    @Nullable
    public RemoteView view() {
        return view;
    }

    @Override
    public void started(final RemotePayload.Started session, final EmbeddedDesktop far) {
        if (view != null) {
            view.end();
        }
        view = new RemoteView(session, far);
        sessionFocus = true;
        onStarted();
    }

    @Override
    public void endedThere() {
        if (view != null) {
            view.endedThere();
            view = null;
            onEnded();
        }
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    /** Connects to {@code target}, an address that may begin with {@code vnc://} or {@code rdp://}. */
    public void connectTo(final String target) {
        final String typed = target.strip();
        if (typed.isEmpty()) {
            return;
        }
        RemoteProtocol protocol = protocol();
        String name = typed;
        if (typed.regionMatches(true, 0, "vnc://", 0, 6)) {
            protocol = RemoteProtocol.VNC;
            name = typed.substring(6);
        } else if (typed.regionMatches(true, 0, "rdp://", 0, 6)) {
            protocol = RemoteProtocol.RDP;
            name = typed.substring(6);
        }
        refusal = "";
        disconnect();
        RemoteBar.awaitIn(this);
        PacketDistributor.sendToServer(new RemotePayload.Connect(host, name, protocol.id(), true));
    }

    /** Ends the session it shows, if any. */
    public void disconnect() {
        if (view != null) {
            view.end();
            view = null;
            onEnded();
        }
    }

    /** Why the last connection did not start, as the viewer says it; empty when none was turned away. */
    public String refusal() {
        return refusal;
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (view != null && inSession(mouseX, mouseY)) {
            sessionFocus = true;
            draggingSession = true;
            view.click(mouseX, mouseY, button);
            return;
        }
        sessionFocus = false;
        if (!root.mouseClicked(mouseX, mouseY, button)) {
            chromeClicked(mouseX, mouseY, button);
        }
    }

    @Override
    public void mouseDragged(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (view != null && draggingSession) {
            view.drag(mouseX, mouseY, button);
        }
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (view != null && draggingSession) {
            view.release(mouseX, mouseY, button);
        }
        draggingSession = false;
        root.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        return view != null && sessionFocus && view.scrolled(delta);
    }

    @Override
    public boolean charTyped(final char c) {
        if (view != null && sessionFocus) {
            return view.typed(c);
        }
        return root.charTyped(c);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (view != null && sessionFocus && !viewerKey(key, modifiers)) {
            return view.key(key, scanCode, modifiers);
        }
        return viewerKey(key, modifiers) || root.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean keyReleased(final int key, final int scanCode, final int modifiers) {
        return view != null && sessionFocus && view.keyReleased(key, scanCode, modifiers);
    }

    @Override
    public boolean takesTyping() {
        return view != null && sessionFocus ? view.takesTyping() : IDesktopApp.typingIn(root);
    }

    /** While the session has the keys, Escape is the far desktop's too. */
    @Override
    public boolean wantsEscape() {
        return view != null && sessionFocus;
    }

    /** What is typed to connect with; a session somebody has is their own, and nobody else's window opens one. */
    @Override
    public void shares(final SharedFields fields) {
        fields.panel("page", this.root);
    }

    @Override
    public void onClosed() {
        disconnect();
        RemoteBar.waitNoMore(this);
        RemoteViewers.remove(this);
    }

    @Override
    public void onRestored() {
        RemoteViewers.add(this);
    }

    /** How this viewer reaches a computer when the address does not say. */
    protected abstract RemoteProtocol protocol();

    /** Takes why the last connection from this computer did not start, when the server said. */
    protected void takeRefusal() {
        final Text refused = RemoteBar.takeRefusal(host);
        if (refused != null) {
            refusal = GameText.resolve(refused);
            onRefused();
        }
    }

    /** Draws the session into an area of the window, which then takes the clicks on it. */
    protected void paintSession(final GuiGraphics g, final int x, final int y, final int width, final int height,
                                final int mouseX, final int mouseY, final float partialTick) {
        sessionX = x;
        sessionY = y;
        sessionW = width;
        sessionH = height;
        if (view != null) {
            view.paint(g, x, y, width, height, mouseX, mouseY, partialTick);
        }
    }

    /** A click on the viewer's own window, outside the session and its controls. */
    protected void chromeClicked(final double mouseX, final double mouseY, final int button) {
    }

    /** A key the viewer keeps for itself even while the session has the keys, as the VNC viewer keeps F8. */
    protected boolean viewerKey(final int key, final int modifiers) {
        return false;
    }

    /** The session started. */
    protected void onStarted() {
    }

    /** The session ended, from either end. */
    protected void onEnded() {
    }

    /** The connection was turned away; {@link #refusal} says why. */
    protected void onRefused() {
    }

    private boolean inSession(final double mouseX, final double mouseY) {
        return mouseX >= sessionX && mouseX < sessionX + sessionW && mouseY >= sessionY
                && mouseY < sessionY + sessionH;
    }
}
