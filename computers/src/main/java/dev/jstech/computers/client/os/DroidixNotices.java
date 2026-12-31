/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.MessengerAct;
import dev.jstech.computers.operation.payload.MessengerStatePayload;
import dev.jstech.computers.operation.payload.desktop.DeskGlancePayload;
import dev.jstech.core.client.gui.component.TypedText;
import dev.jstech.core.time.GameCalendar;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * Droidix's notices on the PC, in the pane from the bar at the top: what has come since the desk came up, a craft that
 * is running with how far it has got, and somebody's message with a field to answer it by without opening it.
 */
final class DroidixNotices {

    private final DesktopState desktop;
    private final DroidixShell shell;
    /** The message being answered, by the window its notice opens, and what is typed so far. */
    private String answering = "";
    private final TypedText typed = new TypedText(MOST_LETTERS);

    private static final int HEAD_H = 15;
    private static final int CARD_H = 30;
    private static final int CRAFT_H = 34;
    private static final int TALK_H = 62;
    private static final int GAP = 3;
    private static final int FOOT = 5;
    private static final int SIDE = 8;
    /* Where a card's words begin, past its icon. */
    private static final int WORDS_X = 28;
    private static final int MOST_LETTERS = 200;
    private static final String TALK = "jsc:messenger/talk/";

    DroidixNotices(final DesktopState desktop, final DroidixShell shell) {
        this.desktop = desktop;
        this.shell = shell;
    }

    /** The icon of what a notice opens: the Messenger's for a conversation, the alerts' for one that opens nothing. */
    static void icon(final DesktopState desktop, final DroidixPen pen, final String opens, final float x,
                     final float y) {
        final String key = opens.startsWith(TALK) ? MessengerApp.KEY : opens;
        final ResourceLocation program = key.isEmpty() ? null : desktop.programIdFor(key);
        if (program == null) {
            pen.picture("alerts", x, y, DroidixPen.SHELF_ICON);
        } else {
            pen.icon(program, x, y, DroidixPen.SHELF_ICON);
        }
    }

    /** Opened: what it lists has been seen, and the one that had come up over the desk goes. */
    void opened() {
        this.desktop.notices().dismissBalloon();
        this.desktop.notices().markRead();
        this.answering = "";
        this.typed.clear();
    }

    /** How tall the list is with its heading, in {@code room} at the most. */
    int height(final int room) {
        int h = HEAD_H;
        for (final Card card : this.cards()) {
            if (h + card.tall() + GAP + FOOT > room) {
                break;
            }
            h += card.tall() + GAP;
        }
        return h == HEAD_H ? HEAD_H + 14 : h + FOOT - GAP;
    }

    /** Draws the list from {@code y} down in a pane at {@code x}, {@code w} wide, as many cards as {@code room} has. */
    void render(final DroidixPen pen, final int x, final int y, final int w, final int room) {
        final DroidixInk.Colours c = pen.colours();
        pen.text(DroidixPen.say(DroidixTexts.NOTICES), x + 9, y + 4, c.dim(), DroidixPen.SMALL);
        final List<Card> cards = this.cards();
        if (cards.isEmpty()) {
            pen.text(DroidixPen.say(DroidixTexts.NO_NOTICES), x + 9, y + HEAD_H + 2, c.ink(), DroidixPen.SMALL);
            return;
        }
        final String clear = DroidixPen.say(DroidixTexts.CLEAR_NOTICES);
        pen.link("clear_all", clear, x + w - 9 - pen.wide(clear, DroidixPen.SMALL), y + 4, () ->
                this.desktop.notices().clearAll());
        int at = HEAD_H;
        for (final Card card : cards) {
            if (at + card.tall() + GAP + FOOT > room) {
                return;
            }
            final Place place = new Place(x + SIDE, y + at, w - 2 * SIDE);
            pen.rect(place.x(), place.y(), place.w(), card.tall(), c.card());
            if (card.craft() != null) {
                this.craft(pen, card.craft(), place);
            } else if (card.talk() == null) {
                this.plain(pen, card.notice(), place);
            } else {
                this.talk(pen, card.notice(), card.talk(), place);
            }
            at += card.tall() + GAP;
        }
    }

    /** A letter typed into an answer; answers whether one was being written. */
    boolean typed(final char letter) {
        if (this.answering.isEmpty()) {
            return false;
        }
        this.typed.type(letter);
        return true;
    }

    /** Enter sends the answer, the rest are the field's own; answers whether one was being written. */
    boolean key(final int key, final int modifiers) {
        if (this.answering.isEmpty()) {
            return false;
        }
        if (!this.typed.press(key, modifiers)
                && (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER)) {
            this.say(this.answering, this.typed.text());
        }
        return true;
    }

    /* Everything there is to show: the messages first, then the craft under way, then the rest, as each came. */
    private List<Card> cards() {
        final List<Card> talks = new ArrayList<>();
        final List<Card> rest = new ArrayList<>();
        for (final DesktopNotices.Notice notice : this.desktop.notices().history()) {
            final String talk = this.talkOf(notice);
            if (talk == null) {
                rest.add(new Card(notice, null, null, CARD_H));
            } else {
                talks.add(new Card(notice, talk, null, TALK_H));
            }
        }
        DeskGlance.at(this.desktop).craft().ifPresent(craft -> talks.add(new Card(null, null, craft, CRAFT_H)));
        talks.addAll(rest);
        return talks;
    }

    private void plain(final DroidixPen pen, final DesktopNotices.Notice notice, final Place at) {
        final DroidixInk.Colours c = pen.colours();
        final float room = at.w() - WORDS_X - 6;
        pen.hover(at.x(), at.y(), at.w(), CARD_H);
        icon(this.desktop, pen, notice.opens(), at.x() + 4, at.y() + 5);
        pen.text(pen.cut(notice.title(), room, DroidixPen.WORDS), at.x() + WORDS_X, at.y() + 5, c.ink(),
                DroidixPen.WORDS);
        pen.text(pen.cut(notice.body(), room, DroidixPen.SMALL), at.x() + WORDS_X, at.y() + 17, c.dim(),
                DroidixPen.SMALL);
        if (!notice.opens().isEmpty()) {
            pen.hit("show", at.x(), at.y(), at.w(), CARD_H, () -> this.show(notice));
        }
    }

    private void craft(final DroidixPen pen, final DeskGlancePayload.Craft craft, final Place at) {
        final DroidixInk.Colours c = pen.colours();
        final float room = at.w() - WORDS_X - 6;
        pen.picture("network", at.x() + 4, at.y() + 5, DroidixPen.SHELF_ICON);
        final String what = craft.item().stack(1).getHoverName().getString().toLowerCase(Locale.ROOT);
        pen.text(pen.cut(DroidixPen.say(DroidixTexts.CRAFTING.with(craft.total(), what)), room, DroidixPen.WORDS),
                at.x() + WORDS_X, at.y() + 5, c.ink(), DroidixPen.WORDS);
        final Minecraft game = Minecraft.getInstance();
        final long left = game.level == null || craft.doneAt() == DeskGlancePayload.UNKNOWN ? 0
                : craft.doneAt() - game.level.getDayTime();
        // Minutes of the world's clock, which is what the hour on the bar is told in.
        final long minutes = Math.max(1L, left * 60L / GameCalendar.HOUR_TICKS);
        pen.text(DroidixPen.say(left <= 0 ? DroidixTexts.MADE.with(craft.made()) : DroidixTexts.MADE_LEFT.with(
                craft.made(), DroidixTexts.MINUTES_LEFT.of(minutes))), at.x() + WORDS_X, at.y() + 17, c.dim(),
                DroidixPen.SMALL);
        pen.meter(at.x() + WORDS_X, at.y() + 27, room, craft.made() / (double) craft.total(), 3, null);
    }

    /* Somebody's message, with a field to answer in, one answer ready made, and a way to say it was read. */
    private void talk(final DroidixPen pen, final DesktopNotices.Notice notice, final String room, final Place at) {
        final DroidixInk.Colours c = pen.colours();
        final float x = at.x() + WORDS_X;
        final int y = at.y();
        final float wide = at.w() - WORDS_X - 6;
        icon(this.desktop, pen, notice.opens(), at.x() + 4, y + 5);
        final String when = notice.time().equals(this.desktop.prefs().clockText())
                ? DroidixPen.say(DroidixTexts.NOW) : notice.time();
        final float whenW = pen.wide(when, DroidixPen.SMALL);
        pen.text(pen.cut(notice.title(), wide - whenW - 4, DroidixPen.WORDS), x, y + 5, c.ink(), DroidixPen.WORDS);
        pen.textTo(when, x + wide, y + 6, c.dim(), DroidixPen.SMALL);
        pen.text(pen.cut(notice.body(), wide, DroidixPen.SMALL), x, y + 17, c.dim(), DroidixPen.SMALL);
        pen.hit("open_talk", at.x(), y, at.w(), 26, () -> this.show(notice));
        final boolean here = room.equals(this.answering);
        pen.rect(x, y + 28, wide, 14, c.high());
        if (here) {
            this.typed.draw(pen.graphics(), pen.font(), x + 5, y + 32, wide - 10, DroidixPen.SMALL, c.ink(),
                    TypedText.blinks());
            pen.rect(x, y + 41, wide, DroidixPen.LINE, c.accent());
        } else {
            pen.text(DroidixPen.say(DroidixTexts.REPLY), x + 5, y + 32, c.dim(), DroidixPen.SMALL);
        }
        pen.hit("reply", x, y + 28, wide, 14, () -> {
            this.answering = room;
            this.typed.clear();
        });
        final String way = DroidixPen.say(DroidixTexts.ON_MY_WAY);
        final float said = pen.link("on_my_way", way, x, y + 49, () -> this.say(room, way));
        pen.link("read", DroidixPen.say(DroidixTexts.MARK_AS_READ), x + said + 10, y + 49, () -> {
            this.link().send(MessengerAct.LOOK, room);
            this.desktop.notices().forget(notice);
        });
    }

    private void show(final DesktopNotices.Notice notice) {
        this.desktop.notices().forget(notice);
        this.shell.close();
        this.desktop.opener().openFromNotice(notice.opens());
    }

    private void say(final String room, final String words) {
        if (!words.isBlank()) {
            this.link().send(MessengerAct.SAY, room, words, "0");
        }
        this.answering = "";
        this.typed.clear();
        for (final DesktopNotices.Notice notice : List.copyOf(this.desktop.notices().history())) {
            if (room.equals(this.talkOf(notice))) {
                this.desktop.notices().forget(notice);
            }
        }
    }

    /* The conversation a notice is of, or null for a notice of anything else. */
    @Nullable
    private String talkOf(final DesktopNotices.Notice notice) {
        if (!notice.opens().startsWith(TALK)) {
            return null;
        }
        for (final MessengerStatePayload.Talk talk : this.link().state().talks()) {
            if (MessengerTalkApp.keyOf(talk.room()).equals(notice.opens())) {
                return talk.room();
            }
        }
        return null;
    }

    private MessengerLink link() {
        return MessengerLink.of(this.desktop.hostPos(), this.desktop.monitorPos());
    }

    /** One of the list's cards: a notice, with the conversation it is of where it is of one, or the craft. */
    private record Card(@Nullable DesktopNotices.Notice notice, @Nullable String talk,
                        @Nullable DeskGlancePayload.Craft craft, int tall) {
    }

    /** Where a card stands and how wide it is. */
    private record Place(int x, int y, int w) {
    }
}
