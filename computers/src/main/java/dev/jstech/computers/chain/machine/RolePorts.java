/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.chain.machine;

import dev.jstech.core.blockentity.FieldFluidTank;
import dev.jstech.core.inventory.FaceFluidHandler;
import dev.jstech.core.inventory.FaceMode;
import dev.jstech.core.inventory.ItemFilter;
import dev.jstech.core.machine.ProcessingMachineBlockEntity.Processing;
import dev.jstech.core.machine.ProcessingMachineBlockEntity.Take;
import dev.jstech.core.material.Material;
import dev.jstech.core.material.MatterState;
import dev.jstech.core.matter.IMatterHandler;
import dev.jstech.core.matter.MatterStack;
import dev.jstech.core.matter.MatterTank;
import dev.jstech.core.multiblock.MultiblockPattern;
import dev.jstech.core.multiblock.PortKind;
import dev.jstech.core.multiblock.PortProducts;
import dev.jstech.core.multiblock.ShapeMatch;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * A chain machine's ports bound by role ({@link ChainMachines#roles}), A the first of its kind as its shape is read and
 * B the second (computers/docs/design/survival.md): each is the way into or out of the tank of its own letter, as its
 * face shows it. What an inlet brings goes in its own tank, and while the machine works that tank takes only what the
 * work takes from it, so a line never leaves another thing in a tank drained for a moment. An outlet gives what its own
 * tank holds, the work's first liquid out of A and its second out of B.
 *
 * <p>What another of the input tanks holds already goes there and not in the inlet's own: in a second one it would
 * leave the work's other input no room, and a machine whose tanks were filled before its inlets had letters goes on.
 */
final class RolePorts {

    private final ChainMachineBlockEntity machine;
    /* Each of them by where it stands, and its role, 0 for A. */
    private Map<Long, Integer> places = Map.of();
    /* What the work under way takes from each of the input tanks it takes from, by the tank's place. */
    private Map<Integer, ResourceLocation> liquids = Map.of();
    private Map<Integer, ResourceLocation> gases = Map.of();

    RolePorts(final ChainMachineBlockEntity machine) {
        this.machine = machine;
    }

    /** Works out where they stand in {@code formed}, {@code pattern} as it stands in the world. */
    void bind(final MultiblockPattern pattern, final ShapeMatch.Formed formed) {
        final Map<Long, Integer> found = new HashMap<>();
        for (final char letter : ChainMachines.roles(machine.machine())) {
            final List<Long> ports = PortProducts.inReadingOrder(pattern, formed, letter);
            for (int k = 0; k < ports.size(); k++) {
                found.put(ports.get(k), k);
            }
        }
        places = Map.copyOf(found);
    }

    /** It stands in no structure: none of its ports is anywhere. */
    void unbind() {
        places = Map.of();
    }

    /** The role of the port at {@code part}, 0 for A; none for one bound by no role. */
    OptionalInt at(final long part) {
        final Integer role = places.get(part);
        return role == null ? OptionalInt.empty() : OptionalInt.of(role);
    }

    /** Keeps what {@code work} takes from each tank, for the inlets to bring while it goes on. */
    void takes(final Processing work) {
        if (ChainMachines.roles(machine.machine()).isEmpty()) {
            return;
        }
        final Map<Integer, ResourceLocation> ofLiquid = new HashMap<>();
        for (final Take take : work.fluidTakes()) {
            final FluidStack held = machine.inputTank(take.index()).getFluid();
            if (!held.isEmpty()) {
                ofLiquid.put(take.index(), BuiltInRegistries.FLUID.getKey(held.getFluid()));
            }
        }
        final List<MatterTank> tanks = gasTanks();
        final Map<Integer, ResourceLocation> ofGas = new HashMap<>();
        for (final Take take : work.matterTakes()) {
            if (take.index() < tanks.size()) {
                tanks.get(take.index()).held().ifPresent(held -> ofGas.put(take.index(), held.material().id()));
            }
        }
        liquids = Map.copyOf(ofLiquid);
        gases = Map.copyOf(ofGas);
    }

    /** What the inlet of {@code kind} and {@code role} lets in now: what the work takes by it, anything at rest. */
    Set<ResourceLocation> products(final PortKind kind, final int role) {
        final ResourceLocation taken = !kind.input() || !machine.running() ? null
                : (kind == PortKind.FLUID_INPUT ? liquids : gases).get(role);
        return taken == null ? Set.of() : Set.of(taken);
    }

    /** The liquid port of {@code kind} and {@code role}, as a pipe on it meets it. */
    IFluidHandler liquid(final PortKind kind, final int role) {
        return kind.input() ? new LiquidInlet(role)
                : new FaceFluidHandler(machine.outputTank(role), FaceMode.OUT, ItemFilter.EVERYTHING);
    }

    /** The gas inlet of {@code role}, as a pipe on it meets it. */
    IMatterHandler gasInlet(final int role) {
        return new GasInlet(role);
    }

    private List<MatterTank> gasTanks() {
        return machine.matter().inputs(MatterState.GAS);
    }

    /* Whether the inlet of {@code role} may bring {@code id} to its own tank now. */
    private boolean brings(final PortKind kind, final int role, final ResourceLocation id) {
        final Set<ResourceLocation> now = products(kind, role);
        return now.isEmpty() || now.contains(id);
    }

    /* A liquid inlet: its own tank, filled and never drained. */
    private final class LiquidInlet implements IFluidHandler {

        private final int role;

        private LiquidInlet(final int role) {
            this.role = role;
        }

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(final int tank) {
            return machine.inputTank(role).getFluid();
        }

        @Override
        public int getTankCapacity(final int tank) {
            return machine.inputTank(role).getCapacity();
        }

        @Override
        public boolean isFluidValid(final int tank, final FluidStack stack) {
            return goesTo(stack).isPresent();
        }

        @Override
        public int fill(final FluidStack resource, final FluidAction action) {
            return goesTo(resource).map(tank -> tank.fill(resource, action)).orElse(0);
        }

        @Override
        public FluidStack drain(final FluidStack resource, final FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(final int maxDrain, final FluidAction action) {
            return FluidStack.EMPTY;
        }

        private Optional<FieldFluidTank> goesTo(final FluidStack stack) {
            if (stack.isEmpty() || !machine.takesLiquid(BuiltInRegistries.FLUID.getKey(stack.getFluid()))) {
                return Optional.empty();
            }
            for (int k = 0; k < machine.layout().inputTanks(); k++) {
                if (FluidStack.isSameFluidSameComponents(machine.inputTank(k).getFluid(), stack)) {
                    return Optional.of(machine.inputTank(k));
                }
            }
            return brings(PortKind.FLUID_INPUT, role, BuiltInRegistries.FLUID.getKey(stack.getFluid()))
                    ? Optional.of(machine.inputTank(role)) : Optional.empty();
        }
    }

    /* A gas inlet: its own tank, filled and never emptied. */
    private final class GasInlet implements IMatterHandler {

        private final int role;

        private GasInlet(final int role) {
            this.role = role;
        }

        @Override
        public MatterState state() {
            return MatterState.GAS;
        }

        @Override
        public int tanks() {
            return 1;
        }

        @Override
        public Optional<MatterStack> stack(final int tank) {
            return own().held();
        }

        @Override
        public long capacity(final int tank) {
            return own().capacity();
        }

        @Override
        public double pressureNow(final int tank) {
            return own().pressureNow();
        }

        @Override
        public long insert(final MatterStack stack, final boolean simulate) {
            final ResourceLocation id = stack.material().id();
            if (!machine.takesGas(id)) {
                return 0;
            }
            for (final MatterTank tank : gasTanks()) {
                if (tank.held().filter(held -> held.material().equals(stack.material())).isPresent()) {
                    return tank.insert(stack, simulate);
                }
            }
            return brings(PortKind.GAS_INPUT, role, id) ? own().insert(stack, simulate) : 0;
        }

        @Override
        public long extract(final Material material, final long amount, final boolean simulate) {
            return 0;
        }

        @Override
        public Optional<MatterStack> extractAny(final long amount, final boolean simulate) {
            return Optional.empty();
        }

        @Override
        public boolean givesOut(final int tank) {
            return false;
        }

        private MatterTank own() {
            return gasTanks().get(role);
        }
    }
}
