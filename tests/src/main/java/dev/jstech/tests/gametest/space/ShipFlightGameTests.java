/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.space;

import com.mojang.authlib.GameProfile;
import dev.jstech.core.dimension.DimensionEffects;
import dev.jstech.core.dimension.RuntimeDimensions;
import dev.jstech.core.jstechseries.persistor.SpacePersistor;
import dev.jstech.core.jstechseries.persistor.SpacePersistorBlockEntity;
import dev.jstech.core.moving.BlockAboard;
import dev.jstech.core.moving.MovingStructure;
import dev.jstech.core.moving.MovingStructures;
import dev.jstech.core.moving.StructureControls;
import dev.jstech.core.moving.StructureFrame;
import dev.jstech.core.moving.StructurePose;
import dev.jstech.core.moving.StructureSeatEntity;
import dev.jstech.core.moving.TowardMotion;
import dev.jstech.core.multiblock.Orientation;
import dev.jstech.core.multiblock.plan.PlanSpot;
import dev.jstech.core.multiblock.plan.PlannedBuild;
import dev.jstech.core.multiblock.shape.IFormedPlaced;
import dev.jstech.core.region.Box;
import dev.jstech.core.region.ChunkLoaders;
import dev.jstech.core.team.Ownership;
import dev.jstech.core.text.GameText;
import dev.jstech.space.api.ShipKits;
import dev.jstech.space.api.ShipPart;
import dev.jstech.space.api.ShipParts;
import dev.jstech.space.api.SpaceWorlds;
import dev.jstech.space.crew.CrewRole;
import dev.jstech.space.crew.ShipConsoleMenu;
import dev.jstech.space.landing.ShipLiftOffs;
import dev.jstech.space.ship.AirReserveEntity;
import dev.jstech.space.ship.ShipDestination;
import dev.jstech.space.ship.ShipDestinations;
import dev.jstech.space.ship.ShipBoost;
import dev.jstech.space.ship.ShipDesign;
import dev.jstech.space.ship.ShipFlight;
import dev.jstech.space.ship.ShipFlightModel;
import dev.jstech.space.ship.ShipGround;
import dev.jstech.space.ship.ShipImpacts;
import dev.jstech.space.ship.ShipLayout;
import dev.jstech.space.ship.ShipReadings;
import dev.jstech.space.ship.ShipSequence;
import dev.jstech.space.ship.ShipKitBlocks;
import dev.jstech.space.ship.SmallShipParts;
import dev.jstech.space.shipyard.ShipyardLayout;
import dev.jstech.space.shipyard.ShipyardPlans;
import dev.jstech.space.shipyard.ShipyardStructure;
import dev.jstech.space.shipyard.ShipyardTerminalBlockEntity;
import dev.jstech.space.universe.SolarBody;
import dev.jstech.space.universe.SolarSystemWorlds;
import dev.jstech.space.universe.SpaceClimbs;
import dev.jstech.space.universe.SphereMap;
import dev.jstech.space.universe.StarSystems;
import dev.jstech.space.universe.SystemLayout;
import dev.jstech.space.universe.SystemSpaces;
import dev.jstech.testkit.gametest.GameTestPlayers;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.space.TestShipyards;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.jetbrains.annotations.Nullable;

/**
 * A small ship let go from its dock flies as a moving structure: its pilot seat is its helm; taken up, it goes along
 * its nose as its pilot opens its throttle, and turns and pitches its nose up to climb as they hold those controls; it
 * weighs what its parts weigh; fast enough, its wings hold it up, and too slow, nobody at the helm, it sinks onto the
 * land under it and rests there; its boost takes it past its cruise across an empty stretch; parked, it stays where it
 * is; what works on the ground works aboard, a furnace set down in its quarters smelting; a Space Persistor set
 * down aboard keeps it loaded; and pitched up over the build limit it climbs on into space, its pilot at its helm
 * across the line, breathing its cockpit's air there.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ShipFlightGameTests {

    private static final String ARENA = "shipyard";
    private static final String BATCH = "jsspace_ship_flight";
    /*
     * The ticks a test of a ship let go from its dock has at most: its yard's chunks load at the disk's pace while the
     * test server's ticks run unbounded, which a loaded runner draws out far past the second it takes alone.
     */
    private static final int YARD_LOADS = 1200;
    /*
     * How long a test whose ship is built, let go and then watched a while may take, in ticks: the test server runs
     * its ticks as fast as it can while the land its ship's yard stands in loads at its own pace, slower on a busy
     * machine, so the ticks it waits on the yard are not the test's to count.
     */
    private static final int WITH_ITS_YARD_LOADING = 1200;
    /* The pattern's lowest corner, the pit floor's west front corner, a ground of stone under it. */
    private static final BlockPos CORNER = new BlockPos(1, 2, 1);
    /* How long the pilot holds a control, how long a ship is watched at rest and boosted, in ticks. */
    private static final int HELD = 30;
    private static final int PARKED = 100;
    private static final int BOOSTED = 20;
    /* How fast a ship hovering still goes at the most, in metres a second; boosted a second it goes ten times that. */
    private static final double AT_REST = 1;
    /*
     * How high over its cradle a ship is set hovering, in blocks, within reach of its way down; how long it is let
     * settle there, how long its way down takes at the most, in ticks, and how near its height its way up ends.
     */
    private static final double OVER_THE_CRADLE = 20;
    private static final int SETTLING = 5;
    private static final long SET_DOWN_WITHIN = 100;
    private static final double ROSE_CLOSE = 1;
    /*
     * How far north of the dock the land is kept loaded, in chunks, as a pilot aboard keeps the land round them, and
     * how far west for a ship that turns and for one that flies straight: the ship flies out of the arena, which alone
     * is kept loaded for a test.
     */
    private static final int FLOWN_CHUNKS = 5;
    private static final int TURNING_WEST = 5;
    private static final int STRAIGHT_WEST = 1;
    /* The tickets each test keeps its land by, and how far each reaches: two keeps its chunk ticking. */
    private static final TicketType<BlockPos> LAND = TicketType.create("jstests_ship_flight", Vec3i::compareTo);
    private static final int TICKING = 2;
    /*
     * How far a ship goes along its nose with its throttle held that long, at least, in blocks: from a hover, its
     * nozzles holding it up take part of its thrust.
     */
    private static final double FLOWN = 6;
    private static final double STILL = 1.0e-6;
    /*
     * How high a ship is taken up to fly, clear of any test's blocks round it, and let go over its cradle to sink,
     * below its dock's crane, in blocks.
     */
    private static final double HIGH = 80;
    private static final double LOW = 2;
    /*
     * Looping: how near straight up its nose comes on the way, and how low it points once over the top, as the up
     * part of a unit way; how upright it stands again, righted.
     */
    private static final double STRAIGHT_UP = 0.98;
    private static final double OVER_THE_TOP = 0.3;
    private static final double RIGHTED = 0.9;
    /*
     * How far over its pattern's lowest corner the sky a ship flies in is cleared from, in blocks: over the dock's
     * fifteen layers and its crane; a chunk's width.
     */
    private static final int OVER_THE_DOCKS = 20;
    private static final int CHUNK = 16;
    /* A cruise at half again its stall at sea level, and its full cruise in the air, in metres a second. */
    private static final double CRUISE = 30;
    private static final double CRUISING = 40;
    /* The test ship's mass, its eleven parts' sum, in kilograms; what its delta wings hold, in newtons. */
    private static final double SHIP_KILOGRAMS = 39_600;
    /*
     * How near its physics' mass comes to its parts': each block carries the mean of its kind's shares across the parts
     * it stands in; how long the test's grip holds it, in ticks; half a block.
     */
    private static final double PARTS_WEIGHT = 0.15;
    private static final int GRIPPED = 40;
    private static final double HALF = 0.5;
    /* How many names a lift-off's pilot takes in turn, run after run, by the game's time: a name fits in 16 letters. */
    private static final long RUN_NAMES = 1_000_000_000L;
    private static final double DELTA_NEWTONS = 400_000;
    /* How long its pilot holds up to rise, and it hovers, and holds forward on the land, in ticks. */
    private static final int RISING = 50;
    /*
     * The game's midnight, in ticks of its day; how near a sleeper lies to their bunk's floor's middle, a bed's height
     * and a little; how near it they stand up, a step round it.
     */
    private static final long MIDNIGHT = 18_000;
    private static final double IN_ITS_BUNK = 1;
    private static final double BESIDE_ITS_BUNK = 2.5;
    /* How near the ship's middle line its pilot sits, in blocks across. */
    private static final double ON_THE_LINE = 0.05;
    private static final int HOVERED = 20;
    private static final int ROLLED = 10;
    /*
     * How long its pilot holds up under its dock's crane, in ticks: past its climb to the crane's bridge, pressing up
     * against it a while; how high over a ship what stands over it is looked for, and how far it flies on out of its
     * dock's front at least, in blocks.
     */
    private static final int UNDER_THE_BRIDGE = 200;
    private static final int OVERHEAD = 16;
    /* How fast a ship meets what is over it in the test of where it is holed, in blocks a second: two holes. */
    private static final double UP_HIT = 14;
    /* How fast a ship crashes in the test of its burst, in blocks a second: past what its crew stand. */
    private static final double HARD_HIT = 40;
    /* How far a ship turning leans at least, in the test of its bank, and how near level it comes back, in degrees. */
    private static final double LEANS = 15;
    private static final double LEVEL_WITHIN = 3;
    /* How far a hovering ship may drift up or down, and roll on wheels at least, in blocks; its nozzles, in degrees. */
    private static final double HOVER_DRIFT = 0.05;
    private static final double ROLLS = 0.3;
    private static final int HOVER_NOZZLES = 45;
    /*
     * How far under the line to space a climbing ship is put, in blocks; how far its nose is pitched up, in degrees;
     * how long it is watched across the line, in ticks; how far open its throttle stays, its pilot's hold carried.
     */
    private static final int UNDER_THE_LINE = 80;
    /*
     * How far east of the dock its pilot last took off from, in blocks; how far north of it a place stands that the
     * console does not offer; and how far under the floor of the low orbits the ship is set, to come down.
     */
    private static final int HOME_EAST = 200;
    private static final int UNOFFERED = 7;
    private static final int UNDER_THE_FLOOR = 2;
    /* How far off the Moon's middle, in blocks, a ship comes down over it: as the one seen to dive on through it. */
    private static final double OFF_THE_MOONS_MIDDLE = 538;
    /* How far it dives under the floor at most, in blocks, and how fast, in blocks a second. */
    private static final double DIVES = 20_000;
    private static final double DIVING = 200;
    /* How long a ship hovers burning its reactor's deuterium, in ticks: past a thousandth of a load, the least told. */
    private static final int BURNING = 320;
    private static final double CLIMBING_PITCH = 60;
    private static final int CROSSED = 10;
    /* More places than the server sends a pilot to on the way up: joining, sitting, crossing into space. */
    private static final int TELEPORTS = 16;
    private static final double HELD_OPEN = 0.95;
    private static final ShipDesign LEGS_SHIP = new ShipDesign("JS-04", List.of(part("orbiter_cockpit"),
            part("airlock"), part("quarters"), part("workshop"), part("reactor_flush")), List.of(part("twin_bells"),
            part("side_intakes"), part("blended_delta"), part("twin_canted_fins"), part("blisters"), part("legs")));
    private static final ShipDesign SHIP = new ShipDesign("JS-02", List.of(part("orbiter_cockpit"), part("airlock"),
            part("quarters"), part("workshop"), part("reactor_flush")), List.of(part("twin_bells"),
            part("side_intakes"), part("blended_delta"), part("twin_canted_fins"), part("blisters"), part("wheels")));
    /* The same ship with no thrusters; what its blisters hold up, in newtons; a height over a world's land. */
    private static final ShipDesign NO_THRUSTERS = new ShipDesign("JS-03", List.of(part("orbiter_cockpit"),
            part("airlock"), part("quarters"), part("workshop"), part("reactor_flush")), List.of(part("twin_bells"),
            part("side_intakes"), part("blended_delta"), part("twin_canted_fins"), part("wheels")));
    private static final double BLISTERS_NEWTONS = 240_000;
    private static final double OVER_THE_LAND = 100;

    private ShipFlightGameTests() {
    }

    @GameTest(template = ARENA, batch = BATCH)
    public static void thrusters_holdTheShipWhereThereIsNoAirAndWithoutThemItHoversOnlyInAir(
            final GameTestHelper helper) {
        final Map<ResourceLocation, ShipPart> parts = ShipParts.all(helper.getLevel());
        final ShipFlightModel.Performance with = ShipFlight.performance(SHIP, parts);
        final ShipFlightModel.Performance without = ShipFlight.performance(NO_THRUSTERS, parts);
        helper.assertTrue(with.thrusters() == BLISTERS_NEWTONS && without.thrusters() == 0,
                "its blisters hold up what theirs do: " + with.thrusters());
        final ServerLevel moon = world(helper, SolarSystemWorlds.MOON);
        final ServerLevel mars = world(helper, SolarSystemWorlds.MARS);
        helper.assertTrue(ShipFlight.hoversAt(moon, OVER_THE_LAND, with) && ShipFlight.hoversAt(mars,
                OVER_THE_LAND, with), "with thrusters it hovers on the Moon and in Mars' thin air");
        helper.assertFalse(ShipFlight.hoversAt(moon, OVER_THE_LAND, without) || ShipFlight.hoversAt(mars,
                OVER_THE_LAND, without), "with none it hovers on neither");
        helper.assertTrue(ShipFlight.hoversAt(helper.getLevel(), OVER_THE_LAND, without),
                "in the overworld's air its nozzles hold it up");
        helper.succeed();
    }

    @GameTest(template = ARENA, batch = BATCH, timeoutTicks = WITH_ITS_YARD_LOADING)
    public static void flight_theShipFliesAlongItsNoseTurnsAndClimbsAsItsPilotHolds(final GameTestHelper helper) {
        final MovingStructure[] ship = new MovingStructure[1];
        final StructurePose[] from = new StructurePose[1];
        final GameTestSequence sequence = flying(helper, ship, TURNING_WEST).thenExecute(() -> {
            final BlockPos seat = aboard(helper, ship[0], plan(helper).where(spot(helper,
                    ShipKitBlocks.PILOT_SEAT.getId())));
            helper.assertTrue(BlockAboard.at(helper.getLevel(), seat).seat().orElseThrow().helm(), "its pilot"
                    + " seat is its helm");
            aloft(ship[0], HIGH);
            from[0] = ship[0].pose();
        });
        holdTill(helper, sequence, ship, StructureControls.ControlAxis.FORWARD, () -> {
            final StructurePose now = ship[0].pose();
            helper.assertTrue(from[0].z() - now.z() > FLOWN && Math.abs(now.x() - from[0].x()) < 1, "it flies"
                    + " north along its nose: " + (from[0].z() - now.z()) + " blocks");
        }).thenExecute(() -> from[0] = ship[0].pose());
        holdTill(helper, sequence, ship, StructureControls.ControlAxis.LEFT, () -> helper.assertTrue(
                Math.abs(ship[0].pose().yawDegrees() - from[0].yawDegrees()) > 1, "it turns as its pilot holds left"))
                .thenExecute(() -> from[0] = ship[0].pose());
        holdTill(helper, sequence, ship, StructureControls.ControlAxis.UP, () -> helper.assertTrue(
                ship[0].pose().y() > from[0].y() + 1, "it pitches its nose up and climbs as its pilot holds up"))
                .thenExecute(() -> {
                    MovingStructures.takeAway(ship[0]);
                    keep(helper, false, TURNING_WEST);
                })
                .thenSucceed();
    }

    /*
     * Its nose held up goes on up past straight up and over the top, the ship upside down heading back the way it
     * came, as far as its pilot holds it; let go there, it rights itself and flies on level. Its pitch has no stop.
     */
    @GameTest(template = ARENA, batch = BATCH, timeoutTicks = WITH_ITS_YARD_LOADING)
    public static void flight_heldUpItsNoseGoesOverTheTopAndLetGoItRightsItself(final GameTestHelper helper) {
        final MovingStructure[] ship = new MovingStructure[1];
        final boolean[] straightUp = {false};
        final GameTestSequence sequence = flying(helper, ship, TURNING_WEST).thenExecute(() -> {
            aloft(ship[0], HIGH);
            MovingStructures.move(ship[0], ((ShipFlight) ship[0].motion()).with(new ShipFlightModel.State(CRUISING,
                    0, 1, 0, 0)));
        });
        holdTill(helper, sequence, ship, StructureControls.ControlAxis.UP, () -> {
            final double[] nose = ((ShipFlight) ship[0].motion()).noseIn(ship[0].frame());
            straightUp[0] |= nose[1] > STRAIGHT_UP;
            helper.assertTrue(straightUp[0] && nose[2] > 0 && nose[1] < OVER_THE_TOP, "held up, its nose goes past"
                    + " straight up and over the top, back the way it came: " + nose[0] + ", " + nose[1] + ", "
                    + nose[2] + (straightUp[0] ? ", straight up on the way" : ""));
        });
        cruiseTill(helper, sequence, ship, () -> helper.assertTrue(ship[0].frame().turnY(0, 1, 0) > RIGHTED,
                "let go upside down, it rights itself: its up " + ship[0].frame().turnY(0, 1, 0)))
                .thenExecute(() -> {
                    MovingStructures.takeAway(ship[0]);
                    keep(helper, false, TURNING_WEST);
                })
                .thenSucceed();
    }

    /*
     * A ship let go to its physics, as the physics tool's grip lets it go, weighs what its parts weigh, as it does in
     * flight: its blocks carry its parts' masses, not a stone's.
     */
    @GameTest(template = ARENA, batch = BATCH, timeoutTicks = WITH_ITS_YARD_LOADING)
    public static void physics_aShipWeighsWhatItsPartsWeigh(final GameTestHelper helper) {
        final MovingStructure[] ship = new MovingStructure[1];
        flying(helper, ship, STRAIGHT_WEST).thenExecute(() -> {
            final Box box = ship[0].bounds();
            final Vec3 middle = new Vec3((box.minX() + box.maxX()) / 2.0 + HALF, (box.minY() + box.maxY()) / 2.0 + HALF,
                    (box.minZ() + box.maxZ()) / 2.0 + HALF);
            MovingStructures.hold(ship[0], middle, MovingStructures.toWorld(ship[0], middle),
                    helper.getLevel().getGameTime() + GRIPPED);
        }).thenWaitUntil(() -> helper.assertTrue(ship[0].physics() != null && ship[0].physics().mass() > 0,
                "its physics weighs it")).thenExecute(() -> {
                    final double mass = ship[0].physics().mass();
                    helper.assertTrue(Math.abs(mass - SHIP_KILOGRAMS) <= SHIP_KILOGRAMS * PARTS_WEIGHT,
                            "it weighs " + mass + " kg, its parts " + SHIP_KILOGRAMS);
                    MovingStructures.takeAway(ship[0]);
                    keep(helper, false, STRAIGHT_WEST);
                }).thenSucceed();
    }

    @GameTest(template = ARENA, batch = BATCH, timeoutTicks = YARD_LOADS)
    public static void flight_fastItsWingsHoldItUpAndTooSlowItSinksOntoTheLand(final GameTestHelper helper) {
        final MovingStructure[] ship = new MovingStructure[1];
        final StructurePose[] from = new StructurePose[2];
        final GameTestSequence sequence = flying(helper, ship, STRAIGHT_WEST).thenExecute(() -> {
            final ShipFlight flight = (ShipFlight) ship[0].motion();
            helper.assertTrue(flight.ship().equals(ShipFlight.performance(SHIP, ShipParts.all(helper.getLevel())))
                            && Math.abs(flight.ship().mass() - SHIP_KILOGRAMS) < 1
                            && flight.ship().wing() == DELTA_NEWTONS,
                    "it weighs what its parts weigh and its delta wings hold what theirs do: " + flight.ship());
            from[0] = ship[0].pose();
            aloft(ship[0], HIGH);
            // Flying at 30 m/s, half again its stall in this air, its throttle where its pilot left it.
            MovingStructures.move(ship[0], flight.with(new ShipFlightModel.State(CRUISE, 0, CRUISE / CRUISING, 0,
                    0)));
        });
        cruise(helper, sequence, ship, HELD).thenExecute(() -> {
            // What it flew through says why it sank, if it did: its speed and sink, how far west it got, what it met.
            helper.assertTrue(ship[0].pose().y() > from[0].y() + HIGH - 1, "fast enough, its wings hold it up: "
                    + (ship[0].pose().y() - from[0].y()) + " over where it stood, " + (from[0].x() - ship[0].pose().x())
                    + " flown west, " + ((ShipFlight) ship[0].motion()).state() + ", "
                    + ShipGround.meet(helper.getLevel(), ship[0], ship[0].frame()));
            final ShipReadings shown = console(helper, ship[0]).flight();
            // A stop seen once only on CI: the message says what the flight was and what it met, to find it by.
            helper.assertTrue(!shown.gearDown() && !shown.lifting() && shown.nozzles() == 0 && shown.speed() > 1,
                    "its console shows it flying on its wings, high, its gear up and its nozzles back: " + shown
                            + "; flight " + ((ShipFlight) ship[0].motion()).state() + ", "
                            + (from[0].x() - ship[0].pose().x()) + " flown west, met "
                            + ShipGround.meet(helper.getLevel(), ship[0], ship[0].frame()));
        })
                .thenExecute(() -> {
                    // Back over its dock, a little over its cradle, nobody at the helm, at rest: it sinks onto it.
                    final StructurePose now = ship[0].pose();
                    ship[0].teleport(now.movedTo(from[0].x(), from[0].y() + LOW, from[0].z()));
                    final ShipFlight flight = (ShipFlight) ship[0].motion();
                    MovingStructures.move(ship[0], flight.with(ShipFlightModel.State.RESTING));
                })
                .thenWaitUntil(() -> {
                    final StructurePose now = ship[0].pose();
                    final boolean resting = now.distanceTo(from[1] == null ? now : from[1]) < STILL
                            && ((ShipFlight) ship[0].motion()).state().sink() == 0
                            && ShipGround.meet(helper.getLevel(), ship[0], ship[0].frame()).touching();
                    from[1] = now;
                    helper.assertTrue(resting && now.y() < from[0].y() + LOW - 1, "too slow, it sinks onto its"
                            + " dock's cradle and rests there: " + (now.y() - from[0].y()) + " over where it stood");
                })
                .thenExecute(() -> {
                    MovingStructures.takeAway(ship[0]);
                    keep(helper, false, STRAIGHT_WEST);
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, batch = BATCH, timeoutTicks = YARD_LOADS)
    public static void flight_theBoostTakesItPastItsCruiseAcrossAnEmptyStretch(final GameTestHelper helper) {
        final MovingStructure[] ship = new MovingStructure[1];
        final GameTestSequence sequence = flying(helper, ship, STRAIGHT_WEST).thenExecute(() -> {
            aloft(ship[0], HIGH);
            final ShipFlight flight = (ShipFlight) ship[0].motion();
            MovingStructures.move(ship[0], flight.with(new ShipFlightModel.State(CRUISING, 0, 1, 0, 0)));
        });
        boost(helper, sequence, ship, BOOSTED).thenExecute(() -> {
            final ShipFlightModel.State now = ((ShipFlight) ship[0].motion()).state();
            final ShipReadings shown = console(helper, ship[0]).flight();
            helper.assertTrue(now.speed() > CRUISING + 1 && shown.boosting() && shown.boost() > 0, "boosted over an"
                    + " empty stretch, it goes past its cruise, its console showing how far into the boost: " + now
                    + ", " + shown);
        }).thenExecute(() -> {
            MovingStructures.takeAway(ship[0]);
            keep(helper, false, STRAIGHT_WEST);
        }).thenSucceed();
    }

    @GameTest(template = ARENA, batch = BATCH, timeoutTicks = YARD_LOADS)
    public static void flight_itRisesStraightOffItsCradleHoversAndComesBackDown(final GameTestHelper helper) {
        final MovingStructure[] ship = new MovingStructure[1];
        final StructurePose[] from = new StructurePose[2];
        final GameTestSequence sequence = letGo(helper, ship, SHIP).thenExecute(() -> from[0] = ship[0].pose());
        holdTill(helper, sequence, ship, StructureControls.ControlAxis.UP, () -> {
            final StructurePose now = ship[0].pose();
            helper.assertTrue(now.y() > from[0].y() + 1 && Math.abs(now.x() - from[0].x()) < STILL
                    && Math.abs(now.z() - from[0].z()) < STILL && now.angleTo(from[0]) < STILL, "held up, it rises"
                    + " straight off its cradle, level: " + (now.y() - from[0].y()) + " blocks");
        });
        cruise(helper, sequence, ship, HOVERED).thenExecute(() -> from[1] = ship[0].pose());
        cruise(helper, sequence, ship, HOVERED).thenExecute(() -> {
            helper.assertTrue(Math.abs(ship[0].pose().y() - from[1].y()) < HOVER_DRIFT, "let go of up, it hovers"
                    + " where it is: " + (ship[0].pose().y() - from[1].y()));
            final ShipReadings shown = console(helper, ship[0]).flight();
            helper.assertTrue(shown.lifting() && shown.nozzles() > HOVER_NOZZLES && shown.gearDown()
                    == shown.altitude() < ShipFlightModel.GEAR_HEIGHT, "its console shows its nozzles turned down"
                    + " holding it, its gear down only near the land: " + shown);
        });
        hold(helper, sequence, ship, StructureControls.ControlAxis.DOWN, RISING * 2).thenWaitUntil(() -> {
            pilot(helper, ship[0], Map.of(StructureControls.ControlAxis.DOWN, 1F));
            helper.assertTrue(((ShipFlight) ship[0].motion()).grounded() && ship[0].pose().y() < from[1].y() - 1,
                    "held down, it comes back down onto its cradle");
        }).thenExecute(() -> MovingStructures.takeAway(ship[0])).thenSucceed();
    }

    /*
     * Let go in its dock, its pilot at the helm holding UP: it lifts off its cradle, and the place under its middle
     * there is where its pilot last took off from in this world, kept for their HUD's way home. The pilot is named
     * afresh each run, so a place kept from an earlier run in the same world is not taken for this one.
     */
    @GameTest(template = ARENA, batch = BATCH, timeoutTicks = YARD_LOADS)
    public static void liftOff_notesWhereItsPilotTookOffFrom(final GameTestHelper helper) {
        final MovingStructure[] ship = new MovingStructure[1];
        final ServerPlayer[] pilot = new ServerPlayer[1];
        final AABB[] standing = new AABB[1];
        final GameTestSequence sequence = letGo(helper, ship, SHIP).thenWaitUntil(() -> helper.assertTrue(
                ((ShipFlight) ship[0].motion()).grounded(), "the ship let go stands on its cradle"))
                .thenExecute(() -> {
                    final BlockPos seat = aboard(helper, ship[0], plan(helper).where(spot(helper,
                            ShipKitBlocks.PILOT_SEAT.getId())));
                    pilot[0] = GameTestPlayers.connected(helper, "jst-up-" + helper.getLevel().getGameTime()
                            % RUN_NAMES);
                    helper.assertTrue(MovingStructures.sit(pilot[0], seat), "the pilot sits at its helm");
                    helper.assertTrue(ShipLiftOffs.of(pilot[0], helper.getLevel().dimension()).isEmpty(),
                            "the pilot has taken off from nowhere in this world yet");
                    standing[0] = ship[0].worldBox();
                });
        holdTill(helper, sequence, ship, StructureControls.ControlAxis.UP, () -> helper.assertTrue(
                !((ShipFlight) ship[0].motion()).grounded() && ShipLiftOffs.of(pilot[0], helper.getLevel()
                        .dimension()).isPresent(), "lifted off its cradle, the place its pilot took off from is noted"))
                .thenExecute(() -> {
                    final BlockPos place = ShipLiftOffs.of(pilot[0], helper.getLevel().dimension()).orElseThrow();
                    final Vec3 middle = standing[0].getCenter();
                    helper.assertTrue(Math.abs(place.getX() + HALF - middle.x) <= 1 && Math.abs(place.getZ() + HALF
                            - middle.z) <= 1 && Math.abs(place.getY() - standing[0].minY) <= 1, "it is the place"
                            + " under the ship's middle where it stood: " + place + " under " + standing[0]);
                })
                .thenExecute(() -> {
                    GameTestPlayers.leave(pilot[0]);
                    MovingStructures.takeAway(ship[0]);
                })
                .thenSucceed();
    }

    /*
     * Let go in its dock, its pilot holding UP long: it rises off its cradle to the crane's bridge over the bay and
     * stops under it, never past it, the bridge never in its hull and not one of its blocks holed for pressing up
     * against it.
     */
    @GameTest(template = ARENA, batch = BATCH, timeoutTicks = YARD_LOADS + 300)
    public static void flight_heldUpUnderTheCranesBridgeItStopsUnderItWhole(final GameTestHelper helper) {
        final MovingStructure[] ship = new MovingStructure[1];
        final int[] blocks = new int[1];
        final double[] bridge = new double[1];
        final StructurePose[] from = new StructurePose[1];
        final GameTestSequence sequence = letGo(helper, ship, SHIP).thenExecute(() -> {
            from[0] = ship[0].pose();
            blocks[0] = blocksOf(helper, ship[0]);
            bridge[0] = overhead(helper, ship[0]);
            helper.assertTrue(bridge[0] < Double.POSITIVE_INFINITY, "the crane's bridge stands over the ship");
        });
        hold(helper, sequence, ship, StructureControls.ControlAxis.UP, UNDER_THE_BRIDGE).thenExecute(() -> {
            final StructurePose now = ship[0].pose();
            helper.assertTrue(now.y() > from[0].y() + 1 && ship[0].worldBox().minY < bridge[0], "held up, it rises"
                    + " off its cradle to the crane's bridge, never past it: " + (now.y() - from[0].y()) + " blocks");
            helper.assertFalse(ShipGround.meet(helper.getLevel(), ship[0], ship[0].frame()).blocked(),
                    "the bridge is never in its hull");
            helper.assertTrue(blocksOf(helper, ship[0]) == blocks[0], "pressed up against it, none of its blocks is"
                    + " holed: " + blocksOf(helper, ship[0]) + " of " + blocks[0]);
            MovingStructures.takeAway(ship[0]);
        }).thenSucceed();
    }

    /*
     * Let go in its dock, then meeting what is over it going up, fast enough to be holed twice: the two blocks holed
     * are its topmost, what met it, never its feet.
     */
    @GameTest(template = ARENA, batch = BATCH, timeoutTicks = YARD_LOADS)
    public static void impact_goingUpItsTopIsHoledNotItsFeet(final GameTestHelper helper) {
        final MovingStructure[] ship = new MovingStructure[1];
        final Set<BlockPos> before = new HashSet<>();
        letGo(helper, ship, SHIP).thenExecute(() -> {
            before.addAll(standing(helper, ship[0]));
            ShipImpacts.met(helper.getLevel(), ship[0], UP_HIT, 0, 1, 0);
        }).thenExecuteAfter(2, () -> {
            final Set<BlockPos> after = standing(helper, ship[0]);
            final List<BlockPos> holed = before.stream().filter(at -> !after.contains(at)).toList();
            final double lowestHoled = holed.stream().mapToDouble(at -> height(ship[0], at)).min().orElse(0);
            final double highestLeft = after.stream().mapToDouble(at -> height(ship[0], at)).max().orElse(0);
            helper.assertTrue(holed.size() == ShipImpacts.holes(UP_HIT) && lowestHoled >= highestLeft, "met going up,"
                    + " its " + ShipImpacts.holes(UP_HIT) + " topmost blocks are holed: " + holed.size() + " holed, the"
                    + " lowest at " + lowestHoled + ", the highest left at " + highestLeft);
            MovingStructures.takeAway(ship[0]);
        }).thenSucceed();
    }

    /* Turning, it banks into the turn, as a craft leans into its turns, and levels again as the turn falls away. */
    @GameTest(template = ARENA, batch = BATCH, timeoutTicks = WITH_ITS_YARD_LOADING)
    public static void bank_turningItBanksIntoTheTurnAndLevelsAsItLetsGo(final GameTestHelper helper) {
        final MovingStructure[] ship = new MovingStructure[1];
        final GameTestSequence sequence = flying(helper, ship, STRAIGHT_WEST).thenExecute(() -> {
            aloft(ship[0], HIGH);
            final ShipFlight flight = (ShipFlight) ship[0].motion();
            MovingStructures.move(ship[0], flight.with(new ShipFlightModel.State(CRUISE, 0, CRUISE / CRUISING, 0,
                    0)));
        });
        // Waited for, not counted in ticks: a ship waiting out a tick the land ahead is not going in holds its pose.
        holdTill(helper, sequence, ship, StructureControls.ControlAxis.LEFT, () -> helper.assertTrue(
                bank(ship[0]) > LEANS, "turning left it banks left: " + bank(ship[0]) + " degrees"));
        cruiseTill(helper, sequence, ship, () -> helper.assertTrue(Math.abs(bank(ship[0])) < LEVEL_WITHIN,
                "let go, it levels: " + bank(ship[0]) + " degrees")).thenExecute(() -> {
                    MovingStructures.takeAway(ship[0]);
                    keep(helper, false, STRAIGHT_WEST);
                }).thenSucceed();
    }

    /* A crash hard enough to hurt its crew bursts where the ship is seen in the world, not where its blocks lie. */
    @GameTest(template = ARENA, batch = BATCH, timeoutTicks = YARD_LOADS)
    public static void impact_aHardCrashBurstsWhereTheShipIsSeen(final GameTestHelper helper) {
        final MovingStructure[] ship = new MovingStructure[1];
        final Bursts bursts = new Bursts();
        letGo(helper, ship, SHIP).thenExecute(() -> {
            NeoForge.EVENT_BUS.addListener(bursts);
            ShipImpacts.met(helper.getLevel(), ship[0], HARD_HIT, 0, -1, 0);
        }).thenExecuteAfter(2, () -> {
            NeoForge.EVENT_BUS.unregister(bursts);
            final AABB seen = ship[0].worldBox().inflate(2);
            helper.assertTrue(bursts.at.stream().anyMatch(seen::contains), "a hard crash bursts where the ship is "
                    + "seen: " + bursts.at + " for " + seen);
            MovingStructures.takeAway(ship[0]);
        }).thenSucceed();
    }

    /*
     * On feet, hovering near the land, DOWN held a moment: it comes down by itself onto the land under it, slowing as
     * it nears it, its pilot holding UP meanwhile for nothing, and stands there whole, at rest, in about four seconds.
     */
    @GameTest(template = ARENA, batch = BATCH, timeoutTicks = YARD_LOADS)
    public static void sequence_onFeetDownNearTheLandSetsItDownByItselfWhole(final GameTestHelper helper) {
        final MovingStructure[] ship = new MovingStructure[1];
        final int[] blocks = new int[1];
        final long[] began = new long[1];
        final GameTestSequence sequence = letGo(helper, ship, LEGS_SHIP).thenExecute(() -> {
            aloft(ship[0], OVER_THE_CRADLE);
            MovingStructures.move(ship[0], ((ShipFlight) ship[0].motion()).with(ShipFlightModel.State.RESTING));
        });
        cruise(helper, sequence, ship, SETTLING).thenExecute(() -> blocks[0] = blocksOf(helper, ship[0]));
        hold(helper, sequence, ship, StructureControls.ControlAxis.DOWN, 1).thenWaitUntil(() -> helper.assertTrue(
                ((ShipFlight) ship[0].motion()).sequence().map(ShipSequence::landing).orElse(false),
                "DOWN held near the land, it begins its way down: " + ship[0].motion()))
                .thenExecute(() -> began[0] = helper.getLevel().getGameTime())
                .thenWaitUntil(() -> {
                    pilot(helper, ship[0], Map.of(StructureControls.ControlAxis.UP, 1F));
                    final ShipFlight flight = (ShipFlight) ship[0].motion();
                    helper.assertTrue(flight.grounded() && flight.sequence().isEmpty(), "it comes down by itself,"
                            + " its keys doing nothing, and stands: " + flight);
                })
                .thenExecute(() -> {
                    final long took = helper.getLevel().getGameTime() - began[0];
                    helper.assertTrue(took <= SET_DOWN_WITHIN, "in about four seconds: " + took + " ticks");
                    helper.assertTrue(blocksOf(helper, ship[0]) == blocks[0], "whole, nothing holed: "
                            + blocksOf(helper, ship[0]) + " blocks of " + blocks[0]);
                    MovingStructures.takeAway(ship[0]);
                })
                .thenSucceed();
    }

    /*
     * On feet, standing where it set down over the dock, the sky clear over it, UP held a moment: it goes straight up
     * by itself, its pilot holding DOWN meanwhile for nothing, its gear folded away, and in about three seconds hovers
     * there, the helm its pilot's again.
     */
    @GameTest(template = ARENA, batch = BATCH, timeoutTicks = YARD_LOADS + 200)
    public static void sequence_onFeetUpStandingLiftsItOffByItselfAndHandsTheHelmBack(final GameTestHelper helper) {
        final MovingStructure[] ship = new MovingStructure[1];
        final StructurePose[] from = new StructurePose[2];
        final GameTestSequence sequence = letGo(helper, ship, LEGS_SHIP).thenExecute(() -> {
            aloft(ship[0], OVER_THE_CRADLE);
            MovingStructures.move(ship[0], ((ShipFlight) ship[0].motion()).with(ShipFlightModel.State.RESTING));
        });
        cruise(helper, sequence, ship, SETTLING);
        hold(helper, sequence, ship, StructureControls.ControlAxis.DOWN, 1).thenWaitUntil(() -> helper.assertTrue(
                ((ShipFlight) ship[0].motion()).sequence().isPresent(), "DOWN held, it begins its way down"))
                .thenWaitUntil(() -> {
                    final ShipFlight flight = (ShipFlight) ship[0].motion();
                    helper.assertTrue(flight.grounded() && flight.sequence().isEmpty(), "set down over the dock: "
                            + flight);
                })
                .thenExecute(() -> from[0] = ship[0].pose());
        hold(helper, sequence, ship, StructureControls.ControlAxis.UP, 1).thenWaitUntil(() -> helper.assertTrue(
                ((ShipFlight) ship[0].motion()).sequence().map(going -> !going.landing()).orElse(false),
                "UP held standing, it begins its way up: " + ship[0].motion()));
        // DOWN held on its way up does nothing; let go before it is over, else, near the land, it would set it down.
        hold(helper, sequence, ship, StructureControls.ControlAxis.DOWN, HELD).thenWaitUntil(() -> {
            pilot(helper, ship[0], Map.of());
            helper.assertTrue(((ShipFlight) ship[0].motion()).sequence().isEmpty(), "it goes up by itself, its keys"
                    + " doing nothing");
        }).thenExecute(() -> {
            final ShipFlight flight = (ShipFlight) ship[0].motion();
            final double rose = ship[0].pose().y() - from[0].y();
            helper.assertTrue(!flight.grounded() && Math.abs(rose - ShipSequence.RISES) < ROSE_CLOSE, "straight up its"
                    + " height off the land: " + rose + " blocks");
            helper.assertTrue(!console(helper, ship[0]).flight().gearDown(), "its gear folded away");
            from[1] = ship[0].pose();
        });
        cruise(helper, sequence, ship, HOVERED).thenExecute(() -> {
            helper.assertTrue(Math.abs(ship[0].pose().y() - from[1].y()) < HOVER_DRIFT, "the helm its pilot's again,"
                    + " holding nothing it hovers where it is: " + (ship[0].pose().y() - from[1].y()));
            MovingStructures.takeAway(ship[0]);
        }).thenSucceed();
    }

    /* On wheels, hovering, DOWN held: it comes down no faster than a touch down takes unharmed, and stands whole. */
    @GameTest(template = ARENA, batch = BATCH, timeoutTicks = YARD_LOADS)
    public static void flight_onWheelsHoveringDownItTouchesDownWhole(final GameTestHelper helper) {
        final MovingStructure[] ship = new MovingStructure[1];
        final int[] blocks = new int[1];
        final GameTestSequence sequence = letGo(helper, ship, SHIP).thenExecute(() -> {
            aloft(ship[0], OVER_THE_CRADLE);
            MovingStructures.move(ship[0], ((ShipFlight) ship[0].motion()).with(ShipFlightModel.State.RESTING));
        });
        cruise(helper, sequence, ship, SETTLING).thenExecute(() -> blocks[0] = blocksOf(helper, ship[0]))
                .thenWaitUntil(() -> {
                    pilot(helper, ship[0], Map.of(StructureControls.ControlAxis.DOWN, 1F));
                    helper.assertTrue(((ShipFlight) ship[0].motion()).grounded(), "held down, it comes down");
                })
                .thenExecute(() -> {
                    helper.assertTrue(blocksOf(helper, ship[0]) == blocks[0], "and stands whole, nothing holed: "
                            + blocksOf(helper, ship[0]) + " blocks of " + blocks[0]);
                    MovingStructures.takeAway(ship[0]);
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, batch = BATCH, timeoutTicks = YARD_LOADS)
    public static void flight_onTheLandItRollsOnWheels(final GameTestHelper helper) {
        final MovingStructure[] ship = new MovingStructure[1];
        final StructurePose[] from = new StructurePose[1];
        final GameTestSequence sequence = letGo(helper, ship, SHIP).thenExecute(() -> from[0] = ship[0].pose());
        hold(helper, sequence, ship, StructureControls.ControlAxis.FORWARD, ROLLED).thenExecute(() -> {
            helper.assertTrue(from[0].z() - ship[0].pose().z() > ROLLS, "on wheels, it rolls forward on its cradle:"
                    + " " + (from[0].z() - ship[0].pose().z()) + " blocks");
            MovingStructures.takeAway(ship[0]);
        }).thenSucceed();
    }

    @GameTest(template = ARENA, batch = BATCH, timeoutTicks = YARD_LOADS)
    public static void flight_onTheLandItStandsOnFeet(final GameTestHelper helper) {
        final MovingStructure[] ship = new MovingStructure[1];
        final StructurePose[] from = new StructurePose[1];
        final GameTestSequence sequence = letGo(helper, ship, LEGS_SHIP).thenExecute(() -> {
            from[0] = ship[0].pose();
            helper.assertTrue(((ShipFlight) ship[0].motion()).ship().gear() == ShipFlightModel.Gear.LEGS, "it stands"
                    + " on feet");
        });
        hold(helper, sequence, ship, StructureControls.ControlAxis.FORWARD, ROLLED).thenExecute(() -> {
            helper.assertTrue(ship[0].pose().distanceTo(from[0]) < STILL, "on feet, it stands where it is with its"
                    + " throttle open: " + ship[0].pose().distanceTo(from[0]));
            MovingStructures.takeAway(ship[0]);
        }).thenSucceed();
    }

    @GameTest(template = ARENA, batch = BATCH, timeoutTicks = 1600)
    public static void flight_itClimbsOverTheBuildLimitAndIntoSpaceWithItsPilotAtTheHelm(final GameTestHelper helper) {
        final MovingStructure[] ship = new MovingStructure[1];
        final ServerLevel overworld = helper.getLevel();
        final ServerLevel space = SystemSpaces.spaceOf(overworld.getServer(), StarSystems.SOLAR_SYSTEM);
        // Its pilot starts it from its console: their team is its crew.
        final ServerPlayer[] pilot = {GameTestPlayers.connected(helper, "pilot")};
        final GameTestSequence sequence = letGo(helper, ship, SHIP, pilot[0].getUUID()).thenExecute(() -> {
            helper.assertTrue(console(helper, ship[0]).crew().isPresent(), "started by its pilot, it has its crew");
            final BlockPos seat = aboard(helper, ship[0], plan(helper).where(spot(helper,
                    ShipKitBlocks.PILOT_SEAT.getId())));
            // High over the build limit, under where the Overworld becomes its space, its nose pitched up, its
            // throttle open at its cruise.
            final StructurePose now = ship[0].pose();
            ship[0].teleport(now.movedTo(now.x(), SpaceClimbs.ceiling(overworld) - UNDER_THE_LINE, now.z())
                    .turnedBy(1, 0, 0, Math.toRadians(CLIMBING_PITCH)));
            MovingStructures.move(ship[0], ((ShipFlight) ship[0].motion()).with(new ShipFlightModel.State(CRUISING,
                    0, 1, 0, 0)));
            pilot[0].setGameMode(GameType.SURVIVAL);
            helper.assertTrue(MovingStructures.sit(pilot[0], seat), "the pilot sits at its helm");
        });
        sequence.thenWaitUntil(() -> {
            // Its pilot sits at the helm holding nothing, its throttle where they left it, open.
            final MovingStructure there = MovingStructures.byId(space, ship[0].id());
            if (there == null) {
                pilot(helper, ship[0], Map.of());
            }
            helper.assertTrue(there != null && there.ready(), "it climbs on, over the build limit and over the line,"
                    + " into the Solar System's space; at " + ship[0].pose().y());
        }).thenExecuteAfter(CROSSED, () -> {
            final MovingStructure there = MovingStructures.byId(space, ship[0].id());
            final ShipFlightModel.State state = ((ShipFlight) there.motion()).state();
            helper.assertTrue(state.speed() > CRUISE && state.throttle() > HELD_OPEN, "it flies on as it went, its"
                    + " pilot's hold carried across: " + state);
            helper.assertTrue(pilot[0].level() == space && pilot[0].getVehicle() instanceof StructureSeatEntity seat
                    && seat.structure() == there, "its pilot crossed with it, at its helm still");
            helper.assertTrue(console(helper, there).flight().speed() > CRUISE, "its console shows its flight");
            // Their game answers every place the server sent them to, as a player's game does at once.
            for (int id = 0; id <= TELEPORTS; id++) {
                pilot[0].connection.handleAcceptTeleportPacket(new ServerboundAcceptTeleportationPacket(id));
            }
        }).thenExecuteAfter(1, () -> {
            // Flying in space, its pilot at the helm uses its console as their game asks the server to, and it
            // opens: the server measures their reach to it aboard and lets the use through.
            final MovingStructure there = MovingStructures.byId(space, ship[0].id());
            pilot(helper, there, Map.of());
            final BlockPos at = console(helper, there).getBlockPos();
            helper.assertTrue(pilot[0].canInteractWithBlock(at, 1.0), "flying, its pilot at the helm reaches its"
                    + " console");
            pilot[0].connection.handleUseItemOn(new ServerboundUseItemOnPacket(InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false), 0));
            helper.assertTrue(pilot[0].containerMenu instanceof ShipConsoleMenu, "and opens it: "
                    + pilot[0].containerMenu + "; may interact " + space.mayInteract(pilot[0], at) + ", below the top "
                    + (at.getY() < space.getMaxBuildHeight()) + ", crew " + console(helper, there).crew().isPresent()
                    + ", block " + space.getBlockState(at) + ", at " + at);
            pilot[0].closeContainer();
        }).thenWaitUntil(() -> {
            // Its pilot at the helm still, the ship flying on: in space they breathe the cockpit's air.
            final MovingStructure there = MovingStructures.byId(space, ship[0].id());
            pilot(helper, there, Map.of());
            helper.assertTrue(DimensionEffects.weigh(pilot[0]).isEmpty(), "in space its pilot breathes its"
                    + " cockpit's air, kept warm, not the vacuum round it: " + DimensionEffects.weigh(pilot[0]));
        })
                .thenExecute(() -> {
                    GameTestPlayers.leave(pilot[0]);
                    MovingStructures.takeAway(MovingStructures.byId(space, ship[0].id()));
                }).thenSucceed();
    }

    /*
     * Let go from its dock, its console keeps the dock it left; taken up into the Solar System's space over the
     * Overworld, its console offers that dock and where its pilot last took off from, a way east of it; only a pilot
     * chooses, and only a place offered; chosen, the ship set under the floor of the low orbits comes down into the
     * Overworld's sky over that place, the choice spent.
     */
    @GameTest(template = ARENA, batch = BATCH, timeoutTicks = 1600)
    public static void destination_aShipComesDownOverThePlaceItsPilotChose(final GameTestHelper helper) {
        final MovingStructure[] ship = new MovingStructure[1];
        final ServerPlayer[] pilot = new ServerPlayer[1];
        final ShipDestination[] chosen = new ShipDestination[1];
        final ServerLevel overworld = helper.getLevel();
        final ServerLevel space = SystemSpaces.spaceOf(overworld.getServer(), StarSystems.SOLAR_SYSTEM);
        final BlockPos home = helper.absolutePos(CORNER).east(HOME_EAST);
        final int[] kept = new int[2];
        letGo(helper, ship).thenExecute(() -> {
            final BlockPos terminal = TestShipyards.terminalOf(helper.absolutePos(CORNER));
            helper.assertTrue(console(helper, ship[0]).dock().equals(Optional.of(GlobalPos.of(overworld.dimension(),
                    terminal))), "let go, its console keeps the dock it left: " + console(helper, ship[0]).dock());
            pilot[0] = GameTestPlayers.connected(helper, "jst-dest-pilot");
            ShipLiftOffs.note(pilot[0], overworld, home);
            final double width = overworld.getWorldBorder().getSize();
            final double[] spot = SystemLayout.orbitSpot(SolarBody.OVERWORLD, SphereMap.longitude(ship[0].pose().x(),
                    width), SphereMap.latitude(ship[0].pose().z(), width));
            // Nobody goes with it: its place in space is kept ticking, as a crew aboard would keep it.
            kept[0] = SectionPos.blockToSectionCoord(spot[0]);
            kept[1] = SectionPos.blockToSectionCoord(spot[1]);
            space.setChunkForced(kept[0], kept[1], true);
            helper.assertTrue(MovingStructures.travel(ship[0], space, new Vec3(spot[0], SystemLayout.ORBIT_Y,
                    spot[1])).ok(), "it is taken up into the Solar System's space");
        }).thenWaitUntil(() -> {
            final MovingStructure there = MovingStructures.byId(space, ship[0].id());
            helper.assertTrue(there != null && there.ready(), "it comes into the Solar System's space");
            ship[0] = there;
        }).thenExecute(() -> {
            final AirReserveEntity console = console(helper, ship[0]);
            final ShipDestinations.Offer offer = ShipDestinations.offeredTo(pilot[0], console);
            chosen[0] = offer.places().stream().filter(place -> place.kind() == ShipDestination.Kind.LIFT_OFF)
                    .findFirst().orElse(null);
            helper.assertTrue(offer.body().equals(SolarBody.OVERWORLD.name()) && chosen[0] != null
                    && chosen[0].at().equals(home) && offer.places().stream().anyMatch(place -> place.kind()
                    == ShipDestination.Kind.DOCK), "over the Overworld, its console offers the dock it left and"
                    + " where its pilot last took off from: " + offer);
            new ShipConsoleMenu(0, pilot[0].getInventory(), console, CrewRole.CREW, false, "", offer)
                    .choose(pilot[0], chosen[0]);
            helper.assertTrue(console.destination().isEmpty(), "one of its crew who is no pilot chooses nothing");
            final ShipConsoleMenu menu = new ShipConsoleMenu(0, pilot[0].getInventory(), console, CrewRole.PILOT,
                    true, "", offer);
            menu.choose(pilot[0], new ShipDestination(ShipDestination.Kind.BED, 0, overworld.dimension(),
                    home.north(UNOFFERED)));
            helper.assertTrue(console.destination().isEmpty(), "a place it does not offer is not chosen");
            menu.choose(pilot[0], chosen[0]);
            helper.assertTrue(console.destination().equals(Optional.of(chosen[0])), "its pilot chooses where they"
                    + " last took off from");
            final StructurePose now = ship[0].pose();
            ship[0].teleport(now.movedTo(now.x(), SpaceClimbs.floor() - UNDER_THE_FLOOR, now.z()));
        }).thenWaitUntil(() -> {
            final MovingStructure there = MovingStructures.byId(overworld, ship[0].id());
            helper.assertTrue(there != null && there.ready(), "under the floor of the low orbits it comes down into"
                    + " the Overworld");
            ship[0] = there;
        }).thenExecute(() -> {
            final StructurePose now = ship[0].pose();
            helper.assertTrue(Math.abs(now.x() - (home.getX() + HALF)) < 1 && Math.abs(now.z() - (home.getZ()
                    + HALF)) < 1, "it comes down over the place its pilot chose: at " + now + ", the place " + home);
            helper.assertTrue(console(helper, ship[0]).destination().isEmpty(), "its choice spent");
            GameTestPlayers.leave(pilot[0]);
            MovingStructures.takeAway(ship[0]);
            space.setChunkForced(kept[0], kept[1], false);
        }).thenSucceed();
    }

    /*
     * Over the Moon, inside the reach of its low orbit but well off its middle, where a pilot flies to it, a ship under
     * the floor of the low orbits comes down into the Moon. One was seen to dive on through the floor there and never
     * pass down.
     */
    @GameTest(template = ARENA, batch = BATCH, timeoutTicks = WITH_ITS_YARD_LOADING * 2)
    public static void descent_overTheMoonOffItsMiddleAShipComesDownIntoIt(final GameTestHelper helper) {
        final MovingStructure[] ship = new MovingStructure[1];
        final ServerLevel space = SystemSpaces.spaceOf(helper.getLevel().getServer(), StarSystems.SOLAR_SYSTEM);
        final ServerLevel moon = world(helper, SolarSystemWorlds.MOON);
        final double[] middle = SystemLayout.centre(SolarBody.MOON);
        final double[] spot = {middle[0] + OFF_THE_MOONS_MIDDLE, middle[2]};
        final int[] kept = {SectionPos.blockToSectionCoord(spot[0]), SectionPos.blockToSectionCoord(spot[1])};
        letGo(helper, ship).thenExecute(() -> {
            // Nobody goes with it: its place in space is kept ticking, as a crew aboard would keep it.
            space.setChunkForced(kept[0], kept[1], true);
            helper.assertTrue(MovingStructures.travel(ship[0], space, new Vec3(spot[0], SystemLayout.ORBIT_Y,
                    spot[1])).ok(), "it is taken up over the Moon, off its middle");
        }).thenWaitUntil(() -> {
            final MovingStructure there = MovingStructures.byId(space, ship[0].id());
            helper.assertTrue(there != null && there.ready(), "it comes into the Solar System's space");
            ship[0] = there;
        }).thenExecute(() -> {
            helper.assertTrue(SystemLayout.over(spot[0], spot[1]) == SolarBody.MOON, "the spot lies over the Moon");
            // Diving, as a pilot flies it down: through the floor of the low orbits and on, fast.
            final StructurePose now = ship[0].pose();
            MovingStructures.move(ship[0], new TowardMotion(now.movedTo(now.x(), SpaceClimbs.floor() - DIVES,
                    now.z()), DIVING, 0));
        }).thenWaitUntil(() -> {
            final MovingStructure there = MovingStructures.byId(moon, ship[0].id());
            helper.assertTrue(there != null && there.ready(), "under the floor of the low orbits it comes down into"
                    + " the Moon; it stands at " + ship[0].pose() + (ship[0].departing() ? ", departing" : ""));
            ship[0] = there;
        }).thenExecute(() -> {
            MovingStructures.takeAway(ship[0]);
            space.setChunkForced(kept[0], kept[1], false);
        }).thenSucceed();
    }

    @GameTest(template = ARENA, batch = BATCH, timeoutTicks = 1200)
    public static void flight_itsReactorBurnsItsDeuteriumAndWithNoneLeftItCannotBoost(final GameTestHelper helper) {
        final MovingStructure[] ship = new MovingStructure[1];
        final GameTestSequence sequence = letGo(helper, ship).thenExecute(() -> {
            // Taken up and hovering where it is, its pilot at the helm holding nothing.
            aloft(ship[0], HIGH);
            MovingStructures.move(ship[0], ((ShipFlight) ship[0].motion()).with(ShipFlightModel.State.RESTING));
        });
        cruise(helper, sequence, ship, BURNING).thenExecute(() -> {
            final AirReserveEntity console = console(helper, ship[0]);
            helper.assertTrue(console.deuterium() < 1, "flying, its reactor burns its deuterium: "
                    + console.deuterium());
            final StructurePose at = ship[0].pose();
            final double over = ship[0].worldBox().minY - helper.getLevel().getHeight(
                    Heightmap.Types.MOTION_BLOCKING, Mth.floor(at.x()), Mth.floor(at.z()));
            helper.assertTrue(Math.abs(console.flight().altitude() - over) <= 1, "its console reads how high over"
                    + " what stands under it it flies: " + console.flight().altitude() + " for " + over);
            console.burn(1);
            MovingStructures.move(ship[0], ((ShipFlight) ship[0].motion()).with(ShipFlightModel.State.RESTING));
        });
        boost(helper, sequence, ship, BOOSTED).thenExecute(() -> {
            final ShipFlightModel.State now = ((ShipFlight) ship[0].motion()).state();
            helper.assertTrue(!console(helper, ship[0]).flight().boosting() && now.speed() < CRUISING, "with none"
                    + " left its reactor makes nothing, and its boost held, it does not boost: " + now);
            MovingStructures.takeAway(ship[0]);
        }).thenSucceed();
    }

    @GameTest(template = ARENA, batch = BATCH, timeoutTicks = 1200)
    public static void flight_itsConsoleBrokenTheDeuteriumGoesWithItAndItCannotBoost(final GameTestHelper helper) {
        final MovingStructure[] ship = new MovingStructure[1];
        final GameTestSequence sequence = letGo(helper, ship).thenExecute(() -> {
            // Taken up and hovering where it is, its flight console broken aboard.
            aloft(ship[0], HIGH);
            MovingStructures.move(ship[0], ((ShipFlight) ship[0].motion()).with(ShipFlightModel.State.RESTING));
            helper.getLevel().setBlockAndUpdate(((ShipFlight) ship[0].motion()).consoleIn(ship[0]).orElseThrow(),
                    Blocks.AIR.defaultBlockState());
        });
        boost(helper, sequence, ship, BOOSTED).thenExecute(() -> {
            final ShipFlightModel.State now = ((ShipFlight) ship[0].motion()).state();
            helper.assertTrue(now.speed() < AT_REST, "with its console its reactor's deuterium is gone: its boost"
                    + " held from rest, its throttle shut, it does not boost away: " + now);
            MovingStructures.takeAway(ship[0]);
        }).thenSucceed();
    }

    /*
     * Its pilot sits where its model draws its seat, on its middle line before the console, not on the middle of the
     * seat's block beside it: their view looks down the ship over the middle of the console.
     */
    @GameTest(template = ARENA, batch = BATCH, timeoutTicks = WITH_ITS_YARD_LOADING)
    public static void flight_itsPilotSitsOnItsMiddleLineBeforeTheConsole(final GameTestHelper helper) {
        final MovingStructure[] ship = new MovingStructure[1];
        letGo(helper, ship).thenExecute(() -> {
            final BlockPos seat = aboard(helper, ship[0], plan(helper).where(spot(helper,
                    ShipKitBlocks.PILOT_SEAT.getId())));
            final List<Vec3> console = plan(helper).plan().spots().stream().filter(each -> each.block().equals(
                    ShipKitBlocks.FLIGHT_CONSOLE.getId())).map(each -> Vec3.atCenterOf(aboard(helper, ship[0],
                    plan(helper).where(each)))).toList();
            helper.assertTrue(console.size() == 2, "its console stands in two blocks across it: " + console);
            final Vec3 middle = console.get(0).add(console.get(1)).scale(HALF);
            final Vec3 across = console.get(1).subtract(console.get(0)).normalize();
            final ServerPlayer pilot = GameTestPlayers.connected(helper, "pilot");
            try {
                helper.assertTrue(MovingStructures.sit(pilot, seat), "the pilot sits in its seat");
                final Vec3 sits = MovingStructures.toYard(ship[0], pilot.getVehicle().position());
                final double off = sits.subtract(middle).dot(across);
                helper.assertTrue(Math.abs(off) < ON_THE_LINE, "they sit on its middle line before the console, "
                        + off + " blocks off it: at " + sits + " on the seat " + seat + ", the console's middle "
                        + middle + ", the seat standing as " + (helper.getLevel().getBlockEntity(seat)
                        instanceof IFormedPlaced placed ? placed.places() : "no model"));
            } finally {
                pilot.stopRiding();
                GameTestPlayers.leave(pilot);
            }
            MovingStructures.takeAway(ship[0]);
        }).thenSucceed();
    }

    /*
     * The quarters' bunk lays its sleeper down as a bed does in flight too: at night a click on it lays them in it
     * where it is in the world, not out in the yard, and they stand up beside it there.
     */
    @GameTest(template = ARENA, batch = BATCH, timeoutTicks = WITH_ITS_YARD_LOADING)
    public static void flight_itsBunkLaysItsSleeperDownWhereItIsInFlight(final GameTestHelper helper) {
        final MovingStructure[] ship = new MovingStructure[1];
        final BlockPos[] bunk = new BlockPos[1];
        final GameTestSequence sequence = letGo(helper, ship).thenExecute(() -> bunk[0] = aboard(helper, ship[0],
                plan(helper).where(plan(helper).plan().spots().stream().filter(each -> each.block().equals(
                        ShipKitBlocks.BUNK_FRAME.getId())).min(Comparator.comparingInt(each -> each.at().getZ()))
                        .orElseThrow())));
        hold(helper, sequence, ship, StructureControls.ControlAxis.UP, RISING).thenExecute(() -> {
            final ServerLevel level = helper.getLevel();
            final Vec3 there = MovingStructures.toWorld(ship[0], Vec3.atBottomCenterOf(bunk[0]));
            final FakePlayer sleeper = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "bunk-sleeper"));
            sleeper.setPos(there);
            final long time = level.getDayTime();
            try {
                level.setDayTime(MIDNIGHT);
                level.updateSkyBrightness();
                level.getBlockState(bunk[0]).useWithoutItem(level, sleeper, new BlockHitResult(
                        Vec3.atCenterOf(bunk[0]), Direction.UP, bunk[0], false));
            } finally {
                level.setDayTime(time);
                level.updateSkyBrightness();
            }
            helper.assertTrue(!((ShipFlight) ship[0].motion()).grounded(), "it flies, off its cradle");
            helper.assertTrue(sleeper.isSleeping() && bunk[0].equals(sleeper.getSleepingPos().orElse(null)),
                    "at night a click on its bunk lays its user down in it");
            helper.assertTrue(sleeper.position().distanceTo(there) < IN_ITS_BUNK, "they lie where the bunk is in"
                    + " the world: " + sleeper.position() + " for " + there);
            sleeper.stopSleeping();
            helper.assertTrue(sleeper.position().distanceTo(there) < BESIDE_ITS_BUNK, "and stand up beside it "
                    + "there: " + sleeper.position() + " for " + there);
            MovingStructures.takeAway(ship[0]);
        }).thenSucceed();
    }

    @GameTest(template = ARENA, batch = BATCH, timeoutTicks = WITH_ITS_YARD_LOADING)
    public static void flight_aParkedShipStaysWhereItIsWhatWorksAboardWorksAndAPersistorKeepsIt(
            final GameTestHelper helper) {
        final MovingStructure[] ship = new MovingStructure[1];
        final StructurePose[] parked = new StructurePose[1];
        final BlockPos[] furnace = new BlockPos[1];
        final BlockPos[] keeper = new BlockPos[1];
        letGo(helper, ship).thenExecute(() -> {
            parked[0] = ship[0].pose();
            // The quarters' bunk stands along their west side, the floor beside its foot free: a furnace goes there.
            final PlanSpot foot = plan(helper).plan().spots().stream().filter(each -> each.block().equals(
                    ShipKitBlocks.BUNK_FRAME.getId())).max(Comparator.comparingInt(each -> each.at().getZ()))
                    .orElseThrow();
            furnace[0] = aboard(helper, ship[0], plan(helper).where(foot).east());
            helper.getLevel().setBlockAndUpdate(furnace[0], Blocks.FURNACE.defaultBlockState());
            final AbstractFurnaceBlockEntity oven = (AbstractFurnaceBlockEntity) helper.getLevel()
                    .getBlockEntity(furnace[0]);
            oven.setItem(0, new ItemStack(Items.RAW_IRON));
            oven.setItem(1, new ItemStack(Items.COAL));
            // The airlock's floor beside its cycler is free: a Space Persistor goes there, its owner's, charged.
            keeper[0] = aboard(helper, ship[0], plan(helper).where(spot(helper,
                    ShipKitBlocks.AIRLOCK_CYCLER.getId())).south().east());
            helper.getLevel().setBlockAndUpdate(keeper[0], SpacePersistor.BLOCK.get().defaultBlockState());
            final SpacePersistorBlockEntity persistor = (SpacePersistorBlockEntity) helper.getLevel()
                    .getBlockEntity(keeper[0]);
            persistor.own(Ownership.of(UUID.randomUUID()));
            persistor.power().generate(SpacePersistorBlockEntity.CAPACITY);
        }).thenIdle(PARKED).thenWaitUntil(() -> {
            helper.assertTrue(ship[0].pose().distanceTo(parked[0]) < STILL, "parked, it stays where it is");
            helper.assertTrue(ship[0].keepsItsPlace(), "a Space Persistor set down in its airlock keeps it loaded");
            final AbstractFurnaceBlockEntity oven = (AbstractFurnaceBlockEntity) helper.getLevel()
                    .getBlockEntity(furnace[0]);
            helper.assertTrue(oven.getItem(2).is(Items.IRON_INGOT), "a furnace set down in its quarters smelts"
                    + " aboard");
        }).thenExecute(() -> {
            MovingStructures.takeAway(ship[0]);
            helper.assertTrue(ChunkLoaders.loadedFrom(helper.getLevel(), keeper[0]).isEmpty(), "taken away with its"
                    + " ship, the Space Persistor keeps no chunk loaded any more");
        }).thenSucceed();
    }

    /* The dock built, the test's ship built in it and let go, {@code ship} told it once its blocks came in. */
    private static GameTestSequence letGo(final GameTestHelper helper, final MovingStructure[] ship) {
        return letGo(helper, ship, SHIP);
    }

    /* The dock built, a ship of {@code design} built in it and let go, {@code ship} told it once it came in. */
    private static GameTestSequence letGo(final GameTestHelper helper, final MovingStructure[] ship,
                                          final ShipDesign design) {
        return letGo(helper, ship, design, null);
    }

    /*
     * The same, let go by the player {@code by}, as their starting it from its console does: their team its crew; by
     * nobody, it has no crew.
     */
    private static GameTestSequence letGo(final GameTestHelper helper, final MovingStructure[] ship,
                                          final ShipDesign design, final @Nullable UUID by) {
        final ServerLevel level = helper.getLevel();
        final BlockPos terminal = TestShipyards.build(level, helper.absolutePos(CORNER));
        return helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(level.getBlockEntity(terminal)
                        instanceof ShipyardTerminalBlockEntity dock && dock.formed(), "the dock forms"))
                .thenExecute(() -> {
                    final ShipyardTerminalBlockEntity dock = (ShipyardTerminalBlockEntity) level
                            .getBlockEntity(terminal);
                    dock.design(design);
                    final ShipLayout.Laid laid = ShipyardLayout.laid(ShipParts.all(level), ShipKits.all(level),
                            design);
                    helper.assertTrue(dock.confirm(), "the ship is sent: kept down by " + design.problems(
                            ShipParts.all(level)) + ", its parts clashing at " + laid.clashes() + ", out of the bay at "
                            + laid.cells().keySet().stream().filter(cell -> !ShipyardStructure.holds(cell.x(),
                            cell.y(), cell.z())).toList());
                    final PlannedBuild plan = dock.build().orElseThrow();
                    for (final PlanSpot spot : plan.plan().spots()) {
                        level.setBlockAndUpdate(plan.where(spot), BuiltInRegistries.BLOCK.get(spot.block())
                                .defaultBlockState());
                    }
                    final List<String> told = new ArrayList<>();
                    ship[0] = dock.release(by, why -> told.add(GameText.component(why).getString())).orElse(null);
                    helper.assertTrue(ship[0] != null, "the ship is let go: " + told + ", " + plan.formedParts()
                            .size() + " of its " + plan.plan().parts() + " parts formed");
                })
                .thenWaitUntil(() -> helper.assertTrue(ship[0] != null && ship[0].ready(), "its blocks come into"
                        + " the structure"));
    }

    /*
     * The ship let go as {@link #letGo} lets it go, then the land it flies over kept loaded and ticking: asked for
     * only once the ship stands, so its own blocks are not kept waiting behind it. A ship waits where it is till the
     * land ahead of it ticks, and land loaded is not yet land ticking: with other tests making their land beside it,
     * a ship set off over land only loaded waited out its pilot's hold. Then the sky it is taken up to is cleared.
     */
    private static GameTestSequence flying(final GameTestHelper helper, final MovingStructure[] ship,
                                           final int west) {
        return letGo(helper, ship).thenExecute(() -> keep(helper, true, west)).thenWaitUntil(() -> {
            final ChunkPos dock = new ChunkPos(helper.absolutePos(CORNER));
            for (int x = dock.x - west; x <= dock.x + 1; x++) {
                for (int z = dock.z - FLOWN_CHUNKS; z <= dock.z + 1; z++) {
                    helper.assertTrue(helper.getLevel().isPositionEntityTicking(new ChunkPos(x, z)
                            .getWorldPosition()), "the land it flies over loads and ticks");
                }
            }
        }).thenExecute(() -> clearSky(helper, west));
    }

    /*
     * Every batch is built on the same places, so what an earlier batch's tests left may still stand where the ship
     * flies, an arena's barriers as high as its test was tall: a ship flown into one stops dead and sinks, and one
     * flying over one reads the land as just under it and lowers its gear. The sky over the land kept for the ship,
     * from over the tallest of this batch's docks up, is cleared of whatever stands there first, the chunks' empty
     * sections passed over.
     */
    private static void clearSky(final GameTestHelper helper, final int west) {
        final ServerLevel level = helper.getLevel();
        final int low = helper.absolutePos(CORNER).getY() + OVER_THE_DOCKS;
        final ChunkPos dock = new ChunkPos(helper.absolutePos(CORNER));
        final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int cx = dock.x - west; cx <= dock.x + 1; cx++) {
            for (int cz = dock.z - FLOWN_CHUNKS; cz <= dock.z + 1; cz++) {
                final LevelChunk chunk = level.getChunk(cx, cz);
                for (int index = chunk.getSectionIndex(low); index < chunk.getSectionsCount(); index++) {
                    if (chunk.getSection(index).hasOnlyAir()) {
                        continue;
                    }
                    final int floor = SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(index));
                    for (int y = Math.max(low, floor); y < floor + CHUNK; y++) {
                        for (int x = 0; x < CHUNK; x++) {
                            for (int z = 0; z < CHUNK; z++) {
                                at.set(chunk.getPos().getBlockX(x), y, chunk.getPos().getBlockZ(z));
                                if (!level.getBlockState(at).isAir()) {
                                    level.setBlock(at, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    /* Its pilot holds {@code axis} a while, as their helm tells the structure each tick, then lets go. */
    private static GameTestSequence hold(final GameTestHelper helper, final GameTestSequence sequence,
                                         final MovingStructure[] ship, final StructureControls.ControlAxis axis) {
        return hold(helper, sequence, ship, axis, HELD);
    }

    /*
     * Its pilot holds {@code axis}, as their helm tells the structure each tick, till {@code done} holds, which says
     * why not yet: waited for, not counted in ticks, as a ship waits out a tick the land ahead of it is not going in.
     */
    private static GameTestSequence holdTill(final GameTestHelper helper, final GameTestSequence sequence,
                                             final MovingStructure[] ship, final StructureControls.ControlAxis axis,
                                             final Runnable done) {
        return sequence.thenWaitUntil(() -> {
            final Map<StructureControls.ControlAxis, Float> held = new EnumMap<>(StructureControls.ControlAxis.class);
            held.put(axis, 1F);
            pilot(helper, ship[0], held);
            done.run();
        });
    }

    /* Its pilot holds {@code axis} {@code ticks} ticks, as their helm tells the structure each tick, then lets go. */
    private static GameTestSequence hold(final GameTestHelper helper, final GameTestSequence sequence,
                                         final MovingStructure[] ship, final StructureControls.ControlAxis axis,
                                         final int ticks) {
        for (int tick = 0; tick < ticks; tick++) {
            sequence.thenExecuteAfter(1, () -> {
                final Map<StructureControls.ControlAxis, Float> held = new EnumMap<>(
                        StructureControls.ControlAxis.class);
                held.put(axis, 1F);
                pilot(helper, ship[0], held);
            });
        }
        return sequence;
    }

    /*
     * Its pilot sits at the helm holding nothing, its throttle where they left it, till {@code done} holds, which says
     * why not yet: waited for, not counted in ticks, as a ship waits out a tick the land ahead of it is not going in.
     */
    private static GameTestSequence cruiseTill(final GameTestHelper helper, final GameTestSequence sequence,
                                               final MovingStructure[] ship, final Runnable done) {
        return sequence.thenWaitUntil(() -> {
            pilot(helper, ship[0], Map.of());
            done.run();
        });
    }

    /* Its pilot sits at the helm {@code ticks} ticks holding nothing, its throttle where they left it. */
    private static GameTestSequence cruise(final GameTestHelper helper, final GameTestSequence sequence,
                                           final MovingStructure[] ship, final int ticks) {
        for (int tick = 0; tick < ticks; tick++) {
            sequence.thenExecuteAfter(1, () -> pilot(helper, ship[0], Map.of()));
        }
        return sequence;
    }

    /* Its pilot sits at the helm {@code ticks} ticks holding its boost and nothing else. */
    private static GameTestSequence boost(final GameTestHelper helper, final GameTestSequence sequence,
                                          final MovingStructure[] ship, final int ticks) {
        for (int tick = 0; tick < ticks; tick++) {
            sequence.thenExecuteAfter(1, () -> {
                pilot(helper, ship[0], Map.of());
                ShipBoost.hold(ship[0], helper.getLevel().getGameTime());
            });
        }
        return sequence;
    }

    /* The helm tells {@code ship} its pilot holds {@code held} now. */
    private static void pilot(final GameTestHelper helper, final MovingStructure ship,
                              final Map<StructureControls.ControlAxis, Float> held) {
        ship.controls().pilot(helper.getLevel().getGameTime(), held, new Vec3(0, 0, -1), new Vec3(0, 1, 0));
    }

    /* Takes {@code ship} straight up by {@code blocks}, as its taking off will. */
    private static void aloft(final MovingStructure ship, final double blocks) {
        final StructurePose now = ship.pose();
        ship.teleport(now.movedTo(now.x(), now.y() + blocks, now.z()));
    }

    /*
     * Keeps the land round the dock and on to its north, and {@code west} chunks to its west, loaded and ticking by
     * this test's own tickets, or lets it go: a test beside it letting its own land go leaves this one's.
     */
    private static void keep(final GameTestHelper helper, final boolean kept, final int west) {
        final ChunkPos dock = new ChunkPos(helper.absolutePos(CORNER));
        final BlockPos own = helper.absolutePos(CORNER);
        for (int x = dock.x - west; x <= dock.x + 1; x++) {
            for (int z = dock.z - FLOWN_CHUNKS; z <= dock.z + 1; z++) {
                final ChunkPos chunk = new ChunkPos(x, z);
                if (kept) {
                    helper.getLevel().getChunkSource().addRegionTicket(LAND, chunk, TICKING, own);
                } else {
                    helper.getLevel().getChunkSource().removeRegionTicket(LAND, chunk, TICKING, own);
                }
            }
        }
    }

    /* {@code ship}'s flight console, which shows its flight. */
    private static AirReserveEntity console(final GameTestHelper helper, final MovingStructure ship) {
        return (AirReserveEntity) ship.level().getBlockEntity(((ShipFlight) ship.motion()).consoleIn(ship)
                .orElseThrow());
    }

    /* Where the block that stood at {@code built} in the dock is aboard {@code ship} now, in its yard. */
    private static BlockPos aboard(final GameTestHelper helper, final MovingStructure ship, final BlockPos built) {
        return BlockPos.containing(MovingStructures.toYard(ship, Vec3.atCenterOf(built)));
    }

    /* The plan of the ship in the dock, where it was built. */
    private static PlannedBuild plan(final GameTestHelper helper) {
        final BlockPos terminal = TestShipyards.terminalOf(helper.absolutePos(CORNER));
        return new PlannedBuild(ShipyardPlans.of(helper.getLevel(), SHIP, Orientation.NORTH),
                ShipyardStructure.shipAt(terminal, Orientation.NORTH));
    }

    /* The first place of the ship's plan that wants {@code block}. */
    private static PlanSpot spot(final GameTestHelper helper, final ResourceLocation block) {
        return plan(helper).plan().spots().stream().filter(each -> each.block().equals(block)).findFirst()
                .orElseThrow();
    }

    private static ResourceLocation part(final String path) {
        return SmallShipParts.id("small_" + path);
    }

    /*
     * The level of the world {@code world}: the test server makes only the overworld, so the world is made here as a
     * copy of its declared dimension when no test has made it yet.
     */
    private static ServerLevel world(final GameTestHelper helper, final ResourceLocation world) {
        final ResourceKey<Level> key = SpaceWorlds.get(helper.getLevel(), world).orElseThrow().dimension();
        return RuntimeDimensions.getOrCreate(helper.getLevel().getServer(), key, key.location());
    }

    /*
     * The lowest underside of what stands over {@code ship}, within its box's breadth and {@link #OVERHEAD} blocks
     * over its top: its dock crane's bridge, for a ship in its cradle; infinite with nothing there.
     */
    private static double overhead(final GameTestHelper helper, final MovingStructure ship) {
        final ServerLevel level = helper.getLevel();
        final AABB box = ship.worldBox();
        final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        double lowest = Double.POSITIVE_INFINITY;
        for (int x = Mth.floor(box.minX); x <= Mth.floor(box.maxX); x++) {
            for (int z = Mth.floor(box.minZ); z <= Mth.floor(box.maxZ); z++) {
                for (int y = Mth.floor(box.maxY); y <= Mth.floor(box.maxY) + OVERHEAD; y++) {
                    final VoxelShape shape = level.getBlockState(at.set(x, y, z)).getCollisionShape(level, at);
                    if (!shape.isEmpty()) {
                        lowest = Math.min(lowest, y + shape.min(Direction.Axis.Y));
                        break;
                    }
                }
            }
        }
        return lowest;
    }

    /* The places of {@code ship}'s yard a block stands in now. */
    private static Set<BlockPos> standing(final GameTestHelper helper, final MovingStructure ship) {
        final Set<BlockPos> places = new HashSet<>();
        for (final BlockPos at : BlockPos.betweenClosed(ship.bounds().minX(), ship.bounds().minY(),
                ship.bounds().minZ(), ship.bounds().maxX(), ship.bounds().maxY(), ship.bounds().maxZ())) {
            if (!helper.getLevel().getBlockState(at).isAir()) {
                places.add(at.immutable());
            }
        }
        return places;
    }

    /* How high in the world the middle of {@code ship}'s yard block {@code at} stands. */
    private static double height(final MovingStructure ship, final BlockPos at) {
        return ship.frame().worldY(at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5);
    }

    /* How many blocks stand in {@code ship}'s plot of the yard now: fewer once any is holed. */
    private static int blocksOf(final GameTestHelper helper, final MovingStructure ship) {
        int count = 0;
        for (final BlockPos at : BlockPos.betweenClosed(ship.bounds().minX(), ship.bounds().minY(),
                ship.bounds().minZ(), ship.bounds().maxX(), ship.bounds().maxY(), ship.bounds().maxZ())) {
            count += helper.getLevel().getBlockState(at).isAir() ? 0 : 1;
        }
        return count;
    }

    /*
     * How far {@code ship} banks to its left, in degrees, its right below nought: how far its up leans towards the
     * left of its nose, level.
     */
    private static double bank(final MovingStructure ship) {
        final StructureFrame frame = ship.frame();
        final double[] nose = ((ShipFlight) ship.motion()).noseIn(frame);
        // Its left, level: the world's up across its nose.
        final double across = Math.hypot(nose[2], nose[0]);
        final double lean = (frame.turnX(0, 1, 0) * nose[2] - frame.turnZ(0, 1, 0) * nose[0]) / across;
        return Math.toDegrees(Math.asin(Math.clamp(lean, -1.0, 1.0)));
    }

    /* Where the explosions set off while it listens burst. */
    private static final class Bursts implements Consumer<ExplosionEvent.Start> {

        private final List<Vec3> at = new ArrayList<>();

        @Override
        public void accept(final ExplosionEvent.Start event) {
            this.at.add(event.getExplosion().center());
        }
    }
}
