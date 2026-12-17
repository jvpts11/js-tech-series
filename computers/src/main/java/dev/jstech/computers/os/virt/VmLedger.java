/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.virt;

import java.util.List;
import java.util.Optional;

/**
 * What a server's virtual machines take of it (computers/docs/design/virtual-machines.md): what the host keeps for
 * itself, what its running guests are given, and what is left to give. A guest is given its cores and memory only
 * while it runs, and no more than is free; once given, nobody else has them.
 *
 * @param hypervisor what splits the server
 * @param hostCores  every core of every processor in the server
 * @param hostMb     the server's memory, in megabytes
 * @param keptCores  the cores the host keeps
 * @param keptMb     the memory the host keeps
 * @param givenCores the cores its running guests are given
 * @param givenMb    the memory its running guests are given
 */
public record VmLedger(Hypervisor hypervisor, int hostCores, int hostMb, int keptCores, int keptMb, int givenCores,
                       int givenMb) {

    /** Why a guest cannot start: not enough cores, or not enough memory. */
    public enum Shortfall {
        CORES, MEMORY
    }

    /** The ledger of a server with {@code cores} cores and {@code mb} of memory, holding {@code guests}. */
    public static VmLedger of(final Hypervisor hypervisor, final int cores, final int mb, final List<GuestVm> guests) {
        int givenCores = 0;
        int givenMb = 0;
        for (final GuestVm guest : guests) {
            if (guest.running()) {
                givenCores += guest.vcpus();
                givenMb += guest.memoryMb();
            }
        }
        return new VmLedger(hypervisor, cores, mb, hypervisor.keptCores(cores), Math.min(mb, hypervisor.keptMb()),
                givenCores, givenMb);
    }

    /** The cores left to give. */
    public int freeCores() {
        return Math.max(0, hostCores - keptCores - givenCores);
    }

    /** The memory left to give, in megabytes. */
    public int freeMb() {
        return Math.max(0, hostMb - keptMb - givenMb);
    }

    /** What stops {@code guest} from starting, or nothing when what it asks is free. */
    public Optional<Shortfall> shortfall(final GuestVm guest) {
        if (guest.vcpus() > freeCores()) {
            return Optional.of(Shortfall.CORES);
        }
        if (guest.memoryMb() > freeMb()) {
            return Optional.of(Shortfall.MEMORY);
        }
        return Optional.empty();
    }

    /** The capacity a guest of {@code vcpus} cores really has, in thousandths of one core, after what it pays. */
    public int guestCapacityPermille(final int vcpus) {
        return vcpus * (1_000 - hypervisor.overheadPercent() * 10);
    }
}
