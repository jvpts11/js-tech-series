/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers;

import dev.jstech.computers.integration.IntegrationBlocks;
import dev.jstech.computers.integration.create.LogisticsUplinkBlock;
import dev.jstech.computers.blockentity.ChargingDockBlockEntity;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.FloorServerBlockEntity;
import dev.jstech.computers.blockentity.FloorServerPartBlockEntity;
import dev.jstech.computers.blockentity.NotebookBlockEntity;
import dev.jstech.computers.blockentity.NotebookChargerBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.blockentity.WorkbenchBlockEntity;
import dev.jstech.computers.chain.ChainBenches;
import dev.jstech.computers.blockentity.ServerRackPartBlockEntity;
import dev.jstech.computers.blockentity.ComputerThermalBudget;
import dev.jstech.computers.blockentity.UpsBlockEntity;
import dev.jstech.computers.integration.computercraft.ComputerCraftIntegration;
import dev.jstech.computers.blockentity.PowerModuleBlockEntity;
import dev.jstech.computers.mainframe.MainframeModulePartBlockEntity;
import dev.jstech.computers.plant.CduBlockEntity;
import dev.jstech.computers.plant.CoolingModuleBlockEntity;
import dev.jstech.computers.plant.CoolingPlant;
import dev.jstech.computers.rack.RackThermalBudget;
import dev.jstech.core.bigblock.BigBlockPartBlockEntity;
import dev.jstech.core.energy.EnergyPorts;
import dev.jstech.core.heat.ThermalBudgets;
import dev.jstech.core.signal.Signals;
import dev.jstech.core.util.Loaded;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Exposes the Computing module's block capabilities that differ by side, or that one block answers for another; an
 * inventory, energy store or tank a block offers on every side is declared as an exposed field of its block entity
 * instead.
 */
public final class ComputingCapabilities {

    private ComputingCapabilities() {
    }

    /** Hands the mod's bus what this answers, once, from the mod's constructor. */
    public static void listen(final IEventBus modBus) {
        modBus.addListener(RegisterCapabilitiesEvent.class, ComputingCapabilities::register);
    }

    public static void register(final RegisterCapabilitiesEvent event) {
        // The Gateway's buffer, for the chest, hopper or turtle on its sides, top or bottom.
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ComputingModule.NETWORK_GATEWAY_BE.get(),
                (be, side) -> be.bufferFor(side));
        // The Gateway's ComputerCraft face, only when there is a ComputerCraft to face.
        ComputerCraftIntegration.registerCapabilities(event);
        // A Logistics Uplink's item face: the network's storage, for the Create Packager standing against it.
        if (IntegrationBlocks.LOGISTICS_UPLINK_BE != null) {
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, IntegrationBlocks.LOGISTICS_UPLINK_BE.get(),
                    (uplink, side) -> side == null
                            || side == uplink.getBlockState().getValue(LogisticsUplinkBlock.FACING)
                            ? uplink.inventory() : null);
        }
        // A Redstone Interface says what it reads or emits to whatever reads the Core's signals.
        Signals.offer(event, ComputingModule.REDSTONE_INTERFACE_BE.get());
        // A rack's heat as a budget, for whatever reads machines' heat through the Core, asked of any of its blocks.
        ThermalBudgets.BUDGET.onBlockEntity(event, ComputingModule.SERVER_RACK_BE.get(),
                (rack, side) -> new RackThermalBudget(rack));
        ThermalBudgets.BUDGET.onBlockEntity(event, ComputingModule.SERVER_RACK_PART_BE.get(),
                (part, side) -> RackThermalBudget.ofPart(part));
        // A Floor Server's the same way, asked of any of its blocks.
        ThermalBudgets.BUDGET.onBlockEntity(event, ComputingModule.FLOOR_SERVER_BE.get(),
                (floor, side) -> new RackThermalBudget(floor));
        ThermalBudgets.BUDGET.onBlockEntity(event, ComputingModule.FLOOR_SERVER_PART_BE.get(),
                (part, side) -> RackThermalBudget.ofPart(part));
        // A liquid-cooled rack's two water ports, each in its own top block, taken from above; an immersion tank's two
        // on its end and its fluid through its roof.
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ComputingModule.SERVER_RACK_PART_BE.get(),
                RackThermalBudget::coolantPort);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ComputingModule.IMMERSION_TANK_BE.get(),
                (tank, side) -> tank.coolantPort(tank.getBlockPos(), side));
        ThermalBudgets.BUDGET.onBlockEntity(event, ComputingModule.IMMERSION_TANK_BE.get(),
                (tank, side) -> new RackThermalBudget(tank));
        // The CDU's four water ports in its roof, taken from above, and its energy at its back.
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, CoolingPlant.CDU_PART_BE.get(), (part, side) -> {
            final CduBlockEntity cdu = CduBlockEntity.of(part);
            return cdu != null && (side == null || side == Direction.UP) ? cdu.waterPort(part.getBlockPos()) : null;
        });
        event.registerBlockEntity(EnergyPorts.PORT, CoolingPlant.CDU_PART_BE.get(), (part, side) -> {
            final CduBlockEntity cdu = CduBlockEntity.of(part);
            return cdu != null && (side == null || side == cdu.back()) ? cdu.energyClassPort(part.getBlockPos())
                    : null;
        });
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, CoolingPlant.CDU_PART_BE.get(), (part, side) -> {
            final CduBlockEntity cdu = CduBlockEntity.of(part);
            return cdu != null && (side == null || side == cdu.back()) ? cdu.feEnergyPort(part.getBlockPos()) : null;
        });
        // A Mainframe module's ports, all in its other blocks: a Power Module's line and a Cooling Module's energy at
        // their backs, a Cooling Module's water in its roof.
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, MainframeModules.PART_BE.get(), (part, side) ->
                moduleOf(part) instanceof CoolingModuleBlockEntity cooling
                        ? cooling.waterPort(part.getBlockPos(), side) : null);
        event.registerBlockEntity(EnergyPorts.PORT, MainframeModules.PART_BE.get(), (part, side) -> {
            final BlockEntity module = moduleOf(part);
            if (module instanceof PowerModuleBlockEntity power) {
                return power.energyPort(part.getBlockPos(), side);
            }
            return module instanceof CoolingModuleBlockEntity cooling
                    ? cooling.energyClassPort(part.getBlockPos(), side) : null;
        });
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, MainframeModules.PART_BE.get(), (part, side) -> {
            final BlockEntity module = moduleOf(part);
            if (module instanceof PowerModuleBlockEntity power) {
                return power.feEnergy(part.getBlockPos(), side);
            }
            return module instanceof CoolingModuleBlockEntity cooling
                    ? cooling.feEnergyPort(part.getBlockPos(), side) : null;
        });
        // What every computer draws its energy through, on every face; the Mainframe's other blocks take it for it.
        offerEnergy(event, ComputingModule.PERSONAL_COMPUTER_BE.get());
        offerEnergy(event, ComputingModule.SMALL_COMPUTER_BE.get());
        offerEnergy(event, ComputingModule.CRAFTING_COMPUTER_BE.get());
        offerEnergy(event, ComputingModule.CLUSTER_MANAGEMENT_COMPUTER_BE.get());
        offerEnergy(event, ComputingModule.MAINFRAME_BE.get());
        offerEnergy(event, ComputingModule.SUBFRAME_BE.get());
        offerEnergy(event, ComputingModule.WAN_GATEWAY_BE.get());
        offerEnergy(event, ComputingModule.MINING_COMPUTER_BE.get());
        offerHeat(event, ComputingModule.PERSONAL_COMPUTER_BE.get());
        offerHeat(event, ComputingModule.SMALL_COMPUTER_BE.get());
        offerHeat(event, ComputingModule.CRAFTING_COMPUTER_BE.get());
        offerHeat(event, ComputingModule.CLUSTER_MANAGEMENT_COMPUTER_BE.get());
        offerHeat(event, ComputingModule.MAINFRAME_BE.get());
        offerHeat(event, ComputingModule.SUBFRAME_BE.get());
        offerHeat(event, ComputingModule.WAN_GATEWAY_BE.get());
        offerThroughParts(event, ComputingModule.MAINFRAME_PART_BE.get());
        offerThroughParts(event, ComputingModule.WAN_GATEWAY_PART_BE.get());
        offerThroughParts(event, ComputingModule.MINING_COMPUTER_PART_BE.get());
        // A UPS takes the line only at its inlet, on its back and sides; the computers against it it feeds itself.
        event.registerBlockEntity(EnergyPorts.PORT, ComputingModule.UPS_BE.get(), UpsBlockEntity::energyPort);
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ComputingModule.UPS_BE.get(),
                UpsBlockEntity::feEnergy);
        // An ASIC takes its energy on every face.
        event.registerBlockEntity(EnergyPorts.PORT, ComputingModule.ASIC_BE.get(), (asic, side) -> asic.energyPort());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ComputingModule.ASIC_BE.get(),
                (asic, side) -> asic.feEnergy());
        // A Mobile Device Charging Dock takes its energy behind it, and nowhere else.
        event.registerBlockEntity(EnergyPorts.PORT, PortableItems.CHARGING_DOCK_BE.get(),
                ChargingDockBlockEntity::energyPort);
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, PortableItems.CHARGING_DOCK_BE.get(),
                ChargingDockBlockEntity::feEnergy);
        // A notebook takes its line only through the dock under it, at the dock's back; a charger at its own back.
        event.registerBlockEntity(EnergyPorts.PORT, Notebooks.NOTEBOOK_BE.get(), NotebookBlockEntity::dockEnergy);
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, Notebooks.NOTEBOOK_BE.get(),
                NotebookBlockEntity::dockFeEnergy);
        event.registerBlockEntity(EnergyPorts.PORT, Notebooks.CHARGER_BE.get(), NotebookChargerBlockEntity::energyPort);
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, Notebooks.CHARGER_BE.get(),
                NotebookChargerBlockEntity::feEnergy);
        // An Electronics Workbench takes its energy behind it, at the socket on its drawers, and nowhere else.
        event.registerBlockEntity(EnergyPorts.PORT, ChainBenches.BENCH_BE.get(), WorkbenchBlockEntity::energyPort);
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ChainBenches.BENCH_BE.get(),
                WorkbenchBlockEntity::feEnergy);
        // A rack takes the energy of the machines in it, on any of its blocks.
        event.registerBlockEntity(EnergyPorts.PORT, ComputingModule.SERVER_RACK_BE.get(),
                (rack, side) -> rack.energyPort());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ComputingModule.SERVER_RACK_BE.get(),
                (rack, side) -> rack.feEnergy());
        event.registerBlockEntity(EnergyPorts.PORT, ComputingModule.IMMERSION_TANK_BE.get(),
                (tank, side) -> tank.energyPort());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ComputingModule.IMMERSION_TANK_BE.get(),
                (tank, side) -> tank.feEnergy());
        event.registerBlockEntity(EnergyPorts.PORT, ComputingModule.SERVER_RACK_PART_BE.get(), (part, side) -> {
            final ServerRackBlockEntity rack = rackOf(part);
            return rack == null ? null : rack.energyPort();
        });
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ComputingModule.SERVER_RACK_PART_BE.get(),
                (part, side) -> {
                    final ServerRackBlockEntity rack = rackOf(part);
                    return rack == null ? null : rack.feEnergy();
                });
        // A Floor Server takes the energy of its server on any of its blocks, as a rack does.
        event.registerBlockEntity(EnergyPorts.PORT, ComputingModule.FLOOR_SERVER_BE.get(),
                (floor, side) -> floor.energyPort());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ComputingModule.FLOOR_SERVER_BE.get(),
                (floor, side) -> floor.feEnergy());
        event.registerBlockEntity(EnergyPorts.PORT, ComputingModule.FLOOR_SERVER_PART_BE.get(), (part, side) -> {
            final FloorServerBlockEntity floor = floorOf(part);
            return floor == null ? null : floor.energyPort();
        });
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ComputingModule.FLOOR_SERVER_PART_BE.get(),
                (part, side) -> {
                    final FloorServerBlockEntity floor = floorOf(part);
                    return floor == null ? null : floor.feEnergy();
                });
    }

    /**
     * Has every computer of {@code type} take energy through its power supply, on every face: J's Energy through J's
     * Core's energy port, and FE while the series takes it. A mod with a computer of its own calls it while the
     * capabilities are registered.
     */
    public static <B extends AbstractComputerBlockEntity> void offerEnergy(final RegisterCapabilitiesEvent event,
                                                                         final BlockEntityType<B> type) {
        event.registerBlockEntity(EnergyPorts.PORT, type, (computer, side) -> computer.energyPort());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, type, (computer, side) -> computer.feEnergy());
    }

    /**
     * Has every computer of {@code type} answer J's Core's thermal budget: its heat against what its case, coolers and
     * fans take away, and its temperature (computers/docs/design/temperature.md). A mod with a computer of its own
     * calls it while the capabilities are registered.
     */
    public static <B extends AbstractComputerBlockEntity> void offerHeat(final RegisterCapabilitiesEvent event,
                                                                       final BlockEntityType<B> type) {
        ThermalBudgets.BUDGET.onBlockEntity(event, type, (computer, side) -> ComputerThermalBudget.of(computer));
    }

    /* The Mainframe module a block of it belongs to, or none while it is bound to none that is loaded. */
    @Nullable
    private static BlockEntity moduleOf(final MainframeModulePartBlockEntity part) {
        final BlockPos origin = part.originPos();
        return origin == null || part.getLevel() == null ? null : Loaded.blockEntity(part.getLevel(), origin);
    }

    /* The Floor Server a block of it belongs to, or none while it is bound to none that is loaded. */
    @Nullable
    private static FloorServerBlockEntity floorOf(final FloorServerPartBlockEntity part) {
        final BlockPos origin = part.originPos();
        if (origin == null || part.getLevel() == null) {
            return null;
        }
        return Loaded.blockEntity(part.getLevel(), origin) instanceof FloorServerBlockEntity floor ? floor : null;
    }

    /* The rack a block of it belongs to, or none while it is bound to no rack that is loaded. */
    @Nullable
    private static ServerRackBlockEntity rackOf(final ServerRackPartBlockEntity part) {
        final BlockPos origin = part.originPos();
        if (origin == null || part.getLevel() == null) {
            return null;
        }
        return Loaded.blockEntity(part.getLevel(), origin) instanceof ServerRackBlockEntity rack ? rack : null;
    }

    /*
     * A cabinet's other blocks take its energy for it and answer for its heat, the Mainframe's and the gateway's alike,
     * on every face.
     */
    private static <P extends BigBlockPartBlockEntity> void offerThroughParts(final RegisterCapabilitiesEvent event,
                                                                             final BlockEntityType<P> parts) {
        ThermalBudgets.BUDGET.onBlockEntity(event, parts, (part, side) -> ComputerThermalBudget.of(cabinetOf(part)));
        event.registerBlockEntity(EnergyPorts.PORT, parts, (part, side) -> {
            final AbstractComputerBlockEntity cabinet = cabinetOf(part);
            return cabinet == null ? null : cabinet.energyPort();
        });
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, parts, (part, side) -> {
            final AbstractComputerBlockEntity cabinet = cabinetOf(part);
            return cabinet == null ? null : cabinet.feEnergy();
        });
    }

    /*
     * The computer a block of it belongs to, a cabinet's or a wide mining rig's, or none while it is bound to no
     * computer that is loaded.
     */
    @Nullable
    private static AbstractComputerBlockEntity cabinetOf(final BigBlockPartBlockEntity part) {
        final BlockPos origin = part.originPos();
        if (origin == null || part.getLevel() == null) {
            return null;
        }
        return Loaded.blockEntity(part.getLevel(), origin) instanceof AbstractComputerBlockEntity computer
                ? computer : null;
    }
}
