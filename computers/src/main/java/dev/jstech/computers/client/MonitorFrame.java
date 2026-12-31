/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.block.QuinceComputerBlock;
import dev.jstech.computers.client.monitor.PanelWidths;
import dev.jstech.computers.client.theme.AioFace;
import dev.jstech.computers.client.theme.MonitorFrameStyle;
import dev.jstech.computers.gui.MonitorGlass;
import dev.jstech.computers.hardware.QuinceCase;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.notebook.NotebookModel;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.live.LiveGraphics;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.Nullable;

/**
 * Draws the physical monitor frame a software screen is shown inside, in the host computer's hardware-era style
 * (a cream CRT, a grey LCD, a thin flat bezel). The frame wraps the glass rectangle the software draws into: a
 * shell on every side, a dark inner frame for the CRT, and a chin below the glass with a model label, vent slots,
 * and a power LED.
 *
 * <p>The body is drawn with {@link #renderBody} from a screen's {@code renderBg} (absolute coordinates), before the
 * software window paints over the glass. Geometry and palette come from the pure {@link MonitorFrameStyle}. The
 * structure is all square fills; the CRT glass overlays (scanlines, phosphor glare) and the LED glow are textured
 * details added on top in a later pass.
 */
public final class MonitorFrame {

    private MonitorFrame() {
    }

    /** Glyph height of the vanilla font, used to vertically center the small chin label. */
    private static final int GLYPH_H = 7;

    private static final float LABEL_SCALE = 0.75f;

    /*
     * How far under an all-in-one's glass its name, its light and its vents stand: just under the glass, clear of the
     * foot along the bottom, and lower on a chin of its own colour, in the chin.
     */
    private static final int AIO_ROW_DY = 4;
    private static final int CHIN_ROW_DY = 7;
    /* The glass beside a screen narrower than it, with nothing on it. */
    private static final int DARK_GLASS = 0xFF << 24;

    /**
     * Draws the era's monitor body around the glass rectangle {@code (sx, sy)} sized {@code sw x sh}, in absolute
     * screen coordinates. Call from {@code renderBg} before drawing the software window, which paints over the glass.
     */
    public static void renderBody(final GuiGraphics g, final int sx, final int sy, final int sw, final int sh,
                                  final Era era, final Font font) {
        final MonitorFrameStyle s = MonitorFrameStyle.forEra(era == null ? HardwareEra.STANDARD : era);
        final MonitorFrameStyle.Geometry geo = s.geometry(sx, sy, sw, sh);

        // The plastic shell. The software window covers the glass area afterwards, so filling it here is harmless.
        g.fill(geo.x(), geo.y(), geo.right(), geo.bottom(), s.bezelColor());
        if (s.bezelHighlight() != 0) {
            g.fill(geo.x(), geo.y(), geo.right(), geo.y() + 1, s.bezelHighlight());
        }
        if (s.bezelShadow() != 0) {
            g.fill(geo.x(), geo.bottom() - 1, geo.right(), geo.bottom(), s.bezelShadow());
        }

        // The dark inner frame around the glass (CRT only). The window then covers the glass, leaving a dark ring.
        if (s.innerThickness() > 0) {
            final int it = s.innerThickness();
            g.fill(sx - it, sy - it, sx + sw + it, sy + sh + it, s.innerColor());
        }

        renderChin(g, font, s, geo);
    }

    /**
     * The same, for a screen shown on the glass at {@code screen}: a notebook's, held up or on a desk, is framed in
     * its lid and deck; one of Quince's all-in-ones' is its face, its colours and its name
     * (computers/docs/design/quince.md); any other, or none, wears its era's monitor.
     *
     * <p>On monitors joined into a wide screen the frame goes round the whole of their glass: a screen of the usual
     * width, a firmware's or an installer's, stands in the middle of it with black at its sides.
     */
    public static void renderBody(final GuiGraphics g, final int sx, final int sy, final int sw, final int sh,
                                  final Era era, final Font font, @Nullable final IHostAddress screen) {
        // A monitor's face in the world is drawn at its full width, however little of it a game window would hold.
        final int beside = beside(sw, screen, g instanceof LiveGraphics ? Integer.MAX_VALUE : g.guiWidth());
        if (beside > 0) {
            renderBody(g, sx - beside, sy, sw + 2 * beside, sh, era, font);
            g.fill(sx - beside, sy, sx + sw + beside, sy + sh, DARK_GLASS);
            return;
        }
        if (HoloFrame.at(screen == null ? null : screen.blockPos())) {
            HoloFrame.renderBody(g, sx, sy, sw, sh, font);
            return;
        }
        final NotebookModel notebook = NotebookFrame.at(screen);
        if (notebook != null) {
            NotebookFrame.renderBody(g, sx, sy, sw, sh, notebook, font);
            return;
        }
        final AioFace face = faceAt(screen == null ? null : screen.blockPos());
        if (face == null) {
            renderBody(g, sx, sy, sw, sh, era, font);
            return;
        }
        final MonitorFrameStyle s = MonitorFrameStyle.LCD;
        final MonitorFrameStyle.Geometry geo = s.geometry(sx, sy, sw, sh);
        final AioFace.Inks inks = face.inks().get();
        g.fill(geo.x(), geo.y(), geo.right(), geo.bottom(), inks.face());
        if (face.chin()) {
            g.fill(geo.x(), geo.chinY() - 6, geo.right(), geo.bottom(), inks.chin());
            g.fill(geo.x(), geo.chinY() - 6, geo.right(), geo.chinY() - 5, inks.chinLight());
        }
        if (face.foot()) {
            // The translucent shell under the face shows along the foot, its two tones in stripes side by side.
            for (int x = geo.x() + 1; x < geo.right() - 1; x++) {
                g.fill(x, geo.bottom() - 9, x + 1, geo.bottom() - 1, (x - geo.x()) % 2 == 0
                        ? inks.chinLight() : inks.chinDeep());
            }
        }
        g.fill(geo.x(), geo.y(), geo.right(), geo.y() + 1, inks.light());
        g.fill(geo.x(), geo.y(), geo.x() + 1, geo.bottom(), inks.light());
        g.fill(geo.x(), geo.bottom() - 1, geo.right(), geo.bottom(), inks.dark());
        g.fill(geo.right() - 1, geo.y(), geo.right(), geo.bottom(), inks.dark());
        g.fill(sx - 1, sy - 1, sx + sw + 1, sy + sh + 1, inks.dark());
        final int rowY = sy + sh + (face.chin() ? CHIN_ROW_DY : AIO_ROW_DY);
        Draw.text(g, font, face.label(), geo.x() + 8, rowY, inks.label());
        final int ledX = geo.right() - 11;
        g.fill(ledX, rowY, ledX + 5, rowY + 5, s.ledColor());
        int vx = ledX - 8;
        // The vents are the slim monitor's, in its own grey, on every face.
        for (int i = 0; i < 2; i++) {
            g.fill(vx - 12, rowY + 1, vx, rowY + 4, s.ventColor());
            vx -= 16;
        }
    }

    /**
     * The bounds of the frame {@link #renderBody} draws round the glass {@code (sx, sy, sw, sh)} at {@code screen}: a
     * notebook's lid, or an all-in-one's face, a slim monitor's whatever its era's monitor is. What keeps the recipe
     * viewers' buttons off the frame has to be this, or they land on an all-in-one's name.
     */
    public static MonitorFrameStyle.Geometry boundsOf(final int sx, final int sy, final int sw, final int sh,
                                                      @Nullable final Era era, @Nullable final IHostAddress screen) {
        if (HoloFrame.at(screen == null ? null : screen.blockPos())) {
            return HoloFrame.bounds(sx, sy, sw, sh);
        }
        final NotebookModel notebook = NotebookFrame.at(screen);
        if (notebook != null) {
            return NotebookFrame.bounds(sx, sy, sw, sh, notebook);
        }
        final MonitorFrameStyle style = faceAt(screen == null ? null : screen.blockPos()) != null
                ? MonitorFrameStyle.LCD : MonitorFrameStyle.forEra(era == null ? HardwareEra.STANDARD : era);
        final int beside = beside(sw, screen, Minecraft.getInstance().getWindow().getGuiScaledWidth());
        return style.geometry(sx - beside, sy, sw + 2 * beside, sh);
    }

    /* How much glass is left at each side of a screen that wide on the monitors at {@code screen}, in that window. */
    private static int beside(final int sw, @Nullable final IHostAddress screen, final int windowWidth) {
        final int desktop = PanelWidths.desktopAt(screen);
        return desktop <= MonitorGlass.WIDTH ? 0
                : Math.max(0, (MonitorGlass.width(windowWidth, desktop) - sw) / 2);
    }

    /** The face of the all-in-one at {@code screen}, or null when no all-in-one stands there. */
    @Nullable
    public static AioFace faceAt(@Nullable final BlockPos screen) {
        final Minecraft minecraft = Minecraft.getInstance();
        if (screen == null || minecraft.level == null) {
            return null;
        }
        return minecraft.level.getBlockState(screen).getBlock() instanceof QuinceComputerBlock machine
                && machine.machine().kind() == QuinceCase.Kind.ALL_IN_ONE
                ? AioFace.of(machine.machine().model()) : null;
    }

    /** Draws the chin strip below the glass: the model label on the left, then vents and the power LED on the right. */
    private static void renderChin(final GuiGraphics g, final Font font, final MonitorFrameStyle s,
                                   final MonitorFrameStyle.Geometry geo) {
        final int rowY = geo.chinY() + Math.max(0, (s.chinHeight() - GLYPH_H) / 2);

        if (!s.model().isEmpty()) {
            g.pose().pushPose();
            g.pose().translate(geo.x() + 8, rowY, 0);
            g.pose().scale(LABEL_SCALE, LABEL_SCALE, 1.0f);
            Draw.text(g, font, s.model(), 0, 0, s.labelColor());
            g.pose().popPose();
        }

        // Power LED at the right edge.
        final int ledX = geo.right() - 11;
        final int ledY = rowY;
        g.fill(ledX, ledY, ledX + 5, ledY + 5, s.ledColor());

        // Two vent slots to the left of the LED.
        if (s.ventColor() != 0) {
            int vx = ledX - 8;
            for (int i = 0; i < 2; i++) {
                g.fill(vx - 12, ledY + 1, vx, ledY + 4, s.ventColor());
                vx -= 16;
            }
        }
    }
}
