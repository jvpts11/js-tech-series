/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import static dev.jstech.tests.testkit.computers.ChainMachineSite.formed;
import static dev.jstech.tests.testkit.computers.ChainMachineSite.holds;
import static dev.jstech.tests.testkit.computers.ChainMachineSite.machine;
import static dev.jstech.tests.testkit.computers.ChainMachineSite.machineAt;
import static dev.jstech.tests.testkit.computers.ChainMachineSite.portSide;

import dev.jstech.computers.chain.ChainChips;
import dev.jstech.computers.chain.ChainParts;
import dev.jstech.computers.chain.ChipWafers;
import dev.jstech.computers.chain.ExaParts;
import dev.jstech.computers.chain.machine.ChainMachineBlockEntity;
import dev.jstech.core.jstechseries.Element;
import dev.jstech.core.jstechseries.Elements;
import dev.jstech.core.jstechseries.SeriesChemicals;
import dev.jstech.core.jstechseries.SeriesCompounds;
import dev.jstech.core.jstechseries.SeriesMinerals;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.machine.MachineStructure;
import dev.jstech.core.material.Form;
import dev.jstech.core.material.Forms;
import dev.jstech.core.material.Material;
import dev.jstech.core.material.MaterialLiquids;
import dev.jstech.core.material.MaterialUses;
import dev.jstech.core.material.MatterState;
import dev.jstech.core.matter.MatterStack;
import dev.jstech.core.matter.MatterTank;
import dev.jstech.core.multiblock.PortKind;
import dev.jstech.tests.JsTests;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What the Exa's chain makes that no earlier one does (computers/docs/design/survival.md): titanium, won from ilmenite
 * by the Kroll process in the Chemical Reactor, its two liquids each by an outlet of its own; dies joined in the
 * Hybrid Bonder; hollow-core fibre drawn down the Fibre Draw Tower under helium; and the junctions of a qubit's
 * wafer, evaporated in the Deposition Chamber in a breath of oxygen.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ExaChainGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 20;
    private static final int BUCKET = 1_000;

    private ExaChainGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void reactor_givesTitaniumsTwoLiquidsByAnOutletEach(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("chemical_reactor"));
        final Fluid tetrachloride = liquid(SeriesChemicals.TITANIUM_TETRACHLORIDE);
        final Fluid ferric = liquid(SeriesChemicals.FERRIC_CHLORIDE);
        helper.runAfterDelay(SETTLE, () -> {
            final ChainMachineBlockEntity reactor = machineAt(helper, terminal);
            lay(reactor, 0, use(SeriesMinerals.ILMENITE, Forms.CRUSHED), 2);
            lay(reactor, 1, use(SeriesCompounds.COKE, Forms.LUMP), 1);
            gas(reactor, 0, Elements.of(Element.CHLORINE), 2 * BUCKET);
        });
        // The recipe's first liquid leaves by outlet A and its second by B, and neither outlet gives the other's.
        helper.startSequence().thenWaitUntil(() -> {
            final ChainMachineBlockEntity reactor = machineAt(helper, terminal);
            helper.assertValueEqual(made(reactor, tetrachloride), BUCKET, "mB of titanium tetrachloride");
            helper.assertValueEqual(made(reactor, ferric), BUCKET / 2, "mB of its iron as ferric chloride");
        }).thenExecute(() -> {
            final List<IFluidHandler> outlets = liquidOutlets(helper, terminal);
            helper.assertValueEqual(outlets.size(), 2, "liquid outlets");
            final IFluidHandler a = outlets.getFirst();
            final IFluidHandler b = outlets.getLast();
            helper.assertTrue(a.drain(new FluidStack(ferric, BUCKET), IFluidHandler.FluidAction.SIMULATE).isEmpty()
                            && b.drain(new FluidStack(tetrachloride, BUCKET), IFluidHandler.FluidAction.SIMULATE)
                            .isEmpty(), "neither outlet gives the other's liquid");
            helper.assertValueEqual(b.drain(BUCKET, IFluidHandler.FluidAction.EXECUTE).getAmount(), BUCKET / 2,
                    "mB of ferric chloride out of outlet B");
            helper.assertValueEqual(made(machineAt(helper, terminal), tetrachloride), BUCKET,
                    "mB of titanium tetrachloride left in the reactor");
            helper.assertValueEqual(a.drain(BUCKET, IFluidHandler.FluidAction.EXECUTE).getAmount(), BUCKET,
                    "mB of it out of outlet A");
        }).thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void reactor_leavesTheTitaniumAsASpongeUnderArgon(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("chemical_reactor"));
        helper.runAfterDelay(SETTLE, () -> {
            final ChainMachineBlockEntity reactor = machineAt(helper, terminal);
            lay(reactor, 0, use(Elements.of(Element.MAGNESIUM), Forms.INGOT), 2);
            reactor.inputTank(0).fill(new FluidStack(liquid(SeriesChemicals.TITANIUM_TETRACHLORIDE), BUCKET),
                    IFluidHandler.FluidAction.EXECUTE);
            gas(reactor, 0, Elements.of(Element.ARGON), BUCKET);
        });
        helper.succeedWhen(() -> helper.assertTrue(holds(machineAt(helper, terminal), use(Elements.of(
                Element.TITANIUM), Forms.SPONGE), 1), "a titanium sponge"));
    }

    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void bonder_joinsTwelveMemoryDiesIntoAStack(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("hybrid_bonder"));
        final int exa = ChainParts.ERAS.indexOf(HardwareEra.EXA);
        helper.runAfterDelay(SETTLE, () -> {
            final ChainMachineBlockEntity bonder = machineAt(helper, terminal);
            lay(bonder, 0, ChainParts.MEMORY_CHIPS.get(exa).get(), 12);
            lay(bonder, 1, ChainParts.CONTROLLER_CHIPS.get(exa).get(), 1);
            lay(bonder, 2, use(Elements.of(Element.COPPER), Forms.FOIL), 2);
        });
        helper.succeedWhen(() -> helper.assertTrue(holds(machineAt(helper, terminal), ExaParts.HBM4_STACK.get(), 1),
                "an HBM4 stack"));
    }

    /* The last step takes helium: with the preform and its epoxy alone the tower draws nothing. */
    @GameTest(template = ARENA, timeoutTicks = 1_200)
    public static void tower_drawsHollowCoreFibreOnlyUnderHelium(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("fibre_draw_tower"));
        helper.startSequence().thenIdle(SETTLE).thenExecute(() -> {
            final ChainMachineBlockEntity tower = machineAt(helper, terminal);
            lay(tower, 0, ExaParts.HOLLOW_CORE_PREFORM.get(), 1);
            lay(tower, 1, use(SeriesCompounds.EPOXY_RESIN, Forms.PLATE), 1);
        }).thenIdle(100).thenExecute(() -> {
            final ChainMachineBlockEntity tower = machineAt(helper, terminal);
            helper.assertTrue(tower.getInventory().getStackInSlot(0).getCount() == 1 && !holds(tower,
                    ExaParts.HOLLOW_CORE_FIBRE.get(), 1), "nothing drawn with no helium");
            gas(tower, 0, Elements.of(Element.HELIUM), BUCKET);
        }).thenWaitUntil(() -> helper.assertTrue(holds(machineAt(helper, terminal), ExaParts.HOLLOW_CORE_FIBRE.get(),
                32), "32 hollow-core fibres under helium")).thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void chamber_evaporatesAQubitsJunctionsStraightFromItsExposure(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("deposition_chamber"));
        final ChipWafers.Wafers qubit = ChipWafers.all().stream().filter(ChipWafers.Wafers::evaporated).findFirst()
                .orElseThrow();
        helper.runAfterDelay(SETTLE, () -> {
            final ChainMachineBlockEntity chamber = machineAt(helper, terminal);
            lay(chamber, 0, qubit.at(ChipWafers.Step.EXPOSED).get(), 1);
            lay(chamber, 1, use(Elements.of(Element.ALUMINIUM), Forms.NUGGET), 2);
            gas(chamber, 0, Elements.of(Element.OXYGEN), BUCKET);
        });
        helper.succeedWhen(() -> helper.assertTrue(holds(machineAt(helper, terminal), qubit.at(
                ChipWafers.Step.FINISHED).get(), 1), "the qubits' wafer finished"));
        helper.assertTrue(ChainChips.all().stream().anyMatch(die -> die.mask().get() == qubit.mask().get()),
                "exposed through the qubit's own mask");
    }

    private static Item use(final Material material, final Form form) {
        return MaterialUses.item(material, form).get();
    }

    private static Fluid liquid(final Material material) {
        return MaterialLiquids.fluid(material).get();
    }

    private static void lay(final ChainMachineBlockEntity machine, final int slot, final Item item, final int count) {
        machine.getInventory().insertItem(slot, new ItemStack(item, count), false);
    }

    private static void gas(final ChainMachineBlockEntity machine, final int tank, final Material gas,
                            final int amount) {
        final List<MatterTank> tanks = machine.matter().inputs(MatterState.GAS);
        tanks.get(tank).set(new MatterStack(gas, amount));
    }

    /* How much of {@code wanted} the machine's output tanks hold. */
    private static int made(final ChainMachineBlockEntity machine, final Fluid wanted) {
        int held = 0;
        for (int tank = 0; tank < machine.layout().outputTanks(); tank++) {
            final FluidStack stack = machine.outputTank(tank).getFluid();
            held += stack.is(wanted) ? stack.getAmount() : 0;
        }
        return held;
    }

    /* The liquid outlets of the machine at {@code terminal}, the lowest first, each as a pipe on it meets it. */
    private static List<IFluidHandler> liquidOutlets(final GameTestHelper helper, final BlockPos terminal) {
        final MachineStructure structure = machineAt(helper, terminal).structure();
        helper.assertTrue(structure != null, "the machine has a structure");
        return structure.ports().stream().filter(port -> port.kind() == PortKind.FLUID_OUTPUT)
                .map(MachineStructure.PortAt::pos).sorted(Comparator.comparingInt(BlockPos::getY)).map(at -> {
                    final IFluidHandler outlet = helper.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, at,
                            portSide(helper, at, Capabilities.FluidHandler.BLOCK));
                    helper.assertTrue(outlet != null, "the liquid outlet at " + at + " opens onto the reactor");
                    return outlet;
                }).toList();
    }
}
