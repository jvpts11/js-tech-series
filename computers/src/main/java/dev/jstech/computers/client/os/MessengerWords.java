/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.messenger.MessengerLine;
import dev.jstech.computers.messenger.MessengerLog;
import dev.jstech.computers.messenger.Mood;
import dev.jstech.computers.messenger.Tie;
import dev.jstech.computers.operation.payload.MessengerStatePayload;
import dev.jstech.core.text.Text;
import dev.jstech.core.time.GameCalendar;
import java.util.Locale;
import org.jetbrains.annotations.Nullable;

/**
 * How the Messenger puts what it knows into words, on a computer and on a telephone: when something was, what a line
 * comes to, who somebody is.
 */
public final class MessengerWords {

    private MessengerWords() {
    }

    /** What a room is called: the one everybody is in, by its name in the player's language. */
    public static String roomName(final MessengerStatePayload.Room room) {
        return MessengerLog.LOBBY.equals(room.key()) && MessengerTexts.EVERYBODY.english().equals(room.name())
                ? PagePen.say(MessengerTexts.EVERYBODY) : room.name();
    }

    /** The hour and the minute of a moment by the world's clock. */
    static String hour(final long clock) {
        return String.format(Locale.ROOT, "%02d:%02d", GameCalendar.hourOf(clock), GameCalendar.minuteOf(clock));
    }

    /** When something was, as a list says it: the hour today, the day before that. */
    public static String when(final long clock, final long now) {
        return GameCalendar.day(clock) == GameCalendar.day(now) ? hour(clock)
                : PagePen.say(MessengerTexts.DAY.with(GameCalendar.day(clock)));
    }

    /** When somebody was last here, as said of them. */
    static Text lastHere(final long clock, final long now) {
        if (clock < 0L) {
            return MessengerTexts.NEVER.text();
        }
        final long days = GameCalendar.day(now) - GameCalendar.day(clock);
        return days <= 0L ? MessengerTexts.TODAY_AT.with(hour(clock)) : days == 1L ? MessengerTexts.YESTERDAY.text()
                : MessengerTexts.ON_DAY.with(GameCalendar.day(clock));
    }

    /** What stands beside somebody's name in a list: their words, or when they were last here; empty for nothing. */
    public static String beside(final MessengerStatePayload.Person person, final long now) {
        if (person.tie() == Tie.BLOCKED) {
            return PagePen.say(MessengerTexts.KEPT_OUT);
        }
        if (person.tie() == Tie.ASKED) {
            return PagePen.say(MessengerTexts.WAITING);
        }
        if (person.mood() != Mood.OFF || person.tie() == Tie.ASKS) {
            return person.words();
        }
        return person.lastAt() < 0L ? "" : PagePen.say(MessengerTexts.LAST_SEEN.with(lastHere(person.lastAt(), now)));
    }

    /** What a line comes to in one, with nobody named. */
    static String gist(final MessengerStatePayload.Line line) {
        if (line.kind() == MessengerLine.Kind.SENT && line.sent().isPresent()) {
            return PagePen.say(line.sent().get().picture() ? MessengerTexts.SENT_PICTURE.text()
                    : MessengerTexts.SENT_FILE.with(line.sent().get().name()));
        }
        return line.text();
    }

    /** What a line that nobody said says: who came, who went, who nudged; empty for something said. */
    public static String told(final MessengerStatePayload state, final MessengerStatePayload.Line line) {
        final String name = nameOf(state, line.from());
        return switch (line.kind()) {
            case CAME -> PagePen.say(MessengerTexts.CAME.with(name));
            case WENT -> PagePen.say(MessengerTexts.WENT.with(name));
            case NUDGE -> PagePen.say(MessengerTexts.NUDGED.with(name));
            default -> "";
        };
    }

    /** What a conversation's last line comes to under its name: who said it, where that is not plain. */
    public static String last(final MessengerStatePayload state, final MessengerStatePayload.Talk talk) {
        final MessengerStatePayload.Line line = talk.last().orElse(null);
        final String me = state.me().map(MessengerStatePayload.Me::address).orElse("");
        if (line == null) {
            return "";
        }
        final String told = told(state, line);
        if (!told.isEmpty()) {
            return told;
        }
        return line.from().equals(me) ? PagePen.say(MessengerTexts.YOU_SAID.with(gist(line)))
                : MessengerLog.isPrivate(talk.room()) ? gist(line)
                : PagePen.say(MessengerTexts.THEY_SAID.with(nameOf(state, line.from()), gist(line)));
    }

    /** What whoever {@code address} names is called, me among them. */
    public static String nameOf(final MessengerStatePayload state, final String address) {
        final MessengerStatePayload.Me me = state.me().orElse(null);
        if (me != null && me.address().equals(address)) {
            return me.name();
        }
        final MessengerStatePayload.Person person = state.person(address);
        return person == null ? address : person.name();
    }

    /** The picture whoever {@code address} names is known by, me among them. */
    public static String pictureOf(final MessengerStatePayload state, final String address) {
        final MessengerStatePayload.Me me = state.me().orElse(null);
        if (me != null && me.address().equals(address)) {
            return me.picture();
        }
        final MessengerStatePayload.Person person = state.person(address);
        return person == null ? address : person.picture();
    }

    /** The other one of the conversation {@code room}, or null for a room and for nobody known. */
    @Nullable
    public static MessengerStatePayload.Person otherOf(final MessengerStatePayload state, final String room) {
        final MessengerStatePayload.Me me = state.me().orElse(null);
        return me == null || !MessengerLog.isPrivate(room) ? null
                : state.person(MessengerLog.otherIn(room, me.address()));
    }

    static String size(final long bytes) {
        return MessengerLog.sizeText(bytes);
    }
}
