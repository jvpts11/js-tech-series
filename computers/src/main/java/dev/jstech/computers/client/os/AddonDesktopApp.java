/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.api.client.DesktopProgram;
import dev.jstech.computers.os.GraphicsPrograms;
import dev.jstech.core.api.client.SurfaceRenderer;
import dev.jstech.core.client.gui.surface.SurfaceHost;
import dev.jstech.core.gui.SurfaceTexts;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * A window of a program a mod wrote in Java, as the desktop holds it: the frame and the room are the desktop's, what is
 * inside is the program's.
 *
 * <p>The program runs for the player who opened its window with their own hands on this game. The same window shown
 * any other way, restored from what the machine remembers for another player or drawn on the monitor's face in the
 * world, shows the placeholder instead, unless the program says what it draws is safe to show anywhere. A window that
 * came back with the machine's session, after its player left the world or for another at the same machine, begins to
 * run for whoever clicks it.
 */
public final class AddonDesktopApp implements IDesktopApp {

    private final ResourceLocation program;
    private final DesktopProgram app;
    @Nullable
    private final SurfaceHost surface;
    /** Whether this game's player opened it, or took it on with a click, which is whom it runs for. */
    private boolean opener;
    private OsSkin skin = OsSkin.fallback();

    /** Set while a window is being opened by the player's own hand, so the program it makes knows it runs for them. */
    private static boolean openingByHand;

    /** The programs already warned about, so a window opened many times says it once. */
    private static final Set<ResourceLocation> WARNED = ConcurrentHashMap.newKeySet();

    public AddonDesktopApp(final ResourceLocation program, final DesktopProgram app) {
        this.program = program;
        this.app = app;
        final SurfaceRenderer renderer = app.renderer();
        warnOnceIfFlagDisagrees(program, renderer != null);
        this.surface = renderer == null ? null : new SurfaceHost(renderer, program.toString());
        this.opener = openingByHand;
    }

    /** Says once per program when its renderer and its video memory flag disagree, since nothing else would. */
    private static void warnOnceIfFlagDisagrees(final ResourceLocation program, final boolean hasRenderer) {
        if (hasRenderer != GraphicsPrograms.isGraphicalProgram(program) && WARNED.add(program)) {
            JsComputers.LOGGER.warn(hasRenderer
                    ? "The program {} answers a renderer but is not marked as holding video memory"
                    : "The program {} is marked as holding video memory but answers no renderer", program);
        }
    }

    /** Opens a window by the player's own hand: what {@code make} makes runs for this game's player. */
    static IDesktopApp byHand(final Supplier<IDesktopApp> make) {
        openingByHand = true;
        try {
            return make.get();
        } finally {
            openingByHand = false;
        }
    }

    /** Whether this game draws what the program shows, rather than the placeholder: for its opener, off the world. */
    public boolean showsHere() {
        return this.opener && !OffscreenDesktop.drawingFace();
    }

    @Override
    public String title() {
        final String said = this.app.title();
        return said == null || said.isEmpty() ? ProgramClient.nameOf(this.program) : said;
    }

    @Override
    public int defaultWidth() {
        // The program says how much room it wants; the window is that and its frame.
        return this.app.fillsWindow() ? this.app.width() + 2 : DesktopWindow.windowWidthFor(this.app.width());
    }

    @Override
    public int defaultHeight() {
        return this.app.fillsWindow() ? this.app.height() + DesktopWindow.TITLE_H + 1
                : DesktopWindow.windowHeightFor(this.app.height());
    }

    @Override
    public int minWidth() {
        final int least = this.app.leastWidth();
        return least <= 0 ? IDesktopApp.super.minWidth() : Math.max(IDesktopApp.super.minWidth(),
                this.app.fillsWindow() ? least + 2 : DesktopWindow.windowWidthFor(least));
    }

    @Override
    public int minHeight() {
        final int least = this.app.leastHeight();
        return least <= 0 ? IDesktopApp.super.minHeight() : Math.max(IDesktopApp.super.minHeight(),
                this.app.fillsWindow() ? least + DesktopWindow.TITLE_H + 1 : DesktopWindow.windowHeightFor(least));
    }

    @Override
    public boolean fillsWindow() {
        return this.app.fillsWindow();
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin == null ? OsSkin.fallback() : osSkin;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        g.fill(x, y, x + width, y + height, this.skin.windowBg());
        if (this.surface == null && (this.showsHere() || this.app.worldSafe())) {
            this.app.draw(g, font, this.skin, x, y, width, height, mouseX, mouseY);
        } else if (this.waitsForAClick()) {
            SurfaceHost.placeholder(g, font, this.skin, x, y, width, height, DesktopTexts.CLICK_TO_RUN);
        } else if (this.surface != null) {
            this.surface.draw(g, font, this.skin, x, y, width, height, this.showsHere());
        } else {
            SurfaceHost.placeholder(g, font, this.skin, x, y, width, height, SurfaceTexts.ONLY_OPENER);
        }
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (this.waitsForAClick()) {
            this.opener = true;
            return;
        }
        if (this.surface == null || !this.surface.mouseClicked(mouseX, mouseY, button)) {
            this.app.mouseClicked(mouseX, mouseY, button);
        }
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY,
                              final int button) {
        if (!this.showsHere()) {
            return;
        }
        if (this.surface == null || !this.surface.mouseReleased(mouseX, mouseY, button)) {
            this.app.mouseReleased(mouseX, mouseY, button);
        }
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        return this.showsHere() && (this.surface != null ? this.surface.mouseScrolled(delta)
                : this.app.mouseScrolled(delta));
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return this.showsHere() && (this.surface != null ? this.surface.keyPressed(key, scanCode, modifiers)
                : this.app.keyPressed(key, scanCode, modifiers));
    }

    @Override
    public void filesDropped(final List<Path> files) {
        if (this.showsHere()) {
            this.app.filesDropped(files);
        }
    }

    @Override
    public boolean keyReleased(final int key, final int scanCode, final int modifiers) {
        return this.showsHere() && (this.surface != null ? this.surface.keyReleased(key, scanCode, modifiers)
                : this.app.keyReleased(key, scanCode, modifiers));
    }

    @Override
    public boolean charTyped(final char c) {
        return this.showsHere() && (this.surface != null ? this.surface.charTyped(c) : this.app.charTyped(c));
    }

    @Override
    public boolean wantsEscape() {
        return this.showsHere() && this.app.wantsEscape();
    }

    @Override
    public boolean takesTyping() {
        return this.showsHere() && this.app.takesTyping();
    }

    @Override
    public void onClosed() {
        if (this.surface != null) {
            this.surface.close();
        }
        this.app.closed();
    }

    /* Whether it stands on the player's own screen and runs for nobody on this game yet. */
    private boolean waitsForAClick() {
        return !this.opener && !OffscreenDesktop.drawingFace();
    }
}
