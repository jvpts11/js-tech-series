/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.chain.machine.ComputerKit;
import dev.jstech.computers.item.ServerDrivesHandler;
import dev.jstech.computers.item.ServerHardwareHandler;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.rack.RackChassis;
import dev.jstech.core.client.model.kit.IKitDriver;
import dev.jstech.core.client.model.kit.KitAnimations;
import dev.jstech.core.client.model.kit.KitClock;
import dev.jstech.core.client.model.kit.KitInstance;
import dev.jstech.core.client.model.kit.KitModel;
import dev.jstech.core.client.model.kit.KitModels;
import dev.jstech.core.client.model.kit.KitRenderer;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.model.IAnimationListener;
import dev.jstech.core.model.ModelAnimator;
import dev.jstech.core.model.ModelBone;
import dev.jstech.core.model.ModelDefinition;
import dev.jstech.core.model.ModelPose;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.IntPredicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * A rack server drawn open, off any rack: the one the Prebuilder puts together (computers/docs/design/survival.md),
 * standing on its side with its open top where a tower's open side is. The chassis is the one of its era with the front
 * of its kind; its board lies on the floor plate, the processors, the memory and the cards on the board's seats, the
 * drives in the cages behind its front and its supply in its bay at the rear. A server's supply is a slim one that
 * slides in whatever the player gave it, and a board with no model of its own is drawn as a server board of its era.
 */
final class ServerBench {

    private static final Map<BlockEntity, Kept> KEPT = new WeakHashMap<>();
    /* The chassis is kept among its machine's parts by this name. */
    private static final String CHASSIS = "server_chassis";
    private static final String FRONT = "front_";
    private static final String SEAT_BOARD = "seat_board";
    private static final String SEAT_SUPPLY = "seat_supply";
    private static final String SEAT_CPU = "seat_cpu";
    private static final String DISK = "disk_";
    /* A disk whose model names no form is a full-size one. */
    private static final String FULL_SIZE = "hdd35";
    private static final int NAMED = 16;
    private static final String[] CPU_SEATS = DeviceLamps.numbered("seat_cpu_", NAMED);
    private static final String[] RAM_SEATS = DeviceLamps.numbered("seat_ram_", NAMED);
    private static final String[] CARD_SEATS = DeviceLamps.numbered("seat_card_", NAMED);
    /* How far past the board's edge a card may reach, in pixels, before the chassis's own wall. */
    private static final double CARD_OVER = 1.0;
    private static final double MIDDLE = 0.5;
    /* Shows the front of the kind of server drawn, one at a time on the thread that draws. */
    private static final IKitDriver<String> FRONTS = new IKitDriver<>() {
        @Override
        public void drive(final String front, final ModelAnimator animator, final double seconds) {
        }

        @Override
        public void move(final String front, final ModelPose pose, final double seconds) {
            final List<ModelBone> bones = pose.model().bones();
            for (int i = 0; i < bones.size(); i++) {
                final String name = bones.get(i).name();
                if (name.startsWith(FRONT)) {
                    pose.setHidden(i, !name.equals(front));
                }
            }
        }

        @Override
        public boolean movesBones() {
            return true;
        }
    };

    private ServerBench() {
    }

    /** Whether {@code building} is a server, which this draws. */
    static boolean takes(final ItemStack building) {
        return ServerItem.chassisOf(building) != null;
    }

    /** The parts of {@code server}, each by the slot it is in: its hardware's, then its own bays' after them. */
    static List<PrebuilderJob.Piece> pieces(final BlockEntity owner, final ItemStack server) {
        return kept(owner, server).pieces();
    }

    /** Where each part of {@code server} sits, by its slot's key, from its block's corner; none until it is drawn. */
    static Map<String, Matrix4f> seats(final BlockEntity owner, final ItemStack server) {
        final Map<String, Matrix4f> seats = new HashMap<>();
        final PoseStack poses = new PoseStack();
        final Kept kept = kept(owner, server);
        final KitInstance chassis = chassis(owner, kept);
        if (chassis == null) {
            return Map.of();
        }
        PartModels.noteWhereParts(seats, poses);
        poses.translate(MIDDLE, 0, MIDDLE);
        try {
            parts(kept, chassis, slot -> true, new PartModels.Drawer(owner, false, poses,
                    Minecraft.getInstance().renderBuffers().bufferSource(), 0, 0, 0));
        } finally {
            PartModels.stopNoting();
        }
        return seats;
    }

    /** Draws {@code server}, its block's corner where {@code poses} stands, with the parts {@code seated} takes. */
    static void draw(final BlockEntity owner, final ItemStack server, final IntPredicate seated, final PoseStack poses,
                     final MultiBufferSource buffers, final int light, final int overlay, final float partialTick) {
        final Kept kept = kept(owner, server);
        final KitInstance chassis = chassis(owner, kept);
        if (chassis == null) {
            return;
        }
        poses.pushPose();
        poses.translate(MIDDLE, 0, MIDDLE);
        KitRenderer.draw(chassis, ModelDefinition.Variant.NONE, owner, poses, buffers, light, overlay, null,
                owner.getLevel(), true);
        parts(kept, chassis, seated, new PartModels.Drawer(owner, false, poses, buffers, light, overlay, partialTick));
        poses.popPose();
    }

    /* The board on the chassis's floor and everything on it, the supply in its bay, the drives in their cages. */
    private static void parts(final Kept kept, final KitInstance chassis, final IntPredicate seated,
                              final PartModels.Drawer drawer) {
        KitInstance board = null;
        int drives = 0;
        final Map<Integer, PrebuilderJob.Piece> cards = new HashMap<>();
        for (final PrebuilderJob.Piece piece : kept.pieces()) {
            final PartModels.Part part = seated.test(piece.slot()) ? PartModels.part(piece.drawn()) : null;
            final int bay = piece.slot() - ServerHardwareHandler.SLOTS;
            final int nth = bay >= 0 ? drives++ : 0;
            if (part == null) {
                continue;
            }
            final String key = PartModels.Drawer.key(piece.slot());
            if (piece.slot() == ServerHardwareHandler.MOBO) {
                board = drawer.draw(key, part, chassis, SEAT_BOARD, false, null, null);
            } else if (piece.slot() == ServerHardwareHandler.PSU) {
                drawer.draw(key, part, chassis, SEAT_SUPPLY, false, null, null);
            } else if (bay >= 0) {
                final String kind = part.kind();
                final String form = kind != null && kind.startsWith(DISK) ? kind.substring(DISK.length()) : FULL_SIZE;
                drawer.draw(key, part, chassis, "seat_" + form + "_" + nth, false, null, null);
            } else if (piece.slot() >= ServerHardwareHandler.GPU_START) {
                cards.put(cardSeat(piece.slot()), piece);
            } else if (board != null) {
                drawer.draw(key, part, board, boardSeat(piece.slot()), false, null, null);
            }
        }
        if (board != null && !cards.isEmpty()) {
            drawer.cards(board, CARD_SEATS.length, k -> cards.get(k).slot(),
                    k -> cards.containsKey(k) ? cards.get(k).drawn() : null, k -> CARD_SEATS[k], CARD_OVER);
        }
    }

    /* The seat on the board of what is in hardware slot {@code slot}: a processor's or a module's. */
    private static String boardSeat(final int slot) {
        if (slot < ServerHardwareHandler.RAM_START) {
            final int nth = slot - ServerHardwareHandler.CPU_START;
            return nth == 0 ? SEAT_CPU : CPU_SEATS[nth];
        }
        return RAM_SEATS[slot - ServerHardwareHandler.RAM_START];
    }

    /* Which of the board's cards the one in hardware slot {@code slot} is. */
    private static int cardSeat(final int slot) {
        return slot >= ServerHardwareHandler.BASEBOARD_START
                ? slot - ServerHardwareHandler.BASEBOARD_START + ServerHardwareHandler.GPU
                : slot - ServerHardwareHandler.GPU_START;
    }

    /* The chassis of the server's era as it is this frame, or none while its model is not loaded. */
    private static @Nullable KitInstance chassis(final BlockEntity owner, final Kept kept) {
        final KitModel model = KitModels.look(id("geo/server_chassis_" + kept.era() + ".geo.json"),
                id("textures/model/rack/server_chassis_" + kept.era() + ".png"),
                id("animations/server_chassis_" + kept.era() + ".animation.json")).orElse(null);
        if (model == null) {
            return null;
        }
        final KitInstance instance = KitAnimations.part(owner, CHASSIS, model);
        instance.animate(KitClock.frame(), 0, FRONTS, kept.front(), IAnimationListener.NONE);
        return instance;
    }

    /* The machine's server, its parts read again only for another one. */
    private static Kept kept(final BlockEntity owner, final ItemStack server) {
        final Kept before = KEPT.get(owner);
        if (before != null && before.models() == KitModels.reloadedAt() && ItemStack.matches(before.server(), server)) {
            return before;
        }
        final RackChassis chassis = ServerItem.chassisOf(server);
        final String era = chassis.era().isAtLeast(HardwareEra.EXA) ? HardwareEra.EXA.path()
                : HardwareEra.withParts(chassis.era()).path();
        final List<PrebuilderJob.Piece> pieces = new ArrayList<>();
        final ItemStack read = server.copy();
        final ServerHardwareHandler hardware = new ServerHardwareHandler(read);
        for (int slot = 0; slot < hardware.getSlots(); slot++) {
            final ItemStack part = hardware.getStackInSlot(slot);
            if (!part.isEmpty()) {
                pieces.add(new PrebuilderJob.Piece(slot, ComputerKit.rank(part), drawn(slot, part, era)));
            }
        }
        final ServerDrivesHandler drives = new ServerDrivesHandler(() -> read, () -> { });
        for (int bay = 0; bay < drives.getSlots(); bay++) {
            final ItemStack drive = drives.getStackInSlot(bay);
            if (!drive.isEmpty()) {
                pieces.add(new PrebuilderJob.Piece(ServerHardwareHandler.SLOTS + bay, ComputerKit.rank(drive),
                        BuiltInRegistries.ITEM.getKey(drive.getItem())));
            }
        }
        final Kept made = new Kept(server.copy(), KitModels.reloadedAt(), era,
                FRONT + chassis.look().name().toLowerCase(Locale.ROOT), List.copyOf(pieces));
        KEPT.put(owner, made);
        return made;
    }

    /* The model a part is drawn by: its own, but for the supply and for a board with no seats to put anything on. */
    private static ResourceLocation drawn(final int slot, final ItemStack part, final String era) {
        final ResourceLocation item = BuiltInRegistries.ITEM.getKey(part.getItem());
        if (slot == ServerHardwareHandler.PSU) {
            return id("server_supply_" + era);
        }
        if (slot == ServerHardwareHandler.MOBO) {
            final PartModels.Part own = PartModels.part(item);
            final boolean seats = own != null && own.model().data().bones().stream()
                    .anyMatch(bone -> bone.name().equals(SEAT_CPU));
            return seats ? item : id("server_board_" + era);
        }
        return item;
    }

    private static ResourceLocation id(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }

    /*
     * A machine's server: the item it was read from, when the models were read, its era and the front of its kind, and
     * its parts.
     */
    private record Kept(ItemStack server, long models, String era, String front, List<PrebuilderJob.Piece> pieces) {
    }
}
