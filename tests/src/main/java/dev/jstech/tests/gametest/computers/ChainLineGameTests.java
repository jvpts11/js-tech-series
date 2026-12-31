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
import static dev.jstech.tests.testkit.computers.ChainMachineSite.place;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.CoolingItems;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.Notebooks;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.chain.ChainChips;
import dev.jstech.computers.chain.ChainParts;
import dev.jstech.computers.chain.ChipWafers;
import dev.jstech.computers.chain.machine.ChainMachine;
import dev.jstech.computers.chain.machine.ChainMachineBlockEntity;
import dev.jstech.computers.chain.machine.ChainMachines;
import dev.jstech.computers.chain.machine.ComputerKit;
import dev.jstech.computers.chain.machine.MaskWriting;
import dev.jstech.computers.chain.machine.Preinstalls;
import dev.jstech.computers.chain.machine.WaferMachineBlockEntity;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.operation.payload.DesktopFilesPayload;
import dev.jstech.computers.operation.payload.desktop.DesktopListings;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsDisks;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.fs.DiskFiles;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.FilesystemContents;
import dev.jstech.computers.os.fs.StoredFile;
import dev.jstech.computers.os.media.InstallerStacks;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.jstechseries.Element;
import dev.jstech.core.jstechseries.Elements;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.machine.ProcessingRecipe;
import dev.jstech.core.material.MatterState;
import dev.jstech.core.matter.IMatterHandler;
import dev.jstech.core.matter.MatterStack;
import dev.jstech.core.matter.MatterTank;
import dev.jstech.core.multiblock.PortKind;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.ServerStacks;
import dev.jstech.tests.testkit.computers.TestComputerEnergy;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * A chain that runs by itself never stops for good (computers/docs/design/survival.md): an inlet takes nothing its
 * machine has no use for, a machine on a wafer's heavy step is fed all it draws, a mask stands in the place of the
 * blank it was written on however many blanks there were, every step takes its machine's time, and what the Prebuilder
 * and the Preinstaller give out is as a player would have put it together.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ChainLineGameTests {

    private static final String ARENA = "empty";
    private static final String ENERGY = TestComputerEnergy.BATCH;
    private static final int SETTLE = 20;
    private static final int TICKS_A_SECOND = 20;
    /* A Vintage station's layer, the time a mask takes to write: twenty seconds. */
    private static final int LAYER = 400;
    /* A job that writes a system: its step and a second a hundred megabytes of Frames XP, with room to spare. */
    private static final int SYSTEM_JOB = 1_000;
    private static final long GAS = 1_000L;
    /* Ticks of a wafer's step past what the machine had stored, on a line that gives all it is asked. */
    private static final int STEADY = 100;
    private static final int FULL_SPEED = 100;
    private static final int BLANKS = 3;
    /* A file on a disk before the Preinstaller writes a system onto it. */
    private static final String KEPT = "kept.txt";
    private static final Pattern ITEM = Pattern.compile("\"(jsc:[a-z0-9_]+)\"");

    private ChainLineGameTests() {
    }

    /* The Air Separation Unit's rare gases share a line: helium in the station's one tank stopped it for good. */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void legacyStation_takesItsLasersGasAlone(final GameTestHelper helper) {
        final ChainMachine station = machine("lithography_legacy");
        final BlockPos terminal = formed(helper, station);
        final BlockPos inlet = helper.absolutePos(place(station, "gas_inlet"));
        helper.runAfterDelay(SETTLE, () -> {
            final ChainMachineBlockEntity at = machineAt(helper, terminal);
            final IMatterHandler gas = at.matterPort(PortKind.GAS_INPUT, inlet, null);
            helper.assertTrue(gas != null, "the inlet opens onto the station's gas");
            helper.assertTrue(gas.insert(new MatterStack(Elements.of(Element.HELIUM), GAS), true) == 0L,
                    "no recipe of it takes helium, so its inlet does not");
            helper.assertTrue(gas.insert(new MatterStack(Elements.of(Element.KRYPTON), GAS), true) > 0L,
                    "its laser's krypton goes in");
            // One an earlier version let helium into is freed of it as it loads.
            final MatterTank tank = at.matter().inputs(MatterState.GAS).getFirst();
            tank.set(new MatterStack(Elements.of(Element.HELIUM), GAS));
            at.onLoad();
            helper.assertTrue(tank.held().isEmpty(), "the helium goes into the air: " + tank.held());
            tank.set(new MatterStack(Elements.of(Element.KRYPTON), GAS));
            at.onLoad();
            helper.assertTrue(tank.held().isPresent(), "and the krypton stays");
            helper.succeed();
        });
    }

    /* An Advanced wafer has the etcher draw eight times its own watts; its entry took in twice them. */
    @GameTest(template = ARENA, timeoutTicks = 400, batch = ENERGY)
    public static void etcher_worksAnAdvancedWaferAtFullSpeed(final GameTestHelper helper) {
        final ChainMachine etcher = machine("plasma_etcher");
        final BlockPos terminal = formed(helper, etcher);
        final BlockPos entry = helper.absolutePos(place(etcher, "power_entry"));
        final int[] worked = new int[1];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(machineAt(helper, terminal).formed(), "the etcher forms"))
                .thenExecute(() -> {
                    final ChainMachineBlockEntity at = machineAt(helper, terminal);
                    at.getInventory().insertItem(0, new ItemStack(advancedMemory(ChipWafers.Step.EXPOSED)), false);
                    final List<MatterTank> gas = at.matter().inputs(MatterState.GAS);
                    gas.get(0).set(new MatterStack(Elements.of(Element.CHLORINE), GAS));
                    gas.get(1).set(new MatterStack(Elements.of(Element.ARGON), GAS));
                })
                .thenWaitUntil(() -> {
                    final ChainMachineBlockEntity at = machineAt(helper, terminal);
                    TestComputerEnergy.feed(at.energyClassPort(PortKind.ENERGY_INPUT, entry, null));
                    worked[0] += at.running() ? 1 : 0;
                    helper.assertTrue(worked[0] >= STEADY, "it works past what it had stored: " + worked[0]);
                })
                .thenExecute(() -> helper.assertTrue(machineAt(helper, terminal).speed() == FULL_SPEED,
                        "on a line that gives all it is asked, at full speed: "
                                + machineAt(helper, terminal).speed() + "%"))
                .thenSucceed();
    }

    /* The mask stayed in the output while blanks were left in its slot, and no wafer could be exposed after it. */
    @GameTest(template = ARENA, timeoutTicks = LAYER * 2)
    public static void vintageStation_setsAMaskInTheSlotOfAStackOfBlanks(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("lithography_vintage"));
        final Item controller = ChainParts.CONTROLLER_MASKS.getFirst().get();
        helper.runAfterDelay(SETTLE, () -> {
            final WaferMachineBlockEntity station = (WaferMachineBlockEntity) machineAt(helper, terminal);
            station.getInventory().insertItem(1, new ItemStack(ChainChips.MASK_BLANK.get(), BLANKS), false);
            helper.assertTrue(MaskWriting.write(station, HardwareEra.VINTAGE, controller).isEmpty(),
                    "the station writes the mask asked for");
        });
        helper.succeedWhen(() -> {
            final ChainMachineBlockEntity station = machineAt(helper, terminal);
            helper.assertTrue(station.getInventory().getStackInSlot(1).is(controller),
                    "the mask stands where the blanks were: " + station.getInventory().getStackInSlot(1));
            helper.assertTrue(made(station, ChainChips.MASK_BLANK.get()).getCount() == BLANKS - 1,
                    "and the blanks left come out of its outlet");
        });
    }

    /* Disks off a full line came out all the one planned first, one set of files between them. */
    @GameTest(template = ARENA, timeoutTicks = SYSTEM_JOB * 2)
    public static void preinstaller_givesEachDiskFilesOfItsOwn(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("preinstaller"));
        final Item disk = ComputingModule.disk(StorageTier.SSD, DiskSize.GB_500);
        helper.runAfterDelay(SETTLE, () -> {
            final ChainMachineBlockEntity at = machineAt(helper, terminal);
            put(helper, at, new ItemStack(disk, 2));
            media(TestWorldBuilder.LEGACY_DESKTOP_OS).forEach(medium -> put(helper, at, medium));
        });
        helper.succeedWhen(() -> {
            final ItemStack out = made(machineAt(helper, terminal), disk);
            helper.assertTrue(out.getCount() == 2, "both disks come out: " + out.getCount());
            helper.assertFalse(out.has(ComputingComponents.FILES_ID.get()), "with no files of the world's yet");
            final ItemStack one = out.copyWithCount(1);
            final ItemStack other = out.copyWithCount(1);
            helper.assertTrue(OsDisks.hasSystem(one) && !DiskFiles.of(one).equals(FilesystemContents.EMPTY)
                    && !DiskFiles.of(other).equals(FilesystemContents.EMPTY), "each with its system and its files");
            final UUID first = one.get(ComputingComponents.FILES_ID.get());
            helper.assertTrue(first != null && !first.equals(other.get(ComputingComponents.FILES_ID.get())),
                    "each its own once a machine reads it");
        });
    }

    /* Riding on its item, the files of a used disk would go to every player who sees the machine or the disk. */
    @GameTest(template = ARENA, timeoutTicks = SYSTEM_JOB)
    public static void preinstaller_leavesAUsedDisksFilesInTheSave(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("preinstaller"));
        final Item disk = ComputingModule.disk(StorageTier.SSD, DiskSize.GB_500);
        final ItemStack used = new ItemStack(disk);
        DiskFiles.set(used, FilesystemContents.EMPTY.with(new StoredFile(KEPT, FileType.TXT, "words")));
        final UUID files = used.get(ComputingComponents.FILES_ID.get());
        helper.runAfterDelay(SETTLE, () -> {
            final ChainMachineBlockEntity at = machineAt(helper, terminal);
            put(helper, at, used);
            media(TestWorldBuilder.LEGACY_DESKTOP_OS).forEach(medium -> put(helper, at, medium));
        });
        helper.succeedWhen(() -> {
            final ItemStack out = made(machineAt(helper, terminal), disk);
            helper.assertTrue(!out.isEmpty() && OsDisks.hasSystem(out), "the disk comes out with its system");
            helper.assertTrue(files != null && files.equals(out.get(ComputingComponents.FILES_ID.get()))
                    && !out.has(ComputingComponents.FILESYSTEM.get()), "the world keeps its files, not its item");
            helper.assertTrue(DiskFiles.of(out).files().containsKey(KEPT), "and what it held is still on it");
        });
    }

    /* Left to choose, the installer took the disk with no system, and the computer went on starting the old one. */
    @GameTest(template = ARENA)
    public static void preinstaller_writesASystemOntoTheDiskTheComputerStarts(final GameTestHelper helper) {
        final ComputerKit.Built built = ComputerKit.assemble(new ItemStack(ComputingModule.PERSONAL_COMPUTER.get()),
                kit(new ItemStack(ComputingModule.disk(StorageTier.SSD, DiskSize.GB_500), 2)));
        helper.assertTrue(built.built(), "the kit goes together: " + built.said());
        final Preinstalls.Job first = Preinstalls.prepare(built.computer(), media(TestWorldBuilder.LEGACY_DESKTOP_OS));
        helper.assertTrue(first.done(), "Frames XP goes on it: " + first.refusal());
        final Preinstalls.Job second = Preinstalls.prepare(first.result(), media(TestWorldBuilder.STANDARD_OS));
        helper.assertTrue(second.done(), "and then Frames 10: " + second.refusal());
        final BlockPos at = new BlockPos(4, 2, 4);
        helper.setBlock(at, ComputingModule.PERSONAL_COMPUTER.get());
        final PersonalComputerBlockEntity pc = helper.getBlockEntity(at);
        pc.applyComponentsFromItemStack(second.result());
        helper.assertTrue(pc.installedOs() != null && pc.installedOs().id().equals(TestWorldBuilder.STANDARD_OS),
                "which it starts from then on: " + pc.installedOs());
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void preinstaller_saysWhatItDoesNotWriteOnto(final GameTestHelper helper) {
        final List<ItemStack> media = media(TestWorldBuilder.LEGACY_DESKTOP_OS);
        final Preinstalls.Job server = Preinstalls.prepare(ServerStacks.defaultServer(), media);
        helper.assertTrue(!server.done() && server.refusal().equals(Preinstalls.SERVER_DRIVES.text()),
                "a server's drives are written as loose disks: " + server.refusal());
        final ItemStack notebook = new ItemStack(Notebooks.ALL.getFirst().get());
        helper.assertTrue(Preinstalls.isWork(notebook), "it takes a notebook to say so");
        final Preinstalls.Job carried = Preinstalls.prepare(notebook, media);
        helper.assertTrue(!carried.done() && carried.refusal().equals(Preinstalls.NOTEBOOK.text()),
                "a notebook is prepared by its disk: " + carried.refusal());
        final OsDef xp = OsRegistry.getOs(TestWorldBuilder.LEGACY_DESKTOP_OS);
        final ProgramSpec newer = OsRegistry.programs().stream().filter(program -> program.installable()
                && program.platforms().contains(Platform.FRAMES) && OsRegistry.belowRank(xp, program))
                .findFirst().orElseThrow();
        final List<ItemStack> both = new ArrayList<>(media);
        both.add(InstallerStacks.forProgram(newer));
        final Preinstalls.Job disk = Preinstalls.prepare(new ItemStack(ComputingModule.disk(StorageTier.SSD,
                DiskSize.GB_500)), both);
        helper.assertTrue(!disk.done() && disk.refusal().equals(Preinstalls.NEEDS_NEWER_SYSTEM.with(
                newer.displayName(), OsRegistry.systemOfRank(newer.minOsRank()), xp.displayName())),
                "a program its system is too old for goes on no loose disk either: " + disk.refusal());
        helper.succeed();
    }

    /* A disk by itself is in no computer that could refuse a program, so the one it ends up in says it cannot run it. */
    @GameTest(template = ARENA)
    public static void preinstaller_programOnALooseDisk_isRefusedByAComputerThatCannotRunIt(
            final GameTestHelper helper) {
        final ProgramSpec autodeck = OsRegistry.getProgram(
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "autodeck"));
        final List<ItemStack> media = new ArrayList<>(media(TestWorldBuilder.LEGACY_DESKTOP_OS));
        media.add(InstallerStacks.forProgram(autodeck));
        final Preinstalls.Job disk = Preinstalls.prepare(new ItemStack(ComputingModule.disk(StorageTier.SSD,
                DiskSize.GB_500)), media);
        helper.assertTrue(disk.done(), "the loose disk is written: " + disk.refusal());
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final PersonalComputerBlockEntity strong = world.placeRunningPersonalComputer(new BlockPos(4, 2, 4));
        swapDisk(strong.getHardware(), disk.result());
        helper.assertTrue(strong.console().copyOf(autodeck.id().toString()).loose(), "remembered as put there loose");
        helper.assertTrue(strong.console().programsMb() >= autodeck.minDiskMb(), "and it weighs on the disk");
        helper.assertTrue(DesktopListings.unfit(strong).isEmpty(), "a computer of " + strong.cpuCores()
                + " cores opens it: " + DesktopListings.unfit(strong));
        final CraftingComputerBlockEntity old = world.placeRunningLegacyCraftingComputer(new BlockPos(8, 2, 4));
        swapDisk(old.getHardware(), disk.result());
        final List<DesktopFilesPayload.WireUnfit> told = DesktopListings.unfit(old);
        helper.assertTrue(told.size() == 1 && told.getFirst().program().equals("autodeck")
                && told.getFirst().why().english().contains("processor cores"),
                "one of a single core says what it lacks as it is opened: " + told);
        helper.succeed();
    }

    /* A narrow card given before the graphics card took the wide slot the other needs. */
    @GameTest(template = ARENA)
    public static void prebuilder_seatsTheWidestCardFirst(final GameTestHelper helper) {
        final Item narrow = ComputingModule.VAULTIS_ARRAY_PCIE3.get();
        final Item graphics = HardwareItems.GPU_VERTEX_GTX_970.get();
        final List<ItemStack> parts = kit(new ItemStack(ComputingModule.disk(StorageTier.SSD, DiskSize.GB_500)));
        parts.add(new ItemStack(narrow));
        parts.add(new ItemStack(graphics));
        final ComputerKit.Built built = ComputerKit.assemble(new ItemStack(ComputingModule.PERSONAL_COMPUTER.get()),
                parts);
        helper.assertTrue(built.built() && built.said().isEmpty(), "both cards go in: " + built.said());
        final ItemContainerContents seats = built.computer().getOrDefault(
                ComputingComponents.ASSEMBLED_HARDWARE.get(), ItemContainerContents.EMPTY);
        helper.assertTrue(seats.getStackInSlot(PersonalComputerBlockEntity.GPU_SLOTS_START).is(graphics),
                "the graphics card in the first slot, the wide one: "
                        + seats.getStackInSlot(PersonalComputerBlockEntity.GPU_SLOTS_START));
        helper.succeed();
    }

    /* Every step ran in the ten seconds a recipe takes when it says no time, whatever its machine's own. */
    @GameTest(template = ARENA)
    public static void recipes_takeTheirMachinesOwnTime(final GameTestHelper helper) {
        final List<String> wrong = new ArrayList<>();
        int read = 0;
        for (final ChainMachine machine : ChainMachines.all()) {
            for (final ChainMachines.Worked worked : ChainMachines.workedBy(machine)) {
                for (final RecipeHolder<ProcessingRecipe> holder : helper.getLevel().getRecipeManager()
                        .getAllRecipesFor(worked.kind().type())) {
                    if (machine.seconds() <= 0 || !JsComputers.MODID.equals(holder.id().getNamespace())) {
                        continue;
                    }
                    read++;
                    // A recipe may say a longer time of its own, as a slow reaction does.
                    if (holder.value().ticks() < machine.seconds() * TICKS_A_SECOND
                            || holder.value().ticks() == ProcessingRecipe.DEFAULT_TICKS
                            && machine.seconds() * TICKS_A_SECOND != ProcessingRecipe.DEFAULT_TICKS) {
                        wrong.add(holder.id() + " in " + holder.value().ticks() + " ticks");
                    }
                }
            }
        }
        helper.assertTrue(read > 0 && wrong.isEmpty(), "every step takes its machine's seconds: "
                + wrong.stream().limit(5).toList());
        helper.succeed();
    }

    /* A building left in an era holds nothing made after it. */
    @GameTest(template = ARENA)
    public static void abandonedChests_holdNoGraphicsCardOfALaterEra(final GameTestHelper helper) {
        final Map<ResourceLocation, Resource> tables = helper.getLevel().getServer().getResourceManager()
                .listResources("loot_table/chests/abandoned", id -> id.getNamespace().equals(JsComputers.MODID)
                        && id.getPath().endsWith(".json"));
        helper.assertFalse(tables.isEmpty(), "the abandoned buildings have their tables");
        final List<String> late = new ArrayList<>();
        tables.forEach((id, table) -> {
            final String name = id.getPath().substring(id.getPath().lastIndexOf('/') + 1);
            final Era era = HardwareEra.SERIES.stream().filter(each -> name.startsWith(each.path())).findFirst()
                    .orElse(null);
            final Matcher named = ITEM.matcher(read(table));
            while (era != null && named.find()) {
                final GpuSpec card = HardwareRegistry.gpu(new ItemStack(BuiltInRegistries.ITEM.get(
                        ResourceLocation.parse(named.group(1)))));
                if (card != null && !card.era().isAtMost(era)) {
                    late.add(named.group(1) + " in " + id.getPath());
                }
            }
        });
        helper.assertTrue(late.isEmpty(), "no card of a later era: " + late.stream().limit(5).toList());
        helper.succeed();
    }

    /* The parts of a Standard Personal Computer round {@code disks}, its case apart. */
    private static List<ItemStack> kit(final ItemStack disks) {
        return new ArrayList<>(List.of(new ItemStack(HardwareItems.MOTHERBOARD_ATX_STANDARD_LGA1150.get()),
                new ItemStack(HardwareItems.CPU_INTEGRA_CENTRO_C7_4790K.get()),
                new ItemStack(CoolingItems.STANDARD_STOCK_COOLER.get()),
                new ItemStack(ComputingModule.RAM_DDR3_8192.get(), 2), new ItemStack(ComputingModule.PSU_650G.get()),
                disks));
    }

    /* Puts {@code disk} where the machine's own disk was. */
    private static void swapDisk(final ItemStackHandler hardware, final ItemStack disk) {
        for (int slot = 0; slot < hardware.getSlots(); slot++) {
            if (HardwareRegistry.disk(hardware.getStackInSlot(slot)) != null) {
                hardware.setStackInSlot(slot, disk.copy());
                return;
            }
        }
        throw new IllegalStateException("no disk to swap");
    }

    private static List<ItemStack> media(final ResourceLocation system) {
        return InstallerStacks.disksOf(OsRegistry.getOs(system));
    }

    /* Puts {@code stack} into the first input of {@code machine} that takes it, as a pipe does. */
    private static void put(final GameTestHelper helper, final ChainMachineBlockEntity machine,
                            final ItemStack stack) {
        ItemStack left = stack.copy();
        for (int slot = 0; slot < machine.layout().inputs() && !left.isEmpty(); slot++) {
            left = machine.getInventory().insertItem(slot, left, false);
        }
        helper.assertTrue(left.isEmpty(), "the machine takes " + stack);
    }

    private static Item advancedMemory(final ChipWafers.Step step) {
        return ChipWafers.ofChip(ChainParts.MEMORY_CHIPS.get(ChainParts.ERAS.indexOf(HardwareEra.ADVANCED)).get())
                .orElseThrow().at(step).get();
    }

    private static String read(final Resource table) {
        try (BufferedReader reader = table.openAsReader()) {
            return reader.lines().collect(Collectors.joining("\n"));
        } catch (final IOException e) {
            return "";
        }
    }
}
