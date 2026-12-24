/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.Notebooks;
import dev.jstech.computers.PortableItems;
import dev.jstech.computers.block.NotebookBlock;
import dev.jstech.computers.blockentity.NotebookBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.dialup.TelephoneDirectory;
import dev.jstech.computers.dialup.TelephoneNumbers;
import dev.jstech.computers.host.NotebookId;
import dev.jstech.computers.notebook.NotebookCarry;
import dev.jstech.computers.notebook.NotebookCatalogue;
import dev.jstech.computers.notebook.NotebookMachines;
import dev.jstech.computers.portable.PortableDevices;
import dev.jstech.computers.portable.PortableState;
import dev.jstech.computers.portable.Portables;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.testkit.gametest.GameTestPlayers;
import dev.jstech.tests.JsTests;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * What a notebook, a phone and a modem keep is kept by the id their item carries, and a creative player's middle click
 * copies that item with it (computers/docs/design/implementation.md). A copy becomes a device of its own, neither
 * shares the other's contents, and one copy destroyed never takes what the other has.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class CopiedDevicesGameTests {

    private static final String ARENA = "empty";
    /* An IMB ThinkPack T40, its disk in a seat. */
    private static final String NOTEBOOK = "imb_thinkpack_t40";
    private static final StorageKey DIAMOND = StorageKey.of(Items.DIAMOND);
    private static final long HELD = 16L;
    private static final BlockPos FIRST = new BlockPos(2, 2, 2);
    private static final BlockPos SECOND = new BlockPos(8, 2, 2);
    /* The PCI seat of the Legacy board: after its x16 and x1 slots. */
    private static final int PCI_SEAT = PersonalComputerBlockEntity.GPU_SLOTS_START + 2;
    /* More than an item lying in the world can take. */
    private static final float BURNS_AWAY = 10.0F;

    private CopiedDevicesGameTests() {
    }

    @GameTest(template = ARENA)
    public static void copiedNotebook_besideTheOther_isANotebookOfItsOwnWithAllItHas(final GameTestHelper helper) {
        final ServerPlayer player = GameTestPlayers.connected(helper, "copy-notebook");
        try {
            final ItemStack kept = give(player, 0, new ItemStack(block()));
            final NotebookBlockEntity machine = NotebookMachines.carried(player, kept, block());
            machine.setLidOpen(false);
            DriveVolumes.of(diskOf(machine)).add(DIAMOND, HELD);
            final NotebookId id = NotebookCarry.idOf(kept);
            final ItemStack copied = give(player, 1, kept.copy());
            helper.assertTrue(NotebookMachines.carried(player, kept, block()) == machine,
                    "the first keeps its machine");
            final NotebookBlockEntity copy = NotebookMachines.carried(player, copied, block());
            helper.assertTrue(copy != machine && Objects.equals(id, NotebookCarry.idOf(kept))
                    && !Objects.equals(id, NotebookCarry.idOf(copied)), "the copy is a machine of its own");
            helper.assertFalse(copy.lidOpen(), "as the other was, its lid closed");
            helper.assertTrue(DriveVolumes.peek(diskOf(copy)).count(DIAMOND) == HELD, "with what its disk held");
            DriveVolumes.of(diskOf(copy)).take(DIAMOND, HELD);
            helper.assertTrue(DriveVolumes.peek(diskOf(machine)).count(DIAMOND) == HELD,
                    "and what is taken from it stays in the other's");
            burn(helper, player, 1, copied);
            helper.assertTrue(NotebookMachines.carried(player, kept, block()) == machine,
                    "the copy burned, the first goes on as it was");
        } finally {
            GameTestPlayers.leave(player);
        }
        helper.succeed();
    }

    /* The original rests in a chest while a copy of it is used and then lost: it is that notebook still. */
    @GameTest(template = ARENA)
    public static void notebookWhoseCopyWasDestroyed_comesBackAsItWas(final GameTestHelper helper) {
        final ServerPlayer player = GameTestPlayers.connected(helper, "copy-in-chest");
        try {
            final ItemStack kept = give(player, 0, new ItemStack(block()));
            NotebookMachines.carried(player, kept, block()).setLidOpen(false);
            final NotebookId id = NotebookCarry.idOf(kept);
            final ItemStack copied = kept.copy();
            player.getInventory().setItem(0, ItemStack.EMPTY);
            give(player, 1, copied);
            helper.assertTrue(Objects.equals(id, NotebookMachines.carried(player, copied, block()).notebookId()),
                    "with the other put away, the copy is that notebook");
            burn(helper, player, 1, copied);
            helper.assertTrue(id != null && NotebookMachines.find(helper.getLevel(), id) == null,
                    "burned, its machine is let go");
            final ItemStack back = give(player, 0, kept);
            final NotebookBlockEntity again = NotebookMachines.carried(player, back, block());
            helper.assertTrue(id.equals(again.notebookId()) && !again.lidOpen(),
                    "out of its chest, the other is the notebook as it was, not one from the factory");
        } finally {
            GameTestPlayers.leave(player);
        }
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void copiedPhone_leavesTheItemsAndTheWalletWithTheOther(final GameTestHelper helper) {
        final PortableDevices devices = PortableDevices.get(helper.getLevel().getServer());
        final ServerPlayer player = GameTestPlayers.connected(helper, "copy-phone");
        try {
            final ItemStack kept = give(player, 0, new ItemStack(PortableItems.QPHONE_5.get()));
            tick(player, kept);
            final UUID id = Objects.requireNonNull(Portables.id(kept));
            devices.keepWallet(id, "trc1qcopied", "key");
            devices.insert(id, DIAMOND, HELD);
            devices.saveNote(id, -1, "Shopping", "Glass", 1L);
            final ItemStack copied = give(player, 1, kept.copy());
            tick(player, kept);
            tick(player, copied);
            final UUID other = Portables.id(copied);
            helper.assertTrue(id.equals(Portables.id(kept)) && other != null && !id.equals(other),
                    "the copy is a phone of its own");
            final PortableState copy = Objects.requireNonNull(devices.find(other));
            helper.assertTrue(copy.notebook().notes().size() == 1, "with the other's notes");
            helper.assertTrue(copy.stored().isEmpty() && copy.walletKey().isEmpty() && copy.walletAddress().isEmpty(),
                    "but neither its items nor its wallet, which there is one of");
            burn(helper, player, 1, copied);
            final PortableState first = devices.find(id);
            helper.assertTrue(first != null && "key".equals(first.walletKey())
                    && first.stored().getOrDefault(DIAMOND, 0L) == HELD, "the copy burned, the first has all it had");
        } finally {
            GameTestPlayers.leave(player);
        }
        helper.succeed();
    }

    /* Copies made before they were told apart: one is destroyed while the other rests in a chest, wallet and all. */
    @GameTest(template = ARENA)
    public static void phoneWhoseCopyWasDestroyed_comesBackWithItsWallet(final GameTestHelper helper) {
        final PortableDevices devices = PortableDevices.get(helper.getLevel().getServer());
        final ServerPlayer player = GameTestPlayers.connected(helper, "phone-in-chest");
        try {
            final ItemStack kept = give(player, 0, new ItemStack(PortableItems.QPHONE_5.get()));
            tick(player, kept);
            final UUID id = Objects.requireNonNull(Portables.id(kept));
            devices.keepWallet(id, "trc1qchest", "key");
            final ItemStack copied = kept.copy();
            player.getInventory().setItem(0, ItemStack.EMPTY);
            give(player, 1, copied);
            tick(player, copied);
            burn(helper, player, 1, copied);
            helper.assertTrue(devices.find(id) == null, "burned, it is let go");
            final ItemStack back = give(player, 0, kept);
            tick(player, back);
            final PortableState again = devices.find(id);
            helper.assertTrue(again != null && "key".equals(again.walletKey()),
                    "out of its chest, the other is that phone, the key of its wallet on it");
        } finally {
            GameTestPlayers.leave(player);
        }
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void copiedModem_isGivenANumberOfItsOwn(final GameTestHelper helper) {
        final ItemStackHandler first = computer(helper, FIRST).getHardware();
        final ItemStackHandler second = computer(helper, SECOND).getHardware();
        first.setStackInSlot(PCI_SEAT, new ItemStack(ComputingModule.HAYZES_ACCURA_V92.get()));
        final String number = number(first);
        helper.assertTrue(TelephoneNumbers.valid(number), "a modem put in is given a number: " + number);
        second.setStackInSlot(PCI_SEAT, first.getStackInSlot(PCI_SEAT).copy());
        helper.assertFalse(TelephoneNumbers.same(number, number(second)), "its copy is given another");
        helper.assertTrue(TelephoneNumbers.same(number, number(first)), "the first keeps its own");
        helper.assertTrue(rings(helper, number, FIRST) && rings(helper, number(second), SECOND),
                "and each rings at its own computer");
        // Moved, not copied: out of the one computer, then into the other.
        final ItemStack moved = first.getStackInSlot(PCI_SEAT).copy();
        first.setStackInSlot(PCI_SEAT, ItemStack.EMPTY);
        second.setStackInSlot(PCI_SEAT, moved);
        helper.assertTrue(TelephoneNumbers.same(number, number(second)) && rings(helper, number, SECOND),
                "a modem moved keeps its number, which rings where it now is");
        helper.succeed();
    }

    private static NotebookBlock block() {
        return Notebooks.block(NotebookCatalogue.byId(NOTEBOOK).orElseThrow());
    }

    /* {@code stack} in {@code slot} of {@code player}'s inventory, as the inventory holds it. */
    private static ItemStack give(final ServerPlayer player, final int slot, final ItemStack stack) {
        player.getInventory().setItem(slot, stack);
        return player.getInventory().getItem(slot);
    }

    private static void tick(final ServerPlayer player, final ItemStack stack) {
        stack.getItem().inventoryTick(stack, player.level(), player, 0, false);
    }

    /* {@code stack} out of {@code player}'s inventory and into a fire. */
    private static void burn(final GameTestHelper helper, final ServerPlayer player, final int slot,
                             final ItemStack stack) {
        player.getInventory().setItem(slot, ItemStack.EMPTY);
        final Vec3 where = Vec3.atCenterOf(helper.absolutePos(FIRST));
        final ItemEntity lying = new ItemEntity(helper.getLevel(), where.x, where.y, where.z, stack.copy());
        helper.getLevel().addFreshEntity(lying);
        lying.hurt(helper.getLevel().damageSources().inFire(), BURNS_AWAY);
        helper.assertTrue(lying.isRemoved(), "the fire burns it away");
    }

    /* The disk in the notebook's seat. */
    private static ItemStack diskOf(final NotebookBlockEntity machine) {
        final ItemStackHandler hardware = machine.getHardware();
        for (int slot = 0; slot < hardware.getSlots(); slot++) {
            if (DriveVolumes.isDisk(hardware.getStackInSlot(slot))) {
                return hardware.getStackInSlot(slot);
            }
        }
        throw new IllegalStateException("the notebook has no disk");
    }

    private static PersonalComputerBlockEntity computer(final GameTestHelper helper, final BlockPos at) {
        helper.setBlock(at, ComputingModule.LEGACY_PERSONAL_COMPUTER.get());
        return (PersonalComputerBlockEntity) helper.getBlockEntity(at);
    }

    private static String number(final ItemStackHandler hardware) {
        return hardware.getStackInSlot(PCI_SEAT).getOrDefault(ComputingComponents.MODEM_NUMBER.get(), "");
    }

    /* Whether the directory has {@code number} at the computer at {@code at}. */
    private static boolean rings(final GameTestHelper helper, final String number, final BlockPos at) {
        return TelephoneDirectory.find(helper.getLevel(), number)
                .filter(line -> line.blockPos().equals(helper.absolutePos(at))).isPresent();
    }
}
