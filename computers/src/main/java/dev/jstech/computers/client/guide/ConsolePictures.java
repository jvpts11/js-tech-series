/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.guide;

import dev.jstech.computers.client.monitor.MonitorPainter;
import dev.jstech.computers.gui.MonitorGlass;
import dev.jstech.computers.monitor.IMonitorPicture;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.core.api.client.IGuideBlockRenderer;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;

/**
 * A computer's text console as a manual pictures it: the glass of a monitor showing the lines the entry gives and the
 * prompt under them, drawn by what draws a console on a monitor in the world, so it looks as the reader will see it.
 * An entry gives {@code {"system": "jsc:openbsd", "lines": ["...", "..."], "prompt": "puffy# "}}, and may add an
 * {@code "era"} and a {@code "zoom"}, which shows the left of the glass larger; what a console prints is the same in
 * every language, so its lines are not translated.
 */
public final class ConsolePictures implements IGuideBlockRenderer {

    /** The kind of drawing a manual names to picture a console. */
    public static final ResourceLocation KIND = ResourceLocation.fromNamespaceAndPath("jsc", "console");
    /* The console's letters at their own size, as a monitor's glass draws them. */
    private static final int FULL_SIZE = 100;

    @Override
    public void draw(final GuiGraphics graphics, final Font font, final int x, final int y, final int width,
                     final int height, final CompoundTag data, final int mouseX, final int mouseY) {
        final ResourceLocation id = ResourceLocation.tryParse(data.getString("system"));
        final OsDef system = id == null ? null : OsRegistry.getOs(id);
        final Era named = data.contains("era") ? HardwareEra.seriesNamed(data.getString("era")) : null;
        final Era era = named != null ? named : system != null ? system.minEra() : HardwareEra.STANDARD;
        final List<WireLine> lines = new ArrayList<>();
        for (final Tag line : data.getList("lines", Tag.TAG_STRING)) {
            lines.add(new WireLine(line.getAsString(), CliStyle.PLAIN.id()));
        }
        final IMonitorPicture.Console console = new IMonitorPicture.Console(era, lines, data.getString("prompt"),
                system == null ? null : system.platform(), FULL_SIZE);
        FacePictures.intoGlass(graphics, x, y, width, height, FacePictures.zoomOf(data), () -> MonitorPainter.paint(
                graphics, MonitorGlass.WIDTH, MonitorGlass.HEIGHT, console, BlockPos.ZERO, 0.0F));
    }
}
