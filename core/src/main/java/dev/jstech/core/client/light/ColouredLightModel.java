/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.light;

import com.mojang.logging.LogUtils;
import dev.jstech.core.light.FaceLight;
import dev.jstech.core.light.LightColours;
import dev.jstech.core.light.LightCurve;
import dev.jstech.core.light.LightField;
import dev.jstech.core.light.LightFlood;
import dev.jstech.core.light.LightMath;
import dev.jstech.core.stepaside.StepAside;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

/**
 * A block's model lit by the Core's light: as the world's mesh is built each corner of its faces is given the block
 * light and the colour that draw it as the lamps around light the places it looks into ({@link FaceLight}). Both ride
 * in the corners of the faces, which the game, Sodium, Embeddium and Iris all draw, so it looks the same with them as
 * without. A whole block that is a lamp of a colour has some of that colour on its own faces. Where no light is near,
 * or in a hand, it is drawn as its own model.
 */
final class ColouredLightModel extends BakedModelWrapper<BakedModel> {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ModelProperty<Lit> LIT = new ModelProperty<>();
    /* The block format's ints per corner, where a corner keeps its place, colour and light, and a channel's bits. */
    private static final int CORNERS = 4;
    private static final int STRIDE = 8;
    private static final int X = 0;
    private static final int Y = 1;
    private static final int Z = 2;
    private static final int COLOUR = 3;
    private static final int LIGHT = 6;
    private static final int BLOCK_LIGHT = 0xFFFF;
    private static final int CHANNEL = 0xFF;
    private static final int GREEN_SHIFT = 8;
    private static final int BLUE_SHIFT = 16;
    private static final int ALPHA_SHIFT = 24;
    /* From which level a whole block is a lamp whose own faces take its colour, and how much of it they take. */
    private static final int LAMP = 13;
    private static final double OWN = 0.5;
    private static final double OWN_COLOUR = 0.62;
    private static final double FULL = 255.0;

    ColouredLightModel(final BakedModel base) {
        super(base);
    }

    /** The block's own model, which it draws lit. */
    BakedModel base() {
        return this.originalModel;
    }

    /** Wraps the model of every block drawn as a model that lamps light or that is a whole lamp, as they are baked. */
    static void wrap(final ModelEvent.ModifyBakingResult event) {
        if (StepAside.COLOURED_LIGHT.steps()) {
            return;
        }
        final Map<ModelResourceLocation, BakedModel> models = event.getModels();
        final Set<ModelResourceLocation> done = new HashSet<>();
        for (final Block block : BuiltInRegistries.BLOCK) {
            for (final BlockState state : block.getStateDefinition().getPossibleStates()) {
                if (state.getRenderShape() != RenderShape.MODEL || state.hasDynamicLightEmission()
                        || state.getLightEmission() > 0 && !lamp(state)) {
                    continue;
                }
                final ModelResourceLocation location = BlockModelShaper.stateToModelLocation(state);
                final BakedModel model = models.get(location);
                if (model != null && done.add(location) && !(model instanceof ColouredLightModel)) {
                    models.put(location, new ColouredLightModel(model));
                }
            }
        }
        LOGGER.debug("Coloured light reaches {} block models", done.size());
    }

    @Override
    public ModelData getModelData(final BlockAndTintGetter level, final BlockPos pos, final BlockState state,
                                  final ModelData data) {
        final ModelData own = super.getModelData(level, pos, state, data);
        if (!ColouredLights.colouring()) {
            return own;
        }
        if (state.getLightEmission() > 0) {
            return LightColours.told(state) && lamp(state)
                    ? own.derive().with(LIT, new Lit(null, false, ownColour(LightColours.of(state)))).build() : own;
        }
        final ColouredLights.Near near = ColouredLights.near(SectionPos.asLong(pos));
        if (!near.shaded() && !(near.lit() && reached(near, pos))) {
            return own;
        }
        final boolean smooth = Minecraft.useAmbientOcclusion() && this.originalModel.useAmbientOcclusion();
        return own.derive().with(LIT, new Lit(new FaceLight(ColouredLights.curve(), new Places(level, pos.immutable(),
                near)), smooth, LightMath.WHITE)).build();
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable final BlockState state, @Nullable final Direction side,
                                    final RandomSource random, final ModelData data,
                                    @Nullable final RenderType renderType) {
        final List<BakedQuad> quads = super.getQuads(state, side, random, data, renderType);
        final Lit lit = data.get(LIT);
        if (lit == null || quads.isEmpty()) {
            return quads;
        }
        final List<BakedQuad> out = new ArrayList<>(quads.size());
        for (final BakedQuad quad : quads) {
            out.add(lit.faces() == null ? painted(quad, lit.own()) : lit(quad, lit.faces(), lit.smooth()));
        }
        return out;
    }

    /* Whether a block's state is a whole block that shines as a lamp does. */
    private static boolean lamp(final BlockState state) {
        return state.getLightEmission() >= LAMP && Block.isShapeFullBlock(state.getShape(EmptyBlockGetter.INSTANCE,
                BlockPos.ZERO));
    }

    /* The colour a lamp's own faces are multiplied by: half of it whatever its light, the rest in its hue. */
    private static int ownColour(final int colour) {
        final double most = Math.max(colour >> BLUE_SHIFT & CHANNEL, Math.max(colour >> GREEN_SHIFT & CHANNEL,
                colour & CHANNEL));
        int out = 0;
        for (int shift = BLUE_SHIFT; shift >= 0; shift -= GREEN_SHIFT) {
            final double share = Math.min(1, OWN + OWN_COLOUR * (colour >> shift & CHANNEL) / Math.max(1, most));
            out |= (int) Math.round(share * FULL) << shift;
        }
        return out;
    }

    /* Whether any lamp's light falls on the place or one beside it. */
    private static boolean reached(final ColouredLights.Near near, final BlockPos pos) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (sum(near, pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz) != 0) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static long sum(final ColouredLights.Near near, final int x, final int y, final int z) {
        final LightField.Volume volume = near.volume(x, y, z);
        return volume == null ? 0 : volume.sum(x & LightField.SIDE - 1, y & LightField.SIDE - 1,
                z & LightField.SIDE - 1);
    }

    /* The face with each corner given the light and the colour the lamps light it in. */
    private static BakedQuad lit(final BakedQuad quad, final FaceLight faces, final boolean smooth) {
        final int[] data = quad.getVertices();
        if (data.length < CORNERS * STRIDE || data[LIGHT] == LightTexture.FULL_BRIGHT) {
            // A face that glows of itself, as a pack's glowing texture, gives light rather than takes it.
            return quad;
        }
        final Direction facing = quad.getDirection();
        final boolean blended = smooth && quad.hasAmbientOcclusion();
        final int[] out = data.clone();
        boolean changed = false;
        for (int i = 0; i < CORNERS; i++) {
            final int at = i * STRIDE;
            final long corner = faces.corner(Float.intBitsToFloat(data[at + X]), Float.intBitsToFloat(data[at + Y]),
                    Float.intBitsToFloat(data[at + Z]), facing.getStepX(), facing.getStepY(), facing.getStepZ(),
                    blended);
            if (corner != FaceLight.NONE) {
                out[at + COLOUR] = multiplied(data[at + COLOUR], LightCurve.colour(corner));
                // The game draws a corner at the brighter of its own light and the one its face brings.
                out[at + LIGHT] = data[at + LIGHT] & ~BLOCK_LIGHT | Math.max(data[at + LIGHT] & BLOCK_LIGHT,
                        LightCurve.block(corner));
                changed = true;
            }
        }
        return changed ? with(quad, out) : quad;
    }

    private static BakedQuad painted(final BakedQuad quad, final int colour) {
        final int[] out = quad.getVertices().clone();
        for (int at = COLOUR; at < out.length; at += STRIDE) {
            out[at] = multiplied(out[at], colour);
        }
        return with(quad, out);
    }

    private static BakedQuad with(final BakedQuad quad, final int[] corners) {
        return new BakedQuad(corners, quad.getTintIndex(), quad.getDirection(), quad.getSprite(), quad.isShade(),
                quad.hasAmbientOcclusion());
    }

    /* A corner's colour, kept red, green, blue and alpha from the lowest byte up, multiplied by {@code 0xRRGGBB}. */
    private static int multiplied(final int abgr, final int rgb) {
        final int red = (abgr & CHANNEL) * (rgb >> BLUE_SHIFT & CHANNEL) / CHANNEL;
        final int green = (abgr >> GREEN_SHIFT & CHANNEL) * (rgb >> GREEN_SHIFT & CHANNEL) / CHANNEL;
        final int blue = (abgr >> BLUE_SHIFT & CHANNEL) * (rgb & CHANNEL) / CHANNEL;
        return abgr & CHANNEL << ALPHA_SHIFT | blue << BLUE_SHIFT | green << GREEN_SHIFT | red;
    }

    /* How a block is lit: the light on its faces, or for a lamp none and the colour its own faces are drawn in. */
    private record Lit(@Nullable FaceLight faces, boolean smooth, int own) {
    }

    /* The places around a block, as a building thread reads them. */
    private static final class Places implements FaceLight.IPlaces {

        private final BlockAndTintGetter level;
        private final BlockPos pos;
        private final ColouredLights.Near near;
        private final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();

        private Places(final BlockAndTintGetter level, final BlockPos pos, final ColouredLights.Near near) {
            this.level = level;
            this.pos = pos;
            this.near = near;
        }

        @Override
        public boolean closed(final int dx, final int dy, final int dz) {
            final BlockState state = this.level.getBlockState(this.at.setWithOffset(this.pos, dx, dy, dz));
            return !state.isAir() && state.getLightBlock(this.level, this.at) >= LightFlood.OPAQUE;
        }

        @Override
        public long lamps(final int dx, final int dy, final int dz) {
            return sum(this.near, this.pos.getX() + dx, this.pos.getY() + dy, this.pos.getZ() + dz);
        }

        @Override
        public float known(final int dx, final int dy, final int dz) {
            final int x = this.pos.getX() + dx;
            final int y = this.pos.getY() + dy;
            final int z = this.pos.getZ() + dz;
            final LightField.Volume volume = this.near.volume(x, y, z);
            return volume == null ? 0 : volume.known(x & LightField.SIDE - 1, y & LightField.SIDE - 1,
                    z & LightField.SIDE - 1);
        }

        @Override
        public int block(final int dx, final int dy, final int dz) {
            return this.level.getBrightness(LightLayer.BLOCK, this.at.setWithOffset(this.pos, dx, dy, dz));
        }

        @Override
        public int sky(final int dx, final int dy, final int dz) {
            return this.level.getBrightness(LightLayer.SKY, this.at.setWithOffset(this.pos, dx, dy, dz));
        }

        @Override
        public int glass(final int dx, final int dy, final int dz) {
            return this.near.shaded() ? LightMath.skyThrough(LightMath.WHITE, ColouredLights.skyTint(
                    this.at.setWithOffset(this.pos, dx, dy, dz)), LightMath.BRIGHTEST) : LightMath.WHITE;
        }
    }
}
