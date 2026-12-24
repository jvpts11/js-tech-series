/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.backup;

import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.ServerServices;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.eventlog.NetworkEvents;
import dev.jstech.computers.hardware.EraStorage;
import dev.jstech.computers.machine.DriveTable;
import dev.jstech.computers.mainframe.AbstractMainframeModuleBlockEntity;
import dev.jstech.computers.operation.IndexUpkeep;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.OperationStatements;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.operation.payload.files.FileAccess;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.fs.BackupFile;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.FsPaths;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.Text;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

/**
 * The Backup Service at work: it runs a job, writing a backup of the network onto a tape of a Tape Library or into a
 * file on another server's drive, and restores one, its items through the network's book of losses so no item comes
 * back twice (computers/docs/design/programs.md). A tape winds before it reads or writes, so a job on a library waits
 * at its drive, and the library's rack moves it along every tick; a drive writes at once.
 */
public final class BackupService {

    /** The folder on a server's drive its backups are written into. */
    public static final String FOLDER = "Backups";

    private BackupService() {
    }

    /**
     * How a run or a restore went: its result, and what to tell the player.
     *
     * @param result how the job's run stands
     * @param said   what to tell whoever asked
     */
    public record Outcome(BackupJob.RunState result, Text said) {
    }

    /** The service running on {@code network}, or null when none runs there. */
    @Nullable
    public static ServerServices.Host serviceOf(final ServerLevel level, @Nullable final NetworkUuid network) {
        return ServerServices.find(level, network, Programs.BACKUP_SERVICE);
    }

    /**
     * Runs the job called {@code name} of the service at {@code host} now, for {@code network}: by hand, from the
     * console, or as its Automation Engine job.
     */
    public static Outcome run(final ServerLevel level, final NetworkUuid network, final ServerServices.Host host,
                              final String name) {
        final BackupJobs jobs = host.holder().backupsAt(host.slot());
        final BackupJob job = jobs == null ? null : jobs.named(name);
        if (job == null) {
            return new Outcome(BackupJob.RunState.NEVER, BackupTexts.NO_JOB.with(name));
        }
        if (job.result() == BackupJob.RunState.RUNNING && underWay(level, network, job)) {
            return new Outcome(BackupJob.RunState.RUNNING, BackupTexts.BUSY.with(job.name()));
        }
        final Outcome outcome = job.target().library() ? toLibrary(level, network, host, job)
                : toDrive(level, network, host, job);
        // Where its library stands now and who is beside it, so a rack that moves before the next run is found again.
        jobs.put(job.aimedAt(whereNow(level, network, job.target())).ran(level.getDayTime(), outcome.result()));
        host.changed();
        return outcome;
    }

    /**
     * Restores the backup {@code id} onto {@code network}: of it, {@code parts}, and the system images of the
     * computers {@code images} names. One on a drive comes back at once; one on a tape waits for the library's drive
     * to wind to it.
     */
    public static Text restore(final ServerLevel level, final NetworkUuid network, final UUID id,
                               final Set<BackupPart> parts, final Set<UUID> images) {
        final BackupArchive.Backup backup = BackupArchive.of(level).get(id);
        if (backup == null) {
            return BackupTexts.MISSING.text();
        }
        for (final TapeLibrary library : TapeLibrary.of(level, network)) {
            final int tape = library.tapeHolding(id);
            if (tape >= 0) {
                // Every tape it spans is wound to in turn: one missing is said now, not after the wind.
                final int missing = missingPart(library, id);
                if (missing > 0) {
                    return BackupTexts.PART_MISSING.with(missing);
                }
                final TapeWork.Read work = new TapeWork.Read(id, backup.job(), network, parts, images, 1);
                return library.host().queueTapeWork(library.row(), work) ? BackupTexts.WINDING.with(tape + 1)
                        : BackupTexts.QUEUE_FULL.text();
            }
        }
        if (BackupHolders.onDrive(level, network, id) == null) {
            return BackupTexts.MISSING.text();
        }
        final Restored restored = apply(level, network, backup, parts, images);
        return BackupTexts.RESTORED.with(restored.items(), restored.machines());
    }

    /**
     * What restoring {@code backup} puts back: its items through the book of losses, then the rest of {@code parts}.
     * Each item comes back only as far as the network has room for it, and only that much is marked given back.
     */
    public static Restored apply(final ServerLevel level, final NetworkUuid network,
                                 final BackupArchive.Backup backup, final Set<BackupPart> parts,
                                 final Set<UUID> images) {
        long items = 0L;
        if (parts.contains(BackupPart.ITEMS) && backup.parts().contains(BackupPart.ITEMS)) {
            final NetworkLosses losses = NetworkLosses.of(level);
            final LossBook<StorageKey> book = losses.book(network);
            final NetworkStorage storage = NetworkStorage.of(level, network);
            final Map<StorageKey, Long> held = BackupContents.items(level, backup.content());
            for (final Map.Entry<StorageKey, Long> back : book.wouldRestore(held, backup.madeAt()).entrySet()) {
                final long put = storage.insert(back.getKey(), back.getValue());
                book.giveBack(back.getKey(), put, backup.madeAt());
                items += put;
            }
            losses.changed();
        }
        final Set<BackupPart> rest = EnumSet.noneOf(BackupPart.class);
        for (final BackupPart part : parts) {
            if (part != BackupPart.ITEMS && backup.parts().contains(part)) {
                rest.add(part);
            }
        }
        final int machines = rest.isEmpty() ? 0
                : BackupContents.restore(level, network, backup.content(), rest, images);
        logged(level, network, OperationRecord.TYPE_RESTORE, backup.job(), items);
        return new Restored(items, machines);
    }

    /*
     * A backup made or put back, written in the network's Operations log as a BACKUP or a RESTORE of the job it was
     * made by, with the items it kept or gave back (computers/docs/design/operations.md, "What the log shows").
     */
    /* The network a Tape Library's host is on: a rack's, or the Mainframe's whose module it is; null for none. */
    @Nullable
    private static NetworkUuid networkOf(final ITapeHost host) {
        if (host instanceof IServerHost rack) {
            return rack.networkUuid();
        }
        if (host instanceof AbstractMainframeModuleBlockEntity module && module.mainframe() != null) {
            return module.mainframe().networkUuid();
        }
        return null;
    }

    private static void logged(final ServerLevel level, final NetworkUuid network, final byte type, final String job,
                               final long items) {
        final MainframeBlockEntity mainframe = DataWires.mainframeOf(level, network);
        if (mainframe == null) {
            return;
        }
        final OperationRecord made = new OperationRecord(type, StorageKey.of(IndexUpkeep.icon(Items.BARREL,
                Component.literal(job))), items, items, OperationRecord.STATUS_COMPLETED, List.of());
        final String statement = OperationStatements.current();
        mainframe.recordOperation(statement == null || statement.isBlank() ? made : made.withQuery(statement));
    }

    /**
     * What a restore put back.
     *
     * @param items    how many items came back
     * @param machines how many computers were written
     */
    public record Restored(long items, int machines) {
    }

    /**
     * One tick of the drives of the Tape Libraries {@code host} holds in its first {@code rows} rows that have work: a
     * drive with none under way takes the next, a winding one winds, and one that got there reads or writes. Work whose
     * library or tape went is cut short.
     */
    public static void tick(final ServerLevel level, final ITapeHost host, final int rows) {
        for (int row = 0; row < rows; row++) {
            final TapeWork work = host.tapeWork(row);
            if (work == null) {
                continue;
            }
            final TapeLibrary library = TapeLibrary.at(host, row);
            final TapeDrive drive = host.tapeDrive(row);
            if (library == null || drive.busy() && library.tape(drive.tape()).isEmpty()) {
                stop(level, host, row, work, BackupJob.RunState.INTERRUPTED);
                continue;
            }
            if (!drive.busy()) {
                begin(level, library, work);
                continue;
            }
            drive.tick();
            if (drive.there()) {
                finish(level, library, work);
            }
        }
    }

    /*
     * The first part of the backup {@code id} that no tape of {@code library} holds, or 0 when it has them all. Only
     * the last part says for sure how many there are, so they are looked for one after another up to it.
     */
    private static int missingPart(final TapeLibrary library, final UUID id) {
        for (int part = 1; ; part++) {
            final int tape = library.tapeHolding(id, part);
            if (tape < 0) {
                return part;
            }
            if (part >= library.contents(tape).spotOf(id, part).parts()) {
                return 0;
            }
        }
    }

    /* A backup onto a Tape Library: taken now, written once the drive has wound the tape to its end. */
    private static Outcome toLibrary(final ServerLevel level, final NetworkUuid network,
                                     final ServerServices.Host host, final BackupJob job) {
        final TapeLibrary library = TapeLibrary.find(level, network, job.target());
        if (library == null || library.tapes() == 0) {
            return new Outcome(BackupJob.RunState.NO_TARGET, BackupTexts.NO_TARGET.with(job.name()));
        }
        final BackupContents.Captured captured = BackupContents.capture(level, network, job.parts(),
                library.format().era());
        final long size = Math.max(1L, Math.ceilDiv(captured.weight(), StorageKey.MB_EQ_PER_ITEM));
        // A backup larger than one tape's room goes on as many as it takes; only all of them full refuses it.
        final int parts = library.partsFor(size);
        if (parts == 0) {
            return new Outcome(BackupJob.RunState.NO_ROOM, BackupTexts.NO_ROOM.with(job.name()));
        }
        final BackupArchive.Backup backup = new BackupArchive.Backup(UUID.randomUUID(), job.name(),
                level.getGameTime(), level.getDayTime(), job.parts(), captured.weight(), captured.items(),
                captured.content(), network.value());
        final TapeWork.Write work = new TapeWork.Write(backup, size, host.holder().getBlockPos().asLong(), host.slot(),
                0L, 1, parts);
        if (!library.host().queueTapeWork(library.row(), work)) {
            return new Outcome(BackupJob.RunState.NO_TARGET, BackupTexts.QUEUE_FULL.text());
        }
        // The library's block saves the work and the world what it writes, so the two outlast a chunk let go.
        BackupArchive.of(level).park(backup);
        return new Outcome(BackupJob.RunState.RUNNING, BackupTexts.QUEUED.with(job.name()));
    }

    /* A backup onto another server's drive: a file naming the backup, weighing what the backup weighs there. */
    private static Outcome toDrive(final ServerLevel level, final NetworkUuid network, final ServerServices.Host host,
                                   final BackupJob job) {
        final BackupJob.Target target = job.target();
        final NetworkMachines.Machine server = NetworkMachines.writtenAs(level, network,
                new NodeUuid(target.server()));
        final List<ItemStack> drives = server == null ? List.of() : server.host().diskStacks();
        if (server == null || target.drive() < 0 || target.drive() >= drives.size()
                || drives.get(target.drive()).isEmpty()) {
            return new Outcome(BackupJob.RunState.NO_TARGET, BackupTexts.NO_TARGET.with(job.name()));
        }
        final ItemStack drive = drives.get(target.drive());
        final Era era = DiskFilesystem.eraOf(drive);
        final FilesystemKind kind = FileAccess.filesystemKindOf(server.host());
        final BackupContents.Captured captured = BackupContents.capture(level, network, job.parts(), era);
        final UUID id = UUID.randomUUID();
        final String content = new BackupFile(id, EraStorage.bytesOfWeight(era, captured.weight())).write();
        if (kind == FilesystemKind.NONE || !DiskFilesystem.mkdirs(drive, FOLDER, kind)) {
            return new Outcome(BackupJob.RunState.NO_TARGET, BackupTexts.NO_TARGET.with(job.name()));
        }
        final String path = DiskFilesystem.uniquePath(drive, FsPaths.join(FOLDER, job.name()), ".bak", content);
        final DiskFilesystem.WriteResult wrote = DiskFilesystem.write(drive, path, FileType.BAK, content,
                DriveTable.freeWeightOf(drive), kind, level.getDayTime());
        if (wrote != DiskFilesystem.WriteResult.OK) {
            return wrote == DiskFilesystem.WriteResult.DISK_FULL
                    ? new Outcome(BackupJob.RunState.NO_ROOM, BackupTexts.NO_ROOM.with(job.name()))
                    : new Outcome(BackupJob.RunState.NO_TARGET, BackupTexts.NO_TARGET.with(job.name()));
        }
        server.host().setChanged();
        BackupArchive.of(level).put(new BackupArchive.Backup(id, job.name(), level.getGameTime(), level.getDayTime(),
                job.parts(), captured.weight(), captured.items(), captured.content(), network.value()));
        BackupHolders.prune(level, network, job.name(), BackupHolders.KEPT_UNSEEN);
        logged(level, network, OperationRecord.TYPE_BACKUP, job.name(), captured.items());
        return new Outcome(BackupJob.RunState.DONE, BackupTexts.WRITTEN.with(job.name()));
    }

    /**
     * {@code target} as a job writes it down now: a library with where it stands and a computer beside it, by which it
     * is found once it was moved; a drive by the node its server has now; as it is for one that is not there.
     */
    public static BackupJob.Target whereNow(final ServerLevel level, final NetworkUuid network,
                                            final BackupJob.Target target) {
        if (target.library()) {
            final TapeLibrary library = TapeLibrary.find(level, network, target);
            return library == null ? target : library.target();
        }
        final NetworkMachines.Machine server = NetworkMachines.writtenAs(level, network,
                new NodeUuid(target.server()));
        return server == null ? target : BackupJob.Target.disk(server.node().value(), target.drive());
    }

    /** Whether a running job's backup still waits at the drive of its library, rather than lost with its rack. */
    public static boolean underWay(final ServerLevel level, final NetworkUuid network, final BackupJob job) {
        final TapeLibrary library = job.target().library() ? TapeLibrary.find(level, network, job.target()) : null;
        if (library == null) {
            return false;
        }
        for (final TapeWork work : library.host().tapeQueue(library.row())) {
            if (work instanceof TapeWork.Write && work.job().equalsIgnoreCase(job.name())) {
                return true;
            }
        }
        return false;
    }

    /* The drive takes its next work: the tape it needs, wound from where its head is to where the work is done. */
    private static void begin(final ServerLevel level, final TapeLibrary library, final TapeWork work) {
        final TapeFormat format = library.format();
        if (work instanceof TapeWork.Write write) {
            final int tape = library.tapeWithAnyRoom();
            if (tape < 0) {
                stop(level, library.host(), library.row(), work, BackupJob.RunState.NO_ROOM);
                return;
            }
            final TapeContents on = library.contents(tape);
            library.drive().start(tape, format.windTicks(on.head(), on.used()), TapeDrive.State.WRITING);
        } else if (work instanceof TapeWork.Read read) {
            final int tape = library.tapeHolding(read.backup(), read.piece());
            if (tape < 0) {
                stop(level, library.host(), library.row(), work, BackupJob.RunState.INTERRUPTED);
                return;
            }
            final TapeContents on = library.contents(tape);
            library.drive().start(tape, format.windTicks(on.head(), on.spotOf(read.backup(), read.piece()).start()),
                    TapeDrive.State.READING);
        }
    }

    /* The tape got there: the backup is written after the last on it, or read back and restored. */
    private static void finish(final ServerLevel level, final TapeLibrary library, final TapeWork work) {
        final int tape = library.drive().tape();
        final TapeContents on = library.contents(tape);
        if (work instanceof TapeWork.Write write) {
            final long room = library.roomOn(tape);
            if (room <= 0L) {
                stop(level, library.host(), library.row(), work, BackupJob.RunState.NO_ROOM);
                return;
            }
            final BackupArchive.Backup backup = write.backup();
            final long piece = Math.min(room, write.size() - write.written());
            final boolean last = write.written() + piece >= write.size();
            library.write(tape, on.written(new TapeContents.Spot(backup.id(), on.used(), piece, backup.job(),
                    backup.clock(), backup.items(), write.part(), last ? write.part() : Math.max(write.parts(),
                    write.part() + 1))));
            if (!last) {
                // This tape is full: the rest of the backup goes on the next one with room, before any other work.
                library.drive().finish();
                library.host().continueTapeWork(library.row(), write.after(piece));
                return;
            }
            BackupArchive.of(level).put(backup);
            final NetworkUuid where = networkOf(library.host());
            if (where != null) {
                BackupHolders.prune(level, where, backup.job(), BackupHolders.KEPT_UNSEEN_ON_TAPE);
                logged(level, where, OperationRecord.TYPE_BACKUP, backup.job(), backup.items());
            }
            stop(level, library.host(), library.row(), work, BackupJob.RunState.DONE);
            return;
        }
        final TapeWork.Read read = (TapeWork.Read) work;
        final TapeContents.Spot spot = on.spotOf(read.backup(), read.piece());
        final BackupArchive.Backup backup = BackupArchive.of(level).get(read.backup());
        if (spot != null) {
            library.write(tape, on.wound(spot.start() + spot.size()));
        }
        // A backup on several tapes is read from each in turn, and restored once its last part is read.
        if (spot != null && spot.part() < spot.parts()) {
            library.drive().finish();
            library.host().continueTapeWork(library.row(), read.next());
            return;
        }
        if (spot == null || backup == null) {
            stop(level, library.host(), library.row(), work, BackupJob.RunState.INTERRUPTED);
            return;
        }
        final Restored restored = apply(level, read.network(), backup, read.parts(), read.images());
        said(level, read.network(), EventLevel.INFO, BackupTexts.RESTORED_JOB.with(read.job(), restored.items(),
                restored.machines()));
        stop(level, library.host(), library.row(), work, BackupJob.RunState.DONE);
    }

    /* Writes {@code what} came of a restore in the network's log: whoever asked for it left before the tape wound. */
    private static void said(final ServerLevel level, final NetworkUuid network, final EventLevel how,
                             final Text what) {
        NetworkEvents.record(level, network, how, null, "", what);
    }

    /* Takes what {@code library}'s tapes hold of the backup {@code id} off them; nothing for a library gone. */
    private static void wipe(@Nullable final TapeLibrary library, final UUID id) {
        for (int n = 0; library != null && n < library.slots(); n++) {
            if (library.contents(n).spotOf(id) != null) {
                library.write(n, library.contents(n).without(id));
            }
        }
    }

    /* Writes down how the last run of the job {@code name} ended, on the server at {@code row}; whether it has it. */
    private static boolean ended(final IServerHost at, final int row, final String name,
                                 final BackupJob.RunState how) {
        final BackupJobs jobs = at.backupsAt(row);
        final BackupJob job = jobs == null ? null : jobs.named(name);
        if (job == null) {
            return false;
        }
        jobs.put(job.ended(how));
        at.flushServices(row);
        return true;
    }

    /*
     * Ends the work at a drive, telling the job that wrote it, or whoever asked for the restore, how it ended. A backup
     * cut short leaves nothing on the tapes: what they hold of it restores nothing and would only take their room.
     */
    private static void stop(final ServerLevel level, final ITapeHost host, final int row,
                             final TapeWork work, final BackupJob.RunState how) {
        host.tapeDrive(row).finish();
        host.tapeWorkDone(row);
        if (how != BackupJob.RunState.DONE) {
            if (work instanceof TapeWork.Read read) {
                said(level, read.network(), EventLevel.WARN, BackupTexts.RESTORE_CUT.with(read.job()));
            } else if (work instanceof TapeWork.Write cut) {
                wipe(TapeLibrary.at(host, row), cut.backup().id());
                BackupArchive.of(level).unpark(cut.backup().id());
            }
        }
        if (work instanceof TapeWork.Write write
                && !(Loaded.blockEntity(level, BlockPos.of(write.serviceRack())) instanceof IServerHost at
                && ended(at, write.serviceRow(), write.job(), how))) {
            // The service's own rack was moved meanwhile: it is told where the network has it now.
            final ServerServices.Host service = serviceOf(level, networkOf(host));
            if (service != null) {
                ended(service.holder(), service.slot(), write.job(), how);
            }
        }
    }
}
