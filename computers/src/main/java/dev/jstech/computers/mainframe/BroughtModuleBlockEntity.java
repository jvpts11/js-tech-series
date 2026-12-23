/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe;

import dev.jstech.computers.MainframeModules;
import dev.jstech.computers.api.machine.IComputer;
import dev.jstech.computers.api.machine.IOwnMainframeModule;
import dev.jstech.computers.api.machine.MainframeModuleBehaviour;
import dev.jstech.computers.api.machine.OwnMainframeModule;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.machine.OpenComputer;
import dev.jstech.computers.os.IOsHost;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** A Mainframe module another mod brings, docked as every other and doing what its mod's behaviour does. */
public final class BroughtModuleBlockEntity extends AbstractMainframeModuleBlockEntity implements IOwnMainframeModule {

    @Nullable
    private final MainframeModuleBehaviour behaviour;

    public BroughtModuleBlockEntity(final BlockPos pos, final BlockState state) {
        super(MainframeModules.BROUGHT_BE.get(), pos, state);
        final OwnMainframeModule own = state.getBlock() instanceof MainframeModuleBlock block ? block.own() : null;
        this.behaviour = own == null || own.behaviour() == null ? null : own.behaviour().apply(this);
    }

    public static void serverTick(final Level level, final BlockPos pos, final BlockState state,
                                  final BroughtModuleBlockEntity module) {
        if (module.behaviour != null && level instanceof ServerLevel server) {
            module.behaviour.tick(server);
        }
    }

    /** What it does; null for one that does nothing. */
    @Nullable
    public MainframeModuleBehaviour behaviour() {
        return behaviour;
    }

    @Override
    public BlockPos pos() {
        return worldPosition;
    }

    @Override
    @Nullable
    public Level level() {
        return level;
    }

    @Override
    public boolean docked() {
        return isDocked();
    }

    @Override
    public Optional<IComputer> computer() {
        final MainframeBlockEntity mainframe = level == null || level.isClientSide() ? null : mainframe();
        return mainframe == null ? Optional.empty() : OpenComputer.of((IOsHost) mainframe);
    }

    @Override
    public ItemInteractionResult used(final ItemStack held, final BlockPos clicked, final Player player,
                                      final InteractionHand hand, final BlockHitResult hit) {
        if (behaviour == null || !behaviour.used(held, player, hand)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        return ItemInteractionResult.sidedSuccess(level != null && level.isClientSide());
    }

    @Override
    public void spill(final ServerLevel server) {
        if (behaviour != null) {
            behaviour.spill(server);
        }
    }
}
