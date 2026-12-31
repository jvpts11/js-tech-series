/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.draw;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import java.util.List;
import java.util.SequencedMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * The buffers for what is drawn over the world late in its frame, after the particles, the clouds or the rain.
 *
 * <p>The game empties its own buffers for the last time before its particles. Drawing later into them is still fine in
 * the game as it comes, since ending a batch draws it there and then. A shader mod puts buffers of its own in their
 * place while the world is drawn, though, which gather everything and draw nothing when a single batch is ended, so
 * whatever is handed to them that late is never seen. {@link #atOnce()} answers buffers that draw as they are ended
 * either way: the game's own, or these when others stand in for them.
 */
@ApiStatus.Experimental
public final class WorldBuffers {

    private static final int SHARED = 1 << 18;
    @Nullable
    private static MultiBufferSource.BufferSource own;

    private WorldBuffers() {
    }

    /** The buffers to draw into now, on the render thread; whoever draws ends the batches they started. */
    public static MultiBufferSource.BufferSource atOnce() {
        return atOnce(Minecraft.getInstance().renderBuffers().bufferSource());
    }

    /** {@code game} when it draws a batch as it is ended, or buffers that do when it is a stand-in of another mod's. */
    public static MultiBufferSource.BufferSource atOnce(final MultiBufferSource.BufferSource game) {
        if (game.getClass() == MultiBufferSource.BufferSource.class) {
            return game;
        }
        if (own == null) {
            own = MultiBufferSource.immediateWithBuffers(beside(), new ByteBufferBuilder(SHARED));
        }
        return own;
    }

    /*
     * The kinds that keep a buffer each, as in the game: an enchanted item is written to its sheet and to its glint at
     * the same time, and two kinds sharing one buffer cannot both be open.
     */
    private static SequencedMap<RenderType, ByteBufferBuilder> beside() {
        final SequencedMap<RenderType, ByteBufferBuilder> kinds = new Object2ObjectLinkedOpenHashMap<>();
        for (final RenderType kind : List.of(Sheets.solidBlockSheet(), Sheets.cutoutBlockSheet(),
                Sheets.translucentCullBlockSheet(), RenderType.armorEntityGlint(), RenderType.glint(),
                RenderType.glintTranslucent(), RenderType.entityGlint(), RenderType.entityGlintDirect())) {
            kinds.put(kind, new ByteBufferBuilder(kind.bufferSize()));
        }
        return kinds;
    }
}
