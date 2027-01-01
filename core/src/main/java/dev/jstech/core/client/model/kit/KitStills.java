/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.model.kit;

import dev.jstech.core.model.BakedGeometry;
import dev.jstech.core.model.GeometryBaker;
import dev.jstech.core.model.ModelBone;
import dev.jstech.core.model.ModelData;
import dev.jstech.core.model.ModelPose;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * A model drawn as two: what of it stands still, laid out once as a single shape for each look the thing has and shared
 * by every thing that looks the same, and the few bones its animations move, as a model of their own. A cabinet that
 * keeps a bone for every unit each of its rows might hold, and moves only the fans on its roof, is then drawn as the
 * faces it shows, in one place, with three bones moving; as it was, every bone and every face of all of them went
 * through each frame of each cabinet. What stands still is laid out by the renderer's own driver, so it looks as the
 * model drawn whole does.
 *
 * <p>A face that cannot be kept as it is goes with what moves, though its bone stands still: one on a picture that
 * plays, one with a glowing picture over it, one that lights the world around. Glass goes apart, moving or not, since
 * it is drawn after every solid face, and a model with some cannot be drawn with others of its kind at once.
 */
final class KitStills {

    /* Each model's looks, by the number its renderer tells them apart by. */
    private static final Map<KitModel, Long2ObjectMap<Look>> LOOKS = new IdentityHashMap<>();
    /* Each model's other half, what is never laid out once and for all. */
    private static final Map<KitModel, Lively> LIVELY = new IdentityHashMap<>();
    /* The one bone everything that stands still is on. */
    private static final ModelBone STILL = ModelBone.ofEuler("still", null, new Vector3f(), new Vector3f(), List.of(),
            List.of(), List.of(), false);
    /* A look nothing was drawn with for this many frames is let go, looked for once in as many. */
    private static final int KEPT_FRAMES = 1200;

    private static long sweptAt;

    private KitStills() {
    }

    /**
     * What stands still of {@code model} for a thing of the look {@code look}, laid out the first time that look is
     * drawn: every bone shown once {@code dress} has shown and hidden the thing's own, those of {@code moving} and
     * those hanging from them left out, and every face that cannot be kept.
     */
    static KitModel still(final KitModel model, final long look, final Set<String> moving,
                          final Consumer<ModelPose> dress) {
        final Look kept = LOOKS.computeIfAbsent(model, key -> new Long2ObjectOpenHashMap<>())
                .computeIfAbsent(look, key -> new Look(lay(model, moving, dress)));
        kept.drawnAt = KitClock.frame();
        return kept.model;
    }

    /**
     * What of {@code model} does not stand still, told apart the first time it is asked for: the bones {@code moving}
     * names with those hanging from them, and the faces that cannot be kept.
     *
     * @param holds whether something is drawn at its locators, whose bones then come too, faceless when they stand
     *              still
     */
    static Lively lively(final KitModel model, final Function<? super KitModel, Set<String>> moving,
                         final boolean holds) {
        return LIVELY.computeIfAbsent(model, key -> cut(model, Set.copyOf(moving.apply(model)), holds));
    }

    /** Whether the faces of {@code part}, of {@code model}, look the same every frame, so they can be kept as laid. */
    static boolean keeps(final KitModel model, final BakedGeometry.Part part) {
        final KitTextures.Look look = KitTextures.of(model.texture(part.texture()));
        return !part.seeThrough() && look.glowing() == null && look.frames().still()
                && !(part.glow() && model.definition().glowLight() > 0);
    }

    /** The faces of {@code model} that cannot be kept, as a model of all its bones; none when all of them can. */
    static @Nullable KitModel unkept(final KitModel model) {
        final List<List<BakedGeometry.Part>> parts = new ArrayList<>();
        for (int bone = 0; bone < model.data().bones().size(); bone++) {
            parts.add(model.geometry().partsOf(bone).stream().filter(part -> !keeps(model, part)).toList());
        }
        return anyOf(parts) ? made(model, model.data().bones(), parts) : null;
    }

    /** Lets the looks nothing has been drawn with for a while go, now and then. On the render thread. */
    static void sweep() {
        final long now = KitClock.frame();
        if (now - sweptAt < KEPT_FRAMES) {
            return;
        }
        sweptAt = now;
        for (final Long2ObjectMap<Look> looks : LOOKS.values()) {
            looks.values().removeIf(look -> {
                final boolean old = now - look.drawnAt > KEPT_FRAMES;
                if (old) {
                    KitInstancing.forget(look.model);
                }
                return old;
            });
        }
        LOOKS.values().removeIf(Map::isEmpty);
    }

    /** Lets everything go, as the models are read again. On the render thread. */
    static void forget() {
        LOOKS.clear();
        LIVELY.clear();
    }

    private static KitModel lay(final KitModel model, final Set<String> moving, final Consumer<ModelPose> dress) {
        final ModelPose pose = new ModelPose(model.data());
        dress.accept(pose);
        final Matrix4f[] world = new Matrix4f[pose.bones()];
        for (int i = 0; i < world.length; i++) {
            world[i] = new Matrix4f();
        }
        pose.world(world);
        final boolean[] moves = moves(model.data(), pose, moving);
        final Map<Paint, GeometryBaker.Corners> laid = new LinkedHashMap<>();
        final Vector3f at = new Vector3f();
        final Vector3f normal = new Vector3f();
        final Matrix3f turn = new Matrix3f();
        for (int bone = 0; bone < world.length; bone++) {
            if (moves[bone] || pose.hidden(bone)) {
                continue;
            }
            world[bone].normal(turn);
            for (final BakedGeometry.Part part : model.geometry().partsOf(bone)) {
                if (!keeps(model, part)) {
                    continue;
                }
                final GeometryBaker.Corners corners = laid.computeIfAbsent(new Paint(part.texture(), part.glow()),
                        key -> new GeometryBaker.Corners());
                final float[] from = part.vertices();
                for (int i = 0; i < from.length; i += BakedGeometry.STRIDE) {
                    world[bone].transformPosition(at.set(from[i], from[i + 1], from[i + 2]));
                    turn.transform(normal.set(from[i + 5], from[i + 6], from[i + 7])).normalize();
                    corners.add(at.x(), at.y(), at.z(), from[i + 3], from[i + 4], normal.x(), normal.y(), normal.z());
                }
            }
        }
        final List<BakedGeometry.Part> parts = new ArrayList<>(laid.size());
        laid.forEach((paint, corners) -> parts.add(new BakedGeometry.Part(paint.texture(), paint.glow(),
                corners.done(), false)));
        return made(model, List.of(STILL), List.of(parts));
    }

    private static Lively cut(final KitModel model, final Set<String> moving, final boolean holds) {
        final ModelPose pose = new ModelPose(model.data());
        final boolean[] moves = moves(model.data(), pose, moving);
        final boolean[] kept = moves.clone();
        for (int bone = 0; bone < kept.length; bone++) {
            // A place an item is carried on comes too, for the item to be drawn there.
            kept[bone] |= holds && !model.data().bones().get(bone).locators().isEmpty()
                    || KitCarried.isPlace(model.data().bones().get(bone).name())
                    || model.geometry().partsOf(bone).stream().anyMatch(part -> !keeps(model, part));
        }
        // What a bone hangs from comes with it, faceless, so it stands where it stood.
        for (int bone = kept.length - 1; bone >= 0; bone--) {
            if (kept[bone] && pose.parent(bone) >= 0) {
                kept[pose.parent(bone)] = true;
            }
        }
        final List<ModelBone> bones = new ArrayList<>();
        final List<List<BakedGeometry.Part>> solid = new ArrayList<>();
        final List<List<BakedGeometry.Part>> glass = new ArrayList<>();
        for (int bone = 0; bone < kept.length; bone++) {
            if (!kept[bone]) {
                continue;
            }
            bones.add(model.data().bones().get(bone));
            final boolean moved = moves[bone];
            final List<BakedGeometry.Part> parts = model.geometry().partsOf(bone);
            solid.add(parts.stream().filter(part -> !part.seeThrough() && (moved || !keeps(model, part))).toList());
            glass.add(parts.stream().filter(BakedGeometry.Part::seeThrough).toList());
        }
        return new Lively(moving, made(model, bones, solid), anyOf(solid),
                anyOf(glass) ? made(model, bones, glass) : null);
    }

    private static boolean anyOf(final List<List<BakedGeometry.Part>> parts) {
        return parts.stream().anyMatch(of -> !of.isEmpty());
    }

    /* Which bones move: those named, and every one that hangs from them. */
    private static boolean[] moves(final ModelData data, final ModelPose pose, final Set<String> moving) {
        final boolean[] out = new boolean[data.bones().size()];
        for (int bone = 0; bone < out.length; bone++) {
            final int parent = pose.parent(bone);
            out[bone] = moving.contains(data.bones().get(bone).name()) || parent >= 0 && out[parent];
        }
        return out;
    }

    /**
     * The model of those bones and faces, painted with {@code textures}, in all else {@code model}: for faces of
     * another picture drawn where its bones are.
     */
    static KitModel made(final KitModel model, final List<ModelBone> bones, final List<List<BakedGeometry.Part>> parts,
                         final List<ResourceLocation> textures) {
        final ModelData data = model.data();
        return new KitModel(model.id(), model.definition(), new ModelData(data.name(), data.textureWidth(),
                data.textureHeight(), bones, Map.of(), data.textures(), data.animations()),
                new BakedGeometry(parts, List.of()), model.animations(), textures, Map.of(), model.file(),
                model.bounds(), null);
    }

    /* The model of those bones and faces, in all else the model they are of. */
    private static KitModel made(final KitModel model, final List<ModelBone> bones,
                                 final List<List<BakedGeometry.Part>> parts) {
        return made(model, bones, parts, model.textures());
    }

    /**
     * What of a model does not stand still, its solid faces and its glass models of the same bones, so one pose
     * serves both.
     *
     * @param moving the names of the bones that move
     * @param solid  the moving bones, with the faces of still ones that cannot be kept
     * @param shows  whether {@code solid} has a face at all
     * @param glass  the glass of every bone, or none for a model without any
     */
    record Lively(Set<String> moving, KitModel solid, boolean shows, @Nullable KitModel glass) {
    }

    /* How faces are painted, which keeps them together: their picture and their glow. */
    private record Paint(int texture, boolean glow) {
    }

    /* One look of a model, and the last frame a thing was drawn with it. */
    private static final class Look {

        private final KitModel model;
        private long drawnAt;

        private Look(final KitModel model) {
            this.model = model;
        }
    }
}
