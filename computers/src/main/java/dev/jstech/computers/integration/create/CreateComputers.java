/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration.create;

import dev.jstech.computers.contraption.IContraptionBody;
import dev.jstech.computers.integration.IntegrationPlaceholderBlock;
import dev.jstech.core.integration.PinnedVersions;
import dev.jstech.core.integration.create.CreateIntegration;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import org.jetbrains.annotations.Nullable;

/**
 * J's Computers with Create (computers/docs/design/implementation.md, "Create"), behind its guard: computers ride
 * Create's contraptions running, and stay where they are while they do what they cannot lose; the industrial control
 * cable reads Create's kinetic networks into the {@code create_kinetics} table and sets a Rotation Speed Controller;
 * and J's Computers' blocks for Create do their work: the Rotational Interface and Scanner, the Station Monitor, the
 * Portable Computational Interface and the Logistics Uplink.
 *
 * <p>It starts only on the versions of Create J's Core works with it on; on another it stays off, as J's Core's own
 * work with Create does, and J's Core's log says so. The blocks are registered either way, so worlds and servers
 * agree; without Create they do nothing and are neither shown nor made.
 */
public final class CreateComputers {

    private static volatile boolean on;
    private static volatile IStations stations = IStations.NONE;
    private static volatile ILogistics logistics = ILogistics.NONE;
    private static volatile ISchematics schematics = ISchematics.NONE;

    private CreateComputers() {
    }

    /** Whether J's Computers works with Create: Create is installed, of a version the work is tested against. */
    public static boolean on() {
        return on;
    }

    /** Starts the work with Create from the mod's constructor; a no-op without Create. */
    public static void bootstrap(final IEventBus modBus) {
        if (!CreateIntegration.isLoaded() || !PinnedVersions.covers(CreateIntegration.MOD, CreateIntegration.VERSIONS)) {
            return;
        }
        on = CreateIntegration.MOD.ifLoaded(() -> () -> CreateHooks.start(modBus));
        if (on) {
            KineticTable.declare();
            MachineTable.declare();
            TrainTable.declare();
            StockTable.declare();
            stations = CreateDevices.stations();
            logistics = CreateDevices.logistics();
            schematics = CreateDevices.schematics();
        }
    }

    /** Create's schematics as AutodeckCAD prints them; nothing without Create. */
    public static ISchematics schematics() {
        return schematics;
    }

    /**
     * Starts the client's work with Create from the client's constructor: the shafts of the Rotational Interface and
     * Scanner drawn as Create draws its own. A no-op without Create, or on a version the work is not tested against.
     */
    public static void clientBootstrap(final IEventBus modBus) {
        if (CreateIntegration.isLoaded() && PinnedVersions.covers(CreateIntegration.MOD, CreateIntegration.VERSIONS)) {
            CreateIntegration.MOD.ifLoaded(() -> () -> CreateClientHooks.start(modBus));
        }
    }

    /** Create's logistics network as the Logistics Uplinks reach it; nothing without Create. */
    public static ILogistics logistics() {
        return logistics;
    }

    /** Create's trains as the Station Monitors read and steer them; nothing without Create. */
    public static IStations stations() {
        return stations;
    }

    /** The contraption of Create's that entity is, as the Contraption Manager sees one; null for any other entity. */
    @Nullable
    public static IContraptionBody contraption(final Entity mover) {
        return on ? CreateDevices.contraption(mover) : null;
    }

    /** The Rotational Interface's block: Create's kinetic kind with Create, an inert one without. */
    public static Block rotationalInterfaceBlock(final BlockBehaviour.Properties properties) {
        return on ? CreateDevices.rotationalInterface(properties) : new IntegrationPlaceholderBlock(properties);
    }

    /** The Rotational Interface's block entity; made only with Create, since the inert block has none. */
    public static BlockEntity rotationalInterface(final BlockPos pos, final BlockState state) {
        return CreateDevices.rotationalInterface(pos, state);
    }

    /** The Rotational Scanner's block: Create's kinetic kind with Create, an inert one without. */
    public static Block rotationalScannerBlock(final BlockBehaviour.Properties properties) {
        return on ? CreateDevices.rotationalScanner(properties) : new IntegrationPlaceholderBlock(properties);
    }

    /** The Rotational Scanner's block entity; made only with Create, since the inert block has none. */
    public static BlockEntity rotationalScanner(final BlockPos pos, final BlockState state) {
        return CreateDevices.rotationalScanner(pos, state);
    }
}
