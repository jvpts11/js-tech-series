/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.catalogue;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.catalogue.CapsuleFlight;
import dev.jstech.computers.catalogue.CatalogueContent;
import dev.jstech.computers.catalogue.DeliveryCapsule;
import dev.jstech.core.client.effect.ClientEffects;
import dev.jstech.core.client.model.kit.IKitDriver;
import dev.jstech.core.client.model.kit.KitEntityRenderer;
import dev.jstech.core.model.ModelAnimator;
import dev.jstech.core.model.ModelPose;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * What a player sees of a delivery capsule (computers/docs/design/survival.md): its model, its petals and legs turned
 * as {@link CapsuleFlight} has them, and round it the fire of its fall, its trail, its four jets, the dust they push out
 * of the ground, and the gas its petals let go of.
 */
public final class CapsuleShow {

    /* What each capsule in sight holds of the effects that go on; let go of with it. */
    private static final Map<DeliveryCapsule, Held> SHOWN = new WeakHashMap<>();
    private static final ResourceLocation ENTRY = effect("entry");
    private static final ResourceLocation JET = effect("jet");
    private static final ResourceLocation DUST = effect("dust");
    private static final ResourceLocation BURST = effect("burst");
    private static final ResourceLocation LANDING = effect("landing");
    private static final ResourceLocation GAS = effect("gas");
    private static final Vec3 UP = new Vec3(0.0, 1.0, 0.0);
    private static final Vec3 DOWN = new Vec3(0.0, -1.0, 0.0);
    /* Its four nozzles, from its middle, and how high over its foot they and its middle are, in blocks. */
    private static final double NOZZLE = 6.5 / 16.0;
    private static final double MOUTH = 0.12;
    private static final double MIDDLE = 1.0;
    private static final List<Vec3> NOZZLES = List.of(new Vec3(NOZZLE, MOUTH, NOZZLE), new Vec3(-NOZZLE, MOUTH, NOZZLE),
            new Vec3(NOZZLE, MOUTH, -NOZZLE), new Vec3(-NOZZLE, MOUTH, -NOZZLE));
    /* From how high its jets reach the ground, in blocks. */
    private static final double REACHES = 9.0;
    private static final double HINGE = 0.75;

    private CapsuleShow() {
    }

    /** Hears every capsule's ticks on the client, once, as the client is set up. */
    public static void listen() {
        DeliveryCapsule.shown(CapsuleShow::tick);
    }

    /** Has the game draw capsules. */
    public static void registerRenderer(final EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(CatalogueContent.CAPSULE.get(), context -> KitEntityRenderer.of(context,
                CatalogueContent.CAPSULE_MODEL.id(), new Bones()));
    }

    private static void tick(final DeliveryCapsule capsule) {
        final Held held = SHOWN.computeIfAbsent(capsule, one -> new Held(new Object(), new Object(),
                List.of(new Object(), new Object(), new Object(), new Object())));
        final int age = (int) capsule.age(0);
        final int taken = (int) capsule.taken(0);
        final boolean there = !capsule.isRemoved();
        final boolean burns = there && CapsuleFlight.burns(age, taken);
        keep(held.entry(), there && CapsuleFlight.enters(age), ENTRY, () -> capsule.position().add(0.0, MIDDLE, 0.0),
                () -> behind(capsule));
        for (int i = 0; i < NOZZLES.size(); i++) {
            final Vec3 nozzle = NOZZLES.get(i);
            keep(held.jets().get(i), burns, JET, () -> capsule.position().add(nozzle), () -> DOWN);
        }
        keep(held.dust(), burns && CapsuleFlight.height(age, taken) < REACHES, DUST, capsule::lands, () -> UP);
        if (!there) {
            SHOWN.remove(capsule);
            return;
        }
        if (age == CapsuleFlight.BRAKES) {
            ClientEffects.play(BURST, capsule.position().add(0.0, MIDDLE, 0.0), UP);
        } else if (age == CapsuleFlight.LANDS) {
            ClientEffects.play(LANDING, capsule.lands(), UP);
        } else if (age == CapsuleFlight.OPENS) {
            for (final Vec3 way : List.of(new Vec3(1, 0.3, 0), new Vec3(-1, 0.3, 0), new Vec3(0, 0.3, 1),
                    new Vec3(0, 0.3, -1))) {
                ClientEffects.play(GAS, capsule.lands().add(way.scale(HINGE)).add(0.0, HINGE, 0.0), way.normalize());
            }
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

    /* The way it comes from, which its fire streams back along. */
    private static Vec3 behind(final DeliveryCapsule capsule) {
        final Vec3 back = new Vec3(capsule.xo, capsule.yo, capsule.zo).subtract(capsule.position());
        return back.lengthSqr() < 1.0E-6 ? UP : back.normalize();
    }

    private static ResourceLocation effect(final String name) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "capsule/" + name);
    }

    /* The holders of the effects that go on round one capsule. */
    private record Held(Object entry, Object dust, List<Object> jets) {
    }

    /* Turns its petals on their hinges and its legs on theirs, and hides the parcel once it is taken. */
    private static final class Bones implements IKitDriver<DeliveryCapsule> {

        private static final int SIDES = 4;
        /* How far in its petals lean while it is shut, and how far out they fall, in degrees. */
        private static final float LEANS = 14.0F;
        private static final float FALLS = 92.0F;
        /* Its legs, folded up along its sides and standing, from straight down, in degrees. */
        private static final float FOLDED = 160.0F;
        private static final float STANDS = 48.0F;
        /* How far its feet give as it lands, in pixels. */
        private static final float GIVES = 2.2F;

        @Override
        public void drive(final DeliveryCapsule capsule, final ModelAnimator animator, final double seconds) {
        }

        @Override
        public boolean movesBones() {
            return true;
        }

        @Override
        public void move(final DeliveryCapsule capsule, final ModelPose pose, final double seconds) {
            final float partial = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
            final double age = capsule.age(partial);
            final double taken = capsule.taken(partial);
            final float petals = LEANS - (LEANS + FALLS) * (float) CapsuleFlight.open(age, taken);
            final float legs = FOLDED - (FOLDED - STANDS) * (float) CapsuleFlight.legs(age, taken);
            for (int i = 0; i < SIDES; i++) {
                turn(pose, "petal_" + i, petals);
                turn(pose, "leg_" + i, legs);
                turn(pose, "foot_" + i, -legs);
            }
            final int base = pose.index("base");
            if (base >= 0) {
                pose.addMove(base, 0.0F, -GIVES * (float) CapsuleFlight.sinks(age), 0.0F);
            }
            final int parcel = pose.index("parcel");
            if (parcel >= 0) {
                pose.setHidden(parcel, taken >= 0.0);
            }
        }

        private static void turn(final ModelPose pose, final String bone, final float degrees) {
            final int at = pose.index(bone);
            if (at >= 0) {
                pose.addEuler(at, degrees, 0.0F, 0.0F);
            }
        }
    }
}
