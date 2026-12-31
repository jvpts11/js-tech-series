/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.catalogue;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.catalogue.CatalogueContent;
import dev.jstech.computers.catalogue.DeliveryRocket;
import dev.jstech.computers.catalogue.RocketFlight;
import dev.jstech.core.client.effect.ClientEffects;
import dev.jstech.core.client.model.kit.IKitDriver;
import dev.jstech.core.client.model.kit.KitEntityRenderer;
import dev.jstech.core.model.ModelAnimator;
import dev.jstech.core.model.ModelPose;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * What a player sees of a delivery rocket (computers/docs/design/survival.md): its model, with its fins, legs, doors
 * and tray moved as {@link RocketFlight} has them, and round it the fire and the trail of its fall, the flame of its
 * engine, the dust that throws out of the ground, and the steam it lets go of once it stands.
 */
public final class RocketShow {

    /* What each rocket in sight holds of the effects that go on; let go of with it. */
    private static final Map<DeliveryRocket, Held> SHOWN = new WeakHashMap<>();
    private static final ResourceLocation ENTRY = effect("entry");
    private static final ResourceLocation TRAIL = effect("trail");
    private static final ResourceLocation JET = effect("jet");
    private static final ResourceLocation DUST = effect("dust");
    private static final ResourceLocation BURST = effect("burst");
    private static final ResourceLocation LANDING = effect("landing");
    private static final ResourceLocation STEAM = effect("steam");
    private static final Vec3 UP = new Vec3(0.0, 1.0, 0.0);
    /* How high over its feet it turns about, its bell's mouth and throat are, and its skirt's vents, in blocks. */
    private static final double MIDDLE = 2.6;
    private static final double MOUTH = 0.3;
    private static final double THROAT = 1.0;
    private static final double VENTS = 1.4;
    /* Where the trail of its climb begins, past the end of its flame. */
    private static final double BEHIND = -2.6;
    /* From how high its flame reaches the ground, in blocks. */
    private static final double REACHES = 12.0;
    /* How long after it lands it lets go of its steam, in ticks. */
    private static final int VENTS_AFTER = 4;

    private RocketShow() {
    }

    /** Hears every rocket's ticks on the client, once, as the client is set up. */
    public static void listen() {
        DeliveryRocket.shown(RocketShow::tick);
    }

    /** Has the game draw rockets. */
    public static void registerRenderer(final EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(CatalogueContent.ROCKET.get(), context -> KitEntityRenderer.of(context,
                CatalogueContent.ROCKET_MODEL.id(), new Bones()));
    }

    private static void tick(final DeliveryRocket rocket) {
        final Held held = SHOWN.computeIfAbsent(rocket, one -> new Held(new Object(), new Object(), new Object(),
                new Object()));
        final int age = (int) rocket.age(0);
        final int taken = (int) rocket.taken(0);
        final boolean there = !rocket.isRemoved();
        final boolean burns = there && RocketFlight.burns(age, taken);
        final boolean enters = there && RocketFlight.enters(age);
        keep(held.entry(), enters, ENTRY, () -> along(rocket, MOUTH), () -> axis(rocket));
        // Braking it leaves none: what its engine throws down would climb round it and hide it.
        keep(held.trail(), enters || there && taken >= RocketFlight.LIFTS, TRAIL,
                () -> along(rocket, RocketFlight.enters(rocket.age(0)) ? MIDDLE : BEHIND), () -> UP);
        // From the throat: a flame is first seen a little of its way down, which is the bell's mouth.
        keep(held.jet(), burns, JET, () -> along(rocket, THROAT), () -> axis(rocket).scale(-1.0));
        keep(held.dust(), burns && RocketFlight.height(age, taken) < REACHES, DUST, rocket::lands, () -> UP);
        if (!there) {
            SHOWN.remove(rocket);
            return;
        }
        if (age == RocketFlight.BRAKES) {
            ClientEffects.play(BURST, along(rocket, MOUTH), axis(rocket));
        } else if (age == RocketFlight.LANDS) {
            ClientEffects.play(LANDING, rocket.lands(), UP);
        } else if (age == RocketFlight.LANDS + VENTS_AFTER) {
            ClientEffects.play(STEAM, rocket.lands().add(0.0, VENTS, 0.0), UP);
        }
    }

    /* Holds the effect while {@code on}, starting it as it comes on and letting go of it as it goes off. */
    private static void keep(final Object holder, final boolean on, final ResourceLocation effect,
                             final Supplier<Vec3> at, final Supplier<Vec3> way) {
        final boolean plays = ClientEffects.holds(holder);
        if (on && !plays) {
            ClientEffects.hold(holder, effect, at, way);
        } else if (!on && plays) {
            ClientEffects.release(holder);
        }
    }

    /* The place {@code up} blocks over its feet along it, however it leans. */
    private static Vec3 along(final DeliveryRocket rocket, final double up) {
        return rocket.position().add(0.0, MIDDLE, 0.0).add(axis(rocket).scale(up - MIDDLE));
    }

    /* The way its nose points: back the way it came as it falls, straight up from the ground on. */
    private static Vec3 axis(final DeliveryRocket rocket) {
        final double lean = Math.toRadians(RocketFlight.lean(rocket.age(0)));
        return came(rocket.age(0)).scale(Math.sin(lean)).add(0.0, Math.cos(lean), 0.0);
    }

    /* The level way to where it comes from, one block long. */
    private static Vec3 came(final double age) {
        return new Vec3(RocketFlight.east(age), 0.0, RocketFlight.south(age)).normalize();
    }

    private static ResourceLocation effect(final String name) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "delivery_rocket/" + name);
    }

    /* The holders of the effects that go on round one rocket. */
    private record Held(Object entry, Object trail, Object jet, Object dust) {
    }

    /*
     * Leans it, and moves its fins, its legs, its doors and its tray. A leg is a beam on a hinge at the skirt with a
     * strut from higher up the hull to its middle, so the strut's turn and its reach follow from the leg's.
     */
    private static final class Bones implements IKitDriver<DeliveryRocket> {

        private static final int SIDES = 4;
        /* How far each moving part turns or goes, in degrees and pixels. */
        private static final float LEG_FOLDS = 134.0F;
        private static final float FOOT_FOLDS = -45.0F;
        private static final float FIN_FOLDS = 88.0F;
        private static final float DOOR_SWINGS = 118.0F;
        private static final float TRAY_GOES = 18.4F;
        /* How far it settles as it lands, and how its legs give, in pixels and degrees. */
        private static final float SETTLES = 2.4F;
        private static final float LEG_GIVES = 5.0F;
        /* Where a leg is hinged, its strut holds it and the hull holds the strut: up, and out as z, in pixels. */
        private static final double HINGE_Y = 23.36;
        private static final double HINGE_Z = -16.96;
        private static final double MOUNT_Y = 10.995;
        private static final double MOUNT_Z = -28.787;
        private static final double HOLD_Y = 32.32;
        private static final double HOLD_Z = -16.32;
        private static final double STRUT = Math.hypot(MOUNT_Y - HOLD_Y, MOUNT_Z - HOLD_Z);
        private static final double STRUT_WAY = Math.atan2(MOUNT_Z - HOLD_Z, MOUNT_Y - HOLD_Y);

        @Override
        public void drive(final DeliveryRocket rocket, final ModelAnimator animator, final double seconds) {
        }

        @Override
        public boolean movesBones() {
            return true;
        }

        @Override
        public void move(final DeliveryRocket rocket, final ModelPose pose, final double seconds) {
            final float partial = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
            final double age = rocket.age(partial);
            final double taken = rocket.taken(partial);
            final float sinks = (float) RocketFlight.sinks(age);
            lean(rocket, pose, age, sinks);
            final float folded = 1.0F - (float) RocketFlight.legs(age, taken);
            final float leg = LEG_FOLDS * folded + LEG_GIVES * sinks;
            final float fin = FIN_FOLDS * (1.0F - (float) RocketFlight.fins(age, taken));
            for (int i = 0; i < SIDES; i++) {
                turn(pose, "fin_" + i, fin, 0.0F);
                turn(pose, "leg_" + i, leg, 0.0F);
                turn(pose, "foot_" + i, FOOT_FOLDS * folded - LEG_GIVES * sinks, 0.0F);
                strut(pose, i, Math.toRadians(leg));
            }
            final float doors = DOOR_SWINGS * (float) RocketFlight.doors(age, taken);
            turn(pose, "door_l", 0.0F, doors);
            turn(pose, "door_r", 0.0F, -doors);
            shift(pose, "tray", 0.0F, -TRAY_GOES * (float) RocketFlight.tray(age, taken));
            final int parcel = pose.index("parcel");
            if (parcel >= 0) {
                pose.setHidden(parcel, taken >= 0.0);
            }
        }

        /* Leans the whole of it back the way it came, seen from the way its doors face, and lets it settle. */
        private static void lean(final DeliveryRocket rocket, final ModelPose pose, final double age,
                                 final float sinks) {
            final int whole = pose.index("rocket");
            if (whole < 0) {
                return;
            }
            final float degrees = (float) RocketFlight.lean(age);
            final Vec3 way = came(age).yRot((float) Math.toRadians(rocket.getYRot() - 180.0F));
            pose.addEuler(whole, degrees * (float) way.z, 0.0F, -degrees * (float) way.x);
            pose.addMove(whole, 0.0F, -SETTLES * sinks, 0.0F);
        }

        /* Turns the strut of a leg turned by {@code leg} to where it holds it now, and slides its ram out to there. */
        private static void strut(final ModelPose pose, final int side, final double leg) {
            final double y = MOUNT_Y - HINGE_Y;
            final double z = MOUNT_Z - HINGE_Z;
            final double toY = HINGE_Y + y * Math.cos(leg) - z * Math.sin(leg) - HOLD_Y;
            final double toZ = HINGE_Z + y * Math.sin(leg) + z * Math.cos(leg) - HOLD_Z;
            turn(pose, "strut_" + side, (float) Math.toDegrees(Math.atan2(toZ, toY) - STRUT_WAY), 0.0F);
            final double longer = (Math.hypot(toY, toZ) - STRUT) / STRUT;
            shift(pose, "ram_" + side, (float) ((MOUNT_Y - HOLD_Y) * longer), (float) ((MOUNT_Z - HOLD_Z) * longer));
        }

        private static void turn(final ModelPose pose, final String bone, final float x, final float y) {
            final int at = pose.index(bone);
            if (at >= 0) {
                pose.addEuler(at, x, y, 0.0F);
            }
        }

        private static void shift(final ModelPose pose, final String bone, final float y, final float z) {
            final int at = pose.index(bone);
            if (at >= 0) {
                pose.addMove(at, 0.0F, y, z);
            }
        }
    }
}
