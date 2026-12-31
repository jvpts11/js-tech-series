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
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.gui.UnixStyle;
import dev.jstech.computers.gui.UnixTheme;
import dev.jstech.computers.operation.payload.desktop.DesktopListings;
import dev.jstech.computers.os.DefaultPins;
import dev.jstech.computers.os.DesktopEnvironmentDef;
import dev.jstech.computers.os.OsBootstrap;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliCommands;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What the Linux desktops ship (computers/docs/design/operating-systems.md): the programs a desktop names as its own
 * are the ones it bundles, so each has a launcher where the real desktop keeps it.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class LinuxDesktopGameTests {

    private static final String ARENA = "empty";
    private static final List<String> LINUX_DESKTOPS = List.of("kde_plasma", "gnome", "cinnamon");
    private static final ResourceLocation DISKS = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "disks");
    /* The list of processes, which every desktop opens from its panel and lists in no menu. */
    private static final ResourceLocation PROCESSES = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "task_manager");
    private static final ResourceLocation GNOME = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "gnome");

    private LinuxDesktopGameTests() {
    }

    /** Every Linux desktop ships its disk tool, listed in its menu with no icon on the wallpaper, as the real ones. */
    @GameTest(template = ARENA)
    public static void linuxDesktops_shipTheirDiskToolInTheirMenu(final GameTestHelper helper) {
        int found = 0;
        for (final DesktopEnvironmentDef desktop : OsBootstrap.builtinDesktops()) {
            if (!LINUX_DESKTOPS.contains(desktop.id().getPath())) {
                continue;
            }
            found++;
            helper.assertTrue(desktop.bundles(DISKS), desktop.id() + " bundles its disk tool");
            helper.assertTrue(desktop.menuOnly().contains(DISKS), desktop.id() + " keeps it in its menu");
        }
        helper.assertTrue(found == LINUX_DESKTOPS.size(), "every Linux desktop is checked; found " + found);
        helper.succeed();
    }

    /**
     * A machine nobody pinned a program on shows what its desktop comes with; the first one unpinned goes from that
     * row, and what was chosen comes back from a save, an empty row too.
     */
    @GameTest(template = ARENA)
    public static void pins_areTheDesktopsUntilSomebodyChooses(final GameTestHelper helper) {
        final MainframeBlockEntity machine = machine(helper);
        helper.assertValueEqual(DesktopListings.pinsOf(machine),
                DefaultPins.of(OsRegistry.getDesktop(GNOME)), "what GNOME comes with");
        final ServerCliComputer cli = new ServerCliComputer(machine, helper.getLevel());
        CliCommands.shellFor(cli, 52).run("config unpin files", cli);
        final List<String> left = new ArrayList<>(DefaultPins.of(OsRegistry.getDesktop(GNOME)));
        left.remove("files");
        helper.assertValueEqual(DesktopListings.pinsOf(machine), left, "all of it but the one taken off");
        for (final String pinned : left) {
            CliCommands.shellFor(cli, 52).run("config unpin " + pinned, cli);
        }
        final CompoundTag saved = machine.console().settingsTag();
        machine.console().settings().setPinsChosen(false);
        machine.console().loadSettings(saved);
        helper.assertValueEqual(DesktopListings.pinsOf(machine), List.of(), "an emptied row stays empty");
        helper.succeed();
    }

    /** A machine from before the choice was kept: the row it started with is nobody's choice, any other one is. */
    @GameTest(template = ARENA)
    public static void pins_ofAnOlderMachineAreKeptWhereTheyWereChosen(final GameTestHelper helper) {
        final MainframeBlockEntity machine = machine(helper);
        machine.console().loadSettings(older(machine));
        helper.assertValueEqual(DesktopListings.pinsOf(machine), DefaultPins.of(OsRegistry.getDesktop(GNOME)),
                "one that never changed its row shows what its desktop comes with");
        machine.console().settings().setPinned(List.of("editor", "files"));
        machine.console().loadSettings(older(machine));
        helper.assertValueEqual(DesktopListings.pinsOf(machine), List.of("editor", "files"),
                "one that did keeps what was chosen");
        helper.succeed();
    }

    /** The theme of GNOME, Plasma and Cinnamon is kept with the machine. */
    @GameTest(template = ARENA)
    public static void unixStyle_isKeptWithTheMachine(final GameTestHelper helper) {
        final MainframeBlockEntity machine = machine(helper);
        final UnixStyle chosen = UnixStyle.DEFAULT.withTheme(UnixTheme.FEDORA).withTone(UnixStyle.Tone.SUN)
                .withAccent(0xE95420).withWarm(true);
        final ServerCliComputer cli = new ServerCliComputer(machine, helper.getLevel());
        CliCommands.shellFor(cli, 52).run("config unixstyle '" + chosen.encoded() + "'", cli);
        helper.assertValueEqual(machine.console().desktop().unixStyle(), chosen, "the setting takes the style");
        helper.assertValueEqual(DesktopListings.lookOf(machine, machine.console()), chosen.encoded(),
                "and the desktop is told it");
        final CompoundTag saved = machine.saveWithoutMetadata(helper.getLevel().registryAccess());
        machine.console().desktop().setUnixStyle(UnixStyle.DEFAULT);
        machine.loadWithComponents(saved, helper.getLevel().registryAccess());
        helper.assertValueEqual(machine.console().desktop().unixStyle(), chosen, "and it comes back from a save");
        helper.succeed();
    }

    /**
     * A program a desktop gives its own name to is one it bundles, or the list of processes its panel opens: the name
     * would otherwise go on nothing.
     */
    @GameTest(template = ARENA)
    public static void linuxDesktops_bundleWhatTheyName(final GameTestHelper helper) {
        for (final DesktopEnvironmentDef desktop : OsBootstrap.builtinDesktops()) {
            if (!LINUX_DESKTOPS.contains(desktop.id().getPath())) {
                continue;
            }
            for (final ResourceLocation named : desktop.nativeNames().keySet()) {
                helper.assertTrue(desktop.bundles(named) || PROCESSES.equals(named), desktop.id() + " bundles " + named
                        + ", which it names");
            }
        }
        helper.succeed();
    }

    /* The machine's settings as they were written before anything said whether its row was chosen. */
    private static CompoundTag older(final MainframeBlockEntity machine) {
        final CompoundTag saved = machine.console().settingsTag();
        for (final String key : saved.getAllKeys()) {
            saved.getCompound(key).remove("PinsChosen");
        }
        return saved;
    }

    /* A Fedora with GNOME. */
    private static MainframeBlockEntity machine(final GameTestHelper helper) {
        final BlockPos where = new BlockPos(2, 2, 2);
        helper.setBlock(where, ComputingModule.MAINFRAME.get());
        final MainframeBlockEntity machine = helper.getBlockEntity(where);
        TestWorldBuilder.installMainframeBuild(machine);
        machine.uninstallOs();
        helper.assertTrue(machine.installOs(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "fedora")),
                "Fedora goes on the machine");
        machine.console().install(GNOME.toString());
        machine.setBootedDesktopId(GNOME);
        return machine;
    }
}
