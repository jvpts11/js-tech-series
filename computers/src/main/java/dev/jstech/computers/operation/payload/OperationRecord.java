/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.operation.OperationTypeId;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.JsCore;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.persistence.SavedValue;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.Utf8Text;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * One entry in a network's Operations log, with provenance: what was moved, how much was requested vs actually
 * moved, the final status, and the per-source moves (from which Server, how much, to where) so the terminal can
 * show exactly where the data came from and went.
 *
 * <p>{@code id} is the Operation's identity while it is in flight, so a view can address it (change its
 * priority, cancel it); an instant Operation that was never queued carries {@link #NO_ID}. {@code priority}
 * is the level it was scheduled at. {@code waitedTicks} counts the ticks it sat queued or waiting before it
 * could run and {@code ranTicks} the ticks it was actually running: together they are how long it took.
 * {@code cause} is why it failed, where it did, so the row says more than the word {@code failed}.
 *
 * <p>An Operation of another mod's kind, given to a machine of the network ({@link #TYPE_RUN}), moves no items: its
 * {@code key} is the machine's block, for the row's icon, and in place of an item it says the kind ({@code kind}, the
 * id it is registered under), the machine that did it ({@code machine}, the name it answers to on the network) and
 * what was asked of it ({@code asked}, as the network's language writes it: {@code seconds 3}). The first two are
 * empty for an Operation of the network's own, and so is the third unless it was about no item: a dataset sampled, a
 * model trained or loaded is named there, and its {@code key} is the icon beside it.
 *
 * <p>{@code settledAt} is the world's tick it was written down on and {@code settledDayTime} the time of day then, for
 * the log's period filter and its clock; both are 0 for a record written before the log kept them. {@code by} is who
 * asked for it, the name the asker gave (a terminal's machine, a job), empty where none did.
 *
 * <p>{@code hold} is why a live Operation is held, beside its status: paused by a player ({@link #HOLD_PAUSED}), or a
 * craft restored after a restart waiting for its machine steps before it plans again ({@link #HOLD_RESUMING}); none
 * ({@link #HOLD_NONE}) for every other, and for every settled one.
 */
@TextHolder
public record OperationRecord(UUID id, byte type, StorageKey key, long requested, long moved, byte status,
                              OperationPriority priority, List<MoveRow> moves, List<SubRow> subs,
                              long waitedTicks, long ranTicks, OperationFailure cause, String kind, String machine,
                              String asked, long settledAt, long settledDayTime, String by, byte hold,
                              String query) {

    /*
     * The lists and the reason are copied on the way in, because a record that hands out the very list it was
     * built from is only as immutable as whoever built it. These are read by the client while the server goes
     * on working on what it passed.
     */
    public OperationRecord {
        // The wire codecs refuse a longer list, so the cap lives here where every caller passes through.
        moves = List.copyOf(moves.size() > MAX_MOVES ? moves.subList(0, MAX_MOVES) : moves);
        subs = List.copyOf(subs.size() > MAX_SUBS ? subs.subList(0, MAX_SUBS) : subs);
        cause = cause == null ? OperationFailure.NONE : cause;
        // Cut to what travels here too, so a record and the one read back from the wire or a save are the same.
        kind = Utf8Text.clamp(kind == null ? "" : kind, MAX_KIND_BYTES);
        machine = Utf8Text.clamp(machine == null ? "" : machine, MAX_MACHINE_BYTES);
        asked = Utf8Text.clamp(asked == null ? "" : asked, MAX_ASKED_BYTES);
        by = Utf8Text.clamp(by == null ? "" : by, MAX_MACHINE_BYTES);
        query = Utf8Text.clamp(query == null ? "" : query, MAX_QUERY_BYTES);
    }

    /** A record that keeps no statement of its own: one a click or an automation made, which reads as built. */
    public OperationRecord(final UUID id, final byte type, final StorageKey key, final long requested,
                           final long moved, final byte status, final OperationPriority priority,
                           final List<MoveRow> moves, final List<SubRow> subs, final long waitedTicks,
                           final long ranTicks, final OperationFailure cause, final String kind, final String machine,
                           final String asked, final long settledAt, final long settledDayTime, final String by,
                           final byte hold) {
        this(id, type, key, requested, moved, status, priority, moves, subs, waitedTicks, ranTicks, cause, kind,
                machine, asked, settledAt, settledDayTime, by, hold, "");
    }

    /** A record that is held for nothing, as every settled one is. */
    public OperationRecord(final UUID id, final byte type, final StorageKey key, final long requested,
                           final long moved, final byte status, final OperationPriority priority,
                           final List<MoveRow> moves, final List<SubRow> subs, final long waitedTicks,
                           final long ranTicks, final OperationFailure cause, final String kind, final String machine,
                           final String asked, final long settledAt, final long settledDayTime, final String by) {
        this(id, type, key, requested, moved, status, priority, moves, subs, waitedTicks, ranTicks, cause, kind,
                machine, asked, settledAt, settledDayTime, by, HOLD_NONE);
    }

    /** A record not yet written down in the log: no time, and nobody named as asking. */
    public OperationRecord(final UUID id, final byte type, final StorageKey key, final long requested,
                           final long moved, final byte status, final OperationPriority priority,
                           final List<MoveRow> moves, final List<SubRow> subs, final long waitedTicks,
                           final long ranTicks, final OperationFailure cause, final String kind, final String machine,
                           final String asked) {
        this(id, type, key, requested, moved, status, priority, moves, subs, waitedTicks, ranTicks, cause, kind,
                machine, asked, 0L, 0L, "");
    }

    /** A record of an Operation of the network's own, whose kind is said by its {@code type} alone. */
    public OperationRecord(final UUID id, final byte type, final StorageKey key, final long requested,
                           final long moved, final byte status, final OperationPriority priority,
                           final List<MoveRow> moves, final List<SubRow> subs, final long waitedTicks,
                           final long ranTicks, final OperationFailure cause) {
        this(id, type, key, requested, moved, status, priority, moves, subs, waitedTicks, ranTicks, cause, "", "",
                "");
    }

    /** The id of a record that never had a live Operation behind it (an instant maintenance record). */
    public static final UUID NO_ID = new UUID(0L, 0L);

    /** The kind of an Operation run across a federation line, which moves an item as the network's own do. */
    public static final String KIND_FEDERATED = "wan";

    /** Why a live Operation is held: for nothing, paused by a player, or restored and waiting to plan again. */
    public static final byte HOLD_NONE = 0;
    public static final byte HOLD_PAUSED = 1;
    public static final byte HOLD_RESUMING = 2;

    /*
     * The numbers the kinds themselves carry, written out here because a switch needs a label the compiler
     * can read. They used to be a numbering of their own, with nothing tying them to the ids the Operations
     * are registered under or to the words a terminal shows; a test fails if one of these and the kind it
     * names stop agreeing.
     */
    public static final byte TYPE_SELECT = 1;
    public static final byte TYPE_INSERT = 2;
    public static final byte TYPE_DELETE = 3;
    public static final byte TYPE_MOVE = 4;
    public static final byte TYPE_CRAFT = 5;
    public static final byte TYPE_ANALYZE = 6;
    public static final byte TYPE_REINDEX = 7;
    public static final byte TYPE_VACUUM = 8;
    public static final byte TYPE_DROP = 9;
    public static final byte TYPE_UPDATE = 10;
    public static final byte TYPE_RUN = 11;
    public static final byte TYPE_FETCH = 12;
    public static final byte TYPE_STORE = 13;
    public static final byte TYPE_SAMPLE = 14;
    public static final byte TYPE_TRAIN = 15;
    public static final byte TYPE_INFER = 16;
    public static final byte TYPE_LOAD = 17;
    public static final byte TYPE_LOCK = 18;
    public static final byte TYPE_UNLOCK = 19;
    public static final byte TYPE_SEND = 20;
    public static final byte TYPE_RECEIVE = 21;
    public static final byte TYPE_BACKUP = 22;
    public static final byte TYPE_RESTORE = 23;
    public static final byte TYPE_MIGRATE = 24;
    public static final byte TYPE_SCRUB = 25;
    public static final byte TYPE_EXPORT = 26;
    public static final byte TYPE_COMPOSED = 27;
    public static final byte TYPE_OPTIMIZE = 28;
    public static final byte TYPE_CRACK = 29;

    /*
     * The same eight states a state carries a number for, written here as the numbers themselves because a
     * switch needs a label it can read at compile time. They used to be a second numbering in an order of
     * their own, with nothing to stop the two drifting; they are the state's own numbers now, and a test
     * fails if one of these and the state it names ever stop agreeing.
     */
    public static final byte STATUS_PENDING = 1;
    public static final byte STATUS_PROCESSING = 2;
    public static final byte STATUS_WAITING = 3;
    public static final byte STATUS_COMPLETED = 4;
    public static final byte STATUS_PARTIAL = 5;
    public static final byte STATUS_FAILED = 6;
    public static final byte STATUS_RESOURCE_LOCKED = 7;
    public static final byte STATUS_DISCARDED = 8;

    public static final int MAX_MOVES = 32;
    /* As many steps as a craft is planned deep, so a chip's whole route shows. */
    public static final int MAX_SUBS = 64;

    /* As much of each of another mod's Operation's words as a row keeps: an id, a name, a line of arguments. */
    public static final int MAX_KIND_BYTES = 128;
    public static final int MAX_MACHINE_BYTES = 128;
    public static final int MAX_ASKED_BYTES = 256;
    /** As much of the statement that made it as a record keeps, as the other saved texts are capped. */
    public static final int MAX_QUERY_BYTES = 1024;

    /** What another mod's Operation reads as in place of an item: its kind, the machine, and what was asked. */
    public static final TextKey RUN_BY = TextKey.of("jsc.operation.run_by", "%s by %s");
    public static final TextKey RUN_BY_WITH = TextKey.of("jsc.operation.run_by_with", "%s by %s: %s");

    /**
     * The verb a record's type reads by, as the prompt, the terminal and a program's queries all show it, or
     * {@code "OP"} for a type this version does not know.
     */
    public static String typeName(final byte type) {
        return OperationTypeId.verbOf(type);
    }

    /**
     * The word a record's status reads by, as the prompt, the terminal and a program's queries all show it, or
     * {@code "?"} for a status this version does not know.
     */
    public static String statusName(final byte status) {
        return switch (status) {
            case STATUS_COMPLETED -> "done";
            case STATUS_PARTIAL -> "partial";
            case STATUS_FAILED -> "failed";
            case STATUS_PROCESSING -> "running";
            case STATUS_WAITING -> "waiting";
            case STATUS_RESOURCE_LOCKED -> "locked";
            case STATUS_PENDING -> "pending";
            case STATUS_DISCARDED -> "discarded";
            default -> "?";
        };
    }

    /**
     * The translatable word a record's status reads by, for text a player reads. {@link #statusName(byte)} stays
     * the stable token that queries compare against; this is only for display.
     */
    public static Text statusText(final byte status) {
        return switch (status) {
            case STATUS_COMPLETED -> StatusWords.DONE.text();
            case STATUS_PARTIAL -> StatusWords.PARTIAL.text();
            case STATUS_FAILED -> StatusWords.FAILED.text();
            case STATUS_PROCESSING -> StatusWords.RUNNING.text();
            case STATUS_WAITING -> StatusWords.WAITING.text();
            case STATUS_RESOURCE_LOCKED -> StatusWords.LOCKED.text();
            case STATUS_PENDING -> StatusWords.PENDING.text();
            case STATUS_DISCARDED -> StatusWords.DISCARDED.text();
            default -> StatusWords.UNKNOWN.text();
        };
    }

    /** An instant Operation's record: no live identity, the default priority, no SubOperation rows, no time. */
    public OperationRecord(final byte type, final StorageKey key, final long requested, final long moved,
                           final byte status, final List<MoveRow> moves) {
        this(NO_ID, type, key, requested, moved, status, OperationPriority.DEFAULT, moves, List.of(), 0, 0,
                OperationFailure.NONE);
    }

    /** A live Operation's record before the scheduler stamps its timing. */
    public OperationRecord(final UUID id, final byte type, final StorageKey key, final long requested,
                           final long moved, final byte status, final OperationPriority priority,
                           final List<MoveRow> moves, final List<SubRow> subs) {
        this(id, type, key, requested, moved, status, priority, moves, subs, 0, 0, OperationFailure.NONE);
    }

    public OperationRecord withStatus(final byte newStatus) {
        return new OperationRecord(id, type, key, requested, moved, newStatus, priority, moves, subs,
                waitedTicks, ranTicks, cause, kind, machine, asked, settledAt, settledDayTime, by, hold, query);
    }

    public OperationRecord withPriority(final OperationPriority newPriority) {
        return new OperationRecord(id, type, key, requested, moved, status, newPriority, moves, subs,
                waitedTicks, ranTicks, cause, kind, machine, asked, settledAt, settledDayTime, by, hold, query);
    }

    public OperationRecord withTiming(final long waited, final long ran) {
        return new OperationRecord(id, type, key, requested, moved, status, priority, moves, subs, waited, ran,
                cause, kind, machine, asked, settledAt, settledDayTime, by, hold, query);
    }

    /** The same record with the reason it failed, which only a failed one has any use for. */
    public OperationRecord withCause(final OperationFailure newCause) {
        return new OperationRecord(id, type, key, requested, moved, status, priority, moves, subs,
                waitedTicks, ranTicks, newCause, kind, machine, asked, settledAt, settledDayTime, by, hold, query);
    }

    /** The same record naming who asked for it. */
    public OperationRecord withBy(final String asker) {
        return new OperationRecord(id, type, key, requested, moved, status, priority, moves, subs,
                waitedTicks, ranTicks, cause, kind, machine, asked, settledAt, settledDayTime, asker, hold, query);
    }

    /** The same record stamped with the tick it was written down on and the time of day then, held for nothing. */
    public OperationRecord withSettled(final long tick, final long dayTime) {
        return new OperationRecord(id, type, key, requested, moved, status, priority, moves, subs,
                waitedTicks, ranTicks, cause, kind, machine, asked, tick, dayTime, by, HOLD_NONE, query);
    }

    /** The same record held as {@code why}: {@link #HOLD_PAUSED}, {@link #HOLD_RESUMING} or {@link #HOLD_NONE}. */
    public OperationRecord withHold(final byte why) {
        return new OperationRecord(id, type, key, requested, moved, status, priority, moves, subs,
                waitedTicks, ranTicks, cause, kind, machine, asked, settledAt, settledDayTime, by, why, query);
    }

    /** The same record keeping the statement that made it, as it was typed. */
    public OperationRecord withQuery(final String statement) {
        return new OperationRecord(id, type, key, requested, moved, status, priority, moves, subs,
                waitedTicks, ranTicks, cause, kind, machine, asked, settledAt, settledDayTime, by, hold, statement);
    }

    /**
     * The statement that made it: the one typed, as typed; for one a click or an automation made, the statement the
     * engine built from what it did ({@code SELECT 64 diamond FROM master.items}, {@code DELETE 512 coal FROM
     * master.items TO bus-3}).
     */
    public String statement() {
        if (!query.isEmpty() || ofAnotherMod() || !hasStatementVerb()) {
            return query;
        }
        final String item = key.isItem() ? BuiltInRegistries.ITEM.getKey(key.item()).getPath() : key.id();
        final String destination = moves.isEmpty() ? "" : moves.getFirst().to();
        final StringBuilder out = new StringBuilder(typeName(type)).append(' ').append(requested).append(' ')
                .append(item);
        switch (type) {
            case TYPE_INSERT -> out.append(" INTO master.items");
            case TYPE_DELETE -> out.append(" FROM master.items TO ").append(destination.isEmpty() ? "?" : destination);
            case TYPE_MOVE -> out.append(" FROM master.items TO ").append(destination.isEmpty() ? "?" : destination);
            case TYPE_CRAFT -> {
                // A craft names no table: the network makes it where its recipes say.
            }
            default -> out.append(" FROM master.items");
        }
        return out.toString();
    }

    /* Whether its type is a verb a statement can say: the item verbs, not maintenance. */
    private boolean hasStatementVerb() {
        return switch (type) {
            case TYPE_SELECT, TYPE_INSERT, TYPE_DELETE, TYPE_MOVE, TYPE_CRAFT, TYPE_DROP, TYPE_UPDATE -> true;
            default -> false;
        };
    }

    /** Whether it is of another mod's kind, given to a machine of the network, rather than the network's own. */
    public boolean ofAnotherMod() {
        return !kind.isEmpty();
    }

    /**
     * What the kind is called, as a player reads it: another mod's kind by the name it was registered with, or its id
     * where this side does not have it; the network's own by the word of its {@link #type}.
     */
    public Text kindName() {
        if (!ofAnotherMod()) {
            return Text.literal(typeName(type));
        }
        return JsCore.operations().get(kind).<Text>map(registered -> registered.name().text())
                .orElse(Text.literal(kind));
    }

    /**
     * Why it failed, as a line of text, or nothing where the Operation did not fail or did not say.
     *
     * <p>The line is assembled here rather than by whoever draws it, so the terminal, the prompt and a window all
     * read the same words.
     */
    public Optional<Component> failureText() {
        if (!cause.isPresent()) {
            return Optional.empty();
        }
        final Object[] arguments = cause.arguments().toArray();
        return Optional.of(Component.translatable(cause.key(), arguments));
    }

    /** Whether the Operation delivered everything it was asked for. */
    public boolean completed() {
        return status == STATUS_COMPLETED;
    }

    /** Whether a live Operation stands behind this record (it can be addressed by {@link #id()}). */
    public boolean hasId() {
        return !NO_ID.equals(id);
    }

    public ItemStack icon() {
        return key.stack(1);
    }

    /**
     * What it was about: the item for the network's own, or what it names in place of one (a model, a dataset); the
     * item too for one run across a federation line, which moves it as the network's own do; the kind, the machine and
     * what was asked otherwise.
     */
    public Component name() {
        if (KIND_FEDERATED.equals(kind)) {
            return key.displayName();
        }
        if (!ofAnotherMod()) {
            return asked.isEmpty() ? key.displayName() : Component.literal(asked);
        }
        return GameText.component(asked.isEmpty() ? RUN_BY.with(kindName(), machine)
                : RUN_BY_WITH.with(kindName(), machine, asked));
    }

    public boolean isFluid() {
        return key.isFluid();
    }

    /**
     * One provenance row.
     */
    public record MoveRow(String from, long qty, String to) {

        public static final StreamCodec<RegistryFriendlyByteBuf, MoveRow> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.STRING_UTF8, MoveRow::from,
                        ByteBufCodecs.VAR_LONG, MoveRow::qty,
                        ByteBufCodecs.STRING_UTF8, MoveRow::to,
                        MoveRow::new);
    }

    /**
     * One live SubOperation row: a server's share of the Operation, or a step of it, how far along it is, and the kind
     * of Operation it is ({@code TYPE_*}, 0 where it has none of its own), shown beside it as the Operations list shows
     * an Operation's.
     */
    public record SubRow(String server, long planned, long moved, byte state, byte type) {

        public static final byte SUB_PENDING = 0;
        public static final byte SUB_READING = 1;
        public static final byte SUB_STREAMING = 2;
        public static final byte SUB_COMPLETED = 3;
        /* A craft's step that settled short: its machine stopped taking, or no interface held it. */
        public static final byte SUB_FAILED = 4;
        /* A craft's step that was running when its order was paused: its machine is fed nothing new. */
        public static final byte SUB_PAUSED = 5;

        public static final StreamCodec<RegistryFriendlyByteBuf, SubRow> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.STRING_UTF8, SubRow::server,
                        ByteBufCodecs.VAR_LONG, SubRow::planned,
                        ByteBufCodecs.VAR_LONG, SubRow::moved,
                        ByteBufCodecs.BYTE, SubRow::state,
                        ByteBufCodecs.BYTE, SubRow::type,
                        SubRow::new);

        /** A row with no kind of its own, a server's share of the Operation it is part of. */
        public SubRow(final String server, final long planned, final long moved, final byte state) {
            this(server, planned, moved, state, (byte) 0);
        }
    }

    private static final StreamCodec<RegistryFriendlyByteBuf, List<MoveRow>> MOVES_CODEC =
            MoveRow.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_MOVES));

    private static final StreamCodec<RegistryFriendlyByteBuf, List<SubRow>> SUBS_CODEC =
            SubRow.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_SUBS));

    /*
     * Written by hand rather than through stringUtf8, whose limit is counted in characters while what it
     * enforces is bytes: an accent in a machine's name would make the encode throw and the whole packet would
     * be lost with it. The reason is already cut to fit where it is built, and this cuts again in case it was
     * built somewhere that forgot to.
     */
    private static final StreamCodec<RegistryFriendlyByteBuf, OperationFailure> CAUSE_CODEC =
            StreamCodec.of(
                    (buf, cause) -> {
                        buf.writeUtf(Utf8Text.clamp(cause.key(), OperationFailure.MAX_KEY_BYTES));
                        final List<String> arguments = cause.arguments();
                        final int count = Math.min(arguments.size(), OperationFailure.MAX_ARGUMENTS);
                        buf.writeByte(count);
                        for (int i = 0; i < count; i++) {
                            buf.writeUtf(Utf8Text.clamp(arguments.get(i), OperationFailure.MAX_ARGUMENT_BYTES));
                        }
                    },
                    buf -> {
                        final String key = buf.readUtf(OperationFailure.MAX_KEY_BYTES);
                        final int count = Math.min(buf.readByte(), OperationFailure.MAX_ARGUMENTS);
                        final List<String> arguments = new ArrayList<>(Math.max(0, count));
                        for (int i = 0; i < count; i++) {
                            arguments.add(buf.readUtf(OperationFailure.MAX_ARGUMENT_BYTES));
                        }
                        return new OperationFailure(key, arguments);
                    });

    // Built by hand because the record has more components than StreamCodec.composite carries.
    public static final StreamCodec<RegistryFriendlyByteBuf, OperationRecord> STREAM_CODEC =
            StreamCodec.of(
                    (buf, rec) -> {
                        UUIDUtil.STREAM_CODEC.encode(buf, rec.id());
                        buf.writeByte(rec.type());
                        StorageKey.STREAM_CODEC.encode(buf, rec.key());
                        buf.writeVarLong(rec.requested());
                        buf.writeVarLong(rec.moved());
                        buf.writeByte(rec.status());
                        buf.writeByte(rec.priority().id());
                        MOVES_CODEC.encode(buf, rec.moves());
                        SUBS_CODEC.encode(buf, rec.subs());
                        buf.writeVarLong(rec.waitedTicks());
                        buf.writeVarLong(rec.ranTicks());
                        CAUSE_CODEC.encode(buf, rec.cause());
                        buf.writeUtf(rec.kind(), MAX_KIND_BYTES);
                        buf.writeUtf(rec.machine(), MAX_MACHINE_BYTES);
                        buf.writeUtf(rec.asked(), MAX_ASKED_BYTES);
                        buf.writeVarLong(rec.settledAt());
                        buf.writeVarLong(rec.settledDayTime());
                        buf.writeUtf(rec.by(), MAX_MACHINE_BYTES);
                        buf.writeByte(rec.hold());
                        buf.writeUtf(rec.query(), MAX_QUERY_BYTES);
                    },
                    buf -> new OperationRecord(
                            UUIDUtil.STREAM_CODEC.decode(buf),
                            buf.readByte(),
                            StorageKey.STREAM_CODEC.decode(buf),
                            buf.readVarLong(),
                            buf.readVarLong(),
                            buf.readByte(),
                            OperationPriority.byId(buf.readByte()),
                            MOVES_CODEC.decode(buf),
                            SUBS_CODEC.decode(buf),
                            buf.readVarLong(),
                            buf.readVarLong(),
                            CAUSE_CODEC.decode(buf),
                            buf.readUtf(MAX_KIND_BYTES),
                            buf.readUtf(MAX_MACHINE_BYTES),
                            buf.readUtf(MAX_ASKED_BYTES),
                            buf.readVarLong(),
                            buf.readVarLong(),
                            buf.readUtf(MAX_MACHINE_BYTES),
                            buf.readByte(),
                            buf.readUtf(MAX_QUERY_BYTES)));

    public CompoundTag toNbt(final HolderLookup.Provider registries) {
        final CompoundTag tag = new CompoundTag();
        if (hasId()) {
            tag.putUUID("id", id);
        }
        tag.putByte("type", type);
        StorageKey.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), key)
                .result().ifPresent(encoded -> tag.put("icon", encoded));
        tag.putLong("requested", requested);
        tag.putLong("moved", moved);
        tag.putByte("status", status);
        tag.putByte("priority", (byte) priority.id());
        tag.putLong("waited", waitedTicks);
        tag.putLong("ran", ranTicks);
        final ListTag moveList = new ListTag();
        for (final MoveRow row : moves) {
            final CompoundTag m = new CompoundTag();
            m.putString("from", row.from());
            m.putLong("qty", row.qty());
            m.putString("to", row.to());
            moveList.add(m);
        }
        tag.put("moves", moveList);
        final ListTag subList = new ListTag();
        for (final SubRow row : subs) {
            final CompoundTag s = new CompoundTag();
            s.putString("server", row.server());
            s.putLong("planned", row.planned());
            s.putLong("moved", row.moved());
            s.putByte("state", row.state());
            if (row.type() != 0) {
                s.putByte("type", row.type());
            }
            subList.add(s);
        }
        tag.put("subs", subList);
        // Only where there is one: the overwhelming majority of records did not fail and would carry empties.
        if (cause.isPresent()) {
            final CompoundTag why = new CompoundTag();
            why.putString("key", cause.key());
            final ListTag argumentList = new ListTag();
            for (final String argument : cause.arguments()) {
                argumentList.add(StringTag.valueOf(argument));
            }
            why.put("args", argumentList);
            tag.put("cause", why);
        }
        if (ofAnotherMod()) {
            tag.putString("kind", kind);
            tag.putString("machine", machine);
        }
        if (!asked.isEmpty()) {
            tag.putString("asked", asked);
        }
        if (settledAt != 0L) {
            tag.putLong("settled", settledAt);
            tag.putLong("dayTime", settledDayTime);
        }
        if (!by.isEmpty()) {
            tag.putString("by", by);
        }
        if (!query.isEmpty()) {
            tag.putString("query", query);
        }
        return tag;
    }

    public static OperationRecord fromNbt(final CompoundTag tag, final HolderLookup.Provider registries) {
        /*
         * A row whose subject cannot be read still belongs in the log, so it reads as a barrier rather than
         * taking the rest of the log down with it; the line in the log is what says one was lost.
         */
        final StorageKey key = SavedValue.readOr(
                StorageKey.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag.get("icon")),
                JsComputers.LOGGER, "what an Operation in the log was about", StorageKey.of(Items.BARRIER));
        final List<MoveRow> moves = new ArrayList<>();
        final ListTag moveList = tag.getList("moves", Tag.TAG_COMPOUND);
        for (int i = 0; i < moveList.size(); i++) {
            final CompoundTag m = moveList.getCompound(i);
            moves.add(new MoveRow(m.getString("from"), m.getLong("qty"), m.getString("to")));
        }
        final List<SubRow> subs = new ArrayList<>();
        final ListTag subList = tag.getList("subs", Tag.TAG_COMPOUND);
        for (int i = 0; i < subList.size(); i++) {
            final CompoundTag s = subList.getCompound(i);
            subs.add(new SubRow(s.getString("server"), s.getLong("planned"), s.getLong("moved"), s.getByte("state"),
                    s.getByte("type")));
        }
        final UUID id = tag.hasUUID("id") ? tag.getUUID("id") : NO_ID;
        final OperationPriority priority = tag.contains("priority")
                ? OperationPriority.byId(tag.getByte("priority")) : OperationPriority.DEFAULT;
        OperationFailure cause = OperationFailure.NONE;
        if (tag.contains("cause", Tag.TAG_COMPOUND)) {
            final CompoundTag why = tag.getCompound("cause");
            final ListTag argumentList = why.getList("args", Tag.TAG_STRING);
            final List<String> arguments = new ArrayList<>(argumentList.size());
            for (int i = 0; i < argumentList.size(); i++) {
                arguments.add(argumentList.getString(i));
            }
            cause = new OperationFailure(why.getString("key"), arguments);
        }
        return new OperationRecord(id, tag.getByte("type"), key, tag.getLong("requested"),
                tag.getLong("moved"), tag.getByte("status"), priority, List.copyOf(moves), List.copyOf(subs),
                tag.getLong("waited"), tag.getLong("ran"), cause, tag.getString("kind"), tag.getString("machine"),
                tag.getString("asked"), tag.getLong("settled"), tag.getLong("dayTime"), tag.getString("by"),
                HOLD_NONE, tag.getString("query"));
    }

    /** The displayed words of the Operation states. */
    @TextHolder
    public static final class StatusWords {
        public static final TextKey DONE = TextKey.of("jsc.operation.status.done", "done");
        public static final TextKey PARTIAL = TextKey.of("jsc.operation.status.partial", "partial");
        public static final TextKey FAILED = TextKey.of("jsc.operation.status.failed", "failed");
        public static final TextKey RUNNING = TextKey.of("jsc.operation.status.running", "running");
        public static final TextKey WAITING = TextKey.of("jsc.operation.status.waiting", "waiting");
        public static final TextKey LOCKED = TextKey.of("jsc.operation.status.locked", "locked");
        public static final TextKey PENDING = TextKey.of("jsc.operation.status.pending", "pending");
        public static final TextKey DISCARDED = TextKey.of("jsc.operation.status.discarded", "discarded");
        public static final TextKey UNKNOWN = TextKey.of("jsc.operation.status.unknown", "?");

        private StatusWords() {
        }
    }
}
