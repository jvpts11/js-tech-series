/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.video;

import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.ApiStatus;

/** What videos listen to on the player's game: its shaders, its sounds, its ticks and its leaving a world. */
@ApiStatus.Internal
public final class VideoClientSetup {

    private VideoClientSetup() {
    }

    /** Once, from the mod's constructor on a player's game. */
    public static void listen(final IEventBus modBus) {
        VideoShaders.listen(modBus);
        modBus.addListener(FMLClientSetupEvent.class, event -> event.enqueueWork(HeardSounds::listen));
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> {
            if (Minecraft.getInstance().level != null) {
                HeardSounds.tick(System.nanoTime());
            }
            VideoPlayer.tick();
        });
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> VideoPlayer.closeAll());
    }
}
