/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity;
import dev.jstech.computers.blockentity.FloorServerBlockEntity;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.mainframe.PartsModuleBlockEntity;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.core.bigblock.AbstractBigBlock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.IntPredicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * A machine of several blocks drawn where none stands (computers/docs/design/survival.md): the Mainframe, the
 * Subframe, the WAN Gateway, the Floor Server or the Mainframe's module a large machine works on, from the item it
 * will be, drawn by its own renderer with the parts it has so far. One kept for each machine, its parts put in it
 * again only when what it shows changes.
 *
 * <p>Where a part sits is read from the machine's own drawing. A part its model draws as a piece of itself, or whose
 * place is behind its front, has no seat of its own there: it goes in at the middle of the machine.
 */
final class LargeBench {

    private static final Map<BlockEntity, Kept> KEPT = new WeakHashMap<>();
    private static final BlockPos ORIGIN = BlockPos.ZERO;
    /* How far behind the machine's front a part with no seat of its own is let go, in blocks. */
    private static final float BEHIND_THE_FRONT = 0.5F;

    private LargeBench() {
    }

    /** Whether {@code building} is a machine of several blocks, which this draws. */
    static boolean takes(final ItemStack building) {
        return Block.byItem(building.getItem()) instanceof AbstractBigBlock;
    }

    /** The parts of {@code machine}, each by the place its item carries it in. */
    static List<PrebuilderJob.Piece> pieces(final BlockEntity owner, final ItemStack machine) {
        final Kept kept = kept(owner, machine);
        return kept == null ? List.of() : kept.pieces();
    }

    /** From its first block's corner to the middle of its front's foot, turned back: where a rig's case stands. */
    static Vector3f corner(final BlockEntity owner, final ItemStack machine) {
        final Kept kept = kept(owner, machine);
        return kept == null ? new Vector3f() : new Vector3f(-kept.shape().middle(), 0, -kept.shape().front());
    }

    /** How many blocks wide it is. */
    static int wide(final BlockEntity owner, final ItemStack machine) {
        final Kept kept = kept(owner, machine);
        return kept == null ? 1 : kept.shape().wide();
    }

    /** Where each part of {@code machine} sits, by its place's key, from its first block's corner. */
    static Map<String, Matrix4f> seats(final BlockEntity owner, final ItemStack machine) {
        final Kept kept = kept(owner, machine);
        if (kept == null) {
            return Map.of();
        }
        show(kept, place -> true, true);
        final Map<String, Matrix4f> seats = new HashMap<>(switch (kept.entity()) {
            case AbstractCabinetComputerBlockEntity cabinet -> CabinetRenderer.seats(cabinet);
            case PartsModuleBlockEntity module -> MainframeModuleRenderer.seats(module);
            default -> Map.of();
        });
        if (seats.isEmpty() && kept.entity() instanceof AbstractCabinetComputerBlockEntity) {
            // Its model is still being read: the machine asks again.
            return Map.of();
        }
        final Shape shape = kept.shape();
        for (final PrebuilderJob.Piece piece : kept.pieces()) {
            seats.computeIfAbsent(PartModels.Drawer.key(piece.slot()), key -> new Matrix4f().translation(
                    shape.middle(), shape.tall() / 2F, shape.front() + BEHIND_THE_FRONT));
        }
        return seats;
    }

    /**
     * Draws {@code machine}, its first block's corner where {@code poses} stands, facing north, with the parts in the
     * places {@code seated} takes, its insides to be seen when {@code open}.
     */
    static void draw(final BlockEntity owner, final ItemStack machine, final IntPredicate seated, final boolean open,
                     final PoseStack poses, final MultiBufferSource buffers, final int light, final int overlay,
                     final float partialTick) {
        final Kept kept = kept(owner, machine);
        if (kept == null) {
            return;
        }
        show(kept, seated, open);
        final BlockEntityRenderer<BlockEntity> renderer =
                Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(kept.entity());
        if (renderer != null) {
            renderer.render(kept.entity(), partialTick, poses, buffers, light, overlay);
        }
    }

    /* Puts in the copy the parts {@code seated} takes and no other, touching only the places that change. */
    private static void show(final Kept kept, final IntPredicate seated, final boolean open) {
        if (kept.entity() instanceof AbstractCabinetComputerBlockEntity cabinet) {
            cabinet.showOpen(open);
        } else if (kept.entity() instanceof PartsModuleBlockEntity module) {
            module.showOpen(open);
        }
        final ItemContainerContents parts = kept.machine().getOrDefault(ComputingComponents.ASSEMBLED_HARDWARE.get(),
                ItemContainerContents.EMPTY);
        boolean changed = false;
        int at = 0;
        for (final IItemHandlerModifiable each : kept.places()) {
            for (int slot = 0; slot < each.getSlots(); slot++, at++) {
                final ItemStack wanted = at < parts.getSlots() && seated.test(at) ? parts.getStackInSlot(at)
                        : ItemStack.EMPTY;
                if (!ItemStack.matches(each.getStackInSlot(slot), wanted)) {
                    each.setStackInSlot(slot, wanted.copy());
                    changed = true;
                }
            }
        }
        if (changed && kept.entity() instanceof AbstractCabinetComputerBlockEntity cabinet) {
            cabinet.showOwnParts();
        }
    }

    /* The machine's copy, made again for another item. */
    private static @Nullable Kept kept(final BlockEntity owner, final ItemStack machine) {
        final Kept last = KEPT.get(owner);
        if (last != null && ItemStack.matches(last.machine(), machine)) {
            return last;
        }
        final Kept made = make(owner, machine);
        if (made == null) {
            KEPT.remove(owner);
        } else {
            KEPT.put(owner, made);
        }
        return made;
    }

    private static @Nullable Kept make(final BlockEntity owner, final ItemStack machine) {
        if (!(Block.byItem(machine.getItem()) instanceof AbstractBigBlock block)) {
            return null;
        }
        final BlockEntity entity = block.newBlockEntity(owner.getBlockPos(), block.defaultBlockState());
        if (entity == null || owner.getLevel() == null) {
            return null;
        }
        entity.setLevel(owner.getLevel());
        final Shape shape = Shape.of(block.footprint(ORIGIN, Direction.NORTH));
        final List<IItemHandlerModifiable> places = switch (entity) {
            case AbstractCabinetComputerBlockEntity cabinet -> cabinet.partPlaces();
            case PartsModuleBlockEntity module -> List.of(module.slots());
            default -> List.of();
        };
        final ItemContainerContents parts = machine.getOrDefault(ComputingComponents.ASSEMBLED_HARDWARE.get(),
                ItemContainerContents.EMPTY);
        if (entity instanceof FloorServerBlockEntity) {
            // Its server is one thing in it, which its model draws whole; the parts of that server are what goes in.
            entity.applyComponentsFromItemStack(machine);
            return new Kept(machine.copy(), entity, places, shape, serverPieces(parts));
        }
        return new Kept(machine.copy(), entity, places, shape, PrebuilderJob.pieces(parts));
    }

    /* A Floor Server's parts: its server's first, each by its slot, then its drives after them. */
    private static List<PrebuilderJob.Piece> serverPieces(final ItemContainerContents held) {
        if (held.getSlots() == 0) {
            return List.of();
        }
        final ItemContainerContents hardware = ServerItem.hardware(held.getStackInSlot(0));
        final List<PrebuilderJob.Piece> pieces = new ArrayList<>(PrebuilderJob.pieces(hardware));
        for (final PrebuilderJob.Piece drive : PrebuilderJob.pieces(held)) {
            if (drive.slot() > 0) {
                pieces.add(new PrebuilderJob.Piece(hardware.getSlots() + drive.slot(), drive.rank(), drive.drawn()));
            }
        }
        return pieces;
    }

    /* A large machine's copy of what it works on: the item it was made for, the copy, where its parts go, its shape. */
    private record Kept(ItemStack machine, BlockEntity entity, List<IItemHandlerModifiable> places, Shape shape,
                        List<PrebuilderJob.Piece> pieces) {
    }

    /*
     * A machine's blocks, from its first block's corner, facing north: the middle of its width, where its front is
     * along its depth, how wide and how tall it is.
     */
    private record Shape(float middle, float front, int wide, int tall) {

        static Shape of(final List<BlockPos> blocks) {
            int least = Integer.MAX_VALUE;
            int most = Integer.MIN_VALUE;
            int front = Integer.MAX_VALUE;
            int top = 0;
            for (final BlockPos block : blocks) {
                least = Math.min(least, block.getX());
                most = Math.max(most, block.getX());
                front = Math.min(front, block.getZ());
                top = Math.max(top, block.getY());
            }
            return new Shape((least + most + 1) / 2F, front, most - least + 1, top + 1);
        }
    }
}
