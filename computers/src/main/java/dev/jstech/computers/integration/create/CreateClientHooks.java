/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.create;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.OrientedRotatingVisual;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import dev.jstech.computers.integration.IntegrationBlocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import java.util.List;

/**
 * The side of J's Computers' client work with Create that names Create's classes, loaded only on a client with
 * Create: the shafts of the Rotational Interface and Scanner drawn as Create draws a motor's, by Flywheel where it
 * draws, by a block entity renderer where it does not.
 */
final class CreateClientHooks {

    private CreateClientHooks() {
    }

    static void start(final IEventBus modBus) {
        modBus.addListener(EntityRenderersEvent.RegisterRenderers.class, CreateClientHooks::renderers);
        modBus.addListener(FMLClientSetupEvent.class, CreateClientHooks::visuals);
    }

    private static void renderers(final EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(kinetic(IntegrationBlocks.ROTATIONAL_INTERFACE_BE.get()),
                KineticShaftRenderer::new);
        event.registerBlockEntityRenderer(kinetic(IntegrationBlocks.ROTATIONAL_SCANNER_BE.get()),
                KineticShaftRenderer::new);
    }

    private static void visuals(final FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (final BlockEntityType<KineticBlockEntity> type : List.of(
                    kinetic(IntegrationBlocks.ROTATIONAL_INTERFACE_BE.get()),
                    kinetic(IntegrationBlocks.ROTATIONAL_SCANNER_BE.get()))) {
                SimpleBlockEntityVisualizer.builder(type)
                        .factory(OrientedRotatingVisual.of(AllPartialModels.SHAFT_HALF))
                        .skipVanillaRender(be -> true)
                        .apply();
            }
        });
    }

    /*
     * The block entity type as Create's kinetic kind: with Create, the factory behind it makes nothing else (it is
     * registered as a plain type so a world without Create keeps the same registries).
     */
    @SuppressWarnings("unchecked")
    private static BlockEntityType<KineticBlockEntity> kinetic(final BlockEntityType<BlockEntity> type) {
        return (BlockEntityType<KineticBlockEntity>) (BlockEntityType<?>) type;
    }
}
