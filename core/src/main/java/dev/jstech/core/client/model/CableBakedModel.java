/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.model;

import dev.jstech.core.JsCore;
import dev.jstech.core.cable.BundleShape;
import dev.jstech.core.cable.CableDrawing;
import dev.jstech.core.cable.CableFlowView;
import dev.jstech.core.cable.CablePlugs;
import dev.jstech.core.cable.Wire;
import dev.jstech.core.cable.WireFlow;
import dev.jstech.core.connect.ConnectedFaces;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.pipeline.QuadBakingVertexConsumer;
import org.jetbrains.annotations.Nullable;

/**
 * The Core cable block's model: the parts and plugs its multipart model places, and its wires, made from the boxes
 * {@link BundleShape} lays out. A wire's jacket is laid by where each face lies in the block, so its pattern runs on
 * from block to block; the junction box and the rings are flat colours from the Core's housing texture, a ring taking
 * its dye's colour from the block's tint.
 *
 * <p>The quads of each set of wires are made once, the first time it is drawn, and kept until the models are baked
 * again; they are drawn with the world's mesh, which is built again only when a block changes.
 */
public final class CableBakedModel extends BakedModelWrapper<BakedModel> {

    /** Each set of wires' quads, kept until the models are baked again. */
    private static final Map<CableDrawing, List<BakedQuad>> WIRES = new ConcurrentHashMap<>();
    /** The quads of each set of wires' windows with what flows in them, kept until the models are baked again. */
    private static final Map<CableWindows.Key, List<BakedQuad>> WINDOWS = new ConcurrentHashMap<>();
    private static final ChunkRenderTypeSet CUTOUT = ChunkRenderTypeSet.of(RenderType.cutout());
    private static final ChunkRenderTypeSet CUTOUT_AND_TRANSLUCENT = ChunkRenderTypeSet.of(RenderType.cutout(),
            RenderType.translucent());
    /** The Core's housing texture: the housing, its seam, the screws and the white of a ring, a quarter each. */
    private static final ResourceLocation HOUSING = ResourceLocation.fromNamespaceAndPath(JsCore.MODID,
            "block/cable/housing");
    private static final float PIXEL = 1F / 16F;
    private static final float JACKET_SIZE = 32F;
    /* Where a jacket's cut end starts on its texture, under its long strip. */
    private static final float CUT_END_V = 16F;
    private static final float HOUSING_SIZE = 16F;
    private static final float SWATCH = 8F;
    private static final float SWATCH_INSET = 2F;
    private static final float SWATCH_SPAN = 4F;
    private static final int NO_TINT = -1;
    private static final int WHITE = 0xFF << 24 | 0xFFFFFF;
    private static final int BYTE = 0xFF;
    private static final int X = 0;
    private static final int Y = 1;
    private static final int Z = 2;

    /** @param base the block's multipart model, which draws its parts and plugs */
    public CableBakedModel(final BakedModel base) {
        super(base);
    }

    /** Forgets the quads it made, as the models are baked again. */
    public static void forget() {
        WIRES.clear();
        WINDOWS.clear();
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable final BlockState state, @Nullable final Direction side,
                                    final RandomSource random, final ModelData data,
                                    @Nullable final RenderType renderType) {
        final List<BakedQuad> own = super.getQuads(state, side, random, data, renderType);
        final CableDrawing drawing = data.get(CableDrawing.PROPERTY);
        if (drawing == null || drawing.isEmpty() || side != null) {
            return own;
        }
        if (renderType == RenderType.translucent()) {
            if (!windowed(drawing)) {
                return own;
            }
            final CableFlowView view = data.get(CableFlowView.PROPERTY);
            final List<BakedQuad> out = new ArrayList<>(own);
            out.addAll(WINDOWS.computeIfAbsent(new CableWindows.Key(drawing, view == null ? CableFlowView.NONE
                    : drawn(view)), CableWindows::make));
            return out;
        }
        if (renderType != null && renderType != RenderType.cutout()) {
            return own;
        }
        final List<BakedQuad> out = new ArrayList<>(own);
        out.addAll(WIRES.computeIfAbsent(drawing, CableBakedModel::make));
        return out;
    }

    /* The plugs are chosen here, from the world the block is drawn in, which is a manual's scene in a scene. */
    @Override
    public ModelData getModelData(final BlockAndTintGetter level, final BlockPos pos, final BlockState state,
                                  final ModelData data) {
        return CablePlugs.placed(super.getModelData(level, pos, state, data), level, pos);
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(final BlockState state, final RandomSource random,
                                             final ModelData data) {
        final CableDrawing drawing = data.get(CableDrawing.PROPERTY);
        return ChunkRenderTypeSet.union(super.getRenderTypes(state, random, data),
                drawing != null && windowed(drawing) ? CUTOUT_AND_TRANSLUCENT : CUTOUT);
    }

    /* Whether a wire it draws has windows. */
    private static boolean windowed(final CableDrawing drawing) {
        for (final Wire wire : drawing.wires()) {
            if (wire.type().window().isPresent()) {
                return true;
            }
        }
        return false;
    }

    /*
     * The flows as the windows draw them: what flows and how full, not how fast nor which way, so a flow that only
     * runs faster or slower keeps the quads made for it rather than making and keeping more.
     */
    private static CableFlowView drawn(final CableFlowView view) {
        final List<WireFlow> out = new ArrayList<>(view.flows().size());
        for (final WireFlow flow : view.flows()) {
            out.add(flow.isEmpty() ? WireFlow.EMPTY : new WireFlow(flow.what(), Direction.NORTH, 1L, flow.level()));
        }
        return new CableFlowView(out);
    }

    /* Every box of the wires, the junction box and the rings, each face a quad. */
    private static List<BakedQuad> make(final CableDrawing drawing) {
        final TextureAtlas atlas = Minecraft.getInstance().getModelManager().getAtlas(InventoryMenu.BLOCK_ATLAS);
        final TextureAtlasSprite housing = atlas.getSprite(HOUSING);
        final BundleShape shape = drawing.shape();
        final List<BakedQuad> out = new ArrayList<>();
        for (final BundleShape.Piece piece : shape.pieces()) {
            for (final Direction face : Direction.values()) {
                if (piece.hides(face.get3DDataValue())) {
                    continue;
                }
                if (piece.kind() == BundleShape.Kind.JACKET) {
                    final Wire wire = drawing.wires().get(piece.strand());
                    final int thickness = wire.type().thickness();
                    final boolean fitting = CableWindows.isFitting(piece, thickness);
                    if (fitting && wire.type().fitting().isEmpty() && bend(piece)) {
                        // A wire with no fitting of its own turns in a mitre, each half carrying on its arm's strip.
                        out.addAll(mitred(piece, face, atlas.getSprite(wire.type().jacket()), thickness));
                        continue;
                    }
                }
                out.add(switch (piece.kind()) {
                    case JACKET -> {
                        final Wire wire = drawing.wires().get(piece.strand());
                        // Where a pipe turns or branches, its core is a solid fitting of its own.
                        final ResourceLocation texture = CableWindows.isFitting(piece, wire.type().thickness())
                                ? wire.type().fitting().orElse(wire.type().jacket()) : wire.type().jacket();
                        yield jacket(piece, face, atlas.getSprite(texture), wire.type().thickness());
                    }
                    case RING -> flat(piece.box(), face, housing, 1, 1,
                            drawing.wires().get(piece.strand()).colour().map(dye -> dye.getId()).orElse(NO_TINT));
                    case HOUSING -> flat(piece.box(), face, housing, 0, 0, NO_TINT);
                    case HOUSING_EDGE -> flat(piece.box(), face, housing, 1, 0, NO_TINT);
                    case SCREW -> flat(piece.box(), face, housing, 0, 1, NO_TINT);
                });
            }
        }
        return List.copyOf(out);
    }

    /*
     * A face of a jacket. The texture is laid by where the face lies in the block, as the jacket's texture is drawn:
     * a side with the length along u takes the top left strip, one with the length along v the strip beside it, both
     * at the length's own place in the block; an end takes the cut end, the square under the top left strip.
     */
    static BakedQuad jacket(final BundleShape.Piece piece, final Direction face, final TextureAtlasSprite sprite,
                            final int thickness) {
        return quad(piece.box(), face, sprite, NO_TINT, jacketUv(piece.box(), piece.axis(), face, thickness),
                JACKET_SIZE, WHITE, null);
    }

    /* Where each corner of a face of a jacket running along {@code axis} takes its texture from. */
    private static ICornerUv jacketUv(final BundleShape.Box box, final int axis, final Direction face,
                                      final int thickness) {
        final int normalAxis = index(face.getAxis());
        final int uAxis = uAxis(face);
        return (corner, position) -> {
            if (normalAxis == axis) {
                return new float[] {corner[0] * thickness, CUT_END_V + (1F - corner[1]) * thickness};
            }
            final int across = 3 - axis - normalAxis;
            final float spread = (float) ((position[across] - box.min(across)) / (box.max(across) - box.min(across)))
                    * thickness;
            return uAxis == axis
                    ? new float[] {(float) position[axis], spread}
                    : new float[] {HOUSING_SIZE + spread, (float) position[axis]};
        };
    }

    /* Whether the jacket {@code piece} is the core of a bend: two arms leave it, on two different axes. */
    private static boolean bend(final BundleShape.Piece piece) {
        if (Integer.bitCount(piece.hidden()) != 2) {
            return false;
        }
        final int first = Integer.numberOfTrailingZeros(piece.hidden());
        final int second = Integer.numberOfTrailingZeros(piece.hidden() & ~(1 << first));
        return Direction.from3DDataValue(first).getAxis() != Direction.from3DDataValue(second).getAxis();
    }

    /*
     * A face of a bend's core, joined as a picture frame is (a mitre): the face opposite one arm is a side of the
     * other arm and carries on its strip; a face both arms meet is cut on its diagonal from the outer corner to the
     * inner one, each half carrying on the arm whose edge it lies along. Its own strip turned a quarter at the seam
     * before, and its top showed the wire's cut end.
     */
    private static List<BakedQuad> mitred(final BundleShape.Piece piece, final Direction face,
                                          final TextureAtlasSprite sprite, final int thickness) {
        final int first = Integer.numberOfTrailingZeros(piece.hidden());
        final Direction one = Direction.from3DDataValue(first);
        final Direction two = Direction.from3DDataValue(Integer.numberOfTrailingZeros(piece.hidden() & ~(1 << first)));
        final BundleShape.Box box = piece.box();
        final int oneAxis = index(one.getAxis());
        final int twoAxis = index(two.getAxis());
        if (face.getAxis() == one.getAxis()) {
            return List.of(quad(box, face, sprite, NO_TINT, jacketUv(box, twoAxis, face, thickness), JACKET_SIZE,
                    WHITE, null));
        }
        if (face.getAxis() == two.getAxis()) {
            return List.of(quad(box, face, sprite, NO_TINT, jacketUv(box, oneAxis, face, thickness), JACKET_SIZE,
                    WHITE, null));
        }
        // The half along arm one's edge leaves out the corner beside arm two away from arm one, and the other way.
        return List.of(
                quad(box, face, sprite, NO_TINT, jacketUv(box, oneAxis, face, thickness), JACKET_SIZE, WHITE,
                        at -> !on(at, box, one) && on(at, box, two)),
                quad(box, face, sprite, NO_TINT, jacketUv(box, twoAxis, face, thickness), JACKET_SIZE, WHITE,
                        at -> on(at, box, one) && !on(at, box, two)));
    }

    /* Whether the point {@code at} of the box lies on its face {@code side}. */
    private static boolean on(final double[] at, final BundleShape.Box box, final Direction side) {
        final int axis = index(side.getAxis());
        return at[axis] == (side.getAxisDirection() == Direction.AxisDirection.POSITIVE ? box.max(axis)
                : box.min(axis));
    }

    /* A face of a flat colour: the middle of one of the housing texture's four swatches, by column and row. */
    private static BakedQuad flat(final BundleShape.Box box, final Direction face, final TextureAtlasSprite sprite,
                                  final int column, final int row, final int tint) {
        final float u0 = column * SWATCH + SWATCH_INSET;
        final float v0 = row * SWATCH + SWATCH_INSET;
        return quad(box, face, sprite, tint, (corner, position) -> new float[] {u0 + corner[0] * SWATCH_SPAN,
                v0 + (1F - corner[1]) * SWATCH_SPAN}, HOUSING_SIZE);
    }

    /*
     * The face of the box on {@code face}, its corners counter-clockwise seen from outside, each given its texture
     * place, in pixels of a texture {@code size} across, by {@code uv} from where the corner sits.
     */
    private static BakedQuad quad(final BundleShape.Box box, final Direction face, final TextureAtlasSprite sprite,
                                  final int tint, final ICornerUv uv, final float size) {
        return quad(box, face, sprite, tint, uv, size, WHITE, null);
    }

    /* The same, its corners in {@code colour}, as {@code 0xAARRGGBB}: a fluid in its own colour, see-through. */
    static BakedQuad quad(final BundleShape.Box box, final Direction face, final TextureAtlasSprite sprite,
                          final int tint, final ICornerUv uv, final float size, final int colour) {
        return quad(box, face, sprite, tint, uv, size, colour, null);
    }

    /*
     * The same, but for the corner {@code omit} picks, which takes the place of the corner after it: a triangle, half
     * of the face cut on its diagonal. Every corner where none is omitted.
     */
    private static BakedQuad quad(final BundleShape.Box box, final Direction face, final TextureAtlasSprite sprite,
                                  final int tint, final ICornerUv uv, final float size, final int colour,
                                  @Nullable final Predicate<double[]> omit) {
        final Vec3i normal = face.getNormal();
        final Direction up = ConnectedFaces.up(face);
        final Direction right = ConnectedFaces.right(face);
        final QuadBakingVertexConsumer baker = new QuadBakingVertexConsumer();
        baker.setSprite(sprite);
        baker.setDirection(face);
        baker.setTintIndex(tint);
        baker.setShade(true);
        baker.setHasAmbientOcclusion(true);
        // Top left, bottom left, bottom right, top right: counter-clockwise seen from outside.
        final float[][] corners = {{0F, 1F}, {0F, 0F}, {1F, 0F}, {1F, 1F}};
        final double[][] positions = new double[corners.length][];
        for (int k = 0; k < corners.length; k++) {
            final double[] position = new double[3];
            final int normalAxis = index(face.getAxis());
            position[normalAxis] = face.getAxisDirection() == Direction.AxisDirection.POSITIVE
                    ? box.max(normalAxis) : box.min(normalAxis);
            along(position, box, right, corners[k][0]);
            along(position, box, up, corners[k][1]);
            positions[k] = position;
        }
        for (int k = 0; k < corners.length; k++) {
            // An omitted corner is the next one again, so the four corners draw three: the order stays the same.
            final int from = omit != null && omit.test(positions[k]) ? (k + 1) % corners.length : k;
            final float[] corner = corners[from];
            final double[] position = positions[from];
            final float[] place = uv.at(corner, position);
            baker.addVertex((float) position[0] * PIXEL, (float) position[1] * PIXEL, (float) position[2] * PIXEL)
                    .setColor(colour >> 16 & BYTE, colour >> 8 & BYTE, colour & BYTE, colour >>> 24)
                    .setUv(sprite.getU0() + (sprite.getU1() - sprite.getU0()) * place[0] / size,
                            sprite.getV0() + (sprite.getV1() - sprite.getV0()) * place[1] / size)
                    .setUv2(0, 0)
                    .setNormal(normal.getX(), normal.getY(), normal.getZ());
        }
        return baker.bakeQuad();
    }

    /* Sets the corner's place along {@code way}'s axis: from the box's edge it starts at, a fraction across. */
    private static void along(final double[] position, final BundleShape.Box box, final Direction way,
                              final float fraction) {
        final int axis = index(way.getAxis());
        final double low = box.min(axis);
        final double high = box.max(axis);
        position[axis] = way.getAxisDirection() == Direction.AxisDirection.POSITIVE
                ? low + (high - low) * fraction
                : high - (high - low) * fraction;
    }

    /* The axis a face's texture runs u along, as a jacket's texture is drawn: x on every face but east and west. */
    static int uAxis(final Direction face) {
        return face.getAxis() == Direction.Axis.X ? Z : X;
    }

    /* An axis as the shape numbers it: x 0, y 1, z 2. */
    static int index(final Direction.Axis axis) {
        return switch (axis) {
            case X -> X;
            case Y -> Y;
            case Z -> Z;
        };
    }

    /** Where a corner of a face takes its texture from, in pixels of the texture. */
    @FunctionalInterface
    interface ICornerUv {

        /**
         * @param corner   the corner, right then up, each 0 or 1
         * @param position where it sits in the block, in pixels
         */
        float[] at(float[] corner, double[] position);
    }
}
