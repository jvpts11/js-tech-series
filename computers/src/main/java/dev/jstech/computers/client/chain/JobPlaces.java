/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.chain;

import dev.jstech.core.client.model.kit.KitInstance;
import dev.jstech.core.client.model.kit.KitModel;
import dev.jstech.core.model.IAnimationListener;
import dev.jstech.core.model.ModelAnimation;
import dev.jstech.core.model.ModelAnimator;
import dev.jstech.core.model.ModelPose;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Where a machine that puts a computer together or writes one has what the game draws itself: the computer, a board, a
 * disk. Its model has a faceless bone for each, moved by its animations as the thing is brought in and taken away;
 * where the thing stands while it is worked on is the renderer's to say, and the bone says how far it is from there.
 */
public final class JobPlaces {

    /* Where each place stands while it is worked on, by the model and the place's name with its service's. */
    private static final Map<KitModel, Map<String, Matrix4f>> AT_WORK = new WeakHashMap<>();
    private static final String WORKING = "working";
    private static final String REFERENCE = "at_work";
    private static final float PIXELS = 16F;
    /* A bone shrunk below this, each way, has nothing at it. */
    private static final float GONE = 0.01F;

    private JobPlaces() {
    }

    /**
     * How the thing at the bone {@code bone} has moved since it stood where it is worked on, in blocks about the
     * model's origin; none while it is not there, its bone shrunk to nothing.
     *
     * @param service the service whose working animation says where that is, empty for the machine's first
     */
    public static @Nullable Matrix4f moved(final KitInstance instance, final String bone, final String service) {
        final int index = instance.pose().index(bone);
        if (index < 0) {
            return null;
        }
        final Matrix4f now = instance.world()[index];
        if (now.getScale(new Vector3f()).get(0) < GONE) {
            return null;
        }
        final Matrix4f from = AT_WORK.computeIfAbsent(instance.model(), model -> new HashMap<>())
                .computeIfAbsent(bone + "@" + service, key -> reference(instance.model(), index, service));
        return new Matrix4f().scale(1 / PIXELS).mul(now).mul(new Matrix4f(from).invert()).scale(PIXELS);
    }

    /** Where the bone {@code bone} stands while the thing at it is worked on, in blocks from the model's origin. */
    public static Vector3f at(final KitInstance instance, final String bone, final String service) {
        final int index = instance.pose().index(bone);
        return index < 0 ? new Vector3f() : AT_WORK.computeIfAbsent(instance.model(), model -> new HashMap<>())
                .computeIfAbsent(bone + "@" + service, key -> reference(instance.model(), index, service))
                .getTranslation(new Vector3f()).div(PIXELS);
    }

    /* A bone's place and turn as its working animation begins, whatever its size there, which may be none. */
    private static Matrix4f reference(final KitModel model, final int bone, final String service) {
        final ModelAnimator animator = new ModelAnimator(model.data(), model.animations());
        final String name = service.isEmpty() ? WORKING : WORKING + "@" + service;
        final Map<String, ModelAnimation.Tracks> placed = new HashMap<>();
        animator.animation(name).ifPresent(working -> {
            working.bones().forEach((moved, tracks) -> placed.put(moved, new ModelAnimation.Tracks(tracks.rotation(),
                    tracks.position(), null)));
            animator.hold(REFERENCE, new ModelAnimation(name, working.length(), working.loop(), placed, Map.of(),
                    working.events()), 0, 0);
        });
        final ModelPose pose = animator.animate(0, IAnimationListener.NONE);
        final Matrix4f[] world = new Matrix4f[pose.bones()];
        for (int i = 0; i < world.length; i++) {
            world[i] = new Matrix4f();
        }
        pose.world(world);
        final Matrix3f turn = new Matrix3f(world[bone]);
        final Vector3f column = new Vector3f();
        for (int i = 0; i < 3; i++) {
            turn.setColumn(i, turn.getColumn(i, column).normalize());
        }
        return new Matrix4f().set(turn).setTranslation(world[bone].getTranslation(column));
    }
}
