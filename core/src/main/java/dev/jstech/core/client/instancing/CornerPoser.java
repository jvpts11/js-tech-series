/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.instancing;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.mojang.logging.LogUtils;
import dev.jstech.core.JsCore;
import dev.jstech.core.light.LightCube;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.slf4j.Logger;

/**
 * Poses the corners of a model on the graphics card, into a buffer kept there. A shader pack draws the world with
 * programs of its own, which know nothing of a model's bones; handed corners already posed they draw it as any other,
 * and what the game sends for a frame is where each bone is and no corner at all. The corners are laid out in whatever
 * way the pack wants them, taken apart in words of four bytes, of which only those that a pose changes are worked out.
 *
 * <p>Made for one layout, on the render thread, and closed there. None is made on a graphics card that cannot, nor for
 * a layout it cannot take apart, and whoever wanted it draws as before.
 */
@ApiStatus.Experimental
public final class CornerPoser implements AutoCloseable {

    private final int program;
    private final int words;
    private final int light;
    private final int overlay;
    private final int lamps;
    private final int sides;
    private final InstanceTexels bones = new InstanceTexels();
    private final float[] around = new float[LightCube.SIDES * 3];
    private boolean checked;

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceLocation SHADER = ResourceLocation.fromNamespaceAndPath(JsCore.MODID,
            "shaders/core/kit_posed.vsh");
    private static final String VERSION = "#version 150";
    /** The bytes of a word, which every part of a corner's layout must begin at a multiple of. */
    public static final int WORD = 4;
    /* The most words a corner may have, as many as the shader hands on. */
    private static final int MOST_WORDS = 16;
    private static final int PLACE_WORDS = 3;
    private static final int IN_ONE = 4;
    /* The attributes: the place, the words four at a time, and the bone with whether it glows. */
    private static final int PLACE = 0;
    private static final int CORNER = 1;
    private static final int PART = 5;
    private static final String TANGENT = "at_tangent";

    private CornerPoser(final int program, final int words) {
        this.program = program;
        this.words = words;
        this.light = GL20.glGetUniformLocation(program, "Light");
        this.overlay = GL20.glGetUniformLocation(program, "Overlay");
        this.lamps = GL20.glGetUniformLocation(program, "Lamps");
        this.sides = GL20.glGetUniformLocation(program, "Sides");
    }

    /** One for corners laid out as {@code format}, or none. */
    public static @Nullable CornerPoser of(final VertexFormat format) {
        final int words = format.getVertexSize() / WORD;
        final int colour = wordOf(format, VertexFormatElement.COLOR);
        final int overlay = wordOf(format, VertexFormatElement.UV1);
        final int light = wordOf(format, VertexFormatElement.UV2);
        final int normal = wordOf(format, VertexFormatElement.NORMAL);
        if (format.getVertexSize() % WORD != 0 || words > MOST_WORDS || colour < 0 || overlay < 0 || light < 0
                || normal < 0 || wordOf(format, VertexFormatElement.POSITION) != 0) {
            return null;
        }
        final int tangent = format.getElementAttributeNames().contains(TANGENT)
                ? wordOf(format, format.getElementMapping().get(TANGENT)) : -1;
        final String told = VERSION + defined("COLOUR", colour) + defined("OVERLAY", overlay)
                + defined("LIGHT", light) + defined("NORMAL", normal) + defined("TANGENT", tangent) + "\n";
        try (InputStream in = Minecraft.getInstance().getResourceManager().open(SHADER)) {
            final int program = made(new String(in.readAllBytes(), StandardCharsets.UTF_8).replace(VERSION, told),
                    words);
            return program == 0 ? null : new CornerPoser(program, words);
        } catch (final IOException missing) {
            LOGGER.warn("The shader that poses models on the graphics card cannot be read", missing);
            return null;
        }
    }

    /**
     * Sends corners as they are at rest, each in its bone: {@code laid} as the layout has them, {@code parts} with a
     * number for each, twice its bone's and one more when it glows.
     */
    public Rest rest(final ByteBuffer laid, final IntBuffer parts) {
        final int stride = this.words * WORD;
        final int vertexArray = GlStateManager._glGenVertexArrays();
        GlStateManager._glBindVertexArray(vertexArray);
        final int corners = GlStateManager._glGenBuffers();
        GlStateManager._glBindBuffer(GL15.GL_ARRAY_BUFFER, corners);
        GL15.glBufferData(GL15.GL_ARRAY_BUFFER, laid, GL15.GL_STATIC_DRAW);
        GL20.glEnableVertexAttribArray(PLACE);
        GL20.glVertexAttribPointer(PLACE, PLACE_WORDS, GL11.GL_FLOAT, false, stride, 0L);
        for (int first = 0; first < this.words; first += IN_ONE) {
            GL20.glEnableVertexAttribArray(CORNER + first / IN_ONE);
            GL30.glVertexAttribIPointer(CORNER + first / IN_ONE, Math.min(IN_ONE, this.words - first),
                    GL11.GL_UNSIGNED_INT, stride, (long) first * WORD);
        }
        final int numbers = GlStateManager._glGenBuffers();
        GlStateManager._glBindBuffer(GL15.GL_ARRAY_BUFFER, numbers);
        GL15.glBufferData(GL15.GL_ARRAY_BUFFER, parts, GL15.GL_STATIC_DRAW);
        GL20.glEnableVertexAttribArray(PART);
        GL30.glVertexAttribIPointer(PART, 1, GL11.GL_UNSIGNED_INT, WORD, 0L);
        leave();
        return new Rest(vertexArray, corners, numbers, parts.remaining());
    }

    /** Sends where each bone is, for what is posed next: four texels apiece, the rows of its place and its colour. */
    public void bones(final InstanceData places) {
        this.bones.send(places, 0, places.texels());
    }

    /**
     * Poses {@code rest} by the bones last sent into the buffer {@code into}, which has room for it; whether the
     * graphics card did.
     *
     * @param lit  the light on it, the block's share already the cube's where there is one
     * @param cube the light of the lamps around it on each of its sides, or none
     */
    public boolean pose(final Rest rest, final int into, final int lit, final int over,
                        @Nullable final LightCube cube) {
        GlStateManager._glUseProgram(this.program);
        GL30.glUniform1ui(this.light, lit);
        GL30.glUniform1ui(this.overlay, over);
        GL20.glUniform1i(this.lamps, cube == null ? 0 : 1);
        if (cube != null) {
            for (int side = 0; side < LightCube.SIDES; side++) {
                for (int channel = 0; channel < 3; channel++) {
                    this.around[side * 3 + channel] = cube.share(side, channel);
                }
            }
            GL20.glUniform3fv(this.sides, this.around);
        }
        this.bones.bind(this.program);
        GlStateManager._glBindVertexArray(rest.vertexArray());
        GL11.glEnable(GL30.GL_RASTERIZER_DISCARD);
        GL30.glBindBufferBase(GL30.GL_TRANSFORM_FEEDBACK_BUFFER, 0, into);
        GL30.glBeginTransformFeedback(GL11.GL_POINTS);
        GL11.glDrawArrays(GL11.GL_POINTS, 0, rest.count());
        GL30.glEndTransformFeedback();
        GL30.glBindBufferBase(GL30.GL_TRANSFORM_FEEDBACK_BUFFER, 0, 0);
        GL11.glDisable(GL30.GL_RASTERIZER_DISCARD);
        this.bones.unbind();
        GlStateManager._glUseProgram(0);
        leave();
        if (this.checked) {
            return true;
        }
        // Asked once: the answer makes the game wait for the graphics card.
        this.checked = true;
        final int wrong = GL11.glGetError();
        if (wrong != GL11.GL_NO_ERROR) {
            LOGGER.warn("The graphics card does not pose models (error {}); they are posed by the game", wrong);
            return false;
        }
        return true;
    }

    @Override
    public void close() {
        this.bones.close();
        GlStateManager.glDeleteProgram(this.program);
    }

    /* The word an element of a corner begins at, or none when it has it not, or not at a word's beginning. */
    private static int wordOf(final VertexFormat format, final VertexFormatElement element) {
        final int at = format.contains(element) ? format.getOffset(element) : -1;
        return at < 0 || at % WORD != 0 ? -1 : at / WORD;
    }

    /* The line that tells the shader which word {@code name} is. */
    private static String defined(final String name, final int word) {
        return "\n#define " + name + ' ' + word;
    }

    /* The program that hands on {@code words} words a corner; nought when the graphics card refuses it. */
    private static int made(final String source, final int words) {
        final int shader = GL20.glCreateShader(GL20.GL_VERTEX_SHADER);
        GL20.glShaderSource(shader, source);
        GL20.glCompileShader(shader);
        if (GL20.glGetShaderi(shader, GL20.GL_COMPILE_STATUS) == GL11.GL_FALSE) {
            LOGGER.warn("The graphics card does not take the shader that poses models: {}",
                    GL20.glGetShaderInfoLog(shader));
            GL20.glDeleteShader(shader);
            return 0;
        }
        final int program = GL20.glCreateProgram();
        GL20.glAttachShader(program, shader);
        GL20.glBindAttribLocation(program, PLACE, "Position");
        for (int four = 0; four < MOST_WORDS / IN_ONE; four++) {
            GL20.glBindAttribLocation(program, CORNER + four, "Corner" + four);
        }
        GL20.glBindAttribLocation(program, PART, "Part");
        final List<String> handedOn = new ArrayList<>();
        handedOn.add("Placed");
        for (int word = PLACE_WORDS; word < words; word++) {
            handedOn.add("Word" + word);
        }
        GL30.glTransformFeedbackVaryings(program, handedOn.toArray(String[]::new), GL30.GL_INTERLEAVED_ATTRIBS);
        GL20.glLinkProgram(program);
        GL20.glDeleteShader(shader);
        if (GL20.glGetProgrami(program, GL20.GL_LINK_STATUS) == GL11.GL_FALSE) {
            LOGGER.warn("The graphics card does not link the program that poses models: {}",
                    GL20.glGetProgramInfoLog(program));
            GL20.glDeleteProgram(program);
            return 0;
        }
        return program;
    }

    /* Leaves nothing of its own bound; the game, which remembers what it bound last, binds its own again. */
    private static void leave() {
        GlStateManager._glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);
        GlStateManager._glBindVertexArray(0);
        BufferUploader.invalidate();
    }

    /**
     * Corners at rest on the graphics card.
     *
     * @param vertexArray how the program reads them
     * @param corners     where they are
     * @param parts       where the bone of each is
     * @param count       how many there are
     */
    public record Rest(int vertexArray, int corners, int parts, int count) implements AutoCloseable {

        @Override
        public void close() {
            GlStateManager._glDeleteVertexArrays(this.vertexArray);
            GlStateManager._glDeleteBuffers(this.corners);
            GlStateManager._glDeleteBuffers(this.parts);
        }
    }
}
