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

import com.mojang.authlib.GameProfile;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.CoolingItems;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.chain.MouldedParts;
import dev.jstech.computers.chain.machine.ChainMachineBlockEntity;
import dev.jstech.computers.chain.machine.ComputerKit;
import dev.jstech.computers.chain.machine.PrebuilderBlockEntity;
import dev.jstech.computers.chain.machine.PreinstallerBlockEntity;
import dev.jstech.computers.chain.machine.Preinstalls;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.item.ServerHardwareHandler;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.os.BoardFirmware;
import dev.jstech.computers.os.OsDisks;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.media.InstallerStacks;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.jstechseries.SeriesCompounds;
import dev.jstech.core.machine.MachineMenu;
import dev.jstech.core.material.Forms;
import dev.jstech.core.material.MaterialUses;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The two machines that turn parts into working computers (computers/docs/design/survival.md): the Prebuilder puts a
 * case and its parts together by the assembly window's rules, a Personal Computer or a rack server, and says why a
 * kit does not go together; the Preinstaller writes a blank board's firmware, a system from its media onto a loose
 * disk, both onto an assembled computer, which then starts, and says when there is nothing to write. Its media stay.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ComputerMakingGameTests {

    private static final String ARENA = "empty";
    private static final int GIVEN = 20;
    /* Two machine steps of ten seconds, and the room a test takes to see what it made. */
    private static final int LONG = 600;
    /* A job that writes a system: its step and a second a hundred megabytes of Frames XP, with room to spare. */
    private static final int SYSTEM_JOB = 1_000;

    private ComputerMakingGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void prebuilder_buildsAPersonalComputerFromItsKit(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("prebuilder"));
        helper.runAfterDelay(GIVEN, () -> give(helper, terminal, personalComputerKit()));
        helper.succeedWhen(() -> {
            final ItemStack built = made(machineAt(helper, terminal), ComputingModule.PERSONAL_COMPUTER.get().asItem());
            helper.assertTrue(!built.isEmpty(), "the computer comes out");
            helper.assertTrue(inside(built).size() == 7, "with its seven parts inside: " + inside(built));
            helper.assertTrue(built.has(ComputingComponents.NEVER_STARTED.get()), "never started");
        });
    }

    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void prebuilder_refusesAPartThatDoesNotFitSayingWhy(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("prebuilder"));
        helper.runAfterDelay(GIVEN, () -> give(helper, terminal, List.of(
                new ItemStack(ComputingModule.PERSONAL_COMPUTER.get()),
                new ItemStack(HardwareItems.MOTHERBOARD_ATX_STANDARD_LGA1150.get()),
                new ItemStack(HardwareItems.CPU_INTEGRA_486SX.get()))));
        helper.runAfterDelay(GIVEN * 4, () -> {
            helper.assertTrue(!machineAt(helper, terminal).note().isEmpty(), "it says why");
            helper.assertTrue(made(machineAt(helper, terminal), ComputingModule.PERSONAL_COMPUTER.get().asItem())
                    .isEmpty(), "and builds nothing");
            helper.assertTrue(machineAt(helper, terminal).getInventory().getStackInSlot(PrebuilderBlockEntity.CASE_SLOT)
                    .is(ComputingModule.PERSONAL_COMPUTER.get().asItem()), "the case stays where it was");
            helper.succeed();
        });
    }

    /*
     * More memory than a server has room for used to refuse the whole kit, so the server was never built: it takes
     * what fills its seats, and the rest stays for the next one.
     */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void prebuilder_leavesTheMemoryAServerHasNoRoomFor(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("prebuilder"));
        helper.runAfterDelay(GIVEN, () -> {
            final List<ItemStack> kit = serverKit();
            kit.add(new ItemStack(ComputingModule.RAM_DDR3_8192.get(), 11));
            give(helper, terminal, kit);
        });
        helper.succeedWhen(() -> {
            final ItemStack built = made(machineAt(helper, terminal), ComputingModule.SERVER.get());
            helper.assertTrue(!built.isEmpty(), "the server comes out");
            final int seated = count(ServerItem.hardware(built).nonEmptyItems(), ComputingModule.RAM_DDR3_8192.get());
            helper.assertTrue(seated == ServerHardwareHandler.RAM, "every seat holds a module: " + seated);
            helper.assertTrue(ServerItem.build(built) != null && ServerItem.build(built).validate().valid(),
                    "and it is a server that starts");
            final int left = count(inputs(helper, terminal), ComputingModule.RAM_DDR3_8192.get());
            helper.assertTrue(left == 11 - ServerHardwareHandler.RAM, "the rest stays in the machine: " + left);
        });
    }

    /* A board with fewer slots than the case has room for: the seats past its own stay empty. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void prebuilder_fillsOnlyTheSlotsTheBoardHas(final GameTestHelper helper) {
        final ItemStack board = new ItemStack(HardwareItems.MOTHERBOARD_ATX_STANDARD_LGA1150.get());
        final int slots = HardwareRegistry.board(board).ramSlots();
        final ComputerKit.Built built = ComputerKit.assemble(new ItemStack(ComputingModule.PERSONAL_COMPUTER.get()),
                List.of(board, new ItemStack(ComputingModule.RAM_DDR3_8192.get(), slots + 3)));
        helper.assertTrue(built.built(), "the computer goes together: " + built.said());
        helper.assertTrue(built.used().get(1) == slots, "with a module in each of its board's " + slots + " slots: "
                + built.used());
        helper.assertTrue(!built.said().isEmpty(), "and it says what is over");
        helper.succeed();
    }

    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void prebuilder_putsAServersDrivesInItsOwnBays(final GameTestHelper helper) {
        final List<ItemStack> kit = serverKit();
        final Item disk = ComputingModule.disk(StorageTier.SSD, DiskSize.GB_500);
        kit.add(new ItemStack(ComputingModule.RAM_DDR3_8192.get()));
        kit.add(new ItemStack(disk, 2));
        final ComputerKit.Built built = ComputerKit.assemble(kit.getFirst(), kit.subList(1, kit.size()));
        helper.assertTrue(built.built(), "the server goes together: " + built.said());
        final ItemContainerContents drives = built.computer().getOrDefault(ComputingComponents.SERVER_DRIVES.get(),
                ItemContainerContents.EMPTY);
        helper.assertTrue(count(drives.nonEmptyItems(), disk) == 2, "with its two drives in its bays");
        helper.succeed();
    }

    /* A shift click puts the case under CASE and a part among the parts, whichever comes first. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void prebuilder_shiftClickPutsTheCaseInItsOwnSlot(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("prebuilder"));
        final FakePlayer builder = builder(helper);
        helper.runAfterDelay(GIVEN, () -> {
            shiftClick(helper, terminal, builder, new ItemStack(ComputingModule.SERVER.get()));
            shiftClick(helper, terminal, builder, new ItemStack(ComputingModule.CPU_SERVO_2620.get()));
            shiftClick(helper, terminal, builder, new ItemStack(Items.COBBLESTONE));
            final IItemHandler inputs = machineAt(helper, terminal).getInventory();
            helper.assertTrue(inputs.getStackInSlot(PrebuilderBlockEntity.CASE_SLOT)
                    .is(ComputingModule.SERVER.get()), "the case goes under CASE");
            helper.assertTrue(inputs.getStackInSlot(0).is(ComputingModule.CPU_SERVO_2620.get()),
                    "the processor among the parts");
            helper.assertTrue(count(inputs(helper, terminal), Items.COBBLESTONE) == 0, "and a stone nowhere");
            helper.succeed();
        });
    }

    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void preinstaller_shiftClickPutsTheWorkInItsOwnSlot(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("preinstaller"));
        final FakePlayer builder = builder(helper);
        final ItemStack board = BoardFirmware.blanked(
                new ItemStack(HardwareItems.MOTHERBOARD_ATX_STANDARD_LGA1150.get()));
        helper.runAfterDelay(GIVEN, () -> {
            shiftClick(helper, terminal, builder, board.copy());
            shiftClick(helper, terminal, builder, media().getFirst());
            final IItemHandler inputs = machineAt(helper, terminal).getInventory();
            helper.assertTrue(inputs.getStackInSlot(PreinstallerBlockEntity.WORK_SLOT).is(board.getItem()),
                    "the board goes under WORK");
            helper.assertTrue(Preinstalls.isMedium(inputs.getStackInSlot(0)), "and the medium among the media");
            helper.succeed();
        });
    }

    /* Its sheets used to fill the mould's place too, and the mould then had nowhere to go. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void moulder_keepsItsMouldsPlaceForTheMould(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("injection_moulder"));
        final FakePlayer builder = builder(helper);
        final ItemStack sheets = new ItemStack(MaterialUses.item(SeriesCompounds.PVC, Forms.SHEET).get(), 64);
        final ItemStack mould = new ItemStack(MouldedParts.of("thick_coax_cable").tool().get());
        helper.runAfterDelay(GIVEN, () -> {
            shiftClick(helper, terminal, builder, sheets.copy());
            shiftClick(helper, terminal, builder, sheets.copy());
            shiftClick(helper, terminal, builder, mould.copy());
            final IItemHandler inputs = machineAt(helper, terminal).getInventory();
            helper.assertTrue(inputs.getStackInSlot(0).is(mould.getItem()), "the mould goes under MOULD");
            helper.assertTrue(inputs.getStackInSlot(1).is(sheets.getItem()), "and the sheets beside it");
            helper.succeed();
        });
    }

    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void prebuilder_buildsARackServer(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("prebuilder"));
        helper.runAfterDelay(GIVEN, () -> give(helper, terminal, List.of(new ItemStack(ComputingModule.SERVER.get()),
                new ItemStack(ComputingModule.MOTHERBOARD_EEB_S_2011.get()),
                new ItemStack(ComputingModule.CPU_SERVO_2620.get()),
                new ItemStack(ComputingModule.RAM_DDR3_8192.get()), new ItemStack(ComputingModule.PSU_650G.get()))));
        helper.succeedWhen(() -> {
            final ItemStack built = made(machineAt(helper, terminal), ComputingModule.SERVER.get());
            helper.assertTrue(!built.isEmpty(), "the server comes out");
            final List<ItemStack> parts = new ArrayList<>();
            ServerItem.hardware(built).nonEmptyItems().forEach(parts::add);
            helper.assertTrue(parts.size() == 4, "with its four parts inside: " + parts);
        });
    }

    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void preinstaller_writesABlankBoardsFirmware(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("preinstaller"));
        helper.runAfterDelay(GIVEN, () -> give(helper, terminal, List.of(BoardFirmware.blanked(
                new ItemStack(HardwareItems.MOTHERBOARD_ATX_STANDARD_LGA1150.get())))));
        helper.succeedWhen(() -> {
            final ItemStack board = made(machineAt(helper, terminal),
                    HardwareItems.MOTHERBOARD_ATX_STANDARD_LGA1150.get());
            helper.assertTrue(!board.isEmpty() && !BoardFirmware.blank(board), "the board comes out written");
        });
    }

    @GameTest(template = ARENA, timeoutTicks = SYSTEM_JOB)
    public static void preinstaller_writesASystemOntoALooseDiskKeepingItsMedia(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("preinstaller"));
        final Item ssd = ComputingModule.disk(StorageTier.SSD, DiskSize.GB_500);
        final List<ItemStack> given = new ArrayList<>(List.of(new ItemStack(ssd)));
        given.addAll(media());
        helper.runAfterDelay(GIVEN, () -> give(helper, terminal, given));
        helper.succeedWhen(() -> {
            final ItemStack disk = made(machineAt(helper, terminal), ssd);
            helper.assertTrue(!disk.isEmpty() && TestWorldBuilder.LEGACY_DESKTOP_OS.equals(OsDisks.systemOn(disk)),
                    "the disk comes out with the system on it");
            helper.assertTrue(Preinstalls.isMedium(machineAt(helper, terminal).getInventory().getStackInSlot(0)),
                    "its medium stays");
        });
    }

    @GameTest(template = ARENA, timeoutTicks = SYSTEM_JOB)
    public static void preinstaller_preparesAnAssembledComputerThatThenStarts(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("preinstaller"));
        final List<ItemStack> kit = personalComputerKit();
        kit.set(1, BoardFirmware.blanked(kit.get(1)));
        final ComputerKit.Built prebuilt = ComputerKit.assemble(kit.getFirst(), kit.subList(1, kit.size()));
        helper.assertTrue(prebuilt.built(), "the kit goes together: " + prebuilt.said());
        final List<ItemStack> given = new ArrayList<>(List.of(prebuilt.computer()));
        given.addAll(media());
        helper.runAfterDelay(GIVEN, () -> give(helper, terminal, given));
        helper.succeedWhen(() -> {
            final ItemStack ready = made(machineAt(helper, terminal), ComputingModule.PERSONAL_COMPUTER.get().asItem());
            helper.assertTrue(!ready.isEmpty(), "the computer comes out");
            final BlockPos at = new BlockPos(8, 2, 8);
            helper.setBlock(at, ComputingModule.PERSONAL_COMPUTER.get());
            final PersonalComputerBlockEntity pc = (PersonalComputerBlockEntity) helper.getBlockEntity(at);
            pc.applyComponentsFromItemStack(ready);
            helper.assertTrue(!pc.firmwareMissing(), "its board's firmware written");
            helper.assertTrue(pc.installedOs() != null, "its system on its disk");
            pc.togglePower();
            helper.assertTrue(pc.isRunning(), "and it starts");
        });
    }

    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void preinstaller_saysWhenThereIsNothingToWrite(final GameTestHelper helper) {
        final BlockPos terminal = formed(helper, machine("preinstaller"));
        helper.runAfterDelay(GIVEN, () -> give(helper, terminal, List.of(
                new ItemStack(HardwareItems.MOTHERBOARD_ATX_STANDARD_LGA1150.get()))));
        helper.runAfterDelay(GIVEN * 4, () -> {
            helper.assertTrue(machineAt(helper, terminal).note().equals(Preinstalls.NOTHING_TO_WRITE.text()),
                    "it says there is nothing to write: " + machineAt(helper, terminal).note());
            helper.succeed();
        });
    }

    /* The case and the parts of a Standard Personal Computer, the case first, the memory in one stack of two. */
    private static List<ItemStack> personalComputerKit() {
        return new ArrayList<>(List.of(new ItemStack(ComputingModule.PERSONAL_COMPUTER.get()),
                new ItemStack(HardwareItems.MOTHERBOARD_ATX_STANDARD_LGA1150.get()),
                new ItemStack(HardwareItems.CPU_INTEGRA_CENTRO_C7_4790K.get()),
                new ItemStack(CoolingItems.STANDARD_STOCK_COOLER.get()),
                new ItemStack(ComputingModule.RAM_DDR3_8192.get(), 2), new ItemStack(ComputingModule.PSU_650G.get()),
                new ItemStack(ComputingModule.disk(StorageTier.SSD, DiskSize.GB_500))));
    }

    /* Every disk of the installer of a desktop system a Standard computer takes, small enough to write quickly. */
    private static List<ItemStack> media() {
        return InstallerStacks.disksOf(OsRegistry.getOs(TestWorldBuilder.LEGACY_DESKTOP_OS));
    }

    /* A Standard rack server's empty case, its board, a processor and a supply; its memory is the test's to add. */
    private static List<ItemStack> serverKit() {
        return new ArrayList<>(List.of(new ItemStack(ComputingModule.SERVER.get()),
                new ItemStack(ComputingModule.MOTHERBOARD_EEB_S_2011.get()),
                new ItemStack(ComputingModule.CPU_SERVO_2620.get()), new ItemStack(ComputingModule.PSU_650G.get())));
    }

    /* Puts {@code stacks} into the machine's inputs as a pipe does, each in the first slot that takes it. */
    private static void give(final GameTestHelper helper, final BlockPos terminal, final List<ItemStack> stacks) {
        final IItemHandler inputs = machineAt(helper, terminal).getInventory();
        for (final ItemStack stack : stacks) {
            final ItemStack left = ItemHandlerHelper.insertItem(inputs, stack.copy(), false);
            helper.assertTrue(left.isEmpty(), "the machine takes " + stack);
        }
    }

    /* What the machine's inputs hold. */
    private static List<ItemStack> inputs(final GameTestHelper helper, final BlockPos terminal) {
        final ChainMachineBlockEntity machine = machineAt(helper, terminal);
        final List<ItemStack> out = new ArrayList<>();
        for (int slot = 0; slot < machine.layout().firstOutput(); slot++) {
            out.add(machine.getInventory().getStackInSlot(slot));
        }
        return out;
    }

    private static int count(final Iterable<ItemStack> stacks, final Item item) {
        int count = 0;
        for (final ItemStack stack : stacks) {
            count += stack.is(item) ? stack.getCount() : 0;
        }
        return count;
    }

    /* Puts {@code stack} in the player's first slot and shift-clicks it with the machine's window open. */
    private static void shiftClick(final GameTestHelper helper, final BlockPos terminal, final FakePlayer player,
                                   final ItemStack stack) {
        player.getInventory().clearContent();
        player.getInventory().setItem(0, stack);
        final MachineMenu menu = new MachineMenu(0, player.getInventory(), machineAt(helper, terminal));
        for (final Slot slot : menu.slots) {
            if (slot.container == player.getInventory() && slot.getContainerSlot() == 0) {
                menu.quickMoveStack(player, slot.index);
                return;
            }
        }
        helper.fail("the window shows the player's inventory");
    }

    private static FakePlayer builder(final GameTestHelper helper) {
        return FakePlayerFactory.get(helper.getLevel(), new GameProfile(UUID.nameUUIDFromBytes(
                "computer_builder".getBytes(StandardCharsets.UTF_8)), "computer_builder"));
    }

    private static List<ItemStack> inside(final ItemStack computer) {
        final List<ItemStack> out = new ArrayList<>();
        computer.getOrDefault(ComputingComponents.ASSEMBLED_HARDWARE.get(), ItemContainerContents.EMPTY)
                .nonEmptyItems().forEach(out::add);
        return out;
    }
}
