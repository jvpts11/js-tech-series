/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.client.IArmPoseTransformer;

/**
 * How a player holds up a portable whose screen is in use (computers/docs/design/wireless.md), as every player who sees
 * them sees it: the arm lifts the device in front of the chest, its glass toward the eyes, and the head bends to it; a
 * tablet is lifted in both hands. Declared to the game as poses of its own, which META-INF/enumextensions.json names.
 */
public final class PortableArmPoses {

    /** One hand lifting a phone or a PDA. */
    public static final EnumProxy<HumanoidModel.ArmPose> HELD_UP = new EnumProxy<>(HumanoidModel.ArmPose.class,
            false, (IArmPoseTransformer) PortableArmPoses::oneHand);
    /** Both hands lifting a tablet. */
    public static final EnumProxy<HumanoidModel.ArmPose> HELD_UP_IN_BOTH_HANDS = new EnumProxy<>(
            HumanoidModel.ArmPose.class, true, (IArmPoseTransformer) PortableArmPoses::bothHands);
    /* How far the arm lifts forward and turns in toward the chest, and how far the head bends to the device. */
    private static final float LIFT = -1.05F;
    private static final float INWARD = 0.35F;
    private static final float BOTH_INWARD = 0.5F;
    private static final float HEAD_BENT = 0.45F;

    private PortableArmPoses() {
    }

    /* The arm holding the device lifts it before the chest; the head bends to it. */
    private static void oneHand(final HumanoidModel<?> model, final LivingEntity entity, final HumanoidArm arm) {
        lift(model, arm, INWARD);
    }

    /* Each arm lifts its side of the tablet before the chest; the head bends to it. */
    private static void bothHands(final HumanoidModel<?> model, final LivingEntity entity, final HumanoidArm arm) {
        lift(model, arm, BOTH_INWARD);
    }

    private static void lift(final HumanoidModel<?> model, final HumanoidArm arm, final float inward) {
        final ModelPart part = arm == HumanoidArm.RIGHT ? model.rightArm : model.leftArm;
        part.xRot = LIFT;
        part.yRot = arm == HumanoidArm.RIGHT ? -inward : inward;
        part.zRot = 0.0F;
        model.head.xRot = Math.max(model.head.xRot, HEAD_BENT);
    }
}
