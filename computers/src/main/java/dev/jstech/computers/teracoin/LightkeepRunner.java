/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.teracoin;

import dev.jstech.computers.machine.FileService;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.printer.Printers;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.Programs;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/**
 * A computer's Lightkeep at work (computers/docs/design/teracoin.md, "Ethera"): while it runs, the computer on, it
 * signs once a second for every validator key file the computer holds, as this machine. A copy of a key signing on a
 * second machine in the same epoch is slashed: the chain sees two signers.
 */
public final class LightkeepRunner {

    private LightkeepRunner() {
    }

    /** A tick of the computer {@code host}, standing at {@code at}: its client signs when the second is due. */
    public static void tick(final IOsHost host, final ServerLevel level, final BlockPos at) {
        final ComputerConsoleState console = host.console();
        if (console == null) {
            return;
        }
        final LightkeepClient client = console.lightkeep();
        if (!client.running() || !host.isRunning() || !console.isInstalled(Programs.LIGHTKEEP.toString())
                || !client.secondDue()) {
            return;
        }
        final long now = level.getGameTime();
        final FileService files = host.services() == null ? null : host.services().files();
        if (client.scanDue(now) && files != null) {
            client.found(ValidatorKeys.all(files, host), now);
        }
        if (client.keys().isEmpty()) {
            return;
        }
        final TeracoinState state = TeracoinState.of(level.getServer());
        final String machine = MinerRunner.machineKey(host, level, at);
        final String name = Printers.machineName(host);
        final String address = StakingPools.address(level, host);
        for (final ValidatorKeys.KeyFile key : client.keys()) {
            client.signed(key.index(), state.staking().sign(state.ethera(), key.index(), key.secret(), machine, name,
                    address, now));
        }
        state.setDirty();
    }
}
