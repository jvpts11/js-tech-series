/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.backup;

import dev.jstech.core.jstechseries.tier.Era;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * What holds Tape Libraries: a rack, a library topped at a row of it, and a Mainframe's Tape Library Module, a library
 * of its own at row 0 (computers/docs/design/servers-and-racks.md, computers/docs/design/computers.md). Each library
 * has its tapes in slots of the host's, its drive, and the work queued at that drive, which the Backup Service moves
 * along.
 */
public interface ITapeHost {

    /** The level it stands in. */
    @Nullable
    Level tapeLevel();

    /** The block it is addressed by: a rack's origin, a module's. */
    BlockPos tapeHostPos();

    /** The library topped at {@code row}: the era of its tapes, or none when no library is there. */
    @Nullable
    Era libraryEra(int row);

    /** The slots of {@link #tapes()} that are the tape slots of the library topped at {@code row}, in order. */
    List<Integer> tapeSlots(int row);

    /** Where its libraries' tapes are kept. */
    IItemHandlerModifiable tapes();

    /** Says what a tape holds changed in place, so it is kept with the world. */
    void tapesWritten();

    /** The drive of the library topped at {@code row}. */
    TapeDrive tapeDrive(int row);

    /** The work at the drive of the library topped at {@code row}, or none. */
    @Nullable
    TapeWork tapeWork(int row);

    /** Everything queued at the drive of the library topped at {@code row}, the one at the drive first. */
    List<TapeWork> tapeQueue(int row);

    /** Queues {@code work} at the drive of the library topped at {@code row}; false when its queue is full. */
    boolean queueTapeWork(int row, TapeWork work);

    /** Puts {@code next} at the drive of the library topped at {@code row} in place of the work there. */
    void continueTapeWork(int row, TapeWork next);

    /** Lets the work at the drive of the library topped at {@code row} go, done or cut short. */
    void tapeWorkDone(int row);
}
