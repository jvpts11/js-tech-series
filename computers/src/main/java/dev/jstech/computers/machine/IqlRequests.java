/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.backup.BackupArchive;
import dev.jstech.computers.backup.BackupContents;
import dev.jstech.computers.backup.BackupHolders;
import dev.jstech.computers.backup.BackupPart;
import dev.jstech.computers.backup.BackupService;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.crafting.CraftCheck;
import dev.jstech.computers.database.DatabaseFiles;
import dev.jstech.computers.eventlog.NetworkEvent;
import dev.jstech.computers.eventlog.NetworkEventLog;
import dev.jstech.computers.messenger.MessengerRoom;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.IndexUpkeep;
import dev.jstech.computers.operation.MoveLabels;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.OperationStatements;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.operation.payload.social.MessengerActions;
import dev.jstech.computers.operation.payload.social.MessengerPlace;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.OperationPalette;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.program.iql.IIqlRequest;
import dev.jstech.computers.program.iql.IqlCheckCraft;
import dev.jstech.computers.program.iql.IqlComposed;
import dev.jstech.computers.program.iql.IqlExport;
import dev.jstech.computers.program.iql.IqlLifecycle;
import dev.jstech.computers.program.iql.IqlMigrate;
import dev.jstech.computers.program.iql.IqlRestore;
import dev.jstech.computers.program.iql.IqlScript;
import dev.jstech.computers.program.iql.IqlScrub;
import dev.jstech.computers.program.iql.IqlTable;
import dev.jstech.computers.program.iql.IqlTell;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

/**
 * Carries out the requests about the network's Operations and the upkeep of its storage that a statement makes
 * (computers/docs/design/operations.md): an Operation's life (PAUSE, RESUME, RETRY, SET PRIORITY), CHECK CRAFT,
 * RESTORE and EXPORT here, and MIGRATE, SCRUB and a composed Operation as the Operations they start.
 */
@TextHolder
final class IqlRequests {

    private final IComputerTerminalHost terminal;
    private final ServerLevel level;
    private final OperationsService operations;
    private final IqlService iql;

    private static final TextKey NO_SUCH_OPERATION = TextKey.of("jsc.iql.request.no_such_operation",
            "no Operation in flight has the id %s");
    private static final TextKey NO_SUCH_SETTLED = TextKey.of("jsc.iql.request.no_such_settled",
            "the log holds no failed, locked or discarded Operation with the id %s");
    static final TextKey NOTHING_STARTED = TextKey.of("jsc.iql.request.nothing_started",
            "you started no Operation on this network yet for @last to name");
    private static final TextKey PAUSED = TextKey.of("jsc.iql.request.paused", "%s %s paused");
    private static final TextKey RESUMED = TextKey.of("jsc.iql.request.resumed", "%s %s resumed");
    private static final TextKey CANNOT_PAUSE = TextKey.of("jsc.iql.request.cannot_pause",
            "%s %s cannot be paused: it settles in a moment or is another machine's work");
    private static final TextKey PRIORITY_SET = TextKey.of("jsc.iql.request.priority_set", "%s %s now at %s");
    private static final TextKey NO_STATEMENT = TextKey.of("jsc.iql.request.no_statement",
            "%s %s kept no statement to run again");
    private static final TextKey RETRIED = TextKey.of("jsc.iql.request.retried", "%s %s run again: %s");
    static final TextKey CHECK_NONE = TextKey.of("jsc.iql.request.check_none",
            "nothing on this network makes %s");
    private static final TextKey CHECK_FULL = TextKey.of("jsc.iql.request.check_full",
            "%s %s can be made now: it takes %s");
    private static final TextKey CHECK_SHORT = TextKey.of("jsc.iql.request.check_short",
            "%s %s takes %s, and lacks %s");
    private static final TextKey CHECK_ITEM = TextKey.of("jsc.iql.request.check_item", "%s %s");
    private static final TextKey CHECK_THERE = TextKey.of("jsc.iql.request.check_there", "%s %s (%s holds %s)");
    private static final TextKey CHECK_NOTHING = TextKey.of("jsc.iql.request.check_nothing", "nothing in stock");
    private static final TextKey NO_BACKUP = TextKey.of("jsc.iql.request.no_backup",
            "this network holds no backup of a job called %s, nor one with that id");
    private static final TextKey EXPORTED = TextKey.of("jsc.iql.request.exported", "%s rows written to %s");
    private static final TextKey NOT_EXPORTED = TextKey.of("jsc.iql.request.not_exported",
            "could not write %s on this computer");
    private static final TextKey UNKNOWN_ITEM = TextKey.of("jsc.iql.request.unknown_item", "no such item: %s");
    private static final TextKey NO_MESSENGER = TextKey.of("jsc.iql.request.no_messenger",
            "no server of this network runs the Messenger Service, so there is nobody to tell");
    private static final TextKey NO_OPEN_ROOM = TextKey.of("jsc.iql.request.no_open_room",
            "the Messenger has no open room: name one after IN");
    private static final TextKey NO_ROOM = TextKey.of("jsc.iql.request.no_room", "the Messenger has no room called %s");
    private static final TextKey TOLD = TextKey.of("jsc.iql.request.told", "said in %s");
    /* How many rows of a table or a log an EXPORT writes at most. */
    private static final int MOST_ROWS = 4_096;

    IqlRequests(final IComputerTerminalHost terminal, final ServerLevel level, final OperationsService operations,
                final IqlService iql) {
        this.terminal = terminal;
        this.level = level;
        this.operations = operations;
        this.iql = iql;
    }

    /** Carries out {@code request} on the network of the computer asking. */
    ICliComputer.OpResult run(final IIqlRequest request) {
        final MainframeBlockEntity mainframe = this.operations.mainframe();
        if (mainframe == null) {
            return ICliComputer.OpResult.fail(OperationsService.NO_MAINFRAME);
        }
        return switch (request) {
            case IqlLifecycle lifecycle -> lifecycle(mainframe, lifecycle);
            case IqlCheckCraft check -> check(mainframe, check);
            case IqlRestore restore -> restore(mainframe, restore);
            case IqlExport export -> export(mainframe, export);
            case IqlMigrate migrate -> MigrateRun.start(mainframe, this.iql, migrate,
                    this.terminal.originLabel(MoveLabels.IQL));
            case IqlScrub scrub -> ScrubRun.start(mainframe, scrub, this.terminal.originLabel(MoveLabels.IQL));
            case IqlComposed composed -> ComposedRun.start(mainframe, this.iql, composed);
            case IqlTell tell -> tell(mainframe, tell);
        };
    }

    /* The network's own words in its Messenger, for whoever is in the room, at a computer or with a phone. */
    private ICliComputer.OpResult tell(final MainframeBlockEntity mainframe, final IqlTell tell) {
        final MessengerPlace place = MessengerPlace.on(this.level, mainframe.networkUuid());
        if (place == null) {
            return ICliComputer.OpResult.fail(NO_MESSENGER);
        }
        final MessengerRoom room = place.book().rooms().stream().filter(one -> tell.room().isEmpty()
                ? one.reach() != MessengerRoom.Reach.PRIVATE : one.name().equalsIgnoreCase(tell.room())).findFirst()
                .orElse(null);
        if (room == null) {
            return ICliComputer.OpResult.fail(tell.room().isEmpty() ? NO_OPEN_ROOM.text()
                    : NO_ROOM.with(tell.room()));
        }
        MessengerActions.announce(place, room, tell.words());
        return ICliComputer.OpResult.ok(TOLD.with(room.name()));
    }

    private ICliComputer.OpResult lifecycle(final MainframeBlockEntity mainframe, final IqlLifecycle asked) {
        if (asked.action() == IqlLifecycle.Action.RETRY) {
            return retry(mainframe, asked);
        }
        final UUID last = asked.last() ? OperationsService.lastId(mainframe) : null;
        if (asked.last() && last == null) {
            return ICliComputer.OpResult.fail(NOTHING_STARTED);
        }
        final INetworkOperation live = last == null ? live(mainframe, asked.id()) : mainframe.findOperation(last);
        if (live == null) {
            return ICliComputer.OpResult.fail(NO_SUCH_OPERATION.with(last == null ? asked.id()
                    : ShortId.of(last.toString())));
        }
        final String kind = OperationPalette.labelFor(live.liveRecord().type());
        final String id = ShortId.of(live.operationId().toString());
        return switch (asked.action()) {
            case PAUSE, RESUME -> {
                final boolean pause = asked.action() == IqlLifecycle.Action.PAUSE;
                yield mainframe.pauseOperation(live.operationId(), pause)
                        ? ICliComputer.OpResult.ok((pause ? PAUSED : RESUMED).with(kind, id))
                        : ICliComputer.OpResult.fail(CANNOT_PAUSE.with(kind, id));
            }
            case PRIORITY -> mainframe.setOperationPriority(live.operationId(), asked.priority())
                    ? ICliComputer.OpResult.ok(PRIORITY_SET.with(kind, id, asked.priority().name()))
                    : ICliComputer.OpResult.fail(NO_SUCH_OPERATION.with(asked.id()));
            case RETRY -> retry(mainframe, asked);
        };
    }

    /* A settled Operation's statement run again, the new Operations it starts written as a RETRY of the old. */
    private ICliComputer.OpResult retry(final MainframeBlockEntity mainframe, final IqlLifecycle asked) {
        final UUID last = asked.last() ? OperationsService.lastId(mainframe) : null;
        if (asked.last() && last == null) {
            return ICliComputer.OpResult.fail(NOTHING_STARTED);
        }
        final String wanted = last == null ? asked.id() : last.toString();
        OperationRecord found = null;
        for (final OperationRecord record : mainframe.recentOperations()) {
            final boolean ended = record.status() == OperationRecord.STATUS_FAILED
                    || record.status() == OperationRecord.STATUS_RESOURCE_LOCKED
                    || record.status() == OperationRecord.STATUS_DISCARDED
                    || record.status() == OperationRecord.STATUS_PARTIAL;
            if (ended && matches(record.id(), wanted)) {
                found = record;
                break;
            }
        }
        if (found == null) {
            return ICliComputer.OpResult.fail(NO_SUCH_SETTLED.with(wanted));
        }
        final String kind = OperationPalette.labelFor(found.type());
        final String id = ShortId.of(found.id().toString());
        final String statement = withoutRetryNote(found.statement());
        if (statement.isBlank()) {
            return ICliComputer.OpResult.fail(NO_STATEMENT.with(kind, id));
        }
        final IqlEngine.Outcome outcome = OperationStatements.retrying(id,
                () -> mainframe.networkOperations().query(this.iql.view(), statement, MOST_ROWS));
        return outcome.ok() ? ICliComputer.OpResult.ok(RETRIED.with(kind, id, outcome.message()))
                : ICliComputer.OpResult.fail(outcome.said());
    }

    private ICliComputer.OpResult check(final MainframeBlockEntity mainframe, final IqlCheckCraft asked) {
        /*
         * The item is read as every verb that acts on one reads it: by its id, with or without the mod's name in
         * front, or by the name the game shows. Read by Minecraft's ids alone, it knew nothing a CRAFT would make.
         */
        final NetworkUuid network = mainframe.networkUuid();
        final StorageKey key = ItemNames.exactly(asked.item(),
                network == null ? Map.of() : NetworkStorage.of(this.level, network).query());
        if (key == null) {
            return ICliComputer.OpResult.fail(UNKNOWN_ITEM.with(asked.item()));
        }
        final CraftCheck.Reading reading = CraftCheck.of(mainframe, key, asked.count());
        final String item = key.displayName().getString();
        if (!reading.makeable()) {
            return ICliComputer.OpResult.ok(CHECK_NONE.with(item));
        }
        final String uses = list(reading.uses(), Map.of());
        if (reading.complete()) {
            return ICliComputer.OpResult.ok(CHECK_FULL.with(asked.count(), item, uses));
        }
        return ICliComputer.OpResult.ok(CHECK_SHORT.with(asked.count(), item, uses,
                list(reading.lacks(), reading.elsewhere())));
    }

    private ICliComputer.OpResult restore(final MainframeBlockEntity mainframe, final IqlRestore asked) {
        final NetworkUuid network = mainframe.networkUuid();
        BackupHolders.Held held = null;
        for (final BackupHolders.Held one : BackupHolders.of(this.level, network)) {
            if (one.job().equalsIgnoreCase(asked.backup()) || matches(one.id(), asked.backup())) {
                held = one;
                break;
            }
        }
        final BackupArchive.Backup backup = held == null ? null : BackupArchive.of(this.level).get(held.id());
        if (backup == null) {
            return ICliComputer.OpResult.fail(NO_BACKUP.with(asked.backup()));
        }
        final Set<UUID> images = new HashSet<>();
        for (final BackupContents.Image image : BackupContents.images(backup.content())) {
            images.add(image.node());
        }
        return ICliComputer.OpResult.ok(BackupService.restore(this.level, network, backup.id(),
                EnumSet.allOf(BackupPart.class), images));
    }

    private ICliComputer.OpResult export(final MainframeBlockEntity mainframe, final IqlExport asked) {
        final List<String> columns;
        final List<List<String>> rows = new ArrayList<>();
        switch (asked.what()) {
            case TABLE -> {
                final IqlEngine.Outcome read = mainframe.networkOperations().query(this.iql.view(),
                        "QUERY * FROM " + asked.table(), MOST_ROWS);
                final IqlTable table = read.table();
                if (!read.ok() || table == null) {
                    return ICliComputer.OpResult.fail(read.said());
                }
                columns = table.columns();
                for (final List<Text> row : table.rows()) {
                    rows.add(row.stream().map(Text::english).toList());
                }
            }
            case OPERATIONS -> {
                columns = List.of("id", "kind", "item", "requested", "moved", "status", "by", "statement");
                for (final OperationRecord record : mainframe.recentOperations()) {
                    rows.add(List.of(ShortId.of(record.id().toString()), OperationPalette.labelFor(record.type()),
                            record.name().getString(), String.valueOf(record.requested()),
                            String.valueOf(record.moved()), OperationRecord.statusName(record.status()), record.by(),
                            record.statement()));
                }
            }
            case EVENTS -> {
                columns = List.of("tick", "level", "machine", "message");
                for (final NetworkEvent event : NetworkEventLog.of(this.level).newest(mainframe.networkUuid(),
                        this.level.getGameTime(), any -> true, MOST_ROWS)) {
                    rows.add(List.of(String.valueOf(event.time()), event.level().name(), event.machineName(),
                            event.message().english()));
                }
            }
            default -> throw new IllegalStateException("an EXPORT of nothing");
        }
        final String text = IqlScript.csv(columns, rows);
        final ServerCliComputer shell = new ServerCliComputer(this.terminal, this.level);
        DatabaseFiles.makeFolders(shell, asked.file());
        if (!shell.writeMade(asked.file(), text).ok()) {
            return ICliComputer.OpResult.fail(NOT_EXPORTED.with(asked.file()));
        }
        final OperationRecord exported = new OperationRecord(OperationRecord.TYPE_EXPORT,
                StorageKey.of(IndexUpkeep.icon(Items.PAPER, Component.literal(asked.file()))), rows.size(),
                rows.size(), OperationRecord.STATUS_COMPLETED, List.of()).withBy(this.terminal.originLabel(
                MoveLabels.IQL));
        final String statement = OperationStatements.current();
        mainframe.recordOperation(statement == null ? exported : exported.withQuery(statement));
        return ICliComputer.OpResult.ok(EXPORTED.with(rows.size(), asked.file()));
    }

    /* The live Operation whose id starts with {@code wanted}, as long as the short id every list shows. */
    @Nullable
    private static INetworkOperation live(final MainframeBlockEntity mainframe, final String wanted) {
        for (final INetworkOperation operation : mainframe.liveOperations()) {
            if (matches(operation.operationId(), wanted)) {
                return operation;
            }
        }
        return null;
    }

    private static boolean matches(final UUID id, final String wanted) {
        final String full = id.toString();
        final String asked = wanted.strip().toLowerCase(Locale.ROOT);
        return !asked.isEmpty() && full.startsWith(asked) && asked.length() >= ShortId.of(full).length();
    }

    /* A statement as a RETRY keeps it, without the note of what it tried again, which is a comment. */
    private static String withoutRetryNote(final String statement) {
        final int note = statement.indexOf(" -- RETRY OF #");
        return note < 0 ? statement : statement.substring(0, note);
    }

    /* Items as a line, each with where it can be had from when that is known: "16 Coal, 8 Stick (Base B holds 200)". */
    private static String list(final Map<StorageKey, Long> items, final Map<StorageKey, Map<String, Long>> where) {
        if (items.isEmpty()) {
            return CHECK_NOTHING.text().english();
        }
        return items.entrySet().stream().map(entry -> {
            final String name = entry.getKey().displayName().getString();
            final Map<String, Long> there = where.getOrDefault(entry.getKey(), Map.of());
            if (there.isEmpty()) {
                return CHECK_ITEM.with(entry.getValue(), name).english();
            }
            final Map.Entry<String, Long> first = there.entrySet().iterator().next();
            return CHECK_THERE.with(entry.getValue(), name, first.getKey(), first.getValue()).english();
        }).collect(Collectors.joining(", "));
    }
}
