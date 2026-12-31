/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.CoolingItems;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.QuinceItems;
import dev.jstech.computers.block.MainframeBlock;
import dev.jstech.computers.block.MonitorBlock;
import dev.jstech.computers.block.MonitorKind;
import dev.jstech.computers.block.QuinceComputerBlock;
import dev.jstech.computers.block.QuinceCraftingComputerBlock;
import dev.jstech.computers.block.WanGatewayBlock;
import dev.jstech.computers.blockentity.ComputerHardwareLayout;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.computers.hardware.CraftingCardSpec;
import dev.jstech.computers.hardware.QuinceMachines;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.monitor.IMonitorPicture;
import dev.jstech.computers.monitor.MonitorPictures;
import dev.jstech.computers.monitor.SessionOpenings;
import dev.jstech.computers.operation.payload.OpenPostPayload;
import dev.jstech.computers.os.FirmwareHouse;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.QuinceStart;
import dev.jstech.computers.os.StartupSecurity;
import dev.jstech.computers.registry.ComputingContent.Shelf;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.core.connect.Connection;
import dev.jstech.core.connect.FacePorts;
import dev.jstech.core.jstechseries.network.DataLine;
import dev.jstech.core.jstechseries.network.DataLines;
import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.jstechseries.peripheral.PeripheralLine;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.EraParts;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Quince's computers (computers/docs/design/quince.md): closed hardware, each machine with its own logic board alone;
 * the all-in-ones their own screen; their cables and power button behind; the firmware's Sad Quince when the parts
 * make no computer, and the start-up choices a sneaking power-on opens, which the self-test waits at.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class QuinceGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 4;
    /* Long enough for a Transition machine's self-test to run out, and the wait after it to show. */
    private static final int LONG_TEST = 900;
    private static final int PAST_ITS_END = 40;
    private static final BlockPos AT = new BlockPos(2, 2, 2);
    private static final BlockPos BESIDE = new BlockPos(5, 2, 2);
    /* The Crafting Cards a Crafting Computer seats, a Quince one as any other. */
    private static final int CRAFTING_CARDS = 4;

    private QuinceGameTests() {
    }

    /*
     * Quince's Pro machines, the Russet Power G4 and the two Russet Pros, are Workstation Computers, each in its own
     * case on its own logic board, and stand with them; the qRussets stay Personal Computers.
     */
    @GameTest(template = ARENA)
    public static void proMachines_areWorkstationComputers(final GameTestHelper helper) {
        final TagKey<Item> workstations = shelf(Shelf.WORKSTATION_COMPUTERS);
        final TagKey<Item> personal = shelf(Shelf.PERSONAL_COMPUTERS);
        for (final Block pro : List.of(ComputingModule.RUSSET_POWER_G4.get(),
                ComputingModule.TRANSITION_RUSSET_PRO.get(), ComputingModule.RUSSET_PRO.get())) {
            final ItemStack item = new ItemStack(pro);
            helper.assertTrue(item.is(workstations) && !item.is(personal),
                    pro.getDescriptionId() + " is a Workstation Computer");
        }
        final ItemStack qrusset = new ItemStack(ComputingModule.QRUSSET_WHITE.get());
        helper.assertTrue(qrusset.is(personal) && !qrusset.is(workstations), "a qRusset stays a Personal Computer");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void quinceBoard_goesOnlyInItsOwnMachine(final GameTestHelper helper) {
        final PersonalComputerBlockEntity white = place(helper, AT, ComputingModule.QRUSSET_WHITE.get());
        final PersonalComputerBlockEntity pc = place(helper, BESIDE,
                ComputingModule.TRANSITION_PERSONAL_COMPUTER.get());
        final int slot = PersonalComputerBlockEntity.MOTHERBOARD_SLOT;
        final ItemStack own = new ItemStack(QuinceItems.BOARD_QRUSSET_WHITE.get());
        helper.assertTrue(white.isValidForSlot(slot, own), "the white qRusset takes its own logic board");
        final ItemStack common = new ItemStack(HardwareItems.MOTHERBOARD_ATX_TRANSITION_775.get());
        helper.assertFalse(white.isValidForSlot(slot, common), "and no common board of its era");
        helper.assertFalse(white.isValidForSlot(slot, new ItemStack(QuinceItems.BOARD_PRO_2006.get())),
                "nor another Quince machine's");
        helper.assertFalse(pc.isValidForSlot(slot, own), "and its board goes in no other case");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void qRussetWhite_runsAndIsItsOwnScreen(final GameTestHelper helper) {
        final PersonalComputerBlockEntity white = built(helper, AT, ComputingModule.QRUSSET_WHITE.get(),
                QuinceItems.BOARD_QRUSSET_WHITE.get(), HardwareEra.TRANSITION);
        final PersonalComputerBlockEntity tower = built(helper, BESIDE, ComputingModule.TRANSITION_RUSSET_PRO.get(),
                QuinceItems.BOARD_PRO_2006.get(), HardwareEra.TRANSITION);
        white.togglePower();
        tower.togglePower();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(white.isRunning(), "the white qRusset runs on the Transition's parts");
                    helper.assertTrue(tower.isRunning(), "and so does the Russet Pro of the Transition");
                    helper.assertTrue(white.shows(IHostAddress.of(white.getBlockPos())) && white.lit(),
                            "an all-in-one shows itself on its own glass, lit while it runs");
                    helper.assertFalse(tower.shows(IHostAddress.of(tower.getBlockPos())) || tower.lit(),
                            "a tower has no glass of its own");
                    final IMonitorPicture glass = MonitorPictures.describe(helper.getLevel(), white);
                    helper.assertFalse(glass instanceof IMonitorPicture.Dark, "and the glass has a picture");
                    helper.assertTrue(white.quinceStart() == QuinceStart.EFI, "it starts as EFI does");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void partsThatMakeNoComputer_showTheSadQuince(final GameTestHelper helper) {
        final PersonalComputerBlockEntity white = place(helper, AT, ComputingModule.QRUSSET_WHITE.get());
        final PersonalComputerBlockEntity pc = place(helper, BESIDE,
                ComputingModule.TRANSITION_PERSONAL_COMPUTER.get());
        boardAndSupply(white, QuinceItems.BOARD_QRUSSET_WHITE.get(), HardwareEra.TRANSITION);
        boardAndSupply(pc, HardwareItems.MOTHERBOARD_ATX_TRANSITION_775.get(), HardwareEra.TRANSITION);
        white.togglePower();
        pc.togglePower();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(white.hardwareFault() != null && MonitorBlock.standsAtFault(white),
                            "a Quince machine with no processor stands at its fault");
                    helper.assertTrue(MonitorBlock.entryFor(white, false) == MonitorBlock.Entry.POST,
                            "which its self-test shows");
                    final OpenPostPayload post = SessionOpenings.post(helper.getLevel(),
                            IHostAddress.of(white.getBlockPos()),
                            IHostAddress.of(white.getBlockPos()), white);
                    helper.assertTrue(post.quince().fault() && post.halted(), "as the Sad Quince, standing");
                    helper.assertTrue(white.lit(), "on its own glass");
                    helper.assertFalse(MonitorBlock.standsAtFault(pc), "any other machine so built only beeps");
                    helper.assertTrue(MonitorBlock.entryFor(pc, false) == MonitorBlock.Entry.NO_POWER,
                            "and its screen stays dark");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = LONG_TEST)
    public static void sneakingPowerOn_waitsAtTheStartupChoices(final GameTestHelper helper) {
        final PersonalComputerBlockEntity white = built(helper, AT, ComputingModule.QRUSSET_WHITE.get(),
                QuinceItems.BOARD_QRUSSET_WHITE.get(), HardwareEra.TRANSITION);
        white.askStartupChoices(true);
        white.togglePower();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(white.atStartupChoices(),
                        "switched on while sneaking, it opens its start-up choices"))
                .thenWaitUntil(() -> helper.assertFalse(white.needsPost(), "its self-test runs out"))
                .thenExecuteAfter(PAST_ITS_END, () -> {
                    helper.assertTrue(white.atFirmware() && !white.booting(),
                            "and it stands at its Startup Manager, starting nothing by itself");
                    helper.assertTrue(MonitorBlock.entryFor(white, false) == MonitorBlock.Entry.FIRMWARE,
                            "which its glass shows");
                    white.bootPastFirmware();
                })
                .thenExecuteAfter(SETTLE, () -> helper.assertFalse(white.atFirmware(),
                        "a choice made, the machine goes on"))
                .thenSucceed();
    }

    /* The Quince chip keeps its options over the self-test itself, which waits for them past its end. */
    @GameTest(template = ARENA, timeoutTicks = LONG_TEST)
    public static void sneakingPowerOnOfTheChip_waitsAtItsOptions(final GameTestHelper helper) {
        final PersonalComputerBlockEntity colour = built(helper, AT, ComputingModule.QRUSSET_COLOURS.getFirst().get(),
                QuinceItems.BOARD_QRUSSET_COLOUR.get(), HardwareEra.ADVANCED);
        colour.askStartupChoices(true);
        colour.togglePower();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(colour.atStartupChoices(),
                        "switched on while sneaking, it opens its options"))
                .thenWaitUntil(() -> helper.assertTrue(colour.postRemaining() == 0, "its self-test runs out"))
                .thenExecuteAfter(PAST_ITS_END, () -> {
                    helper.assertTrue(colour.needsPost() && colour.atStartupChoices(),
                            "and it waits at the options past the self-test's end");
                    final OpenPostPayload post = SessionOpenings.post(helper.getLevel(),
                            IHostAddress.of(colour.getBlockPos()),
                            IHostAddress.of(colour.getBlockPos()), colour);
                    helper.assertTrue(post.quince().choices(), "which its glass shows");
                    colour.leaveStartupChoices();
                })
                .thenExecuteAfter(SETTLE, () -> helper.assertFalse(colour.needsPost(),
                        "a choice made, the self-test ends and the machine goes on"))
                .thenSucceed();
    }

    /*
     * Startup Security: a new machine with the Quince chip starts only what Quince made, and only the newest of it;
     * set lower it starts the older ones, and set to none it starts anything.
     */
    @GameTest(template = ARENA)
    public static void startupSecurity_decidesWhatAQuinceChipStarts(final GameTestHelper helper) {
        final PersonalComputerBlockEntity colour = built(helper, AT, ComputingModule.QRUSSET_COLOURS.getFirst().get(),
                QuinceItems.BOARD_QRUSSET_COLOUR.get(), HardwareEra.ADVANCED);
        final PersonalComputerBlockEntity white = built(helper, BESIDE, ComputingModule.QRUSSET_WHITE.get(),
                QuinceItems.BOARD_QRUSSET_WHITE.get(), HardwareEra.TRANSITION);
        final OsDef debian = system("debian");
        helper.assertTrue(colour.firmwareHouse() == FirmwareHouse.QUINCE_CHIP, "it starts by the chip's own recovery");
        helper.assertTrue(colour.firmwareSettings().security() == StartupSecurity.FULL, "and comes set to the strictest");
        helper.assertTrue(colour.firmwareStarts(system("quinceos")), "which starts the newest it can run");
        helper.assertFalse(colour.firmwareStarts(debian), "and no Linux");
        colour.setFirmwareSettings(colour.firmwareSettings().withSecurity(StartupSecurity.REDUCED));
        helper.assertFalse(colour.firmwareStarts(debian), "nor set to reduced");
        colour.setFirmwareSettings(colour.firmwareSettings().withSecurity(StartupSecurity.NONE));
        helper.assertTrue(colour.firmwareStarts(debian), "set to none it starts anything");
        helper.assertTrue(white.firmwareStarts(debian), "and a Quince with no such chip never asked");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void plainPowerOn_asksForNoChoices(final GameTestHelper helper) {
        final PersonalComputerBlockEntity white = built(helper, AT, ComputingModule.QRUSSET_WHITE.get(),
                QuinceItems.BOARD_QRUSSET_WHITE.get(), HardwareEra.TRANSITION);
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(
                BESIDE);
        white.askStartupChoices(false);
        white.togglePower();
        pc.togglePower();
        pc.askStartupChoices(true);
        pc.togglePower();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertFalse(white.atStartupChoices(), "switched on standing, it asks for none");
                    helper.assertFalse(pc.atStartupChoices(), "and a machine with no Quince firmware has none");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void allInOnes_takeTheirCablesAndPowerFromBehind(final GameTestHelper helper) {
        final QuinceComputerBlock white = ComputingModule.QRUSSET_WHITE.get();
        final QuinceComputerBlock tower = ComputingModule.TRANSITION_RUSSET_PRO.get();
        final BlockState facingNorth = white.defaultBlockState();
        final BlockState towerNorth = tower.defaultBlockState();
        final FacePorts aio = white.ports();
        final FacePorts pro = tower.ports();
        final Connection access = DataLines.of(new DataLink(DataLine.ACCESS, HardwareEra.TRANSITION));
        final Connection peripheral = PeripheralLine.of(HardwareEra.TRANSITION);
        helper.assertTrue(aio.accepts(facingNorth, Direction.SOUTH, access), "an all-in-one's access line behind");
        helper.assertFalse(aio.accepts(facingNorth, Direction.NORTH, access), "never on its front");
        helper.assertTrue(aio.accepts(facingNorth, Direction.SOUTH, peripheral), "its peripherals behind");
        helper.assertFalse(aio.accepts(facingNorth, Direction.EAST, peripheral), "never on its side");
        helper.assertTrue(pro.accepts(towerNorth, Direction.EAST, peripheral), "a tower's on any face");
        helper.assertTrue(QuinceMachines.QRUSSET_WHITE.powerBehind() && QuinceMachines.RUSSET_STUDIO.powerBehind(),
                "the all-in-ones and the Studio have their power button behind");
        helper.assertFalse(QuinceMachines.RUSSET_PRO_TRANSITION.powerBehind(), "a tower's is on its front");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void quinceMainframe_takesOnlyItsOwnBoard(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.setBlock(AT, ComputingModule.QUINCE_MAINFRAME_STANDARD.get());
        final MainframeBlockEntity mainframe = world.blockEntity(AT, MainframeBlockEntity.class);
        final int slot = MainframeBlockEntity.MOTHERBOARD_SLOT;
        helper.assertTrue(mainframe.isValidForSlot(slot, new ItemStack(QuinceItems.BOARD_MAINFRAME_S.get())),
                "the Quince Mainframe takes Quince's logic board for it");
        helper.assertFalse(mainframe.isValidForSlot(slot, new ItemStack(ComputingModule.MOTHERBOARD_MTX_S_2011.get())),
                "and not the Mainframe's MTX board");
        helper.assertValueEqual(((MainframeBlock) ComputingModule.QUINCE_MAINFRAME_STANDARD.get()).cabinetModel(),
                "quince_mainframe_standard", "drawn in Quince's cabinet");
        helper.succeed();
    }

    /** Quince's WAN Gateway Computer takes Quince's logic board for the Mainframe of its era, and no other. */
    @GameTest(template = ARENA)
    public static void quinceWanGateway_takesTheQuinceMainframeBoardOfItsEra(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.setBlock(AT, ComputingModule.QUINCE_WAN_GATEWAY_STANDARD.get());
        final WanGatewayBlockEntity gateway = world.blockEntity(AT, WanGatewayBlockEntity.class);
        final int slot = WanGatewayBlockEntity.MOTHERBOARD_SLOT;
        helper.assertTrue(gateway.isValidForSlot(slot, new ItemStack(QuinceItems.BOARD_MAINFRAME_S.get())),
                "the Quince gateway takes Quince's logic board for the Mainframe of its era");
        helper.assertFalse(gateway.isValidForSlot(slot, new ItemStack(QuinceItems.BOARD_MAINFRAME_A.get())),
                "not another era's");
        helper.assertFalse(gateway.isValidForSlot(slot, new ItemStack(ComputingModule.MOTHERBOARD_MTX_S_2011.get())),
                "and not the gateway's MTX board");
        helper.assertValueEqual(((WanGatewayBlock) ComputingModule.QUINCE_WAN_GATEWAY_STANDARD.get()).cabinetModel(),
                "quince_wan_gateway_standard", "drawn in Quince's cabinet");
        helper.succeed();
    }

    /** Quince's displays are monitors of their eras: the Legacy's a tube, the later ones flat panels. */
    @GameTest(template = ARENA)
    public static void quinceDisplays_areTheirErasMonitors(final GameTestHelper helper) {
        final MonitorKind legacy = ((MonitorBlock) ComputingModule.QUINCE_LEGACY_MONITOR.get()).kind();
        final MonitorKind advanced = ((MonitorBlock) ComputingModule.QUINCE_ADVANCED_MONITOR.get()).kind();
        helper.assertTrue(legacy == MonitorKind.QUINCE_LEGACY && !legacy.flat() && legacy.tubeSounds(),
                "the Legacy's is a tube");
        helper.assertTrue(advanced == MonitorKind.QUINCE_ADVANCED && advanced.flat()
                && advanced.era() == HardwareEra.ADVANCED, "the Advanced's a flat panel of its era");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void quinceCraftingComputer_takesItsOwnBoardAndCraftsWithFourCards(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.setBlock(AT, ComputingModule.TRANSITION_RUSSET_PRO_CRAFTING_COMPUTER.get());
        world.setBlock(BESIDE, ComputingModule.TRANSITION_CRAFTING_COMPUTER.get());
        final CraftingComputerBlockEntity pro = world.blockEntity(AT, CraftingComputerBlockEntity.class);
        final CraftingComputerBlockEntity common = world.blockEntity(BESIDE, CraftingComputerBlockEntity.class);
        final ComputerHardwareLayout map = pro.hardwareLayout();
        final Item board = QuinceItems.BOARD_CRAFTING_PRO_2006.get();
        helper.assertTrue(pro.isValidForSlot(map.motherboardSlot(), new ItemStack(board)),
                "the Russet Pro Crafting Computer takes its own logic board");
        helper.assertFalse(pro.isValidForSlot(map.motherboardSlot(), new ItemStack(QuinceItems.BOARD_PRO_2006.get())),
                "and not the Russet Pro's");
        helper.assertFalse(common.isValidForSlot(common.hardwareLayout().motherboardSlot(), new ItemStack(board)),
                "and its board goes in no other Crafting Computer");
        helper.assertValueEqual(map.bayCount(), 0, "its closed case has no bay");
        final ItemStackHandler hardware = pro.getHardware();
        hardware.setStackInSlot(map.motherboardSlot(), new ItemStack(board));
        hardware.setStackInSlot(map.psuSlot(), new ItemStack(EraParts.psuFor(HardwareEra.TRANSITION)));
        hardware.setStackInSlot(map.cpuSlot(0), new ItemStack(EraParts.cpuFor(board)));
        hardware.setStackInSlot(map.ramSlot(0), new ItemStack(EraParts.ramFor(board)));
        hardware.setStackInSlot(map.coolerStart(), new ItemStack(QuinceItems.HEAT_SINK_PRO_2006.get()));
        hardware.setStackInSlot(map.diskStart(), new ItemStack(ComputingModule.disk(StorageTier.SSD, DiskSize.GB_500)));
        for (int k = 0; k < map.pcieCount(); k++) {
            hardware.setStackInSlot(map.pcieStart() + k, new ItemStack(ComputingModule.CRAFTING_CARD_T2.get()));
        }
        pro.installOs(TestWorldBuilder.LEGACY_DESKTOP_OS);
        pro.togglePower();
        final CraftingCardSpec card = (CraftingCardSpec) HardwareRegistry.card(
                new ItemStack(ComputingModule.CRAFTING_CARD_T2.get()));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(pro.canCraft(), "built whole, it crafts");
                    helper.assertValueEqual(pro.craftingThreads(), CRAFTING_CARDS * card.threads(),
                            "with all four of its Crafting Cards");
                    helper.assertValueEqual(pro.interfaceBudget(), CRAFTING_CARDS * card.interfaces(),
                            "each driving its Crafting Interfaces");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void quinceCraftingComputers_wearTheirMachinesCases(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.setBlock(AT, ComputingModule.RUSSET_STUDIO_CRAFTING_COMPUTER.get());
        final CraftingComputerBlockEntity studio = world.blockEntity(AT, CraftingComputerBlockEntity.class);
        final ComputerHardwareLayout map = studio.hardwareLayout();
        helper.assertTrue(studio.isValidForSlot(map.motherboardSlot(),
                new ItemStack(QuinceItems.BOARD_CRAFTING_STUDIO.get())), "the Studio's takes its own board");
        helper.assertFalse(studio.isValidForSlot(map.motherboardSlot(),
                new ItemStack(QuinceItems.BOARD_RUSSET_STUDIO.get())), "and not the Russet Studio's");
        helper.assertValueEqual(map.pcieCount(), CRAFTING_CARDS, "with room for four Crafting Cards");
        final QuinceCraftingComputerBlock block = ComputingModule.RUSSET_STUDIO_CRAFTING_COMPUTER.get();
        final QuinceCraftingComputerBlock tower = ComputingModule.RUSSET_PRO_CRAFTING_COMPUTER.get();
        helper.assertValueEqual(block.caseModel(), QuinceMachines.RUSSET_STUDIO.model(), "in the Studio's case");
        helper.assertValueEqual(tower.caseModel(), QuinceMachines.RUSSET_PRO_STANDARD.model(),
                "and the Russet Pro's in the Russet Pro's");
        final BlockState north = block.defaultBlockState();
        final Connection peripheral = PeripheralLine.of(HardwareEra.ADVANCED);
        final Connection crafting = DataLines.of(new DataLink(DataLine.CRAFTING, HardwareEra.ADVANCED));
        helper.assertTrue(block.ports().accepts(north, Direction.SOUTH, peripheral), "the Studio's peripherals behind");
        helper.assertFalse(block.ports().accepts(north, Direction.EAST, peripheral), "never on its side");
        helper.assertTrue(block.ports().accepts(north, Direction.EAST, crafting),
                "but the crafting cable on any face, as on every Crafting Computer");
        helper.succeed();
    }

    /* Places {@code block} at {@code at}, its front to the north, and gives back its entity. */
    private static PersonalComputerBlockEntity place(final GameTestHelper helper, final BlockPos at,
                                                     final Block block) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.setBlock(at, block);
        return world.blockEntity(at, PersonalComputerBlockEntity.class);
    }

    /*
     * A machine on {@code board} with only a supply: a board and a supply, and nothing that makes a computer. Each part
     * goes in the slot the machine's own map has for it, a Quince case having no bays to count.
     */
    private static void boardAndSupply(final PersonalComputerBlockEntity machine, final Item board, final Era era) {
        final ItemStackHandler hardware = machine.getHardware();
        final ComputerHardwareLayout map = machine.hardwareLayout();
        hardware.setStackInSlot(map.motherboardSlot(), new ItemStack(board));
        hardware.setStackInSlot(map.psuSlot(), new ItemStack(EraParts.psuFor(era)));
    }

    /* A machine built whole on {@code board}, from its era's parts, a system on its disk, switched off. */
    private static PersonalComputerBlockEntity built(final GameTestHelper helper, final BlockPos at, final Block block,
                                                     final Item board, final Era era) {
        final PersonalComputerBlockEntity machine = place(helper, at, block);
        boardAndSupply(machine, board, era);
        final ItemStackHandler hardware = machine.getHardware();
        final ComputerHardwareLayout map = machine.hardwareLayout();
        hardware.setStackInSlot(map.cpuSlot(0), new ItemStack(EraParts.cpuFor(board)));
        hardware.setStackInSlot(map.ramSlot(0), new ItemStack(EraParts.ramFor(board)));
        hardware.setStackInSlot(map.coolerStart(), new ItemStack(CoolingItems.TRANSITION_STOCK_COOLER.get()));
        hardware.setStackInSlot(map.diskStart(), new ItemStack(ComputingModule.disk(StorageTier.SSD, DiskSize.GB_500)));
        machine.installOs(TestWorldBuilder.LEGACY_DESKTOP_OS);
        return machine;
    }

    private static OsDef system(final String name) {
        return OsRegistry.getOs(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, name));
    }

    /** The item tag of a shelf of the mod's creative tabs. */
    private static TagKey<Item> shelf(final Shelf shelf) {
        return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, shelf.tag()));
    }
}
