/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.light;

import dev.jstech.core.light.LightCube;
import dev.jstech.core.light.LightCurve;
import dev.jstech.core.light.LightField;
import dev.jstech.core.light.LightFlood;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * The Core's light on the things the world draws by themselves, its machines: each side of a thing takes the light of
 * the places before it, as the faces of the blocks around do ({@link LightCube}). Worked out where a thing stands and
 * kept until it moves or the light changes, so a hall of machines costs a look-up each.
 */
public final class LightCubes {

    private static final Map<Stand, Kept> KEPT = new HashMap<>();
    /* More things than a view holds: past it all are let go, those still seen worked out again. */
    private static final int MOST_KEPT = 8192;
    /* How far before a side its light is read, and the most places read along each way of it. */
    private static final double BEFORE = 0.05;
    private static final int MOST_ALONG = 4;
    private static final Vector3f CORNER = new Vector3f();
    private static final int CORNERS = 8;

    private LightCubes() {
    }

    /**
     * The light on a model that fills {@code box}, in blocks, where {@code pose} stands it from the camera; none where
     * no lamp the Core knows of lights it, or the Core's light is off, so it is drawn in {@code light} alone. On the
     * render thread.
     */
    @Nullable
    public static LightCube on(final Matrix4f pose, final AABB box, final int light) {
        final ClientLevel level = Minecraft.getInstance().level;
        if (!ColouredLights.colouring() || level == null || ColouredLights.field().dark()) {
            return null;
        }
        final Stand stand = stand(pose, box, light);
        final Kept kept = KEPT.get(stand);
        final int version = ColouredLights.version();
        if (kept != null && kept.version() == version) {
            return kept.cube();
        }
        if (KEPT.size() >= MOST_KEPT) {
            KEPT.clear();
        }
        final LightCube cube = worked(level, stand);
        KEPT.put(stand, new Kept(version, cube));
        return cube;
    }

    /* The places a model reaches and those before each of its sides, whichever way it is turned. */
    private static Stand stand(final Matrix4f pose, final AABB box, final int light) {
        final Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        double minX = Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double minZ = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE;
        double maxY = -Double.MAX_VALUE;
        double maxZ = -Double.MAX_VALUE;
        for (int corner = 0; corner < CORNERS; corner++) {
            pose.transformPosition((float) ((corner & 1) == 0 ? box.minX : box.maxX),
                    (float) ((corner & 2) == 0 ? box.minY : box.maxY),
                    (float) ((corner & 4) == 0 ? box.minZ : box.maxZ), CORNER);
            minX = Math.min(minX, CORNER.x());
            minY = Math.min(minY, CORNER.y());
            minZ = Math.min(minZ, CORNER.z());
            maxX = Math.max(maxX, CORNER.x());
            maxY = Math.max(maxY, CORNER.y());
            maxZ = Math.max(maxZ, CORNER.z());
        }
        return new Stand(Mth.floor(minX + camera.x - BEFORE), Mth.floor(minY + camera.y - BEFORE),
                Mth.floor(minZ + camera.z - BEFORE), Mth.floor(maxX + camera.x + BEFORE),
                Mth.floor(maxY + camera.y + BEFORE), Mth.floor(maxZ + camera.z + BEFORE), light);
    }

    @Nullable
    private static LightCube worked(final ClientLevel level, final Stand stand) {
        final double[][] lamps = new double[LightCube.SIDES][LightCurve.CHANNELS];
        final double[] block = new double[LightCube.SIDES];
        final double[] known = new double[LightCube.SIDES];
        boolean lit = false;
        for (final Direction side : Direction.values()) {
            final int at = LightCube.side(side.getStepX(), side.getStepY(), side.getStepZ());
            lit |= before(level, stand, side, lamps[at], block, known, at);
        }
        return lit ? LightCube.of(ColouredLights.curve(), lamps, block, known, LightTexture.sky(stand.light())) : null;
    }

    /* The light of the open places before a side, on the average; whether any lamp's falls there. */
    private static boolean before(final ClientLevel level, final Stand stand, final Direction side,
                                  final double[] lamps, final double[] block, final double[] known, final int into) {
        final LightField field = ColouredLights.field();
        final LightCurve curve = ColouredLights.curve();
        final boolean forth = side.getAxisDirection() == Direction.AxisDirection.POSITIVE;
        final int[] from = {inner(stand.minX(), stand.maxX()), inner(stand.minY(), stand.maxY()),
                inner(stand.minZ(), stand.maxZ())};
        final int[] to = {outer(stand.minX(), stand.maxX()), outer(stand.minY(), stand.maxY()),
                outer(stand.minZ(), stand.maxZ())};
        switch (side.getAxis()) {
            case X -> from[0] = forth ? stand.maxX() : stand.minX();
            case Y -> from[1] = forth ? stand.maxY() : stand.minY();
            default -> from[2] = forth ? stand.maxZ() : stand.minZ();
        }
        final int along = side.getAxis().choose(0, 1, 2);
        to[along] = from[along];
        final float[] read = new float[LightCurve.CHANNELS];
        final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        int open = 0;
        boolean lit = false;
        for (int x = from[0]; x <= to[0]; x += step(from[0], to[0])) {
            for (int y = from[1]; y <= to[1]; y += step(from[1], to[1])) {
                for (int z = from[2]; z <= to[2]; z += step(from[2], to[2])) {
                    final BlockState state = level.getBlockState(at.set(x, y, z));
                    if (!state.isAir() && state.getLightBlock(level, at) >= LightFlood.OPAQUE) {
                        continue;
                    }
                    open++;
                    final long sum = field.sum(x, y, z);
                    lit |= sum != 0;
                    curve.lamps(sum, read, 0);
                    for (int channel = 0; channel < LightCurve.CHANNELS; channel++) {
                        lamps[channel] += read[channel];
                    }
                    block[into] += level.getBrightness(LightLayer.BLOCK, at);
                    known[into] += field.known(x, y, z);
                }
            }
        }
        if (open > 0) {
            for (int channel = 0; channel < LightCurve.CHANNELS; channel++) {
                lamps[channel] /= open;
            }
            block[into] /= open;
            known[into] /= open;
        }
        return lit;
    }

    /* The first place along a way that is the thing's own rather than one before it: all of it, for a thin one. */
    private static int inner(final int low, final int high) {
        return high - low >= 2 ? low + 1 : low;
    }

    private static int outer(final int low, final int high) {
        return high - low >= 2 ? high - 1 : high;
    }

    private static int step(final int from, final int to) {
        return Math.max(1, (to - from + MOST_ALONG) / MOST_ALONG);
    }

    /*
     * Where a thing stands: the place before each of its sides, its own where it does not reach the end of its block,
     * and the game's light on it.
     */
    private record Stand(int minX, int minY, int minZ, int maxX, int maxY, int maxZ, int light) {
    }

    /* What was worked out for a thing, and the light it was worked out from. */
    private record Kept(int version, @Nullable LightCube cube) {
    }
}
