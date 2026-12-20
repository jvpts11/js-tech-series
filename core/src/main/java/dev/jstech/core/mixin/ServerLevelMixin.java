/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.mixin;

import dev.jstech.core.fire.Fires;
import dev.jstech.core.moving.MovingStructures;
import dev.jstech.core.room.Rooms;
import dev.jstech.core.weather.Forecasts;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tells the sealed rooms, the fire kit and the moving structures of every block that changes. The game's events tell
 * of blocks broken, placed, blown up and pushed, but not of a block changed by a command, by another mod's machine or
 * without telling its neighbours, nor of a fire lit or gone out; a room opened by one of those would stay sealed, a
 * fire would go unseen, and a structure would lose count of the blocks of its plot of the yard, whose box grows with
 * a block set past its edge. The game calls this method for every block that changes, by any means: it only notes
 * where, and the rooms and the fires are worked out later, away from the change.
 */
@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {

    @Inject(method = "onBlockStateChange", at = @At("HEAD"))
    private void jscore$noteForRooms(final BlockPos pos, final BlockState before, final BlockState after,
                                     final CallbackInfo info) {
        Rooms.noteChange((ServerLevel) (Object) this, pos, before, after);
        Fires.noteChange((ServerLevel) (Object) this, pos, before, after);
        MovingStructures.noteChange((ServerLevel) (Object) this, pos, before, after);
    }

    /*
     * The weather cycle's four draws (how long until it rains or thunders, how long it does) taken from the weather
     * drawn ahead instead of the dice: the same ranges, drawn earlier, so a forecast knows them before they come.
     */
    @Redirect(method = "advanceWeatherCycle", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/util/valueproviders/IntProvider;sample(Lnet/minecraft/util/RandomSource;)I"))
    private int jscore$drawFromTheForecast(final IntProvider provider, final RandomSource random) {
        return Forecasts.draw((ServerLevel) (Object) this, provider);
    }
}
