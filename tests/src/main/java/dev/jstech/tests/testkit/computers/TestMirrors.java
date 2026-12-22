/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.testkit.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.mirror.MirrorChange;
import dev.jstech.computers.mirror.MirrorDisk;
import dev.jstech.computers.mirror.MirrorIndex;
import dev.jstech.computers.mirror.MirrorRepositories;
import dev.jstech.computers.mirror.MirrorRepository;
import dev.jstech.computers.mirror.MirrorServers;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.sigma.pack.Packed;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Puts a Mirror Server on a test's machine, filled as a player's never starts out: every repository whole, and a
 * players' repository anyone may publish to. For the tests of what a Mirror serves, which are not about how one is
 * filled.
 */
public final class TestMirrors {

    private static final ResourceLocation SYSTEM = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "ubuntu");
    private static final MirrorRepository PLAYERS = MirrorRepositories.player("players");
    private static final MirrorChange BROUGHT = new MirrorChange(1, 0, 1, MirrorChange.How.UPLOADED, "the test");

    private TestMirrors() {
    }

    /**
     * Makes {@code machine} a whole Mirror Server. A machine whose system keeps no files, as MC-NET keeps none, takes
     * Ubuntu, as a player would give it what the program runs on; a Mainframe with no disk, or with one too small for
     * it, takes a larger one first. No Vintage machine is one: it runs no Linux, and its memory holds no such program.
     */
    public static void whole(final AbstractComputerBlockEntity machine) {
        final OsDef system = machine.installedOs();
        final boolean keepsFiles = system != null && system.platform() != Platform.MC_NET;
        if (!keepsFiles && !machine.installOs(SYSTEM) && !(largerDisk(machine) && machine.installOs(SYSTEM))) {
            throw new GameTestAssertException("the machine at " + machine.getBlockPos().toShortString()
                    + " has no disk to keep a mirror on");
        }
        machine.console().install(MirrorServers.PROGRAM.toString());
        final ServerCliComputer shell = shell(machine);
        for (final MirrorRepository repository : MirrorRepositories.ALL) {
            final List<MirrorIndex.Entry> all = MirrorRepositories.catalogue(repository);
            if (!MirrorDisk.add(shell, repository, all, BROUGHT)) {
                throw new GameTestAssertException("the mirror could not keep " + repository.id());
            }
        }
        MirrorDisk.makePlayer(shell, PLAYERS, MirrorDisk.Release.OPEN);
    }

    /**
     * Lays a line south from the Mainframe at {@code mainframe} to a computer that is a whole Mirror Server: for a
     * Mainframe that has no system yet to run one itself.
     */
    public static void across(final TestWorldBuilder world, final BlockPos mainframe) {
        world.setBlock(mainframe.south(), ComputingModule.HBW_CABLE);
        world.setBlock(mainframe.south(2), ComputingModule.PERSONAL_ROUTER.get());
        world.setBlock(mainframe.south(3), ComputingModule.ETHERNET_CABLE);
        whole(world.placeRunningPersonalComputer(mainframe.south(4), SYSTEM));
    }

    /** Publishes the player's package {@code text} to the mirror on {@code machine}; whether it was kept. */
    public static boolean publish(final AbstractComputerBlockEntity machine, final String text) {
        final Packed packed = Packed.read(text);
        return packed != null && MirrorDisk.publish(shell(machine), PLAYERS, new MirrorIndex.Entry(
                packed.manifest().name(), packed.manifest().version(), 1, "sigma"), text, BROUGHT);
    }

    /** The player's package {@code name} as the mirror on {@code machine} keeps it, or null when it keeps none. */
    @Nullable
    public static String published(final AbstractComputerBlockEntity machine, final String name) {
        return MirrorDisk.playerPackages(shell(machine)).get(name);
    }

    /* Puts a disk with room for a whole mirror first in a Mainframe; whether {@code machine} is one. */
    private static boolean largerDisk(final AbstractComputerBlockEntity machine) {
        if (!(machine instanceof MainframeBlockEntity mainframe)) {
            return false;
        }
        mainframe.getInventory().setStackInSlot(MainframeBlockEntity.DISK_SLOTS_START,
                new ItemStack(ComputingModule.disk(StorageTier.HDD, DiskSize.GB_500)));
        return true;
    }

    private static ServerCliComputer shell(final AbstractComputerBlockEntity machine) {
        if (!(machine.getLevel() instanceof ServerLevel level) || !(machine instanceof IComputerTerminalHost host)) {
            throw new IllegalStateException("a mirror is put on a machine of the server's world with a terminal");
        }
        return new ServerCliComputer(host, level);
    }
}
