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
import dev.jstech.computers.api.machine.Computers;
import dev.jstech.computers.api.machine.IComputer;
import dev.jstech.computers.api.machine.IPrompt;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.uuid.NodeUuid;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.TestAddon;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A rack's servers through the public API: each is a computer of its own that goes on being itself when the rack's
 * screen is turned to another, and is found again by its id; and a prompt stands in a folder by its name alone.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class RackApiGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos RACK = new BlockPos(2, 2, 2);
    private static final BlockPos COMPUTER = new BlockPos(2, 2, 2);
    private static final int SETTLE = 14;
    private static final int KVM_ROW = 2;

    private RackApiGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void rackServer_staysItselfWhenTheScreenIsTurned(final GameTestHelper helper) {
        helper.setBlock(RACK, ComputingModule.SERVER_RACK.get());
        final ServerRackBlockEntity rack = (ServerRackBlockEntity) helper.getBlockEntity(RACK);
        TestWorldBuilder.mountDefaultServer(rack, 0);
        TestWorldBuilder.mountDefaultServer(rack, 1);
        rack.getServers().setStackInSlot(KVM_ROW, new ItemStack(ComputingModule.KVM_SWITCH.get()));
        final IHostAddress address = IHostAddress.of(helper.absolutePos(RACK));
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    rack.setActiveChannel(0);
                    final IComputer first = Computers.at(helper.getLevel(), address).orElseThrow();
                    final NodeUuid own = first.node().orElseThrow();
                    rack.setActiveChannel(1);
                    final IComputer second = Computers.at(helper.getLevel(), address).orElseThrow();
                    helper.assertFalse(second.node().equals(Optional.of(own)), "the screen is on another server now");
                    helper.assertValueEqual(first.node(), Optional.of(own), "the id of the one opened before");
                    final String folder = "/srv";
                    helper.assertTrue(rack.unitHost(0).installOs(ResourceLocation.fromNamespaceAndPath(
                            JsComputers.MODID, "debian")) && rack.unitHost(1).installOs(
                            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "debian")), "both run Debian");
                    helper.assertTrue(first.files().makeFolder(folder).ok() || first.files().folderExists(folder),
                            "a folder to write in");
                    helper.assertTrue(first.files().write(folder + "/mine.txt", "here").ok(), "a file on the first");
                    helper.assertTrue(!second.files().exists(folder + "/mine.txt"), "is not on the one shown");
                    final IComputer found = Computers.at(helper.getLevel(), address, own).orElseThrow();
                    helper.assertTrue(found.files().exists(folder + "/mine.txt"), "and is found again by its id");
                    helper.assertTrue(Computers.at(helper.getLevel(), address, NodeUuid.random()).isEmpty(),
                            "an id that is not there finds nothing");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void prompt_standsInAFolderWhateverItIsCalled(final GameTestHelper helper) {
        TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(COMPUTER);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(Computers.at(helper.getLevel(), IHostAddress.of(
                        helper.absolutePos(COMPUTER))).filter(IComputer::ready).isPresent(), "the computer is up"))
                .thenExecute(() -> {
                    final IComputer computer = Computers.at(helper.getLevel(), IHostAddress.of(
                            helper.absolutePos(COMPUTER))).orElseThrow();
                    final IPrompt prompt = computer.prompt(TestAddon.PROBE, null);
                    final String root = prompt.prompt().text().contains("\\") ? "C:" : "/home";
                    final String odd = root + "/x & del y";
                    helper.assertTrue(computer.files().makeFolder(odd).ok(), "a folder with the shell's marks in it");
                    helper.assertTrue(prompt.standIn(odd), "is stood in");
                    helper.assertTrue(prompt.prompt().text().contains("x & del y"), "whole: " + prompt.prompt().text());
                    helper.assertFalse(prompt.standIn(root + "/nowhere"), "one that is not there is not");
                    final List<String> commands = prompt.commands();
                    helper.assertTrue(commands.contains("hostname") && prompt.knows("hostname")
                            && prompt.knows("HOSTNAME"), "it knows its own commands: " + commands);
                    helper.assertFalse(prompt.knows("mine"), "not a script's name");
                    helper.assertFalse(commands.contains("iql"),
                            "nor the network's command on a computer that is on none");
                })
                .thenSucceed();
    }
}
