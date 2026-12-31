/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Draws a program's icon from its texture. Each program ships a real 16x16 pixel-art sprite per Frames edition
 * at {@code textures/gui/program/<program>/<os>.png}, genuinely different artwork per era, not a recolour:
 * Frames 95 is chunky outlined pixel art, Frames XP is glossy Luna pixel art, Frames 11 is flat two-tone pixel
 * art. The path is in the namespace of the program's id, so a mod that brings a program ships its icon among its own
 * files and it is drawn with no code.
 *
 * <p>Every sprite is drawn at its native 16 pixels, 1:1, centered in the requested box, never resampled.
 * The only scaling is the game's own uniform GUI scale, which keeps the pixels crisp exactly like item icons.
 * An unknown or null id falls back to the {@code generic} sprite so a launcher never shows a missing texture;
 * which file stands in for which is {@link SkinSprites}'s to say.
 */
public final class ProgramIcons {

    /** Native sprite size; sprites are authored at this size and drawn 1:1. */
    public static final int SIZE = 16;

    /** Marks an icon set drawn for a desktop as it looked on Legacy-era hardware. */
    public static final String PERIOD_SUFFIX = SkinSprites.PERIOD_SUFFIX;

    private static final String SET = "program";

    @Nullable
    private static Map<String, ResourceLocation> brought;

    private ProgramIcons() {
    }

    /**
     * Draws {@code programId}'s icon in the artwork style of {@code os} (a Frames edition or a Linux desktop
     * environment id), centered in the box and fitted to it when the box is smaller than the sprite: most call
     * sites hand over a box shorter or narrower than 16 (a taskbar button, a menu row), and a sprite drawn at
     * its full size there spilled over the text and borders around it.
     */
    public static void draw(final GuiGraphics g, final int x, final int y, final int w, final int h,
                            final ResourceLocation programId, final String os) {
        SkinSprites.draw(g, SkinSprites.find(SET, pictureOf(programId, os), "generic", os), x, y, w, h, SIZE);
    }

    /**
     * Draws {@code programId}'s icon as {@link #draw} does, in the artwork of the first of {@code styles} it has one
     * in, for a place that is no desktop: a program of one system alone is not drawn by the stand-in of another's.
     */
    public static void drawFirst(final GuiGraphics g, final int x, final int y, final int w, final int h,
                                 final ResourceLocation programId, final List<String> styles) {
        draw(g, x, y, w, h, programId, styles.stream().filter(os -> SkinSprites.has(SET, pictureOf(programId, os), os))
                .findFirst().orElse(styles.getFirst()));
    }

    /*
     * The name the picture is found under: another mod's program has its own in that mod's namespace, or, when it
     * ships none there, in this mod's set under the path of its id. A caller that only had the path of the id named
     * the program as if it were this mod's, so one of another mod's is looked for under that path.
     */
    private static String pictureOf(@Nullable final ResourceLocation programId, final String os) {
        if (programId == null) {
            return "generic";
        }
        final ResourceLocation id = JsComputers.MODID.equals(programId.getNamespace())
                ? brought().getOrDefault(programId.getPath(), programId) : programId;
        return !JsComputers.MODID.equals(id.getNamespace()) && SkinSprites.has(SET, id.toString(), os) ? id.toString()
                : id.getPath();
    }

    /* The programs of other mods, by the path of their ids; read once, since the registry closes as the game loads. */
    private static Map<String, ResourceLocation> brought() {
        if (brought == null || !OsRegistry.isFrozen()) {
            final Map<String, ResourceLocation> found = new HashMap<>();
            for (final ProgramSpec program : OsRegistry.programs()) {
                if (!JsComputers.MODID.equals(program.id().getNamespace())) {
                    found.put(program.id().getPath(), program.id());
                }
            }
            brought = Map.copyOf(found);
        }
        return brought;
    }
}
