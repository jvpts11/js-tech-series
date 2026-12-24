/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.PrinterBlockEntity;
import dev.jstech.computers.printer.Printers;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What is printed with no printer named goes to the one its Printers folder has as the default, and to the first when
 * none is, or when the default is linked no more.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class DefaultPrinterGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos COMPUTER = new BlockPos(4, 2, 4);
    private static final int SETTLE = 10;

    private DefaultPrinterGameTests() {
    }

    @GameTest(template = ARENA)
    public static void printing_withNoPrinterNamedFollowsTheDefault(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(COMPUTER);
        helper.setBlock(COMPUTER.south(), ComputingModule.PRINTER.get());
        helper.setBlock(COMPUTER.north(), ComputingModule.PRINTER.get());
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(Printers.of(helper.getLevel(), pc).size() == 2,
                        "both printers are linked"))
                .thenExecuteAfter(SETTLE, () -> {
                    final List<PrinterBlockEntity> printers = Printers.of(helper.getLevel(), pc);
                    helper.assertTrue(Printers.at(helper.getLevel(), pc, -1L) == printers.getFirst(),
                            "with no default it is the first");
                    pc.console().settings().setDefaultPrinter(printers.getLast().getBlockPos().asLong());
                    helper.assertTrue(Printers.at(helper.getLevel(), pc, -1L) == printers.getLast(),
                            "the default is the one that prints");
                    pc.console().settings().setDefaultPrinter(helper.absolutePos(COMPUTER.above()).asLong());
                    helper.assertTrue(Printers.defaultOf(helper.getLevel(), pc) == printers.getFirst(),
                            "a default that is no printer of the computer's any more is passed over");
                })
                .thenSucceed();
    }
}
