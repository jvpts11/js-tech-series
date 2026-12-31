/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.jstechseries.energy.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.jstech.core.JsCore;
import dev.jstech.core.client.model.DockConnector;
import dev.jstech.core.client.model.DockConnector.Look;
import dev.jstech.core.client.model.DockConnector.Mating;
import dev.jstech.core.client.model.DockConnector.Section;
import dev.jstech.core.client.model.kit.KitBlockEntityRenderer;
import dev.jstech.core.jstechseries.energy.AbstractPortableEnergyInterfaceBlockEntity;
import dev.jstech.core.jstechseries.energy.EnergyConverterBlock;
import dev.jstech.core.jstechseries.energy.PortableEnergyInterfaces;
import dev.jstech.core.jstechseries.energy.PortableFeInterfaceBlockEntity;
import dev.jstech.core.jstechseries.energy.VoltageClass;
import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.CommonColors;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * A portable energy interface's connector: J's Energy's square one, its two copper bars in the colour of its voltage
 * class, with a clip on each side; and FE's smaller one, its red socket round its pin.
 */
public final class PortableEnergyInterfaceRenderer
        implements BlockEntityRenderer<AbstractPortableEnergyInterfaceBlockEntity> {

    private static final Look FE = new Look(new Section(4, 12, 4, 12), new Section(5, 11, 5, 11),
            new Section(6, 10, 6, 10), DockConnector.BOOT, new Mating(art("fe_mating"), 8, 8), art("fe_hood"),
            CommonColors.WHITE, true, false);
    private static final Map<VoltageClass, Look> JE = Arrays.stream(VoltageClass.values())
            .collect(Collectors.toUnmodifiableMap(Function.identity(), PortableEnergyInterfaceRenderer::je));
    private static final int VIEW_DISTANCE = 64;

    public PortableEnergyInterfaceRenderer(final BlockEntityRendererProvider.Context context) {
    }

    /** Hands the mod's bus what this answers, once, from the Core's client. */
    public static void listen(final IEventBus modBus) {
        if (PortableEnergyInterfaces.JE_BE != null && PortableEnergyInterfaces.FE_BE != null) {
            modBus.addListener(EntityRenderersEvent.RegisterRenderers.class, event -> {
                event.registerBlockEntityRenderer(PortableEnergyInterfaces.JE_BE.get(),
                        PortableEnergyInterfaceRenderer::new);
                event.registerBlockEntityRenderer(PortableEnergyInterfaces.FE_BE.get(),
                        PortableEnergyInterfaceRenderer::new);
            });
        }
    }

    @Override
    public void render(final AbstractPortableEnergyInterfaceBlockEntity face, final float partialTick,
                       final PoseStack poses, final MultiBufferSource buffers, final int given, final int overlay) {
        // The connector stands in the air before its face, and takes the light there: inside its own block is none.
        DockConnector.draw(poses, buffers, KitBlockEntityRenderer.lightAround(face.getLevel(), face.getBlockPos(),
                given), face.facing(), face.drawnReach(partialTick), face.docked(), look(face));
    }

    @Override
    public int getViewDistance() {
        return VIEW_DISTANCE;
    }

    private static Look look(final AbstractPortableEnergyInterfaceBlockEntity face) {
        if (face instanceof PortableFeInterfaceBlockEntity) {
            return FE;
        }
        return JE.get(VoltageClass.ofRank(face.getBlockState().getValue(EnergyConverterBlock.VOLTAGE))
                .orElse(VoltageClass.LOW));
    }

    private static Look je(final VoltageClass voltage) {
        final String of = PortableEnergyInterfaces.shortName(voltage);
        return new Look(new Section(3, 13, 3, 13), new Section(4, 12, 4, 12), new Section(5.5F, 10.5F, 5.5F, 10.5F),
                art("je_boot"), new Mating(art("je_mating_" + of), 10, 10), art("je_band_" + of), CommonColors.WHITE,
                true, true);
    }

    private static ResourceLocation art(final String name) {
        return ResourceLocation.fromNamespaceAndPath(JsCore.MODID, "block/portable_interface/" + name);
    }
}
