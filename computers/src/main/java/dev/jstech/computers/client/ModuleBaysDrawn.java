/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.jstech.computers.ComputingLooks;
import dev.jstech.computers.mainframe.BayRide;
import dev.jstech.computers.mainframe.MainframeModuleKind;
import dev.jstech.computers.mainframe.ModuleBays;
import dev.jstech.computers.mainframe.PartsModuleBlockEntity;
import dev.jstech.core.client.model.kit.IKitDriver;
import dev.jstech.core.client.model.kit.KitInstance;
import dev.jstech.core.client.model.kit.KitRenderer;
import dev.jstech.core.model.ModelAnimator;
import dev.jstech.core.model.ModelPose;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

/**
 * The bays of a module of parts as they are seen (computers/docs/design/computers.md): a sled pulled out with the
 * player's own disk lying in it, a drawer of memory with the modules that are in it, the card module's cover swung open
 * on its numbered slots. What moves of a module's own model is moved here, and the rest of a bay, what is seen only
 * once it is out, is a model of its own beside it ({@code bays_<module>}).
 */
final class ModuleBaysDrawn implements IKitDriver<PartsModuleBlockEntity> {

    private final boolean running;

    private static final CabinetInside.Beside BAYS = CabinetInside.Beside.named("bays");
    private static final int SLOTS = MainframeModuleKind.CARD_EXPANSION.places();
    /* The lamps of the Vintage's eight cells, of which six hold a disk. */
    private static final int LAMPS = 8;
    private static final int HIGH = 4;
    private static final String[] OLD_DISKS = DeviceLamps.numbered("disk_", ModuleBays.SLEDS);
    private static final String[] DISK_LAMPS = DeviceLamps.numbered("disk_lamp_", LAMPS);
    /* A sled's own front, its mesh and its handle, in the module's model; the Vintage's cells have none. */
    private static final String[] MESHES = new String[ModuleBays.SLEDS];
    private static final String[] FRONTS = DeviceLamps.numbered("sled_front_", ModuleBays.SLEDS);
    private static final String[] SLEDS = DeviceLamps.numbered("sled_", ModuleBays.SLEDS);
    private static final String[] SEATS = DeviceLamps.numbered("seat_disk_", ModuleBays.SLEDS);
    private static final String[] CAVITIES = DeviceLamps.numbered("cavity_", ModuleBays.SLEDS);
    private static final String[] WAKES = new String[ModuleBays.SLEDS];
    private static final String[] DRAWERS = DeviceLamps.numbered("drawer", ModuleBays.DRAWERS);
    private static final String[] SLIDES = DeviceLamps.numbered("slide_", ModuleBays.DRAWERS);
    private static final String[] STICKS = new String[ModuleBays.DRAWERS * ModuleBays.BANKS];
    private static final String[] BANKS = new String[ModuleBays.DRAWERS * ModuleBays.BANKS];
    private static final String OLD_BANKS = "lamps";
    private static final String COVER = "cardcover";
    private static final String[] SLOT_LAMPS = DeviceLamps.numbered("slot_lamp_", SLOTS);
    private static final String[] SLOT_BLANKS = DeviceLamps.numbered("slot_blank_", SLOTS);
    private static final String[] CARD_LAMPS = new String[SLOTS];
    /* How far the cover swings, in degrees. */
    private static final float COVER_OPEN = 112.0F;
    /* The room a disk has in its sled, in blocks, and the most a small one is drawn larger. */
    private static final double DISK_WIDE = 13.2 / 16.0;
    private static final double DISK_WIDE_VINTAGE = 6.2 / 16.0;
    private static final double DISK_TALL = 2.0 / 16.0;
    private static final double DISK_DEEP = 10.6 / 16.0;
    private static final float DISK_MOST = 1.35F;
    /* The names the disks drawn in the sleds are kept by, apart from any machine's own parts. */
    private static final String[] DISK_KEYS = DeviceLamps.numbered("bay_disk_", ModuleBays.SLEDS);
    /* The bays of a module whose Mainframe runs, and of one whose does not. */
    private static final ModuleBaysDrawn ON = new ModuleBaysDrawn(true);
    private static final ModuleBaysDrawn OFF = new ModuleBaysDrawn(false);

    static {
        for (int k = 0; k < ModuleBays.SLEDS; k++) {
            MESHES[k] = k < HIGH ? "a_sled_mesh_" + k : "b_sled_mesh_" + (k - HIGH);
            WAKES[k] = "wake_" + k + "_glow";
        }
        for (int k = 0; k < STICKS.length; k++) {
            final String bank = k / ModuleBays.BANKS + "_" + k % ModuleBays.BANKS;
            STICKS[k] = "stick_" + bank;
            BANKS[k] = "bank_" + bank + "_glow";
        }
        for (int k = 0; k < SLOTS; k++) {
            CARD_LAMPS[k] = "card_" + k + "_glow";
        }
    }

    private ModuleBaysDrawn(final boolean running) {
        this.running = running;
    }

    /** Moves, shows and hides what the module's own model has of its bays, at {@code seconds}, {@code running}. */
    static void pose(final PartsModuleBlockEntity parts, final ModelPose pose, final boolean running,
                     final double seconds) {
        switch (parts.kind()) {
            case STORAGE -> {
                for (int bay = 0; bay < LAMPS; bay++) {
                    DeviceLamps.show(pose, DISK_LAMPS[bay], running && bay < ModuleBays.SLEDS
                            && !parts.part(bay).isEmpty() && out(parts, bay, seconds) == 0.0F
                            && !parts.ride().blinks(bay, seconds));
                }
                for (int bay = 0; bay < ModuleBays.SLEDS; bay++) {
                    DeviceLamps.show(pose, OLD_DISKS[bay], false);
                    // The front goes out with its sled, whole: nothing of it stays behind in the cabinet.
                    final float out = ModuleBays.SLED_OUT * out(parts, bay, seconds);
                    pull(pose, MESHES[bay], out);
                    pull(pose, FRONTS[bay], out);
                }
            }
            case MEMORY_EXPANSION -> {
                DeviceLamps.show(pose, OLD_BANKS, false);
                for (int bay = 0; bay < ModuleBays.DRAWERS; bay++) {
                    pull(pose, DRAWERS[bay], ModuleBays.DRAWER_OUT * out(parts, bay, seconds));
                }
            }
            case CARD_EXPANSION -> cover(parts, pose, running, seconds);
            default -> {
            }
        }
    }

    /** Draws what the bays of {@code parts} show beside its own model, where {@code poses} stands. */
    static void draw(final PartsModuleBlockEntity parts, final boolean running, final PartModels.Drawer drawer,
                     final PoseStack poses, final MultiBufferSource buffers, final int light, final int overlay,
                     final double seconds, final float partialTick) {
        final KitInstance bays = BAYS.posed(parts, ComputingLooks.MAINFRAME_MODULE.modelOf(parts),
                ComputingLooks.MAINFRAME_MODULE.textureOf(parts), running ? ON : OFF, partialTick);
        if (bays == null) {
            return;
        }
        if (seen(parts, seconds)) {
            CabinetInside.lay(bays, parts, poses, buffers, light, overlay);
        }
        for (int bay = 0; bay < parts.diskBays(); bay++) {
            disk(parts, bay, bays, drawer, poses);
        }
    }

    @Override
    public void drive(final PartsModuleBlockEntity parts, final ModelAnimator animator, final double seconds) {
    }

    /* The bays' own model: each sled and drawer as far out as it is seen, what is in it, and the lamps. */
    @Override
    public void move(final PartsModuleBlockEntity parts, final ModelPose pose, final double seconds) {
        switch (parts.kind()) {
            case STORAGE -> {
                for (int bay = 0; bay < ModuleBays.SLEDS; bay++) {
                    final float out = out(parts, bay, seconds);
                    // The Vintage's sled closes its cell with a front of its own, so it is seen shut as well.
                    DeviceLamps.show(pose, SLEDS[bay], out > 0.0F || ModuleBays.twoAcross(parts.style()));
                    DeviceLamps.show(pose, CAVITIES[bay], out > 0.0F);
                    pull(pose, SLEDS[bay], ModuleBays.SLED_OUT * out);
                    pull(pose, SEATS[bay], ModuleBays.SLED_OUT * out);
                    DeviceLamps.show(pose, WAKES[bay], out == 0.0F && !parts.part(bay).isEmpty()
                            && parts.ride().blinks(bay, seconds) && BayRide.lit(seconds));
                }
            }
            case MEMORY_EXPANSION -> {
                for (int bay = 0; bay < ModuleBays.DRAWERS; bay++) {
                    final float out = out(parts, bay, seconds);
                    pull(pose, SLIDES[bay], ModuleBays.DRAWER_OUT * out);
                    DeviceLamps.show(pose, CAVITIES[bay], out > 0.0F);
                }
                for (int bank = 0; bank < STICKS.length; bank++) {
                    final boolean in = !parts.part(bank).isEmpty();
                    DeviceLamps.show(pose, STICKS[bank], in);
                    DeviceLamps.show(pose, BANKS[bank], in && running);
                }
            }
            default -> {
                for (int slot = 0; slot < SLOTS; slot++) {
                    DeviceLamps.show(pose, CARD_LAMPS[slot], running && !parts.part(slot).isEmpty());
                }
            }
        }
    }

    @Override
    public boolean movesBones() {
        return true;
    }

    /* The card module's cover, swung on its hinge, and its slots' lamps and blank plates. */
    private static void cover(final PartsModuleBlockEntity parts, final ModelPose pose, final boolean running,
                              final double seconds) {
        final float open = out(parts, 0, seconds);
        DeviceLamps.show(pose, COVER, !parts.shownOpen());
        final int cover = pose.index(COVER);
        if (cover >= 0) {
            pose.addEuler(cover, 0.0F, COVER_OPEN * open, 0.0F);
        }
        for (int slot = 0; slot < SLOTS; slot++) {
            final boolean held = !parts.part(slot).isEmpty();
            // Past the open cover each slot has its lamp by its number.
            DeviceLamps.show(pose, SLOT_LAMPS[slot], held && running && open == 0.0F);
            DeviceLamps.show(pose, SLOT_BLANKS[slot], !held);
        }
    }

    /* The disk in bay {@code bay}, lying in its sled as large as the sled lets it be. */
    private static void disk(final PartsModuleBlockEntity parts, final int bay, final KitInstance bays,
                             final PartModels.Drawer drawer, final PoseStack poses) {
        final ItemStack held = parts.part(bay);
        final PartModels.Part disk = held.isEmpty() ? null
                : PartModels.part(BuiltInRegistries.ITEM.getKey(held.getItem()));
        if (disk == null) {
            return;
        }
        poses.pushPose();
        if (KitRenderer.toBone(bays, SEATS[bay], poses)) {
            final AABB box = disk.model().bounds();
            final double wide = ModuleBays.twoAcross(parts.style()) ? DISK_WIDE_VINTAGE : DISK_WIDE;
            final float size = (float) Math.min(DISK_MOST, Math.min(wide / box.getXsize(),
                    Math.min(DISK_TALL / box.getYsize(), DISK_DEEP / box.getZsize())));
            poses.scale(size, size, size);
            poses.translate(-box.getCenter().x, -box.minY, -box.getCenter().z);
            drawer.draw(DISK_KEYS[bay], disk, null, null, false, null, null);
        }
        poses.popPose();
    }

    /* Whether anything of the bays' own model is to be seen: a drawer's always is, through its top. */
    private static boolean seen(final PartsModuleBlockEntity parts, final double seconds) {
        return switch (parts.kind()) {
            case MEMORY_EXPANSION -> true;
            case CARD_EXPANSION -> out(parts, 0, seconds) > 0.0F;
            default -> {
                boolean any = ModuleBays.twoAcross(parts.style());
                for (int bay = 0; bay < parts.diskBays(); bay++) {
                    any |= out(parts, bay, seconds) > 0.0F || parts.ride().blinks(bay, seconds);
                }
                yield any;
            }
        };
    }

    /* How far out a bay is, or the card module's cover open, 0 to 1. */
    private static float out(final PartsModuleBlockEntity parts, final int bay, final double seconds) {
        final boolean open = parts.kind() == MainframeModuleKind.CARD_EXPANSION ? !parts.coverOn()
                : parts.isOut(bay);
        return parts.ride().at(bay, open, seconds);
    }

    /* A bone brought {@code pixels} out of the front. */
    private static void pull(final ModelPose pose, final String bone, final float pixels) {
        final int index = pose.index(bone);
        if (index >= 0 && pixels > 0.0F) {
            pose.addMove(index, 0.0F, 0.0F, -pixels);
        }
    }
}
