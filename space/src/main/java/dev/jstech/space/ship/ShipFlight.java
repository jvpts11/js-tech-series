/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Space.
 */
package dev.jstech.space.ship;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.core.dimension.Climate;
import dev.jstech.core.dimension.DimensionRules;
import dev.jstech.core.dimension.DimensionRulesData;
import dev.jstech.core.id.StableCodecs;
import dev.jstech.core.moving.IStructureMotion;
import dev.jstech.core.moving.MovingStructure;
import dev.jstech.core.moving.MovingStructures;
import dev.jstech.core.moving.StructureControls;
import dev.jstech.core.moving.StructureFrame;
import dev.jstech.core.moving.StructureMotions;
import dev.jstech.core.moving.StructurePose;
import dev.jstech.core.moving.StructureSeatEntity;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import dev.jstech.space.JsSpace;
import dev.jstech.space.api.ShipPart;
import dev.jstech.space.api.ShipPartKind;
import dev.jstech.space.landing.Runways;
import dev.jstech.space.landing.ShipLandingTexts;
import dev.jstech.space.landing.ShipLandings;
import dev.jstech.space.landing.ShipLiftOffs;
import dev.jstech.space.rocket.SpaceAhead;
import dev.jstech.space.universe.FarMaps;
import dev.jstech.space.universe.SpaceClimbs;
import dev.jstech.space.universe.SystemLayout;
import dev.jstech.space.universe.SystemSpaces;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * A small ship that has left its dock, flown as a moving structure of J's Core a tick at a time by
 * {@link ShipFlightModel}: its blocks fly as they stand, its machines work, its crew walk about inside. Its pilot at
 * the helm, the cockpit's pilot seat, opens and closes its throttle, turns it and pitches its nose, and it goes where
 * its nose points; its wings hold it up in the air of the world it flies in, as thick as that world's air is at its
 * height, slower its nozzles turn down and it hovers, rising and coming down as its pilot holds, and its boost takes
 * it faster across the empty stretches. With nobody at the helm its throttle closes and it comes down gently. It rests
 * on the land under it, rolling on wheels or standing on feet, and is stopped by the land it would fly into
 * ({@link ShipGround}); the land ahead of it is loaded as it goes, as a rocket's is, so it climbs to space and crosses
 * into it without stopping. Its console shows its flight ({@link ShipReadings}) and keeps its fusion reactor's
 * deuterium, burnt as it flies: with none left, the reactor makes nothing, and it cannot boost. Its rule goes
 * on through a save and into another dimension, as the structure does.
 *
 * @param state    where its flight stands
 * @param noseX    which way its nose points among its blocks, across, as its plan laid it
 * @param noseZ    which way its nose points among its blocks, along
 * @param ship     what it weighs and pushes, and what it stands on
 * @param grounded whether it stood on the land the tick before
 * @param console  where its flight console stands from its pivot's block, if it has one: so wherever a yard puts its
 *                 blocks, in this dimension or another
 * @param autopilot its autopilot engaged, if one is ({@link ShipAutopilots})
 * @param pulse    its pulse jump under way, if one is ({@link ShipPulse})
 * @param sequence its fixed way down onto the land or up off it under way, if one is, on feet ({@link ShipSequence})
 */
public record ShipFlight(ShipFlightModel.State state, int noseX, int noseZ, ShipFlightModel.Performance ship,
                         boolean grounded, Optional<BlockPos> console, Optional<ShipAutopilot> autopilot,
                         Optional<ShipPulse.Jump> pulse, Optional<ShipSequence> sequence)
        implements IStructureMotion {

    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(JsSpace.MODID, "ship_flight");
    private static final MapCodec<ShipFlightModel.State> STATE = RecordCodecBuilder.mapCodec(instance -> instance
            .group(Codec.DOUBLE.fieldOf("speed").forGetter(ShipFlightModel.State::speed),
                    Codec.DOUBLE.fieldOf("sink").forGetter(ShipFlightModel.State::sink),
                    Codec.DOUBLE.fieldOf("throttle").forGetter(ShipFlightModel.State::throttle),
                    Codec.DOUBLE.optionalFieldOf("rise", 0.0).forGetter(ShipFlightModel.State::rise),
                    Codec.DOUBLE.optionalFieldOf("nozzles", 0.0).forGetter(ShipFlightModel.State::nozzles))
            .apply(instance, ShipFlightModel.State::new));
    private static final Codec<ShipFlightModel.Gear> GEAR = StableCodecs.byName(ShipFlightModel.Gear.class);
    private static final MapCodec<ShipFlightModel.Performance> PERFORMANCE = RecordCodecBuilder.mapCodec(
            instance -> instance.group(Codec.DOUBLE.fieldOf("mass").forGetter(ShipFlightModel.Performance::mass),
                    Codec.DOUBLE.fieldOf("air_thrust").forGetter(ShipFlightModel.Performance::airThrust),
                    Codec.DOUBLE.fieldOf("bell_thrust").forGetter(ShipFlightModel.Performance::bellThrust),
                    Codec.DOUBLE.fieldOf("wing").forGetter(ShipFlightModel.Performance::wing),
                    Codec.DOUBLE.optionalFieldOf("thrusters", 0.0).forGetter(ShipFlightModel.Performance::thrusters),
                    GEAR.optionalFieldOf("gear", ShipFlightModel.Gear.NONE)
                            .forGetter(ShipFlightModel.Performance::gear))
                    .apply(instance, ShipFlightModel.Performance::new));
    private static final Codec<ShipSequence> SEQUENCE = RecordCodecBuilder.create(instance -> instance.group(
            Codec.BOOL.fieldOf("landing").forGetter(ShipSequence::landing),
            Codec.LONG.fieldOf("began").forGetter(ShipSequence::began),
            Codec.INT.fieldOf("ticks").forGetter(ShipSequence::ticks),
            Codec.DOUBLE.fieldOf("depth").forGetter(ShipSequence::depth),
            Codec.DOUBLE.fieldOf("start").forGetter(ShipSequence::start)
    ).apply(instance, ShipSequence::new));
    public static final MapCodec<ShipFlight> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            STATE.forGetter(ShipFlight::state),
            Codec.INT.fieldOf("nose_x").forGetter(ShipFlight::noseX),
            Codec.INT.fieldOf("nose_z").forGetter(ShipFlight::noseZ),
            PERFORMANCE.fieldOf("ship").forGetter(ShipFlight::ship),
            Codec.BOOL.optionalFieldOf("grounded", false).forGetter(ShipFlight::grounded),
            BlockPos.CODEC.optionalFieldOf("console").forGetter(ShipFlight::console),
            ShipAutopilot.CODEC.optionalFieldOf("autopilot").forGetter(ShipFlight::autopilot),
            ShipPulse.Jump.CODEC.optionalFieldOf("pulse").forGetter(ShipFlight::pulse),
            SEQUENCE.optionalFieldOf("sequence").forGetter(ShipFlight::sequence)
    ).apply(instance, ShipFlight::new));
    /* The overworld's air at sea level, in kilopascals, what its air's thickness is told against. */
    private static final double SEA_PRESSURE = 101.3;
    /* How far over the land a stretch is empty for the boost, in blocks. */
    private static final int EMPTY_OVER = 24;
    /* Below this, in metres a second or blocks, nothing moves; under this over the land, in blocks, it stands on it. */
    private static final double STILL = 1.0e-4;
    private static final double STANDING = 1.0;
    /* How far ahead the land is loaded, in ticks of its flight, and from what speed, in metres a second. */
    private static final int AHEAD = 40;
    private static final double LOADS_FROM = 1.0;
    /* How often along its way the land is held, in blocks: half a chunk, so no chunk the way crosses is missed. */
    private static final double HELD_EVERY = 8;
    /* How long a full load of deuterium keeps its reactor going in flight, in seconds: four hours. */
    static final double REACTOR_LOAD_SECONDS = 4 * 3600;
    /* What the autopilot holds docking: its throttle closing; and a pilot at the helm holding nothing. */
    private static final ShipFlightModel.Held BRAKING = new ShipFlightModel.Held(0, 1, 0, 0, 0, 0, false, true);
    private static final ShipFlightModel.Held AT_THE_HELM = new ShipFlightModel.Held(0, 0, 0, 0, 0, 0, false, true);
    /* Below this, in metres a second, a ship has set down, or stopped to dock; how near its spot LAND sets it down. */
    private static final double LANDED_SPEED = 0.5;
    private static final double ARRIVED = 3;
    /* How near its beacon, in metres, a runway not yet found clear is looked at, its land loaded by then. */
    private static final double RUNWAY_LOOKED_AT = 200;
    /* How far ahead along the climb ORBIT's caret stands, in blocks. */
    private static final double CARET_AHEAD = 60;
    /*
     * How fast it turns docking, and rolls to its bank or back level, in degrees a second; within what of either it is
     * left be.
     */
    private static final double DOCK_TURNS = 20;
    private static final double BANKS = 60;
    private static final double LEVEL_WITHIN = 0.2;
    /* Below this, its nose straight up or down, which way is level is not told, and it is left be. */
    private static final double UPRIGHT_NOSE = 0.05;

    /** Registers the rule's kind, once, from the mod's constructor. */
    public static void declare() {
        StructureMotions.register(TYPE, CODEC);
    }

    /**
     * A ship of {@code ship} at rest, its nose pointing {@code noseX}, {@code noseZ} among its blocks, its console at
     * {@code console} from its pivot's block ({@link #fromPivot}).
     */
    public static ShipFlight resting(final int noseX, final int noseZ, final ShipFlightModel.Performance ship,
                                     final Optional<BlockPos> console) {
        return new ShipFlight(ShipFlightModel.State.RESTING, noseX, noseZ, ship, true, console, Optional.empty(),
                Optional.empty(), Optional.empty());
    }

    /**
     * What a ship of {@code design} weighs and pushes, by its parts' figures in {@code parts}, and what it stands on:
     * its air engines push what they lift, its thrusters hold it up where they need no air, its gear rolls or stands.
     */
    public static ShipFlightModel.Performance performance(final ShipDesign design,
                                                          final Map<ResourceLocation, ShipPart> parts) {
        return performance(design, parts, null);
    }

    /**
     * The same, each part counting for {@code shares} of itself, by its number among the spine's parts then the hung
     * ones: the share of its blocks still in it, so a holed engine pushes less and a holed wing holds less up, and a
     * part all gone counts for nothing. With no shares, every part is whole.
     */
    public static ShipFlightModel.Performance performance(final ShipDesign design,
                                                          final Map<ResourceLocation, ShipPart> parts,
                                                          final @Nullable double[] shares) {
        final List<ResourceLocation> all = new ArrayList<>(design.spine());
        all.addAll(design.hung());
        double mass = 0;
        double air = 0;
        double bells = 0;
        double wing = 0;
        double thrusters = 0;
        ShipFlightModel.Gear gear = ShipFlightModel.Gear.NONE;
        for (int index = 0; index < all.size(); index++) {
            final ShipPart part = parts.get(all.get(index));
            final double share = shares == null || index >= shares.length ? 1 : shares[index];
            if (part == null || share <= 0) {
                continue;
            }
            final ShipPart.Figures figures = part.figures();
            mass += figures.mass() * share;
            air += part.kind() == ShipPartKind.AIR_ENGINE ? figures.lift() * share : 0;
            thrusters += part.kind() == ShipPartKind.THRUSTERS ? figures.lift() * share : 0;
            bells += figures.thrust() * share;
            wing += figures.wing() * share;
            if (part.kind() == ShipPartKind.GEAR) {
                gear = part.rolls() ? ShipFlightModel.Gear.WHEELS : ShipFlightModel.Gear.LEGS;
            }
        }
        return new ShipFlightModel.Performance(mass, air, bells, wing, thrusters, gear);
    }

    /** Where the block {@code yard} of {@code body}'s yard stands from its pivot's block, as its console is kept. */
    public static BlockPos fromPivot(final MovingStructure body, final BlockPos yard) {
        return yard.subtract(pivot(body));
    }

    /** Its flight as it stands, another way. */
    public ShipFlight with(final ShipFlightModel.State next) {
        return new ShipFlight(next, this.noseX, this.noseZ, this.ship, this.grounded, this.console, this.autopilot,
                this.pulse, this.sequence);
    }

    /** Its flight with {@code pilot} engaged, or none. */
    public ShipFlight engaged(final Optional<ShipAutopilot> pilot) {
        return new ShipFlight(this.state, this.noseX, this.noseZ, this.ship, this.grounded, this.console, pilot,
                this.pulse, this.sequence);
    }

    /** Its flight in the pulse jump {@code jump}, or out of one with none, its autopilot let go. */
    public ShipFlight jumping(final ShipPulse.@Nullable Jump jump) {
        return new ShipFlight(this.state, this.noseX, this.noseZ, this.ship, this.grounded, this.console,
                Optional.empty(), Optional.ofNullable(jump), this.sequence);
    }

    /** Where its console stands in {@code body}'s yard now, if it has one. */
    public Optional<BlockPos> consoleIn(final MovingStructure body) {
        return this.console.map(from -> pivot(body).offset(from));
    }

    @Override
    public Step step(final StructurePose now, final Context context) {
        if (!(context.world() instanceof ServerLevel level) || !(context.structure() instanceof MovingStructure body)) {
            return new Step(now, this);
        }
        if (ShipDocks.docked(body)) {
            // Docked, it goes where the ship it is docked to goes, held where it stands on it: its own flight still.
            return new Step(now, this);
        }
        final StructureControls controls = body.controls();
        final long tick = level.getGameTime();
        final boolean piloted = controls.piloted(tick) && controls.live(tick);
        final ShipFlightModel.Held helm = !piloted ? ShipFlightModel.Held.NOBODY : new ShipFlightModel.Held(
                controls.value(StructureControls.ControlAxis.FORWARD, tick),
                controls.value(StructureControls.ControlAxis.BACK, tick),
                controls.value(StructureControls.ControlAxis.LEFT, tick),
                controls.value(StructureControls.ControlAxis.RIGHT, tick),
                controls.value(StructureControls.ControlAxis.UP, tick),
                controls.value(StructureControls.ControlAxis.DOWN, tick), ShipBoost.held(body, tick), true);
        final StructureFrame frame = context.frame();
        final double[] nose = nose(frame);
        final double pitch = Math.toDegrees(Math.asin(Math.clamp(nose[1], -1.0, 1.0)));
        final double heading = heading(nose);
        // Its reactor burns its deuterium as it flies; with none left it makes nothing, and its boost cannot be held.
        // With its console gone, the deuterium went with it.
        final AirReserveEntity keeper = keeper(level, body);
        final boolean fuelled = keeper != null && (this.grounded ? keeper.deuterium() > 0
                : keeper.burn(ShipFlightModel.TICK / REACTOR_LOAD_SECONDS));
        // A part with holes in it does as much as the share of its blocks still in it, as its console counts them.
        final ShipFlightModel.Performance whole = keeper == null ? this.ship : keeper.performance().orElse(this.ship);
        if (this.pulse.isPresent()) {
            return ShipPulse.jumping(level, body, now, frame, this, helm, keeper);
        }
        // Going its fixed way down or up, it goes as its sequence has it, its pilot's keys doing nothing meanwhile.
        if (this.sequence.isPresent()) {
            return settling(level, body, now, frame, this.sequence.get(), whole, keeper);
        }
        // Its pulse jump's key held where it may jump, its drive spools, the reactor burning for it; spooled, it jumps.
        final boolean spooling = piloted && !this.grounded && ShipPulse.held(body, tick) && fuelled
                && !ShipPulse.docked(body, tick) && ShipPulse.whyNot(level, body, now, nose, tick).isEmpty()
                && (keeper == null || keeper.burn(ShipFlightModel.TICK / REACTOR_LOAD_SECONDS
                * (PulseCourse.BURNS - 1)));
        final int spooled = ShipPulse.spool(body, spooling);
        // Its pilot taking the helm, holding any of its keys, lets its autopilot go; so does an autopilot done, and a
        // pad taken or a runway found not clear as the ship comes near.
        final Optional<ShipAutopilot> pilot = this.autopilot.filter(engaged -> !holding(helm)
                && !done(level, now, engaged, pitch)).flatMap(engaged -> landingLookedAt(level, body, now, engaged));
        final ShipFlight self = pilot.equals(this.autopilot) ? this : engaged(pilot);
        final int altitude = ShipAltitude.of(level, now.x(), body.worldBox().minY, now.z());
        if (pilot.isPresent() && pilot.get().mode() == ShipAutopilot.Mode.DOCK) {
            return self.docking(level, body, now, pilot.get(), pitch, whole, keeper, altitude);
        }
        ShipFlightModel.Held held = helm;
        ShipReadings.Pilot shown = ShipReadings.Pilot.NONE;
        final ShipFlightModel.Air around = air(level, now, body);
        if (pilot.isPresent() && pilot.get().mode() == ShipAutopilot.Mode.LAND) {
            final Vec3 spot = pilot.get().spot().orElseThrow();
            final double dy = spot.y - body.worldBox().minY;
            // Its throttle held for the air round it: in thin air or none, the same throttle flies it faster.
            final double cruise = ShipFlightModel.cruiseIn(around.density());
            held = pilot.get().runway().isPresent()
                    ? ShipAutopilots.runway(this.state, heading, pitch, spot.x - now.x(), dy, spot.z - now.z(),
                    pilot.get().runway().get(), this.grounded, cruise)
                    : ShipAutopilots.land(this.state, heading, pitch, spot.x - now.x(), dy, spot.z - now.z(),
                    cruise);
            shown = ShipReadings.Pilot.of(ShipAutopilot.Mode.LAND, spot, Math.hypot(spot.x - now.x(),
                    spot.z - now.z()), this.state.speed(), false, 0, 0);
        } else if (pilot.isPresent() && SystemSpaces.systemOf(level.dimension()).isPresent()) {
            held = ShipAutopilots.settle(pitch, now.y() - SystemLayout.ORBIT_Y);
            shown = levelling(now, nose, this.state.speed() * nose[1]);
        } else if (pilot.isPresent()) {
            held = ShipAutopilots.orbit(this.state, pitch);
            shown = climbing(level, now, nose, altitude, this.state.speed() * nose[1]);
        }
        // On feet, hovering near the land with DOWN held, by its pilot or by LAND over its spot, it comes down by
        // itself; standing, UP held, it goes up by itself: its fixed ways down onto the land and up off it.
        final Optional<ShipSequence> begun = begun(level, now, held, around, whole, tick);
        if (begun.isPresent()) {
            return self.sequenced(begun).settling(level, body, now, frame, begun.get(), whole, keeper);
        }
        final ShipFlightModel.Tick next = ShipFlightModel.step(this.state, fuelled ? held : held.unboosted(),
                around, whole, pitch);
        if (keeper != null) {
            keeper.flew(ShipReadings.of(next, this.grounded, altitude, shown, ShipPulse.shown(body, spooled, tick)));
        }
        final Step flown = self.flownOn(level, body, now, frame, next, false);
        final Step out = spooled >= ShipPulse.SPOOL_TICKS && flown.next() instanceof ShipFlight after
                ? new Step(flown.pose(), after.jumping(ShipPulse.Jump.begun())) : flown;
        if (out.next() instanceof ShipFlight after && after.grounded() != this.grounded) {
            groundChanged(level, body, after.grounded());
        }
        return out;
    }

    /** Which way {@code nose} points, in degrees east of north, as a compass reads it. */
    public static double heading(final double[] nose) {
        return Math.floorMod(Math.round(Math.toDegrees(Math.atan2(nose[0], -nose[2])) * 1000), 360_000) / 1000.0;
    }

    /** Which way its nose points in the world, standing as {@code frame}, as a unit vector. */
    public double[] noseIn(final StructureFrame frame) {
        return nose(frame);
    }

    @Override
    public ResourceLocation type() {
        return TYPE;
    }

    /* The rule reads its pilot's controls, which only the structure itself holds, and the land and air round it. */
    @Override
    public boolean readsWorld() {
        return true;
    }

    /*
     * Its tick on from {@code now}, as {@code next} turns, pitches and flies it, the land ahead loaded first; meeting
     * the land {@code gentle}, as its fixed way down brings it, unharmed.
     */
    private Step flownOn(final ServerLevel level, final MovingStructure body, final StructurePose now,
                         final StructureFrame frame, final ShipFlightModel.Tick next, final boolean gentle) {
        StructurePose turned = next.turn() == 0 ? now : now.turnedBy(0, 1, 0, Math.toRadians(next.turn()));
        if (next.pitch() != 0) {
            final double[] across = levelRight(new StructureFrame(turned, frame.pivotX(), frame.pivotY(),
                    frame.pivotZ()));
            if (across.length > 0) {
                turned = turned.turnedBy(across[0], 0, across[2], Math.toRadians(next.pitch()));
            }
        }
        turned = banked(turned, frame, this.grounded ? 0 : ShipFlightModel.bankFor(next.state().yawRate(),
                next.state().speed()), Math.abs(next.state().pitchRate()) > STILL);
        final double[] way = nose(new StructureFrame(turned, frame.pivotX(), frame.pivotY(), frame.pivotZ()));
        final double ahead = next.state().speed() * ShipFlightModel.TICK;
        final double up = (next.state().rise() - next.state().sink()) * ShipFlightModel.TICK;
        if (next.state().speed() > LOADS_FROM) {
            holdAhead(level, now, way, ahead * AHEAD);
        }
        if (!SpaceAhead.ready(level, now.x() + way[0] * ahead, now.y(), now.z() + way[2] * ahead)) {
            // Land not going yet would freeze it there: it waits on its way, as it flew, till the land goes. Nothing of
            // its flight goes on meanwhile: a turn or a pitch held while it waited would have gathered unseen, to
            // swing it all at once as it went on.
            return new Step(now, flying(this.state, this.grounded));
        }
        return flown(level, body, now, turned, way[0] * ahead, way[1] * ahead + up, way[2] * ahead, next.state(),
                gentle);
    }

    /*
     * A tick of DOCK: its throttle closed, it slows along its nose; stopped, it drifts on its thrusters till its
     * collar stands off the other ship's, in line with it, then closes till they touch, and holds there, turning all
     * the while to face the other's collar, collar to collar, nose by nose; the other gone, or either with no collar,
     * it lets the autopilot go.
     */
    private Step docking(final ServerLevel level, final MovingStructure body, final StructurePose now,
                         final ShipAutopilot pilot, final double pitch, final ShipFlightModel.Performance whole,
                         final @Nullable AirReserveEntity keeper, final int altitude) {
        final MovingStructure other = pilot.other().map(id -> MovingStructures.byId(level, id)).orElse(null);
        final Optional<Vec3> ours = ShipCollars.mouth(level, body);
        final Optional<Vec3> theirs = other == null || !(other.motion() instanceof ShipFlight)
                ? Optional.empty() : ShipCollars.mouth(level, other);
        if (ours.isEmpty() || theirs.isEmpty()) {
            return new Step(now, engaged(Optional.empty()));
        }
        final ShipFlight them = (ShipFlight) other.motion();
        final StructureFrame their = other.frame();
        final double[] axis = {their.turnX(0, 1, 0), their.turnY(0, 1, 0), their.turnZ(0, 1, 0)};
        final StructurePose facing = facing(now, them, their);
        final double off = now.angleTo(facing);
        final Vec3 offset = theirs.get().subtract(ours.get());
        final Vec3 was = pilot.drift();
        final boolean stopped = this.state.speed() < LANDED_SPEED;
        final ShipAutopilots.Docking docking = ShipAutopilots.dock(new double[] {offset.x, offset.y, offset.z}, axis,
                Math.toDegrees(off), new double[] {was.x, was.y, was.z});
        if (docking.touching() && docking.aligned()) {
            // Collar to collar, in line: the two are made one, its autopilot done ({@link ShipDocks}).
            ShipDocks.join(level, body, other);
        }
        final Vec3 drift = stopped ? new Vec3(docking.drift()[0], docking.drift()[1], docking.drift()[2]) : was;
        final ShipFlightModel.Tick next = ShipFlightModel.step(this.state, BRAKING, air(level, now, body), whole,
                pitch);
        if (keeper != null) {
            final double closing = offset.length() < STILL ? 0 : drift.dot(offset.normalize());
            keeper.flew(ShipReadings.of(next, this.grounded, altitude, ShipReadings.Pilot.of(ShipAutopilot.Mode.DOCK,
                    theirs.get(), offset.length(), closing, docking.aligned(), 0, 0), ShipReadings.Pulse.NONE));
        }
        final StructurePose turned = off < STILL ? now
                : StructurePose.between(now, facing, Math.min(1, Math.toRadians(DOCK_TURNS) * ShipFlightModel.TICK
                / off));
        final double[] nose = nose(frameOf(body, now));
        final double ahead = next.state().speed() * ShipFlightModel.TICK;
        final StructurePose moved = turned.movedTo(now.x() + nose[0] * ahead + drift.x * ShipFlightModel.TICK,
                now.y() + nose[1] * ahead + drift.y * ShipFlightModel.TICK,
                now.z() + nose[2] * ahead + drift.z * ShipFlightModel.TICK);
        return engaged(Optional.of(pilot.drifting(drift))).still(now, moved, next.state(), false);
    }

    /*
     * How it stands, where it stands {@code now}, facing {@code them}, standing as {@code their}: its collar's top
     * turned to the other's, so the two face each other, and its nose the way the other's points.
     */
    private StructurePose facing(final StructurePose now, final ShipFlight them, final StructureFrame their) {
        final double yaw = Math.atan2(them.noseX, them.noseZ) - Math.atan2(this.noseX, this.noseZ);
        final StructurePose over = StructurePose.turned(now.x(), now.y(), now.z(), 0, 1, 0, yaw)
                .then(StructurePose.turned(0, 0, 0, them.noseX, 0, them.noseZ, Math.PI));
        final StructurePose at = their.pose();
        return over.then(new StructurePose(0, 0, 0, at.qx(), at.qy(), at.qz(), at.qw()));
    }

    /*
     * Its flight turned {@code turned}, rolled about its nose towards {@code bank} degrees to its left, as a craft
     * leans into its turns: level again as its turn falls away, on the land, and after docking rolled it. Over the
     * top of a loop, upside down while its pilot still {@code pitching}, it is left be, so the loop goes round; let
     * go, it rights itself.
     */
    private StructurePose banked(final StructurePose turned, final StructureFrame frame, final double bank,
                                 final boolean pitching) {
        final StructureFrame at = new StructureFrame(turned, frame.pivotX(), frame.pivotY(), frame.pivotZ());
        final double[] n = nose(at);
        final double[] level = {-n[1] * n[0], 1 - n[1] * n[1], -n[1] * n[2]};
        final double length = Math.sqrt(level[0] * level[0] + level[1] * level[1] + level[2] * level[2]);
        if (length < UPRIGHT_NOSE) {
            return turned;
        }
        final double ux = at.turnX(0, 1, 0);
        final double uy = at.turnY(0, 1, 0);
        final double uz = at.turnZ(0, 1, 0);
        final double lx = level[0] / length;
        final double ly = level[1] / length;
        final double lz = level[2] / length;
        final double sin = (uy * lz - uz * ly) * n[0] + (uz * lx - ux * lz) * n[1] + (ux * ly - uy * lx) * n[2];
        final double fromLevel = Math.atan2(sin, ux * lx + uy * ly + uz * lz);
        if (pitching && Math.abs(fromLevel) > Math.PI / 2) {
            return turned;
        }
        final double off = fromLevel - Math.toRadians(bank);
        if (Math.abs(off) < Math.toRadians(LEVEL_WITHIN)) {
            return turned;
        }
        final double by = Math.copySign(Math.min(Math.abs(off), Math.toRadians(BANKS) * ShipFlightModel.TICK), off);
        return turned.turnedBy(n[0], n[1], n[2], by);
    }

    /*
     * The autopilot {@code pilot}, landing, its spot looked at once the ship comes near: a pad another ship has set
     * down on meanwhile, or a runway whose stretch is not clear once its land is loaded, has its pilot told and lets
     * go; a runway found clear flies on, not looked at again.
     */
    private Optional<ShipAutopilot> landingLookedAt(final ServerLevel level, final MovingStructure body,
                                                    final StructurePose now, final ShipAutopilot pilot) {
        if (pilot.mode() != ShipAutopilot.Mode.LAND || pilot.spot().isEmpty()
                || Math.hypot(pilot.spot().get().x - now.x(), pilot.spot().get().z - now.z()) > RUNWAY_LOOKED_AT) {
            return Optional.of(pilot);
        }
        if (pilot.runway().isEmpty()) {
            return ShipLandings.taken(level, pilot.spot().get(), body)
                    ? toldWhy(level, body, ShipLandingTexts.PAD_TAKEN) : Optional.of(pilot);
        }
        if (pilot.cleared()) {
            return Optional.of(pilot);
        }
        final ShipLandings.Beacon beacon = new ShipLandings.Beacon(level.dimension(),
                BlockPos.containing(pilot.spot().get()), Direction.fromYRot(pilot.runway().get() + 180));
        final Optional<Boolean> clear = Runways.clear(level, beacon, body);
        if (clear.isEmpty()) {
            return Optional.of(pilot);
        }
        return clear.get() ? Optional.of(pilot.clearedRunway()) : toldWhy(level, body, ShipLandingTexts.RUNWAY_BLOCKED);
    }

    /* Its pilot at the helm told {@code why} its autopilot lets go: none engaged. */
    private static Optional<ShipAutopilot> toldWhy(final ServerLevel level, final MovingStructure body,
                                                   final TextKey why) {
        for (final ServerPlayer player : level.players()) {
            if (player.getVehicle() instanceof StructureSeatEntity seat && seat.helm() && seat.structure() == body) {
                player.displayClientMessage(GameText.component(why), true);
            }
        }
        return Optional.empty();
    }

    /*
     * Whether the autopilot {@code pilot} is done, the ship standing at {@code now}, its nose at {@code pitch}
     * degrees: LAND set down on its spot, not only on the land, as it stood before it took off, or, onto a runway,
     * stopped on its stretch; ORBIT over the line in space, level on the plane of the low orbits.
     */
    private boolean done(final ServerLevel level, final StructurePose now, final ShipAutopilot pilot,
                         final double pitch) {
        return switch (pilot.mode()) {
            case LAND -> this.grounded && this.state.speed() < LANDED_SPEED && pilot.spot().map(spot -> pilot.runway()
                    .map(runway -> ShipAutopilots.onRunway(spot.x - now.x(), spot.z - now.z(), runway))
                    .orElse(Math.hypot(spot.x - now.x(), spot.z - now.z()) <= ARRIVED)).orElse(true);
            case ORBIT -> SystemSpaces.systemOf(level.dimension()).isPresent()
                    && ShipAutopilots.settled(pitch, this.state.pitchRate(), now.y() - SystemLayout.ORBIT_Y);
            case DOCK -> false;
        };
    }

    /*
     * What ORBIT shows once over the line: its caret ahead on the plane of the low orbits, where it levels the ship
     * out.
     */
    private static ShipReadings.Pilot levelling(final StructurePose now, final double[] nose, final double climb) {
        final double across = Math.hypot(nose[0], nose[2]);
        final Vec3 ahead = across < STILL ? new Vec3(now.x(), SystemLayout.ORBIT_Y, now.z())
                : new Vec3(now.x() + nose[0] / across * CARET_AHEAD, SystemLayout.ORBIT_Y,
                now.z() + nose[2] / across * CARET_AHEAD);
        return ShipReadings.Pilot.of(ShipAutopilot.Mode.ORBIT, ahead, 0, climb, false, 0, 0);
    }

    /*
     * What ORBIT shows: its caret on the climb ahead, how high the climb tops out over the sea, where its world
     * becomes its space, and how long till then at the rate it climbs.
     */
    private static ShipReadings.Pilot climbing(final ServerLevel level, final StructurePose now, final double[] nose,
                                               final int altitude, final double climb) {
        final double across = Math.hypot(nose[0], nose[2]);
        final double up = Math.sin(Math.toRadians(ShipAutopilots.CLIMB_PITCH));
        final double flat = Math.cos(Math.toRadians(ShipAutopilots.CLIMB_PITCH));
        final Vec3 ahead = across < STILL ? new Vec3(now.x(), now.y() + CARET_AHEAD, now.z()) : new Vec3(now.x()
                + nose[0] / across * flat * CARET_AHEAD, now.y() + up * CARET_AHEAD, now.z() + nose[2] / across
                * flat * CARET_AHEAD);
        final int apogee = SpaceClimbs.ceiling(level) - FarMaps.seaOf(level);
        final int seconds = climb > STILL && altitude != ShipAltitude.NONE
                ? (int) Math.round(Math.max(0, apogee - altitude) / climb) : 0;
        return ShipReadings.Pilot.of(ShipAutopilot.Mode.ORBIT, ahead, 0, climb, false, apogee, seconds);
    }

    /*
     * The fixed way down or up a ship on feet that can hold itself up where it is begins at {@code tick}, holding
     * {@code held}: standing, UP held, its way up; hovering within {@link ShipSequence#LANDS_FROM} over the land,
     * DOWN held, its way down onto the land under it, going on at the speed it comes down at. None otherwise.
     */
    private Optional<ShipSequence> begun(final ServerLevel level, final StructurePose now,
                                         final ShipFlightModel.Held held, final ShipFlightModel.Air around,
                                         final ShipFlightModel.Performance whole, final long tick) {
        if (whole.gear() != ShipFlightModel.Gear.LEGS || !hoversAt(level, now.y(), whole)) {
            return Optional.empty();
        }
        // Standing on the land, not only told so the tick before: a ship set high up still thinks it stands.
        if (this.grounded && around.height() < STANDING) {
            return held.up() > 0 ? Optional.of(ShipSequence.takingOff(tick)) : Optional.empty();
        }
        final boolean near = this.state.speed() < ShipFlightModel.HOVER_BELOW && around.height() >= 0
                && around.height() < ShipSequence.LANDS_FROM;
        return near && held.down() > 0 ? Optional.of(ShipSequence.landing(tick, around.height(),
                Math.max(0, this.state.sink() - this.state.rise()))) : Optional.empty();
    }

    /*
     * A tick of its fixed way down or up, {@code going}: straight down or up by as far as its way goes this tick, its
     * nose as it is, meeting the land gently however it meets it; coming down, its time up short of the land, on down
     * slowly till it stands. Down, once it stands on the land, it is at rest; up, its time up, it hovers, the helm its
     * pilot's again. Its gear is down coming down and on the land, folded away going up once off it.
     */
    private Step settling(final ServerLevel level, final MovingStructure body, final StructurePose now,
                          final StructureFrame frame, final ShipSequence going,
                          final ShipFlightModel.Performance whole, final @Nullable AirReserveEntity keeper) {
        final long tick = level.getGameTime();
        final double way = going.landing() && going.over(tick) ? ShipSequence.CREEPS * ShipFlightModel.TICK
                : going.gone(tick) - going.gone(tick - 1);
        final double rise = (going.landing() ? -way : way) / ShipFlightModel.TICK;
        // What its nozzles and thrusters do holding it still there, as for a pilot at the helm holding nothing: so
        // they hold it once the helm is its pilot's again.
        final ShipFlightModel.Tick held = ShipFlightModel.step(new ShipFlightModel.State(0, 0, this.state.throttle(),
                0, this.state.nozzles()), AT_THE_HELM, air(level, now, body), whole, 0);
        final ShipFlightModel.Tick next = new ShipFlightModel.Tick(new ShipFlightModel.State(0, 0,
                held.state().throttle(), rise, held.state().nozzles()), 0, 0, false, 0, false, held.bells(),
                going.landing() || this.grounded, held.lifting(), held.thrusting(), held.breathing());
        if (keeper != null) {
            // LAND setting it down on its spot shows still, the way down its last stretch.
            final ShipReadings.Pilot shown = this.autopilot.filter(pilot -> pilot.mode() == ShipAutopilot.Mode.LAND)
                    .flatMap(ShipAutopilot::spot).map(spot -> ShipReadings.Pilot.of(ShipAutopilot.Mode.LAND, spot,
                            Math.hypot(spot.x - now.x(), spot.z - now.z()), 0, false, 0, 0))
                    .orElse(ShipReadings.Pilot.NONE);
            keeper.flew(ShipReadings.of(next, this.grounded, ShipAltitude.of(level, now.x(), body.worldBox().minY,
                    now.z()), shown, ShipPulse.shown(body, 0, tick)));
        }
        final Step flown = flownOn(level, body, now, frame, next, true);
        if (!(flown.next() instanceof ShipFlight after)) {
            return flown;
        }
        final boolean done = going.landing() ? after.grounded() : going.over(tick);
        final ShipFlight out = !done ? after : after.with(going.landing() ? ShipFlightModel.State.RESTING
                : new ShipFlightModel.State(0, 0, after.state().throttle(), 0, after.state().nozzles()))
                .sequenced(Optional.empty());
        if (out.grounded() != this.grounded) {
            groundChanged(level, body, out.grounded());
        }
        return new Step(flown.pose(), out);
    }

    /*
     * {@code body} came down onto the land, or lifted off it ({@code grounded}): its boarding stair follows, where its
     * outer door is open; lifted off, its place is where everyone aboard last took off from in this world.
     */
    private static void groundChanged(final ServerLevel level, final MovingStructure body, final boolean grounded) {
        ShipStairs.groundChanged(level, body, grounded);
        if (!grounded) {
            ShipLiftOffs.liftedOff(level, body);
        }
    }

    /* Whether its pilot holds any of the helm's keys, taking the helm back from the autopilot. */
    private static boolean holding(final ShipFlightModel.Held held) {
        return held.forward() > 0 || held.back() > 0 || held.left() > 0 || held.right() > 0 || held.up() > 0
                || held.down() > 0 || held.boost();
    }

    /*
     * The step that takes {@code body} from {@code now}, turned to {@code turned}, on by {@code dx, dy, dz}: resting on
     * the land it comes down on, stepping up what is low enough, and stopped short by the land it would fly into; as
     * hard as it met the land, or unharmed meeting it {@code gentle}.
     */
    private Step flown(final ServerLevel level, final MovingStructure body, final StructurePose now,
                       final StructurePose turned, final double dx, final double dy, final double dz,
                       final ShipFlightModel.State next, final boolean gentle) {
        // Coming down, it may rise back as far as it came down and a step, to stand on the land it came down on.
        final double most = ShipGround.STEP + Math.max(0, -dy);
        final StructurePose moved = turned.movedTo(now.x() + dx, now.y() + dy, now.z() + dz);
        final ShipGround.Contact meets = ShipGround.meet(level, body, frameOf(body, moved), most);
        if (meets.unloaded()) {
            // Land not loaded yet where it would go: it waits there as it flew till the land loads, as it does for the
            // land ahead of its nose. Taken for land, a wing reaching into a chunk still loading stopped it dead in
            // the air, held on nothing, and let it fall.
            return new Step(now, flying(this.state, this.grounded));
        }
        if (!meets.blocked()) {
            if (meets.touching() && !this.grounded && dy < 0 && !gentle) {
                // Touching down: as hard as it came down.
                ShipImpacts.met(level, body, -dy / ShipFlightModel.TICK);
            }
            return still(now, moved.movedTo(moved.x(), moved.y() + meets.rise(), moved.z()),
                    meets.touching() ? stood(next) : next, meets.touching());
        }
        if (dy >= 0 && ShipGround.meet(level, body, frameOf(body, now)).blocked()) {
            // Already in the land where it stands, built into it or set there: it flies on out of it, never deeper.
            return still(now, moved, next, false);
        }
        // Run into land: it stops where it was, as hard as it flew into it, holed where it met it, only coming down
        // onto what is under it. Going up, it stops climbing too: else it would run into what is over it again each
        // tick, as hard.
        final double way = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (!gentle && way > 0) {
            ShipImpacts.met(level, body, way / ShipFlightModel.TICK, dx / way, dy / way, dz / way);
        }
        final ShipFlightModel.State stopped = new ShipFlightModel.State(0, next.sink(), next.throttle(),
                dy > 0 ? 0 : next.rise(), next.nozzles());
        final StructurePose dropped = turned.movedTo(now.x(), now.y() + Math.min(0, dy), now.z());
        final ShipGround.Contact under = ShipGround.meet(level, body, frameOf(body, dropped), most);
        if (!under.blocked()) {
            return still(now, dropped.movedTo(dropped.x(), dropped.y() + under.rise(), dropped.z()),
                    under.touching() ? stood(stopped) : stopped, under.touching());
        }
        return new Step(now, flying(stood(stopped), true));
    }

    /* The step to {@code to}, or none where it barely moved: a ship at rest sends nothing. */
    private Step still(final StructurePose now, final StructurePose to, final ShipFlightModel.State next,
                       final boolean landed) {
        if (to.distanceTo(now) < STILL && to.angleTo(now) < STILL) {
            return new Step(now, flying(next, landed));
        }
        return new Step(to, flying(next, landed));
    }

    /* Its flight standing as {@code next}, on the land or not. */
    private ShipFlight flying(final ShipFlightModel.State next, final boolean landed) {
        return new ShipFlight(next, this.noseX, this.noseZ, this.ship, landed, this.console, this.autopilot,
                this.pulse, this.sequence);
    }

    /* Its flight going its fixed way down or up as {@code going} has it, or out of it with none. */
    private ShipFlight sequenced(final Optional<ShipSequence> going) {
        return new ShipFlight(this.state, this.noseX, this.noseZ, this.ship, this.grounded, this.console,
                this.autopilot, this.pulse, going);
    }

    /* Its console, which shows its flight and keeps its reactor's deuterium, where its yard's land is loaded. */
    private @Nullable AirReserveEntity keeper(final ServerLevel level, final MovingStructure body) {
        final Optional<BlockPos> at = consoleIn(body);
        return at.isPresent() && level.isLoaded(at.get())
                && level.getBlockEntity(at.get()) instanceof AirReserveEntity keeper ? keeper : null;
    }

    /*
     * The land on its way loads before it gets there, and stays going while it passes: the chunks round each one from
     * where it stands {@code far} blocks on along {@code way}, so every block and seat of it keeps going, not only its
     * middle; a seat in a chunk not going would stop there, its sitter left behind.
     */
    private static void holdAhead(final ServerLevel level, final StructurePose now, final double[] way,
                                  final double far) {
        for (double along = 0; along < far + HELD_EVERY; along += HELD_EVERY) {
            final double at = Math.min(far, along);
            SpaceAhead.holdAround(level, now.x() + way[0] * at, now.y(), now.z() + way[2] * at);
        }
    }

    /* Its flight standing on the land: it sinks no more and comes down no further. */
    private static ShipFlightModel.State stood(final ShipFlightModel.State next) {
        return new ShipFlightModel.State(next.speed(), 0, next.throttle(), Math.max(0, next.rise()),
                next.nozzles());
    }

    /**
     * Whether a ship of {@code ship} hovers at the height {@code y} of {@code level}: its nozzles in the air there and
     * its thrusters together hold it up ({@link ShipFlightModel#hovers}).
     */
    public static boolean hoversAt(final ServerLevel level, final double y, final ShipFlightModel.Performance ship) {
        final DimensionRules rules = DimensionRulesData.of(level);
        return ShipFlightModel.hovers(ship, rules.at(y).pressure() / SEA_PRESSURE,
                ShipFlightModel.GRAVITY * Math.max(0.0, rules.gravityAt(y)));
    }

    /*
     * The air round {@code body} standing at {@code now}: its world's at that height, whether it is empty, whether it
     * stood on the land, and how high over the land it is.
     */
    private ShipFlightModel.Air air(final ServerLevel level, final StructurePose now, final MovingStructure body) {
        final DimensionRules rules = DimensionRulesData.of(level);
        final Climate climate = rules.at(now.y());
        final double gravity = rules.gravityAt(now.y());
        final double density = climate.pressure() / SEA_PRESSURE;
        final BlockPos under = BlockPos.containing(now.x(), now.y(), now.z());
        // Over land not loaded yet, it is taken to be as near as the land could stand, at the world's top, so it comes
        // down no faster than it would over land that high; never so near that its gear comes down or its boost stops.
        final double height = level.isLoaded(under) ? body.worldBox().minY - level.getHeight(
                Heightmap.Types.MOTION_BLOCKING, under.getX(), under.getZ())
                : Math.max(EMPTY_OVER, body.worldBox().minY - level.getMaxBuildHeight());
        final boolean empty = density <= 0 || gravity <= 0 || height >= EMPTY_OVER;
        return new ShipFlightModel.Air(density, gravity, empty, this.grounded, height);
    }

    /*
     * Its right, across its nose, laid level: what its nose pitches about. Through a loop its right stays put, so its
     * nose goes up and over the top and round; banked, its pitch stays level. None rolled on its side, its right
     * straight up or down.
     */
    private double[] levelRight(final StructureFrame frame) {
        final double x = frame.turnX(-this.noseZ, 0, this.noseX);
        final double z = frame.turnZ(-this.noseZ, 0, this.noseX);
        final double length = Math.hypot(x, z);
        return length < STILL ? new double[0] : new double[] {x / length, 0, z / length};
    }

    /* Which way its nose points in the world, standing as {@code frame}. */
    private double[] nose(final StructureFrame frame) {
        final double x = frame.turnX(this.noseX, 0, this.noseZ);
        final double y = frame.turnY(this.noseX, 0, this.noseZ);
        final double z = frame.turnZ(this.noseX, 0, this.noseZ);
        final double length = Math.sqrt(x * x + y * y + z * z);
        return length < STILL ? new double[] {0, 0, -1} : new double[] {x / length, y / length, z / length};
    }

    private static StructureFrame frameOf(final MovingStructure body, final StructurePose pose) {
        return new StructureFrame(pose, body.pivotX(), body.pivotY(), body.pivotZ());
    }

    /* The block of {@code body}'s yard its pivot is in: a yard moves it with its blocks, whole blocks at a time. */
    private static BlockPos pivot(final MovingStructure body) {
        return BlockPos.containing(body.pivotX(), body.pivotY(), body.pivotZ());
    }
}
