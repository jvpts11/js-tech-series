/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.engine.prophet;

import dev.jstech.computers.program.iql.IqlDefinition;
import dev.jstech.computers.program.iql.IqlSavedObject;
import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;
import dev.jstech.core.text.LongText;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.Nullable;

/**
 * What the Prophet Database keeps on a Mainframe beside its states (computers/docs/design/databases.md): its pluggable
 * catalogues, its message queues, its materialized views' schedules, the items it holds in memory, whether it splits
 * the catalogue by mod and tunes itself, the networks it copies the catalogue to and the copies it was sent, its
 * backup sets and when its standby last caught up. Saved with the Mainframe, apart from which catalogue each
 * session is in.
 */
final class ProphetEstate {

    private final Map<String, Catalogue> catalogues = new LinkedHashMap<>();
    /* Which catalogue each actor's session is in while the Mainframe runs; an actor in none is in the root. */
    private final Map<String, String> sessions = new HashMap<>();
    private final Map<String, Deque<Message>> queues = new LinkedHashMap<>();
    private final Map<String, Refreshed> views = new LinkedHashMap<>();
    private final Set<String> hot = new LinkedHashSet<>();
    /* The networks it copies the catalogue to, each with when it last did. */
    private final Map<String, Long> replicas = new LinkedHashMap<>();
    /* The copies other networks sent it, by the sending network's name. */
    private final Map<String, Copy> copies = new LinkedHashMap<>();
    private final Deque<BackupSet> backups = new ArrayDeque<>();
    private boolean partitioned;
    private boolean autonomous;
    private long applied = -1L;
    private long switchedOver = -1L;

    /** The root a session is in until it sets another catalogue. */
    static final String ROOT = "CDB$ROOT";
    static final int MOST_CATALOGUES = 16;
    static final int MOST_QUEUES = 16;
    static final int MOST_MESSAGES = 256;
    static final int MOST_MESSAGE_CHARS = 1024;
    static final int MOST_VIEWS = 32;
    static final int MOST_HOT = 256;
    static final int MOST_REPLICAS = 8;
    /** How many networks' copies are kept. */
    static final int MOST_COPIES = 16;
    static final int MOST_COPY_ROWS = 4096;
    static final int MOST_BACKUPS = 16;

    /* The catalogue {@code name}, as any case writes it, or null. */
    @Nullable
    Catalogue catalogue(final String name) {
        return catalogues.get(name.toUpperCase(Locale.ROOT));
    }

    List<Catalogue> catalogues() {
        return List.copyOf(catalogues.values());
    }

    /** A new catalogue, or null when one of that name is there or there are as many as may be. */
    @Nullable
    Catalogue addCatalogue(final String name, final String team) {
        final String key = name.toUpperCase(Locale.ROOT);
        if (catalogues.containsKey(key) || catalogues.size() >= MOST_CATALOGUES) {
            return null;
        }
        final Catalogue made = new Catalogue(key, team);
        catalogues.put(key, made);
        return made;
    }

    void removeCatalogue(final String name) {
        final String key = name.toUpperCase(Locale.ROOT);
        catalogues.remove(key);
        sessions.values().removeIf(key::equals);
    }

    /** The catalogue {@code actor}'s session is in, or the root. */
    String container(final String actor) {
        return sessions.getOrDefault(actor, ROOT);
    }

    /** The open catalogue {@code actor}'s session is in, or null for the root. */
    @Nullable
    Catalogue session(final String actor) {
        final String in = sessions.get(actor);
        final Catalogue catalogue = in == null ? null : catalogues.get(in);
        return catalogue != null && catalogue.mode() != OpenMode.MOUNTED ? catalogue : null;
    }

    /** Sends every session in the catalogue {@code name} back to the root, as closing it does. */
    void removeSessionsIn(final String name) {
        sessions.values().removeIf(name.toUpperCase(Locale.ROOT)::equals);
    }

    void container(final String actor, final String name) {
        if (ROOT.equalsIgnoreCase(name)) {
            sessions.remove(actor);
        } else {
            sessions.put(actor, name.toUpperCase(Locale.ROOT));
        }
    }

    Map<String, Deque<Message>> queues() {
        return queues;
    }

    Map<String, Refreshed> views() {
        return views;
    }

    Set<String> hot() {
        return hot;
    }

    Map<String, Long> replicas() {
        return replicas;
    }

    Map<String, Copy> copies() {
        return copies;
    }

    /**
     * Keeps the copy the network {@code from} sent in the place of its last one. Nobody here asked for a copy, so
     * only so many networks' are kept: past them the one sent longest ago goes.
     */
    void received(final String from, final Copy copy) {
        copies.put(from, copy);
        while (copies.size() > MOST_COPIES) {
            String oldest = from;
            for (final Map.Entry<String, Copy> kept : copies.entrySet()) {
                if (kept.getValue().at() < copies.get(oldest).at()) {
                    oldest = kept.getKey();
                }
            }
            copies.remove(oldest);
        }
    }

    Deque<BackupSet> backups() {
        return backups;
    }

    boolean partitioned() {
        return partitioned;
    }

    void partitioned(final boolean value) {
        this.partitioned = value;
    }

    boolean autonomous() {
        return autonomous;
    }

    void autonomous(final boolean value) {
        this.autonomous = value;
    }

    /** When the standby last caught up, in game ticks, or -1 for never. */
    long applied() {
        return applied;
    }

    void applied(final long at) {
        this.applied = at;
    }

    /** When the last switchover was, in game ticks, or -1 for never. */
    long switchedOver() {
        return switchedOver;
    }

    void switchedOver(final long at) {
        this.switchedOver = at;
    }

    void save(final CompoundTag tag) {
        final ListTag kept = new ListTag();
        for (final Catalogue catalogue : catalogues.values()) {
            kept.add(catalogue.save());
        }
        tag.put("Catalogues", kept);
        final CompoundTag queued = new CompoundTag();
        queues.forEach((name, messages) -> {
            final ListTag list = new ListTag();
            for (final Message message : messages) {
                final CompoundTag one = new CompoundTag();
                one.putLong("At", message.at());
                one.putString("From", message.from());
                one.putString("Body", message.body());
                list.add(one);
            }
            queued.put(name, list);
        });
        tag.put("Queues", queued);
        final ListTag refreshed = new ListTag();
        for (final Refreshed view : views.values()) {
            final CompoundTag one = new CompoundTag();
            one.putString("Name", view.name());
            one.putUUID("Database", view.database());
            LongText.put(one, "Query", view.query());
            one.putLong("Every", view.every());
            one.putLong("Last", view.last());
            refreshed.add(one);
        }
        tag.put("Views", refreshed);
        tag.put("Hot", strings(hot));
        final CompoundTag sent = new CompoundTag();
        replicas.forEach(sent::putLong);
        tag.put("Replicas", sent);
        final CompoundTag received = new CompoundTag();
        copies.forEach((from, copy) -> {
            final CompoundTag one = new CompoundTag();
            one.putLong("At", copy.at());
            final CompoundTag rows = new CompoundTag();
            copy.rows().forEach(rows::putLong);
            one.put("Rows", rows);
            received.put(from, one);
        });
        tag.put("Copies", received);
        final ListTag sets = new ListTag();
        for (final BackupSet set : backups) {
            final CompoundTag one = new CompoundTag();
            one.putString("Database", set.database());
            one.putString("Host", set.host());
            one.putString("Path", set.path());
            one.putLong("Day", set.day());
            one.putLong("Bytes", set.bytes());
            sets.add(one);
        }
        tag.put("Backups", sets);
        tag.putBoolean("Partitioned", partitioned);
        tag.putBoolean("Autonomous", autonomous);
        tag.putLong("Applied", applied);
        tag.putLong("SwitchedOver", switchedOver);
    }

    static ProphetEstate load(final CompoundTag tag) {
        final ProphetEstate estate = new ProphetEstate();
        for (final Tag entry : tag.getList("Catalogues", Tag.TAG_COMPOUND)) {
            final Catalogue catalogue = Catalogue.load((CompoundTag) entry);
            if (estate.catalogues.size() < MOST_CATALOGUES) {
                estate.catalogues.put(catalogue.name(), catalogue);
            }
        }
        final CompoundTag queued = tag.getCompound("Queues");
        for (final String name : queued.getAllKeys()) {
            final Deque<Message> messages = new ArrayDeque<>();
            for (final Tag entry : queued.getList(name, Tag.TAG_COMPOUND)) {
                final CompoundTag one = (CompoundTag) entry;
                if (messages.size() < MOST_MESSAGES) {
                    messages.addLast(new Message(one.getLong("At"), one.getString("From"), one.getString("Body")));
                }
            }
            estate.queues.put(name, messages);
        }
        for (final Tag entry : tag.getList("Views", Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) entry;
            if (one.hasUUID("Database")) {
                final Refreshed view = new Refreshed(one.getString("Name"), one.getUUID("Database"),
                        LongText.get(one, "Query"), one.getLong("Every"), one.getLong("Last"));
                estate.views.put(view.name().toLowerCase(Locale.ROOT), view);
            }
        }
        for (final Tag item : tag.getList("Hot", Tag.TAG_STRING)) {
            estate.hot.add(item.getAsString());
        }
        final CompoundTag sent = tag.getCompound("Replicas");
        for (final String to : sent.getAllKeys()) {
            estate.replicas.put(to, sent.getLong(to));
        }
        final CompoundTag received = tag.getCompound("Copies");
        for (final String from : received.getAllKeys()) {
            final CompoundTag one = received.getCompound(from);
            final Map<String, Long> rows = new LinkedHashMap<>();
            final CompoundTag kept = one.getCompound("Rows");
            for (final String item : kept.getAllKeys()) {
                rows.put(item, kept.getLong(item));
            }
            estate.received(from, new Copy(one.getLong("At"), rows));
        }
        for (final Tag entry : tag.getList("Backups", Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) entry;
            estate.backups.addLast(new BackupSet(one.getString("Database"), one.getString("Host"),
                    one.getString("Path"), one.getLong("Day"), one.getLong("Bytes")));
        }
        estate.partitioned = tag.getBoolean("Partitioned");
        estate.autonomous = tag.getBoolean("Autonomous");
        estate.applied = tag.contains("Applied") ? tag.getLong("Applied") : -1L;
        estate.switchedOver = tag.contains("SwitchedOver") ? tag.getLong("SwitchedOver") : -1L;
        return estate;
    }

    private static ListTag strings(final Iterable<String> values) {
        final ListTag list = new ListTag();
        for (final String value : values) {
            list.add(StringTag.valueOf(value));
        }
        return list;
    }

    /** Whether a pluggable catalogue is open, and how. */
    enum OpenMode implements IStableName {
        /** Plugged in but closed: its views, procedures and states asleep. */
        MOUNTED("mounted"),
        /** Open for everything. */
        READ_WRITE("read_write"),
        /** Open, its views and procedures read, nothing declared or changed in it. */
        READ_ONLY("read_only");

        private final String name;

        private static final StableNames<OpenMode> NAMES = StableNames.of(OpenMode.class);

        OpenMode(final String name) {
            this.name = name;
        }

        @Override
        public String serializedName() {
            return name;
        }

        static OpenMode byName(final String name) {
            final OpenMode found = NAMES.find(name);
            return found == null ? MOUNTED : found;
        }
    }

    /**
     * A pluggable catalogue: its name, the team it belongs to (none for everyone), whether it is open, and what is its
     * own. While it is open its views and procedures are among the Mainframe's saved objects and its states among
     * those the engine holds, noted here by name; closed, they sleep here, written down.
     */
    static final class Catalogue {

        private final String name;
        private final Set<String> objects = new LinkedHashSet<>();
        private final List<IqlSavedObject> asleep = new ArrayList<>();
        private final Map<String, String> keeps = new LinkedHashMap<>();
        private final Map<Integer, String> watches = new LinkedHashMap<>();
        private final List<String> sleeping = new ArrayList<>();
        private String team;
        private OpenMode mode = OpenMode.MOUNTED;

        Catalogue(final String name, final String team) {
            this.name = name;
            this.team = team;
        }

        String name() {
            return name;
        }

        /** The team that may set its sessions in it, or empty for everyone. */
        String team() {
            return team;
        }

        void team(final String value) {
            this.team = value;
        }

        OpenMode mode() {
            return mode;
        }

        void mode(final OpenMode value) {
            this.mode = value;
        }

        /** Its saved objects now among the Mainframe's, each as its type's id and its name. */
        Set<String> objects() {
            return objects;
        }

        /** Its saved objects while it is closed or unplugged. */
        List<IqlSavedObject> asleep() {
            return asleep;
        }

        /** Its KEEP states now held, by item id, each as written. */
        Map<String, String> keeps() {
            return keeps;
        }

        /** Its watches now armed, by number, each as written. */
        Map<Integer, String> watches() {
            return watches;
        }

        /** Its states and watches while it is closed, each as written. */
        List<String> sleeping() {
            return sleeping;
        }

        /** How many of its objects are of {@code type}, open or asleep. */
        int count(final IqlDefinition.ObjectType type) {
            int counted = 0;
            final String prefix = key(type, "");
            for (final String object : objects) {
                if (object.startsWith(prefix)) {
                    counted++;
                }
            }
            for (final IqlSavedObject object : asleep) {
                if (object.type() == type) {
                    counted++;
                }
            }
            return counted;
        }

        /** How many states and watches are its own, held or asleep. */
        int states() {
            return keeps.size() + watches.size() + sleeping.size();
        }

        /** How an object of {@code type} named {@code object} is noted among a catalogue's objects. */
        static String key(final IqlDefinition.ObjectType type, final String object) {
            return type.id() + ":" + object.toLowerCase(Locale.ROOT);
        }

        CompoundTag save() {
            final CompoundTag tag = new CompoundTag();
            tag.putString("Name", name);
            tag.putString("Team", team);
            tag.putString("Mode", mode.serializedName());
            tag.put("Objects", strings(objects));
            final ListTag sleepingObjects = new ListTag();
            for (final IqlSavedObject object : asleep) {
                final CompoundTag one = new CompoundTag();
                one.putByte("Type", (byte) object.type().id());
                one.putString("Name", object.name());
                LongText.put(one, "Body", object.body());
                one.putByte("Trigger", (byte) object.triggerKind().id());
                one.putString("Spec", object.triggerSpec());
                sleepingObjects.add(one);
            }
            tag.put("Asleep", sleepingObjects);
            final CompoundTag held = new CompoundTag();
            keeps.forEach(held::putString);
            tag.put("Keeps", held);
            final CompoundTag armed = new CompoundTag();
            watches.forEach((number, written) -> armed.putString(Integer.toString(number), written));
            tag.put("Watches", armed);
            tag.put("Sleeping", strings(sleeping));
            return tag;
        }

        static Catalogue load(final CompoundTag tag) {
            final Catalogue catalogue = new Catalogue(tag.getString("Name").toUpperCase(Locale.ROOT),
                    tag.getString("Team"));
            catalogue.mode = OpenMode.byName(tag.getString("Mode"));
            for (final Tag object : tag.getList("Objects", Tag.TAG_STRING)) {
                catalogue.objects.add(object.getAsString());
            }
            for (final Tag entry : tag.getList("Asleep", Tag.TAG_COMPOUND)) {
                final CompoundTag one = (CompoundTag) entry;
                catalogue.asleep.add(new IqlSavedObject(IqlDefinition.ObjectType.byId(one.getByte("Type")),
                        one.getString("Name"), LongText.get(one, "Body"),
                        IqlDefinition.TriggerKind.byId(one.getByte("Trigger")), one.getString("Spec")));
            }
            final CompoundTag held = tag.getCompound("Keeps");
            for (final String item : held.getAllKeys()) {
                catalogue.keeps.put(item, held.getString(item));
            }
            final CompoundTag armed = tag.getCompound("Watches");
            for (final String number : armed.getAllKeys()) {
                try {
                    catalogue.watches.put(Integer.parseInt(number), armed.getString(number));
                } catch (final NumberFormatException ignored) {
                    // A watch saved under no number cannot be forgotten by one, so it is let go.
                }
            }
            for (final Tag written : tag.getList("Sleeping", Tag.TAG_STRING)) {
                catalogue.sleeping.add(written.getAsString());
            }
            return catalogue;
        }
    }

    /** A message on a queue: when it was put there, by whom, and what it says. */
    record Message(long at, String from, String body) {
    }

    /**
     * A materialized view's schedule: its name, the database its table is in, the query its rows come from, how often
     * they are refreshed, in ticks (none for only when asked), and when they last were.
     */
    record Refreshed(String name, UUID database, String query, long every, long last) {

        Refreshed at(final long when) {
            return new Refreshed(name, database, query, every, when);
        }
    }

    /** A copy of another network's catalogue: when it came, and each item's count then. */
    record Copy(long at, Map<String, Long> rows) {
    }

    /** A backup set: the database it holds, the server and path it was written to, the day, and its size. */
    record BackupSet(String database, String host, String path, long day, long bytes) {
    }
}
