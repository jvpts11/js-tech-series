/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.function.IntUnaryOperator;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * The hand the shells of the later desktops are drawn with: boxes, lines and runs of two colours to a part of the
 * desktop's pixel, words of four sizes that start on a whole pixel of the window, marks of a pixel to a letter, and
 * the programs' icons at any size. What can be pressed is noted as it is drawn. Each family of desktops has its own,
 * which knows its colours.
 */
class ShellPen {

    /** A line as thin as these desktops draw one, and the thicker one along what is in hand. */
    static final float THIN = 0.67F;
    static final float EDGE = 1.33F;
    /** The sizes of the words: a heading, the words of a page and the quiet ones. */
    static final float LARGE = 1.33F;
    static final float WORDS = 1.0F;
    static final float SMALL = Texts.SMALL;
    static final float TINY = 0.67F;

    private static final String DOTS = "..";

    private final GuiGraphics g;
    private final Font font;
    @Nullable
    private final List<Hit> hits;
    private final int mouseX;
    private final int mouseY;

    ShellPen(final GuiGraphics g, final Font font, @Nullable final List<Hit> hits, final int mouseX,
             final int mouseY) {
        this.g = g;
        this.font = font;
        this.hits = hits;
        this.mouseX = mouseX;
        this.mouseY = mouseY;
    }

    /** The middle of the topmost of {@code hits} that goes by {@code id}, or null when none does. */
    @Nullable
    static int[] point(final List<Hit> hits, final String id) {
        for (int i = hits.size() - 1; i >= 0; i--) {
            final Hit hit = hits.get(i);
            if (hit.id().equals(id)) {
                return new int[] {(int) (hit.x() + hit.w() / 2), (int) (hit.y() + hit.h() / 2)};
            }
        }
        return null;
    }

    /** Presses the topmost of {@code hits} at a point; answers whether there was one. */
    static boolean press(final List<Hit> hits, final double mx, final double my) {
        for (int i = hits.size() - 1; i >= 0; i--) {
            final Hit hit = hits.get(i);
            if (hit.holds(mx, my)) {
                hit.pressed().run();
                return true;
            }
        }
        return false;
    }

    static String say(final TextKey key) {
        return GameText.resolve(key);
    }

    static String say(final Text text) {
        return GameText.resolve(text);
    }

    GuiGraphics graphics() {
        return this.g;
    }

    Font font() {
        return this.font;
    }

    /** Whether the pointer is on that. */
    boolean over(final double x, final double y, final double w, final double h) {
        return this.mouseX >= x && this.mouseX < x + w && this.mouseY >= y && this.mouseY < y + h;
    }

    /** Notes that a press there does {@code pressed}; what is noted later is on top. */
    void hit(final String id, final double x, final double y, final double w, final double h,
             final Runnable pressed) {
        if (this.hits != null) {
            this.hits.add(new Hit(id, x, y, w, h, pressed));
        }
    }

    void rect(final float x, final float y, final float w, final float h, final int colour) {
        this.run(x, y, w, h, colour, colour);
    }

    void frame(final float x, final float y, final float w, final float h, final int colour, final float thick) {
        this.corners(x, y, w, thick, colour, colour, colour, colour);
        this.corners(x, y + h - thick, w, thick, colour, colour, colour, colour);
        this.corners(x, y + thick, thick, h - 2 * thick, colour, colour, colour, colour);
        this.corners(x + w - thick, y + thick, thick, h - 2 * thick, colour, colour, colour, colour);
        this.g.flush();
    }

    /** One box, its left side in one colour and its right in another. */
    void run(final float x, final float y, final float w, final float h, final int left, final int right) {
        this.quad(x, y, w, h, left, left, right, right);
    }

    /** One box, its top in one colour and its foot in another. */
    void fall(final float x, final float y, final float w, final float h, final int top, final int foot) {
        this.quad(x, y, w, h, top, foot, foot, top);
    }

    /** What stands behind, out of focus, under {@code tint}; {@code solid} where there is no wallpaper to see. */
    void frosted(@Nullable final WallpaperFrost.Frost frost, final int screenW, final int screenH, final float x,
                 final float y, final float w, final float h, final int tint, final int solid) {
        if (frost == null) {
            this.rect(x, y, w, h, solid);
            return;
        }
        final int x0 = Math.round(x);
        final int y0 = Math.round(y);
        final int wide = Math.round(x + w) - x0;
        final int tall = Math.round(y + h) - y0;
        // The part of the wallpaper that is behind the pane; it is as large as the glass it hangs on.
        this.g.blit(frost.texture(), x0, y0, wide, tall, (float) x0, (float) y0, wide, tall, screenW, screenH);
        this.rect(x, y, w, h, tint);
    }

    /** Writes {@code words} from {@code x}; answers how wide they came out. */
    float text(final String words, final float x, final float y, final int colour, final float size) {
        return words.isEmpty() ? 0 : this.write(Component.literal(words), x, y, colour, size);
    }

    /** The same in heavy letters. */
    float bold(final String words, final float x, final float y, final int colour, final float size) {
        return words.isEmpty() ? 0 : this.write(heavy(words), x, y, colour, size);
    }

    /** How wide heavy letters come out. */
    float boldWide(final String words, final float size) {
        return this.font.width(heavy(words)) * size;
    }

    /** Heavy letters with their middle at {@code middle}. */
    void boldMid(final String words, final float middle, final float y, final int colour, final float size) {
        this.bold(words, middle - this.boldWide(words, size) / 2, y, colour, size);
    }

    /** The same ending at {@code right}. */
    void textTo(final String words, final float right, final float y, final int colour, final float size) {
        this.text(words, right - this.wide(words, size), y, colour, size);
    }

    /** The same with its middle at {@code middle}. */
    void textMid(final String words, final float middle, final float y, final int colour, final float size) {
        this.text(words, middle - this.wide(words, size) / 2, y, colour, size);
    }

    float wide(final String words, final float size) {
        return this.font.width(words) * size;
    }

    /** {@code words} cut to {@code room}, two dots at the end of what was cut. */
    String cut(final String words, final float room, final float size) {
        if (this.wide(words, size) <= room) {
            return words;
        }
        return this.font.plainSubstrByWidth(words, Math.max(0, (int) (room / size) - this.font.width(DOTS))) + DOTS;
    }

    /** The same for heavy letters. */
    String cutBold(final String words, final float room, final float size) {
        String shown = words;
        while (!shown.isEmpty() && this.boldWide(shown.length() < words.length() ? shown + DOTS : shown, size) > room) {
            shown = shown.substring(0, shown.length() - 1);
        }
        return shown.length() < words.length() ? shown + DOTS : words;
    }

    /** A mark, a pixel to each {@code X}, {@code k} across. */
    void glyph(final String[] rows, final float x, final float y, final int colour, final float k) {
        this.texels(rows, x, y, k, letter -> letter == 'X' ? colour : 0);
    }

    /** A small picture of several colours, one to each letter, {@code k} across; a letter without one is left clear. */
    void texels(final String[] rows, final float x, final float y, final float k, final IntUnaryOperator colours) {
        for (int r = 0; r < rows.length; r++) {
            final String row = rows[r];
            int from = 0;
            while (from < row.length()) {
                final int colour = colours.applyAsInt(row.charAt(from));
                int to = from + 1;
                while (to < row.length() && row.charAt(to) == row.charAt(from)) {
                    to++;
                }
                if (colour != 0) {
                    this.corners(x + from * k, y + r * k, (to - from) * k, k, colour, colour, colour, colour);
                }
                from = to;
            }
        }
        // All of them at once: a sign is one thing on the glass, not one for each run of its pixels.
        this.g.flush();
    }

    void glyph(final String[] rows, final float x, final float y, final int colour) {
        this.glyph(rows, x, y, colour, 1.0F);
    }

    /** The same with its middle there. */
    void glyphMid(final String[] rows, final float cx, final float cy, final int colour) {
        this.glyph(rows, cx - rows[0].length() / 2.0F, cy - rows.length / 2.0F, colour);
    }

    /** A program's icon of the set {@code look}, {@code side} across. */
    void icon(@Nullable final ResourceLocation program, final String look, final float x, final float y,
              final float side) {
        this.g.pose().pushPose();
        this.g.pose().translate(x, y, 0.0F);
        this.g.pose().scale(side / ProgramIcons.SIZE, side / ProgramIcons.SIZE, 1.0F);
        ProgramIcons.draw(this.g, 0, 0, ProgramIcons.SIZE, ProgramIcons.SIZE, program, look);
        this.g.pose().popPose();
    }

    private float write(final Component words, final float x, final float y, final int colour, final float size) {
        this.g.pose().pushPose();
        final Matrix4f at = this.g.pose().last().pose();
        this.g.pose().translate(onPixel(x, at.m00(), at.m30()), onPixel(y, at.m11(), at.m31()), 0.0F);
        this.g.pose().scale(size, size, 1.0F);
        Draw.text(this.g, this.font, words, 0, 0, colour);
        this.g.pose().popPose();
        return this.font.width(words) * size;
    }

    private static Component heavy(final String words) {
        return Component.literal(words).withStyle(ChatFormatting.BOLD);
    }

    /*
     * {@code at} moved to the nearest whole pixel of the window, on an axis drawn {@code grown} times from
     * {@code from}: small letters that start between two pixels lose a row or a column of theirs.
     */
    private static float onPixel(final float at, final float grown, final float from) {
        final double pixels = Minecraft.getInstance().getWindow().getGuiScale();
        return grown == 0.0F ? at : (float) ((Math.round((from + at * grown) * pixels) / pixels - from) / grown);
    }

    /* One box with a colour to each corner: the top left's, the foot left's, the foot right's and the top right's. */
    private void quad(final float x, final float y, final float w, final float h, final int topLeft,
                      final int footLeft, final int footRight, final int topRight) {
        this.corners(x, y, w, h, topLeft, footLeft, footRight, topRight);
        // Put on the glass at once: a picture is drawn as it is asked for, and must not land under this.
        this.g.flush();
    }

    private void corners(final float x, final float y, final float w, final float h, final int topLeft,
                         final int footLeft, final int footRight, final int topRight) {
        if (w <= 0 || h <= 0) {
            return;
        }
        final Matrix4f at = this.g.pose().last().pose();
        final VertexConsumer corners = this.g.bufferSource().getBuffer(RenderType.gui());
        corners.addVertex(at, x, y, 0.0F).setColor(topLeft);
        corners.addVertex(at, x, y + h, 0.0F).setColor(footLeft);
        corners.addVertex(at, x + w, y + h, 0.0F).setColor(footRight);
        corners.addVertex(at, x + w, y, 0.0F).setColor(topRight);
    }

    /** Something drawn that a press lands on, by a name a test asks for it by. */
    record Hit(String id, double x, double y, double w, double h, Runnable pressed) {

        boolean holds(final double mx, final double my) {
            return mx >= this.x && mx < this.x + this.w && my >= this.y && my < this.y + this.h;
        }
    }
}
