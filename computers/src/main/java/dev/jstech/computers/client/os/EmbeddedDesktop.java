/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import com.mojang.blaze3d.platform.Window;
import dev.jstech.computers.gui.MonitorGlass;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.DesktopMenu;
import dev.jstech.computers.operation.payload.DesktopWindowsPayload;
import dev.jstech.core.jstechseries.tier.Era;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Another computer's desktop in a window of this one's, as a remote session in a window shows it
 * (computers/docs/design/programs.md): the far desktop itself, no monitor round it, at its own screen's size and drawn
 * smaller to fit the window whole, used through the window as on its own screen. While it paints and is used it is
 * the desktop that is up, so what its programs ask of "the desktop" is asked of it and what its machine answers comes
 * back to it.
 */
public final class EmbeddedDesktop implements DesktopSurface {

    private final DesktopState state;
    private final DesktopInput input;
    /* The far screen's own size, as its monitor would show it; the window shows it smaller, whole. */
    private int width = 1;
    private int height = 1;
    /* Where the far screen's top left fell and how much smaller it was drawn, last frame, for the pointer. */
    private double originX;
    private double originY;
    private double scale = 1.0;
    /* Where the pointer was when last drawn, for the wheel, which says no point of its own. */
    private int pointerX;
    private int pointerY;

    /* A pointer off the area, where nothing lights under it. */
    private static final int OFF = Integer.MIN_VALUE / 2;

    EmbeddedDesktop(final IHostAddress far, final IHostAddress screen, final ResourceLocation osId,
                    final ResourceLocation desktopId, final int ramTotalMb, final int ramReservedMb,
                    @Nullable final Era era, @Nullable final DesktopWindowsPayload windows) {
        this.state = new DesktopState(this, far, screen, osId, desktopId, ramTotalMb, ramReservedMb, era);
        this.input = new DesktopInput(null, state);
        EmbeddedDesktops.add(this);
        DesktopScreen.withActive(state, () -> {
            state.prepare();
            if (windows != null) {
                state.takeWindows(windows);
            }
            state.askMachine();
        });
    }

    /** The machine whose desktop it is. */
    public IHostAddress host() {
        return state.host();
    }

    /**
     * Draws the far screen whole into an area at {@code (x, y)} of that size, as smaller as it must be to fit and
     * centred in it, the pointer at a point of the area's coordinates.
     */
    public void paint(final GuiGraphics g, final int x, final int y, final int areaWidth, final int areaHeight,
                      final int mouseX, final int mouseY, final float partialTick) {
        final Window window = Minecraft.getInstance().getWindow();
        this.width = Math.max(1, MonitorGlass.width(window.getGuiScaledWidth()));
        this.height = Math.max(1, MonitorGlass.height(window.getGuiScaledHeight()));
        this.scale = Math.min((double) areaWidth / width, (double) areaHeight / height);
        this.originX = x + (areaWidth - width * scale) / 2.0;
        this.originY = y + (areaHeight - height * scale) / 2.0;
        this.pointerX = mouseX;
        this.pointerY = mouseY;
        DesktopScreen.withActive(state, () -> {
            DesktopRequests.drain(state);
            final DesktopViewport view = state.view();
            final double relX = surfaceX(mouseX);
            final double relY = surfaceY(mouseY);
            final boolean on = relX >= 0 && relY >= 0 && relX < width && relY < height;
            final double lx = view.localX(relX);
            final double ly = view.localY(relY);
            g.pose().pushPose();
            g.pose().translate(originX, originY, 0);
            g.pose().scale((float) scale, (float) scale, 1);
            state.paint(g, on ? (int) Math.floor(lx) : OFF, on ? (int) Math.floor(ly) : OFF, lx, ly, partialTick);
            g.pose().popPose();
        });
    }

    /** A button pressed at a point of the area's coordinates; whether the desktop took it. */
    public boolean click(final double mouseX, final double mouseY, final int button) {
        final boolean[] taken = new boolean[1];
        DesktopScreen.withActive(state, () -> taken[0] = input.click(surfaceX(mouseX), surfaceY(mouseY), button)
                != DesktopInput.Click.CONTAINER);
        return taken[0];
    }

    /** A button let go. */
    public void release(final double mouseX, final double mouseY, final int button) {
        DesktopScreen.withActive(state, () -> input.release(surfaceX(mouseX), surfaceY(mouseY), button));
    }

    /** The pointer dragged with a button down. */
    public void drag(final double mouseX, final double mouseY, final int button) {
        DesktopScreen.withActive(state, () -> input.drag(surfaceX(mouseX), surfaceY(mouseY), button));
    }

    /** The wheel turned with the pointer where it was last drawn. */
    public boolean scrolledAtPointer(final double delta) {
        final boolean[] taken = new boolean[1];
        DesktopScreen.withActive(state, () -> taken[0] = input.scrolled(surfaceX(pointerX), surfaceY(pointerY),
                delta));
        return taken[0];
    }

    /** A key pressed; whether the desktop took it. */
    public boolean key(final int key, final int scanCode, final int modifiers) {
        final boolean[] taken = new boolean[1];
        DesktopScreen.withActive(state, () -> taken[0] = input.key(key, scanCode, modifiers)
                == DesktopInput.Click.TAKEN);
        return taken[0];
    }

    /** A key let go; whether the desktop took it. */
    public boolean keyReleased(final int key, final int scanCode, final int modifiers) {
        final boolean[] taken = new boolean[1];
        DesktopScreen.withActive(state, () -> taken[0] = input.keyReleased(key, scanCode, modifiers));
        return taken[0];
    }

    /** A character typed; whether the desktop took it. */
    public boolean typed(final char c) {
        final boolean[] taken = new boolean[1];
        DesktopScreen.withActive(state, () -> taken[0] = input.typed(c));
        return taken[0];
    }

    /** Whether something on the desktop is being typed at. */
    public boolean takesTyping() {
        return state.takesTyping();
    }

    /** Puts the desktop away, as the session ends. */
    public void close() {
        EmbeddedDesktops.remove(this);
        DesktopScreen.withActive(state, state::putAway);
    }

    @Override
    public int surfaceWidth() {
        return width;
    }

    @Override
    public int surfaceHeight() {
        return height;
    }

    @Override
    @Nullable
    public DesktopMenu container() {
        return null;
    }

    /** Logging off a remote desktop ends the session, which the window around it does. */
    @Override
    public void leave() {
    }

    @Override
    public boolean bareGlass() {
        return true;
    }

    /** Runs {@code work} with this desktop up, for what reaches it from outside a frame. */
    void asActive(final Runnable work) {
        DesktopScreen.withActive(state, work);
    }

    /** Its desktop, for what its machine answers. */
    DesktopState state() {
        return state;
    }

    /* A point of the area's coordinates on the far screen, as it was last drawn. */
    private double surfaceX(final double mouseX) {
        return (mouseX - originX) / scale;
    }

    private double surfaceY(final double mouseY) {
        return (mouseY - originY) / scale;
    }
}
