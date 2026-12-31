/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.os.HostScope;
import dev.jstech.computers.os.PackageManagerKind;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.teracoin.Coin;
import dev.jstech.computers.teracoin.MinerOffer;
import dev.jstech.computers.teracoin.MiningPool;
import dev.jstech.computers.teracoin.PoolDesk;
import dev.jstech.computers.teracoin.StakingPool;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** A pool kept from the prompt of its own server, one with no desktop to open a panel on. */
class PoolCommandsTest {

    private CliShell shell;
    private Fake computer;

    private static final MinerOffer OFFER = new MinerOffer("yard-1", "yard", "PC", "trc1yard", 1_000L, "pool-1");

    @BeforeEach
    void setUp() {
        this.shell = new CliShell(PoolCommands.all(), 100);
        this.computer = new Fake();
    }

    @Test
    void miningpool_saysHowThePoolStands() {
        final String said = this.said("miningpool");
        assertTrue(said.contains("pool-1"), said);
        assertTrue(said.contains("any miner"), said);
    }

    @Test
    void miningpool_setsItsFeeFromAPercentage() {
        assertEquals("The fee is 2.5% now.\n", this.said("miningpool fee 2.5%"));
        assertEquals(25, this.computer.mining.feePermille());
        assertEquals(1, this.computer.written);
        assertTrue(this.said("miningpool fee lots").contains("'lots' is no fee"), "a word is no fee");
        assertEquals(25, this.computer.mining.feePermille());
    }

    @Test
    void miningpool_takesAMinerThatAskedOnceItIsClosed() {
        this.said("miningpool closed");
        assertFalse(this.computer.mining.admits(OFFER), "a closed pool makes a miner ask");
        assertTrue(this.said("miningpool").contains("Asking to join (1)"), this.said("miningpool"));
        assertTrue(this.said("miningpool accept nobody").contains("no miner called 'nobody'"), "one that never asked");
        assertEquals("yard mines for the pool now.\n", this.said("miningpool accept yard"));
        assertTrue(this.computer.mining.admits(OFFER), "accepted, it mines");
    }

    @Test
    void stakingpool_isNamedAndPaysItsFeeWhereItIsTold() {
        assertEquals("The pool is called Iron Stake now.\n", this.said("stakingpool name Iron Stake"));
        assertEquals("The fee goes to eta1abc now.\n", this.said("stakingpool owner eta1abc"));
        assertEquals("stakingpool: 'eta1abd' is no address\n", this.said("stakingpool owner eta1abd"));
        assertEquals("eta1abc", this.computer.staking.feeAddress());
        assertEquals(2, this.computer.written);
    }

    private String said(final String line) {
        final StringBuilder text = new StringBuilder();
        for (final CliLine written : this.shell.run(line, this.computer).lines()) {
            text.append(written.text()).append('\n');
        }
        return text.toString();
    }

    /** A Debian server that runs both pools. */
    private static final class Fake implements ICliComputer {

        private final MiningPool mining = new MiningPool();
        private final StakingPool staking = new StakingPool("node");
        private int written;

        @Override
        public String name() {
            return "POOL-1";
        }

        @Override
        public Platform platform() {
            return Platform.LINUX;
        }

        @Override
        public PackageManagerKind packageManager() {
            return PackageManagerKind.APT;
        }

        @Override
        public ShellFamily shellFamily() {
            return ShellFamily.POSIX;
        }

        @Override
        public Era era() {
            return HardwareEra.STANDARD;
        }

        @Override
        public boolean hostIs(final HostScope scope) {
            return true;
        }

        @Override
        public List<ProgramInfo> programs() {
            return List.of(new ProgramInfo("miningpool", "jsc:mining_pool"),
                    new ProgramInfo("stakingpool", "jsc:staking_pool"));
        }

        @Override
        public PoolDesk<MiningPool> miningPool() {
            return new PoolDesk<>(this.mining, "pool-1", 0L, Coin.TRC::valid, () -> this.written++);
        }

        @Override
        public PoolDesk<StakingPool> stakingPool() {
            return new PoolDesk<>(this.staking, "pool-1", 0L, "eta1abc"::equals, () -> this.written++);
        }
    }
}
