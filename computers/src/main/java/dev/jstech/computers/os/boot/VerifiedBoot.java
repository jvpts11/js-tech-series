/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.boot;

import dev.jstech.computers.os.FileSystemType;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.fs.RemovedFiles;
import dev.jstech.computers.os.fs.SystemTree;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * ChromoOS's Verified Boot (computers/docs/design/operating-systems.md): the system looks at its own files as it comes
 * up and puts back the ones that are gone, saying so while it does. It starts from its kernel, so one whose kernel is
 * gone has nothing to put it right with, and the machine stops at its page instead.
 *
 * <p>Only the files the system makes itself are put back. What a player keeps on the disk is never read nor written,
 * nor are the files of the programs installed on it.
 */
public final class VerifiedBoot {

    /** The one system that comes with it. */
    private static final String SYSTEM = "jsc:chromo_os";
    /** The file it starts from, which it cannot put back itself. */
    private static final String KERNEL = "boot/vmlinuz";
    /** How long putting the system right takes, however much of it is gone. */
    private static final int REPAIR_TICKS = 70;

    private VerifiedBoot() {
    }

    /** Whether {@code system} looks after its own files as it starts. */
    public static boolean guards(@Nullable final OsDef system) {
        return system != null && SYSTEM.equals(system.id().toString());
    }

    /** Whether the kernel on {@code disk} is gone, which is what the system needs to put the rest of itself right. */
    public static boolean kernelGone(final ItemStack disk) {
        return RemovedFiles.removed(disk, KERNEL);
    }

    /**
     * Puts back the files of the machine's own system that its disk goes without, as the system comes up, and answers
     * the check to show for it: {@code already}, the one a sudden shutdown asked for, when there was nothing to put
     * back. A live session has its system on a medium nothing is ever deleted from.
     */
    public static DiskCheck putRight(final IOsHost machine, final DiskCheck already) {
        final OsDef system = machine.installedOs();
        final ItemStack disk = machine.systemDisk();
        if (!guards(system) || disk == null || disk.isEmpty() || kernelGone(disk)) {
            return already;
        }
        final Set<String> own = new HashSet<>();
        for (final SystemTree.SystemFile file : SystemTree.files(system.platform(), false)) {
            own.add(SystemTree.key(file.path()));
        }
        if (!RemovedFiles.restoreWhere(disk, own::contains)) {
            return already;
        }
        machine.setChanged();
        final FileSystemType fs = already.isEmpty() ? FileSystemType.EXT4 : already.type();
        return new DiskCheck(DiskCheck.Look.CHROMO_REPAIR, fs, already.usedMb(), already.capacityMb(),
                already.kinds(), already.ticks() + REPAIR_TICKS);
    }
}
