/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.io.File;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import org.slf4j.Logger;

/**
 * A picture of a drawing as it is on the canvas, all of it at once, put among the player's own screenshots, where it
 * can be sent to anybody.
 */
final class ParadoxPicture {

    private static final Logger LOGGER = LogUtils.getLogger();
    /* No desktop is drawn wider than this, so the picture is as sharp as the screen. */
    private static final int WIDEST = 8_192;

    private ParadoxPicture() {
    }

    /** Takes one of a drawing whose canvas is on the screen in this frame, with nothing over it. */
    static void take(final ParadoxApp app, final ParadoxPage page) {
        final DesktopState desktop = DesktopScreen.current();
        if (desktop == null) {
            return;
        }
        final int[] board = page.board();
        final double across = board[0] / (double) desktop.view().width();
        final double down = board[1] / (double) desktop.view().height();
        final double wide = board[2] / (double) desktop.view().width();
        final double tall = board[3] / (double) desktop.view().height();
        final File folder = new File(Minecraft.getInstance().gameDirectory, Screenshot.SCREENSHOT_DIR);
        final File file = new File(folder, ParadoxApp.plain(page.title()) + ".png");
        DesktopPhoto.take(app.session().host(), WIDEST, bytes -> {
            if (bytes.length == 0) {
                return;
            }
            try (NativeImage whole = NativeImage.read(bytes)) {
                final int w = Math.max(1, (int) (whole.getWidth() * wide));
                final int h = Math.max(1, (int) (whole.getHeight() * tall));
                try (NativeImage out = new NativeImage(w, h, false)) {
                    whole.resizeSubRectTo((int) (whole.getWidth() * across), (int) (whole.getHeight() * down), w, h,
                            out);
                    folder.mkdirs();
                    out.writeToFile(file);
                }
                app.tell(PagePen.say(ParadoxTexts.SAVED.with(Screenshot.SCREENSHOT_DIR + "/" + file.getName())));
            } catch (final IOException unwritten) {
                LOGGER.warn("The picture of a drawing could not be written: {}", unwritten.getMessage());
            }
        });
    }
}
