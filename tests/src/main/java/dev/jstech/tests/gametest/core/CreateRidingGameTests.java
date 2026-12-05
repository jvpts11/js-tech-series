/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.core;

import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.contraptions.bearing.MechanicalBearingBlockEntity;
import com.simibubi.create.content.contraptions.glue.SuperGlueEntity;
import dev.jstech.core.integration.create.CreateIntegration;
import dev.jstech.core.moving.IStructureBody;
import dev.jstech.core.moving.MovingStructure;
import dev.jstech.core.moving.MovingStructures;
import dev.jstech.core.moving.RidePlaceholderBlock;
import dev.jstech.core.moving.RidePlaceholderBlockEntity;
import dev.jstech.core.moving.StructureFooting;
import dev.jstech.core.moving.StructureRides;
import dev.jstech.core.region.Box;
import dev.jstech.core.uuid.StructureUuid;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.TestPress;
import dev.jstech.tests.TestPressBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.jetbrains.annotations.Nullable;

/**
 * The blocks of the series a contraption of Create's takes ride it running (core/docs/MOVING_STRUCTURES.md): the test
 * press on a bearing goes into a structure of the kit's that stands where the contraption has the press's place as it
 * turns, holding what it held, while the contraption keeps a placeholder in its place, its glued stone as its own, and
 * no copy of what the press holds; set down, the press comes down where Create lays its own, holding it once, and the
 * stone beside it. A contraption that leaves the level takes the press away, kept in the ride book, and brings it back
 * as it comes back; one killed sets it down where it stands. What steps off the press is the contraption's to carry:
 * the riding structure lets it go a tick later and hands it no speed. Each test with Create absent checks only that
 * the layer is off; run them with {@code -PwithCreate}. Create's classes are reached only from the nested class, which
 * loads only when Create is present.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class CreateRidingGameTests {

    private static final String ARENA = "empty";
    private static final String BATCH = "jscore_create_riding";
    /* A bearing turned by the motor under it, the press it carries on top, and the stone glued beside the press. */
    private static final BlockPos BEARING = new BlockPos(6, 3, 6);
    private static final BlockPos ON_THE_BEARING = BEARING.above();
    private static final BlockPos GLUED = ON_THE_BEARING.east();
    /* The press's own place in the contraption, and the stone's, counted from the block the bearing faces. */
    private static final BlockPos PRESS_PLACE = BlockPos.ZERO;
    private static final BlockPos STONE_PLACE = new BlockPos(1, 0, 0);
    /* The iron the press holds in its first input as it is taken. */
    private static final int IRON = 5;
    /* How close, in blocks, the press aboard stands to where the contraption has its place. */
    private static final double WITH_IT = 1.0e-3;
    /* How far east of the press's middle, in blocks, a thing that stood on it stands, off the axis it turns about. */
    private static final double OFF_THE_AXIS = 0.3;
    /* How many ticks the thing is left off the press's blocks, more than the one a riding structure allows. */
    private static final int OFF_ITS_BLOCKS = 3;

    private CreateRidingGameTests() {
    }

    @GameTest(template = ARENA, batch = BATCH, timeoutTicks = 400)
    public static void ride_theSeriesBlocksAContraptionTakesRideItRunning(final GameTestHelper helper) {
        if (!create()) {
            helper.assertFalse(CreateIntegration.meeting(), "without Create the layer is off");
            helper.succeed();
            return;
        }
        loadedPress(helper);
        helper.setBlock(GLUED, Blocks.STONE);
        WithCreate.glue(helper, ON_THE_BEARING, GLUED);
        WithCreate.turning(helper, BEARING);
        final MovingStructure[] rider = new MovingStructure[1];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(WithCreate.isContraption(helper, BEARING),
                        "the bearing, turned, takes the press and the stone into its contraption"))
                .thenWaitUntil(() -> {
                    rider[0] = rider(helper);
                    helper.assertTrue(rider[0] != null && pressAboard(helper, rider[0]) != null,
                            "the press rides it, in a structure of the kit's");
                })
                .thenExecute(() -> {
                    helper.assertTrue(helper.getBlockState(ON_THE_BEARING).isAir(), "it is no longer in the world");
                    helper.assertTrue(rider[0].id().equals(WithCreate.placeholderAt(helper, BEARING, PRESS_PLACE)),
                            "the contraption keeps a placeholder of it in its place");
                    helper.assertTrue(WithCreate.stateAt(helper, BEARING, STONE_PLACE).is(Blocks.STONE),
                            "and the stone, of no mod built on the Core, as its own");
                    helper.assertFalse(WithCreate.storesAt(helper, BEARING, PRESS_PLACE),
                            "Create keeps no copy of what the press holds");
                    helper.assertTrue(pressAboard(helper, rider[0]).getInventory().getStackInSlot(0).getCount()
                            == IRON, "the press aboard holds its iron");
                })
                .thenIdle(10)
                .thenExecute(() -> {
                    final TestPressBlockEntity aboard = pressAboard(helper, rider[0]);
                    final Vec3 stands = MovingStructures.inWorld(helper.getLevel(),
                            Vec3.atCenterOf(aboard.getBlockPos()));
                    final Vec3 placed = WithCreate.placed(helper, BEARING, Vec3.atCenterOf(PRESS_PLACE));
                    helper.assertTrue(stands.distanceTo(placed) < WITH_IT,
                            "as it turns, it stands where the contraption has its place: " + stands + " " + placed);
                    // Stopped, the bearing sets down what it turned.
                    helper.setBlock(BEARING.below(), Blocks.AIR);
                })
                .thenWaitUntil(() -> helper.assertTrue(helper.getLevel().getBlockEntity(helper.absolutePos(
                        ON_THE_BEARING)) instanceof TestPressBlockEntity, "the bearing, stopped, sets the press down"))
                .thenIdle(3)
                .thenExecute(() -> {
                    final TestPressBlockEntity set = helper.getBlockEntity(ON_THE_BEARING);
                    helper.assertTrue(set.getInventory().getStackInSlot(0).getCount() == IRON,
                            "it comes down holding its iron, once");
                    int stones = 0;
                    for (final Direction side : Direction.Plane.HORIZONTAL) {
                        stones += helper.getBlockState(ON_THE_BEARING.relative(side)).is(Blocks.STONE) ? 1 : 0;
                    }
                    helper.assertTrue(stones == 1, "the stone lands beside it, as Create lays its own: " + stones);
                    helper.assertTrue(placeholders(helper) == 0, "no placeholder is left in the world");
                    helper.assertTrue(MovingStructures.byId(helper.getLevel(), rider[0].id()) == null
                            && !StructureRides.kept(helper.getLevel(), rider[0].id()),
                            "the structure is gone, and the ride book keeps it no more");
                    helper.assertTrue(helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                            helper.getBounds()).isEmpty(), "and nothing dropped");
                    helper.setBlock(BEARING, Blocks.AIR);
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, batch = BATCH, timeoutTicks = 400)
    public static void ride_aContraptionThatLeavesTakesItsRidersAndBringsThemBack(final GameTestHelper helper) {
        if (!create()) {
            helper.assertFalse(CreateIntegration.meeting(), "without Create the layer is off");
            helper.succeed();
            return;
        }
        loadedPress(helper);
        WithCreate.turning(helper, BEARING);
        final StructureUuid[] id = new StructureUuid[1];
        final CompoundTag[] saved = new CompoundTag[1];
        helper.startSequence()
                .thenWaitUntil(() -> {
                    final MovingStructure rider = rider(helper);
                    helper.assertTrue(rider != null && pressAboard(helper, rider) != null,
                            "the press rides the bearing's contraption");
                    id[0] = rider.id();
                })
                .thenExecute(() -> saved[0] = WithCreate.leave(helper, BEARING))
                .thenIdle(2)
                .thenExecute(() -> {
                    helper.assertTrue(MovingStructures.byId(helper.getLevel(), id[0]) == null,
                            "a contraption leaving the level takes its riders away with it");
                    helper.assertTrue(StructureRides.kept(helper.getLevel(), id[0]),
                            "kept in the ride book while it is away");
                    WithCreate.comeBack(helper, saved[0]);
                })
                .thenWaitUntil(() -> {
                    final MovingStructure back = MovingStructures.byId(helper.getLevel(), id[0]);
                    helper.assertTrue(back != null && back.rides() && pressAboard(helper, back) != null
                            && pressAboard(helper, back).getInventory().getStackInSlot(0).getCount() == IRON,
                            "coming back, it brings the press back, holding its iron");
                })
                .thenExecute(() -> helper.setBlock(BEARING.below(), Blocks.AIR))
                .thenWaitUntil(() -> helper.assertTrue(helper.getLevel().getBlockEntity(helper.absolutePos(
                        ON_THE_BEARING)) instanceof TestPressBlockEntity, "and sets it down as it stops"))
                .thenExecute(() -> helper.setBlock(BEARING, Blocks.AIR))
                .thenSucceed();
    }

    @GameTest(template = ARENA, batch = BATCH, timeoutTicks = 400)
    public static void ride_aContraptionKilledSetsItsRidersDownWhereTheyStand(final GameTestHelper helper) {
        if (!create()) {
            helper.assertFalse(CreateIntegration.meeting(), "without Create the layer is off");
            helper.succeed();
            return;
        }
        loadedPress(helper);
        WithCreate.turning(helper, BEARING);
        final StructureUuid[] id = new StructureUuid[1];
        helper.startSequence()
                .thenWaitUntil(() -> {
                    final MovingStructure rider = rider(helper);
                    helper.assertTrue(rider != null && pressAboard(helper, rider) != null,
                            "the press rides the bearing's contraption");
                    id[0] = rider.id();
                })
                .thenExecute(() -> {
                    // The bearing goes with it, so nothing assembles the press again.
                    WithCreate.kill(helper, BEARING);
                    helper.setBlock(BEARING, Blocks.AIR);
                    helper.setBlock(BEARING.below(), Blocks.AIR);
                })
                .thenWaitUntil(() -> helper.assertTrue(helper.getLevel().getBlockEntity(helper.absolutePos(
                        ON_THE_BEARING)) instanceof TestPressBlockEntity,
                        "the contraption killed, the press is set down where it stood"))
                .thenExecute(() -> {
                    final TestPressBlockEntity set = helper.getBlockEntity(ON_THE_BEARING);
                    helper.assertTrue(set.getInventory().getStackInSlot(0).getCount() == IRON, "holding its iron");
                    helper.assertTrue(MovingStructures.byId(helper.getLevel(), id[0]) == null
                            && !StructureRides.kept(helper.getLevel(), id[0]), "and its structure is gone");
                })
                .thenSucceed();
    }

    /*
     * What steps off the blocks of a structure riding a contraption is the contraption's to carry from then on: the
     * structure lets it go a tick later, though it is still within the structure's box, and hands it none of its
     * speed. Carried by both, a player walking a Create train's deck off a block of the series went twice as fast as
     * the train, and was flung on as they left.
     */
    @GameTest(template = ARENA, batch = BATCH, timeoutTicks = 400)
    public static void ride_whatStepsOffItsBlocksIsLetGoAndHandedNoSpeed(final GameTestHelper helper) {
        if (!create()) {
            helper.assertFalse(CreateIntegration.meeting(), "without Create the layer is off");
            helper.succeed();
            return;
        }
        loadedPress(helper);
        helper.setBlock(GLUED, Blocks.STONE);
        WithCreate.glue(helper, ON_THE_BEARING, GLUED);
        WithCreate.turning(helper, BEARING);
        final MovingStructure[] rider = new MovingStructure[1];
        final Marker[] stood = new Marker[1];
        helper.startSequence()
                .thenWaitUntil(() -> {
                    rider[0] = rider(helper);
                    helper.assertTrue(rider[0] != null && pressAboard(helper, rider[0]) != null,
                            "the press rides the bearing's contraption");
                })
                .thenExecute(() -> stood[0] = steppedOff(helper, rider[0]))
                .thenIdle(OFF_ITS_BLOCKS)
                .thenExecute(() -> {
                    helper.assertTrue(rider[0].worldBox().intersects(stood[0].getBoundingBox()),
                            "it is still within the riding structure's box");
                    helper.assertTrue(StructureFooting.standingOn(stood[0]) == null,
                            "off its blocks for more than a tick, it stands on the riding structure no more");
                    helper.assertTrue(stood[0].getDeltaMovement().lengthSqr() == 0,
                            "and it is handed none of its speed: " + stood[0].getDeltaMovement());
                    stood[0].discard();
                    // Stopped, the bearing sets down what it turned.
                    helper.setBlock(BEARING.below(), Blocks.AIR);
                })
                .thenWaitUntil(() -> helper.assertTrue(helper.getLevel().getBlockEntity(helper.absolutePos(
                        ON_THE_BEARING)) instanceof TestPressBlockEntity, "the bearing, stopped, sets the press down"))
                .thenExecute(() -> helper.setBlock(BEARING, Blocks.AIR))
                .thenSucceed();
    }

    private static boolean create() {
        return "present".equals(System.getProperty("jsc.gametests.create"));
    }

    /*
     * A thing that stood on the press aboard {@code rider} this tick, as the collisions say of a thing resting on it,
     * off the axis the press turns about, and stands on it no more from then on.
     */
    private static Marker steppedOff(final GameTestHelper helper, final MovingStructure rider) {
        final TestPressBlockEntity press = pressAboard(helper, rider);
        final Marker thing = EntityType.MARKER.create(helper.getLevel());
        thing.setPos(MovingStructures.inWorld(helper.getLevel(), Vec3.atCenterOf(press.getBlockPos()))
                .add(OFF_THE_AXIS, 0, 0));
        helper.getLevel().addFreshEntity(thing);
        StructureFooting.stood(thing, rider, press.getBlockPos());
        return thing;
    }

    /* The test press on the bearing's face, holding iron in its first input. */
    private static void loadedPress(final GameTestHelper helper) {
        helper.setBlock(ON_THE_BEARING, TestPress.BLOCK.get());
        final TestPressBlockEntity press = helper.getBlockEntity(ON_THE_BEARING);
        press.getInventory().setStackInSlot(0, new ItemStack(Items.IRON_INGOT, IRON));
    }

    /* The structure riding a contraption round the arena, made and ready; null until there is one. */
    @Nullable
    private static MovingStructure rider(final GameTestHelper helper) {
        for (final IStructureBody body : MovingStructures.near(helper.getLevel(), helper.getBounds().inflate(4))) {
            if (body instanceof MovingStructure structure && structure.rides() && structure.ready()) {
                return structure;
            }
        }
        return null;
    }

    /* The test press among {@code rider}'s blocks in the yard, or null. */
    @Nullable
    private static TestPressBlockEntity pressAboard(final GameTestHelper helper, final MovingStructure rider) {
        final Box box = rider.bounds();
        for (final BlockPos at : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(),
                box.maxZ())) {
            if (helper.getLevel().getBlockEntity(at) instanceof TestPressBlockEntity press) {
                return press;
            }
        }
        return null;
    }

    /* How many placeholders stand in the arena. */
    private static int placeholders(final GameTestHelper helper) {
        final AABB arena = helper.getBounds();
        int count = 0;
        for (final BlockPos at : BlockPos.betweenClosed(BlockPos.containing(arena.minX, arena.minY, arena.minZ),
                BlockPos.containing(arena.maxX - 1, arena.maxY - 1, arena.maxZ - 1))) {
            count += helper.getLevel().getBlockState(at).getBlock() instanceof RidePlaceholderBlock ? 1 : 0;
        }
        return count;
    }

    /* What reaches Create's classes, loaded only when Create is present. */
    private static final class WithCreate {

        private static final ResourceLocation BEARING = ResourceLocation.fromNamespaceAndPath("create",
                "mechanical_bearing");
        private static final ResourceLocation MOTOR = ResourceLocation.fromNamespaceAndPath("create",
                "creative_motor");

        private WithCreate() {
        }

        /* A mechanical bearing at {@code at}, facing up, turned by a creative motor under it. */
        static void turning(final GameTestHelper helper, final BlockPos at) {
            helper.setBlock(at.below(), BuiltInRegistries.BLOCK.get(MOTOR).defaultBlockState()
                    .setValue(BlockStateProperties.FACING, Direction.UP));
            helper.setBlock(at, BuiltInRegistries.BLOCK.get(BEARING).defaultBlockState()
                    .setValue(BlockStateProperties.FACING, Direction.UP));
        }

        /* Glues the blocks at {@code one} and {@code other}, as a player's super glue does. */
        static void glue(final GameTestHelper helper, final BlockPos one, final BlockPos other) {
            final AABB box = new AABB(helper.absolutePos(one)).minmax(new AABB(helper.absolutePos(other)));
            helper.getLevel().addFreshEntity(new SuperGlueEntity(helper.getLevel(), box));
        }

        /* Whether the bearing at {@code at} turns a contraption. */
        static boolean isContraption(final GameTestHelper helper, final BlockPos at) {
            return contraption(helper, at) != null;
        }

        /* What the contraption of the bearing at {@code at} keeps at its own place {@code place}. */
        static BlockState stateAt(final GameTestHelper helper, final BlockPos at, final BlockPos place) {
            final StructureBlockInfo info = blocksOf(helper, at).getBlocks().get(place);
            return info == null ? Blocks.AIR.defaultBlockState() : info.state();
        }

        /* The structure the placeholder at its own place {@code place} names, or null where there is none. */
        @Nullable
        static StructureUuid placeholderAt(final GameTestHelper helper, final BlockPos at, final BlockPos place) {
            final StructureBlockInfo info = blocksOf(helper, at).getBlocks().get(place);
            return info == null || !(info.state().getBlock() instanceof RidePlaceholderBlock) || info.nbt() == null
                    || !info.nbt().hasUUID(RidePlaceholderBlockEntity.STRUCTURE) ? null
                    : new StructureUuid(info.nbt().getUUID(RidePlaceholderBlockEntity.STRUCTURE));
        }

        /* Whether Create mounted a storage of items from the block at its own place {@code place}. */
        static boolean storesAt(final GameTestHelper helper, final BlockPos at, final BlockPos place) {
            return blocksOf(helper, at).getStorage().getAllItemStorages().containsKey(place);
        }

        /* Where the contraption of the bearing at {@code at} places its own place {@code local} now. */
        static Vec3 placed(final GameTestHelper helper, final BlockPos at, final Vec3 local) {
            return contraption(helper, at).toGlobalVector(local, 1f);
        }

        /*
         * The contraption of the bearing at {@code at} leaves the level as its chunk unloads would take it, its save
         * written first as the chunk's would be.
         */
        static CompoundTag leave(final GameTestHelper helper, final BlockPos at) {
            final AbstractContraptionEntity entity = contraption(helper, at);
            final CompoundTag saved = new CompoundTag();
            entity.saveAsPassenger(saved);
            entity.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);
            return saved;
        }

        /* The contraption a save holds comes back into the level, as its chunk loading again brings it. */
        static void comeBack(final GameTestHelper helper, final CompoundTag saved) {
            EntityType.create(saved, helper.getLevel()).ifPresent(helper.getLevel()::addFreshEntity);
        }

        /* The contraption of the bearing at {@code at} is killed, as a command kills it, its blocks with it. */
        static void kill(final GameTestHelper helper, final BlockPos at) {
            contraption(helper, at).kill();
        }

        private static Contraption blocksOf(final GameTestHelper helper, final BlockPos at) {
            return contraption(helper, at).getContraption();
        }

        @Nullable
        private static AbstractContraptionEntity contraption(final GameTestHelper helper, final BlockPos at) {
            final MechanicalBearingBlockEntity bearing = helper.getBlockEntity(at);
            return bearing.getMovedContraption();
        }
    }
}
