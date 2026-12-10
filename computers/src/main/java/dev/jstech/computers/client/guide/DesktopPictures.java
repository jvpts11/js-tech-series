/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.guide;

import dev.jstech.computers.client.os.OffscreenDesktop;
import dev.jstech.computers.gui.MonitorGlass;
import dev.jstech.computers.os.OpenWindow;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.core.api.client.IGuideBlockRenderer;
import dev.jstech.core.client.live.LiveGraphics;
import dev.jstech.core.client.live.LiveScreen;
import dev.jstech.core.client.live.LiveScreens;
import dev.jstech.core.gui.Tube;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * A system's desktop as a manual pictures it: the same desktop a monitor shows, its panel and its look those of the
 * system, with the windows the entry names open on it, each drawn by its own program as on a machine. An entry gives
 * {@code {"system": "jsc:frames_xp"}}, and may add {@code "desktop"} (the desktop a system that takes several runs,
 * such as {@code jsc:kde_plasma}), {@code "era"}, and {@code "windows"}: each {@code {"program": "jsc:solitaire",
 * "x": 40, "y": 20, "w": 220, "h": 150}} on the glass, front-most last.
 */
public final class DesktopPictures implements IGuideBlockRenderer {

    private final FacePictures<OffscreenDesktop> pictures = new FacePictures<>();
    /* How many desktops have been built, each standing for a machine of its own, far below the world. */
    private int built;

    /** The kind of drawing a manual names to picture a desktop. */
    public static final ResourceLocation KIND = ResourceLocation.fromNamespaceAndPath("jsc", "desktop");
    /* Where the machines the pictures stand for are, so none is taken for a machine of the world. */
    private static final int BELOW_THE_WORLD = -30_000;
    private static final int WINDOW_WIDTH = 200;
    private static final int WINDOW_HEIGHT = 140;
    /* The picture's pixels to each unit of the glass, as a monitor in the world draws it, and how near it is seen. */
    private static final int PIXELS_PER_UNIT = 2;
    private static final double NEAR = 0.0;

    @Override
    public void draw(final GuiGraphics graphics, final Font font, final int x, final int y, final int width,
                     final int height, final CompoundTag data, final int mouseX, final int mouseY) {
        final String key = data.toString();
        final OffscreenDesktop desktop = this.pictures.kept(key, () -> this.build(data));
        if (desktop == null) {
            return;
        }
        // Drawn as a monitor in the world draws its desktop: into a picture of its own at the glass's size, which the
        // page then shows scaled, so whatever the desktop cuts out of what it draws is cut where it should be.
        final LiveScreen picture = LiveScreens.ask(new Shown(key),
                (g, w, h, partial) -> paint(g, desktop, partial), MonitorGlass.WIDTH, MonitorGlass.HEIGHT,
                PIXELS_PER_UNIT, Tube.COLOUR, NEAR);
        final float scale = Math.min(width / (float) MonitorGlass.WIDTH, height / (float) MonitorGlass.HEIGHT);
        final float shownWidth = MonitorGlass.WIDTH * scale;
        final float shownHeight = MonitorGlass.HEIGHT * scale;
        final float left = x + (width - shownWidth) / 2.0F;
        final float top = y + (height - shownHeight) / 2.0F;
        LiveScreens.draw(graphics.pose(), graphics.bufferSource(), picture, left, top, left + shownWidth,
                top + shownHeight, LightTexture.FULL_BRIGHT);
        graphics.flush();
    }

    /* The desktop laid out round a monitor's glass, as a monitor in the world draws it, the glass on the picture. */
    private static void paint(final GuiGraphics graphics, final OffscreenDesktop desktop, final float partialTick) {
        if (graphics instanceof LiveGraphics live) {
            live.shift(-MonitorGlass.BESIDE / 2, -MonitorGlass.ABOVE_AND_BELOW / 2);
        }
        desktop.paint(graphics, MonitorGlass.WIDTH + MonitorGlass.BESIDE,
                MonitorGlass.HEIGHT + MonitorGlass.ABOVE_AND_BELOW, Integer.MIN_VALUE / 2, Integer.MIN_VALUE / 2,
                partialTick);
    }

    @Nullable
    private OffscreenDesktop build(final CompoundTag data) {
        final ResourceLocation id = ResourceLocation.tryParse(data.getString("system"));
        final OsDef system = id == null ? null : OsRegistry.getOs(id);
        if (system == null) {
            return null;
        }
        final ResourceLocation named = ResourceLocation.tryParse(data.getString("desktop"));
        final ResourceLocation desktopId = data.contains("desktop") && named != null ? named
                : system.bundledDesktop().orElse(null);
        if (desktopId == null) {
            return null;
        }
        final Era era = data.contains("era") && HardwareEra.seriesNamed(data.getString("era")) != null
                ? HardwareEra.seriesNamed(data.getString("era")) : system.minEra();
        this.built++;
        final BlockPos host = new BlockPos(0, BELOW_THE_WORLD - this.built, 0);
        final OffscreenDesktop desktop = new OffscreenDesktop(host, host, system.id(), desktopId,
                PictureMachine.ramMbOf(era), system.ramMb());
        final List<OpenWindow> windows = new ArrayList<>();
        int order = 0;
        for (final Tag one : data.getList("windows", Tag.TAG_COMPOUND)) {
            final CompoundTag window = (CompoundTag) one;
            windows.add(new OpenWindow(window.getString("program"), window.getInt("x"), window.getInt("y"),
                    window.contains("w") ? window.getInt("w") : WINDOW_WIDTH,
                    window.contains("h") ? window.getInt("h") : WINDOW_HEIGHT, false, false,
                    window.getString("state"), 1, order++));
        }
        desktop.showWindows(windows, 0);
        return desktop;
    }

    /** What a desktop's picture is known by among the pictures drawn into textures: what the entry asks for. */
    private record Shown(String key) {
    }
}
