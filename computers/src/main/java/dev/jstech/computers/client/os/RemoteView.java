/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.operation.payload.network.RemotePayload;
import dev.jstech.computers.remote.RemoteProtocol;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * A remote session shown in a viewer's window (computers/docs/design/programs.md): the far screen whole and smaller to
 * fit, used through the window unless the viewer is set to view only, grey when the line is many networks long. What
 * the player copies is theirs, on either computer; the session says whether a paste may cross to the far one and a
 * copy come back. Ending it closes the far desktop and disconnects.
 */
@TextHolder
@PaletteHolder
public final class RemoteView {

    private final RemotePayload.Started session;
    private final EmbeddedDesktop far;
    /* The far screen at the rate the session's line carries, the last frame held between. */
    private final RemotePicture picture = new RemotePicture();
    private boolean viewOnly;
    private boolean ended;
    /* Whether what this computer copied may be pasted there, and what is copied there may be pasted here. */
    private boolean clipboardToRemote = true;
    private boolean clipboardToLocal = true;

    /** A session's way and picture, as a viewer's status line says them: protocol, line and frames a second. */
    static final TextKey LINE = TextKey.of("jsc.remote.view.line", "%s · %s · %s fps");
    static final TextKey RDP = TextKey.of("jsc.remote.view.rdp", "RDP");
    static final TextKey VNC = TextKey.of("jsc.remote.view.vnc", "VNC");
    static final TextKey PC_ELSEWHERE = TextKey.of("jsc.remote.view.pc_elsewhere", "PC Elsewhere");
    static final TextKey TEAMPEEKER = TextKey.of("jsc.remote.view.teampeeker", "TeamPeeker");
    /** The quality from which the picture comes through grey: many networks away. */
    static final int GREY_FROM = 3;
    /** The quality whose picture comes in fewer colours: through the WAN. */
    static final int FEWER_COLOURS_AT = 2;

    private static final TextKey[] LINES = {RemoteSessionBar.FIBRE, RemoteSessionBar.ETHERNET,
        RemoteSessionBar.FEDERATION, RemoteSessionBar.FAR};
    private static final int[] FRAMES = {60, 30, 15, 2};
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "remote/view",
            new Colours(0xFF000000, 0x8C808080));

    RemoteView(final RemotePayload.Started session, final EmbeddedDesktop far) {
        this.session = session;
        this.far = far;
    }

    /** The session it shows. */
    public RemotePayload.Started session() {
        return session;
    }

    /** The far computer's desktop, for the client tests. */
    public EmbeddedDesktop far() {
        return far;
    }

    /** Whether what is done in the window reaches the far computer, or the viewer only watches. */
    public boolean viewOnly() {
        return viewOnly;
    }

    public void setViewOnly(final boolean value) {
        this.viewOnly = value;
    }

    /** Whether what was copied on this computer may be pasted on the far one. */
    public boolean clipboardToRemote() {
        return clipboardToRemote;
    }

    public void setClipboardToRemote(final boolean value) {
        this.clipboardToRemote = value;
    }

    /** Whether what is copied on the far computer may be pasted on this one. */
    public boolean clipboardToLocal() {
        return clipboardToLocal;
    }

    public void setClipboardToLocal(final boolean value) {
        this.clipboardToLocal = value;
    }

    /** The session's protocol, line and frames a second, as a viewer's status line says them. */
    public String line() {
        final int quality = Math.clamp(session.quality(), 0, LINES.length - 1);
        final RemoteProtocol protocol = RemoteProtocol.byId(session.protocol());
        final TextKey name = switch (protocol) {
            case RDP -> RDP;
            case VNC -> VNC;
            case PC_ELSEWHERE -> PC_ELSEWHERE;
            case TEAMPEEKER -> TEAMPEEKER;
        };
        return GameText.resolve(LINE.with(GameText.resolve(name), GameText.resolve(LINES[quality]),
                FRAMES[quality]));
    }

    /**
     * Draws the far screen into an area of the window, as often as the session's line carries frames: between them the
     * last frame stays; a session through the WAN comes in fewer colours, one many networks long in grey.
     */
    public void paint(final GuiGraphics g, final int x, final int y, final int width, final int height,
                      final int mouseX, final int mouseY, final float partialTick) {
        final Colours c = PALETTE.get();
        final int quality = Math.clamp(session.quality(), 0, LINES.length - 1);
        picture.paint(g, x, y, width, height, framesOf(quality), fewerColours(quality), () -> {
            g.fill(x, y, x + width, y + height, c.ground());
            far.paint(g, x, y, width, height, mouseX, mouseY, partialTick);
        });
        if (session.quality() >= GREY_FROM) {
            g.fill(x, y, x + width, y + height, c.grey());
        }
    }

    /** How many frames of the far screen have come since the session began, for the client tests. */
    public int framesCame() {
        return picture.frames();
    }

    /** The frames a second a session of {@code quality} carries. */
    static int framesOf(final int quality) {
        return FRAMES[Math.clamp(quality, 0, FRAMES.length - 1)];
    }

    /** Whether a session of {@code quality} comes in fewer colours: through the WAN. */
    static boolean fewerColours(final int quality) {
        return quality == FEWER_COLOURS_AT;
    }

    public void click(final double mouseX, final double mouseY, final int button) {
        if (!viewOnly) {
            far.click(mouseX, mouseY, button);
        }
    }

    public void drag(final double mouseX, final double mouseY, final int button) {
        if (!viewOnly) {
            far.drag(mouseX, mouseY, button);
        }
    }

    public void release(final double mouseX, final double mouseY, final int button) {
        if (!viewOnly) {
            far.release(mouseX, mouseY, button);
        }
    }

    public boolean scrolled(final double delta) {
        return !viewOnly && far.scrolledAtPointer(delta);
    }

    public boolean key(final int key, final int scanCode, final int modifiers) {
        if (viewOnly) {
            return false;
        }
        // The clipboard crosses only the ways the session lets it: a paste here, a copy or a cut there.
        final boolean control = (modifiers & GLFW.GLFW_MOD_CONTROL) != 0;
        if (control && key == GLFW.GLFW_KEY_V && !clipboardToRemote
                || control && (key == GLFW.GLFW_KEY_C || key == GLFW.GLFW_KEY_X) && !clipboardToLocal) {
            return true;
        }
        return far.key(key, scanCode, modifiers);
    }

    public boolean keyReleased(final int key, final int scanCode, final int modifiers) {
        return !viewOnly && far.keyReleased(key, scanCode, modifiers);
    }

    public boolean typed(final char c) {
        return !viewOnly && far.typed(c);
    }

    public boolean takesTyping() {
        return !viewOnly && far.takesTyping();
    }

    /** Ends the session from this side: the far desktop goes away and the far computer is told. */
    public void end() {
        if (ended) {
            return;
        }
        ended = true;
        far.close();
        picture.close();
        PacketDistributor.sendToServer(new RemotePayload.Disconnect(session.far()));
        RemoteBar.ended();
    }

    /** The session was ended at the far end: the far desktop goes away, with nothing to tell. */
    public void endedThere() {
        if (!ended) {
            ended = true;
            far.close();
            picture.close();
        }
    }

    /** The view's colours: the ground round the far screen, and the grey a far session comes through. */
    private record Colours(int ground, int grey) {
    }
}
