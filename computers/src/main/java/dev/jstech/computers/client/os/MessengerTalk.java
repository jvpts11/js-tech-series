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
import dev.jstech.computers.messenger.MessengerRoom;
import dev.jstech.computers.messenger.Mood;
import dev.jstech.computers.messenger.Parcel;
import dev.jstech.computers.operation.payload.MessengerAct;
import dev.jstech.computers.operation.payload.MessengerStatePayload;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * One conversation as a window shows it: what was said, who is writing, the field something is written in with what can
 * be put into it or sent, and, in today's look, who is in the room and what passed through it. A window of its own and
 * the one window of the systems that keep everything in one draw it alike.
 */
final class MessengerTalk {

    private final AbstractMessengerWindow window;
    private final MessengerLink link;
    private final MessengerLines lines;
    private final TextField words;
    /* What was being written in the conversations left meanwhile. */
    private final Map<String, String> drafts = new HashMap<>();
    @Nullable
    private FileDialog files;
    private String room = "";
    private int ink;
    private long writingSaid;
    private long newest;
    private long shakenAt;

    private static final int BUDDY_BAR = 22;
    private static final int FACE_BOX = 56;
    private static final int SIDE_W = 104;
    private static final long WRITING_EVERY_MS = 2_000L;
    private static final long SHAKE_MS = 700L;
    /* A side for who is in a room is drawn only when the conversation keeps this much. */
    private static final int LEAST_WITH_SIDE = 280;

    MessengerTalk(final AbstractMessengerWindow window) {
        this.window = window;
        this.link = window.link;
        this.lines = new MessengerLines(this.link);
        this.words = window.field(MessengerLog.MOST_TEXT);
        this.words.setOnEnter(typed -> this.say()).setOnEdit(this::wrote);
    }

    /** The conversation shown, empty for none. */
    String room() {
        return this.room;
    }

    /** Shows the conversation {@code next}, keeping what was being written in the one before. */
    void show(final String next) {
        if (next.equals(this.room)) {
            return;
        }
        this.drafts.put(this.room, this.words.edit());
        this.room = next;
        this.newest = 0L;
        this.words.set(this.drafts.getOrDefault(next, ""));
        this.lines.toTheEnd();
        this.link.ask();
    }

    void scrolled(final int notches) {
        this.lines.scrolled(notches);
    }

    /** The conversation as its lines say it, for a test to read. */
    String asText() {
        final MessengerStatePayload.Open open = this.link.state().open(this.room);
        return open == null ? "" : MessengerLines.asText(this.link.state(), open);
    }

    /** Where the words are typed, for a test to press. */
    int[] wordsPoint() {
        return this.words.center();
    }

    /** Puts the field away while the window shows something else. */
    void hide() {
        this.words.setVisible(false);
    }

    void render(final PagePen pen, final MessengerLook.Style style, final int x, final int y, final int w,
                final int h) {
        final MessengerStatePayload state = this.link.state();
        final MessengerStatePayload.Open open = state.open(this.room);
        this.words.setVisible(open != null);
        if (open == null) {
            pen.smallMid(PagePen.say(MessengerTexts.PICK_A_TALK), x + w / 2, y + h / 2 - 4, pen.dim());
            return;
        }
        this.words.setPlaceholder(style == MessengerLook.Style.PANES ? PagePen.say(MessengerTexts.SAY_SOMETHING) : "");
        final int shake = this.shake(open);
        switch (style) {
            case BUDDY -> this.buddy(pen, state, open, x + shake, y, w, h);
            case TREE -> this.tree(pen, state, open, x + shake, y, w, h);
            case GLASS -> this.glass(pen, open, x + shake, y, w, h);
            case TABS -> this.tabs(pen, state, open, x + shake, y, w, h);
            case PANES -> this.panes(pen, state, open, x + shake, y, w, h);
        }
    }

    /* Frames XP's: a bar of what can be done, the talk with the two faces beside it, and the box it is written in. */
    private void buddy(final PagePen pen, final MessengerStatePayload state, final MessengerStatePayload.Open open,
                       final int x, final int y, final int w, final int h) {
        final MessengerList.Buddy c = MessengerList.buddy(pen.skin());
        pen.fill(x, y + BUDDY_BAR, w, h - BUDDY_BAR, c.ground());
        final MessengerStatePayload.Person other = MessengerWords.otherOf(state, this.room);
        final MessengerStatePayload.Room kept = state.room(this.room);
        final int tw = w - FACE_BOX - 24;
        final int ty = y + BUDDY_BAR + 7;
        final int th = h - BUDDY_BAR - 86;
        pen.fill(x + 7, ty, tw, th, pen.page());
        this.lines.render(pen, MessengerLook.Style.BUDDY, open, x + 8, ty + 14, tw - 2, th - 15);
        pen.outline(x + 7, ty, tw, th, c.line());
        final String to = PagePen.say(MessengerTexts.TO.with(this.link.nameOf(this.room)));
        pen.small(to, x + 12, ty + 4, c.dim());
        pen.small(pen.cut(other != null ? other.here() ? other.words() : PagePen.say(MessengerTexts.IS_NOT_HERE.with(
                other.name())) : kept == null ? "" : this.aboutOf(kept), tw - 24 - pen.smallW(to)),
                x + 20 + pen.smallW(to), ty + 4, c.dimWords());
        pen.fill(x + 8, ty + 13, tw - 2, 1, c.hair());
        // The bar, over what was said that reached under it.
        pen.graphics().fillGradient(x, y, x + w, y + BUDDY_BAR, c.foot(), c.headFoot());
        pen.fill(x, y + BUDDY_BAR - 1, w, 1, c.line());
        int at = x + 8;
        at = this.tool(pen, "invite", MessengerLook.PLUS, MessengerTexts.INVITE, at, y + 7, c.link(), c.ink(),
                this::invite);
        at = this.tool(pen, "file", MessengerLook.CLIP, MessengerTexts.SEND_FILE, at, y + 7, c.link(), c.ink(),
                () -> this.pickFile(false));
        at = this.tool(pen, "picture", MessengerLook.PIC, MessengerTexts.PICTURE, at, y + 7, c.link(), c.ink(),
                () -> this.pickFile(true));
        this.tool(pen, "nudge", MessengerLook.SHAKE, MessengerTexts.NUDGE, at, y + 7, c.link(), c.ink(), this::nudge);
        final int fy = ty + th + 3;
        pen.small(this.writing(state, open), x + 9, fy, c.dim());
        final int by = fy + 11;
        pen.graphics().fillGradient(x + 7, by, x + 7 + tw, by + 12, c.foot(), c.headFoot());
        this.smileAt(pen, x + 11, by + 2);
        this.inkAt(pen, x + 24, by + 2, c.ink());
        this.glyphTool(pen, "picture.small", MessengerLook.PIC, x + 38, by + 3, c.link(), () -> this.pickFile(true));
        this.glyphTool(pen, "nudge.small", MessengerLook.SHAKE, x + 52, by + 2, c.link(), this::nudge);
        final int sendW = Math.max(42, pen.smallW(PagePen.say(MessengerTexts.SEND)) + 12);
        this.words.setBounds(x + 7, by + 12, tw - sendW - 3, 24);
        pen.button("send", x + 7 + tw - sendW, by + 17, sendW, PagePen.say(MessengerTexts.SEND), true, this::say);
        final int fx = x + w - FACE_BOX - 9;
        this.framed(pen, other == null ? "" : other.picture(), this.room, fx, ty, c);
        this.framed(pen, state.me().map(MessengerStatePayload.Me::picture).orElse(""), "", fx, by + 36 - FACE_BOX, c);
        this.foot(pen, state, open, x + 9, y + h - 11, w - 18, c.dim());
    }

    private void framed(final PagePen pen, final String picture, final String key, final int x, final int y,
                        final MessengerList.Buddy c) {
        pen.fill(x, y, FACE_BOX, FACE_BOX, pen.page());
        pen.outline(x, y, FACE_BOX, FACE_BOX, c.line());
        if (picture.isEmpty()) {
            MessengerPaint.tile(pen, key, x + 4, y + 4, 48);
        } else {
            MessengerPaint.face(pen, this.link, picture, x + 4, y + 4, 48);
        }
    }

    /* Frames 95's: menus are the window's own; the talk sunken and all in text, and buttons under it. */
    private void tree(final PagePen pen, final MessengerStatePayload state, final MessengerStatePayload.Open open,
                      final int x, final int y, final int w, final int h) {
        final int th = h - 62;
        pen.fill(x, y, w, h, pen.soft());
        pen.skin().field(pen.graphics(), x + 4, y + 2, w - 8, th, false);
        this.lines.render(pen, MessengerLook.Style.TREE, open, x + 5, y + 4, w - 12, th - 4);
        final int by = y + th + 6;
        this.words.setBounds(x + 4, by, w - 60, 28);
        pen.button("send", x + w - 52, by, 47, PagePen.say(MessengerTexts.SEND), true, this::say);
        pen.button("nudge", x + w - 52, by + 15, 47, PagePen.say(MessengerTexts.NUDGE), false, this::nudge);
        int at = x + 4;
        at += pen.button("file", at, by + 34, 0, PagePen.say(MessengerTexts.SEND_FILE_DOTS), false,
                () -> this.pickFile(false)) + 4;
        at += pen.button("picture", at, by + 34, 0, PagePen.say(MessengerTexts.PICTURE_DOTS), false,
                () -> this.pickFile(true)) + 8;
        this.foot(pen, state, open, at, by + 37, x + w - 6 - at, pen.dim());
    }

    /* Quince's: only the balloons, and under them the field with a smile beside it. */
    private void glass(final PagePen pen, final MessengerStatePayload.Open open, final int x, final int y, final int w,
                       final int h) {
        final int fy = y + h - 24;
        this.lines.render(pen, MessengerLook.Style.GLASS, open, x, y + 4, w, h - 38);
        final String writing = this.writing(this.link.state(), open);
        pen.small(writing.isEmpty() ? pen.cut(PagePen.say(this.link.note()), w - 24) : writing, x + 12, fy - 10,
                pen.dim());
        final MessengerList.Glass c = MessengerList.glass();
        final boolean pulp = pen.skin().form() == OsSkin.Form.PULP;
        pen.graphics().fillGradient(x, fy, x + w, y + h, pulp ? c.headTop() : pen.soft(),
                pulp ? c.headFoot() : pen.soft());
        pen.fill(x, fy, w, 1, pen.line());
        this.glyphTool(pen, "more", MessengerLook.PLUS, x + 6, fy + 9, pen.dim(), () -> this.more(x + 6, fy));
        this.words.setBounds(x + 18, fy + 6, w - 40, 13);
        this.smileAt(pen, x + w - 16, fy + 9);
    }

    /* The free desktops': cards, a bar of marks under them, and a tall field with its button. */
    private void tabs(final PagePen pen, final MessengerStatePayload state, final MessengerStatePayload.Open open,
                      final int x, final int y, final int w, final int h) {
        final int by = y + h - 46;
        this.lines.render(pen, MessengerLook.Style.TABS, open, x, y + 2, w, by - y - 4);
        pen.fill(x, by, w, 13, pen.soft());
        this.smileAt(pen, x + 8, by + 3);
        this.glyphTool(pen, "file", MessengerLook.CLIP, x + 23, by + 3, pen.dim(), () -> this.pickFile(false));
        this.glyphTool(pen, "picture", MessengerLook.PIC, x + 38, by + 3, pen.dim(), () -> this.pickFile(true));
        this.glyphTool(pen, "nudge", MessengerLook.SHAKE, x + 53, by + 3, pen.dim(), this::nudge);
        this.glyphTool(pen, "more", MessengerLook.PLUS, x + 68, by + 3, pen.dim(), () -> this.more(x + 68, by));
        final String writing = this.writing(state, open);
        pen.smallTo(pen.cut(writing.isEmpty() ? PagePen.say(this.link.note()) : writing, w - 90), x + w - 8, by + 3,
                pen.dim());
        this.words.setBounds(x + 6, by + 18, w - 56, 22);
        pen.button("send", x + w - 45, by + 22, 38, PagePen.say(MessengerTexts.SEND), true, this::say);
    }

    /* Today's: the conversation's name over it, bubbles, and beside a room who is in it and what passed there. */
    private void panes(final PagePen pen, final MessengerStatePayload state, final MessengerStatePayload.Open open,
                       final int x, final int y, final int w, final int h) {
        final MessengerStatePayload.Room kept = state.room(this.room);
        final MessengerStatePayload.Person other = MessengerWords.otherOf(state, this.room);
        final int side = kept != null && w >= LEAST_WITH_SIDE ? SIDE_W : 0;
        final int rw = w - side;
        this.lines.render(pen, MessengerLook.Style.PANES, open, x, y + 30, rw, h - 66);
        pen.fill(x, y, w, 27, pen.page());
        final int named = pen.title(pen.cut(this.link.nameOf(this.room), rw - 60), x + 10, y + 5, pen.ink());
        String about = "";
        if (kept != null) {
            if (kept.reach() == MessengerRoom.Reach.PRIVATE) {
                pen.glyph(MessengerLook.LOCK, x + 14 + named, y + 5, pen.dim());
            }
            about = this.aboutOf(kept);
        } else if (other != null) {
            final String how = other.here() ? PagePen.say(other.mood().label())
                    : PagePen.say(MessengerTexts.LAST_SEEN.with(MessengerWords.lastHere(other.lastAt(),
                            state.service().clock())));
            about = other.here() && !other.words().isEmpty() ? how + ", " + other.words() : how;
        }
        pen.small(pen.cut(about, w - 40), x + 10, y + 16, pen.dim());
        pen.fill(x, y + 27, w, 1, pen.line());
        if (side == 0) {
            this.glyphTool(pen, "more", MessengerLook.DOWN, x + w - 16, y + 12, pen.dim(), () -> this.more(x + w - 120,
                    y + 20));
        }
        final int fy = y + h - 22;
        final String writing = this.writing(state, open);
        pen.small(pen.cut(writing.isEmpty() ? PagePen.say(this.link.note()) : writing, rw - 20), x + 10, fy - 13,
                pen.dim());
        pen.fill(x, fy - 4, rw, 1, pen.line());
        this.smileAt(pen, x + 10, fy + 3);
        this.glyphTool(pen, "file", MessengerLook.CLIP, x + 24, fy + 3, pen.dim(), () -> this.pickFile(false));
        this.glyphTool(pen, "picture", MessengerLook.PIC, x + 38, fy + 3, pen.dim(), () -> this.pickFile(true));
        final int sendW = Math.max(36, pen.smallW(PagePen.say(MessengerTexts.SEND)) + 10);
        this.words.setBounds(x + 50, fy, rw - 62 - sendW, 13);
        pen.button("send", x + rw - 8 - sendW, fy, sendW, PagePen.say(MessengerTexts.SEND), true, this::say);
        if (side > 0) {
            this.side(pen, state, open, kept, x + rw, y + 28, side, h - 28);
        }
    }

    /* Who is in the room, the last pictures and files that passed through it, and the way out. */
    private void side(final PagePen pen, final MessengerStatePayload state, final MessengerStatePayload.Open open,
                      final MessengerStatePayload.Room kept, final int x, final int y, final int w, final int h) {
        pen.fill(x, y, 1, h, pen.line());
        pen.strong(PagePen.say(MessengerTexts.IN_THE_ROOM), x + 8, y + 5, pen.ink());
        final List<MessengerStatePayload.Line> sent = new ArrayList<>();
        for (int i = open.lines().size() - 1; i >= 0; i--) {
            final MessengerStatePayload.Line line = open.lines().get(i);
            if (line.sent().map(s -> s.state() == Parcel.State.HERE).orElse(false)) {
                sent.add(line);
            }
        }
        final int foot = y + h - 30;
        final int room = foot - (sent.isEmpty() ? 0 : 74) - (y + 17) - 17;
        final int fits = Math.max(1, room / 17);
        int at = y + 17;
        for (int i = 0; i < Math.min(fits, open.members().size()); i++) {
            final MessengerStatePayload.Member member = open.members().get(i);
            final MessengerStatePayload.Person person = state.person(member.address());
            final MessengerStatePayload.Me me = state.me().orElse(null);
            final boolean mine = me != null && me.address().equals(member.address());
            MessengerPaint.face(pen, this.link, MessengerWords.pictureOf(state, member.address()), x + 8, at, 12);
            MessengerPaint.mood(pen, x + 17, at + 8, mine ? me.mood() : person == null ? Mood.OFF : person.mood(),
                    pen.page());
            final String name = pen.cut(MessengerWords.nameOf(state, member.address()), w - 42);
            pen.small(name, x + 27, at + 3, pen.ink());
            if (member.role() == MessengerRoom.Role.OWNER) {
                pen.glyph(MessengerLook.CROWN, x + 31 + pen.smallW(name), at + 3, MessengerLook.colours().crown());
            } else if (person != null && !person.network().isEmpty()) {
                pen.smallTo(pen.cut(person.network(), w - 40 - pen.smallW(name)), x + w - 8, at + 3, pen.dim());
            }
            at += 17;
        }
        if (open.members().size() > fits) {
            pen.small("+" + (open.members().size() - fits), x + 27, at - 1, pen.dim());
        }
        if (kept.invites()) {
            pen.button("invite", x + 8, at + 2, w - 16, PagePen.say(MessengerTexts.INVITE_SOMEONE), false,
                    this::invite);
        }
        if (!sent.isEmpty()) {
            this.sent(pen, sent, x + 8, foot - 70, w - 16);
        }
        if (kept.owned()) {
            this.wordAt(pen, "settings", MessengerTexts.SETTINGS, x + 8, foot + 3, pen.accent(), this::settings);
        }
        if (!kept.role().isEmpty()) {
            this.wordAt(pen, "leave", MessengerTexts.LEAVE, x + 8, foot + 16, MessengerLook.colours().bad(),
                    this::leave);
        }
    }

    private void sent(final PagePen pen, final List<MessengerStatePayload.Line> sent, final int x, final int y,
                      final int w) {
        pen.strong(PagePen.say(MessengerTexts.SENT_THINGS), x, y, pen.ink());
        int pictures = 0;
        int files = 0;
        for (final MessengerStatePayload.Line line : sent) {
            final MessengerStatePayload.Sent what = line.sent().orElseThrow();
            if (what.picture() && pictures < 3) {
                final int px = x + pictures * 30;
                pen.fill(px, y + 11, 27, 20, pen.soft());
                this.link.picture(this.room, String.valueOf(line.id()), drawn -> {
                    final int[] size = MessengerPaint.fitted(drawn, 27, 20);
                    MessengerPictures.draw(pen.graphics(), drawn, px + (27 - size[0]) / 2, y + 11 + (20 - size[1]) / 2,
                            size[0], size[1]);
                });
                pen.spot("sent." + line.id(), px, y + 11, 27, 20, () -> this.take(line));
                pictures++;
            } else if (!what.picture() && files < 2) {
                final int fy = y + 35 + files * 18;
                FileIcons.draw(pen.graphics(), x - 2, fy, FileIcons.kindOfPath(what.name(), false),
                        pen.skin().iconSet());
                pen.small(pen.cut(what.name(), w - 18), x + 16, fy, pen.ink());
                pen.small(MessengerWords.size(what.bytes()), x + 16, fy + 8, pen.dim());
                pen.spot("sent." + line.id(), x, fy, w, 17, () -> this.take(line));
                files++;
            }
        }
    }

    /* Parts */

    private int tool(final PagePen pen, final String id, final String[] glyph, final TextKey word, final int x,
                     final int y, final int mark, final int ink, final Runnable does) {
        final String said = PagePen.say(word);
        pen.glyph(glyph, x, y, mark);
        pen.small(said, x + 11, y, ink);
        final int wide = 11 + pen.smallW(said);
        if (pen.over(x, y - 2, wide, 12)) {
            pen.fill(x + 11, y + 8, wide - 11, 1, ink);
        }
        pen.spot(id, x - 2, y - 3, wide + 4, 14, does);
        return x + wide + 14;
    }

    private void glyphTool(final PagePen pen, final String id, final String[] glyph, final int x, final int y,
                           final int colour, final Runnable does) {
        pen.glyph(glyph, x, y, pen.over(x - 2, y - 2, 12, 12) ? pen.accent() : colour);
        pen.spot(id, x - 2, y - 3, 12, 13, does);
    }

    private void wordAt(final PagePen pen, final String id, final TextKey word, final int x, final int y,
                        final int colour, final Runnable does) {
        final String said = PagePen.say(word);
        pen.small(said, x, y, colour);
        final int wide = pen.smallW(said);
        if (pen.over(x, y - 1, wide, 10)) {
            pen.fill(x, y + 8, wide, 1, colour);
        }
        pen.spot(id, x - 1, y - 2, wide + 2, 12, does);
    }

    private void smileAt(final PagePen pen, final int x, final int y) {
        MessengerPaint.smile(pen, x, y);
        pen.spot("smile", x - 2, y - 2, 11, 12, () -> {
            final String now = this.words.edit();
            this.words.set(now + (now.isEmpty() || now.endsWith(" ") ? "" : " ") + MessengerPaint.SMILE);
            this.words.setCaret(this.words.edit().length());
        });
    }

    /* The letter that chooses the colour to write in, in that colour with a line of it under. */
    private void inkAt(final PagePen pen, final int x, final int y, final int own) {
        final int colour = MessengerLook.ink(this.ink, own);
        pen.strong("A", x, y - 1, colour);
        pen.fill(x - 1, y + 7, 8, 1, colour);
        pen.spot("ink", x - 3, y - 3, 12, 13, () -> this.ink = (this.ink + 1) % MessengerLook.inks());
    }

    /* The line under a conversation: what was last refused or done, or when something was last said. */
    private void foot(final PagePen pen, final MessengerStatePayload state, final MessengerStatePayload.Open open,
                      final int x, final int y, final int room, final int colour) {
        final MessengerStatePayload.Person other = MessengerWords.otherOf(state, this.room);
        final String note = PagePen.say(this.link.note());
        final String said;
        if (!note.isEmpty()) {
            said = note;
        } else if (MessengerLook.of(pen.skin()) == MessengerLook.Style.TREE) {
            final String writing = this.writing(state, open);
            said = !writing.isEmpty() || other == null ? writing : PagePen.say(!other.here()
                    ? MessengerTexts.IS_NOT_HERE.with(other.name()) : other.words().isEmpty()
                    ? MessengerTexts.IS_HERE.with(other.name())
                    : MessengerTexts.IS_HERE_WORDS.with(other.name(), other.words()));
        } else {
            said = open.lines().isEmpty() ? "" : PagePen.say(MessengerTexts.LAST_MESSAGE.with(
                    MessengerWords.when(open.lines().getLast().at(), state.service().clock())));
        }
        pen.small(pen.cut(said, room), x, y, colour);
    }

    private String writing(final MessengerStatePayload state, final MessengerStatePayload.Open open) {
        if (open.writing().isEmpty()) {
            return "";
        }
        final List<String> names = new ArrayList<>();
        open.writing().forEach(address -> names.add(MessengerWords.nameOf(state, address)));
        return PagePen.say(MessengerTexts.WRITING.with(String.join(", ", names)));
    }

    /** What a room is, in a line: who may find it, how many are in it and what it is for. */
    private String aboutOf(final MessengerStatePayload.Room kept) {
        final String line = PagePen.say(MessengerTexts.ROOM_LINE.of(kept.people(), PagePen.say(kept.reach().label()),
                kept.people()));
        return kept.about().isEmpty() ? line : line + " " + kept.about();
    }

    /* How far the talk is thrown to the side now: a nudge shakes it for a moment. */
    private int shake(final MessengerStatePayload.Open open) {
        final long last = open.lines().isEmpty() ? 0L : open.lines().getLast().id();
        if (last > this.newest) {
            final MessengerStatePayload.Line line = open.lines().getLast();
            final boolean mine = this.link.me() != null && line.from().equals(this.link.me().address());
            if (this.newest > 0L && line.kind() == MessengerLine.Kind.NUDGE) {
                this.shakenAt = System.currentTimeMillis();
            }
            if (mine) {
                this.lines.toTheEnd();
            }
            this.newest = last;
        }
        final long since = System.currentTimeMillis() - this.shakenAt;
        return since >= SHAKE_MS ? 0 : (int) Math.round(Math.sin(since / 22.0) * 3.0 * (SHAKE_MS - since) / SHAKE_MS);
    }

    /* What it does */

    private void say() {
        final String said = this.words.edit().strip();
        if (said.isEmpty() || this.room.isEmpty() || !this.link.state().service().online()) {
            return;
        }
        this.words.set("");
        this.writingSaid = 0L;
        this.link.send(MessengerAct.SAY, this.room, said, String.valueOf(this.ink));
    }

    private void nudge() {
        this.link.send(MessengerAct.NUDGE, this.room);
    }

    private void wrote() {
        final long now = System.currentTimeMillis();
        if (this.words.edit().isEmpty()) {
            if (this.writingSaid > 0L) {
                this.writingSaid = 0L;
                this.link.send(MessengerAct.WRITING, this.room, "");
            }
        } else if (now - this.writingSaid >= WRITING_EVERY_MS) {
            this.writingSaid = now;
            this.link.send(MessengerAct.WRITING, this.room);
        }
    }

    private void take(final MessengerStatePayload.Line line) {
        this.link.send(MessengerAct.TAKE, this.room, String.valueOf(line.id()));
    }

    private void pickFile(final boolean picture) {
        if (this.files == null) {
            this.files = new FileDialog(this.link.host(), this.window);
        }
        final String into = this.room;
        this.files.openFile((picture ? MessengerTexts.PICTURE : MessengerTexts.SEND_FILE).text(), "",
                picture ? List.of(FileDialog.Filter.of(MessengerTexts.PICTURES, FileType.PIX.extension(),
                        FileType.PNG.extension())) : List.of(FileDialog.Filter.ALL),
                path -> this.link.send(MessengerAct.SEND, into, path, picture ? "yes" : "no"));
    }

    private void invite() {
        final MessengerStatePayload.Room kept = this.link.state().room(this.room);
        if (kept != null) {
            ActiveDesktop.openDialogFor(this.window, MessengerPickApp.inviting(this.link, this.room));
        } else {
            // Two people talking become a room when somebody else is brought in.
            final MessengerStatePayload.Person other = MessengerWords.otherOf(this.link.state(), this.room);
            ActiveDesktop.openDialogFor(this.window, MessengerRoomApp.making(this.link,
                    other == null ? List.of() : List.of(other.address())));
        }
    }

    private void settings() {
        ActiveDesktop.openDialogFor(this.window, MessengerRoomApp.settling(this.link, this.room));
    }

    private void leave() {
        this.link.send(MessengerAct.LEAVE, this.room);
        this.show("");
    }

    /* What a look with no room for words offers behind its mark. */
    private void more(final int x, final int y) {
        this.window.openMenu(this.menu(), x, y);
    }

    /** Everything a conversation offers, as a menu. */
    List<ContextMenu.Item> menu() {
        final MessengerStatePayload.Room kept = this.link.state().room(this.room);
        final List<ContextMenu.Item> items = new ArrayList<>();
        items.add(new ContextMenu.Item(PagePen.say(MessengerTexts.INVITE), kept == null || kept.invites(),
                this::invite));
        items.add(new ContextMenu.Item(PagePen.say(MessengerTexts.SEND_FILE_DOTS), true, () -> this.pickFile(false)));
        items.add(new ContextMenu.Item(PagePen.say(MessengerTexts.PICTURE_DOTS), true, () -> this.pickFile(true)));
        items.add(new ContextMenu.Item(PagePen.say(MessengerTexts.NUDGE), true, this::nudge));
        if (kept != null) {
            items.add(ContextMenu.Item.separator());
            items.add(new ContextMenu.Item(PagePen.say(MessengerTexts.SETTINGS), kept.owned(), this::settings));
            items.add(new ContextMenu.Item(PagePen.say(MessengerTexts.LEAVE), !kept.role().isEmpty(), this::leave));
        }
        return items;
    }
}
