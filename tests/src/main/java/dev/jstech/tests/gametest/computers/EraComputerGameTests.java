/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.blockentity.PartRefusals;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.tests.JsTests;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Verifies era-based hardware enforcement for the Vintage and Legacy Personal Computers:
 * a mismatched CPU socket prevents boot, a matching socket allows it, breaking either
 * block drops the era-correct BlockItem back into the world, and a sound card takes only a slot of
 * its own era's board and bus.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class EraComputerGameTests {

    private EraComputerGameTests() {
    }

    private static final String ARENA = "empty";
    private static final int SETTLE = 4;

    @GameTest(template = ARENA)
    public static void vintagePc_validBuild_powersOn(final GameTestHelper helper) {
        final BlockPos pos = new BlockPos(2, 2, 2);
        helper.setBlock(pos, ComputingModule.VINTAGE_PERSONAL_COMPUTER.get());
        if (!(helper.getBlockEntity(pos) instanceof PersonalComputerBlockEntity be)) {
            helper.fail("no vintage personal computer at " + pos);
            return;
        }
        final var hw = be.getHardware();
        hw.setStackInSlot(PersonalComputerBlockEntity.MOTHERBOARD_SLOT,
                new ItemStack(HardwareItems.MOTHERBOARD_BABYAT_VINTAGE.get()));
        hw.setStackInSlot(PersonalComputerBlockEntity.CPU_SLOT,
                new ItemStack(HardwareItems.CPU_INTEGRA_486SX.get()));
        hw.setStackInSlot(PersonalComputerBlockEntity.RAM_SLOTS_START,
                new ItemStack(HardwareItems.RAM_SIMM_4.get()));
        hw.setStackInSlot(PersonalComputerBlockEntity.PSU_SLOT,
                new ItemStack(HardwareItems.PSU_300.get()));
        be.togglePower();

        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(
                        be.isRunning(),
                        "vintage PC with matching socket-3 CPU and SIMM RAM must power on"))
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void vintagePc_wrongEraCpu_doesNotPower(final GameTestHelper helper) {
        final BlockPos pos = new BlockPos(2, 2, 2);
        helper.setBlock(pos, ComputingModule.VINTAGE_PERSONAL_COMPUTER.get());
        if (!(helper.getBlockEntity(pos) instanceof PersonalComputerBlockEntity be)) {
            helper.fail("no vintage personal computer at " + pos);
            return;
        }
        // LGA-775 CPU installed into a Socket-3 board: socket mismatch prevents boot.
        final var hw = be.getHardware();
        hw.setStackInSlot(PersonalComputerBlockEntity.MOTHERBOARD_SLOT,
                new ItemStack(HardwareItems.MOTHERBOARD_BABYAT_VINTAGE.get()));
        hw.setStackInSlot(PersonalComputerBlockEntity.CPU_SLOT,
                new ItemStack(HardwareItems.CPU_INTEGRA_PENTIX_4_560.get()));
        hw.setStackInSlot(PersonalComputerBlockEntity.RAM_SLOTS_START,
                new ItemStack(HardwareItems.RAM_SIMM_4.get()));
        hw.setStackInSlot(PersonalComputerBlockEntity.PSU_SLOT,
                new ItemStack(HardwareItems.PSU_300.get()));
        be.togglePower();

        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> helper.assertFalse(
                        be.isRunning(),
                        "vintage PC with LGA-775 CPU in Socket-3 board must not power on"))
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void legacyPc_validBuild_powersOn(final GameTestHelper helper) {
        final BlockPos pos = new BlockPos(2, 2, 2);
        helper.setBlock(pos, ComputingModule.LEGACY_PERSONAL_COMPUTER.get());
        if (!(helper.getBlockEntity(pos) instanceof PersonalComputerBlockEntity be)) {
            helper.fail("no legacy personal computer at " + pos);
            return;
        }
        final var hw = be.getHardware();
        hw.setStackInSlot(PersonalComputerBlockEntity.MOTHERBOARD_SLOT,
                new ItemStack(HardwareItems.MOTHERBOARD_ATX_LEGACY_LGA775.get()));
        hw.setStackInSlot(PersonalComputerBlockEntity.CPU_SLOT,
                new ItemStack(HardwareItems.CPU_INTEGRA_PENTIX_4_560.get()));
        hw.setStackInSlot(PersonalComputerBlockEntity.RAM_SLOTS_START,
                new ItemStack(HardwareItems.RAM_DDR_1024.get()));
        hw.setStackInSlot(PersonalComputerBlockEntity.PSU_SLOT,
                new ItemStack(HardwareItems.PSU_500B.get()));
        be.togglePower();

        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(
                        be.isRunning(),
                        "legacy PC with matching LGA-775 CPU and DDR2 RAM must power on"))
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void legacyPc_wrongEraCpu_doesNotPower(final GameTestHelper helper) {
        final BlockPos pos = new BlockPos(2, 2, 2);
        helper.setBlock(pos, ComputingModule.LEGACY_PERSONAL_COMPUTER.get());
        if (!(helper.getBlockEntity(pos) instanceof PersonalComputerBlockEntity be)) {
            helper.fail("no legacy personal computer at " + pos);
            return;
        }
        // Socket-3 CPU installed into an LGA-775 board: socket mismatch prevents boot.
        final var hw = be.getHardware();
        hw.setStackInSlot(PersonalComputerBlockEntity.MOTHERBOARD_SLOT,
                new ItemStack(HardwareItems.MOTHERBOARD_ATX_LEGACY_LGA775.get()));
        hw.setStackInSlot(PersonalComputerBlockEntity.CPU_SLOT,
                new ItemStack(HardwareItems.CPU_INTEGRA_486SX.get()));
        hw.setStackInSlot(PersonalComputerBlockEntity.RAM_SLOTS_START,
                new ItemStack(HardwareItems.RAM_DDR_1024.get()));
        hw.setStackInSlot(PersonalComputerBlockEntity.PSU_SLOT,
                new ItemStack(HardwareItems.PSU_500B.get()));
        be.togglePower();

        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> helper.assertFalse(
                        be.isRunning(),
                        "legacy PC with Socket-3 CPU in LGA-775 board must not power on"))
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void vintagePc_break_dropsVintageItem(final GameTestHelper helper) {
        final BlockPos pos = new BlockPos(2, 2, 2);
        helper.setBlock(pos, ComputingModule.VINTAGE_PERSONAL_COMPUTER.get());
        helper.startSequence()
                /*
                 * The vanilla helper.destroyBlock passes dropBlock=false, so drop through the level
                 * directly (dropBlock=true) to exercise the block's loot table.
                 */
                .thenExecute(() -> helper.getLevel().destroyBlock(helper.absolutePos(pos), true))
                .thenExecuteAfter(SETTLE, () -> helper.assertItemEntityPresent(
                        ComputingModule.VINTAGE_PERSONAL_COMPUTER.item(), pos, 3.0))
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void legacyPc_break_dropsLegacyItem(final GameTestHelper helper) {
        final BlockPos pos = new BlockPos(2, 2, 2);
        helper.setBlock(pos, ComputingModule.LEGACY_PERSONAL_COMPUTER.get());
        helper.startSequence()
                /*
                 * The vanilla helper.destroyBlock passes dropBlock=false, so drop through the level
                 * directly (dropBlock=true) to exercise the block's loot table.
                 */
                .thenExecute(() -> helper.getLevel().destroyBlock(helper.absolutePos(pos), true))
                .thenExecuteAfter(SETTLE, () -> helper.assertItemEntityPresent(
                        ComputingModule.LEGACY_PERSONAL_COMPUTER.item(), pos, 3.0))
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void soundCard_takesOnlyASlotOfItsOwnEraAndBus(final GameTestHelper helper) {
        final PersonalComputerBlockEntity vintage = withBoard(helper, new BlockPos(1, 2, 1),
                ComputingModule.VINTAGE_PERSONAL_COMPUTER.get(), HardwareItems.MOTHERBOARD_BABYAT_VINTAGE.get());
        final PersonalComputerBlockEntity legacy = withBoard(helper, new BlockPos(3, 2, 1),
                ComputingModule.LEGACY_PERSONAL_COMPUTER.get(), HardwareItems.MOTHERBOARD_ATX_LEGACY_LGA775.get());
        final PersonalComputerBlockEntity standard = withBoard(helper, new BlockPos(5, 2, 1),
                ComputingModule.PERSONAL_COMPUTER.get(), HardwareItems.MOTHERBOARD_ATX_STANDARD_LGA1150.get());
        final ItemStack isa = new ItemStack(HardwareItems.SOUND_CARD_TONE_BLASTER.get());
        final ItemStack pci = new ItemStack(HardwareItems.SOUND_CARD_TONE_BLASTER_128.get());
        final ItemStack live = new ItemStack(HardwareItems.SOUND_CARD_TONE_BLASTER_LIVE.get());
        final ItemStack audigy = new ItemStack(HardwareItems.SOUND_CARD_TONE_BLASTER_AUDIGY.get());
        final ItemStack hiFi = new ItemStack(HardwareItems.SOUND_CARD_TONE_BLASTER_HI_FI.get());
        final int card = PersonalComputerBlockEntity.GPU_SLOTS_START;
        // The Legacy board's slots: its video slot, an x1 slot, then its PCI slots.
        final int legacyPci = card + 2;

        helper.assertTrue(vintage.isValidForSlot(card, isa), "the ISA card fits the Vintage ISA board");
        helper.assertFalse(vintage.isValidForSlot(card, pci), "the PCI card does not fit an ISA board");
        helper.assertFalse(vintage.isValidForSlot(card, live), "a Legacy card does not fit a Vintage board");
        helper.assertTrue(legacy.isValidForSlot(legacyPci, live), "the Live fits the Legacy board's PCI slot");
        helper.assertTrue(legacy.isValidForSlot(legacyPci, audigy), "so does the Audigy, PCI as the real one was");
        helper.assertFalse(legacy.isValidForSlot(card, audigy), "a PCI card does not fit the PCI Express video slot");
        helper.assertFalse(legacy.isValidForSlot(legacyPci, hiFi), "a Transition card does not fit a Legacy board");
        helper.assertFalse(standard.isValidForSlot(card, hiFi),
                "a Standard board has its sound built in and takes no card, though the bus would fit");
        helper.succeed();
    }

    /**
     * The Legacy's PCI Crafting Card seats in the Legacy's own boards, AGP and PCI-e alike, as the boards of its years
     * had PCI slots: held to PCI boards alone, it fitted no machine of its era. The ISA card keeps to ISA boards.
     */
    @GameTest(template = ARENA)
    public static void pciCraftingCard_seatsInTheLegacysBoards(final GameTestHelper helper) {
        final ItemStack pci = new ItemStack(ComputingModule.CRAFTING_CARD_PCI.get());
        final ItemStack isa = new ItemStack(ComputingModule.CRAFTING_CARD_ISA.get());
        final int card = CraftingComputerBlockEntity.PCIE_SLOTS_START;
        final CraftingComputerBlockEntity agp = craftingWithBoard(helper, new BlockPos(1, 2, 1),
                HardwareItems.MOTHERBOARD_ATX_LEGACY_478.get());
        final CraftingComputerBlockEntity pcie = craftingWithBoard(helper, new BlockPos(3, 2, 1),
                HardwareItems.MOTHERBOARD_ATX_LEGACY_LGA775.get());
        helper.assertTrue(agp.isValidForSlot(card, pci), "the PCI card fits the Legacy AGP board");
        helper.assertTrue(pcie.isValidForSlot(card, pci), "and the Legacy PCI-e board");
        helper.assertFalse(agp.isValidForSlot(card, isa), "while the ISA card stays out of a board with no ISA");
        helper.succeed();
    }

    /**
     * A part kept out of a slot is kept out by a rule the computer can name, so the screen tells the player which:
     * the board's socket, a node's co-processor, a disk of a later era, or a part of another kind.
     */
    @GameTest(template = ARENA)
    public static void refusal_namesTheRuleThatKeepsAPartOut(final GameTestHelper helper) {
        final PersonalComputerBlockEntity standard = withBoard(helper, new BlockPos(1, 2, 1),
                ComputingModule.PERSONAL_COMPUTER.get(), HardwareItems.MOTHERBOARD_ATX_STANDARD_LGA1150.get());
        final ItemStack otherSocket = new ItemStack(HardwareItems.CPU_VELOCION_EPIC_7251.get());
        helper.assertTrue(standard.refusal(PersonalComputerBlockEntity.CPU_SLOT, otherSocket) == PartRefusals.CPU,
                "a processor of another socket is kept out for the socket");
        final List<Component> said = standard.refusalLines(PartRefusals.CPU, otherSocket);
        helper.assertTrue(said.size() == 3 && said.getFirst().getString().equals(otherSocket.getHoverName().getString())
                && said.get(1).getString().equals(PartRefusals.CPU.english())
                && said.get(2).getString().contains("LGA_1150"), "naming it, the rule and the board's socket: " + said);
        helper.assertTrue(standard.refusal(PersonalComputerBlockEntity.GPU_SLOTS_START,
                new ItemStack(ComputingModule.PHI_5100.get())) == PartRefusals.PHI, "a Phi is kept out for nodes");
        helper.assertTrue(standard.refusal(PersonalComputerBlockEntity.MOTHERBOARD_SLOT, otherSocket)
                == PartRefusals.NOT_THIS_SLOT, "a processor in the board's slot is a part of another kind");
        helper.assertTrue(standard.refusal(PersonalComputerBlockEntity.GPU_SLOTS_START,
                new ItemStack(ComputingModule.OPTICAL_NETWORK_CARD.get())) == null, "and a part that fits has none");
        helper.succeed();
    }

    /** A Phi co-processor seats only in a supercomputer node's server, so a computer refuses it on any board. */
    @GameTest(template = ARENA)
    public static void phi_staysOutOfAComputer(final GameTestHelper helper) {
        final PersonalComputerBlockEntity standard = withBoard(helper, new BlockPos(1, 2, 1),
                ComputingModule.PERSONAL_COMPUTER.get(), HardwareItems.MOTHERBOARD_ATX_STANDARD_LGA1150.get());
        final int card = PersonalComputerBlockEntity.GPU_SLOTS_START;
        helper.assertFalse(standard.isValidForSlot(card, new ItemStack(ComputingModule.PHI_5100.get())),
                "a Personal Computer refuses the Phi, though its PCIe bus would fit");
        helper.assertTrue(standard.isValidForSlot(card, new ItemStack(ComputingModule.OPTICAL_NETWORK_CARD.get())),
                "and still takes another card of that bus");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void motherboardSlot_takesTheWorkstationBoardOnlyInAWorkstationComputer(
            final GameTestHelper helper) {
        final PersonalComputerBlockEntity legacy = withBoard(helper, new BlockPos(1, 2, 1),
                ComputingModule.LEGACY_PERSONAL_COMPUTER.get(), HardwareItems.MOTHERBOARD_ATX_LEGACY_LGA775.get());
        final PersonalComputerBlockEntity standard = withBoard(helper, new BlockPos(3, 2, 1),
                ComputingModule.PERSONAL_COMPUTER.get(), HardwareItems.MOTHERBOARD_ATX_STANDARD_LGA1150.get());
        final PersonalComputerBlockEntity workstation = withBoard(helper, new BlockPos(1, 2, 3),
                ComputingModule.WORKSTATION_COMPUTER.get(), HardwareItems.MOTHERBOARD_EATX_STANDARD_2011.get());
        final int board = PersonalComputerBlockEntity.MOTHERBOARD_SLOT;

        helper.assertTrue(legacy.isValidForSlot(board, new ItemStack(HardwareItems.MOTHERBOARD_ATX_LEGACY_478.get())),
                "a Legacy case takes a Legacy ATX board");
        helper.assertFalse(legacy.isValidForSlot(board,
                new ItemStack(HardwareItems.MOTHERBOARD_EATX_LEGACY_604.get())),
                "a Legacy case has no room for an EATX board");
        helper.assertFalse(standard.isValidForSlot(board,
                new ItemStack(HardwareItems.MOTHERBOARD_EATX_STANDARD_2011.get())),
                "nor a Standard Personal Computer: the workstation's EATX board is the Workstation Computer's");
        helper.assertTrue(standard.isValidForSlot(board,
                new ItemStack(HardwareItems.MOTHERBOARD_ATX_STANDARD_LGA1150.get())),
                "which keeps the ATX one");
        helper.assertTrue(workstation.isValidForSlot(board,
                new ItemStack(HardwareItems.MOTHERBOARD_EATX_STANDARD_DUAL_2011.get())),
                "a Workstation Computer takes the workstation's EATX boards");
        helper.assertFalse(workstation.isValidForSlot(board,
                new ItemStack(HardwareItems.MOTHERBOARD_ATX_STANDARD_LGA1150.get())),
                "and none of the consumer ATX ones");
        helper.succeed();
    }

    private static PersonalComputerBlockEntity withBoard(final GameTestHelper helper, final BlockPos pos,
                                                         final Block block, final Item board) {
        helper.setBlock(pos, block);
        if (!(helper.getBlockEntity(pos) instanceof PersonalComputerBlockEntity be)) {
            throw new IllegalStateException("no personal computer at " + pos);
        }
        be.getHardware().setStackInSlot(PersonalComputerBlockEntity.MOTHERBOARD_SLOT, new ItemStack(board));
        return be;
    }

    private static CraftingComputerBlockEntity craftingWithBoard(final GameTestHelper helper, final BlockPos pos,
                                                                 final Item board) {
        helper.setBlock(pos, ComputingModule.LEGACY_CRAFTING_COMPUTER.get());
        if (!(helper.getBlockEntity(pos) instanceof CraftingComputerBlockEntity be)) {
            throw new IllegalStateException("no crafting computer at " + pos);
        }
        be.getHardware().setStackInSlot(CraftingComputerBlockEntity.MOTHERBOARD_SLOT, new ItemStack(board));
        return be;
    }
}
