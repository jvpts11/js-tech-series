/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.ExaGraphics;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.blockentity.PartRefusals;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.hardware.PsuCondition;
import dev.jstech.computers.hardware.PsuConditions;
import dev.jstech.computers.item.RackUnitItem;
import dev.jstech.computers.item.ServerHardwareHandler;
import dev.jstech.computers.rack.RackChassis;
import dev.jstech.computers.rack.RackLayout;
import dev.jstech.computers.rack.RackThermals;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.ServerStacks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The AI Rack and its units (computers/docs/design/ai.md): what it seats, its heat budget, its AI Servers' slots. */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class AiRackGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 4;

    private AiRackGameTests() {
    }

    /**
     * An AI Rack seats AI Servers and their units, its vents and its power, and nothing made for the other racks; no
     * other rack seats what is made for it; and a dismantled AI Rack hands back its own item.
     */
    @GameTest(template = ARENA)
    public static void aiRack_seatsOnlyAiServersAndTheirUnitsAndDropsItsOwnItem(final GameTestHelper helper) {
        final BlockPos at = new BlockPos(2, 2, 2);
        helper.setBlock(at, ComputingModule.AI_RACK.get());
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerRackBlockEntity rack = rack(helper, at);
                    helper.assertTrue(rack.rackType() == RackChassis.RackType.AI, "the AI Rack reports its own kind");
                    helper.assertTrue(rack.acceptsChassis(ServerStacks.defaultAiServer()), "it seats an AI Server");
                    for (final ItemStack unit : List.of(new ItemStack(ComputingModule.GPU_INTERCONNECT_SWITCH.get()),
                            new ItemStack(ComputingModule.AI_POWER_SHELF.get()),
                            new ItemStack(ComputingModule.HIGH_COMPUTE_SWITCH.get()),
                            new ItemStack(ComputingModule.RACK_CDU.get()),
                            new ItemStack(ComputingModule.VENT_PANEL.get()))) {
                        helper.assertTrue(rack.acceptsChassis(unit), "it seats " + unit);
                    }
                    helper.assertTrue(!rack.acceptsChassis(ServerStacks.defaultServer()), "it refuses a server");
                    helper.assertTrue(!rack.acceptsChassis(ServerStacks.defaultSupercomputerNode()), "and a node");
                    helper.assertTrue(!rack.acceptsChassis(new ItemStack(ComputingModule.KVM_SWITCH.get())),
                            "and a Server Rack's KVM switch");
                    final ItemStack later = new ItemStack(ComputingModule.ADVANCED_AI_POWER_SHELF.get());
                    helper.assertTrue(!rack.acceptsChassis(later), "and a unit of a later era than the rack");
                })
                .thenExecute(() -> helper.getLevel().destroyBlock(helper.absolutePos(at), true))
                .thenExecuteAfter(1, () -> {
                    final List<ItemStack> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                            new AABB(helper.absolutePos(at)).inflate(3)).stream().map(ItemEntity::getItem).toList();
                    helper.assertTrue(drops.stream().anyMatch(stack -> stack.is(
                            ComputingModule.AI_RACK.get().asItem())), "a dismantled AI Rack hands back its own item; "
                            + "dropped " + drops);
                })
                .thenSucceed();
    }

    /** Its optimised cooling: an empty AI Rack sheds 5,000 W, where a Server Rack sheds 1,000. */
    @GameTest(template = ARENA)
    public static void aiRack_shedsFiveThousandWattsOfItsOwn(final GameTestHelper helper) {
        final BlockPos ai = new BlockPos(2, 2, 2);
        final BlockPos plain = new BlockPos(6, 2, 2);
        helper.setBlock(ai, ComputingModule.AI_RACK.get());
        helper.setBlock(plain, ComputingModule.SERVER_RACK.get());
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(rack(helper, ai).thermalBudgetWatts() == RackThermals.AI_BUDGET_W,
                            "the AI Rack's own budget is " + rack(helper, ai).thermalBudgetWatts());
                    helper.assertTrue(rack(helper, plain).thermalBudgetWatts() == RackThermals.PASSIVE_BUDGET_W,
                            "a Server Rack keeps its own");
                })
                .thenSucceed();
    }

    /**
     * An AI Server's front slots in the rack are its four drive bays and, last, its media slot: a USB stick or an
     * optical disc goes in that one, a floppy does not.
     */
    @GameTest(template = ARENA)
    public static void aiServer_frontSlotsAreItsDriveBaysThenItsMediaSlot(final GameTestHelper helper) {
        final BlockPos at = new BlockPos(2, 2, 2);
        helper.setBlock(at, ComputingModule.AI_RACK.get());
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerRackBlockEntity rack = rack(helper, at);
                    helper.assertTrue(rack.getServers().insertItem(0, ServerStacks.defaultAiServer(), false).isEmpty(),
                            "the AI Server seats in the first row");
                })
                .thenExecuteAfter(1, () -> {
                    final ServerRackBlockEntity rack = rack(helper, at);
                    for (int slot = 0; slot < 4; slot++) {
                        helper.assertTrue(rack.roleOfFrontSlot(slot) == RackLayout.SlotRole.DRIVE,
                                "front slot " + slot + " is a drive bay, which the system boots from");
                    }
                    helper.assertTrue(rack.roleOfFrontSlot(4) == RackLayout.SlotRole.MEDIA,
                            "the last is its media slot, got " + rack.roleOfFrontSlot(4));
                    helper.assertTrue(rack.roleOfFrontSlot(5) == RackLayout.SlotRole.BLOCKED_BUDGET,
                            "and there are no more");
                    helper.assertTrue(rack.getFrontSlots().isItemValid(4,
                            new ItemStack(ComputingModule.USB_FLASH_DRIVE_64G.get())), "a USB stick goes in");
                    helper.assertTrue(!rack.getFrontSlots().isItemValid(4,
                            new ItemStack(ComputingModule.FLOPPY_DISK.get())), "a floppy does not");
                })
                .thenSucceed();
    }

    /** An AI Server's baseboard seats eight cards, two more than a server's expansion slots, and only cards there. */
    @GameTest(template = ARENA)
    public static void aiServer_baseboardSeatsEightCards(final GameTestHelper helper) {
        final Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        final ItemStack card = new ItemStack(HardwareItems.GPU_TESSERA_K40.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, ServerStacks.defaultAiServer());
        final ServerHardwareHandler ai = new ServerHardwareHandler(player, InteractionHand.MAIN_HAND);
        helper.assertTrue(ServerHardwareHandler.cardSlots(RackChassis.AI_SERVER).length
                == RackChassis.AI_BASEBOARD_CARDS, "eight seats on the baseboard");
        helper.assertTrue(ai.isItemValid(ServerHardwareHandler.BASEBOARD_START, card),
                "the baseboard's seventh seat takes a compute card");
        helper.assertTrue(!ai.isItemValid(ServerHardwareHandler.GPU_START,
                new ItemStack(ComputingModule.VAULTIS_ARRAY_PCIE3.get())), "a storage card stays off the baseboard");
        player.setItemInHand(InteractionHand.MAIN_HAND, ServerStacks.defaultServer());
        final ServerHardwareHandler server = new ServerHardwareHandler(player, InteractionHand.MAIN_HAND);
        helper.assertTrue(!server.isItemValid(ServerHardwareHandler.BASEBOARD_START, card),
                "a server has no seventh seat");
        helper.succeed();
    }

    /**
     * The Cerebrum CS-3 is a unit of the Advanced's AI Rack: an AI Rack of the Standard, older than it, refuses it, and
     * so does a Server Rack.
     */
    @GameTest(template = ARENA)
    public static void cerebrumCs3_seatsInAnAdvancedAiRack(final GameTestHelper helper) {
        final BlockPos advanced = new BlockPos(2, 2, 2);
        final BlockPos standard = new BlockPos(6, 2, 2);
        final BlockPos plain = new BlockPos(10, 2, 2);
        helper.setBlock(advanced, ComputingModule.ADVANCED_AI_RACK.get());
        helper.setBlock(standard, ComputingModule.AI_RACK.get());
        helper.setBlock(plain, ComputingModule.SERVER_RACK.get());
        final ItemStack cs3 = new ItemStack(ComputingModule.CEREBRUM_CS3.get());
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(rack(helper, advanced).acceptsChassis(cs3), "the Advanced's AI Rack seats it");
                    helper.assertTrue(!rack(helper, standard).acceptsChassis(cs3), "the Standard's refuses it");
                    helper.assertTrue(!rack(helper, plain).acceptsChassis(cs3), "and so does a Server Rack");
                })
                .thenSucceed();
    }

    /**
     * An AI Server's baseboard takes neural processor cards beside the graphics cards, but never the Tallas HX1, which
     * serves its one cast model from a Workstation Computer or another strong computer.
     */
    @GameTest(template = ARENA)
    public static void aiServer_baseboardTakesNeuralCardsButNotTheHx1(final GameTestHelper helper) {
        final Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, ServerStacks.defaultAiServer());
        final ServerHardwareHandler ai = new ServerHardwareHandler(player, InteractionHand.MAIN_HAND);
        final ItemStack npu = new ItemStack(ExaGraphics.NPU_DOODLE_TPX_7.get());
        final ItemStack hx1 = new ItemStack(ExaGraphics.TALLAS_HX1.get());
        helper.assertTrue(ai.refusal(ServerHardwareHandler.BASEBOARD_START, npu) != PartRefusals.BASEBOARD_CARD,
                "a neural processor card is a card the baseboard takes");
        helper.assertTrue(ai.refusal(ServerHardwareHandler.BASEBOARD_START, hx1) == PartRefusals.BASEBOARD_CARD,
                "the HX1 is not: " + ai.refusal(ServerHardwareHandler.BASEBOARD_START, hx1));
        helper.succeed();
    }

    /**
     * An AI Server of eight graphics cards draws more than its own supply gives, so it cannot run on it; seated in an
     * AI Rack with a Power Shelf it is fed through the busbar, and its own supply no longer stands in its way.
     */
    @GameTest(template = ARENA)
    public static void powerShelf_feedsAnAiServerBeyondItsOwnSupply(final GameTestHelper helper) {
        final BlockPos at = new BlockPos(2, 2, 2);
        helper.setBlock(at, ComputingModule.AI_RACK.get());
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerRackBlockEntity rack = rack(helper, at);
                    helper.assertTrue(rack.getServers().insertItem(0, ServerStacks.aiServerWithCards(
                            ComputingModule.AI_SERVER.get(), HardwareItems.GPU_TESSERA_K40.get(),
                            RackChassis.AI_BASEBOARD_CARDS), false).isEmpty(), "the AI Server seats");
                    helper.assertTrue(!rack.buildIn(0).isPowered() && !rack.shelfFed(0),
                            "on its own supply its eight cards are too much for it");
                    helper.assertTrue(rack.getServers().insertItem(2,
                            new ItemStack(ComputingModule.AI_POWER_SHELF.get()), false).isEmpty(), "the shelf seats");
                    helper.assertTrue(rack.shelfFed(0) && rack.buildIn(0).isPowered(),
                            "fed through the shelf's busbar, it runs");
                })
                .thenSucceed();
    }

    /**
     * The Power Shelf wears as a redundant supply of four units: with one unit failed the others carry its AI Servers;
     * with all four failed it feeds nothing, and an AI Server it feeds does not come up until the shelf is replaced.
     */
    @GameTest(template = ARENA)
    public static void powerShelf_wornOutFeedsNothingUntilReplaced(final GameTestHelper helper) {
        final BlockPos at = new BlockPos(2, 2, 2);
        helper.setBlock(at, ComputingModule.AI_RACK.get());
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerRackBlockEntity rack = rack(helper, at);
                    final ItemStack oneDown = new ItemStack(ComputingModule.AI_POWER_SHELF.get());
                    PsuConditions.set(oneDown, new PsuCondition(1f, List.of(1f, 0.1f, 0.1f, 0.1f)));
                    helper.assertTrue(rack.getServers().insertItem(2, oneDown, false).isEmpty(), "the shelf seats");
                    helper.assertFalse(rack.shelfFailed(), "one unit down, the other three carry the load");
                    helper.assertTrue(rack.shelfCondition().failedUnits(RackUnitItem.SHELF_SUPPLY) == 1,
                            "and the rack reads one unit failed");
                    rack.getServers().extractItem(2, 1, false);
                    final ItemStack worn = new ItemStack(ComputingModule.AI_POWER_SHELF.get());
                    PsuConditions.set(worn, new PsuCondition(1f, List.of(1f, 1f, 1f, 1f)));
                    helper.assertTrue(rack.getServers().insertItem(2, worn, false).isEmpty(), "a worn-out shelf");
                    helper.assertTrue(rack.shelfFailed(), "with every unit failed, it feeds nothing");
                    helper.assertTrue(rack.getServers().insertItem(0, ServerStacks.aiServerWithCards(
                            ComputingModule.AI_SERVER.get(), HardwareItems.GPU_TESSERA_K40.get(),
                            RackChassis.AI_BASEBOARD_CARDS), false).isEmpty(), "the AI Server seats");
                    helper.assertFalse(rack.setBayPower(0, true), "and does not come up on it");
                })
                .thenSucceed();
    }

    private static ServerRackBlockEntity rack(final GameTestHelper helper, final BlockPos at) {
        if (!(helper.getBlockEntity(at) instanceof ServerRackBlockEntity rack)) {
            throw new IllegalStateException("the AI Rack is missing its block entity");
        }
        return rack;
    }
}
