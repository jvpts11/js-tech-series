/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.light;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.jstech.core.client.moving.ClientMovingStructures;
import dev.jstech.core.light.LampBlockEntity;
import dev.jstech.core.light.LightFall;
import dev.jstech.core.light.LightMath;
import dev.jstech.core.light.LightingSettings;
import dev.jstech.core.stepaside.StepAside;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * The glow of bright things, drawn without a shader: about each lamp, each block that gives light and each glowing part
 * of a model that casts it, a tight bright glow and a wide faint one, in its colour, as strong as it shines and as big
 * as it is. What stands before the lamp hides the glow, softly at its edge: the glow is laid a little way before the
 * lamp, in a few sheets, each hidden by what is nearer than it, so the floor a lamp stands on does not cut it and a
 * post before it does. It fades too as the lamp itself is hidden, by as much of it as the blocks between hide. The
 * nearest few are drawn; as strong as the player's setting.
 */
final class Halos {

    /* How much of each glow is seen, by where it stands, kept from frame to frame so it fades rather than jumps. */
    private static final Long2ObjectOpenHashMap<Seen> SEEN = new Long2ObjectOpenHashMap<>();
    /* The most glows a frame draws, the nearest. */
    private static final int MOST = 192;
    /*
     * The tight glow and the wide one: how far each goes, in blocks, and how much more for each block the lamp is big;
     * how strong it is and how quickly it falls. A lamp of a pixel or two glows no farther than so many of its sizes.
     */
    private static final double[] TIGHT = {0.5, 0.55, 0.62, 2.0};
    private static final double[] WIDE = {1.0, 1.9, 0.15, 1.8};
    private static final double TIGHT_SIZES = 3;
    private static final double WIDE_SIZES = 8;
    /* The least a channel glows in, so a pure colour's glow is light and not paint. */
    private static final double PALEST = 0.25;
    /*
     * How far before the lamp the glow's sheets lie, in blocks, never past half the way to the eye: the tight glow in
     * three, for what hides it to hide it softly, or one for a lamp far off; the wide one, too faint for its edge to
     * be seen, in one.
     */
    private static final double[] SHEETS = {0.77, 0.56, 0.36};
    private static final double[] SHEET = {0.56};
    private static final double MOST_BEFORE = 0.5;
    private static final double FAR = 24;
    /* The rings a glow is drawn in, from its middle to its rim, and the parts of each. */
    private static final int RINGS = 6;
    private static final int SEGMENTS = 16;
    private static final double[] SIN = new double[SEGMENTS + 1];
    private static final double[] COS = new double[SEGMENTS + 1];
    /*
     * Where a light is looked at from the eye, how much of it is seen: its middle and four points about it as far as a
     * small lamp reaches, across the view. How many glows are looked at again a frame at most, the rest kept as they
     * were seen; how long, in seconds, a glow takes to fade most of the way to what is seen now; and below what share
     * of it seen it is not drawn.
     */
    private static final double[][] LOOKED_AT = {{0, 0}, {0.3, 0}, {-0.3, 0}, {0, 0.3}, {0, -0.3}};
    private static final int LOOKS_A_FRAME = 32;
    private static final double FADE_SECONDS = 0.08;
    private static final double UNSEEN = 0.01;
    /* A shape thinner than this, in blocks, is flat: glow lichen, a layer, a pane. */
    private static final double FLAT = 0.1;
    private static final double NANOS_PER_SECOND = 1.0e9;
    /* The colour of the glow of light that has none: a lamp's warm white. */
    private static final int WARM_WHITE = 0xFFF2DC;
    private static final int CHANNEL = 255;
    private static final int RED_SHIFT = 16;
    private static final int GREEN_SHIFT = 8;

    static {
        for (int step = 0; step <= SEGMENTS; step++) {
            SIN[step] = Math.sin(2 * Math.PI * step / SEGMENTS);
            COS[step] = Math.cos(2 * Math.PI * step / SEGMENTS);
        }
    }

    private static long frame;
    private static long lastNanos;

    private Halos() {
    }

    /** Draws the glows of the frame into {@code buffers}, the pose stack standing at the camera. */
    static void draw(final ClientLevel level, final Camera camera, final PoseStack poses,
                     final MultiBufferSource buffers) {
        final double bloom = LightingSettings.bloom();
        // The glow of bright things goes with coloured light to Shimmer, which draws its own bloom.
        if (bloom <= 0 || StepAside.COLOURED_LIGHT.steps()) {
            SEEN.clear();
            return;
        }
        final Vec3 eye = camera.getPosition();
        final List<Glow> glows = glows(level, eye);
        final Vector3f left = camera.getLeftVector();
        final Vector3f up = camera.getUpVector();
        final Matrix4f pose = poses.last().pose();
        final long now = System.nanoTime();
        final double fade = lastNanos == 0 ? 1 : Math.min(1, (now - lastNanos) / NANOS_PER_SECOND / FADE_SECONDS);
        lastNanos = now;
        frame++;
        final int drawn = Math.min(MOST, glows.size());
        // Each glow is looked at again once in as many frames as it takes to look at them all, a few a frame.
        final int every = Math.max(1, (drawn + LOOKS_A_FRAME - 1) / LOOKS_A_FRAME);
        for (int i = 0; i < drawn; i++) {
            final Glow glow = glows.get(i);
            final Seen seen = seen(level, eye, glow, left, up, every, fade);
            if (seen.share >= UNSEEN) {
                glow(buffers, pose, glow, glow.at().subtract(eye), left, up, glow.strength() * bloom * seen.share,
                        seen.veiled);
            }
        }
        SEEN.values().removeIf(each -> each.frame != frame);
    }

    /* What glows within reach, the nearest first. */
    private static List<Glow> glows(final ClientLevel level, final Vec3 eye) {
        final double reach = LightingSettings.reach();
        // A glowing block aboard a moving structure is out in the yard; it glows where the structure draws it.
        final float partialTick = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
        final List<Glow> glows = new ArrayList<>();
        for (final LightSource source : ColouredLights.glowing()) {
            addBlock(glows, level, source, partialTick);
        }
        for (final LampBlockEntity lamp : LampBlockEntity.seen()) {
            if (lamp.getLevel() == level && lamp.lit() && lamp.shining() > 0) {
                glows.add(new Glow(ClientMovingStructures.drawnInWorld(Vec3.atCenterOf(lamp.getBlockPos()),
                        partialTick), strength(lamp.shining(), LightFall.strength(lamp.shining())),
                        lamp.kind().colour(), 1));
            }
        }
        for (final KitGlows.Glowing part : KitGlows.last()) {
            if (part.level() == level && part.light() > 0) {
                glows.add(new Glow(ClientMovingStructures.drawnInWorld(part.at(), partialTick),
                        strength(part.light(), LightFall.strength(part.light())), part.colour(), part.size()));
            }
        }
        // A structure set down glows where it landed until the land is drawn with its blocks, and glows itself.
        for (final IDynamicLightSource.Light lamp : ClientMovingStructures.landedLamps()) {
            glows.add(new Glow(lamp.at(), strength(lamp.level(), LightFall.strength(lamp.level())), lamp.colour(),
                    1));
        }
        glows.removeIf(glow -> glow.at().distanceToSqr(eye) > reach * reach);
        glows.sort(Comparator.comparingDouble(glow -> glow.at().distanceToSqr(eye)));
        return glows;
    }

    /*
     * The glow of a block, as its drawing is: a whole block glows about its middle, and so do fire and liquids, whose
     * shapes are not what is drawn; a smaller one, a lantern or a torch, about the middle of its shape and as big as
     * its shape; a flat one, glow lichen or a layer, glows in its own drawing alone, with none about it; and a light
     * not drawn at all glows nowhere.
     */
    private static void addBlock(final List<Glow> into, final ClientLevel level, final LightSource source,
                                 final float partialTick) {
        final BlockPos pos = new BlockPos(source.x(), source.y(), source.z());
        final BlockState state = level.getBlockState(pos);
        if (state.getRenderShape() == RenderShape.INVISIBLE && !(state.getBlock() instanceof LiquidBlock)) {
            return;
        }
        final double strength = strength(source.level(), source.strength());
        final VoxelShape shape = state.getBlock() instanceof BaseFireBlock || state.getBlock() instanceof LiquidBlock
                ? Shapes.block() : state.getShape(level, pos);
        if (shape.isEmpty() || Block.isShapeFullBlock(shape)) {
            into.add(new Glow(ClientMovingStructures.drawnInWorld(Vec3.atCenterOf(pos), partialTick), strength,
                    source.colour(), source.glow()));
            return;
        }
        final AABB box = shape.bounds();
        if (Math.min(box.getXsize(), Math.min(box.getYsize(), box.getZsize())) < FLAT) {
            return;
        }
        final Vec3 middle = Vec3.atLowerCornerOf(pos).add(box.getCenter());
        into.add(new Glow(ClientMovingStructures.drawnInWorld(middle, partialTick), strength, source.colour(),
                source.glow() * Math.max(box.getXsize(), Math.max(box.getYsize(), box.getZsize()))));
    }

    /* How strong the glow of a light of {@code level} is, one of {@code strength} beside itself. */
    private static double strength(final int level, final double strength) {
        return (double) level / LightMath.BRIGHTEST * strength;
    }

    /* How much of a glow is seen now, looked at again at its turn and faded to what is seen. */
    private static Seen seen(final ClientLevel level, final Vec3 eye, final Glow glow, final Vector3f left,
                             final Vector3f up, final int every, final double fade) {
        final BlockPos own = BlockPos.containing(glow.at());
        final long key = own.asLong();
        Seen seen = SEEN.get(key);
        if (seen == null) {
            seen = new Seen();
            look(level, eye, glow.at(), own, left, up, seen);
            seen.share = seen.target;
            SEEN.put(key, seen);
        } else if (Math.floorMod(frame + key, every) == 0) {
            look(level, eye, glow.at(), own, left, up, seen);
        }
        seen.share += (seen.target - seen.share) * fade;
        seen.frame = frame;
        return seen;
    }

    /*
     * How much of the light at {@code at}, in the block {@code own}, the eye at {@code eye} sees: the share of the
     * points about it no block between hides; and whether it is seen through what is drawn see-through.
     */
    private static void look(final ClientLevel level, final Vec3 eye, final Vec3 at, final BlockPos own,
                             final Vector3f left, final Vector3f up, final Seen into) {
        int seen = 0;
        into.veiled = false;
        for (final double[] point : LOOKED_AT) {
            final Vec3 looked = at.add(left.x() * point[0] + up.x() * point[1], left.y() * point[0] + up.y() * point[1],
                    left.z() * point[0] + up.z() * point[1]);
            if (clear(level, eye, looked, own, into)) {
                seen++;
            }
        }
        into.target = (double) seen / LOOKED_AT.length;
    }

    /*
     * Whether nothing hides {@code to} from {@code from}: no block between whose shape hides what is behind it, as a
     * wall does, nor one a block entity draws; glass, leaves and what draws nothing hide nothing, and the light's own
     * block {@code own} neither. What is drawn see-through on the way is told {@code into}.
     */
    private static boolean clear(final ClientLevel level, final Vec3 from, final Vec3 to, final BlockPos own,
                                 final Seen into) {
        return BlockGetter.traverseBlocks(from, to, level, (reads, at) -> {
            if (at.equals(own)) {
                return null;
            }
            final BlockState state = reads.getBlockState(at);
            if (state.isAir()) {
                return null;
            }
            final VoxelShape shape;
            if (state.hasBlockEntity()) {
                /*
                 * What a block entity draws is as solid to the eye as its block's shape: a machine, a rack or a
                 * chest says it hides no neighbour's face, since its model is not a block's, and so hid no light
                 * either, and a halo showed through it.
                 */
                shape = state.getShape(reads, at);
            } else if (!state.canOcclude() || state.getRenderShape() == RenderShape.INVISIBLE) {
                into.veiled |= veils(state);
                return null;
            } else {
                shape = state.getOcclusionShape(reads, at);
            }
            return !shape.isEmpty() && shape.clip(from, to, at) != null ? Boolean.FALSE : null;
        }, reads -> Boolean.TRUE);
    }

    /* Whether the game draws a block see-through, as stained glass and water, and as if nothing were behind it. */
    private static boolean veils(final BlockState state) {
        return ItemBlockRenderTypes.getRenderLayers(state).contains(RenderType.translucent())
                || !state.getFluidState().isEmpty()
                && ItemBlockRenderTypes.getRenderLayer(state.getFluidState()) == RenderType.translucent();
    }

    /* A glow {@code away} from the camera, in as many sheets as the way it is seen needs. */
    private static void glow(final MultiBufferSource buffers, final Matrix4f pose, final Glow glow, final Vec3 away,
                             final Vector3f left, final Vector3f up, final double strength, final boolean veiled) {
        final double far = away.length();
        final VertexConsumer consumer = buffers.getBuffer(veiled ? LightRenderTypes.VEILED : LightRenderTypes.HALO);
        final double tight = Math.min(TIGHT[0] + TIGHT[1] * glow.size(), TIGHT_SIZES * glow.size());
        final double wide = Math.min(WIDE[0] + WIDE[1] * glow.size(), WIDE_SIZES * glow.size());
        final double[] sheets = veiled || far > FAR ? SHEET : SHEETS;
        for (final double before : sheets) {
            sheet(consumer, pose, glow.colour(), away, before, left, up, tight, TIGHT, strength / sheets.length);
        }
        for (final double before : SHEET) {
            sheet(consumer, pose, glow.colour(), away, before, left, up, wide, WIDE, strength);
        }
    }

    /*
     * A disc facing the eye, {@code before} the lamp that is {@code away}, in rings from its middle to its rim at
     * {@code reach}, each as strong as the glow is there. Nearer the eye a sheet is as much smaller, so all of them lie
     * on one another in the picture.
     */
    private static void sheet(final VertexConsumer consumer, final Matrix4f pose, final int hue, final Vec3 away,
                              final double before, final Vector3f left, final Vector3f up, final double reach,
                              final double[] glow, final double strength) {
        final double scale = 1 - Math.min(before / Math.max(away.length(), before), MOST_BEFORE);
        final Vec3 at = away.scale(scale);
        final int colour = hue == LightMath.WHITE ? WARM_WHITE : hue;
        final double red = channel(colour, RED_SHIFT);
        final double green = channel(colour, GREEN_SHIFT);
        final double blue = channel(colour, 0);
        for (int ring = 0; ring < RINGS; ring++) {
            final double inner = reach * ring / RINGS;
            final double outer = reach * (ring + 1) / RINGS;
            final double within = Math.min(1, strength * falls(inner, reach, glow));
            final double without = Math.min(1, strength * falls(outer, reach, glow));
            for (int step = 0; step < SEGMENTS; step++) {
                corner(consumer, pose, at, left, up, inner * scale, step, red * within, green * within,
                        blue * within);
                corner(consumer, pose, at, left, up, outer * scale, step, red * without, green * without,
                        blue * without);
                corner(consumer, pose, at, left, up, outer * scale, step + 1, red * without, green * without,
                        blue * without);
                corner(consumer, pose, at, left, up, inner * scale, step + 1, red * within, green * within,
                        blue * within);
            }
        }
    }

    /* How strong one of the two glows is so many blocks from the lamp's middle, its rim at {@code rim}. */
    private static double falls(final double from, final double rim, final double[] glow) {
        return from >= rim ? 0 : glow[2] * Math.pow(1 - from / rim, glow[3]);
    }

    /* A channel of a glow's colour: its hue's share, and a little of every one. */
    private static double channel(final int colour, final int shift) {
        final double most = Math.max(1, Math.max(colour >> RED_SHIFT & CHANNEL, Math.max(
                colour >> GREEN_SHIFT & CHANNEL, colour & CHANNEL)));
        return PALEST + (1 - PALEST) * (colour >> shift & CHANNEL) / most;
    }

    private static void corner(final VertexConsumer consumer, final Matrix4f pose, final Vec3 at, final Vector3f left,
                               final Vector3f up, final double radius, final int step, final double red,
                               final double green, final double blue) {
        final float across = (float) (COS[step] * radius);
        final float upward = (float) (SIN[step] * radius);
        consumer.addVertex(pose, (float) at.x + left.x() * across + up.x() * upward,
                (float) at.y + left.y() * across + up.y() * upward,
                (float) at.z + left.z() * across + up.z() * upward).setColor((int) Math.round(red * CHANNEL),
                (int) Math.round(green * CHANNEL), (int) Math.round(blue * CHANNEL), CHANNEL);
    }

    /* A thing that glows: where, how strong, in what colour, and how big it is, 1 for a whole block. */
    private record Glow(Vec3 at, double strength, int colour, double size) {
    }

    /* How much of a glow is seen now, how much was last looked at, through what, and the frame it was last drawn in. */
    private static final class Seen {

        private double share;
        private double target;
        private boolean veiled;
        private long frame;
    }
}
