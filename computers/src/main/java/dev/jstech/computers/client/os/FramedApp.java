/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.operation.payload.SettingsSnapshotPayload;
import dev.jstech.computers.os.framer.FramerPrograms;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * A Frames program running on Linux through Framer (computers/docs/design/operating-systems.md): the program as it is,
 * drawn as the Frames it was told it runs on, its title saying so. Everything else is the program's own.
 */
@TextHolder
final class FramedApp implements IDesktopApp {

    private final IDesktopApp inner;
    private final FramerPrograms.Version version;
    private final OsSkin skin;

    private static final TextKey TITLE = TextKey.of("jsc.framer.window_title", "%s (Framer: %s)");

    FramedApp(final IDesktopApp inner, final FramerPrograms.Version version) {
        this.inner = inner;
        this.version = version;
        this.skin = OsSkin.forDesktop(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, version.desktop()));
        inner.applySkin(skin);
    }

    /** The program inside the frame. */
    IDesktopApp inner() {
        return inner;
    }

    @Override public String title() {
        return GameText.resolve(TITLE.with(inner.title(), version.shown()));
    }

    @Override public int defaultWidth() {
        return inner.defaultWidth();
    }

    @Override public int defaultHeight() {
        return inner.defaultHeight();
    }

    @Override public int minWidth() {
        return inner.minWidth();
    }

    @Override public int minHeight() {
        return inner.minHeight();
    }

    /* The desktop's look is not the program's: it keeps the Frames it was told it runs on. */
    @Override public void applySkin(final OsSkin desktopSkin) {
        inner.applySkin(skin);
    }

    @Override public ResourceLocation iconId() {
        return inner.iconId();
    }

    /* The rest of what a window asks of its program, passed on whole: a framed program is the same program. */
    @Override public ResourceLocation placeIconId() {
        return inner.placeIconId();
    }

    @Override public boolean fillsWindow() {
        return inner.fillsWindow();
    }

    @Override public boolean onGlass() {
        return inner.onGlass();
    }

    @Override public int titleRoom() {
        return inner.titleRoom();
    }

    @Override public void drawTitle(final GuiGraphics graphics, final Font font, final TitleBand band,
                                    final int mouseX, final int mouseY) {
        inner.drawTitle(graphics, font, band, mouseX, mouseY);
    }

    @Override public boolean renderTitleBar(final GuiGraphics graphics, final Font font, final int x, final int y,
                                            final int width, final int end, final int mouseX, final int mouseY) {
        return inner.renderTitleBar(graphics, font, x, y, width, end, mouseX, mouseY);
    }

    @Override public boolean onTitleBar(final double mouseX, final double mouseY) {
        return inner.onTitleBar(mouseX, mouseY);
    }

    @Override public List<MenuStrip.Menu> barMenus() {
        return inner.barMenus();
    }

    @Override public boolean drawsOwnFrame() {
        return inner.drawsOwnFrame();
    }

    @Override public boolean ownFrameFills() {
        return inner.ownFrameFills();
    }

    @Override public int frameControlAt(final int x, final int y) {
        return inner.frameControlAt(x, y);
    }

    @Override public boolean frameDragAt(final int x, final int y) {
        return inner.frameDragAt(x, y);
    }

    @Override public void frameState(final boolean focused, final int pressedControl) {
        inner.frameState(focused, pressedControl);
    }

    @Override public String saveState() {
        return inner.saveState();
    }

    @Override public void restoreState(final String state) {
        inner.restoreState(state);
    }

    @Override public boolean followState(final String state) {
        return inner.followState(state);
    }

    @Override public void shares(final SharedFields fields) {
        inner.shares(fields);
    }

    @Override public void showExample(final String example) {
        inner.showExample(example);
    }

    @Override public void openFile(final String path) {
        inner.openFile(path);
    }

    @Override public void onClosed() {
        inner.onClosed();
    }

    @Override public boolean unsavedWork() {
        return inner.unsavedWork();
    }

    @Override public void onRestored() {
        inner.onRestored();
    }

    @Override public void showMachine(final SettingsSnapshotPayload snapshot) {
        inner.showMachine(snapshot);
    }

    @Override public void renderContent(final GuiGraphics graphics, final Font font, final int x, final int y,
                                        final int width, final int height, final int mouseX, final int mouseY,
                                        final float partialTick) {
        inner.renderContent(graphics, font, x, y, width, height, mouseX, mouseY, partialTick);
    }

    @Override public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY,
                                       final int button) {
        inner.mouseClicked(window, mouseX, mouseY, button);
    }

    @Override public void mouseDragged(final DesktopWindow window, final double mouseX, final double mouseY,
                                       final int button) {
        inner.mouseDragged(window, mouseX, mouseY, button);
    }

    @Override public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY,
                                        final int button) {
        inner.mouseReleased(window, mouseX, mouseY, button);
    }

    @Override public boolean charTyped(final char c) {
        return inner.charTyped(c);
    }

    @Override public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return inner.keyPressed(key, scanCode, modifiers);
    }

    @Override public boolean keyReleased(final int key, final int scanCode, final int modifiers) {
        return inner.keyReleased(key, scanCode, modifiers);
    }

    @Override public boolean takesTyping() {
        return inner.takesTyping();
    }

    @Override public boolean modalActive() {
        return inner.modalActive();
    }

    @Override public boolean waiting() {
        return inner.waiting();
    }

    @Override public void renderModal(final GuiGraphics graphics, final Font font, final int x, final int y,
                                      final int width, final int height, final int mouseX, final int mouseY) {
        inner.renderModal(graphics, font, x, y, width, height, mouseX, mouseY);
    }

    @Override public void renderTooltip(final GuiGraphics graphics, final Font font, final int x, final int y,
                                        final int width, final int height, final int mouseX, final int mouseY) {
        inner.renderTooltip(graphics, font, x, y, width, height, mouseX, mouseY);
    }

    @Override public void renderPopups(final GuiGraphics graphics, final Font font, final int mouseX,
                                       final int mouseY, final float partialTick) {
        inner.renderPopups(graphics, font, mouseX, mouseY, partialTick);
    }

    @Override public boolean mouseScrolled(final double delta) {
        return inner.mouseScrolled(delta);
    }

    @Override public boolean wantsToClose() {
        return inner.wantsToClose();
    }

    @Override public boolean wantsEscape() {
        return inner.wantsEscape();
    }

    @Nullable
    @Override public StorageKey keyAt(final int mouseX, final int mouseY) {
        return inner.keyAt(mouseX, mouseY);
    }
}
