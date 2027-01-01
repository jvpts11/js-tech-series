/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.jstech.computers.block.AbstractSmallComputerBlock;
import dev.jstech.computers.chain.machine.ChainMachine;
import dev.jstech.computers.chain.machine.ChainMachineBlockEntity;
import dev.jstech.computers.chain.machine.PrebuilderBlockEntity;
import dev.jstech.computers.chain.machine.PrebuilderCues;
import dev.jstech.computers.client.chain.ChainRigs;
import dev.jstech.computers.client.chain.JobPlaces;
import dev.jstech.computers.client.chain.JobWork;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.core.client.model.kit.IKitDriver;
import dev.jstech.core.client.model.kit.IKitExtras;
import dev.jstech.core.client.model.kit.KitBlockEntityRenderer;
import dev.jstech.core.client.model.kit.KitInstance;
import dev.jstech.core.client.model.kit.KitModel;
import dev.jstech.core.client.model.kit.KitModels;
import dev.jstech.core.model.JobClock;
import dev.jstech.core.model.ModelAnimator;
import dev.jstech.core.model.ModelBone;
import dev.jstech.core.model.ModelPose;
import dev.jstech.core.model.WorkStages.Stage;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix3fc;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/**
 * Draws the formed Prebuilder, and the large one, from its terminal (computers/docs/design/survival.md), as its
 * approved mock draws it, by how far its job has gone ({@link JobWork}). Its model brings the case in, up on the lift
 * or out of the housing on its rails, and takes the computer away at the end, closed; in between its arms put it
 * together ({@link PrebuilderJob}), the parts still to go in standing in the two kitting trays and the one each arm
 * carries in its gripper. What is built is drawn where the model has it: a small computer by its own renderer with the
 * parts it has so far, each of its cables growing out of its plug once an arm has joined it, a light running at its
 * end; a rack server on its side with its open top to the front ({@link ServerBench}); a machine of several blocks on a
 * pallet as wide as it is ({@link LargeBench}). The lamps of the large one's sign and of the small one's
 * rack count the parts that are in. Each arm is placed pin by pin as a real one moves: its turret slewing under it,
 * its upper arm and forearm solved for its wrist with the elbow up, each hydraulic cylinder's barrel and rod between
 * its two pins and the hose stretched between its own, the wrist turned to the tool, the telescope's stages run out
 * one after the other, and at its end the suction cup or the two fingers, sized to the part and open or shut; and
 * what is lit on each goes with the piece it is on.
 */
public final class PrebuilderRenderer implements IKitDriver<ChainMachineBlockEntity>,
        IKitExtras<ChainMachineBlockEntity> {

    /* Each machine's job, for the computer it builds now. */
    private static final Map<ChainMachineBlockEntity, Kept> JOBS = new WeakHashMap<>();
    private static final String[] ARMS = {"arm_a_", "arm_b_"};
    /* What the parts wait on, and what stands for the computer open and closed: the small one's, and the large's. */
    private static final String[] TRAYS = {"tray_left", "tray_right"};
    private static final String[] BEDS = {"bed_left", "bed_right"};
    private static final String[] PLACES = {"case", "whole"};
    private static final String[] LARGE_PLACES = {"chassis", "whole"};
    private static final float PIXELS = 16F;
    private static final Vector3fc UP = new Vector3f(0, 1, 0);
    private static final Vector3fc BACK = new Vector3f(0, 0, 1);
    /* From the middle of a small computer's floor to its block's corner. */
    private static final Vector3fc SMALL_CORNER = new Vector3f(-0.5F, 0, -0.5F);
    /*
     * The heads as the mock sizes them to a part, in the unit its arms count in: the cup, its head, the fingers' reach
     * and set.
     */
    private static final float CUP_MOST = 1F;
    private static final float CUP_SHARE = 0.45F;
    private static final float HEAD_MOST = 1.25F;
    private static final float HEAD_RIM = 0.45F;
    private static final float JAW_RIM = 0.35F;
    private static final float FINGER_CLEAR = 0.15F;
    private static final float FINGER_FOOT = 0.2F;
    private static final float FINGER_MOST = 1.2F;
    private static final float FINGER_LEAST = 0.6F;
    private static final float FINGER_SHORT = 0.4F;
    private static final float REACH_MOST = 1.4F;
    private static final float REACH_SHARE = 0.6F;
    /* What moves round the large one's case. */
    private static final String PALLET = "pallet";
    private static final String SIGN_LAMP = "sign_lamp_";
    private static final String GLOW = "_glow";
    /*
     * The small one's rack and its hologram: a lamp and a picture for each of a kit's parts, the parts they stand for
     * by the order they go in ({@link ComputerKit#rank}) and which of that kind, then the cables that join them.
     */
    private static final String PART_LAMP = "part_lamp_";
    private static final String HOLO_PART = "holo_part_";
    private static final int[][] KIT = {{0, 0}, {1, 0}, {5, 0}, {2, 0}, {3, 0}, {4, 0}, {3, 1}, {6, 0}};
    private static final int CABLES = 4;
    /* The lights that run along the cables, and whose cable each runs along. */
    private static final String PULSE = "pulse_";
    private static final String[] PULSED = {CaseCables.ATX, CaseCables.CARD, CaseCables.EPS, CaseCables.DISK,
        CaseCables.TOLD};
    /* In seconds: how long a cable takes to grow, how long after its power a drive's data, and the side's closing. */
    private static final float GROWS = 0.5F;
    private static final float TOLD_AFTER = 0.12F;
    private static final float CLOSES = 0.95F;
    /* How many trips go by a second as the small one's job is timed. */
    private static final float TRIPS_A_SECOND = 0.954F;
    /* How far before a part, towards the front, it sparks, in blocks. */
    private static final float BEFORE = 0.1F;

    private PrebuilderRenderer() {
    }

    /** The renderer of the Prebuilder's terminal. */
    public static BlockEntityRenderer<ChainMachineBlockEntity> create(final ChainMachine machine) {
        final PrebuilderRenderer drawn = new PrebuilderRenderer();
        return KitBlockEntityRenderer.<ChainMachineBlockEntity>formedOnly(machine.modelId())
                .driver(drawn).extras(drawn).mostlyStill(PrebuilderRenderer::moving, terminal -> 0).build();
    }

    /* What its animations move, and what the arms and the count of the parts do besides. */
    private static Set<String> moving(final KitModel model) {
        final Set<String> moving = model.animatedBones();
        model.data().bones().stream().map(ModelBone::name).filter(bone -> bone.startsWith("arm_")
                || bone.startsWith(SIGN_LAMP) || bone.startsWith(PART_LAMP) || bone.startsWith(HOLO_PART)
                || bone.startsWith(PULSE)).forEach(moving::add);
        return moving;
    }

    @Override
    public void drive(final ChainMachineBlockEntity terminal, final ModelAnimator animator, final double seconds) {
        JobWork.of(terminal).animate(animator, ChainRigs.of(terminal.machine().id()), seconds);
    }

    /*
     * The arms while the computer is put together: as the case comes in and the computer goes, they move as their
     * animations say; and the lamps that count the parts in.
     */
    @Override
    public void move(final ChainMachineBlockEntity terminal, final ModelPose pose, final double seconds) {
        final PrebuilderRig rig = PrebuilderRig.of(terminal.machine().id());
        if (rig == null || !(terminal instanceof PrebuilderBlockEntity prebuilder)) {
            return;
        }
        final Moment now = Moment.of(prebuilder, rig);
        if (now.stage() == Stage.WORKING) {
            for (int arm = 0; arm < ARMS.length; arm++) {
                pose(pose, rig, ARMS[arm], rig.arms()[arm], now.job().arm(arm, now.a()));
            }
        }
        final float in = now.stage() == Stage.REST ? 0 : now.job().seatedShare(now.a());
        if (rig.bay() != null) {
            final int pallet = pose.index(PALLET);
            if (pallet >= 0 && now.stage() != Stage.REST) {
                pose.multiplySize(pallet, rig.bay().palletFor(LargeBench.wide(terminal, prebuilder.building())), 1,
                        1);
            }
            count(pose, SIGN_LAMP, 0, rig.bay().lamps(), in);
            return;
        }
        count(pose, PART_LAMP, 0, KIT.length, in);
        // A rack server has no cable to join: its board's are its own, and in with it.
        count(pose, PART_LAMP, KIT.length, CABLES, now.stage() == Stage.REST ? 0
                : now.job().joins() ? now.job().joinedShare(now.a()) : in < 1 ? 0 : 1);
        for (int part = 0; part < KIT.length; part++) {
            show(pose, HOLO_PART + part + GLOW, now.stage() != Stage.REST
                    && now.job().seatedOf(KIT[part][0], KIT[part][1], now.a()));
        }
        pulses(pose, prebuilder, rig, now);
    }

    /*
     * The lights along the cables: one at the end of each as it grows out of its plug, and, until the side closes over
     * them, one running along each from the supply to its plug.
     */
    private static void pulses(final ModelPose pose, final PrebuilderBlockEntity prebuilder, final PrebuilderRig rig,
                               final Moment now) {
        final Matrix4f corner = new Matrix4f().translation(rig.caseAt()).rotate(rig.caseTurn()).translate(SMALL_CORNER);
        for (int k = 0; k < PULSED.length; k++) {
            final double share = now.job().joins() ? grown(now, PULSED[k]) : -1;
            final double at = share < 1 ? share
                    : now.stage() == Stage.FINISH && now.ending() < CLOSES ? 1 - now.ending() / CLOSES : -1;
            final Vector3f tip = at < 0 ? null : ComputerDummies.tip(prebuilder, PULSED[k], at);
            show(pose, PULSE + k + GLOW, tip != null);
            if (tip != null) {
                place(pose, PULSE + k + GLOW, new Matrix3f(), corner.transformPosition(tip.div(PIXELS)), 1, 1, 1);
            }
        }
    }

    /* How much of the cable {@code name} there is, from its plug on: under 0 until an arm has joined it. */
    private static double grown(final Moment now, final String name) {
        final boolean told = name.equals(CaseCables.TOLD);
        final float since = now.job().sinceJoined(told ? CaseCables.DISK : name, now.a()) / TRIPS_A_SECOND;
        return (since - (told ? TOLD_AFTER : 0)) / GROWS;
    }

    /* Shows {@code in} of the {@code many} lamps of a row from the {@code first} on, each with what is lit of it. */
    private static void count(final ModelPose pose, final String lamp, final int first, final int many,
                              final float in) {
        for (int k = 0; k < many; k++) {
            final boolean on = k < Math.round(in * many);
            show(pose, lamp + (first + k), on);
            show(pose, lamp + (first + k) + GLOW, on);
        }
    }

    @Override
    public boolean movesBones() {
        return true;
    }

    /**
     * The moment of its job's loop {@code prebuilder} is at now, as it is drawn, and the job's sounds; none while it
     * builds nothing, or before its rig is read.
     */
    static Optional<Heard> heard(final PrebuilderBlockEntity prebuilder) {
        final PrebuilderRig rig = PrebuilderRig.of(prebuilder.machine().id());
        if (rig == null) {
            return Optional.empty();
        }
        final Moment now = Moment.of(prebuilder, rig);
        return now.stage() == Stage.REST ? Optional.empty()
                : Optional.of(new Heard(now.job().cues(), now.job().heardAt(now.stage(), now.a())));
    }

    /**
     * Gives off what {@code prebuilder}'s model says for the moment {@code cue} its arms come to, a little before the
     * part it is of: nothing while the machine is not drawn, or for a moment of no part.
     */
    static void sparks(final PrebuilderBlockEntity prebuilder, final PrebuilderCues.Cue cue) {
        final PrebuilderRig rig = PrebuilderRig.of(prebuilder.machine().id());
        final JobWork work = JobWork.of(prebuilder);
        final boolean seated = cue.moment() == PrebuilderCues.Moment.SEATED;
        if (rig == null || !seated && cue.moment() != PrebuilderCues.Moment.TAKEN || work.given().isEmpty()) {
            return;
        }
        final PrebuilderJob job = Moment.job(prebuilder, rig);
        final String name = !seated ? "taken" : job.plugs(cue.trip()) ? "joined" : "seated";
        final Vector3f at = job.middle(cue.trip(), seated);
        work.given().get().cue(work.effects().cues().getOrDefault(name, List.of()),
                new Vec3(at.x(), at.y(), at.z() - BEFORE));
    }

    /* The computer and what it has so far, the parts in the trays and the ones the arms carry. */
    @Override
    public void draw(final ChainMachineBlockEntity terminal, final KitInstance instance, final PoseStack poses,
                     final MultiBufferSource buffers, final int light, final int overlay, final float partialTick) {
        final PrebuilderRig rig = PrebuilderRig.of(terminal.machine().id());
        if (rig == null || !(terminal instanceof PrebuilderBlockEntity prebuilder)) {
            return;
        }
        final Moment now = Moment.of(prebuilder, rig);
        if (now.stage() == Stage.REST) {
            return;
        }
        final PrebuilderJob job = now.job();
        final String[] places = rig.bay() == null ? PLACES : LARGE_PLACES;
        for (int k = 0; k < places.length; k++) {
            final Matrix4f moved = JobPlaces.moved(instance, places[k], "");
            if (moved != null) {
                poses.pushPose();
                poses.mulPose(moved);
                computer(prebuilder, rig, now, k == 0, poses, buffers, light, overlay, partialTick);
                poses.popPose();
            }
        }
        final String[] trays = rig.bay() == null ? TRAYS : BEDS;
        for (final PrebuilderJob.Trip trip : job.trips()) {
            final Matrix4f tray = job.inTray(trip, now.a()) ? JobPlaces.moved(instance, trays[trip.arm()], "") : null;
            if (tray != null) {
                part(terminal, trip, tray.mul(job.inTrayAt(trip)), poses, buffers, light, overlay, partialTick);
            }
        }
        for (int arm = 0; arm < ARMS.length && now.stage() == Stage.WORKING; arm++) {
            final PrebuilderJob.Arm state = job.arm(arm, now.a());
            if (state.held() != null && state.heldAt() != null) {
                part(terminal, state.held(), state.heldAt(), poses, buffers, light, overlay, partialTick);
            }
        }
    }

    /* The computer where it is built, {@code open} with the parts that are in, or closed with all of them. */
    private static void computer(final PrebuilderBlockEntity prebuilder, final PrebuilderRig rig, final Moment now,
                                 final boolean open, final PoseStack poses, final MultiBufferSource buffers,
                                 final int light, final int overlay, final float partialTick) {
        final ItemStack building = prebuilder.building();
        final PrebuilderJob job = now.job();
        poses.pushPose();
        poses.translate(rig.caseAt().x(), rig.caseAt().y(), rig.caseAt().z());
        poses.mulPose(rig.caseTurn());
        if (LargeBench.takes(building)) {
            final Vector3f corner = LargeBench.corner(prebuilder, building);
            poses.translate(corner.x(), corner.y(), corner.z());
            LargeBench.draw(prebuilder, building, slot -> job.seated(slot, now.a()), open, poses, buffers, light,
                    overlay, partialTick);
        } else if (building.getItem() instanceof BlockItem item
                && item.getBlock() instanceof AbstractSmallComputerBlock<?>) {
            poses.translate(-0.5F, 0, -0.5F);
            ComputerDummies.draw(prebuilder, building, slot -> job.seated(slot, now.a()), open,
                    open ? cable -> grown(now, cable) : null, poses, buffers, light, overlay, partialTick);
        } else if (ServerBench.takes(building)) {
            poses.translate(-0.5F, 0, -0.5F);
            ServerBench.draw(prebuilder, building, slot -> job.seated(slot, now.a()), poses, buffers, light, overlay,
                    partialTick);
        } else {
            poses.translate(0, 0.5F, 0);
            Minecraft.getInstance().getItemRenderer().renderStatic(building, ItemDisplayContext.FIXED, light, overlay,
                    poses, buffers, prebuilder.getLevel(), 0);
        }
        poses.popPose();
    }

    /* What a trip brings where {@code at} stands its frame, as a machine holds it. */
    private static void part(final ChainMachineBlockEntity owner, final PrebuilderJob.Trip trip, final Matrix4f at,
                             final PoseStack poses, final MultiBufferSource buffers, final int light,
                             final int overlay, final float partialTick) {
        for (final PrebuilderJob.Thing thing : trip.things()) {
            poses.pushPose();
            poses.mulPose(at);
            poses.mulPose(thing.own());
            if (thing.plug() != null) {
                CaseCables.drawPlug(thing.plug(), poses, buffers, light, overlay);
            } else {
                PartModels.loose(owner, PartModels.Drawer.key(thing.slot()), thing.item(), poses, buffers, light,
                        overlay, partialTick);
            }
            poses.popPose();
        }
    }

    /*
     * Places one arm's bones for its state: the elbow solved up for the wrist, the turret turned to it, each link pin
     * to pin, the cylinders and the hose between their pins, the telescope run out and the head sized and opened.
     */
    private static void pose(final ModelPose pose, final PrebuilderRig rig, final String name,
                             final PrebuilderRig.Arm arm, final PrebuilderJob.Arm state) {
        final Vector3fc shoulder = arm.shoulder();
        final Vector3f wrist = state.wrist();
        final Vector3f reach = new Vector3f(wrist).sub(shoulder);
        final Vector3f heading = new Vector3f(reach.x(), 0, reach.z());
        final float out = heading.length();
        if (out > 1e-5F) {
            heading.div(out);
        } else {
            heading.set(BACK);
        }
        final float upper = arm.upper();
        final float fore = arm.fore();
        final float span = Math.clamp((float) Math.hypot(out, reach.y()), Math.abs(upper - fore) + 1e-4F,
                upper + fore - 1e-4F);
        final double raised = Math.atan2(reach.y(), out) + Math.acos(Math.clamp(
                (upper * upper + span * span - fore * fore) / (2 * upper * span), -1, 1));
        final Vector3f elbow = new Vector3f(heading).mul((float) (upper * Math.cos(raised)))
                .add(0, (float) (upper * Math.sin(raised)), 0).add(shoulder);
        final Vector3f side = new Vector3f(UP).cross(heading).normalize();
        final Matrix3f turret = new Matrix3f(side, UP, heading);
        final Matrix3f upperArm = along(new Vector3f(elbow).sub(shoulder), side);
        final Matrix3f foreArm = along(new Vector3f(wrist).sub(elbow), side);
        final Vector3f liftA = turret.transform(new Vector3f(arm.liftA())).add(arm.foot());
        final Vector3f liftB = upperArm.transform(new Vector3f(arm.liftB())).add(shoulder);
        final Vector3f foreA = upperArm.transform(new Vector3f(arm.foreA())).add(shoulder);
        final Vector3f foreB = foreArm.transform(new Vector3f(arm.foreB())).add(elbow);
        final Vector3f hoseA = turret.transform(new Vector3f(arm.hoseA())).add(arm.foot());
        final Vector3f hoseB = upperArm.transform(new Vector3f(arm.hoseB())).add(shoulder);
        lit(pose, rig, name + "turret", turret, arm.foot());
        lit(pose, rig, name + "upper", upperArm, shoulder);
        lit(pose, rig, name + "fore", foreArm, elbow);
        place(pose, name + "lift_barrel", along(new Vector3f(liftB).sub(liftA), side), liftA, 1, 1, 1);
        place(pose, name + "lift_rod", along(new Vector3f(liftA).sub(liftB), side), liftB, 1, 1, 1);
        place(pose, name + "fore_barrel", along(new Vector3f(foreB).sub(foreA), side), foreA, 1, 1, 1);
        place(pose, name + "fore_rod", along(new Vector3f(foreA).sub(foreB), side), foreB, 1, 1, 1);
        place(pose, name + "hose", along(new Vector3f(hoseB).sub(hoseA), side), hoseA, 1, 1,
                hoseA.distance(hoseB) / arm.hoseRest());
        // The wrist turned to the tool, and each stage of the telescope out of the one before by the same length.
        final Matrix3f tool = state.tool();
        final Vector3f axis = tool.getColumn(2, new Vector3f());
        lit(pose, rig, name + "wrist", tool, wrist);
        final float step = (state.ext() - rig.drawnIn()) / Math.max(1, rig.stages() - 1);
        for (int stage = 0; stage < rig.stages(); stage++) {
            place(pose, name + "stage_" + stage, tool, new Vector3f(axis).mul(stage * step).add(wrist), 1, 1, 1);
        }
        head(pose, rig, name, state, new Vector3f(axis).mul(state.ext()).add(wrist));
    }

    /* Places a piece of an arm, and what is lit on it with it. */
    private static void lit(final ModelPose pose, final PrebuilderRig rig, final String name, final Matrix3fc turn,
                            final Vector3fc at) {
        place(pose, name, turn, at, 1, 1, 1);
        rig.rides().forEach((lamp, piece) -> {
            if (piece.equals(name)) {
                place(pose, lamp, turn, at, 1, 1, 1);
            }
        });
    }

    /* The head at the telescope's end: the cup, or the two fingers set to the part they are tooled for. */
    private static void head(final ModelPose pose, final PrebuilderRig rig, final String name,
                             final PrebuilderJob.Arm state, final Vector3f face) {
        final PrebuilderJob.Trip tooled = state.tooled();
        final PrebuilderJob.Grip grip = tooled == null ? null : tooled.grip();
        final boolean cup = grip == null || grip.cup();
        final Matrix3f tool = state.tool();
        final float unit = rig.unit();
        show(pose, name + "cup", cup);
        show(pose, name + "jaw", !cup);
        show(pose, name + "finger_0", !cup);
        show(pose, name + "finger_1", !cup);
        if (cup) {
            final float radius = grip == null ? rig.cup() : Math.min(CUP_MOST * unit, CUP_SHARE * grip.face());
            final float half = Math.min(HEAD_MOST * unit, radius + HEAD_RIM * unit) / rig.cupHead();
            place(pose, name + "cup", tool, face, half, half, 1);
            return;
        }
        // The fingers close across the part, as long as its side lets them, and reach in as far as its depth does,
        // in the mock's own unit: at most 1.2 each way, at least 0.6, and 0.4 short of the side's far end.
        final float low = Math.min(Math.max(grip.besideLow(),
                Math.min(-FINGER_MOST * unit, grip.besideHigh() - FINGER_SHORT * unit)), -FINGER_LEAST * unit);
        final float high = Math.max(Math.min(grip.besideHigh(),
                Math.max(FINGER_MOST * unit, grip.besideLow() + FINGER_SHORT * unit)), FINGER_LEAST * unit);
        final float reach = rig.gap() + Math.min(REACH_MOST * unit, REACH_SHARE * grip.depth());
        final float spread = grip.halfAcross() + FINGER_CLEAR * unit + rig.open() * state.opened();
        final float rim = JAW_RIM * unit;
        place(pose, name + "jaw", tool, face, (spread + rim) / (rig.jawSpan() + rim), 1, 1);
        for (int finger = 0; finger < 2; finger++) {
            final float way = finger == 0 ? -1 : 1;
            final Vector3f at = tool.transform(new Vector3f(way * (spread - rig.jawSpan()), (low + high) / 2, 0))
                    .add(face);
            place(pose, name + "finger_" + finger, tool, at, 1, (high - low) / (2 * rig.finger()),
                    (reach + FINGER_FOOT * unit) / (rig.reach() + FINGER_FOOT * unit));
        }
    }

    /*
     * Places bone {@code name} with its frame turned {@code turn} and its own origin at {@code at}, in blocks, sized
     * {@code x}, {@code y}, {@code z} along its own axes: the bones are flat, each placed in the model's space.
     */
    static void place(final ModelPose pose, final String name, final Matrix3fc turn, final Vector3fc at,
                      final float x, final float y, final float z) {
        final int bone = pose.index(name);
        if (bone < 0) {
            return;
        }
        final ModelBone rest = pose.model().bones().get(bone);
        final Quaternionf turned = new Quaternionf().setFromUnnormalized(turn);
        pose.setTurn(bone, turned);
        pose.multiplySize(bone, x, y, z);
        // Its origin lands at its rest place, its move and its pivot, less its pivot turned and sized.
        final Vector3f pivot = new Vector3f(rest.pivot()).mul(rest.scale()).mul(x, y, z);
        turned.transform(pivot);
        pose.addMove(bone, at.x() * PIXELS - rest.translation().x() - rest.pivot().x() + pivot.x(),
                at.y() * PIXELS - rest.translation().y() - rest.pivot().y() + pivot.y(),
                at.z() * PIXELS - rest.translation().z() - rest.pivot().z() + pivot.z());
    }

    private static void show(final ModelPose pose, final String name, final boolean shown) {
        final int bone = pose.index(name);
        if (bone >= 0) {
            pose.setHidden(bone, !shown);
        }
    }

    /* A frame whose third axis runs along {@code way} and whose first is {@code side} made square to it. */
    static Matrix3f along(final Vector3f way, final Vector3fc side) {
        final Vector3f z = way.normalize();
        final Vector3f x = new Vector3f(side).sub(new Vector3f(z).mul(z.dot(side))).normalize();
        final Vector3f y = new Vector3f(z).cross(x);
        return new Matrix3f(x, y, z);
    }

    /**
     * Where a machine's drawn work is, for its sounds.
     *
     * @param cues the sounds of its job
     * @param a    the moment of what is heard it is at
     */
    record Heard(PrebuilderCues cues, float a) {
    }

    /* A machine's job, kept for the computer it was worked out for while the models stay as they were read. */
    private record Kept(ItemStack building, long models, PrebuilderRig rig, PrebuilderJob job) {
    }

    /*
     * Where a machine is now: what its arms do (nothing to bring while it builds nothing), how far through its trips it
     * is, going on past the last as the computer goes; the stage of its job; and how many seconds the computer has been
     * going for, 0 before it does.
     */
    private record Moment(PrebuilderJob job, float a, Stage stage, float ending) {

        static Moment of(final PrebuilderBlockEntity prebuilder, final PrebuilderRig rig) {
            final JobClock.Moment now = JobWork.of(prebuilder).moment();
            if (now.stage() == Stage.REST) {
                return new Moment(idle(prebuilder, rig), 0, Stage.REST, 0);
            }
            final PrebuilderJob job = job(prebuilder, rig);
            final float ending = now.stage() == Stage.FINISH ? (float) now.time() : 0;
            return new Moment(job, job.at(now.worked()) + ending * TRIPS_A_SECOND, now.stage(), ending);
        }

        private static PrebuilderJob idle(final ChainMachineBlockEntity terminal, final PrebuilderRig rig) {
            final Kept kept = JOBS.get(terminal);
            if (kept != null && kept.building().isEmpty() && kept.rig() == rig) {
                return kept.job();
            }
            final PrebuilderJob job = PrebuilderJob.of(rig, List.of(), Map.of(), List.of(), SMALL_CORNER);
            JOBS.put(terminal, new Kept(ItemStack.EMPTY, KitModels.reloadedAt(), rig, job));
            return job;
        }

        /* The job for what it builds now: worked out again only when that changes, or the models are read again. */
        private static PrebuilderJob job(final PrebuilderBlockEntity prebuilder, final PrebuilderRig rig) {
            final ItemStack building = prebuilder.building();
            final Kept kept = JOBS.get(prebuilder);
            if (kept != null && kept.rig() == rig && kept.models() == KitModels.reloadedAt()
                    && ItemStack.matches(kept.building(), building)) {
                return kept.job();
            }
            final Map<String, Matrix4f> seats;
            final PrebuilderJob job;
            if (LargeBench.takes(building)) {
                seats = LargeBench.seats(prebuilder, building);
                job = PrebuilderJob.of(rig, LargeBench.pieces(prebuilder, building), seats, List.of(),
                        LargeBench.corner(prebuilder, building));
            } else if (ServerBench.takes(building)) {
                seats = ServerBench.seats(prebuilder, building);
                job = PrebuilderJob.of(rig, ServerBench.pieces(prebuilder, building), seats, List.of(), SMALL_CORNER);
            } else {
                seats = ComputerDummies.seats(prebuilder, building);
                job = PrebuilderJob.of(rig, PrebuilderJob.pieces(building.getOrDefault(
                        ComputingComponents.ASSEMBLED_HARDWARE.get(), ItemContainerContents.EMPTY)), seats,
                        ComputerDummies.plugs(prebuilder, building), SMALL_CORNER);
            }
            // Seats not read yet (the case's model still loading) are asked for again the next time.
            if (!seats.isEmpty()) {
                JOBS.put(prebuilder, new Kept(building.copy(), KitModels.reloadedAt(), rig, job));
            }
            return job;
        }
    }
}
