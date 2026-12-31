/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.catalogue;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.catalogue.Catalogue;
import dev.jstech.computers.client.os.ProgramIcons;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;

/**
 * The cardboard box a system or a program is sold in, standing on the catalogue's page and seen a little from its
 * right: its picture on the front, or its short name for a system that has no mark of its own.
 */
final class CatalogueBox {

    /* The marks of the systems that have one, each square, by the system's id. */
    private static final Map<String, Mark> MARKS = Map.ofEntries(
            mark("frames_95", "splash/frames_95_mark", 64), mark("frames_xp", "splash/frames_xp_mark", 64),
            mark("frames_xp_64", "splash/frames_xp_mark", 64), mark("frames_7", "splash/frames_7_mark", 64),
            mark("frames_10", "splash/frames_10_mark", 64), mark("frames_11", "splash/frames_11_mark", 64),
            mark("cachyos", "splash/cachyos_mark", 192), mark("quince_system", "quince/happy", 32),
            mark("quince_os_9", "quince/fruit_rainbow", 16), mark("quince_os_x", "quince/fruit_aqua", 16),
            mark("quince_os_x_server", "quince/fruit_aqua", 16), mark("quinceos", "quince/fruit_white", 16),
            mark("quinceos_30", "quince/fruit_white", 16), mark("frames_server_2003", "splash/frames_xp_mark", 64),
            mark("frames_server_2008", "splash/frames_7_mark", 64), mark("frames_12", "splash/frames_11_mark", 64),
            mark("linux_mint", "splash/mint_mark", 192), mark("nixos", "splash/nixos_mark", 192),
            mark("freebsd", "splash/freebsd_orb", 32), mark("openbsd", "splash/openbsd_puffy", 32));
    private static final int SHORT = 3;
    private static final int LIGHT = 150;
    private static final int ICON = 16;
    private static final int SIDE_PARTS = 7;

    private CatalogueBox() {
    }

    /** What {@code sold} is called. */
    static String name(final Catalogue.Listing sold) {
        if (sold.system()) {
            final OsDef os = OsRegistry.getOs(sold.id());
            return os == null ? sold.id().getPath() : os.displayName();
        }
        final ProgramSpec program = OsRegistry.getProgram(sold.id());
        return program == null ? sold.id().getPath() : program.displayName();
    }

    /** The house that makes {@code sold}. */
    static String house(final Catalogue.Listing sold) {
        if (sold.system()) {
            final OsDef os = OsRegistry.getOs(sold.id());
            return os == null ? "" : os.house().name();
        }
        final ProgramSpec program = OsRegistry.getProgram(sold.id());
        return program == null ? "" : program.house().name();
    }

    /** What {@code sold} does, in the player's language; empty for a system, which the page speaks of itself. */
    static String about(final Catalogue.Listing sold) {
        final ProgramSpec program = sold.system() ? null : OsRegistry.getProgram(sold.id());
        return program == null ? "" : Component.translatableWithFallback(program.descriptionKey(),
                program.description()).getString();
    }

    /** Draws the box of {@code sold} with its front at {@code x}, {@code y}, {@code w} by {@code h}. */
    static void draw(final GuiGraphics g, final Font font, final Catalogue.Listing sold, final List<String> styles,
                     final int x, final int y, final int w, final int h) {
        final int face = CatalogueLook.box(sold.id().toString());
        final int side = Math.max(3, w / SIDE_PARTS);
        g.fill(x + 2, y + h, x + w + side + 1, y + h + 1, CatalogueLook.BOXES.get().shadow());
        g.fill(x, y, x + w, y + h, face);
        g.fill(x, y, x + w, y + 1, toned(face, 1.35F));
        g.fill(x, y, x + 1, y + h, toned(face, 1.2F));
        // Its side, drawn back a pixel for every two across, darker the farther it goes.
        for (int i = 0; i < side; i++) {
            g.fill(x + w + i, y + 1 + i / 2, x + w + i + 1, y + h - i / 2, toned(face, 0.7F - 0.04F * i));
        }
        final int band = Math.max(2, h / 12);
        g.fill(x + 1, y + h - 2 * band, x + w, y + h - band, toned(face, 0.75F));
        final Mark mark = sold.system() ? MARKS.get(own(sold.id())) : null;
        final int room = Math.min(w - 4, h - 8);
        if (mark != null) {
            final int size = room >= 2 * ICON ? 2 * ICON : ICON;
            final int left = x + (w - size) / 2;
            final int top = y + (h - size) / 2 - 1;
            Draw.blended(() -> g.blit(mark.picture(), left, top, size, size, 0.0F, 0.0F, mark.size(), mark.size(),
                    mark.size(), mark.size()));
        } else if (!sold.system()) {
            icon(g, sold.id(), styles, x + w / 2, y + h / 2 - 1, room >= 2 * ICON ? 2 : 1);
        } else {
            word(g, font, name(sold), x, y, w, h, face);
        }
    }

    /* A program's icon in the middle of the box, {@code times} its size. */
    private static void icon(final GuiGraphics g, final ResourceLocation id, final List<String> styles, final int cx,
                             final int cy, final int times) {
        g.pose().pushPose();
        g.pose().translate(cx - ICON * times / 2.0F, cy - ICON * times / 2.0F, 0.0F);
        g.pose().scale(times, times, 1.0F);
        ProgramIcons.drawFirst(g, 0, 0, ICON, ICON, id, styles);
        g.pose().popPose();
    }

    /* A system's short name, as large as the box takes. */
    private static void word(final GuiGraphics g, final Font font, final String name, final int x, final int y,
                             final int w, final int h, final int face) {
        final String word = shortened(name);
        final float scale = Math.min(2.0F, (w - 4.0F) / font.width(word));
        final CatalogueLook.Boxes boxes = CatalogueLook.BOXES.get();
        final int ink = light(face) ? boxes.onLight() : boxes.onDark();
        Texts.scaled(g, font, word, x + Math.round((w - font.width(word) * scale) / 2.0F),
                y + Math.round((h - font.lineHeight * scale) / 2.0F), scale, ink);
    }

    /* The first letters of the first word that says which system it is: DOS of MC-DOS 6.22, SOL of Solarix 10. */
    private static String shortened(final String name) {
        final String first = name.strip().split("\\s+")[0];
        final String word = first.substring(first.lastIndexOf('-') + 1);
        final String kept = word.isEmpty() ? first : word;
        return kept.substring(0, Math.min(SHORT, kept.length())).toUpperCase(Locale.ROOT);
    }

    private static String own(final ResourceLocation id) {
        return JsComputers.MODID.equals(id.getNamespace()) ? id.getPath() : id.toString();
    }

    private static boolean light(final int colour) {
        return (FastColor.ARGB32.red(colour) * 3 + FastColor.ARGB32.green(colour) * 6 + FastColor.ARGB32.blue(colour))
                / 10 > LIGHT;
    }

    private static int toned(final int colour, final float by) {
        return FastColor.ARGB32.color(FastColor.ARGB32.alpha(colour), tone(FastColor.ARGB32.red(colour), by),
                tone(FastColor.ARGB32.green(colour), by), tone(FastColor.ARGB32.blue(colour), by));
    }

    private static int tone(final int part, final float by) {
        return Math.clamp(Math.round(part * by), 0, 255);
    }

    private static Map.Entry<String, Mark> mark(final String system, final String picture, final int size) {
        return Map.entry(system, new Mark(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
                "textures/gui/" + picture + ".png"), size));
    }

    /* A system's mark and how large its picture is. */
    private record Mark(ResourceLocation picture, int size) {
    }
}
