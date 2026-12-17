/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.virt;

import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;
import java.util.Optional;

/**
 * What splits a server into virtual machines, each with its own share of the server's processor cores and memory
 * (computers/docs/design/virtual-machines.md). Splitting never makes capacity, it costs a little: the hypervisor
 * keeps a core and some memory for itself, and a full virtual machine pays a share of its own processors to run.
 * What it buys is independent servers in one box, different systems on the same hardware, and failures kept apart.
 */
public enum Hypervisor implements IStableName {

    /* Pakard's, on PK-UX: hpvmstatus, a guest's console in a window. */
    INTEGRITY_VM("integrity_vm", "Integrity VM", "hpvmapp", 1, 0, 1_536, 8, true),
    /* The SPARC T's: the control domain keeps an eighth of the threads; the firmware splits, so little is paid. */
    LOGICAL_DOMAINS("ldoms", "Logical Domains", "vntsd", 1, 8, 4_096, 2, true),
    /* Linux's own: QEMU on KVM, a process per guest. */
    KVM("kvm", "KVM", "qemu-system-x86_64", 1, 0, 1_024, 6, true),
    /* Harborer's containers: they share the host's system, so they keep little and pay little. */
    CONTAINERS("containers", "Harborer", "harborer-shim", 0, 0, 256, 1, false);

    private final String id;
    private final String shown;
    /* The process each running guest is on the host. */
    private final String process;
    /* The host's own share: the least cores it keeps, the part of every eight it keeps, and its memory. */
    private final int keepsCores;
    private final int keepsEighthsOf;
    private final int keepsMb;
    /* What a guest pays of its own processors to run, in percent. */
    private final int overheadPercent;
    /* Whether a guest is a whole machine with its own system, or shares the host's as a container does. */
    private final boolean full;

    private static final StableNames<Hypervisor> NAMES = StableNames.of(Hypervisor.class);

    Hypervisor(final String id, final String shown, final String process, final int keepsCores,
               final int keepsEighthsOf, final int keepsMb, final int overheadPercent, final boolean full) {
        this.id = id;
        this.shown = shown;
        this.process = process;
        this.keepsCores = keepsCores;
        this.keepsEighthsOf = keepsEighthsOf;
        this.keepsMb = keepsMb;
        this.overheadPercent = overheadPercent;
        this.full = full;
    }

    @Override
    public String serializedName() {
        return id;
    }

    /** The hypervisor as its maker names it. */
    public String shown() {
        return shown;
    }

    /** The process a running guest is on the host. */
    public String process() {
        return process;
    }

    /** The cores the host keeps of {@code cores}: its fixed least, or one of every eight it has, whichever is more. */
    public int keptCores(final int cores) {
        final int share = keepsEighthsOf > 0 ? cores / keepsEighthsOf : 0;
        return Math.min(Math.max(0, cores), Math.max(keepsCores, share));
    }

    /** The memory the host keeps for itself, in megabytes. */
    public int keptMb() {
        return keepsMb;
    }

    /** What a guest pays of its own processors to run, in percent. */
    public int overheadPercent() {
        return overheadPercent;
    }

    /** Whether each guest is a whole machine with a system of its own. */
    public boolean full() {
        return full;
    }

    /** The hypervisor that answers to {@code id}, if any. */
    public static Optional<Hypervisor> byId(final String id) {
        return Optional.ofNullable(NAMES.find(id));
    }
}
