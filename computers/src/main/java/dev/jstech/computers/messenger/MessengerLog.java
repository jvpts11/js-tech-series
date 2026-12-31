/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.messenger;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.UnaryOperator;
import org.jetbrains.annotations.Nullable;

/**
 * Every conversation a Messenger Service keeps, and what they weigh.
 *
 * <p>The weight is the point of this program rather than a detail of it: what is kept grows on the disk as people talk
 * and send each other things, and a busy service on a small server runs it out of room while the player watches.
 */
public final class MessengerLog {

    private final Map<String, Deque<MessengerLine>> byRoom = new LinkedHashMap<>();
    /* The files of lines that fell off or were deleted, still to be taken off the service's disk. */
    private final List<Parcel> dropped = new ArrayList<>();
    private int size;
    private long bytes;
    private long next = 1L;

    /** How many lines of one conversation are kept before the oldest fall off the end. */
    public static final int MOST_IN_A_ROOM = 300;
    /** The longest one line may be. */
    public static final int MOST_TEXT = 200;
    /** The room everybody who signs up here is put in. */
    public static final String LOBBY = "lobby";

    private static final long KILOBYTE = 1024L;
    /* What joins the two addresses of a conversation between two people. */
    private static final char PAIR = '|';

    /**
     * The conversation two people share, whichever of them opened it: named from both in a fixed order, so they do not
     * each talk into one named after the other.
     */
    public static String privateRoom(final String a, final String b) {
        final String first = a.toLowerCase(Locale.ROOT);
        final String second = b.toLowerCase(Locale.ROOT);
        return first.compareTo(second) <= 0 ? first + PAIR + second : second + PAIR + first;
    }

    /** Whether {@code room} is a conversation between two people. */
    public static boolean isPrivate(final String room) {
        return room.indexOf(PAIR) >= 0;
    }

    /** Whether {@code who} is one of the two the private conversation {@code room} is between. */
    public static boolean between(final String room, final String who) {
        final int bar = room.indexOf(PAIR);
        return bar >= 0 && (room.substring(0, bar).equalsIgnoreCase(who)
                || room.substring(bar + 1).equalsIgnoreCase(who));
    }

    /** The other one in the private conversation {@code room}, as {@code me} sees it; empty for a room. */
    public static String otherIn(final String room, final String me) {
        final int bar = room.indexOf(PAIR);
        if (bar < 0) {
            return "";
        }
        final String first = room.substring(0, bar);
        return first.equalsIgnoreCase(me) ? room.substring(bar + 1) : first;
    }

    /**
     * Keeps one line, the oldest of its conversation falling off once that is full. Its words are cut to what a line
     * may hold.
     */
    public MessengerLine add(final String room, final String from, final String text, final long at,
                             final MessengerLine.Kind kind, final int ink, final boolean unheard,
                             @Nullable final Parcel parcel) {
        final String said = text.strip();
        final MessengerLine line = new MessengerLine(next++, room.toLowerCase(Locale.ROOT), from,
                said.length() > MOST_TEXT ? said.substring(0, MOST_TEXT) : said, at, kind, ink, unheard, parcel);
        put(line);
        return line;
    }

    /** Takes a line back as it was saved. */
    public void restore(final MessengerLine line) {
        put(line);
        next = Math.max(next, line.id() + 1);
    }

    /** The last {@code limit} lines of {@code room} that {@code viewer} is shown, the oldest first. */
    public List<MessengerLine> room(final String room, final String viewer, final int limit) {
        final Deque<MessengerLine> said = byRoom.get(room.toLowerCase(Locale.ROOT));
        if (said == null) {
            return List.of();
        }
        final List<MessengerLine> out = new ArrayList<>();
        final Iterator<MessengerLine> newest = said.descendingIterator();
        while (newest.hasNext() && out.size() < limit) {
            final MessengerLine line = newest.next();
            if (line.shownTo(viewer)) {
                out.add(line);
            }
        }
        return List.copyOf(out.reversed());
    }

    /** The newest line of {@code room} that {@code viewer} is shown, or null. */
    @Nullable
    public MessengerLine last(final String room, final String viewer) {
        final List<MessengerLine> last = room(room, viewer, 1);
        return last.isEmpty() ? null : last.getFirst();
    }

    /** How many lines of others in {@code room} came after the one numbered {@code read}, unseen by {@code viewer}. */
    public int unread(final String room, final String viewer, final long read) {
        final Deque<MessengerLine> said = byRoom.get(room.toLowerCase(Locale.ROOT));
        int count = 0;
        if (said != null) {
            final Iterator<MessengerLine> newest = said.descendingIterator();
            while (newest.hasNext()) {
                final MessengerLine line = newest.next();
                if (line.id() <= read) {
                    break;
                }
                if (line.kind().speaks() && !line.from().equals(viewer) && line.shownTo(viewer)) {
                    count++;
                }
            }
        }
        return count;
    }

    /** The conversations anything was said in, in the order each was first spoken in. */
    public List<String> rooms() {
        return List.copyOf(byRoom.keySet());
    }

    /** The line numbered {@code id} in {@code room}, or null. */
    @Nullable
    public MessengerLine find(final String room, final long id) {
        for (final MessengerLine line : byRoom.getOrDefault(room.toLowerCase(Locale.ROOT), new ArrayDeque<>())) {
            if (line.id() == id) {
                return line;
            }
        }
        return null;
    }

    /** Puts what {@code change} makes of the line numbered {@code id} in its place; the new line, or null. */
    @Nullable
    public MessengerLine change(final String room, final long id, final UnaryOperator<MessengerLine> change) {
        final Deque<MessengerLine> said = byRoom.get(room.toLowerCase(Locale.ROOT));
        if (said == null) {
            return null;
        }
        MessengerLine changed = null;
        final List<MessengerLine> all = new ArrayList<>(said);
        for (int i = 0; i < all.size(); i++) {
            final MessengerLine was = all.get(i);
            if (was.id() == id) {
                changed = change.apply(was);
                bytes += changed.bytes() - was.bytes();
                drop(was.parcel(), changed.parcel());
                all.set(i, changed);
            }
        }
        said.clear();
        said.addAll(all);
        return changed;
    }

    /** Every line kept, conversation by conversation, each oldest first, for writing it all down. */
    public List<MessengerLine> all() {
        final List<MessengerLine> out = new ArrayList<>(size);
        byRoom.values().forEach(out::addAll);
        return List.copyOf(out);
    }

    public int size() {
        return size;
    }

    /** What it all weighs on the disk, in bytes. */
    public long bytes() {
        return bytes;
    }

    /** Every conversation kept: how many lines it has, what they weigh and when the last one was said. */
    public List<Conversation> conversations() {
        final List<Conversation> out = new ArrayList<>();
        byRoom.forEach((room, said) -> {
            long weight = 0L;
            for (final MessengerLine line : said) {
                weight += line.bytes();
            }
            out.add(new Conversation(room, said.size(), weight, said.getLast().at()));
        });
        return List.copyOf(out);
    }

    /** Throws away everything said in {@code room}; what was thrown away, or null when nothing was. */
    @Nullable
    public Conversation delete(final String room) {
        final String wanted = room.toLowerCase(Locale.ROOT);
        for (final Conversation conversation : conversations()) {
            if (conversation.room().equals(wanted)) {
                for (final MessengerLine line : byRoom.remove(wanted)) {
                    drop(line.parcel(), null);
                    size--;
                }
                bytes -= conversation.bytes();
                return conversation;
            }
        }
        return null;
    }

    /** Throws away every conversation; what was thrown away, oldest first. */
    public List<Conversation> deleteAll() {
        final List<Conversation> gone = conversations();
        gone.forEach(conversation -> delete(conversation.room()));
        return gone;
    }

    /** The files no line waits on any more, once: whoever asks takes them off the disk. */
    public List<Parcel> dropped() {
        final List<Parcel> gone = List.copyOf(dropped);
        dropped.clear();
        return gone;
    }

    /** What something weighs on a disk, in the unit that keeps the number short: 640 B, 12 KB, 1.4 MB. */
    public static String sizeText(final long bytes) {
        if (bytes < KILOBYTE) {
            return bytes + " B";
        }
        if (bytes < KILOBYTE * KILOBYTE) {
            return Math.round(bytes / (double) KILOBYTE) + " KB";
        }
        final double megabytes = bytes / (double) (KILOBYTE * KILOBYTE);
        return megabytes == Math.rint(megabytes) ? Math.round(megabytes) + " MB"
                : String.format(Locale.ROOT, "%.1f MB", megabytes);
    }

    private void put(final MessengerLine line) {
        final Deque<MessengerLine> said = byRoom.computeIfAbsent(line.room(), room -> new ArrayDeque<>());
        said.addLast(line);
        size++;
        bytes += line.bytes();
        while (said.size() > MOST_IN_A_ROOM) {
            final MessengerLine oldest = said.removeFirst();
            size--;
            bytes -= oldest.bytes();
            drop(oldest.parcel(), null);
        }
    }

    /* Notes the file of {@code was} as one to take off the disk, when {@code now} does not wait on it as well. */
    private void drop(@Nullable final Parcel was, @Nullable final Parcel now) {
        if (was != null && !was.kept().isEmpty() && (now == null || !now.kept().equals(was.kept()))) {
            dropped.add(was);
        }
    }

    /**
     * One conversation the service keeps.
     *
     * @param room   its room, or two people's addresses
     * @param lines  how many lines it has
     * @param bytes  what it weighs on the disk
     * @param lastAt the game time of the last of them
     */
    public record Conversation(String room, int lines, long bytes, long lastAt) {
    }
}
