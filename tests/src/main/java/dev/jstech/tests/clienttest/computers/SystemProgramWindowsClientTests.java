/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.jstech.computers.client.os.ProgramClient;
import dev.jstech.core.api.client.GuideBlockRenderers;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * The desktop programs of the systems a test machine rarely boots (PK-UX, Solarix, CachyOS, the Quince, Droidix) and of
 * the Linux installers, each drawn in a window of its own system's desktop as a monitor shows it, the way the manuals'
 * pictures draw a machine: that each is registered, that the desktop builds its window, and that drawing it brings
 * nothing down. Six to a board, each board a screenshot to look at.
 */
public final class SystemProgramWindowsClientTests {

    private static final int OPEN = 20;
    private static final int SETTLE = 12;
    /* Where a board's desktops stand: three across, two down, each in a cell of this size. */
    private static final int ACROSS = 3;
    private static final int PER_BOARD = 6;
    private static final int CELL_WIDTH = 150;
    private static final int CELL_HEIGHT = 100;
    private static final int GAP = 8;
    /* Each program, the system it runs on, the desktop drawn under it and the era its machine is of. */
    private static final List<Shown> PROGRAMS = List.of(
            new Shown("cachyos_hello", "cachyos", "kde_plasma", "advanced"),
            new Shown("calamares", "cachyos", "kde_plasma", "advanced"),
            new Shown("krdc", "ubuntu", "kde_plasma", "standard"),
            new Shown("live_installer", "ubuntu", "gnome", "standard"),
            new Shown("chromo_installer", "chromo_os", "", "standard"),
            new Shown("vm_console", "ubuntu", "gnome", "standard"),
            new Shown("vnc_viewer", "pk_ux_11i_v3", "cde", "transition"),
            new Shown("sam", "pk_ux_11i_v3", "cde", "transition"),
            new Shown("glanceplus", "pk_ux_11i_v3", "cde", "transition"),
            new Shown("ignis_ux", "pk_ux_11i_v3", "cde", "transition"),
            new Shown("integrity_vm_manager", "pk_ux_11i_v3", "cde", "transition"),
            new Shown("serviceward", "pk_ux_11i_v3", "cde", "transition"),
            new Shown("chime", "solarix_11", "gnome", "standard"),
            new Shown("container_manager", "solarix_11", "gnome", "standard"),
            new Shown("zfs_admin", "solarix_11", "gnome", "standard"),
            new Shown("smc", "solarix_10", "gnome", "transition"),
            new Shown("sun_ray_admin", "solarix_10", "gnome", "transition"),
            new Shown("stellaroffice", "solarix_11", "gnome", "standard"),
            new Shown("screen_sharing", "quince_os_x", "", "transition"),
            new Shown("megashell", "frames_10", "", "standard"),
            new Shown("system_properties", "frames_10", "", "standard"),
            new Shown("your_phone", "droidix", "", "standard"));

    private SystemProgramWindowsClientTests() {
    }

    /* Each program has a window its desktop knows how to build, and draws in it on its own system. */
    @ClientTest(timeoutTicks = 1200)
    public static void systemPrograms_drawTheirWindowsOnTheirOwnDesktops(final ClientTestContext ctx) {
        final List<String> missing = new ArrayList<>();
        for (final Shown shown : PROGRAMS) {
            if (!ProgramClient.hasWindow(jsc(shown.program()))) {
                missing.add(shown.program());
            }
        }
        ctx.assertTrue(missing.isEmpty(), "no window is registered for " + missing);
        ClientTestContext chain = ctx;
        for (int from = 0; from < PROGRAMS.size(); from += PER_BOARD) {
            final List<Shown> board = PROGRAMS.subList(from, Math.min(PROGRAMS.size(), from + PER_BOARD));
            final String label = "system-programs-" + (from / PER_BOARD);
            chain = chain.then(0, () -> Minecraft.getInstance().setScreen(new Board(board)))
                    .thenAwaitScreen(Board.class, OPEN)
                    .thenScreenshot(SETTLE, label)
                    .thenAssert(1, () -> Minecraft.getInstance().screen instanceof Board,
                            "drawing " + board + " took the board down");
        }
        chain.then(0, () -> Minecraft.getInstance().setScreen(null)).thenAwaitNoScreen(OPEN);
    }

    private static ResourceLocation jsc(final String path) {
        return ResourceLocation.fromNamespaceAndPath("jsc", path);
    }

    /** A program shown on {@code system} under {@code desktop} (its own when empty), in a machine of {@code era}. */
    private record Shown(String program, String system, String desktop, String era) {

        CompoundTag picture() {
            final String under = desktop.isEmpty() ? "" : "desktop:\"jsc:" + desktop + "\",";
            try {
                return TagParser.parseTag("{system:\"jsc:" + system + "\"," + under + "era:\"" + era
                        + "\",windows:[{program:\"jsc:" + program + "\",x:12,y:8,w:340,h:216}]}");
            } catch (final CommandSyntaxException e) {
                throw new IllegalStateException("not a tag for " + program, e);
            }
        }
    }

    /** A plain screen drawing each program's desktop in a cell, as a manual's page keeps room for one. */
    private static final class Board extends Screen {

        private final List<Shown> shown;

        Board(final List<Shown> shown) {
            super(Component.empty());
            this.shown = shown;
        }

        @Override
        public void render(final GuiGraphics graphics, final int mouseX, final int mouseY, final float partialTick) {
            graphics.fill(0, 0, this.width, this.height, 0xFF202428);
            final int left = (this.width - ACROSS * CELL_WIDTH - (ACROSS - 1) * GAP) / 2;
            for (int at = 0; at < this.shown.size(); at++) {
                final Shown one = this.shown.get(at);
                final int x = left + at % ACROSS * (CELL_WIDTH + GAP);
                final int y = GAP + 10 + at / ACROSS * (CELL_HEIGHT + GAP + 10);
                graphics.drawString(this.font, one.program() + " on " + one.system(), x, y - 10, 0xFFE0E0E0, false);
                GuideBlockRenderers.get(jsc("desktop")).draw(graphics, this.font, x, y, CELL_WIDTH, CELL_HEIGHT,
                        one.picture(), mouseX, mouseY);
            }
        }
    }
}
