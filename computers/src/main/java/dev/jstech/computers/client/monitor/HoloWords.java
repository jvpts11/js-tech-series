/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.monitor;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.jstech.core.client.gui.component.Texts;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Matrix4f;

/**
 * The words that float over a hologram, drawn once everything else of the frame is: the light of a hologram stands in
 * front of the wall behind it, and drawn with the plinth its names were cut wherever another block, drawn after it,
 * stood behind them.
 */
public final class HoloWords {

    private static final List<Words> SAID = new ArrayList<>();
    /* Past this many in a frame the rest are dropped, should no frame ever come to draw them. */
    private static final int MOST = 1_024;

    private HoloWords() {
    }

    /** Hands the game's bus what draws them, once, from the mod's client set-up. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(RenderLevelStageEvent.class, HoloWords::draw);
    }

    /** Says {@code text}, centred, where {@code pose} stands and as large as it says, when the frame is done. */
    static void say(final PoseStack pose, final String text, final int colour) {
        if (SAID.size() < MOST) {
            SAID.add(new Words(new Matrix4f(pose.last().pose()), text, colour));
        }
    }

    /** {@code text} cut to {@code width} of the font's pixels, its end in dots when it does not fit. */
    static String cut(final String text, final int width) {
        return Texts.clip(Minecraft.getInstance().font, text, width);
    }

    private static void draw(final RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS || SAID.isEmpty()) {
            return;
        }
        final Font font = Minecraft.getInstance().font;
        final MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        for (final Words one : SAID) {
            font.drawInBatch(one.text(), -font.width(one.text()) / 2.0F, 0.0F, one.colour(), false, one.at(), buffers,
                    Font.DisplayMode.SEE_THROUGH, 0, LightTexture.FULL_BRIGHT);
        }
        buffers.endBatch();
        SAID.clear();
    }

    /** Words, where they stand and their colour. */
    private record Words(Matrix4f at, String text, int colour) {
    }
}
