/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.jstech.computers.ComputingLooks;
import dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.SubframeBlockEntity;
import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.computers.mainframe.MainframeSide;
import dev.jstech.core.client.model.kit.IKitDriver;
import dev.jstech.core.client.model.kit.IKitExtras;
import dev.jstech.core.client.model.kit.KitAnimations;
import dev.jstech.core.client.model.kit.KitBlockEntityRenderer;
import dev.jstech.core.client.model.kit.KitClock;
import dev.jstech.core.client.model.kit.KitInstance;
import dev.jstech.core.client.model.kit.KitModel;
import dev.jstech.core.client.model.kit.KitModels;
import dev.jstech.core.client.model.kit.KitRenderer;
import dev.jstech.core.content.GeoLook;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.model.IAnimationListener;
import dev.jstech.core.model.ModelAnimator;
import dev.jstech.core.model.ModelPose;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import static dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity.COOLER_SLOTS_START;
import static dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity.CPU_SLOTS;
import static dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity.CPU_SLOTS_START;
import static dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity.DISK_SLOTS;
import static dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity.DISK_SLOTS_START;
import static dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity.GPU_SLOTS;
import static dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity.GPU_SLOTS_START;
import static dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity.MOTHERBOARD_SLOT;
import static dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity.PSU_SLOT;
import static dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity.RAM_SLOTS;
import static dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity.RAM_SLOTS_START;

/**
 * Draws a cabinet computer, the Mainframe or the WAN Gateway Computer, as one model from its origin block, the model
 * facing north with the origin on its bottom front row, so each facing turns it about that block onto the cabinet's
 * own footprint.
 *
 * <p>What a player installs is what a player sees through the service bay, each part drawn by a model of its own
 * ({@link PartModels}), as a small computer's are: the board stands on the back of the card bay facing the front, on
 * its seats the processors with the cooler over each, the memory and the cards; the supply lies in its niche on the
 * floor of the disk bay as a computer holds it, with no leads, as no computer has cables inside; and each disk rides in
 * its sled, centred in the sled's window on the seat for its form. A board is made, like a computer's, to face the
 * open side of a case, so on the cabinet's seat it is turned a quarter about the vertical.
 *
 * <p>The machine states itself in hardware, never on a screen: three annunciator lamps for running,
 * network and fault, and on each sled the lamp of a disk that carries a system. A cabinet is read on a linked
 * monitor like every other computer in the mod.
 *
 * @param <B> the cabinet's block entity
 */
public class CabinetRenderer<B extends AbstractCabinetComputerBlockEntity> implements IKitDriver<B>, IKitExtras<B> {

    /* The clip the cabinet's work bone plays while the machine is up: its roof fans, and the tape reels of some. */
    private final String workClip;
    /* The family it is drawn in, whose cabinets have their inside beside them; null for one that has it in its own. */
    private final @Nullable GeoLook<B> look;

    /** The roof fans and the tape reels, which turn while the machine is up. */
    private static final String WORK = "work";
    private static final String MAINFRAME_WORK = "animation.mainframe.work";
    private static final String[] DISK_LAMPS = DeviceLamps.numbered("disk_lamp_", DISK_SLOTS);
    /** Where the board's model goes: it stands there turned a quarter, to face the front. */
    private static final String SEAT_BOARD = "seat_board";
    private static final float QUARTER = 90f;
    private static final String[] CPU_SEATS = DeviceLamps.numbered("seat_cpu_", CPU_SLOTS);
    /* The first processor's seat on a board made for one or two, a server's, where it has no number. */
    private static final String ONE_SEAT = "seat_cpu";
    private static final String[] RAM_SEATS = DeviceLamps.numbered("seat_ram_", RAM_SLOTS);
    private static final String[] CARD_SEATS = DeviceLamps.numbered("seat_card_", GPU_SLOTS);
    /* How far past the board's foot a card may reach, in pixels: the board stands on a shelf. */
    private static final double CARD_OVER = 0.3;
    private static final String DISK = "disk_";
    private static final double BLOCK_MIDDLE = 0.5;
    private static final String SAY_SUPPLY = "say_psu";
    private static final String[] SAY_DISKS = DeviceLamps.numbered("say_disk_", DISK_SLOTS);
    /* How wide the words on a sled's label and on the supply's front may be, in blocks. */
    private static final float DISK_ROOM = 4.2F / 16.0F;
    private static final float SUPPLY_ROOM = 4.9F / 16.0F;

    /* Each sled's seat for each form of disk: seat_<form>_<sled>. */
    private static final Map<String, String[]> DISK_SEATS = new HashMap<>();

    /**
     * Draws cabinets whose work bone plays {@code workClip}; those of {@code look} have what stands round their parts
     * beside their model ({@link CabinetInside}), and {@code look} is null for a cabinet that has it in its own.
     */
    protected CabinetRenderer(final String workClip, @Nullable final GeoLook<B> look) {
        this.workClip = workClip;
        this.look = look;
    }

    /** The renderer of the Mainframes; the cabinet spans twelve blocks, so it is drawn within its whole box. */
    public static BlockEntityRenderer<MainframeBlockEntity> mainframe(
            final BlockEntityRendererProvider.Context context) {
        return build(ComputingLooks.MAINFRAME, new CabinetRenderer<>(MAINFRAME_WORK, ComputingLooks.MAINFRAME) {
            /* Each side's blanking cover comes off where a row of modules docks through its port, or by hand. */
            @Override
            protected void moveOwn(final MainframeBlockEntity cabinet, final ModelPose pose) {
                for (final MainframeSide side : MainframeSide.values()) {
                    DeviceLamps.show(pose, side.cover(), cabinet.sideCovers().on(side, cabinet.moduleSides()));
                }
            }
        });
    }

    /* The lamps and the panel are bones shown or hidden, the parts drawn by their own models, not clips. */
    @Override
    public void drive(final B cabinet, final ModelAnimator animator, final double seconds) {
        DeviceClips.play(animator, WORK, cabinet.visualRunning() ? workClip : null, seconds);
    }

    @Override
    public void move(final B cabinet, final ModelPose pose, final double seconds) {
        for (int i = 0; i < DISK_SLOTS; i++) {
            DeviceLamps.show(pose, DISK_LAMPS[i], cabinet.hardwareInstalled(DISK_SLOTS_START + i)
                    && cabinet.diskCarriesSystem(i));
        }

        final boolean running = cabinet.visualRunning();
        final boolean valid = cabinet.visualBuildValid();
        DeviceLamps.show(pose, "lamp_run", running && valid);
        DeviceLamps.show(pose, "lamp_net", running && cabinet.visualNetworked());
        // Amber-and-red for "powered but the build will not come up": parts are in and it still fails.
        DeviceLamps.show(pose, "lamp_fault", running && !valid);
        DeviceLamps.show(pose, "lightbar_plinth", running && valid);
        DeviceLamps.show(pose, "lightbar_cornice", running && valid);
        // The Transition cabinet's blue slit down the mullion, the Advanced one's white lines up its sides.
        DeviceLamps.show(pose, "lightbar_slit", running && valid);
        DeviceLamps.show(pose, "lightbar_edges", running && valid);
        DeviceLamps.show(pose, "service_panel", !cabinet.servicePanelOff());
        moveOwn(cabinet, pose);
    }

    @Override
    public boolean movesBones() {
        return true;
    }

    @Override
    public void draw(final B cabinet, final KitInstance model, final PoseStack poses, final MultiBufferSource buffers,
                     final int light, final int overlay, final float partialTick) {
        parts(cabinet, model, new PartModels.Drawer(cabinet, cabinet.visualRunning(), poses, buffers, light, overlay,
                partialTick), poses);
        if (look == null || !cabinet.servicePanelOff()) {
            return;
        }
        final KitInstance inside = CabinetInside.<AbstractCabinetComputerBlockEntity>draw(cabinet,
                look.modelOf(cabinet), look.textureOf(cabinet), MainframeInside.SHOWN, poses, buffers, light, overlay,
                partialTick);
        if (inside != null) {
            words(cabinet, inside, diskRoom(), SUPPLY_ROOM, poses, buffers, light);
        }
    }

    /**
     * Where each part in {@code cabinet} sits, by its hardware slot's key ({@link PartModels.Drawer#key}), from the
     * corner of its first block as it stands facing north: what a machine that builds it brings each part to. None
     * while its model is not loaded.
     */
    static Map<String, Matrix4f> seats(final AbstractCabinetComputerBlockEntity cabinet) {
        return switch (cabinet) {
            case SubframeBlockEntity subframe -> new SubframeRenderer().seatsOf(subframe, ComputingLooks.SUBFRAME);
            case MainframeBlockEntity mainframe ->
                    new CabinetRenderer<MainframeBlockEntity>(MAINFRAME_WORK, null).seatsOf(mainframe,
                            ComputingLooks.MAINFRAME);
            case WanGatewayBlockEntity gateway ->
                    new CabinetRenderer<WanGatewayBlockEntity>(MAINFRAME_WORK, null).seatsOf(gateway,
                            ComputingLooks.WAN_GATEWAY);
            default -> Map.of();
        };
    }

    final Map<String, Matrix4f> seatsOf(final B cabinet, final GeoLook<B> look) {
        final Optional<KitModel> model = KitModels.look(look.modelOf(cabinet), look.textureOf(cabinet),
                look.animationFile());
        if (model.isEmpty()) {
            return Map.of();
        }
        final KitInstance instance = KitAnimations.of(cabinet, model.get());
        instance.animate(KitClock.frame(), 0, false, IAnimationListener.NONE);
        final Map<String, Matrix4f> seats = new HashMap<>();
        final PoseStack poses = new PoseStack();
        PartModels.noteWhereParts(seats, poses);
        // The cabinet stands on the middle of its first block's floor, as every block's model does.
        poses.translate(BLOCK_MIDDLE, 0, BLOCK_MIDDLE);
        try {
            parts(cabinet, instance, new PartModels.Drawer(cabinet, false, poses,
                    Minecraft.getInstance().renderBuffers().bufferSource(), 0, 0, 0), poses);
        } finally {
            PartModels.stopNoting();
        }
        return seats;
    }

    /* Every part in it on its seat, each drawn by a model of its own. */
    private void parts(final B cabinet, final KitInstance model, final PartModels.Drawer drawer,
                       final PoseStack poses) {
        board(cabinet, model, drawer, poses);
        drawer.supply(PSU_SLOT, cabinet.installedPart(PSU_SLOT), model, PartModels.Drawer.NO_LEADS);
        for (int k = 0; k < DISK_SLOTS; k++) {
            final int at = DISK_SLOTS_START + k;
            final PartModels.Part disk = PartModels.part(cabinet.installedPart(at));
            if (disk != null && disk.kind() != null && disk.kind().startsWith(DISK)) {
                drawer.draw(PartModels.Drawer.key(at), disk, model, diskSeat(disk.kind().substring(DISK.length()), k),
                        false, null, null);
            }
        }
    }

    /** The renderer {@code drawn} makes of the cabinets {@code look} names, drawn within each one's whole box. */
    protected static <B extends AbstractCabinetComputerBlockEntity> BlockEntityRenderer<B> build(
            final GeoLook<B> look, final CabinetRenderer<B> drawn) {
        return KitBlockEntityRenderer.<B>look(look)
                .driver(drawn)
                .extras(drawn)
                .box(AbstractCabinetComputerBlockEntity::renderBox)
                .build();
    }

    /** What a kind of cabinet shows or hides of its own, after the lamps and the panel every cabinet has. */
    protected void moveOwn(final B cabinet, final ModelPose pose) {
    }

    /** Sizes and moves {@code board} on its seat, where a kind of cabinet does not seat it as it was made. */
    protected void fitBoard(final PartModels.Part board, final PoseStack poses) {
    }

    /** How wide what is written on a sled's label may be, in blocks. */
    protected float diskRoom() {
        return DISK_ROOM;
    }

    /**
     * Writes on {@code on} what is in {@code cabinet}: each disk's size on its sled, no wider than {@code disk} blocks,
     * and the supply's watts on its front, no wider than {@code supply}.
     */
    protected final void words(final B cabinet, final KitInstance on, final float disk, final float supply,
                               final PoseStack poses, final MultiBufferSource buffers, final int light) {
        for (int k = 0; k < DISK_SLOTS; k++) {
            CabinetInside.disk(on, SAY_DISKS[k], cabinet.installedPart(DISK_SLOTS_START + k), disk, poses, buffers,
                    light);
        }
        final CabinetInside.Words ink = CabinetInside.words();
        CabinetInside.supply(on, SAY_SUPPLY, cabinet.installedPart(PSU_SLOT), supply, CabinetInside.FRONT,
                cabinet.cabinetEra().isAtMost(HardwareEra.LEGACY) ? ink.oldSupply() : ink.supply(), poses, buffers,
                light);
    }

    /*
     * The board on its seat, turned to face the front, and on its own seats what stands on it: a processor and its
     * cooler on each socket, the memory and the cards.
     */
    private void board(final B cabinet, final KitInstance model, final PartModels.Drawer drawer,
                       final PoseStack poses) {
        final PartModels.Part board = PartModels.part(cabinet.installedPart(MOTHERBOARD_SLOT));
        if (board == null) {
            return;
        }
        poses.pushPose();
        if (KitRenderer.toBone(model, SEAT_BOARD, poses)) {
            poses.mulPose(Axis.YP.rotationDegrees(QUARTER));
            fitBoard(board, poses);
            final KitInstance on = drawer.draw(PartModels.Drawer.key(MOTHERBOARD_SLOT), board, null, null, false,
                    null, null);
            for (int k = 0; on != null && k < CPU_SLOTS; k++) {
                final int cpu = CPU_SLOTS_START + k;
                final int cooler = COOLER_SLOTS_START + k;
                drawer.processor(cpu, cabinet.installedPart(cpu), cooler, cabinet.installedPart(cooler), on,
                        k == 0 && on.pose().index(CPU_SEATS[0]) < 0 ? ONE_SEAT : CPU_SEATS[k], null, null);
            }
            for (int k = 0; on != null && k < RAM_SLOTS; k++) {
                final int at = RAM_SLOTS_START + k;
                drawer.slot(at, cabinet.installedPart(at), on, RAM_SEATS[k]);
            }
            if (on != null) {
                drawer.cards(on, GPU_SLOTS, k -> GPU_SLOTS_START + k, k -> cabinet.installedPart(GPU_SLOTS_START + k),
                        k -> CARD_SEATS[k], CARD_OVER);
            }
        }
        poses.popPose();
    }

    private static String diskSeat(final String form, final int sled) {
        return DISK_SEATS.computeIfAbsent(form, named -> DeviceLamps.numbered("seat_" + named + "_", DISK_SLOTS))[sled];
    }
}
