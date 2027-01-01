/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.model.kit;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.mojang.logging.LogUtils;
import dev.jstech.core.light.LightCube;
import dev.jstech.core.model.BakedGeometry;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

/**
 * Hands a buffer a model's corners many at once. The game takes a corner in six calls, each finding its place in the
 * buffer again, and under a shader pack works out more for every one of them; a factory of machines at work, whose
 * parts move and so are handed over anew each frame, spent most of the frame there. Sodium, which Iris cannot run
 * without, takes a block of corners already laid out in memory, and Iris fills in what its pack needs for a whole face
 * at a time. It is asked by name, so it is not needed to run; without it corners go one by one.
 */
final class BulkCorners {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String WRITER_NAME = "net.caffeinemc.mods.sodium.api.vertex.buffer.VertexBufferWriter";
    /* How many corners are laid out before they are handed over: whole faces, whose four corners go together. */
    private static final int ROOM = 1024;
    private static final VertexFormat FORMAT = DefaultVertexFormat.NEW_ENTITY;
    private static final int SIZE = FORMAT.getVertexSize();
    private static final int PLACE = FORMAT.getOffset(VertexFormatElement.POSITION);
    private static final int COLOUR = FORMAT.getOffset(VertexFormatElement.COLOR);
    private static final int PICTURE = FORMAT.getOffset(VertexFormatElement.UV0);
    private static final int OVERLAY = FORMAT.getOffset(VertexFormatElement.UV1);
    private static final int LIGHT = FORMAT.getOffset(VertexFormatElement.UV2);
    private static final int NORMAL = FORMAT.getOffset(VertexFormatElement.NORMAL);
    private static final float NORMAL_MOST = 127.0F;
    private static final int BYTE = 0xFF;
    @Nullable
    private static final MethodHandle WRITER_OF = handle(true);
    @Nullable
    private static final MethodHandle PUSH = handle(false);
    private static final Vector3f LOOKS_TO = new Vector3f();

    /* The memory corners are laid out in, asked for once and kept, on the render thread only. */
    private static long block;
    /* Set once the writer refuses, so it is not asked again for every face. */
    private static boolean refused;

    private BulkCorners() {
    }

    /** Whether corners may be handed over many at once at all in this game. */
    static boolean here() {
        return WRITER_OF != null && PUSH != null && !refused;
    }

    /**
     * Hands {@code consumer} the first {@code count} numbers of {@code vertices}, their corners placed by
     * {@code pose}, as one by one they would be; whether it took them.
     *
     * @param light  the light on them, the block's share already the cube's where there is one
     * @param vScale how much of the picture's height one frame of it takes, and {@code vOffset} where the frame starts
     */
    static boolean hand(final VertexConsumer consumer, final PoseStack.Pose pose, final float[] vertices,
                        final int count, final int light, @Nullable final LightCube cube, final int overlay,
                        final float vScale, final float vOffset, final int colour) {
        if (!here()) {
            return false;
        }
        try {
            final Object writer = WRITER_OF.invokeExact(consumer);
            if (writer == null) {
                return false;
            }
            if (block == 0) {
                block = MemoryUtil.nmemAllocChecked((long) ROOM * SIZE);
            }
            for (int from = 0; from < count; from += ROOM * BakedGeometry.STRIDE) {
                final int corners = Math.min(ROOM, (count - from) / BakedGeometry.STRIDE);
                lay(pose, vertices, from, corners, light, cube, overlay, vScale, vOffset, colour);
                try (MemoryStack stack = MemoryStack.stackPush()) {
                    PUSH.invokeExact(writer, stack, block, corners, FORMAT);
                }
            }
            return true;
        } catch (final Throwable failed) {
            refused = true;
            LOGGER.warn("The renderer would not take corners many at once; they are handed over one by one", failed);
            return false;
        }
    }

    private static void lay(final PoseStack.Pose pose, final float[] vertices, final int from, final int corners,
                            final int light, @Nullable final LightCube cube, final int overlay, final float vScale,
                            final float vOffset, final int colour) {
        final Matrix4f place = pose.pose();
        final float m00 = place.m00();
        final float m01 = place.m01();
        final float m02 = place.m02();
        final float m10 = place.m10();
        final float m11 = place.m11();
        final float m12 = place.m12();
        final float m20 = place.m20();
        final float m21 = place.m21();
        final float m22 = place.m22();
        final float m30 = place.m30();
        final float m31 = place.m31();
        final float m32 = place.m32();
        // The corners of a face look the same way, and so do its neighbours': worked out again only as it changes.
        float nx = Float.NaN;
        float ny = Float.NaN;
        float nz = Float.NaN;
        int normal = 0;
        int painted = FastColor.ABGR32.fromArgb32(colour);
        long to = block;
        for (int corner = 0, at = from; corner < corners; corner++, at += BakedGeometry.STRIDE, to += SIZE) {
            final float x = vertices[at];
            final float y = vertices[at + 1];
            final float z = vertices[at + 2];
            if (vertices[at + 5] != nx || vertices[at + 6] != ny || vertices[at + 7] != nz) {
                nx = vertices[at + 5];
                ny = vertices[at + 6];
                nz = vertices[at + 7];
                pose.transformNormal(nx, ny, nz, LOOKS_TO);
                normal = packed(LOOKS_TO.x()) | packed(LOOKS_TO.y()) << 8 | packed(LOOKS_TO.z()) << 16;
                if (cube != null) {
                    painted = FastColor.ABGR32.fromArgb32(cube.tinted(colour, LOOKS_TO.x(), LOOKS_TO.y(),
                            LOOKS_TO.z()));
                }
            }
            MemoryUtil.memPutFloat(to + PLACE, m00 * x + m10 * y + m20 * z + m30);
            MemoryUtil.memPutFloat(to + PLACE + 4, m01 * x + m11 * y + m21 * z + m31);
            MemoryUtil.memPutFloat(to + PLACE + 8, m02 * x + m12 * y + m22 * z + m32);
            MemoryUtil.memPutInt(to + COLOUR, painted);
            MemoryUtil.memPutFloat(to + PICTURE, vertices[at + 3]);
            MemoryUtil.memPutFloat(to + PICTURE + 4, vertices[at + 4] * vScale + vOffset);
            MemoryUtil.memPutInt(to + OVERLAY, overlay);
            MemoryUtil.memPutInt(to + LIGHT, light);
            MemoryUtil.memPutInt(to + NORMAL, normal);
        }
    }

    /* One number of the way a face looks, as the game keeps it in a byte. */
    private static int packed(final float value) {
        return (int) (Mth.clamp(value, -1.0F, 1.0F) * NORMAL_MOST) & BYTE;
    }

    /* The writer's way to be had from a buffer, or its way to take a block of corners; none without it. */
    private static @Nullable MethodHandle handle(final boolean had) {
        if (!ModList.get().isLoaded("sodium")) {
            return null;
        }
        try {
            final Class<?> writer = Class.forName(WRITER_NAME);
            final MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            if (had) {
                return lookup.findStatic(writer, "tryOf", MethodType.methodType(writer, VertexConsumer.class))
                        .asType(MethodType.methodType(Object.class, VertexConsumer.class));
            }
            return lookup.findVirtual(writer, "push", MethodType.methodType(void.class, MemoryStack.class, long.class,
                    int.class, VertexFormat.class)).asType(MethodType.methodType(void.class, Object.class,
                            MemoryStack.class, long.class, int.class, VertexFormat.class));
        } catch (final ReflectiveOperationException missing) {
            LOGGER.info("Sodium takes no corners many at once by the name known; they are handed over one by one");
            return null;
        }
    }
}
