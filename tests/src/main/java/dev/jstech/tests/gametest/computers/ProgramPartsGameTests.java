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
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.computers.engine.NetworkEngines;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.os.fs.ProgramFilesProjection;
import dev.jstech.computers.os.install.PartSetup;
import dev.jstech.computers.os.media.MediaItem;
import dev.jstech.computers.os.media.MediaKind;
import dev.jstech.computers.os.media.MediaReaderBlockEntity;
import dev.jstech.computers.os.parts.InstalledCopy;
import dev.jstech.computers.os.parts.ProgramParts;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliCommands;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wan.WanMode;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import dev.jstech.tests.testkit.computers.WanFixtures;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Programs that come in parts (computers/docs/design/programs.md): what a setup puts in and leaves out from the
 * prompt, what it adds to and takes from a program that is there, what that weighs on the disk and lays in its folder,
 * and what each program refuses for want of the part that does it.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ProgramPartsGameTests {

    private static final String ARENA = "empty";
    private static final String WIDE_ARENA = "wan";
    private static final int SETTLE = 8;
    private static final int ROWS = 64;
    private static final int COLUMNS = 80;
    private static final BlockPos MACHINE = new BlockPos(2, 2, 2);

    private ProgramPartsGameTests() {
    }

    /** A setup told to be quiet leaves out what is optional, and run again it adds one part and takes another. */
    @GameTest(template = ARENA, timeoutTicks = 4000)
    public static void setup_atThePromptPutsInAndTakesOutParts(final GameTestHelper helper) {
        final MainframeBlockEntity machine = machineWith(helper, "frames_xp", ProgramParts.AUTODECK);
        final int[] weighed = new int[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final String listed = setup(helper, machine, "/?");
                    helper.assertTrue(listed.contains(ProgramParts.ASSIST) && listed.contains(ProgramParts.SAMPLES),
                            "/? lists the parts: " + listed);
                    final String wrong = setup(helper, machine, "/ADD:wheels");
                    helper.assertTrue(machine.console().setup() == null && wrong.contains(ProgramParts.BLOCKS),
                            "a part it does not have starts nothing: " + wrong);
                    setup(helper, machine, "/S");
                    helper.assertTrue(machine.console().setup() != null, "the setup is under way");
                })
                .thenWaitUntil(() -> done(helper, machine))
                .thenExecute(() -> {
                    parts(helper, machine, ProgramParts.usual(ProgramParts.AUTODECK));
                    weighed[0] = machine.console().programsMb();
                    helper.assertTrue(weighed[0] == ProgramParts.sizeMb(ProgramParts.AUTODECK,
                            ProgramParts.usual(ProgramParts.AUTODECK)), "it weighs its parts: " + weighed[0]);
                    helper.assertTrue(reads(helper, machine, "Samples/Tower.adk"), "the drawings to start from are there");
                    setup(helper, machine, "/ADD:assist", "/REMOVE:samples");
                })
                .thenWaitUntil(() -> done(helper, machine))
                .thenExecute(() -> {
                    parts(helper, machine, Set.of("program", ProgramParts.BLOCKS, ProgramParts.ASSIST));
                    helper.assertFalse(reads(helper, machine, "Samples/Tower.adk"), "and gone with their part");
                    helper.assertTrue(setup(helper, machine).contains("already installed"),
                            "run with nothing said, a program that is there is already installed");
                })
                .thenSucceed();
    }

    /** The IQL Server set up without views and procedures refuses them by name, and with them keeps one. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void iqlServer_withoutViewsRefusesThem(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = network(helper, ResourceLocation.parse(ProgramParts.IQL_SERVER));
        helper.startSequence()
                .thenWaitUntil(() -> stocked(helper, net))
                .thenExecute(() -> {
                    leaveOut(net.mainframe(), ProgramParts.IQL_SERVER, ProgramParts.VIEWS);
                    final IqlEngine.Outcome view = query(helper, net,
                            "CREATE VIEW logs AS QUERY * FROM items WHERE item LIKE '%log%'");
                    helper.assertTrue(!view.ok() && view.message().contains("Run the setup of"),
                            "no view is kept, and it says which part would: " + view.message());
                    helper.assertTrue(query(helper, net, "QUERY item FROM items").ok(), "queries are answered all the same");
                    leaveOut(net.mainframe(), ProgramParts.IQL_SERVER);
                    final IqlEngine.Outcome kept = query(helper, net,
                            "CREATE VIEW logs AS QUERY * FROM items WHERE item LIKE '%log%'");
                    helper.assertTrue(kept.ok(), "with the part, it is: " + kept.message());
                })
                .thenSucceed();
    }

    /** The Prophet Database without Advanced Queuing keeps no queue. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void prophet_withoutAnOptionRefusesIt(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = network(helper, NetworkEngines.PROPHET_DATABASE.program());
        helper.startSequence()
                .thenWaitUntil(() -> stocked(helper, net))
                .thenExecute(() -> {
                    leaveOut(net.mainframe(), ProgramParts.PROPHET_DATABASE, ProgramParts.QUEUING);
                    final IqlEngine.Outcome queue = query(helper, net, "CREATE QUEUE orders");
                    helper.assertTrue(!queue.ok() && queue.message().contains("Run the setup of"),
                            "no queue is made, and it says why: " + queue.message());
                    leaveOut(net.mainframe(), ProgramParts.PROPHET_DATABASE);
                    helper.assertTrue(query(helper, net, "CREATE QUEUE orders").ok(), "with the option, it is");
                })
                .thenSucceed();
    }

    /** A line between two networks stays down until BorderLink has Federation at both of its ends. */
    @GameTest(template = WIDE_ARENA, timeoutTicks = 400)
    public static void borderLink_withoutFederationKeepsTheLineDown(final GameTestHelper helper) {
        WanFixtures.nearMainframe(helper);
        final WanGatewayBlockEntity near = WanFixtures.nearGateway(helper);
        WanFixtures.farMainframe(helper);
        final WanGatewayBlockEntity far = WanFixtures.farGateway(helper);
        leaveOut(far, ProgramParts.BORDERLINK, ProgramParts.FEDERATION, ProgramParts.RELAY);
        WanFixtures.line(helper);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(near.links().unfederated(WanFixtures.NEAR_PORT)
                        && far.links().unfederated(WanFixtures.FAR_PORT), "both ends say what is missing"))
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertFalse(near.links().mode(WanFixtures.NEAR_PORT) == WanMode.FEDERATION,
                            "and nothing is joined");
                    leaveOut(far, ProgramParts.BORDERLINK, ProgramParts.RELAY);
                })
                .thenWaitUntil(() -> helper.assertTrue(near.links().mode(WanFixtures.NEAR_PORT)
                        == WanMode.FEDERATION, "with the part at each end the two federate"))
                .thenSucceed();
    }

    /* A Mainframe on that system with a floppy drive beside it, and that program's setup in the drive. */
    private static MainframeBlockEntity machineWith(final GameTestHelper helper, final String system,
                                                    final String program) {
        helper.setBlock(MACHINE, ComputingModule.MAINFRAME.get());
        if (!(helper.getBlockEntity(MACHINE) instanceof MainframeBlockEntity mainframe)) {
            throw new IllegalStateException("no Mainframe at " + MACHINE);
        }
        final ItemStackHandler inv = mainframe.getInventory();
        inv.setStackInSlot(MainframeBlockEntity.MOTHERBOARD_SLOT,
                new ItemStack(ComputingModule.MOTHERBOARD_MTX_S_2011.get()));
        inv.setStackInSlot(MainframeBlockEntity.CPU_SLOTS_START, new ItemStack(ComputingModule.CPU_SERVO_2620.get()));
        inv.setStackInSlot(MainframeBlockEntity.RAM_SLOTS_START, new ItemStack(ComputingModule.RAM_DDR3_8192.get()));
        inv.setStackInSlot(MainframeBlockEntity.PSU_SLOT, new ItemStack(ComputingModule.PSU_650G.get()));
        inv.setStackInSlot(MainframeBlockEntity.DISK_SLOTS_START,
                new ItemStack(ComputingModule.disk(StorageTier.HDD, DiskSize.GB_500)));
        inv.setStackInSlot(MainframeBlockEntity.GPU_SLOTS_START, new ItemStack(ComputingModule.GPU_HD_7970.get()));
        mainframe.togglePower();
        if (!mainframe.installOs(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, system))) {
            throw new IllegalStateException("could not install " + system);
        }
        helper.setBlock(MACHINE.east(), ComputingModule.FLOPPY_DRIVE.get());
        if (!(helper.getBlockEntity(MACHINE.east()) instanceof MediaReaderBlockEntity reader)) {
            throw new IllegalStateException("no floppy drive");
        }
        final ItemStack floppy = new ItemStack(ComputingModule.FLOPPY_DISK.get());
        MediaItem.setKind(floppy, MediaKind.PROGRAM_INSTALL);
        MediaItem.setPayload(floppy, ResourceLocation.parse(program));
        reader.mediaSlot().setStackInSlot(0, floppy);
        return mainframe;
    }

    /* What the disc's setup says when it is run at the prompt with those words after it. */
    private static String setup(final GameTestHelper helper, final MainframeBlockEntity machine,
                                final String... words) {
        final ServerCliComputer cli = new ServerCliComputer(machine, helper.getLevel());
        final char letter = cli.mounts().stream().filter(mount -> mount.drive() != 'C').findFirst().orElseThrow()
                .drive();
        return String.join("\n", CliCommands.shellFor(cli, COLUMNS)
                .run((letter + ":\\SETUP " + String.join(" ", words)).strip(), cli).lines().stream()
                .map(CliLine::text).toList());
    }

    private static void done(final GameTestHelper helper, final MainframeBlockEntity machine) {
        helper.assertTrue(machine.console().setup() == null
                && machine.console().isInstalled(ProgramParts.AUTODECK), "the setup has ended");
    }

    private static void parts(final GameTestHelper helper, final MainframeBlockEntity machine,
                              final Set<String> wanted) {
        final Set<String> there = PartSetup.present(machine.console(), ProgramParts.AUTODECK);
        helper.assertTrue(there.equals(wanted), "it has " + wanted + ", not " + there);
    }

    private static boolean reads(final GameTestHelper helper, final MainframeBlockEntity machine,
                                 final String name) {
        final String folder = ProgramFilesProjection.folderOf(machine, Programs.get(Programs.AUTODECK));
        return new ServerCliComputer(machine, helper.getLevel()).readFile("C:/" + folder + "/" + name).ok();
    }

    /* The machine's copy of the program, set up with every part but these. */
    private static void leaveOut(final AbstractComputerBlockEntity machine, final String program,
                                 final String... parts) {
        // A setup writes both down: the program, and how it was set up.
        machine.console().install(program);
        machine.console().keepCopy(program, new InstalledCopy(Set.of(parts), "", 0));
    }

    /* A crafting network with that engine, and eight logs in its server. */
    private static TestWorldBuilder.CraftingNetwork network(final GameTestHelper helper,
                                                            final ResourceLocation engine) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        helper.runAfterDelay(SETTLE * 2, () -> {
            net.mainframe().installEngine(engine);
            net.mainframe().activateEngine(engine);
            net.seed(Items.OAK_LOG, SETTLE);
        });
        return net;
    }

    private static void stocked(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net) {
        helper.assertTrue(net.mainframe().runningEngine() != null && net.mainframe().networkIndex().snapshot()
                .getOrDefault(StorageKey.of(Items.OAK_LOG), 0L) == SETTLE, "the network indexes the logs");
    }

    private static IqlEngine.Outcome query(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork net,
                                           final String statement) {
        return net.mainframe().networkOperations().query(
                IqlEngine.viewOf(new ServerCliComputer(net.cc(), helper.getLevel())), statement, ROWS);
    }
}
