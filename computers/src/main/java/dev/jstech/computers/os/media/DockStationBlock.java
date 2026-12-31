/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.media;

import com.mojang.serialization.MapCodec;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.menu.DockStationMenu;
import dev.jstech.core.content.Device;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Dock Station: three steps on the desk, a slot for a disk of any era on each, and the USB port for the flash
 * drive in its front. A click with a disk puts it in the tray its size fits and a click with the stick plugs it in; a
 * click with an empty hand on a disk, or on the stick, takes that one out; a sneak-click takes out the last thing put
 * in (the stick first, then the trays from the bottom); and a click anywhere else on the dock opens its window, where
 * each tray and the port show what they hold and its letter on the computer.
 */
@TextHolder
public class DockStationBlock extends MediaReaderBlock {

    public static final MapCodec<DockStationBlock> CODEC = simpleCodec(DockStationBlock::new);

    /** The dock's block entity, ticking its link and its letters, with its window as its menu. */
    private static final Device<DockStationBlockEntity> DEVICE =
            Device.of(() -> ComputingModule.DOCK_STATION_BE.get()).ticks(DockStationBlockEntity::dockTick)
                    .opensMenu(DockStationMenu::new);

    private static final TextKey TRAY_TAKEN = TextKey.of("jsc.dock_station.tray_taken",
            "That tray already holds a disk - click the disk with an empty hand to take it out.");
    private static final TextKey TOO_NEW = TextKey.of("jsc.dock_station.too_new",
            "Too new for this Dock Station: a %s dock takes disks of its era or older.");

    public DockStationBlock(final Properties properties) {
        super(MediaDriveType.DOCK_STATION, properties, DEVICE);
    }

    /** The stick in its port, which stands out of the block and is looked at and taken out as a disk is. */
    @Override
    public List<AABB> standingParts(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return (held(level, pos) >> DockStationBlockEntity.USB & 1) != 0
                ? List.of(DockPlaces.box(DockStationBlockEntity.USB, true, state.getValue(FACING))) : List.of();
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    /** The dock is one model drawn by the block entity; the block itself paints nothing over it. */
    @Override
    protected RenderShape getRenderShape(final BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    /** Its three steps and the disks standing on them, so a look past the top of one lands on what is behind it. */
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos,
                                  final CollisionContext context) {
        return DockPlaces.shape(held(level, pos), state.getValue(FACING));
    }

    @Override
    protected ItemInteractionResult useItemOn(final ItemStack heldStack, final BlockState state, final Level level,
                                              final BlockPos pos, final Player player, final InteractionHand hand,
                                              final BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof DockStationBlockEntity dock)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide()) {
                give(player, level, pos, ejectLast(dock));
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }
        if (heldStack.isEmpty()) {
            return takeOut(dock, state, level, pos, player, hand, hit);
        }
        if (DockStationBlockEntity.bayOf(heldStack) < 0) {
            return super.useItemOn(heldStack, state, level, pos, player, hand, hit);
        }
        if (!level.isClientSide()) {
            final ItemStack left = dock.insertDisk(heldStack.copyWithCount(1));
            if (left.isEmpty()) {
                heldStack.shrink(1);
            } else {
                final Text why = DockStationBlockEntity.ofItsEra(heldStack) ? TRAY_TAKEN.text()
                        : TOO_NEW.with(MediaDriveType.DOCK_STATION.era().text());
                player.displayClientMessage(GameText.component(why), true);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }

    /* The empty hand takes the disk or the stick it clicks; anywhere else the click opens the dock's window. */
    private static ItemInteractionResult takeOut(final DockStationBlockEntity dock, final BlockState state,
                                                 final Level level, final BlockPos pos, final Player player,
                                                 final InteractionHand hand, final BlockHitResult hit) {
        final int held = dock.heldPlaces();
        final int place = hand == InteractionHand.MAIN_HAND
                ? DockPlaces.at(pos, state.getValue(FACING), held, hit.getLocation()) : -1;
        if (place < 0 || (held >> place & 1) == 0) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide()) {
            player.setItemInHand(hand, place == DockStationBlockEntity.USB ? dock.ejectMedia() : dock.ejectDisk(place));
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }

    /* What the dock at {@code pos} holds, a bit each place; nothing while its block entity is not there. */
    private static int held(final BlockGetter level, final BlockPos pos) {
        return level.getBlockEntity(pos) instanceof DockStationBlockEntity dock ? dock.heldPlaces() : 0;
    }

    /* The stick first, as the last thing a player reaches for, then the trays from the bottom up. */
    private static ItemStack ejectLast(final DockStationBlockEntity dock) {
        final ItemStack stick = dock.ejectMedia();
        if (!stick.isEmpty()) {
            return stick;
        }
        for (int bay = DockStationBlockEntity.BAYS - 1; bay >= 0; bay--) {
            final ItemStack disk = dock.ejectDisk(bay);
            if (!disk.isEmpty()) {
                return disk;
            }
        }
        return ItemStack.EMPTY;
    }

    private static void give(final Player player, final Level level, final BlockPos pos, final ItemStack stack) {
        if (!stack.isEmpty() && !player.addItem(stack)) {
            Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, stack);
        }
    }
}
