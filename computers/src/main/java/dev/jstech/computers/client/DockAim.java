/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.os.media.DockPlaces;
import dev.jstech.computers.os.media.DockStationBlock;
import dev.jstech.computers.os.media.DockStationBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * The outline of what a player looks at on a Dock Station: the disk, the empty slot or the stick alone, which is what a
 * click there works; looked at anywhere else, the dock is outlined whole.
 */
public final class DockAim {

    private DockAim() {
    }

    /** Hands the game's bus what this answers, once, from the mod's client constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, RenderHighlightEvent.Block.class, DockAim::onBlockHighlight);
    }

    public static void onBlockHighlight(final RenderHighlightEvent.Block event) {
        final Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        final BlockHitResult hit = event.getTarget();
        final BlockPos pos = hit.getBlockPos();
        final BlockState state = minecraft.level.getBlockState(pos);
        if (!(state.getBlock() instanceof DockStationBlock)
                || !(minecraft.level.getBlockEntity(pos) instanceof DockStationBlockEntity dock)) {
            return;
        }
        final Direction facing = state.getValue(HorizontalDirectionalBlock.FACING);
        final int held = dock.heldPlaces();
        final int place = DockPlaces.at(pos, facing, held, hit.getLocation());
        if (place < 0) {
            return;
        }
        final Vec3 camera = event.getCamera().getPosition();
        ButtonOutline.draw(event.getPoseStack(), event.getMultiBufferSource().getBuffer(RenderType.lines()),
                DockPlaces.box(place, (held >> place & 1) != 0, facing).move(pos.getX() - camera.x,
                        pos.getY() - camera.y, pos.getZ() - camera.z));
        event.setCanceled(true);
    }
}
