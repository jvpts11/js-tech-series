/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.client.os.RemotePicture;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import java.nio.ByteBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

/**
 * A remote session's picture stands still (computers/docs/design/programs.md): in a window moved and scaled away from
 * the screen's corner, the frames that come and the frames that stay up between them are one picture at one place,
 * read off the screen frame after frame, and nothing of it lands outside its area.
 */
public final class RemotePictureClientTests {

    private static final int WAIT = 200;
    /* How many frames must have come, and how many stayed up between them, before the test is content. */
    private static final int CAME = 4;
    private static final int KEPT = 20;

    private RemotePictureClientTests() {
    }

    @ClientTest(timeoutTicks = 600)
    public static void remotePicture_awayFromTheOrigin_isOnePictureFrameAfterFrame(final ClientTestContext ctx) {
        final Watched[] screen = new Watched[1];
        ctx.afterTest(() -> {
            ctx.mc().setScreen(null);
            if (screen[0] != null) {
                screen[0].release();
            }
        });
        ctx.then(0, () -> {
                    screen[0] = new Watched();
                    ctx.mc().setScreen(screen[0]);
                })
                .thenAwaitScreen(Watched.class, WAIT)
                .thenWaitUntil(() -> screen[0].came() >= CAME && screen[0].kept() >= KEPT, WAIT,
                        "frames of the picture to come and to stay up between them")
                .then(0, () -> {
                    ctx.assertTrue(screen[0].wrong() == 0, screen[0].wrong() + " of " + screen[0].seen()
                            + " frames showed something else than the picture where it stands: " + screen[0].first());
                    ctx.assertTrue(screen[0].spilt() == 0, screen[0].spilt() + " of " + screen[0].seen()
                            + " frames drew outside the picture's area");
                });
    }

    /*
     * A screen with one picture of four coloured quarters, drawn under a pose moved and scaled as a window's is, that
     * reads each frame back off the screen as soon as it is drawn.
     */
    private static final class Watched extends Screen {

        private final RemotePicture picture = new RemotePicture();
        private final ByteBuffer read = BufferUtils.createByteBuffer(CHANNELS);
        private int seen;
        private int kept;
        private int wrong;
        private int spilt;
        private String first = "";

        /* Where the window stands on the screen, and how much smaller it is drawn. */
        private static final int LEFT = 90;
        private static final int TOP = 50;
        private static final float SCALE = 0.5F;
        /* The picture's area in the window's own points. */
        private static final int INSET = 16;
        private static final int SIZE = 96;
        /* Two frames a second, a telephone line's: most frames drawn are the one that stays up. */
        private static final int FPS = 2;
        private static final int GROUND = 0xFF202020;
        private static final int[] QUARTERS = {0xFFFF0000, 0xFF00FF00, 0xFF0000FF, 0xFFFFFF00};
        private static final int CHANNELS = 4;
        private static final int BYTE = 0xFF;

        Watched() {
            super(Component.empty());
        }

        @Override
        public void render(final GuiGraphics g, final int mouseX, final int mouseY, final float partialTick) {
            g.fill(0, 0, width, height, GROUND);
            final int before = picture.frames();
            g.pose().pushPose();
            g.pose().translate(LEFT, TOP, 0);
            g.pose().scale(SCALE, SCALE, 1);
            picture.paint(g, INSET, INSET, SIZE, SIZE, FPS, false, () -> quarters(g));
            g.pose().popPose();
            g.flush();
            seen++;
            if (picture.frames() == before) {
                kept++;
            }
            check();
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }

        int came() {
            return picture.frames();
        }

        int kept() {
            return kept;
        }

        int seen() {
            return seen;
        }

        int wrong() {
            return wrong;
        }

        int spilt() {
            return spilt;
        }

        String first() {
            return first;
        }

        void release() {
            picture.close();
        }

        private void quarters(final GuiGraphics g) {
            final int half = SIZE / 2;
            for (int i = 0; i < QUARTERS.length; i++) {
                final int x = INSET + i % 2 * half;
                final int y = INSET + i / 2 * half;
                g.fill(x, y, x + half, y + half, QUARTERS[i]);
            }
        }

        /* Reads the middle of each quarter where the pose puts it, and a point of the window beside the picture. */
        private void check() {
            final int half = Math.round(SIZE * SCALE / 2);
            final int corner = Math.round(INSET * SCALE);
            boolean right = true;
            for (int i = 0; i < QUARTERS.length; i++) {
                final int x = LEFT + corner + half / 2 + i % 2 * half;
                final int y = TOP + corner + half / 2 + i / 2 * half;
                final int shown = pixel(x, y);
                if (shown != QUARTERS[i] && right) {
                    right = false;
                    if (first.isEmpty()) {
                        first = "frame " + seen + ", quarter " + i + " is " + Integer.toHexString(shown);
                    }
                }
            }
            if (!right) {
                wrong++;
            }
            if (pixel(LEFT + corner / 2, TOP + corner / 2) != GROUND) {
                spilt++;
            }
        }

        /* The colour just drawn at a point of the screen, as ARGB, its alpha taken as solid. */
        private int pixel(final int x, final int y) {
            final Minecraft game = Minecraft.getInstance();
            final double scale = game.getWindow().getGuiScale();
            final int px = (int) (x * scale + scale / 2);
            // The screen's rows count up from its foot.
            final int py = game.getMainRenderTarget().height - 1 - (int) (y * scale + scale / 2);
            read.clear();
            GL11.glReadPixels(px, py, 1, 1, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, read);
            return BYTE << 24 | (read.get(0) & BYTE) << 16 | (read.get(1) & BYTE) << 8 | read.get(2) & BYTE;
        }
    }
}
