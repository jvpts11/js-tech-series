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
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.identity.MachineIdentities;
import dev.jstech.computers.internet.Firewall;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.virt.GuestKey;
import dev.jstech.computers.os.virt.VirtualHosts;
import dev.jstech.computers.os.virt.Zones;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.EraNetwork;
import dev.jstech.tests.testkit.computers.EraParts;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Where one thing ends and another begins: the cards a board takes and the ones it does not, a system formatted away
 * and the next one, a stick and its copy, a zone and the machine it runs on.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class MachineBoundsGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final BlockPos MACHINE = new BlockPos(2, 2, 2);
    private static final String ZONE = "web";
    private static final String FILE = "notes.txt";
    private static final String WORDS = "keep me";
    private static final String HOST = "quarry";
    /* The PCI Express slots of the two-socket Legacy board, which has two PCI ones beside them. */
    private static final int EXPRESS_SLOTS = 4;
    private static final ResourceLocation SOLARIX =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "solarix_10");

    private MachineBoundsGameTests() {
    }

    /** A server filled with more cards than its board has slots for runs with the ones that fit. */
    @GameTest(template = ARENA)
    public static void server_leavesTheCardsItsBoardCannotTakeIdle(final GameTestHelper helper) {
        final Item board = HardwareItems.MOTHERBOARD_EATX_LEGACY_604.get();
        final Item card = EraParts.cardFor(board, GpuSpec.class);
        final ItemStack fitting = EraNetwork.built(ComputingModule.LEGACY_SERVER.get(), board, card, card, card, card);
        final ItemStack full = EraNetwork.built(ComputingModule.LEGACY_SERVER.get(), board, card, card, card, card,
                card, card);
        final ComputerBuild right = ServerItem.build(fitting);
        final ComputerBuild over = ServerItem.build(full);
        helper.assertTrue(right != null && over != null, "both servers are built");
        helper.assertTrue(over.gpus().size() == EXPRESS_SLOTS, "four of the six cards work; got "
                + over.gpus().size());
        helper.assertTrue(over.validate().valid() == right.validate().valid(), "and the two over keep it from nothing: "
                + over.validate().problems());
        final List<ItemStack> idle = ServerItem.idleCards(ServerItem.hardware(full).nonEmptyItems());
        helper.assertTrue(idle.size() == 2 && idle.stream().allMatch(stack -> stack.is(card)),
                "the two are the idle ones; got " + idle);
        helper.assertTrue(ServerItem.idleCards(ServerItem.hardware(fitting).nonEmptyItems()).isEmpty(),
                "a server with a slot for each of its cards has none");
        helper.succeed();
    }

    /** The next system on a formatted disk starts with nothing the last one knew of its network. */
    @GameTest(template = ARENA, timeoutTicks = 100)
    public static void formattedSystem_leavesNoNameOrFirewallToTheNext(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(MACHINE);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    pc.console().setChosenHostname(HOST);
                    pc.console().setFirewall(Firewall.OPEN.turned(false));
                    pc.console().wipeSoftware();
                    helper.assertTrue(pc.console().chosenHostname().isEmpty(), "its name went with it; got "
                            + pc.console().chosenHostname());
                    helper.assertTrue(pc.console().firewall().equals(Firewall.OPEN), "and its firewall's rules");
                    helper.assertTrue(pc.console().services().units().isEmpty(), "and the services put on it");
                })
                .thenSucceed();
    }

    /** A stick copied with its files is one of its own: what is wiped off the copy stays on the stick. */
    @GameTest(template = ARENA)
    public static void copiedStick_inOnePocketKeepsFilesOfItsOwn(final GameTestHelper helper) {
        final Inventory pocket = helper.makeMockPlayer(GameType.CREATIVE).getInventory();
        final ItemStack stick = new ItemStack(ComputingModule.USB_FLASH_DRIVE.get());
        DiskFilesystem.write(stick, FILE, FileType.TXT, WORDS, Long.MAX_VALUE, FilesystemKind.HIERARCHICAL);
        final ItemStack copy = stick.copy();
        pocket.setItem(0, stick);
        pocket.setItem(1, copy);

        MachineIdentities.tellApart(pocket, stick);
        MachineIdentities.tellApart(pocket, copy);

        helper.assertTrue(DiskFilesystem.read(copy, FILE).orElse("").equals(WORDS), "the copy has the same files");
        DiskFilesystem.delete(copy, FILE);
        helper.assertFalse(DiskFilesystem.exists(copy, FILE), "wiped off the copy");
        helper.assertTrue(DiskFilesystem.read(stick, FILE).orElse("").equals(WORDS), "it stays on the stick");
        helper.succeed();
    }

    /** A shell inside a zone sees none of the disks of the machine the zone runs on. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void zoneShell_seesNoneOfTheMachinesDisks(final GameTestHelper helper) {
        final PersonalComputerBlockEntity machine = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(MACHINE, SOLARIX);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    for (final Zones.Verb verb : List.of(Zones.Verb.CREATE, Zones.Verb.INSTALL, Zones.Verb.BOOT)) {
                        final VirtualHosts.Result done = Zones.act(machine, verb, ZONE, 0, -1);
                        helper.assertTrue(done.ok(), verb + " " + ZONE + ": " + done.message().english());
                    }
                    helper.assertFalse(new ServerCliComputer(machine, helper.getLevel()).disks("").isEmpty(),
                            "the machine's own shell sees its disks");
                    final GuestKey key = GuestKey.zone(Zones.find(Zones.of(machine), ZONE).number());
                    final String seen = machine.asGuest(key, () -> {
                        helper.assertTrue(machine.guestRoot() != null, "the machine answers as the zone");
                        return new ServerCliComputer(machine, helper.getLevel()).disks("");
                    });
                    helper.assertTrue(seen.isEmpty(), "the zone's sees none; got " + seen);
                })
                .thenSucceed();
    }
}
