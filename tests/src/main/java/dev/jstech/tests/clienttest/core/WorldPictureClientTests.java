/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.core;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.NativeImage;
import dev.jstech.core.client.view.WorldPicture;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * The player's view drawn once more at a camera's size: it is of the size asked for, with the world in it, and the
 * game goes on drawing on its own window as before.
 */
public final class WorldPictureClientTests {

    private static final int SETTLE = 20;
    private static final int WIDTH = 1_280;
    private static final int HEIGHT = 960;
    /* The colours a picture of a wall of wool and the sky over it has at the least. */
    private static final int SOME_COLOURS = 12;

    private WorldPictureClientTests() {
    }

    @ClientTest
    public static void take_drawsTheViewAtTheSizeAskedFor(final ClientTestContext ctx) {
        final Taken taken = new Taken();
        final RenderTarget window = ctx.mc().getMainRenderTarget();
        ctx.thenBuild(0, world -> {
            for (int x = 0; x < 8; x++) {
                for (int y = 2; y < 6; y++) {
                    world.setBlock(new BlockPos(x, y, 1), (x + y) % 2 == 0 ? Blocks.RED_WOOL.defaultBlockState()
                            : Blocks.LIME_WOOL.defaultBlockState());
                }
            }
        })
                .thenTeleport(SETTLE, new BlockPos(4, 2, 8), Direction.NORTH)
                .thenAwaitLandDrawn(200)
                .then(SETTLE, () -> NeoForge.EVENT_BUS.addListener(RenderFrameEvent.Post.class, taken::take))
                .thenWaitUntil(() -> taken.done, 200, "the picture")
                .thenAssert(0, () -> taken.width == WIDTH && taken.height == HEIGHT, "a picture of the size asked for")
                .thenAssert(0, () -> taken.colours >= SOME_COLOURS, "the world in it, not one colour")
                .thenAssert(0, () -> ctx.mc().getMainRenderTarget() == window && !WorldPicture.taking()
                                && window.width == ctx.mc().getWindow().getWidth(),
                        "the game to draw on its own window again")
                .thenScreenshot(2, "after");
    }

    /* The picture, taken once at the end of a frame, and what was in it. */
    private static final class Taken {

        private boolean done;
        private int width;
        private int height;
        private int colours;

        private void take(final RenderFrameEvent.Post event) {
            if (done || Minecraft.getInstance().level == null) {
                return;
            }
            done = true;
            try (NativeImage image = WorldPicture.take(WIDTH, HEIGHT, 1.0F)) {
                if (image == null) {
                    return;
                }
                width = image.getWidth();
                height = image.getHeight();
                final Set<Integer> seen = new HashSet<>();
                for (int y = 0; y < height; y += 7) {
                    for (int x = 0; x < width; x += 7) {
                        seen.add(image.getPixelRGBA(x, y));
                    }
                }
                colours = seen.size();
            }
        }
    }
}
