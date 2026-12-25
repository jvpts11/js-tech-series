/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.os.devices.DeviceMap;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.FetchCommand;
import dev.jstech.computers.program.cli.FetchView;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * fetch comes with every system of the Transition era and after, and the view it hands the terminal carries the
 * system's logo and the machine's readout.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class FetchGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos AT = new BlockPos(2, 2, 2);

    private FetchGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void fetch_comesWithASystemOfTheTransitionOn(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = TestWorldBuilder.forGameTest(helper).placeMainframeWithSystem(AT,
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "nixos"));
        helper.startSequence()
                .thenExecuteAfter(10, () -> {
                    final ServerCliComputer shell = new ServerCliComputer(mainframe, helper.getLevel());
                    helper.assertTrue(new FetchCommand().available(shell), "NixOS, a system of the Transition, has it");
                    final ICliComputer.SystemInfo info = shell.systemInfo();
                    helper.assertTrue(info != null, "the system answers for itself");
                    final FetchView.Parsed view = FetchView.parse(String.join("\n", FetchView.screen(shell, info)));
                    helper.assertTrue(!view.logo().isEmpty(), "the view carries the system's logo");
                    helper.assertTrue(view.user().endsWith("@" + info.hostname()), "who is signed in, at the machine");
                    helper.assertTrue(view.fields().size() >= 9, "and the readout; got " + view.fields());
                    final DeviceMap parts = shell.devices();
                    helper.assertTrue(view.fields().stream().anyMatch(field -> field.labelKey().endsWith(".cpu")
                                    && field.value().contains(parts.processors().getFirst().english())),
                            "the processor by its name; got " + view.fields());
                    helper.assertTrue(view.fields().stream().anyMatch(field -> field.labelKey().endsWith(".host")
                                    && field.value().equals(parts.board().english())),
                            "the machine by its board; got " + view.fields());
                    helper.assertTrue(view.fields().stream().noneMatch(field -> field.value().equals("fetch")),
                            "the terminal is the system's own; got " + view.fields());
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void fetch_isNotOnASystemOfAnEarlierEra(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = TestWorldBuilder.forGameTest(helper).placeMainframeWithSystem(AT,
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "freebsd"));
        helper.startSequence()
                .thenExecuteAfter(10, () -> helper.assertFalse(new FetchCommand().available(
                        new ServerCliComputer(mainframe, helper.getLevel())),
                        "FreeBSD, a system of the Legacy, never knew it"))
                .thenSucceed();
    }
}
