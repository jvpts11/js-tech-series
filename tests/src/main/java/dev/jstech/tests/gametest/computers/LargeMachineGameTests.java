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
import static dev.jstech.tests.testkit.computers.ChainMachineSite.made;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.CoolingItems;
import dev.jstech.computers.ExaModules;
import dev.jstech.computers.ExaProcessors;
import dev.jstech.computers.MainframeModules;
import dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity;
import dev.jstech.computers.blockentity.FloorServerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.SubframeBlockEntity;
import dev.jstech.computers.chain.machine.ChainMachineBlockEntity;
import dev.jstech.computers.chain.machine.ComputerKit;
import dev.jstech.computers.chain.machine.LargeKit;
import dev.jstech.computers.chain.machine.PrebuilderBlockEntity;
import dev.jstech.computers.chain.machine.Preinstalls;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.mainframe.MainframeModuleKind;
import dev.jstech.computers.mainframe.MainframeStyle;
import dev.jstech.computers.mainframe.PartsModuleBlockEntity;
import dev.jstech.computers.os.BoardFirmware;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.media.InstallerStacks;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.testkit.gametest.GameTestPlayers;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.EraKit;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The two large machines (computers/docs/design/survival.md): the Large Prebuilder puts a Mainframe, a Subframe, a WAN
 * Gateway, a Floor Server or a Mainframe's module together by the rules of its own window, one item that stands
 * assembled where it is placed, and says why a kit does not go together; the Large Preinstaller writes a cabinet's
 * firmware and its system, and it then starts. Each takes its own machines and not the small one's.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class LargeMachineGameTests {

    private static final String ARENA = "empty";
    private static final int GIVEN = 20;
    /* The longest kit here at half a second a part, and the machine's own in and out, with room to spare. */
    private static final int LONG = 1_200;
    /* Where what came out is stood, on open ground past the machine. */
    private static final BlockPos STAND = new BlockPos(5, 1, 12);

    private LargeMachineGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void largePrebuilder_buildsAMainframeThatStandsAssembled(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("large_prebuilder"));
        helper.runAfterDelay(GIVEN, () -> give(helper, terminal, mainframeKit()));
        helper.succeedWhen(() -> {
            final ItemStack built = made(machineAt(helper, terminal), ComputingModule.MAINFRAME.get().asItem());
            helper.assertTrue(!built.isEmpty(), "the Mainframe comes out");
            helper.assertTrue(inside(built) == 25, "with its twenty-five parts inside: " + inside(built));
            helper.assertTrue(built.has(ComputingComponents.NEVER_STARTED.get()), "never started");
            final MainframeBlockEntity mainframe = placed(helper, built, MainframeBlockEntity.class);
            helper.assertTrue(held(mainframe) == 25, "it stands with all of them: " + held(mainframe));
            helper.assertTrue(mainframe.neverStarted(), "and still never started");
            helper.assertTrue(mainframe.buildValid(), "a Mainframe that would run");
        });
    }

    /* The second supply is a place of the Subframe's own, past its hardware: the kit fills it, the item carries it. */
    @GameTest(template = ARENA)
    public static void largePrebuilder_givesASubframeBothItsSupplies(final GameTestHelper helper) {
        final ComputerKit.Built built = LargeKit.KIT.assemble(new ItemStack(ComputingModule.SUBFRAME.get()), List.of(
                new ItemStack(ComputingModule.MOTHERBOARD_EEB_S_2011.get()),
                new ItemStack(ComputingModule.CPU_SERVO_2620.get(), 2),
                new ItemStack(CoolingItems.STANDARD_STOCK_COOLER.get(), 2),
                new ItemStack(ComputingModule.RAM_DDR3_8192.get(), 4),
                new ItemStack(ComputingModule.PSU_650G.get(), 2)));
        helper.assertTrue(built.built(), "it goes together: " + built.said());
        helper.assertTrue(built.used().equals(List.of(1, 2, 2, 4, 2)), "with everything given: " + built.used());
        final SubframeBlockEntity subframe = placed(helper, built.computer(), SubframeBlockEntity.class);
        helper.assertTrue(subframe.getHardware().getStackInSlot(SubframeBlockEntity.PSU_SLOT)
                .is(ComputingModule.PSU_650G.get()), "one supply in its place");
        helper.assertTrue(subframe.spare().getStackInSlot(0).is(ComputingModule.PSU_650G.get()),
                "and the other standing by");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void largePrebuilder_buildsAGatewayAFloorServerAndTheModulesOfParts(final GameTestHelper helper) {
        final ComputerKit.Built gateway = LargeKit.KIT.assemble(new ItemStack(ComputingModule.WAN_GATEWAY.get()),
                List.of(new ItemStack(ComputingModule.MOTHERBOARD_MTX_S_2011.get()),
                        new ItemStack(ComputingModule.CPU_SERVO_2620.get(), 4)));
        helper.assertTrue(gateway.built() && inside(gateway.computer()) == 5, "a WAN Gateway: " + gateway);
        final Item disk = ComputingModule.disk(StorageTier.SSD, DiskSize.TB_1);
        final ComputerKit.Built server = LargeKit.KIT.assemble(new ItemStack(ComputingModule.FLOOR_SERVER.get()),
                List.of(new ItemStack(ComputingModule.MOTHERBOARD_EEB_S_2011.get()),
                        new ItemStack(ComputingModule.CPU_SERVO_2620.get()),
                        new ItemStack(ComputingModule.RAM_DDR3_8192.get(), 2),
                        new ItemStack(ComputingModule.PSU_650G.get()), new ItemStack(disk, 2)));
        helper.assertTrue(server.built(), "a Floor Server: " + server.said());
        final FloorServerBlockEntity floor = placed(helper, server.computer(), FloorServerBlockEntity.class);
        final ItemStack inIt = floor.getServers().getStackInSlot(FloorServerBlockEntity.SERVER_ROW);
        helper.assertTrue(count(ServerItem.hardware(inIt)) == 5, "its server's five parts on its board: "
                + count(ServerItem.hardware(inIt)));
        helper.assertTrue(held(floor.getFrontSlots(), disk) == 2, "and its two drives in its bays");
        final ItemStack storage = new ItemStack(MainframeModules.block(MainframeModuleKind.STORAGE,
                MainframeStyle.ofEra(ComputingModule.MAINFRAME.get().era())));
        final ComputerKit.Built module = LargeKit.KIT.assemble(storage, List.of(new ItemStack(disk, 7)));
        helper.assertTrue(module.built() && module.used().equals(List.of(6)), "a Storage Module's six bays: " + module);
        helper.assertTrue(!module.said().isEmpty(), "saying what is over");
        helper.assertTrue(!module.computer().has(ComputingComponents.NEVER_STARTED.get()), "and it is no computer");
        helper.succeed();
    }

    /* A module stands with the parts it was filled with, as its Mainframe reads them. */
    @GameTest(template = ARENA)
    public static void moduleOfParts_standsWithWhatItsItemCarries(final GameTestHelper helper) {
        final Item disk = ComputingModule.disk(StorageTier.SSD, DiskSize.TB_1);
        final ComputerKit.Built built = LargeKit.KIT.assemble(new ItemStack(MainframeModules.block(
                MainframeModuleKind.STORAGE, MainframeStyle.ofEra(ComputingModule.MAINFRAME.get().era()))),
                List.of(new ItemStack(disk, 3)));
        final PartsModuleBlockEntity module = placed(helper, built.computer(), PartsModuleBlockEntity.class);
        helper.assertTrue(module.held().size() == 3, "its three disks are in: " + module.held());
        helper.succeed();
    }

    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void largePrebuilder_refusesAPartThatDoesNotFitSayingWhy(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("large_prebuilder"));
        helper.runAfterDelay(GIVEN, () -> give(helper, terminal, List.of(
                new ItemStack(ComputingModule.MAINFRAME.get()),
                new ItemStack(ComputingModule.MOTHERBOARD_MTX_S_2011.get()),
                new ItemStack(ExaProcessors.CPU_VELOCION_EPIC_9996.get()))));
        helper.runAfterDelay(GIVEN * 4, () -> {
            helper.assertTrue(!machineAt(helper, terminal).note().isEmpty(), "it says why");
            helper.assertTrue(machineAt(helper, terminal).getInventory().getStackInSlot(PrebuilderBlockEntity.CASE_SLOT)
                    .is(ComputingModule.MAINFRAME.get().asItem()), "the case stays where it was");
            helper.succeed();
        });
    }

    /* Each of the two takes its own machines, the other's nowhere, and the large one at most eight of a part a slot. */
    @GameTest(template = ARENA)
    public static void prebuilders_takeEachItsOwnCases(final GameTestHelper helper) {
        final ItemStack mainframe = new ItemStack(ComputingModule.MAINFRAME.get());
        final ItemStack computer = new ItemStack(ComputingModule.PERSONAL_COMPUTER.get());
        final ChainMachineBlockEntity large = machineAt(helper, formed(helper, machine("large_prebuilder")));
        helper.assertTrue(ItemHandlerHelper.insertItem(large.getInventory(), mainframe.copy(), false).isEmpty(),
                "the large one takes a Mainframe");
        helper.assertTrue(!ItemHandlerHelper.insertItem(large.getInventory(), computer.copy(), false).isEmpty(),
                "and no Personal Computer");
        helper.assertTrue(!ComputerKit.isCase(mainframe) && ComputerKit.isCase(computer), "the small one the other way");
        ItemHandlerHelper.insertItem(large.getInventory(), new ItemStack(ComputingModule.RAM_DDR3_8192.get(), 20),
                false);
        helper.assertTrue(large.getInventory().getStackInSlot(0).getCount() == 8
                && large.getInventory().getStackInSlot(2).getCount() == 4, "eight to a slot, then the next");
        final ItemStack filled = LargeKit.KIT.assemble(mainframe, mainframeKit().subList(1, 3)).computer();
        helper.assertTrue(!LargeKit.KIT.isCase(filled), "one with parts inside is no empty case");
        helper.succeed();
    }

    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void largePreinstaller_preparesAMainframeThatThenStarts(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("large_preinstaller"));
        final List<ItemStack> kit = mainframeKit();
        kit.set(1, BoardFirmware.blanked(kit.get(1)));
        final ComputerKit.Built prebuilt = LargeKit.KIT.assemble(kit.getFirst(), kit.subList(1, kit.size()));
        helper.assertTrue(prebuilt.built(), "the kit goes together: " + prebuilt.said());
        helper.assertTrue(Preinstalls.isLargeWork(prebuilt.computer()) && !Preinstalls.isWork(prebuilt.computer()),
                "it is the large one's work and not the small one's");
        final List<ItemStack> given = new ArrayList<>(List.of(prebuilt.computer()));
        given.addAll(InstallerStacks.disksOf(OsRegistry.getOs(EraKit.NETWORK_OS)));
        helper.runAfterDelay(GIVEN, () -> give(helper, terminal, given));
        helper.succeedWhen(() -> {
            final ItemStack ready = made(machineAt(helper, terminal), ComputingModule.MAINFRAME.get().asItem());
            helper.assertTrue(!ready.isEmpty(), "the Mainframe comes out");
            helper.assertTrue(Preinstalls.isMedium(machineAt(helper, terminal).getInventory().getStackInSlot(0)),
                    "its medium stays");
            final MainframeBlockEntity mainframe = placed(helper, ready, MainframeBlockEntity.class);
            helper.assertTrue(!mainframe.firmwareMissing(), "its board's firmware written");
            helper.assertTrue(mainframe.installedOs() != null && mainframe.installedOs().id().equals(EraKit.NETWORK_OS),
                    "its system on its disk");
            mainframe.togglePower();
            helper.assertTrue(mainframe.isRunning(), "and it starts");
        });
    }

    /* A Standard Mainframe's case and a full kit: board, processors, coolers, memory, cards, supply, disks. */
    private static List<ItemStack> mainframeKit() {
        return new ArrayList<>(List.of(new ItemStack(ComputingModule.MAINFRAME.get()),
                new ItemStack(ComputingModule.MOTHERBOARD_MTX_S_2011.get()),
                new ItemStack(ComputingModule.CPU_SERVO_2620.get(), 4),
                new ItemStack(CoolingItems.STANDARD_TOWER_COOLER.get(), 4),
                new ItemStack(ComputingModule.RAM_DDR3_8192.get(), 8),
                new ItemStack(ComputingModule.GPU_HD_7970.get(), 3), new ItemStack(ExaModules.PSU_5500T.get()),
                new ItemStack(ComputingModule.disk(StorageTier.SSD, DiskSize.GB_500), 4)));
    }

    /* Puts {@code stacks} into the machine's inputs as a pipe does, each in the first slot that takes it. */
    private static void give(final GameTestHelper helper, final BlockPos terminal, final List<ItemStack> stacks) {
        final IItemHandler inputs = machineAt(helper, terminal).getInventory();
        for (final ItemStack stack : stacks) {
            final ItemStack left = ItemHandlerHelper.insertItem(inputs, stack.copy(), false);
            helper.assertTrue(left.isEmpty(), "the machine takes " + stack);
        }
    }

    /* {@code machine} stood at {@link #STAND} by a player's hand, as anybody places it; its first block's entity. */
    private static <T extends BlockEntity> T placed(final GameTestHelper helper, final ItemStack machine,
                                                    final Class<T> type) {
        final ServerPlayer player = GameTestPlayers.connected(helper, "raiser");
        final BlockPos ground = helper.absolutePos(STAND.below());
        helper.setBlock(STAND.below(), Blocks.STONE);
        player.moveTo(Vec3.atBottomCenterOf(helper.absolutePos(STAND.south(3))));
        player.setYRot(Direction.NORTH.toYRot());
        player.setItemInHand(InteractionHand.MAIN_HAND, machine.copy());
        ((BlockItem) machine.getItem()).place(new BlockPlaceContext(player, InteractionHand.MAIN_HAND,
                player.getMainHandItem(), new BlockHitResult(Vec3.atBottomCenterOf(ground).add(0, 1, 0), Direction.UP,
                ground, false)));
        GameTestPlayers.leave(player);
        for (final BlockPos at : BlockPos.betweenClosed(STAND.offset(-4, 0, -4), STAND.offset(4, 0, 4))) {
            final BlockEntity found = helper.getLevel().getBlockEntity(helper.absolutePos(at));
            if (type.isInstance(found)) {
                return type.cast(found);
            }
        }
        helper.fail("no " + type.getSimpleName() + " stands where " + machine + " was placed");
        throw new IllegalStateException("unreachable");
    }

    private static int inside(final ItemStack machine) {
        return count(machine.getOrDefault(ComputingComponents.ASSEMBLED_HARDWARE.get(), ItemContainerContents.EMPTY));
    }

    private static int count(final ItemContainerContents parts) {
        int count = 0;
        for (final ItemStack part : parts.nonEmptyItems()) {
            count += part.getCount();
        }
        return count;
    }

    private static int held(final AbstractCabinetComputerBlockEntity cabinet) {
        int count = 0;
        for (int slot = 0; slot < cabinet.getHardware().getSlots(); slot++) {
            count += cabinet.getHardware().getStackInSlot(slot).getCount();
        }
        return count;
    }

    private static int held(final IItemHandler places, final ItemLike item) {
        int count = 0;
        for (int slot = 0; slot < places.getSlots(); slot++) {
            count += places.getStackInSlot(slot).is(item.asItem()) ? places.getStackInSlot(slot).getCount() : 0;
        }
        return count;
    }
}
