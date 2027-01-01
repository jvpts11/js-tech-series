/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.model.kit;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.jstech.core.client.multiblock.HandsAim;
import dev.jstech.core.client.multiblock.HandsDriver;
import dev.jstech.core.content.GeoLook;
import dev.jstech.core.model.IAnimationListener;
import dev.jstech.core.model.ModelDefinition;
import dev.jstech.core.moving.MovingStructures;
import dev.jstech.core.multiblock.IStructureTerminal;
import dev.jstech.core.multiblock.Orientation;
import dev.jstech.core.multiblock.hands.StructureHands;
import dev.jstech.core.multiblock.shape.FormedPlace;
import dev.jstech.core.multiblock.shape.FormedShapes;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToLongFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * Draws a block entity with a model of the Core's: standing on the middle of its block's floor and facing the way
 * its block faces, as Bedrock's models of blocks do; drawn as the variant its block's state chooses; moved by its
 * driver and by what the server plays on it; holding what it holds at its locators. The terminal of a structure
 * whose blocks merge into its model draws, once formed, its structure's model instead, standing as the structure
 * stands. Only a block entity in sight is drawn, as the game draws any, and only one near enough to see move is
 * animated: one farther keeps its last pose, and one first seen from afar takes one, once. One of a big model of which
 * little moves says so ({@link Builder#mostlyStill}), and costs what moves.
 *
 * <pre>{@code
 * event.registerBlockEntityRenderer(MY_MACHINE.get(), context -> KitBlockEntityRenderer.<MachineEntity>of(
 *         ResourceLocation.fromNamespaceAndPath(MODID, "press"))
 *         .driver((machine, animator, seconds) -> animator.play("main", machine.running() ? "work" : "idle",
 *                 seconds))
 *         .build());
 * }</pre>
 *
 * @param <T> the block entity
 */
public final class KitBlockEntityRenderer<T extends BlockEntity> implements BlockEntityRenderer<T> {

    private final Function<? super T, Optional<KitModel>> model;
    private final @Nullable ResourceLocation formed;
    private final IKitDriver<? super T> driver;
    private final @Nullable IHeldThings<? super T> held;
    private final @Nullable IHeldThings<? super T> carried;
    private final @Nullable IKitExtras<? super T> extras;
    private final @Nullable Function<? super T, AABB> box;
    private final Predicate<? super T> drawn;
    private final boolean upAndDownAboutMiddle;
    private final int viewDistance;
    private final double animateDistance;
    private final @Nullable Stillness<T> stillness;

    /** How far away, in blocks, a block entity is drawn unless its renderer says. */
    public static final int VIEW_DISTANCE = 64;
    /** How far away, in blocks, a block entity drawn is animated unless its renderer says. */
    public static final double ANIMATE_DISTANCE = 48;
    private static final double HALF_BLOCK = 0.5;
    /* What a block entity's still and moving halves are kept by, among the models it draws. */
    private static final String STILL_PART = "jscore:still";
    private static final String MOVING_PART = "jscore:moving";

    private KitBlockEntityRenderer(final Builder<T> builder) {
        this.model = builder.model;
        this.formed = builder.formed;
        this.driver = builder.driver;
        this.held = builder.held;
        this.carried = builder.carried;
        this.extras = builder.extras;
        this.box = builder.box;
        this.drawn = builder.drawn;
        this.upAndDownAboutMiddle = builder.upAndDownAboutMiddle;
        this.viewDistance = builder.viewDistance;
        this.animateDistance = builder.animateDistance;
        this.stillness = builder.stillness;
    }

    /** A renderer drawing every block entity of its kind with the declared model {@code model}. */
    public static <T extends BlockEntity> Builder<T> of(final ResourceLocation model) {
        return new Builder<T>(entity -> KitModels.get(model));
    }

    /** A renderer drawing each block entity with the declared model it names. */
    public static <T extends BlockEntity> Builder<T> of(final Function<? super T, ResourceLocation> model) {
        return new Builder<T>(entity -> KitModels.get(model.apply(entity)));
    }

    /**
     * A renderer drawing each block entity of a family of geometry files laid out as GeckoLib lays them: the model,
     * the texture and the animation file its look names, read as they are.
     */
    public static <T extends BlockEntity> Builder<T> look(final GeoLook<? super T> look) {
        return new Builder<T>(entity -> KitModels.look(look.modelOf(entity), look.textureOf(entity),
                look.animationFile()));
    }

    /**
     * A renderer drawing a structure's terminal only as the declared model {@code model} of its formed structure,
     * and nothing while it is not formed, its block's own model showing then.
     */
    public static <T extends BlockEntity> Builder<T> formedOnly(final ResourceLocation model) {
        return new Builder<T>(entity -> Optional.empty()).formed(model);
    }

    @Override
    public void render(final T entity, final float partialTick, final PoseStack poses,
                       final MultiBufferSource buffers, final int light, final int overlay) {
        if (!this.drawn.test(entity)) {
            return;
        }
        final Optional<Orientation> standing = standing(entity);
        final Optional<KitModel> found = standing.isPresent() ? KitModels.get(this.formed) : this.model.apply(entity);
        if (found.isEmpty()) {
            return;
        }
        final KitModel base = found.get();
        final ModelDefinition.Variant variant = base.definition().variantFor(KitStates.of(entity.getBlockState()));
        if (this.stillness != null && entity.getLevel() != null && variant == ModelDefinition.Variant.NONE
                && base.geometry().deformed().isEmpty() && !workedByHand(entity, standing)
                && damaged(entity, standing, base) == base) {
            renderInTwo(entity, this.stillness, base, standing, partialTick, poses, buffers, light, overlay);
            return;
        }
        final KitInstance instance = KitAnimations.of(entity, base.drawnAs(variant));
        final Direction facing = KitStates.facing(entity.getBlockState());
        final double seconds = KitClock.seconds(partialTick);
        final BlockPos pos = entity.getBlockPos();
        if (!instance.posed() || nearEnoughToMove(entity)) {
            this.driver.drive(entity, instance.animator(), seconds);
            instance.animate(KitClock.frame(), seconds, driven(entity, standing, partialTick), entity,
                    listener(entity, instance, pos, facing, standing));
        }
        final boolean kept = PackShapes.takes(entity, poses);
        final Consumer<PoseStack> stand = stands(standing, facing);
        poses.pushPose();
        stand.accept(poses);
        // Inside a whole block no light reaches: a model drawn from one, or spread over a structure, takes its
        // surroundings' light.
        final int lit = standing.isPresent() || entity.getBlockState().canOcclude() ? lightAround(entity.getLevel(),
                pos, light) : light;
        // A formed structure's model is drawn as the strikes laid on it left it, its terminal its block (0, 0, 0),
        // the instance moving on as it was, so its animations go on unbroken.
        final KitModel damaged = damaged(entity, standing, instance.model());
        if (damaged != instance.model()) {
            KitRenderer.draw(instance, damaged, variant, entity, poses, buffers, lit, overlay, held(),
                    entity.getLevel(), true);
        } else {
            faces(entity, instance, variant, kept, stand, poses, buffers, lit, overlay);
        }
        load(entity, instance, kept, stand, poses, buffers, lit, overlay);
        if (this.extras != null) {
            this.extras.draw(entity, instance,poses, buffers, lit, overlay, partialTick);
        }
        poses.popPose();
    }

    /**
     * The light around the block at {@code pos}, brightest of its own, {@code own}, and its six neighbours', the
     * light of blocks and of the sky each at its brightest.
     */
    public static int lightAround(@Nullable final Level level, final BlockPos pos, final int own) {
        if (level == null) {
            return own;
        }
        int block = LightTexture.block(own);
        int sky = LightTexture.sky(own);
        for (final Direction way : Direction.values()) {
            final int there = LevelRenderer.getLightColor(level, pos.relative(way));
            block = Math.max(block, LightTexture.block(there));
            sky = Math.max(sky, LightTexture.sky(there));
        }
        return LightTexture.pack(block, sky);
    }

    /*
     * As far as the player sees the world, and never less than its renderer asked: a machine has no chunk geometry
     * of its own, so cut off sooner it would vanish while the cables beside it still show. Its animation still stops
     * at the animation distance, so a far machine costs its still model only.
     */
    @Override
    public int getViewDistance() {
        return Math.max(this.viewDistance,
                Minecraft.getInstance().options.getEffectiveRenderDistance() * SectionPos.SECTION_SIZE);
    }

    @Override
    public boolean shouldRenderOffScreen(final T entity) {
        return false;
    }

    @Override
    public AABB getRenderBoundingBox(final T entity) {
        if (this.box != null) {
            return this.box.apply(entity);
        }
        final Optional<KitModel> found = standing(entity).isPresent() ? KitModels.get(this.formed)
                : this.model.apply(entity);
        final BlockPos pos = entity.getBlockPos();
        if (found.isEmpty()) {
            return new AABB(pos);
        }
        // The model turns with its block or its structure: the box it can reach whichever way it stands.
        final AABB box = found.get().bounds();
        final double reach = Math.max(Math.max(Math.max(Math.abs(box.minX), Math.abs(box.maxX)),
                Math.max(Math.abs(box.minZ), Math.abs(box.maxZ))), Math.max(Math.abs(box.minY), Math.abs(box.maxY)));
        return new AABB(pos.getX() + 0.5 - reach, pos.getY() - reach, pos.getZ() + 0.5 - reach,
                pos.getX() + 0.5 + reach, pos.getY() + reach, pos.getZ() + 0.5 + reach).minmax(new AABB(pos));
    }

    /** Stands a model on the middle of a block's floor, facing as the block does. */
    static void place(final PoseStack poses, final Direction facing) {
        place(poses, facing, false);
    }

    /*
     * Stands a structure's model as its structure stands: made as the structure stands facing north, as its pattern
     * is drawn, on its terminal's floor, it is turned, laid down or mirrored about the terminal's middle.
     */
    static void stand(final PoseStack poses, final Orientation orientation) {
        final Matrix4f turn = new Matrix4f().zero();
        turn.set(orientation.xFrom(), 0, orientation.xSign());
        turn.set(orientation.yFrom(), 1, orientation.ySign());
        turn.set(orientation.zFrom(), 2, orientation.zSign());
        turn.m33(1);
        poses.translate(0.5, 0.5, 0.5);
        poses.mulPose(turn);
        poses.translate(0, -0.5, 0);
    }

    /*
     * Stands a model on the middle of a block's floor, facing as the block does; faced up or down, turned about the
     * middle of its block rather than of its floor, when {@code aboutMiddle} says.
     */
    private static void place(final PoseStack poses, final Direction facing, final boolean aboutMiddle) {
        final boolean upright = aboutMiddle && facing.getAxis() == Direction.Axis.Y;
        poses.translate(0.5, upright ? HALF_BLOCK : 0, 0.5);
        turn(poses, facing);
        if (upright) {
            poses.translate(0, -HALF_BLOCK, 0);
        }
    }

    private static void turn(final PoseStack poses, final Direction facing) {
        switch (facing) {
            case SOUTH -> poses.mulPose(Axis.YP.rotationDegrees(180));
            case WEST -> poses.mulPose(Axis.YP.rotationDegrees(90));
            case EAST -> poses.mulPose(Axis.YP.rotationDegrees(270));
            case UP -> poses.mulPose(Axis.XP.rotationDegrees(90));
            case DOWN -> poses.mulPose(Axis.XN.rotationDegrees(90));
            default -> {
                // A model faces north as it is drawn.
            }
        }
    }

    /*
     * Draws a thing of which little moves: what stands still as the one shape its look has, shared by every thing that
     * looks the same, then the bones that move, animated as the whole model would be, with what they hold; then its
     * glass, and what it draws besides.
     */
    private void renderInTwo(final T entity, final Stillness<T> still, final KitModel base,
                             final Optional<Orientation> standing, final float partialTick, final PoseStack poses,
                             final MultiBufferSource buffers, final int light, final int overlay) {
        final BlockState state = entity.getBlockState();
        final Direction facing = KitStates.facing(state);
        final double seconds = KitClock.seconds(partialTick);
        final int lit = standing.isPresent() || state.canOcclude() ? lightAround(entity.getLevel(),
                entity.getBlockPos(), light) : light;
        final Consumer<PoseStack> stand = stands(standing, facing);
        final KitStills.Lively lively = KitStills.lively(base, still.moving(), this.held != null);
        final KitModel at = KitStills.still(base, still.look().applyAsLong(entity), lively.moving(),
                pose -> this.driver.move(entity, pose, seconds));
        // Under a pack its two halves are drawn from the graphics card, each kept there its own way.
        final boolean kept = PackShapes.takes(entity, poses);
        final boolean laid = kept && KitStillRegions.take(entity, at, standing.isPresent() ? standing.get() : facing,
                lit, overlay, poses, stand);
        poses.pushPose();
        stand.accept(poses);
        if (!laid) {
            KitRenderer.draw(KitAnimations.part(entity, STILL_PART, at), ModelDefinition.Variant.NONE, entity,
                    poses, buffers, lit, overlay, null, entity.getLevel(), true);
        }
        final KitInstance parts = KitAnimations.part(entity, MOVING_PART, lively.solid());
        if (!parts.posed() || nearEnoughToMove(entity)) {
            this.driver.drive(entity, parts.animator(), seconds);
            parts.animate(KitClock.frame(), seconds, driver(), entity,
                    listener(entity, parts, entity.getBlockPos(), facing, standing));
        }
        if (lively.shows() || this.held != null) {
            faces(entity, parts, ModelDefinition.Variant.NONE, kept, stand, poses, buffers, lit, overlay);
        }
        load(entity, parts, kept, stand, poses, buffers, lit, overlay);
        if (lively.glass() != null) {
            KitRenderer.draw(parts, lively.glass(), ModelDefinition.Variant.NONE, entity, poses, buffers, lit, overlay,
                    null, entity.getLevel(), true);
        }
        if (this.extras != null) {
            this.extras.draw(entity, parts, poses, buffers, lit, overlay, partialTick);
        }
        poses.popPose();
    }

    /*
     * Draws an instance's faces and what it holds, the pose stack standing where its model stands: under a pack, when
     * it is one kept on the graphics card, from there, and what cannot be besides; otherwise as ever.
     */
    private void faces(final T entity, final KitInstance instance, final ModelDefinition.Variant variant,
                       final boolean kept, final Consumer<PoseStack> stand, final PoseStack poses,
                       final MultiBufferSource buffers, final int light, final int overlay) {
        final KitModel model = instance.model();
        if (!kept || !variant.texture().isEmpty() || !KitPosed.take(entity.getBlockPos(), stand, instance, model,
                KitRenderer.hidden(instance, variant), light, overlay, poses)) {
            KitRenderer.draw(instance, variant, entity, poses, buffers, light, overlay, held(), entity.getLevel(),
                    true);
            return;
        }
        final KitModel rest = KitPosed.rest(model);
        if (rest != null) {
            KitRenderer.draw(instance, rest, variant, entity, poses, buffers, light, overlay, held(),
                    entity.getLevel(), true);
        } else if (this.held != null) {
            KitRenderer.drawHeld(instance, entity, poses, buffers, light, overlay, held(), entity.getLevel());
        }
    }

    /*
     * Draws the items the thing carries on its bones now, as one more model of those bones, the pose stack standing
     * where its model stands; and, where a whole one goes, those with no picture of their own as the game draws them.
     */
    private void load(final T entity, final KitInstance instance, final boolean kept, final Consumer<PoseStack> stand,
                      final PoseStack poses, final MultiBufferSource buffers, final int light, final int overlay) {
        if (this.carried == null) {
            return;
        }
        final KitCarried.Carried load = KitCarried.of(instance.model(), channel -> this.carried.at(entity, channel));
        final KitModel items = load.model();
        if (items != null && (!kept || !KitPosed.take(entity.getBlockPos(), stand, instance, items,
                KitRenderer.hidden(instance, ModelDefinition.Variant.NONE), light, overlay, poses))) {
            KitRenderer.draw(instance, items, ModelDefinition.Variant.NONE, entity, poses, buffers, light, overlay,
                    null, entity.getLevel(), true);
        }
        KitCarried.drawOdd(instance, load, poses, buffers, light, overlay, entity.getLevel());
    }

    /* What stands a model in its block, as its structure stands or as the block faces. */
    private Consumer<PoseStack> stands(final Optional<Orientation> standing, final Direction facing) {
        return standing.<Consumer<PoseStack>>map(way -> placed -> stand(placed, way))
                .orElseGet(() -> placed -> place(placed, facing, this.upAndDownAboutMiddle));
    }

    /* The model as the strikes laid on the formed structure left it, or itself while there are none. */
    private KitModel damaged(final T entity, final Optional<Orientation> standing, final KitModel whole) {
        return standing.isPresent() && entity.getLevel() != null ? KitDamage.of(whole, KitDamage.strikes(
                entity.getLevel(), entity.getBlockPos(), new FormedPlace(this.formed,
                        FormedShapes.ORIENTATIONS.indexOf(standing.get()), 0, 0, 0))) : whole;
    }

    /* Whether it is a formed structure whose doors are opened by hand, any of its bones then turned by a player. */
    private static boolean workedByHand(final BlockEntity entity, final Optional<Orientation> standing) {
        return standing.isPresent() && entity instanceof IStructureTerminal terminal && terminal.hands().isPresent();
    }

    /*
     * Whether it is near enough to be seen moving. One aboard a moving structure is seen where the structure has it in
     * the world now; one drawn as an item stands in no level.
     */
    private boolean nearEnoughToMove(final T entity) {
        final Vec3 middle = Vec3.atCenterOf(entity.getBlockPos());
        final Vec3 seen = entity.getLevel() == null ? middle : MovingStructures.inWorld(entity.getLevel(), middle);
        return Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceToSqr(seen)
                <= this.animateDistance * this.animateDistance;
    }

    /* How the structure the block entity controls stands, when it is formed and draws a model formed; or none. */
    private Optional<Orientation> standing(final T entity) {
        if (this.formed == null || !(entity instanceof IStructureTerminal terminal) || !terminal.merged()) {
            return Optional.empty();
        }
        return terminal.formedOrientation();
    }

    @SuppressWarnings("unchecked")
    private @Nullable IHeldThings<T> held() {
        return (IHeldThings<T>) this.held;
    }

    @SuppressWarnings("unchecked")
    private IKitDriver<T> driver() {
        return (IKitDriver<T>) this.driver;
    }

    /*
     * Its own driver, and, for a formed structure whose model is worked by hand, its doors turned on their hinges as
     * far as they are open this frame; such a structure drawn is one a player may aim at.
     */
    private IKitDriver<T> driven(final T entity, final Optional<Orientation> standing, final float partialTick) {
        if (standing.isEmpty() || !(entity instanceof IStructureTerminal terminal) || entity.getLevel() == null) {
            return driver();
        }
        final Optional<StructureHands> hands = terminal.hands();
        if (hands.isEmpty()) {
            return driver();
        }
        HandsAim.drawn(entity);
        return new HandsDriver<>(driver(), hands.get().model().geometry(),
                hands.get().openness(entity.getLevel().getGameTime() + partialTick));
    }

    private IAnimationListener listener(final T entity, final KitInstance instance, final BlockPos pos,
                                        final Direction facing, final Optional<Orientation> standing) {
        return KitEvents.of(entity, this.driver, instance, entity.getLevel(), () -> {
            final PoseStack placed = new PoseStack();
            placed.translate(pos.getX(), pos.getY(), pos.getZ());
            if (standing.isPresent()) {
                stand(placed, standing.get());
            } else {
                place(placed, facing, this.upAndDownAboutMiddle);
            }
            return new Matrix4f(placed.last().pose());
        }, SoundSource.BLOCKS);
    }

    /**
     * What moves of a model of which little does, and what tells how the rest looks.
     *
     * @param <T>    the block entity
     * @param moving the bones of a model that move, those hanging from them with them
     * @param look   the number of a thing's look: the same for two that look the same standing still
     */
    private record Stillness<T extends BlockEntity>(Function<? super KitModel, Set<String>> moving,
                                                    ToLongFunction<? super T> look) {
    }

    /**
     * A renderer being declared: its model, and what drives it, what it holds and draws besides, the box it is drawn
     * within and while, how it turns, how far it is seen and animated.
     *
     * @param <T> the block entity
     */
    public static final class Builder<T extends BlockEntity> {

        private final Function<? super T, Optional<KitModel>> model;
        private @Nullable ResourceLocation formed;
        private IKitDriver<? super T> driver = IKitDriver.none();
        private @Nullable IHeldThings<? super T> held;
        private @Nullable IHeldThings<? super T> carried;
        private @Nullable IKitExtras<? super T> extras;
        private @Nullable Function<? super T, AABB> box;
        private Predicate<? super T> drawn = entity -> true;
        private boolean upAndDownAboutMiddle;
        private int viewDistance = VIEW_DISTANCE;
        private double animateDistance = ANIMATE_DISTANCE;
        private @Nullable Stillness<T> stillness;

        private Builder(final Function<? super T, Optional<KitModel>> model) {
            this.model = Objects.requireNonNull(model, "model");
        }

        /**
         * Once the structure it controls has formed and its blocks merged, it draws the declared model
         * {@code structureModel} of the whole structure, standing as the structure stands.
         */
        public Builder<T> formed(final ResourceLocation structureModel) {
            this.formed = Objects.requireNonNull(structureModel, "structureModel");
            return this;
        }

        /** The code that chooses what it plays and moves its bones. */
        public Builder<T> driver(final IKitDriver<? super T> chosen) {
            this.driver = Objects.requireNonNull(chosen, "driver");
            return this;
        }

        /** What it holds at its locators. */
        public Builder<T> held(final IHeldThings<? super T> things) {
            this.held = Objects.requireNonNull(things, "held");
            return this;
        }

        /**
         * The items its model carries: a faceless bone named {@code <anything>_item_<channel>} is where the item
         * {@code things} says that channel has now is drawn, as the game drops it on the ground, at the bone's place,
         * turn and size, a whole item sixteen pixels wide; and only one piece of it on a bone whose name goes on with
         * {@code _cut1} to {@code _cut3} or {@code _bit1} to {@code _bit4}. What a machine takes is so seen going
         * through it.
         */
        @ApiStatus.Experimental
        public Builder<T> carried(final IHeldThings<? super T> things) {
            this.carried = Objects.requireNonNull(things, "carried");
            return this;
        }

        /** What it draws besides its model, every frame, where its model stands. */
        public Builder<T> extras(final IKitExtras<? super T> more) {
            this.extras = Objects.requireNonNull(more, "extras");
            return this;
        }

        /**
         * The box it is drawn within, in the world's blocks, in place of its model's: for a machine that knows how far
         * it reaches better than its model at rest says, as one whose parts ride out of it.
         */
        public Builder<T> box(final Function<? super T, AABB> bounds) {
            this.box = Objects.requireNonNull(bounds, "box");
            return this;
        }

        /** Draws it only while {@code shown} holds: a reader drawn by its block's own model in some of its forms. */
        public Builder<T> drawnWhile(final Predicate<? super T> shown) {
            this.drawn = Objects.requireNonNull(shown, "drawnWhile");
            return this;
        }

        /**
         * Faced up or down, it turns about the middle of its block rather than of its floor, so a model made to stand
         * on a wall comes as close to the block above or below as it comes to the wall; facing a side, it stands as
         * ever.
         */
        public Builder<T> upAndDownAboutMiddle() {
            this.upAndDownAboutMiddle = true;
            return this;
        }

        /** How far away it is drawn, in blocks. */
        public Builder<T> viewDistance(final int blocks) {
            this.viewDistance = blocks;
            return this;
        }

        /** How far away it is animated, in blocks; farther, it keeps its last pose. */
        public Builder<T> animateDistance(final double blocks) {
            this.animateDistance = blocks;
            return this;
        }

        /**
         * Only the bones named in {@code moving}, and those hanging from them, ever move, and {@code look} tells every
         * other thing its driver shows, hides or places: two block entities of one number look the same standing
         * still. What stands still is then laid out once for each look and drawn from there, however many bones the
         * model has, as a cabinet that keeps one for every unit each of its rows might hold; the driver places it only
         * as it is laid out, so a look it tells apart by something {@code look} leaves out would never be seen to
         * change. What it draws besides is handed the half that moves, its still bones not among them; a structure
         * worked by hand, or damaged, is drawn whole.
         */
        public Builder<T> mostlyStill(final Set<String> moving, final ToLongFunction<? super T> look) {
            final Set<String> bones = Set.copyOf(moving);
            return mostlyStill(model -> bones, look);
        }

        /**
         * As {@link #mostlyStill(Set, ToLongFunction)}, {@code moving} naming the bones that move from the model: the
         * ones its animations move ({@link KitModel#animatedBones}), and any its driver moves, turns, sizes or tints
         * besides. A machine of a factory is so drawn that a yard of them costs a frame little more than their
         * working parts, under a shader pack too.
         */
        @ApiStatus.Experimental
        public Builder<T> mostlyStill(final Function<? super KitModel, Set<String>> moving,
                                      final ToLongFunction<? super T> look) {
            this.stillness = new Stillness<>(Objects.requireNonNull(moving, "moving"),
                    Objects.requireNonNull(look, "look"));
            return this;
        }

        /** The renderer. */
        public KitBlockEntityRenderer<T> build() {
            return new KitBlockEntityRenderer<>(this);
        }
    }
}
