/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.AskSetupPayload;
import dev.jstech.computers.operation.payload.CancelSetupPayload;
import dev.jstech.computers.operation.payload.SetupProgressPayload;
import dev.jstech.computers.operation.payload.desktop.SetupOfferPayload;
import dev.jstech.computers.os.DesktopEnvironmentDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.computers.os.WindowKeys;
import dev.jstech.computers.os.parts.ProgramParts;
import java.util.Set;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The window of a setup that asks before it copies, in the form the system it is on knew: the blue screen of Frames
 * 95's day, the Installation Wizard from XP on, Virtual Studio's own installer on Frames 10 and later, and the disc's
 * window on Quince OS X (computers/docs/design/programs.md). Nothing is copied until the player's choice reaches the
 * machine, and the copy is the machine's: this shows how it goes.
 */
public final class SetupWizardApp implements IDesktopApp {

    /** The window key, one per desktop: a machine sets one thing up at a time. */
    public static final String KEY = WindowKeys.SETUP_WIZARD;

    private final SetupWizard wizard;
    private final SetupFace face;
    private final FileDialog folders;
    private OsSkin skin = OsSkin.fallback();

    private static final Set<PanelStyle> FRAMES = Set.of(PanelStyle.FRAMES_95, PanelStyle.FRAMES_XP,
            PanelStyle.FRAMES_7, PanelStyle.FRAMES_10, PanelStyle.FRAMES_11);
    /* The Frames whose Virtual Studio comes with an installer of its own. */
    private static final Set<PanelStyle> STUDIO = Set.of(PanelStyle.FRAMES_10, PanelStyle.FRAMES_11);
    private static final String ROOT = "C:/";

    public SetupWizardApp(final SetupOfferPayload offer, final ResourceLocation desktop) {
        this.wizard = new SetupWizard(offer);
        this.folders = new FileDialog(offer.hostPos(), this);
        this.face = faceOf(this.wizard, new Window(), desktop);
    }

    /** What the machine says of the copy, when it is of the program this window sets up. */
    boolean accept(final SetupProgressPayload payload) {
        if (payload.removing() || !payload.programId().equals(this.wizard.offer().programId())) {
            return false;
        }
        this.wizard.accept(payload);
        return true;
    }

    /** The copy went on while nobody was at the screen, so how it stands now is asked. */
    @Override
    public void onRestored() {
        if (this.wizard.page() == SetupWizard.Page.COPYING) {
            PacketDistributor.sendToServer(new AskSetupPayload(this.wizard.offer().hostPos(),
                    this.wizard.offer().programId()));
        }
    }

    /** Which page it is on, by its name, for a test to follow it. */
    public String page() {
        return this.wizard.page().name();
    }

    /** The middle of what a page draws under that name ({@code next}, {@code part:blocks}), or null when it is not. */
    public int @Nullable [] pointOf(final String id) {
        return this.face.hits().centre(id);
    }

    /** Whether that part of the program is ticked. */
    public boolean ticked(final String part) {
        return this.wizard.parts().stream().anyMatch(each -> each.id().equals(part) && this.wizard.has(each));
    }

    /** The middles of the program's picture and of the folder it is dragged to; null on a system that drags none. */
    public int @Nullable [][] dragPoints() {
        return this.face instanceof QuinceDiskFace disk ? new int[][] {disk.pictureAt(false), disk.pictureAt(true)}
                : null;
    }

    @Override
    public String title() {
        return this.face.title();
    }

    @Override
    public ResourceLocation iconId() {
        return ResourceLocation.parse(this.wizard.offer().programId());
    }

    @Override
    public int defaultWidth() {
        return this.face.ownFrame() ? this.face.width() : DesktopWindow.windowWidthFor(this.face.width());
    }

    @Override
    public int defaultHeight() {
        return this.face.ownFrame() ? this.face.height() : DesktopWindow.windowHeightFor(this.face.height());
    }

    @Override
    public int minWidth() {
        return this.defaultWidth();
    }

    @Override
    public int minHeight() {
        return this.defaultHeight();
    }

    @Override
    public boolean fillsWindow() {
        return true;
    }

    @Override
    public boolean drawsOwnFrame() {
        return this.face.ownFrame();
    }

    @Override
    public void applySkin(final OsSkin wearing) {
        this.skin = wearing;
        this.folders.applySkin(wearing);
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        this.face.render(g, font, this.skin, x, y, width, height, mouseX, mouseY);
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY,
                             final int button) {
        if (button == 0 && !this.face.hits().press(mouseX, mouseY, button)) {
            this.face.pressed(mouseX, mouseY);
        }
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY,
                              final int button) {
        this.face.released(mouseX, mouseY);
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        this.face.scrolled(delta > 0 ? -1 : 1);
        return true;
    }

    private static SetupFace faceOf(final SetupWizard wizard, final SetupFace.IWindow window,
                                    final ResourceLocation desktopId) {
        final DesktopEnvironmentDef desktop = desktopId == null ? null : OsRegistry.getDesktop(desktopId);
        final PanelStyle style = desktop == null ? null : desktop.panelStyle();
        if (style == null || !FRAMES.contains(style)) {
            return new QuinceDiskFace(wizard, window);
        }
        if (style == PanelStyle.FRAMES_95) {
            return new ClassicSetupFace(wizard, window);
        }
        return STUDIO.contains(style) && wizard.offer().programId().equals(ProgramParts.VIRTUAL_STUDIO)
                ? new StudioSetupFace(wizard, window) : new WizardSetupFace(wizard, window);
    }

    /** What the window does for the face drawn in it. */
    private final class Window implements SetupFace.IWindow {

        /* What a window is given before any desktop is up, as a manual's picture draws it. */
        private static final int[] ROOM = {512, 300};

        @Override
        public void browse() {
            SetupWizardApp.this.folders.openFolder(SetupWizardTexts.CHANGE.text(), ROOT,
                    SetupWizardApp.this.wizard::chooseFolder);
        }

        @Override
        public void cancel() {
            if (SetupWizardApp.this.wizard.page() == SetupWizard.Page.COPYING) {
                PacketDistributor.sendToServer(new CancelSetupPayload(SetupWizardApp.this.wizard.offer().hostPos()));
            } else {
                this.close();
            }
        }

        @Override
        public void close() {
            ActiveDesktop.closeWindowFor(SetupWizardApp.this);
        }

        @Override
        public void launch() {
            this.close();
            DesktopScreen.requestOpen(SetupWizardApp.this.wizard.offer().programId());
        }

        @Override
        public int[] room() {
            final DesktopState desktop = DesktopScreen.current();
            return desktop == null ? ROOM : new int[] {desktop.view().width(),
                    desktop.view().workAreaBottom() - desktop.view().workAreaTop()};
        }
    }
}
