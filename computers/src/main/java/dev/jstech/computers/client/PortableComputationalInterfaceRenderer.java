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
import dev.jstech.computers.integration.create.PortableComputationalInterfaceBlockEntity;
import dev.jstech.core.client.model.DockConnector;
import dev.jstech.core.client.model.DockConnector.Look;
import dev.jstech.core.client.model.DockConnector.Mating;
import dev.jstech.core.client.model.DockConnector.Section;
import dev.jstech.core.client.model.kit.KitBlockEntityRenderer;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * A Portable Computational Interface's connector, as the approved design draws it (computers/docs/design/
 * implementation.md, "Create"): a wide one, its boot banded with the colour of the kind of cable it carries, pushed out
 * of its face up to the middle of the gap ({@link DockConnector}).
 */
@PaletteHolder
public final class PortableComputationalInterfaceRenderer
        implements BlockEntityRenderer<PortableComputationalInterfaceBlockEntity> {

    /** The colour band of each kind of cable a connector carries: none, access, backbone, long distance, HPC, USB. */
    private static final Palette<Kinds> KINDS = Palettes.declare(JsComputers.MODID, "block/pci_kinds",
            new Kinds(0xFF8C9298, 0xFF60A0E2, 0xFF5FE07A, 0xFFE87828, 0xFFB860DE, 0xFFECC03C));
    private static final Look LOOK = new Look(new Section(3, 13, 5, 11), new Section(4, 12, 5.5F, 10.5F),
            new Section(5.5F, 10.5F, 6.5F, 9.5F), DockConnector.BOOT, new Mating(ResourceLocation.fromNamespaceAndPath(
            JsComputers.MODID, "block/integration/pci_mating"), 16, 16), DockConnector.FLANGE, 0, false, false);
    private static final int VIEW_DISTANCE = 64;

    public PortableComputationalInterfaceRenderer(final BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(final PortableComputationalInterfaceBlockEntity face, final float partialTick,
                       final PoseStack poses, final MultiBufferSource buffers, final int given, final int overlay) {
        /*
         * The connector stands out of the block, in the air before its face. Aboard a Create train it is given the
         * light inside its own block, none for a solid cube, and was drawn black: it takes the light around it.
         */
        DockConnector.draw(poses, buffers, KitBlockEntityRenderer.lightAround(face.getLevel(), face.getBlockPos(),
                given), face.getBlockState().getValue(BlockStateProperties.FACING), face.drawnReach(partialTick),
                face.docked(), LOOK.tinted(KINDS.get().of(face.kind())));
    }

    @Override
    public int getViewDistance() {
        return VIEW_DISTANCE;
    }

    /**
     * The colour bands of the kinds of cable.
     *
     * @param none         no cable: a plain grey
     * @param access       the access line
     * @param backbone     the backbone line
     * @param longDistance the long-distance line
     * @param hpc          the HPC interconnect
     * @param peripheral   the peripheral cable
     */
    private record Kinds(int none, int access, int backbone, int longDistance, int hpc, int peripheral) {

        int of(final int kind) {
            return switch (kind) {
                case PortableComputationalInterfaceBlockEntity.ACCESS -> access;
                case PortableComputationalInterfaceBlockEntity.BACKBONE -> backbone;
                case PortableComputationalInterfaceBlockEntity.LONG_DISTANCE -> longDistance;
                case PortableComputationalInterfaceBlockEntity.HPC -> hpc;
                case PortableComputationalInterfaceBlockEntity.PERIPHERAL -> peripheral;
                default -> none;
            };
        }
    }
}
