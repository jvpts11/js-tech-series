/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.model.kit;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import dev.jstech.core.client.instancing.CornerPoser;
import dev.jstech.core.client.instancing.InstanceData;
import dev.jstech.core.client.light.LightCubes;
import dev.jstech.core.light.LightCube;
import dev.jstech.core.model.BakedGeometry;
import dev.jstech.core.model.ModelPose;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.system.MemoryUtil;

/**
 * The models of block entities, drawn under a shader pack. Each thing's faces are kept on the graphics card and posed
 * there ({@link CornerPoser}) once a frame, when its bones have moved since, then drawn from there with the pack's own
 * program as often as the pack draws the world, for its shadows and for what is seen. What the game hands over for a
 * frame is where the bones are, and nothing for a thing at rest; as it was, every corner of every one of them was
 * worked out and sent each time.
 */
final class KitPosed {

    private static final Map<KitModel, Template> TEMPLATES = new IdentityHashMap<>();
    private static final Map<KitInstance, List<Posed>> POSED = new IdentityHashMap<>();
    /* A model of fewer faces costs less handed over than drawn by itself. */
    private static final int LEAST_FACES = 24;
    private static final int CORNERS_A_FACE = 4;
    private static final int BUFFER = 1 << 16;
    /* A shape nothing was drawn with for this many frames is let go, looked for once in as many. */
    private static final int KEPT_FRAMES = 600;
    private static final float CHANNEL = 255.0F;
    /* The half of a packed light that is the block's, the sky's in the other. */
    private static final int BLOCK_LIGHT = 0xFFFF;
    private static final Matrix4f PLACE = new Matrix4f();

    @Nullable
    private static CornerPoser poser;
    @Nullable
    private static VertexFormat posedFormat;
    /* Set once the graphics card refuses, so it is not asked again. */
    private static boolean refused;
    private static long sweptAt;

    private KitPosed() {
    }

    /**
     * Draws {@code instance} as {@code model}, of its own bones, posed on the graphics card; whether it was, or is to
     * be drawn as ever. What of it cannot be is left to be drawn as {@link #rest} has it. Only for a block entity
     * {@link PackShapes#takes}.
     *
     * @param pos    where its block is
     * @param stands stands its model in its block
     * @param hidden the bones hidden this frame
     * @param poses  where its model stands, in blocks, as the world is drawn
     */
    static boolean take(final BlockPos pos, final Consumer<PoseStack> stands, final KitInstance instance,
                        final KitModel model, final boolean[] hidden, final int light, final int overlay,
                        final PoseStack poses) {
        if (refused) {
            return false;
        }
        final Template template = TEMPLATES.computeIfAbsent(model, KitPosed::laid);
        if (template.groups().isEmpty() || poser == null) {
            return false;
        }
        final Posed posed = posed(instance, template);
        if (posed.drawnIn != KitClock.frame()) {
            posed.drawnIn = KitClock.frame();
            // Worked out from the block and not from the view, so it is the same however the player looks at it.
            final PoseStack own = new PoseStack();
            own.translate(pos.getX() - PackShapes.origin().getX(), pos.getY() - PackShapes.origin().getY(),
                    pos.getZ() - PackShapes.origin().getZ());
            stands.accept(own);
            final float size = KitRenderer.PIXEL * model.scale();
            own.scale(size, size, size);
            posed.from = PackShapes.origin();
            if (!pose(posed, instance, model, hidden, light, overlay, own.last().pose(),
                    LightCubes.on(poses.last().pose(), model.bounds(), light))) {
                refused = true;
                forget();
                return false;
            }
        }
        PackShapes.draw(posed.shapes, posed.from);
        KitTally.posed();
        return true;
    }

    /** What of {@code model} is not posed so, to be drawn besides: its glass, what plays or glows; none for nothing. */
    static @Nullable KitModel rest(final KitModel model) {
        final Template template = TEMPLATES.get(model);
        return template == null ? null : template.rest();
    }

    /** Lets go of what nothing is drawn with any more, and of everything once no pack draws. Each frame. */
    static void tidy() {
        if (poser == null) {
            return;
        }
        if (!PackShapes.wanted()) {
            forget();
            return;
        }
        final long now = KitClock.frame();
        if (now - sweptAt < KEPT_FRAMES) {
            return;
        }
        sweptAt = now;
        drop(posed -> now - posed.drawnIn > KEPT_FRAMES);
    }

    /** Lets what {@code model} keeps go, once nothing is drawn with it any more. On the render thread. */
    static void forget(final KitModel model) {
        final Template template = TEMPLATES.remove(model);
        if (template == null || template.groups().isEmpty()) {
            return;
        }
        drop(posed -> posed.template == template);
        template.groups().forEach(group -> group.rest().close());
    }

    /** Lets everything go, as the models are read again. On the render thread. */
    static void forget() {
        drop(posed -> true);
        TEMPLATES.values().forEach(template -> template.groups().forEach(group -> group.rest().close()));
        TEMPLATES.clear();
        if (poser != null) {
            poser.close();
            poser = null;
            posedFormat = null;
        }
    }

    /* What {@code instance} is drawn with as {@code template}: one thing is drawn with its own faces and its load's. */
    private static Posed posed(final KitInstance instance, final Template template) {
        final List<Posed> all = POSED.computeIfAbsent(instance, each -> new ArrayList<>());
        for (final Posed each : all) {
            if (each.template == template) {
                return each;
            }
        }
        final Posed made = new Posed(template);
        all.add(made);
        return made;
    }

    /* Lets go of all {@code over} picks. */
    private static void drop(final Predicate<Posed> over) {
        POSED.values().removeIf(all -> {
            all.removeIf(posed -> {
                final boolean goes = over.test(posed);
                if (goes) {
                    posed.close();
                }
                return goes;
            });
            return all.isEmpty();
        });
    }

    /*
     * Works out where the bones are from {@code own}, where the model stands, and has the graphics card pose the faces
     * by them when any has moved, or its light has changed; whether that went well.
     */
    private static boolean pose(final Posed posed, final KitInstance instance, final KitModel model,
                                final boolean[] hidden, final int light, final int overlay, final Matrix4f own,
                                @Nullable final LightCube cube) {
        final Matrix4f[] world = instance.world();
        final ModelPose pose = instance.pose();
        final InstanceData now = posed.next();
        now.clear();
        for (int bone = 0; bone < world.length; bone++) {
            if (hidden[bone] || model.geometry().partsOf(bone).isEmpty()) {
                now.putZeros(4);
                continue;
            }
            now.putRows(PLACE.set(own).mul(world[bone]));
            final int argb = pose.tint(bone);
            now.put((argb >>> 16 & 0xFF) / CHANNEL, (argb >>> 8 & 0xFF) / CHANNEL, (argb & 0xFF) / CHANNEL,
                    (argb >>> 24) / CHANNEL);
        }
        final Lit lit = new Lit(cube == null ? light : light & ~BLOCK_LIGHT | cube.block(), overlay, cube);
        if (lit.equals(posed.lit) && now.sameAs(posed.last())) {
            return true;
        }
        posed.lit = lit;
        posed.turn();
        poser.bones(now);
        final List<Group> groups = posed.template.groups();
        for (int i = 0; i < groups.size(); i++) {
            if (!poser.pose(groups.get(i).rest(), posed.into[i], lit.light(), overlay, cube)) {
                return false;
            }
        }
        return true;
    }

    /*
     * The corners of a model at rest, laid out as the pack wants them, on the graphics card, and a model of the faces
     * that cannot be drawn so, if any; none at all for one of too few faces.
     */
    private static Template laid(final KitModel model) {
        if (model.definition().translucent() || !KitLayers.of(model.id()).isEmpty()
                || !model.geometry().deformed().isEmpty()) {
            return Template.NONE;
        }
        final Map<RenderType, List<Placed>> byType = new LinkedHashMap<>();
        int faces = 0;
        for (int bone = 0; bone < model.data().bones().size(); bone++) {
            for (final BakedGeometry.Part part : model.geometry().partsOf(bone)) {
                if (!KitStills.keeps(model, part)) {
                    continue;
                }
                faces += part.vertices().length / BakedGeometry.STRIDE / CORNERS_A_FACE;
                byType.computeIfAbsent(KitRenderTypes.cutout(model.texture(part.texture()),
                        model.definition().cracks()), key -> new ArrayList<>()).add(new Placed(bone, part));
            }
        }
        if (faces < LEAST_FACES) {
            return Template.NONE;
        }
        final List<Group> groups = new ArrayList<>();
        byType.forEach((type, parts) -> {
            final Group group = group(type, parts);
            if (group != null) {
                groups.add(group);
            }
        });
        if (groups.size() < byType.size()) {
            groups.forEach(group -> group.rest().close());
            return Template.NONE;
        }
        return new Template(List.copyOf(groups), KitStills.unkept(model));
    }

    private static @Nullable Group group(final RenderType type, final List<Placed> parts) {
        try (ByteBufferBuilder room = new ByteBufferBuilder(BUFFER)) {
            // Begun as the world is drawn, so a pack that keeps more for each corner keeps it here too.
            final BufferBuilder corners = new BufferBuilder(room, VertexFormat.Mode.QUADS,
                    DefaultVertexFormat.NEW_ENTITY);
            final PoseStack rest = new PoseStack();
            int count = 0;
            for (final Placed placed : parts) {
                final float[] vertices = placed.part().vertices();
                KitRenderer.emit(corners, rest.last(), vertices, vertices.length, LightTexture.FULL_BRIGHT,
                        OverlayTexture.NO_OVERLAY, TextureFrames.STILL, 0);
                count += vertices.length / BakedGeometry.STRIDE;
            }
            try (MeshData mesh = corners.buildOrThrow()) {
                final VertexFormat from = mesh.drawState().format();
                final VertexFormat to = inWords(from);
                if (!ready(to)) {
                    return null;
                }
                final ByteBuffer laid = MemoryUtil.memAlloc(count * to.getVertexSize());
                final IntBuffer bones = MemoryUtil.memAllocInt(count);
                try {
                    spread(mesh.vertexBuffer(), from, laid, to, count);
                    for (final Placed placed : parts) {
                        final int number = placed.bone() << 1 | (placed.part().glow() ? 1 : 0);
                        for (int i = 0; i < placed.part().vertices().length; i += BakedGeometry.STRIDE) {
                            bones.put(number);
                        }
                    }
                    return new Group(type, poser.rest(laid, bones.flip()), count);
                } finally {
                    MemoryUtil.memFree(laid);
                    MemoryUtil.memFree(bones);
                }
            }
        }
    }

    /* Has a poser for corners laid out as {@code format}; whether there is one. */
    private static boolean ready(final VertexFormat format) {
        if (poser == null) {
            poser = CornerPoser.of(format);
            posedFormat = format;
            refused = poser == null;
        }
        return poser != null && format.equals(posedFormat);
    }

    /* The same layout with each part of a corner beginning at a word, as the graphics card writes them. */
    private static VertexFormat inWords(final VertexFormat format) {
        final VertexFormat.Builder out = VertexFormat.builder();
        for (final VertexFormatElement element : format.getElements()) {
            out.add(format.getElementName(element), element);
            final int over = element.byteSize() % CornerPoser.WORD;
            if (over > 0) {
                out.padding(CornerPoser.WORD - over);
            }
        }
        return out.build();
    }

    /* Copies {@code count} corners from one layout to another of the same parts. */
    private static void spread(final ByteBuffer from, final VertexFormat in, final ByteBuffer to,
                               final VertexFormat out, final int count) {
        final long source = MemoryUtil.memAddress(from);
        final long target = MemoryUtil.memAddress(to);
        MemoryUtil.memSet(target, 0, to.remaining());
        for (final VertexFormatElement element : in.getElements()) {
            for (int corner = 0; corner < count; corner++) {
                MemoryUtil.memCopy(source + (long) corner * in.getVertexSize() + in.getOffset(element),
                        target + (long) corner * out.getVertexSize() + out.getOffset(element), element.byteSize());
            }
        }
    }

    /* Some faces of a bone. */
    private record Placed(int bone, BakedGeometry.Part part) {
    }

    /* The faces of a model drawn one way, at rest on the graphics card. */
    private record Group(RenderType type, CornerPoser.Rest rest, int corners) {
    }

    /* A model's faces at rest, and a model of the same bones with those that are drawn besides, or none. */
    private record Template(List<Group> groups, @Nullable KitModel rest) {

        private static final Template NONE = new Template(List.of(), null);
    }

    /* The light a thing was posed in: on it, over it, and of the lamps around it on each of its sides. */
    private record Lit(int light, int overlay, @Nullable LightCube cube) {
    }

    /* One thing's faces, posed, and what they were last posed by. */
    private static final class Posed implements AutoCloseable {

        private final Template template;
        private final Map<RenderType, VertexBuffer> shapes = new LinkedHashMap<>();
        /* The place they are posed from. */
        private BlockPos from = PackShapes.origin();
        /* The buffer of each shape, by the template's groups. */
        private final int[] into;
        private InstanceData sent = new InstanceData();
        private InstanceData spare = new InstanceData();
        @Nullable
        private Lit lit;
        private long drawnIn = -1;

        private Posed(final Template template) {
            this.template = template;
            this.into = new int[template.groups().size()];
            for (int i = 0; i < this.into.length; i++) {
                final Group group = template.groups().get(i);
                final VertexBuffer shape = new VertexBuffer(VertexBuffer.Usage.DYNAMIC);
                shape.bind();
                try (ByteBufferBuilder room = new ByteBufferBuilder(group.corners()
                        * Objects.requireNonNull(posedFormat).getVertexSize())) {
                    room.reserve(group.corners() * posedFormat.getVertexSize());
                    shape.upload(new MeshData(Objects.requireNonNull(room.build()), new MeshData.DrawState(posedFormat,
                            group.corners(), VertexFormat.Mode.QUADS.indexCount(group.corners()),
                            VertexFormat.Mode.QUADS, VertexFormat.IndexType.least(group.corners()))));
                }
                // The shape's own buffer, which it does not name: the one its first part is read from.
                this.into[i] = GL20.glGetVertexAttribi(0, GL15.GL_VERTEX_ATTRIB_ARRAY_BUFFER_BINDING);
                VertexBuffer.unbind();
                this.shapes.put(group.type(), shape);
            }
        }

        /* The numbers to be written for this frame, and the ones it was last posed by. */
        private InstanceData next() {
            return this.spare;
        }

        private InstanceData last() {
            return this.sent;
        }

        /* What was written becomes what it was last posed by. */
        private void turn() {
            final InstanceData written = this.spare;
            this.spare = this.sent;
            this.sent = written;
        }

        @Override
        public void close() {
            this.shapes.values().forEach(VertexBuffer::close);
            this.sent.close();
            this.spare.close();
        }
    }
}
