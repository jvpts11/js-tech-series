/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.abandoned.AbandonedBuilding;
import dev.jstech.computers.abandoned.AbandonedLoot;
import dev.jstech.computers.abandoned.AbandonedSoftware;
import dev.jstech.computers.api.JsComputersApi;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.TestAddon;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The programs other mods bring, where a player meets them: by the name typed for one, in the chests the recipe
 * viewers say one is found in, and left on a computer after their mod is gone.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class BroughtProgramGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos DESK = new BlockPos(3, 2, 3);
    private static final int SETTLE = 6;
    private static final int CHESTS = 300;
    private static final String GONE = "another_mod:old_agent";

    private BroughtProgramGameTests() {
    }

    /** One program's package goes by the path of another's id: the name is the package's, the whole id either's. */
    @GameTest(template = ARENA)
    public static void name_isThePackagesBeforeItIsAnId(final GameTestHelper helper) {
        final String typed = TestAddon.PROBE.getPath();
        helper.assertTrue(TestAddon.PROBE_GLASS.equals(named(typed)), "the package of that name; got " + named(typed));
        helper.assertTrue(TestAddon.PROBE.equals(named(TestAddon.PROBE.toString())), "by its whole id, the other");
        helper.assertTrue(TestAddon.PROBE.equals(named(TestAddon.COMMAND)), "and by its own package's name");
        helper.succeed();
    }

    /** None of this mod's programs goes by a name that is another's id, so every name means what it always meant. */
    @GameTest(template = ARENA)
    public static void name_ofOursIsNeverAnothersId(final GameTestHelper helper) {
        final List<String> wrong = new ArrayList<>();
        for (final ProgramSpec program : OsRegistry.programs()) {
            final ProgramSpec other = OsRegistry.getProgram(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
                    program.commandName().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_.-]", "_")));
            if (program.id().getNamespace().equals(JsComputers.MODID) && other != null && other != program) {
                wrong.add(program.id() + " goes by the id of " + other.id());
            }
        }
        helper.assertTrue(wrong.isEmpty(), String.join("; ", wrong));
        helper.succeed();
    }

    /** Where a viewer says a program is found, the building's chests do hold it now and then, whoever wrote it. */
    @GameTest(template = ARENA)
    public static void chests_holdWhatOtherModsBring(final GameTestHelper helper) {
        final ProgramSpec probe = JsComputersApi.program(TestAddon.PROBE).orElseThrow();
        final Era era = probe.era();
        AbandonedBuilding building = null;
        for (final AbandonedBuilding each : AbandonedBuilding.values()) {
            if (each.eras().contains(era) && AbandonedSoftware.programs(each, era).contains(probe)) {
                building = each;
                break;
            }
        }
        helper.assertTrue(building != null, "a building of " + era + " is said to hold the probe");
        final LootTable table = helper.getLevel().getServer().reloadableRegistries().getLootTable(ResourceKey.create(
                Registries.LOOT_TABLE, AbandonedLoot.table(building, era)));
        boolean ours = false;
        boolean theirs = false;
        for (int i = 0; i < CHESTS && !(ours && theirs); i++) {
            for (final ItemStack drawn : table.getRandomItems(new LootParams.Builder(helper.getLevel())
                    .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
                    .create(LootContextParamSets.CHEST))) {
                final ResourceLocation holds = drawn.get(ComputingComponents.MEDIA_PAYLOAD.get());
                ours |= holds != null && holds.getNamespace().equals(JsComputers.MODID);
                theirs |= holds != null && holds.getNamespace().equals(JsTests.MODID);
            }
        }
        helper.assertTrue(theirs, "the chests of " + building + " hold programs of another mod");
        helper.assertTrue(ours, "and this mod's as before");
        helper.succeed();
    }

    /** A program whose mod was taken out of the game is taken off a computer as any other, and the rest stay. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void program_ofAModThatIsGoneIsTakenOff(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer =
                TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(DESK);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    computer.console().install(GONE);
                    computer.console().install(TestAddon.PROBE.toString());
                    final ServerCliComputer shell = new ServerCliComputer(computer, helper.getLevel());
                    helper.assertTrue(shell.packageRemove("old_agent").ok(), "by the path of its id it is taken off");
                    helper.assertFalse(computer.console().isInstalled(GONE), "and is on the computer no more");
                    computer.console().install(GONE);
                    helper.assertTrue(shell.packageRemove(GONE).ok(), "by its whole id too, as Settings asks");
                    helper.assertFalse(computer.console().isInstalled(GONE), "and is gone again");
                    helper.assertTrue(computer.console().isInstalled(TestAddon.PROBE.toString()), "the others stay");
                    helper.assertFalse(shell.packageRemove("never_was").ok(), "one that never was is not found");
                })
                .thenSucceed();
    }

    private static ResourceLocation named(final String typed) {
        final ProgramSpec program = Programs.named(typed);
        return program == null ? null : program.id();
    }
}
