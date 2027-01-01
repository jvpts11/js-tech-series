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
import dev.jstech.computers.blockentity.AbstractSmallComputerBlockEntity;
import dev.jstech.computers.blockentity.ComputerHardwareLayout;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.ServerRouterBlockEntity;
import dev.jstech.computers.chain.machine.ChainMachine;
import dev.jstech.computers.chain.machine.ChainMachineBlockEntity;
import dev.jstech.computers.chain.machine.ChainMachineBlocks;
import dev.jstech.computers.chain.machine.ChainMachines;
import dev.jstech.computers.engine.NetworkEngines;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.MachinePorts;
import dev.jstech.computers.menu.PersonalComputerMenu;
import dev.jstech.computers.mirror.MirrorDisk;
import dev.jstech.computers.mirror.MirrorRepositories;
import dev.jstech.computers.mirror.MirrorServers;
import dev.jstech.computers.os.media.MediaItem;
import dev.jstech.computers.portable.PortablePicture;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.RenamedPrograms;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.core.machine.MachineStructure;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.persistence.NetworkRegistry;
import dev.jstech.core.text.Text;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NetworkUuidState;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.ChainMachineSite;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestSequence;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * A world saved by 0.6.9a, opened today: what it says in the words of then is read, and what stood goes on standing.
 * Each test writes a save as that version wrote it and reads it back.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class OldWorldGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos WHERE = new BlockPos(3, 2, 3);
    /* Past the first look an old Mirror takes, once the Mainframe runs its network. */
    private static final int MIRROR_WAIT = 400;

    private OldWorldGameTests() {
    }

    /** Any seat of the board took any card then: a second graphics card sits in what is a slot of one lane today. */
    @GameTest(template = ARENA)
    public static void computerWithACardInAnotherSeat_goesOnRunning(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(WHERE);
        final int second = pc.hardwareLayout().pcieStart() + 1;
        pc.getHardware().setStackInSlot(second, new ItemStack(HardwareItems.GPU_VERTEX_GTX_750_TI.get()));
        helper.assertFalse(works(pc), "today's rules have no place for the card there");

        load(helper, pc, beforeRules(helper, pc));

        helper.assertTrue(works(pc), "one that held it before starts all the same: " + problems(pc));
        helper.assertTrue(pc.currentBuild().gpus().size() == 2, "with both cards at work");
        pc.getHardware().setStackInSlot(second, ItemStack.EMPTY);
        helper.assertTrue(works(pc), "and with the card taken out");
        load(helper, pc, pc.saveWithFullMetadata(helper.getLevel().registryAccess()));
        helper.assertTrue(works(pc), "after a save of today too");
        helper.succeed();
    }

    /** A Personal Computer took a workstation's two-socket board then: it keeps it, and its window shows both rows. */
    @GameTest(template = ARENA)
    public static void computerOnAWorkstationBoard_goesOnRunning(final GameTestHelper helper) {
        helper.setBlock(WHERE, ComputingModule.PERSONAL_COMPUTER.get());
        final PersonalComputerBlockEntity pc = (PersonalComputerBlockEntity) helper.getBlockEntity(WHERE);
        fillWorkstation(pc);
        helper.assertTrue(pc.currentBuild() == null && pc.seatsRefusedBoard(), "its case takes no such board today");

        load(helper, pc, beforeRules(helper, pc));

        helper.assertTrue(works(pc) && pc.currentBuild().cpus().size() == 2, "it runs on it, both processors");
        helper.assertFalse(pc.seatsRefusedBoard(), "and nothing says it will not");
        helper.assertTrue(pc.keepsSecondRow(), "its window shows the second row");
        final PersonalComputerMenu menu = new PersonalComputerMenu(0,
                helper.makeMockPlayer(GameType.SURVIVAL).getInventory(), pc);
        final int hidden = pc.hardwareLayout().cpuSlot(1);
        helper.assertTrue(menu.secondRow() && menu.slots.stream().anyMatch(slot -> slot.getSlotIndex() == hidden
                && ItemStack.matches(slot.getItem(), pc.getHardware().getStackInSlot(hidden))),
                "with the second processor in it");
        pc.getHardware().setStackInSlot(pc.hardwareLayout().motherboardSlot(), ItemStack.EMPTY);
        pc.getHardware().setStackInSlot(pc.hardwareLayout().motherboardSlot(),
                new ItemStack(HardwareItems.MOTHERBOARD_EATX_STANDARD_DUAL_2011.get()));
        helper.assertTrue(pc.seatsRefusedBoard(), "out of it, the board does not go back in");
        helper.assertTrue(pc.keepsSecondRow(), "and what is still in the second row can be reached");
        helper.succeed();
    }

    /** Every graphics card lit a monitor then, the compute cards too. */
    @GameTest(template = ARENA)
    public static void computerWithAComputeCardAlone_keepsItsPicture(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(WHERE);
        final Item compute = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("jsc",
                "gpu_tessera_k40"));
        pc.getHardware().setStackInSlot(pc.hardwareLayout().pcieStart(), new ItemStack(compute));
        final int today = MachinePorts.videoOutputs(pc.currentBuild());

        load(helper, pc, beforeRules(helper, pc));

        helper.assertTrue(MachinePorts.videoOutputs(pc.currentBuild()) > today, "the card lights a monitor there");
        helper.succeed();
    }

    /** The parts of one packed as an item are judged the same way when it is put down again. */
    @GameTest(template = ARENA)
    public static void packedComputerOnAWorkstationBoard_runsWherePlaced(final GameTestHelper helper) {
        helper.setBlock(WHERE, ComputingModule.PERSONAL_COMPUTER.get());
        final PersonalComputerBlockEntity pc = (PersonalComputerBlockEntity) helper.getBlockEntity(WHERE);
        fillWorkstation(pc);
        final ItemStack packed = new ItemStack(ComputingModule.PERSONAL_COMPUTER.get());
        packed.applyComponents(pc.collectComponents());
        helper.setBlock(WHERE.east(2), ComputingModule.PERSONAL_COMPUTER.get());
        final PersonalComputerBlockEntity placed = (PersonalComputerBlockEntity) helper.getBlockEntity(WHERE.east(2));
        placed.applyComponentsFromItemStack(packed);
        helper.assertTrue(works(placed), "it runs on the board it was built on");
        helper.succeed();
    }

    /** The input of a Server Router was its back; the backbone's cable is still there. */
    @GameTest(template = ARENA)
    public static void serverRouter_turnsRoundOnce(final GameTestHelper helper) {
        helper.setBlock(WHERE, ComputingModule.SERVER_ROUTER.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.EAST));
        final BlockEntity router = helper.getBlockEntity(WHERE);
        final CompoundTag saved = router.saveWithFullMetadata(helper.getLevel().registryAccess());
        saved.remove("InputInFront");
        load(helper, router, saved);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertBlockProperty(WHERE, HorizontalDirectionalBlock.FACING,
                        Direction.WEST))
                .thenExecute(() -> {
                    final ServerRouterBlockEntity turned = (ServerRouterBlockEntity) helper.getBlockEntity(WHERE);
                    load(helper, turned, turned.saveWithFullMetadata(helper.getLevel().registryAccess()));
                })
                .thenIdle(5)
                .thenExecute(() -> helper.assertBlockProperty(WHERE, HorizontalDirectionalBlock.FACING,
                        Direction.WEST))
                .thenSucceed();
    }

    /** A Deposition Chamber had a third sputter chamber where its Gas Inlet is today. */
    @GameTest(template = ARENA)
    public static void depositionChamber_standsAsItWasBuilt(final GameTestHelper helper) {
        final ChainMachine chamber = ChainMachineSite.machine("deposition_chamber");
        final BlockPos terminal = ChainMachineSite.build(helper, chamber);
        final Block sputter = helper.getBlockState(ChainMachineSite.place(chamber,
                "deposition_chamber_sputter_chamber")).getBlock();
        helper.setBlock(ChainMachineSite.place(chamber, "gas_inlet"), sputter);
        helper.assertTrue(ChainMachineSite.stands(helper, chamber, terminal), "it stands whole with it");
        helper.succeed();
    }

    /** Some machines drew no port then, or not their inlet: a pipe met it on any side, and the line has to go on. */
    @GameTest(template = ARENA, timeoutTicks = 2_000)
    public static void machinesOfPortsOnceOpen_goOnMeetingPipesOnEverySide(final GameTestHelper helper) {
        final GameTestSequence sequence = helper.startSequence();
        for (final ChainMachine machine : ChainMachines.all()) {
            if (ChainMachines.openOnce(machine).isEmpty()) {
                continue;
            }
            final BlockPos terminal = ChainMachineSite.lay(machine, ChainMachineSite.CORNER, (at, state) -> { });
            sequence.thenExecute(() -> ChainMachineSite.build(helper, machine))
                    .thenWaitUntil(() -> helper.assertTrue(ChainMachineSite.machineAt(helper, terminal).formed(),
                            machine.id() + " stands"))
                    .thenExecute(() -> {
                        final ChainMachineBlockEntity built = ChainMachineSite.machineAt(helper, terminal);
                        helper.assertFalse(meetsOnEverySide(helper, built), "one of today is joined where it shows: "
                                + machine.id());
                        final CompoundTag saved = built.saveWithFullMetadata(helper.getLevel().registryAccess());
                        load(helper, built, saved);
                        helper.assertFalse(meetsOnEverySide(helper, built), "after its save too: " + machine.id());
                        saved.remove("FacedPorts");
                        load(helper, built, saved);
                        load(helper, built, built.saveWithFullMetadata(helper.getLevel().registryAccess()));
                        helper.assertTrue(meetsOnEverySide(helper, built), "one of then is on every side of them, and "
                                + "is still once saved today: " + machine.id());
                        ChainMachineSite.clear(helper);
                    })
                    .thenIdle(2);
        }
        sequence.thenSucceed();
    }

    /** The Mirror was the Mainframe's own, with the players' packages in it: it becomes a Mirror Server there. */
    @GameTest(template = ARENA, timeoutTicks = MIRROR_WAIT)
    public static void mainframesMirror_becomesAServerWithEveryPackage(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = TestWorldBuilder.forGameTest(helper).placeMainframeWithSystem(WHERE,
                ResourceLocation.fromNamespaceAndPath("jsc", "ubuntu"));
        final CompoundTag saved = mainframe.saveWithFullMetadata(helper.getLevel().registryAccess());
        saved.putBoolean("MirrorInstalled", true);
        final CompoundTag shelf = new CompoundTag();
        shelf.putString("orecount", "SGPACK 1\nname orecount\nversion 2.1.0\nhouse alex\nabout Counts ores\n");
        shelf.putString("lamps", "x".repeat(40_000));
        saved.put("MirrorShelf", shelf);
        load(helper, mainframe, saved);
        final CompoundTag again = mainframe.saveWithFullMetadata(helper.getLevel().registryAccess());
        helper.assertTrue(again.getCompound("MirrorShelf").getAllKeys().size() == 2 && again.getBoolean(
                "MirrorInstalled"), "a save before it has moved keeps all of it");
        helper.succeedWhen(() -> {
            helper.assertTrue(MirrorServers.serves(mainframe), "the Mainframe is a Mirror Server");
            final ServerCliComputer shell = new ServerCliComputer(mainframe, helper.getLevel());
            final Map<String, String> packages = MirrorDisk.playerPackages(shell);
            helper.assertTrue(packages.keySet().containsAll(shelf.getAllKeys()), "with the players' packages: "
                    + packages.keySet());
            helper.assertTrue("x".repeat(40_000).equals(packages.get("lamps")), "each of them whole");
            helper.assertTrue(MirrorDisk.held(shell, MirrorRepositories.DEBIAN).size()
                    == MirrorRepositories.catalogue(MirrorRepositories.DEBIAN).size(), "and what the old one served");
            final CompoundTag moved = mainframe.saveWithFullMetadata(helper.getLevel().registryAccess());
            helper.assertFalse(moved.contains("MirrorShelf") || moved.contains("MirrorInstalled"),
                    "the old one is over once it has moved");
        });
    }

    /** With no system to run a server on, what the players published waits in the Mainframe. */
    @GameTest(template = ARENA, timeoutTicks = MIRROR_WAIT)
    public static void mainframesMirror_waitsWhereNothingCanHoldIt(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = TestWorldBuilder.forGameTest(helper).placeRunningMainframe(WHERE);
        final CompoundTag saved = mainframe.saveWithFullMetadata(helper.getLevel().registryAccess());
        final CompoundTag shelf = new CompoundTag();
        shelf.putString("orecount", "anything");
        saved.put("MirrorShelf", shelf);
        load(helper, mainframe, saved);
        helper.startSequence().thenIdle(MIRROR_WAIT - 100).thenExecute(() -> {
            final CompoundTag still = mainframe.saveWithFullMetadata(helper.getLevel().registryAccess());
            helper.assertTrue("anything".equals(still.getCompound("MirrorShelf").getString("orecount")),
                    "it is saved with the Mainframe every time");
        }).thenSucceed();
    }

    /** The engine that kept declared states had another's name then. */
    @GameTest(template = ARENA)
    public static void statesDeclaredOnYourIql_goOnWithTheProphetDatabase(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = TestWorldBuilder.forGameTest(helper).placeRunningMainframe(WHERE);
        final ResourceLocation youriql = NetworkEngines.PROPHET_YOURIQL.program();
        final ResourceLocation prophet = NetworkEngines.PROPHET_DATABASE.program();
        mainframe.installEngine(youriql);
        mainframe.activateEngine(youriql);
        final CompoundTag saved = mainframe.saveWithFullMetadata(helper.getLevel().registryAccess());
        final CompoundTag states = new CompoundTag();
        final ListTag keeps = new ListTag();
        final CompoundTag keep = new CompoundTag();
        keep.putString("Name", "iron");
        keeps.add(keep);
        states.put("Keeps", keeps);
        final CompoundTag data = new CompoundTag();
        data.put(youriql.toString(), states);
        saved.put("EngineData", data);
        load(helper, mainframe, saved);
        helper.assertTrue(mainframe.installedEngines().containsKey(prophet) && prophet.equals(mainframe.activeEngine()),
                "the network runs the engine that holds states: " + mainframe.activeEngine());
        helper.succeed();
    }

    /** Programs saved under a name they go by no more are the ones they are today, on a disk and on a disc. */
    @GameTest(template = ARENA)
    public static void renamedPrograms_areReadUnderTodaysNames(final GameTestHelper helper) {
        final CompoundTag tag = new CompoundTag();
        final ListTag installed = new ListTag();
        installed.add(StringTag.valueOf("jsc:mirror"));
        installed.add(StringTag.valueOf("jsc:expedition"));
        tag.put("Installed", installed);
        final ComputerConsoleState console = new ComputerConsoleState();
        console.load(tag);
        helper.assertTrue(console.isInstalled("jsc:mirror_server") && console.isInstalled("jsc:safaro"),
                "installed: " + console.installed());
        final ResourceLocation mirror = ResourceLocation.fromNamespaceAndPath("jsc", "mirror");
        helper.assertTrue(RenamedPrograms.today(mirror).getPath().equals("mirror_server"), "and by id");
        final ItemStack disc = new ItemStack(BuiltInRegistries.ITEM.stream().filter(MediaItem.class::isInstance)
                .findFirst().orElseThrow());
        disc.set(ComputingComponents.MEDIA_PAYLOAD.get(), mirror);
        final Tag written = disc.save(helper.getLevel().registryAccess());
        final ItemStack read = ItemStack.parse(helper.getLevel().registryAccess(), written).orElseThrow();
        helper.assertTrue(MirrorServers.PROGRAM.equals(read.get(ComputingComponents.MEDIA_PAYLOAD.get())),
                "the disc installs the Mirror Server");
        helper.succeed();
    }

    /** Two networks could share a name then: one keeps it, and a name whose network is gone is free. */
    @GameTest(template = ARENA)
    public static void networksOfOneName_areToldApart(final GameTestHelper helper) {
        final MinecraftServer server = helper.getLevel().getServer();
        final String name = "Old Base " + UUID.randomUUID().toString().substring(0, 6);
        final NetworkUuid first = new NetworkUuid(new UUID(1L, 1L));
        final NetworkUuid second = new NetworkUuid(new UUID(2L, 2L));
        final NetworkUuid gone = new NetworkUuid(new UUID(3L, 3L));
        NetworkNames.NAMES.update(server, names -> {
            final Map<NetworkUuid, String> out = new HashMap<>(names);
            out.put(first, name);
            out.put(second, name.toLowerCase(Locale.ROOT));
            out.put(gone, "Gone " + name);
            return Map.copyOf(out);
        });
        NetworkRegistry.setNetworkState(helper.getLevel(), first, NetworkUuidState.ACTIVE);
        NetworkRegistry.setNetworkState(helper.getLevel(), second, NetworkUuidState.ACTIVE);
        final Map<NetworkUuid, String> renamed = NetworkNames.tellApart(server);
        final boolean apart = renamed.keySet().equals(Set.of(second)) && renamed.get(second).endsWith(" 2")
                && NetworkNames.of(server, first).orElse("").equals(name);
        final boolean free = !NetworkNames.name(server, first, "Gone " + name).refused();
        for (final NetworkUuid each : new NetworkUuid[] {first, second, gone}) {
            NetworkNames.forget(server, each);
            NetworkRegistry.removeNetwork(helper.getLevel(), each);
        }
        helper.assertTrue(apart, "one is called something else: " + renamed);
        helper.assertTrue(free, "a name nobody runs a network under is taken");
        helper.succeed();
    }

    /** A picture was saved with the day it was taken and no more. */
    @GameTest(template = ARENA)
    public static void picture_keepsTheDayItWasTaken(final GameTestHelper helper) {
        final CompoundTag tag = new CompoundTag();
        tag.putInt("Number", 4);
        tag.putString("Hash", "a".repeat(64));
        tag.putString("Format", "png");
        tag.putLong("Bytes", 1_000L);
        tag.putInt("Width", 640);
        tag.putInt("Height", 480);
        tag.putLong("Day", 57L);
        final PortablePicture picture = PortablePicture.read(tag);
        helper.assertTrue(picture != null && picture.take().taken() == 57L * 24_000L, "taken on day 57: " + picture);
        helper.succeed();
    }

    private static boolean works(final AbstractSmallComputerBlockEntity computer) {
        final ComputerBuild build = computer.currentBuild();
        return build != null && build.isPowered();
    }

    private static String problems(final AbstractSmallComputerBlockEntity computer) {
        final ComputerBuild build = computer.currentBuild();
        return build == null ? "no build" : build.validate().problems().stream().map(Text::english).toList().toString();
    }

    /* The save of {@code computer} as a version that had one rule for every seat wrote it. */
    private static CompoundTag beforeRules(final GameTestHelper helper, final BlockEntity computer) {
        final CompoundTag saved = computer.saveWithFullMetadata(helper.getLevel().registryAccess());
        saved.getCompound("Hardware").remove("Rules");
        return saved;
    }

    private static void load(final GameTestHelper helper, final BlockEntity into, final CompoundTag saved) {
        into.loadWithComponents(saved, helper.getLevel().registryAccess());
        into.setChanged();
    }

    /* Whether each of the machine's ports once open on every side meets a pipe on every side out of the machine. */
    private static boolean meetsOnEverySide(final GameTestHelper helper, final ChainMachineBlockEntity built) {
        final Set<Block> once = ChainMachines.openOnce(built.machine()).stream().map(letter ->
                ChainMachineBlocks.byId(built.machine().legend().get(letter)).get()).collect(Collectors.toSet());
        final ServerLevel level = helper.getLevel();
        final List<Long> parts = built.structure().structure().orElseThrow().parts();
        return built.structure().ports().stream().map(MachineStructure.PortAt::pos)
                .filter(port -> once.contains(level.getBlockState(port).getBlock()))
                .allMatch(port -> Arrays.stream(Direction.values())
                        .filter(side -> !parts.contains(port.relative(side).asLong())
                                && !port.relative(side).equals(built.getBlockPos()))
                        .allMatch(side -> built.portMeets(port, side)));
    }

    /* A workstation's two-socket board with everything it seats. */
    private static void fillWorkstation(final AbstractSmallComputerBlockEntity computer) {
        final ComputerHardwareLayout layout = computer.hardwareLayout();
        final ItemStackHandler hardware = computer.getHardware();
        hardware.setStackInSlot(layout.motherboardSlot(),
                new ItemStack(HardwareItems.MOTHERBOARD_EATX_STANDARD_DUAL_2011.get()));
        for (int i = 0; i < layout.cpuCount(); i++) {
            hardware.setStackInSlot(layout.cpuSlot(i), new ItemStack(HardwareItems.CPU_INTEGRA_SERVO_2609.get()));
        }
        for (int i = 0; i < layout.ramCount(); i++) {
            hardware.setStackInSlot(layout.ramSlot(i), new ItemStack(HardwareItems.RAM_DDR3_4096.get()));
        }
        hardware.setStackInSlot(layout.psuSlot(), new ItemStack(HardwareItems.PSU_500B.get()));
    }
}
