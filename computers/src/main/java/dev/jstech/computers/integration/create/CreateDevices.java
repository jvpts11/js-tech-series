/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.create;

import dev.jstech.computers.contraption.IContraptionBody;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Makes J's Computers' blocks that are Create's own kinds, the kinetic Rotational Interface and Scanner, and their
 * block entities. Reached only through {@link CreateComputers} once Create is met: each method hands back the game's
 * own types, so the guard that calls it never loads a class built on Create's.
 */
final class CreateDevices {

    private CreateDevices() {
    }

    static Block rotationalInterface(final BlockBehaviour.Properties properties) {
        return new KineticRotationalInterfaceBlock(properties);
    }

    static BlockEntity rotationalInterface(final BlockPos pos, final BlockState state) {
        return new KineticRotationalInterfaceBlockEntity(pos, state);
    }

    static Block rotationalScanner(final BlockBehaviour.Properties properties) {
        return new KineticRotationalScannerBlock(properties);
    }

    static BlockEntity rotationalScanner(final BlockPos pos, final BlockState state) {
        return new KineticRotationalScannerBlockEntity(pos, state);
    }

    /** Create's trains as the Station Monitors read and steer them. */
    static IStations stations() {
        return new CreateStations();
    }

    /** The contraption an entity is, or null for any other. */
    @Nullable
    static IContraptionBody contraption(final Entity mover) {
        return CreateBody.of(mover);
    }

    /** Create's logistics network as the Logistics Uplinks reach it. */
    static ILogistics logistics() {
        return new CreateLogistics();
    }

    /** Create's schematics as AutodeckCAD prints them. */
    static ISchematics schematics() {
        return new CreateSchematics();
    }
}
