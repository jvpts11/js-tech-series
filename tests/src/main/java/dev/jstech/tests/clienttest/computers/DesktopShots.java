/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.jstech.computers.client.guide.DesktopPictures;
import dev.jstech.computers.gui.MonitorGlass;
import dev.jstech.core.api.client.GuideBlockRenderers;
import dev.jstech.tests.clienttest.ClientTestContext;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;

/** Whole desktops drawn as the manuals' pictures draw a machine's, one after the other, each photographed. */
final class DesktopShots {

    private static final int OPEN = 40;
    private static final int SETTLE = 6;
    private static final int GROUND = 0xFF202428;

    private DesktopShots() {
    }

    /** Draws each and takes its picture. */
    static void shoot(final ClientTestContext ctx, final List<Shot> shots) {
        ClientTestContext chain = ctx;
        for (final Shot shot : shots) {
            chain = chain.then(0, () -> Minecraft.getInstance().setScreen(new Glass(shot.picture())))
                    .thenAwaitScreen(Glass.class, OPEN)
                    .thenScreenshot(SETTLE, shot.label())
                    .thenAssert(1, () -> Minecraft.getInstance().screen instanceof Glass,
                            "drawing " + shot.label() + " took the screen down")
                    .thenAssert(0, () -> empty(shot).isEmpty(), shot.label() + " has a window with nothing in it");
        }
        chain.then(0, () -> Minecraft.getInstance().setScreen(null)).thenAwaitNoScreen(OPEN);
    }

    private static List<String> empty(final Shot shot) {
        return GuideBlockRenderers.get(DesktopPictures.KIND) instanceof DesktopPictures drawn
                ? drawn.emptyWindows(shot.picture()) : List.of(shot.label());
    }

    /** One picture: what it is called and the desktop it shows, as an entry of the manuals names one. */
    record Shot(String label, String desktop) {

        private CompoundTag picture() {
            try {
                return TagParser.parseTag(this.desktop);
            } catch (final CommandSyntaxException e) {
                throw new IllegalStateException("not a tag for " + this.label, e);
            }
        }
    }

    /** A plain screen with one desktop in its middle, a unit of its glass to each of the screen's. */
    private static final class Glass extends Screen {

        private final CompoundTag desktop;

        private Glass(final CompoundTag desktop) {
            super(Component.empty());
            this.desktop = desktop;
        }

        @Override
        public void render(final GuiGraphics graphics, final int mouseX, final int mouseY, final float partialTick) {
            graphics.fill(0, 0, this.width, this.height, GROUND);
            GuideBlockRenderers.get(DesktopPictures.KIND).draw(graphics, this.font,
                    (this.width - MonitorGlass.WIDTH) / 2, (this.height - MonitorGlass.HEIGHT) / 2,
                    MonitorGlass.WIDTH, MonitorGlass.HEIGHT, this.desktop, mouseX, mouseY);
        }
    }
}
