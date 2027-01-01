/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import static dev.jstech.tests.testkit.computers.ChainMachineSite.formed;
import static dev.jstech.tests.testkit.computers.ChainMachineSite.machine;
import static dev.jstech.tests.testkit.computers.ChainMachineSite.machineAt;
import static dev.jstech.tests.testkit.computers.ChainMachineSite.portSide;

import dev.jstech.computers.chain.machine.ChainMachineBlockEntity;
import dev.jstech.computers.chain.machine.PortMark;
import dev.jstech.core.jstechseries.Element;
import dev.jstech.core.jstechseries.Elements;
import dev.jstech.core.jstechseries.SeriesChemicals;
import dev.jstech.core.machine.MachineStructure;
import dev.jstech.core.material.Material;
import dev.jstech.core.material.MaterialLiquids;
import dev.jstech.core.material.MatterState;
import dev.jstech.core.matter.IMatterHandler;
import dev.jstech.core.matter.MatterCapabilities;
import dev.jstech.core.matter.MatterStack;
import dev.jstech.core.matter.MatterTank;
import dev.jstech.core.multiblock.PortKind;
import dev.jstech.tests.JsTests;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * One port per product (computers/docs/design/survival.md): a machine's repeated ports are each bound to the product
 * their tag names, so a pipe on one carries that alone. The Siemens Reactor's HCL inlet takes hydrogen chloride and
 * no hydrogen, its H2 inlet hydrogen and no hydrogen chloride; the Air Separation Unit's five outlets give
 * krypton, helium, argon, nitrogen and oxygen, one each. The Chemical Reactor's are its tanks', by their letters.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ChainPortProductsGameTests {

    private static final String ARENA = "empty";
    /* What a test pours in, in millibuckets. */
    private static final long POUR = 100;

    private ChainPortProductsGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void siemens_eachGasInletTakesItsOwnGasAlone(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("siemens_reactor"));
        final Material hydrogen = Elements.of(Element.HYDROGEN);
        final Material chloride = SeriesChemicals.HYDROGEN_CHLORIDE;
        helper.startSequence()
                .thenIdle(20)
                .thenExecute(() -> {
                    final ChainMachineBlockEntity reactor = machineAt(helper, terminal);
                    final List<BlockPos> inlets = ports(reactor, PortKind.GAS_INPUT);
                    helper.assertTrue(inlets.size() == 2, "the reactor has two gas inlets: " + inlets.size());
                    for (final BlockPos inlet : inlets) {
                        final Set<ResourceLocation> own = reactor.portProducts(inlet);
                        helper.assertTrue(own.size() == 1, "each inlet is bound to one gas: " + own);
                        final Material taken = own.contains(chloride.id()) ? chloride : hydrogen;
                        final Material refused = taken == chloride ? hydrogen : chloride;
                        final IMatterHandler gas = helper.getLevel().getCapability(MatterCapabilities.GAS, inlet,
                                portSide(helper, inlet, MatterCapabilities.GAS));
                        helper.assertTrue(gas != null, "the inlet opens onto the reactor's gas");
                        helper.assertTrue(gas.insert(new MatterStack(refused, POUR), true) == 0, "the "
                                + taken.id().getPath() + " inlet takes no " + refused.id().getPath());
                        helper.assertTrue(gas.insert(new MatterStack(taken, POUR), true) > 0, "the "
                                + taken.id().getPath() + " inlet takes its own");
                    }
                    final Set<ResourceLocation> bound = new HashSet<>();
                    inlets.forEach(inlet -> bound.addAll(reactor.portProducts(inlet)));
                    helper.assertTrue(bound.equals(Set.of(hydrogen.id(), chloride.id())),
                            "one inlet each for hydrogen chloride and hydrogen: " + bound);
                })
                .thenSucceed();
    }

    /**
     * Each of the reactor's gas inlets wears its gas's pipe marking on its faces out of the machine, as plants mark
     * their pipes, flowing in; no face inside the machine wears one.
     */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void siemens_eachGasInletWearsItsGasMarking(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("siemens_reactor"));
        helper.startSequence()
                .thenIdle(20)
                .thenExecute(() -> {
                    final ChainMachineBlockEntity reactor = machineAt(helper, terminal);
                    final List<BlockPos> inlets = ports(reactor, PortKind.GAS_INPUT);
                    final Set<ResourceLocation> marked = new HashSet<>();
                    for (final PortMark mark : reactor.marks()) {
                        final BlockPos at = BlockPos.of(mark.pos());
                        helper.assertTrue(inlets.contains(at) && mark.in(), "a marking on a gas inlet, in: " + mark);
                        helper.assertTrue(reactor.portProducts(at).equals(Set.of(mark.product())),
                                "naming the gas its inlet takes: " + mark);
                        helper.assertFalse(reactor.structure().structure().orElseThrow().parts()
                                .contains(at.relative(mark.face()).asLong()), "on a face out of the machine: " + mark);
                        marked.add(mark.product());
                    }
                    helper.assertTrue(marked.equals(Set.of(Elements.of(Element.HYDROGEN).id(),
                            SeriesChemicals.HYDROGEN_CHLORIDE.id())), "both gases are marked: " + reactor.marks());
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void airSeparation_eachGasOutletGivesItsOwnGas(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("air_separation_unit"));
        helper.startSequence()
                .thenIdle(20)
                .thenExecute(() -> {
                    final ChainMachineBlockEntity unit = machineAt(helper, terminal);
                    final List<BlockPos> outlets = ports(unit, PortKind.GAS_OUTPUT);
                    final List<Set<ResourceLocation>> bound = new ArrayList<>();
                    outlets.forEach(outlet -> bound.add(unit.portProducts(outlet)));
                    final Set<ResourceLocation> gases = new HashSet<>();
                    bound.forEach(gases::addAll);
                    final Set<ResourceLocation> all = Set.of(Elements.of(Element.KRYPTON).id(),
                            Elements.of(Element.HELIUM).id(), Elements.of(Element.ARGON).id(),
                            Elements.of(Element.NITROGEN).id(), Elements.of(Element.OXYGEN).id());
                    helper.assertTrue(outlets.size() == all.size() && bound.stream().allMatch(own -> own.size() == 1)
                            && gases.equals(all), "five outlets, one gas each: " + bound);
                    helper.assertTrue(unit.marks().stream().map(PortMark::product).collect(Collectors.toSet())
                            .equals(all), "and each gas's pipe is marked as its own: " + unit.marks());
                })
                .thenSucceed();
    }

    /*
     * Each of the Chemical Reactor's inlets fills the tank of its own letter, whichever is filled first, so its window
     * shows by each letter what that inlet brings; and what one tank holds already never takes the other up too.
     */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void chemicalReactor_eachInletFillsTheTankOfItsLetter(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("chemical_reactor"));
        final Fluid first = MaterialLiquids.fluid(SeriesChemicals.TITANIUM_TETRACHLORIDE).get();
        final Fluid second = Fluids.WATER;
        helper.startSequence()
                .thenIdle(20)
                .thenExecute(() -> {
                    final ChainMachineBlockEntity reactor = machineAt(helper, terminal);
                    // The letters go as the shape is read, by layer, row and column: to the east, facing north.
                    final List<BlockPos> liquids = ports(reactor, PortKind.FLUID_INPUT).stream()
                            .sorted(Comparator.comparingInt(BlockPos::getX)).toList();
                    final List<BlockPos> gases = ports(reactor, PortKind.GAS_INPUT).stream()
                            .sorted(Comparator.comparingInt(BlockPos::getX)).toList();
                    helper.assertTrue(liquids.size() == 2 && gases.size() == 2, "two inlets of each: " + liquids
                            + gases);
                    final IFluidHandler a = liquid(helper, liquids.getFirst());
                    final IFluidHandler b = liquid(helper, liquids.getLast());
                    helper.assertValueEqual(b.fill(new FluidStack(second, (int) POUR), FluidAction.EXECUTE),
                            (int) POUR, "mB by inlet B");
                    helper.assertTrue(reactor.inputTank(0).getFluid().isEmpty()
                            && reactor.inputTank(1).getFluid().is(second), "what B brings is in tank B");
                    a.fill(new FluidStack(first, (int) POUR), FluidAction.EXECUTE);
                    helper.assertTrue(reactor.inputTank(0).getFluid().is(first), "and what A brings in tank A");
                    helper.assertValueEqual(a.fill(new FluidStack(second, (int) POUR), FluidAction.EXECUTE),
                            (int) POUR, "mB of B's liquid by inlet A");
                    helper.assertValueEqual(reactor.inputTank(1).getFluidAmount(), 2 * (int) POUR,
                            "mB in tank B, which holds it already");
                    final Material hydrogen = Elements.of(Element.HYDROGEN);
                    helper.getLevel().getCapability(MatterCapabilities.GAS, gases.getLast(), portSide(helper,
                            gases.getLast(), MatterCapabilities.GAS)).insert(new MatterStack(hydrogen, POUR), false);
                    final List<MatterTank> tanks = reactor.matter().inputs(MatterState.GAS);
                    helper.assertTrue(tanks.getFirst().held().isEmpty() && tanks.getLast().held().filter(held ->
                            held.material() == hydrogen).isPresent(), "a gas by inlet B is in tank B");
                })
                .thenSucceed();
    }

    /*
     * A port bound to its products shows those alone: the Electrolytic Cell's hydrogen outlet never shows the chlorine
     * in its other tank, so an Import Bus on it takes the hydrogen and is not held on a gas that outlet cannot give.
     */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void electrolyticCell_eachGasOutletShowsItsOwnGasAlone(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("electrolytic_cell"));
        helper.startSequence()
                .thenIdle(20)
                .thenExecute(() -> {
                    final ChainMachineBlockEntity cell = machineAt(helper, terminal);
                    final List<MatterTank> tanks = cell.matter().outputs(MatterState.GAS);
                    helper.assertTrue(tanks.size() == 2, "the cell has two gas tanks: " + tanks.size());
                    tanks.get(0).set(new MatterStack(Elements.of(Element.CHLORINE), POUR));
                    tanks.get(1).set(new MatterStack(Elements.of(Element.HYDROGEN), POUR));
                    for (final BlockPos outlet : ports(cell, PortKind.GAS_OUTPUT)) {
                        final Set<ResourceLocation> own = cell.portProducts(outlet);
                        final IMatterHandler gas = helper.getLevel().getCapability(MatterCapabilities.GAS, outlet,
                                portSide(helper, outlet, MatterCapabilities.GAS));
                        helper.assertTrue(gas != null, "the outlet opens onto the cell's gas");
                        for (int tank = 0; tank < gas.tanks(); tank++) {
                            gas.stack(tank).ifPresent(held -> helper.assertTrue(own.contains(held.material().id()),
                                    "the outlet of " + own + " shows no " + held.material().id().getPath()));
                        }
                    }
                })
                .thenSucceed();
    }

    /*
     * The Electrolytic Cell's anode gas leaves by the outlet of its kind: three gas outlets, one each for the hydrogen,
     * the chlorine and the oxygen, so the oxygen of a cell given water and no salt never shows at the chlorine's.
     */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void electrolyticCell_chlorineAndOxygenLeaveByOutletsOfTheirOwn(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("electrolytic_cell"));
        final ResourceLocation oxygen = Elements.of(Element.OXYGEN).id();
        helper.startSequence()
                .thenIdle(20)
                .thenExecute(() -> {
                    final ChainMachineBlockEntity cell = machineAt(helper, terminal);
                    final List<BlockPos> outlets = ports(cell, PortKind.GAS_OUTPUT);
                    final Set<Set<ResourceLocation>> bound = new HashSet<>();
                    outlets.forEach(outlet -> bound.add(cell.portProducts(outlet)));
                    helper.assertTrue(outlets.size() == 3 && bound.equals(Set.of(
                                    Set.of(Elements.of(Element.HYDROGEN).id()),
                                    Set.of(Elements.of(Element.CHLORINE).id()), Set.of(oxygen))),
                            "three gas outlets, one gas each: " + bound);
                    cell.matter().outputs(MatterState.GAS).getFirst()
                            .set(new MatterStack(Elements.of(Element.OXYGEN), POUR));
                    for (final BlockPos outlet : outlets) {
                        final boolean its = cell.portProducts(outlet).contains(oxygen);
                        helper.assertTrue(shown(helper, List.of(outlet)).contains(oxygen) == its,
                                "the oxygen shows at its own outlet alone; at " + cell.portProducts(outlet));
                    }
                })
                .thenSucceed();
    }

    /*
     * A port bound to no product shows the tanks it can move alone: the Chemical Reactor's gas outlet shows what its
     * output holds and not the gas waiting in its input, which it cannot give, and its gas inlet the other way round.
     */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void chemicalReactor_eachGasPortShowsItsOwnSideAlone(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("chemical_reactor"));
        final Material waiting = Elements.of(Element.HYDROGEN);
        final Material made = SeriesChemicals.HYDROGEN_CHLORIDE;
        helper.startSequence()
                .thenIdle(20)
                .thenExecute(() -> {
                    final ChainMachineBlockEntity reactor = machineAt(helper, terminal);
                    reactor.matter().inputs(MatterState.GAS).getFirst().set(new MatterStack(waiting, POUR));
                    reactor.matter().outputs(MatterState.GAS).getFirst().set(new MatterStack(made, POUR));
                    helper.assertTrue(shown(helper, ports(reactor, PortKind.GAS_OUTPUT)).equals(Set.of(made.id())),
                            "the outlet shows the gas it gives alone");
                    helper.assertTrue(shown(helper, ports(reactor, PortKind.GAS_INPUT)).equals(Set.of(waiting.id())),
                            "and the inlet the gas waiting in the input alone");
                })
                .thenSucceed();
    }

    /* The same for a liquid: the Display Line's mercury inlet never shows the liquid crystal the other one took. */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void displayLine_eachLiquidInletShowsItsOwnLiquidAlone(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("display_line"));
        final ResourceLocation crystal = ResourceLocation.fromNamespaceAndPath("jscore", "liquid_crystal");
        helper.startSequence()
                .thenIdle(20)
                .thenExecute(() -> {
                    final ChainMachineBlockEntity line = machineAt(helper, terminal);
                    final List<BlockPos> inlets = ports(line, PortKind.FLUID_INPUT);
                    helper.assertTrue(inlets.size() == 2, "the line has two liquid inlets: " + inlets.size());
                    for (final BlockPos inlet : inlets) {
                        if (line.portProducts(inlet).contains(crystal)) {
                            final IFluidHandler liquid = helper.getLevel().getCapability(
                                    Capabilities.FluidHandler.BLOCK, inlet,
                                    portSide(helper, inlet, Capabilities.FluidHandler.BLOCK));
                            helper.assertTrue(liquid != null && liquid.fill(new FluidStack(
                                    BuiltInRegistries.FLUID.get(crystal), (int) POUR), FluidAction.EXECUTE) > 0,
                                    "the liquid crystal inlet takes liquid crystal");
                        }
                    }
                    for (final BlockPos inlet : inlets) {
                        final Set<ResourceLocation> own = line.portProducts(inlet);
                        final IFluidHandler liquid = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK,
                                inlet, portSide(helper, inlet, Capabilities.FluidHandler.BLOCK));
                        helper.assertTrue(liquid != null, "the inlet opens onto the line's liquids");
                        for (int tank = 0; tank < liquid.getTanks(); tank++) {
                            final FluidStack held = liquid.getFluidInTank(tank);
                            helper.assertTrue(held.isEmpty()
                                    || own.contains(BuiltInRegistries.FLUID.getKey(held.getFluid())),
                                    "the inlet of " + own + " shows no " + BuiltInRegistries.FLUID.getKey(
                                            held.getFluid()).getPath());
                        }
                    }
                })
                .thenSucceed();
    }

    /* The liquid port at {@code port}, as a pipe on it meets it. */
    private static IFluidHandler liquid(final GameTestHelper helper, final BlockPos port) {
        final IFluidHandler found = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, port,
                portSide(helper, port, Capabilities.FluidHandler.BLOCK));
        helper.assertTrue(found != null, "the port at " + port + " opens onto the machine's liquids");
        return found;
    }

    /* The gases the gas capability of each of {@code ports} shows, from any face. */
    private static Set<ResourceLocation> shown(final GameTestHelper helper, final List<BlockPos> ports) {
        final Set<ResourceLocation> out = new HashSet<>();
        for (final BlockPos port : ports) {
            final IMatterHandler gas = helper.getLevel().getCapability(MatterCapabilities.GAS, port,
                    portSide(helper, port, MatterCapabilities.GAS));
            helper.assertTrue(gas != null, "the port at " + port + " opens onto the machine's gas");
            for (int tank = 0; tank < gas.tanks(); tank++) {
                gas.stack(tank).ifPresent(held -> out.add(held.material().id()));
            }
        }
        return out;
    }

    /* Where {@code machine}'s ports of {@code kind} stand, in the world. */
    private static List<BlockPos> ports(final ChainMachineBlockEntity machine, final PortKind kind) {
        final MachineStructure structure = machine.structure();
        final List<BlockPos> out = new ArrayList<>();
        if (structure != null) {
            structure.ports().stream().filter(port -> port.kind() == kind).forEach(port -> out.add(port.pos()));
        }
        return out;
    }
}
