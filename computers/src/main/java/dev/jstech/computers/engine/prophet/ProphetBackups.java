/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.engine.prophet;

import dev.jstech.computers.database.Database;
import dev.jstech.computers.database.DatabaseFiles;
import dev.jstech.computers.database.DatabaseStore;
import dev.jstech.computers.database.DbTable;
import dev.jstech.computers.database.TableSeal;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.os.fs.SafeSnbt;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.iql.IqlTable;
import dev.jstech.computers.program.iql.query.IqlDialect;
import dev.jstech.core.format.Unit;
import dev.jstech.core.format.UnitFormatter;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

/**
 * RMAN, backups that know the engine (computers/docs/design/databases.md): a database written out whole, its tables,
 * rows, indexes and triggers, into a backup set beside the engine's data on the Mainframe's disk, where the Backup
 * Console and the tape library take it like any file, as many files as its text needs; and read back. A table of items
 * comes back empty: items that left the network never come back from a backup, or they would be twice. A blockchain
 * table stays as it is: what may only be added to is never turned back.
 */
final class ProphetBackups {

    private static final List<String> COLUMNS = List.of("database", "server", "path", "day", "size");
    private static final long TICKS_PER_DAY = 24_000L;
    private static final String SET = ".bkp";

    private ProphetBackups() {
    }

    static IqlEngine.Outcome backup(final ProphetContext ctx, final IProphetCommand.Backup backup) {
        return backup.restore() ? restore(ctx, backup.database()) : write(ctx, backup.database());
    }

    static IqlEngine.Outcome list(final ProphetContext ctx) {
        final List<List<Text>> rows = new ArrayList<>();
        for (final ProphetEstate.BackupSet set : ctx.estate().backups()) {
            rows.add(List.of(Text.literal(set.database()), Text.literal(set.host()), Text.literal(set.path()),
                    Text.literal(Long.toString(set.day())), Text.literal(size(set.bytes()))));
        }
        return new IqlEngine.Outcome(true, ProphetDbTexts.BACKUPS_LISTED.with(rows.size()), List.of(),
                new IqlTable(COLUMNS, rows));
    }

    private static IqlEngine.Outcome write(final ProphetContext ctx, final String name) {
        final DatabaseStore store = DatabaseStore.of(ctx.level().getServer());
        final Database database = store.named(ctx.core().networkUuid().value(), name);
        if (database == null) {
            return ProphetContext.fail(ProphetDbTexts.NO_DATABASE.with(name));
        }
        final Optional<NetworkHosts.Host> host = ctx.mainframeHost();
        if (host.isEmpty()) {
            return ProphetContext.fail(ProphetDbTexts.NO_FILE_HOST.text());
        }
        final long day = ctx.level().getDayTime() / TICKS_PER_DAY;
        final String file = database.name().toLowerCase(Locale.ROOT) + "_" + day + SET;
        final String path = DatabaseFiles.inDataFolder(host.get(), IqlDialect.PROPHET, file);
        final String text = DatabaseStore.written(database).toString();
        if (!DatabaseFiles.writeText(ctx.level(), host.get(), path, text)) {
            return ProphetContext.fail(ProphetDbTexts.BACKUP_FAILED.with(path));
        }
        final ProphetEstate.BackupSet set = new ProphetEstate.BackupSet(database.name(), host.get().hostname(), path,
                day, text.length());
        ctx.estate().backups().removeIf(old -> old.path().equals(path));
        ctx.estate().backups().addLast(set);
        while (ctx.estate().backups().size() > ProphetEstate.MOST_BACKUPS) {
            ctx.estate().backups().removeFirst();
        }
        ctx.save();
        return ProphetContext.ok(ProphetDbTexts.BACKED_UP.with(database.name(), path, host.get().hostname(),
                size(set.bytes())));
    }

    private static IqlEngine.Outcome restore(final ProphetContext ctx, final String name) {
        final ProphetEstate.BackupSet set = latest(ctx, name);
        if (set == null) {
            return ProphetContext.fail(ProphetDbTexts.NO_BACKUP.with(name));
        }
        final DatabaseStore store = DatabaseStore.of(ctx.level().getServer());
        final Database current = store.named(ctx.core().networkUuid().value(), name);
        if (current != null && holdsItems(current)) {
            return ProphetContext.fail(ProphetDbTexts.RESTORE_HOLDS.with(current.name()));
        }
        final NetworkHosts.Host host = hostNamed(ctx, set.host()).or(ctx::mainframeHost).orElse(null);
        final String text = host == null ? null : DatabaseFiles.readText(ctx.level(), host, set.path());
        final CompoundTag tag = text == null ? null : parsed(text);
        if (tag == null) {
            return ProphetContext.fail(ProphetDbTexts.RESTORE_FAILED.with(set.path()));
        }
        final Database written = databaseIn(tag);
        if (written == null) {
            return ProphetContext.fail(ProphetDbTexts.RESTORE_FAILED.with(set.path()));
        }
        /*
         * A backup is text on a disk, its database's id in it, and anybody may write another's there: the database
         * that goes by that id now keeps it, whoever's it is, and what is restored gets one of its own.
         */
        final Database holder = store.byId(written.id());
        final Database restored = holder == null || holder == current ? written
                : DatabaseStore.readAs(tag, UUID.randomUUID());
        for (final DbTable table : restored.tables().values()) {
            table.held().clear();
            table.extras().clear();
        }
        restored.attach(ctx.core().networkUuid().value());
        final boolean chains = current != null && keepChains(current, restored);
        if (current != null) {
            store.remove(current.id());
        }
        store.put(restored);
        store.changed();
        return ProphetContext.ok((chains ? ProphetDbTexts.RESTORED_CHAINS : ProphetDbTexts.RESTORED)
                .with(restored.name(), set.path(), set.day()));
    }

    /*
     * Leaves in {@code restored} each blockchain table of {@code current} as it is now, with its indexes and its
     * triggers: its rows are only ever added, so no backup turns them back. Whether there was any.
     */
    private static boolean keepChains(final Database current, final Database restored) {
        boolean any = false;
        for (final DbTable table : current.tables().values()) {
            if (table.seal() != TableSeal.BLOCKCHAIN) {
                continue;
            }
            any = true;
            restored.removeTable(table.name());
            restored.putTable(table);
            current.indexes().forEach((name, index) -> {
                if (index.table().equalsIgnoreCase(table.name())) {
                    restored.indexes().put(name, index);
                }
            });
            current.triggers().forEach((name, trigger) -> {
                if (trigger.table().equalsIgnoreCase(table.name())) {
                    restored.triggers().put(name, trigger);
                }
            });
        }
        return any;
    }

    @Nullable
    private static ProphetEstate.BackupSet latest(final ProphetContext ctx, final String name) {
        final Iterator<ProphetEstate.BackupSet> newestFirst = ctx.estate().backups().descendingIterator();
        while (newestFirst.hasNext()) {
            final ProphetEstate.BackupSet set = newestFirst.next();
            if (set.database().equalsIgnoreCase(name)) {
                return set;
            }
        }
        return null;
    }

    private static boolean holdsItems(final Database database) {
        for (final DbTable table : database.tables().values()) {
            if (table.items() && table.itemCount() > 0) {
                return true;
            }
        }
        return false;
    }

    private static Optional<NetworkHosts.Host> hostNamed(final ProphetContext ctx, final String hostname) {
        for (final NetworkHosts.Host host : HostIndex.hostsOf(ctx.level(), ctx.core().networkUuid())) {
            if (host.hostname().equalsIgnoreCase(hostname)) {
                return Optional.of(host);
            }
        }
        return Optional.empty();
    }

    /* The database a backup's text says, or null when it says none: a text put in its place, or one changed by hand. */
    @Nullable
    private static Database databaseIn(final CompoundTag tag) {
        try {
            return DatabaseStore.read(tag);
        } catch (final RuntimeException notOne) {
            return null;
        }
    }

    @Nullable
    private static CompoundTag parsed(final String text) {
        return SafeSnbt.read(text).orElse(null);
    }

    private static String size(final long bytes) {
        return UnitFormatter.forCurrentLocale().compact(bytes, Unit.BYTES);
    }
}
