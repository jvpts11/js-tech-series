/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.messenger.MessengerLine;
import dev.jstech.computers.messenger.MessengerLog;
import dev.jstech.computers.messenger.Parcel;
import dev.jstech.computers.operation.payload.MessengerAct;
import dev.jstech.computers.operation.payload.MessengerStatePayload;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * What was said in a conversation, laid out as the messengers of that system's day laid it out: names over their
 * words, all in text, cards, glass balloons or today's bubbles. The newest is at the foot, and the wheel goes back
 * over the rest.
 */
@PaletteHolder
final class MessengerLines {

    private final MessengerLink link;
    /* The pictures opened in a look that keeps them one word away. */
    private final Set<Long> looked = new HashSet<>();
    private int up;
    private int whole;
    private int room;

    private static final Palette<Balloons> BALLOONS = Palettes.declare(JsComputers.MODID, "app/messenger_balloons",
            new Balloons(0xFF8AC4FF, 0xFFC8E4FF, 0xFFD8D8DC, 0xFFF4F4F6, 0xFF141414, 0x70FFFFFF, 0xFF0A84FF, 0xFFFFFFFF,
                    0xFFE5E5EA, 0xFF3A3A3E, 0xFFF0F0F4));
    private static final int GAP = 5;
    private static final int PICTURE_W = 92;
    private static final int PICTURE_H = 50;
    /* How many of the world's minutes go by before a conversation says the hour again. */
    private static final long QUIET = 250L;
    private static final int WHEEL = 24;

    MessengerLines(final MessengerLink link) {
        this.link = link;
    }

    /** The wheel turned over it. */
    void scrolled(final int notches) {
        this.up = Math.max(0, Math.min(Math.max(0, this.whole - this.room), this.up + notches * WHEEL));
    }

    /** Back to the newest line, as when something is said here or another conversation is opened. */
    void toTheEnd() {
        this.up = 0;
    }

    void render(final PagePen pen, final MessengerLook.Style style, final MessengerStatePayload.Open open, final int x,
                final int y, final int w, final int h) {
        this.room = h;
        if (open.lines().isEmpty()) {
            pen.small(PagePen.say(MessengerTexts.NOTHING_SAID), x + 6, y + 5, pen.dim());
            this.whole = 0;
            return;
        }
        final Way way = switch (style) {
            case BUDDY -> new Names(pen, open, x, w);
            case TREE -> new Words(pen, open, x, w);
            case TABS -> new Cards(pen, open, x, w);
            case GLASS -> new Balloon(pen, open, x, w);
            case PANES -> new Bubbles(pen, open, x, w);
        };
        int tall = 0;
        final List<Integer> heights = new ArrayList<>();
        for (int i = 0; i < open.lines().size(); i++) {
            final int each = way.draw(i, 0, false);
            heights.add(each);
            tall += each;
        }
        this.whole = tall + 4;
        this.up = Math.max(0, Math.min(this.up, Math.max(0, this.whole - h)));
        Draw.pushScissor(pen.graphics(), x, y, x + w, y + h);
        int at = this.whole <= h ? y + 4 : y + h - this.whole + this.up + 4;
        for (int i = 0; i < heights.size(); i++) {
            if (at + heights.get(i) > y && at < y + h) {
                way.draw(i, at, true);
            }
            at += heights.get(i);
        }
        Draw.popScissor(pen.graphics());
        pen.scrolled(x + w - 3, y, h, Math.max(0, this.whole - h - this.up), this.whole, h,
                to -> this.up = Math.max(0, this.whole - h - to));
    }

    /** What the lines say, one a row, for a test to read. */
    static String asText(final MessengerStatePayload state, final MessengerStatePayload.Open open) {
        final StringBuilder out = new StringBuilder();
        for (final MessengerStatePayload.Line line : open.lines()) {
            final String told = MessengerWords.told(state, line);
            out.append(told.isEmpty() ? MessengerWords.nameOf(state, line.from()) + ": " + MessengerWords.gist(line)
                    : told).append('\n');
        }
        return out.toString();
    }

    /** What a file or a picture that was sent is at now, in words; empty while it is there to be taken. */
    private static Text fate(final MessengerStatePayload.Sent sent) {
        return switch (sent.state()) {
            case TAKEN -> MessengerTexts.TAKEN.text();
            case REFUSED -> MessengerTexts.REFUSED.text();
            case CANCELLED -> MessengerTexts.CANCELLED.text();
            case LOST -> MessengerTexts.LOST.text();
            default -> Text.EMPTY;
        };
    }

    private void act(final MessengerAct act, final String room, final MessengerStatePayload.Line line) {
        this.link.send(act, room, String.valueOf(line.id()));
    }

    /** One way of laying a conversation out: each line's height, and the line drawn there. */
    private abstract class Way {

        final PagePen pen;
        final MessengerStatePayload.Open open;
        final MessengerStatePayload state;
        final String me;
        final int x;
        final int w;

        Way(final PagePen pen, final MessengerStatePayload.Open open, final int x, final int w) {
            this.pen = pen;
            this.open = open;
            this.state = MessengerLines.this.link.state();
            this.me = this.state.me().map(MessengerStatePayload.Me::address).orElse("");
            this.x = x;
            this.w = w - 4;
        }

        /** Draws line {@code i} at {@code y} when {@code shown}; how tall it is either way. */
        abstract int draw(int i, int y, boolean shown);

        final MessengerStatePayload.Line line(final int i) {
            return this.open.lines().get(i);
        }

        final boolean mine(final MessengerStatePayload.Line line) {
            return line.from().equals(this.me);
        }

        final String name(final MessengerStatePayload.Line line) {
            return MessengerWords.nameOf(this.state, line.from());
        }

        final String face(final MessengerStatePayload.Line line) {
            return MessengerWords.pictureOf(this.state, line.from());
        }

        /** Whether line {@code i} goes on from what the same one said just before. */
        final boolean goesOn(final int i) {
            if (i == 0) {
                return false;
            }
            final MessengerStatePayload.Line before = this.line(i - 1);
            return before.from().equals(this.line(i).from()) && spoken(before) && spoken(this.line(i));
        }

        static boolean spoken(final MessengerStatePayload.Line line) {
            return line.kind() == MessengerLine.Kind.SAID || line.kind() == MessengerLine.Kind.SENT;
        }

        /** What a line that nobody said says: who came, who went, who nudged; empty for something said. */
        final String told(final MessengerStatePayload.Line line) {
            return MessengerWords.told(this.state, line);
        }

        /** Such a line in the middle, a nudge on a band of its own; how tall it is. */
        final int tell(final MessengerStatePayload.Line line, final int y, final boolean shown) {
            if (shown) {
                final boolean nudge = line.kind() == MessengerLine.Kind.NUDGE;
                if (nudge) {
                    this.pen.fill(this.x + 6, y, this.w - 12, 11, MessengerLook.colours().nudge());
                }
                this.pen.smallMid(this.told(line), this.x + this.w / 2, y + 2,
                        nudge ? MessengerLook.colours().nudgeInk() : this.pen.dim());
            }
            return 14;
        }

        /** The picture that came with a line, once it has; null while it has not, or when none did. */
        @Nullable
        final MessengerPictures.Drawn picture(final MessengerStatePayload.Line line) {
            final MessengerStatePayload.Sent sent = line.sent().orElse(null);
            if (sent == null || !sent.picture() || sent.state() != Parcel.State.HERE) {
                return null;
            }
            final MessengerPictures.Drawn[] out = new MessengerPictures.Drawn[1];
            MessengerLines.this.link.picture(this.open.room(), String.valueOf(line.id()), drawn -> out[0] = drawn);
            return out[0];
        }

        /** Whether a line is a picture to be shown as one, rather than a file on a card. */
        final boolean shows(final MessengerStatePayload.Line line) {
            return line.sent().map(sent -> sent.picture() && sent.state() == Parcel.State.HERE).orElse(false);
        }

        /** A picture in a box no larger than that, saved by a click; how tall it came out. */
        final int drawPicture(final MessengerStatePayload.Line line, final int px, final int y, final boolean shown,
                              final int ground) {
            final MessengerPictures.Drawn drawn = this.picture(line);
            final int[] size = drawn == null ? new int[] {PICTURE_W, PICTURE_H}
                    : MessengerPaint.fitted(drawn, PICTURE_W, PICTURE_H);
            if (shown) {
                if (drawn == null) {
                    this.pen.fill(px, y, size[0], size[1], ground);
                } else {
                    MessengerPictures.draw(this.pen.graphics(), drawn, px, y, size[0], size[1]);
                }
                this.pen.spot("save." + line.id(), px, y, size[0], size[1],
                        () -> MessengerLines.this.act(MessengerAct.TAKE, this.open.room(), line));
            }
            return size[1];
        }

        /**
         * A file on a card {@code wide} across: its picture and name, how large it is, how far it has come, and what
         * may be done with it. 26 pixels tall.
         */
        final int card(final MessengerStatePayload.Line line, final int cx, final int y, final int wide,
                       final int ground, final int edge, final boolean shown) {
            final MessengerStatePayload.Sent sent = line.sent().orElse(null);
            if (sent == null || !shown) {
                return 26;
            }
            this.pen.fill(cx, y, wide, 25, ground);
            this.pen.outline(cx, y, wide, 25, edge);
            FileIcons.draw(this.pen.graphics(), cx + 4, y + 4, FileIcons.kindOfPath(sent.name(), false),
                    this.pen.skin().iconSet());
            final String size = MessengerWords.size(sent.bytes());
            final int nameWide = wide - 34 - this.pen.smallW(size);
            this.pen.small(this.pen.cut(sent.name(), nameWide), cx + 25, y + 4, this.pen.ink());
            this.pen.smallTo(size, cx + wide - 5, y + 4, this.pen.dim());
            final Text fate = fate(sent);
            if (!fate.isEmpty()) {
                this.pen.small(PagePen.say(fate), cx + 25, y + 14, this.pen.dim());
                return 26;
            }
            if (sent.state() == Parcel.State.COMING) {
                final int bar = wide - 74;
                this.pen.fill(cx + 25, y + 15, bar, 6, edge);
                this.pen.fill(cx + 25, y + 15, bar * sent.come() / 100, 6, MessengerLook.colours().come());
                if (this.mine(line)) {
                    this.word("give_up." + line.id(), PagePen.say(MessengerTexts.CANCEL), cx + wide - 5, y + 14, true,
                            () -> MessengerLines.this.act(MessengerAct.GIVE_UP, this.open.room(), line));
                }
                return 26;
            }
            if (this.mine(line)) {
                final MessengerStatePayload.Person other = MessengerWords.otherOf(this.state, this.open.room());
                if (other != null) {
                    this.pen.small(this.pen.cut(PagePen.say(MessengerTexts.WAITS.with(other.name())), wide - 74),
                            cx + 25, y + 14, this.pen.dim());
                }
                this.word("give_up." + line.id(), PagePen.say(MessengerTexts.CANCEL), cx + wide - 5, y + 14, true,
                        () -> MessengerLines.this.act(MessengerAct.GIVE_UP, this.open.room(), line));
                return 26;
            }
            int right = cx + wide - 5;
            if (MessengerLog.isPrivate(this.open.room())) {
                right = this.word("turn_down." + line.id(), PagePen.say(MessengerTexts.NO), right, y + 14, true,
                        () -> MessengerLines.this.act(MessengerAct.TURN_DOWN, this.open.room(), line)) - 8;
            }
            this.word("take." + line.id(), PagePen.say(MessengerTexts.TAKE), right, y + 14, true,
                    () -> MessengerLines.this.act(MessengerAct.TAKE, this.open.room(), line));
            return 26;
        }

        /** A word that does something, starting or ending at {@code at}; where it ends or starts. */
        final int word(final String id, final String word, final int at, final int y, final boolean ends,
                       final Runnable does) {
            final int wide = this.pen.smallW(word);
            final int from = ends ? at - wide : at;
            this.pen.small(word, from, y, this.pen.accent());
            if (this.pen.over(from, y - 1, wide, 9)) {
                this.pen.fill(from, y + 8, wide, 1, this.pen.accent());
            }
            this.pen.spot(id, from - 1, y - 2, wide + 2, 11, does);
            return ends ? from : from + wide;
        }

        /** Words broken over as many lines as they need, each drawn; how tall they are. */
        final int broken(final String words, final int px, final int y, final int room, final int colour,
                         final boolean shown) {
            int at = y;
            for (final String part : MessengerPaint.wrap(this.pen, words, room)) {
                if (shown) {
                    MessengerPaint.words(this.pen, part, px, at, colour);
                }
                at += MessengerPaint.LINE_H;
            }
            return at - y;
        }

        /** The hour in the middle, before a line said a good while after the last; how tall, 0 for none. */
        final int hour(final int i, final int y, final boolean shown) {
            final long at = this.line(i).at();
            if (i > 0 && at - this.line(i - 1).at() < QUIET || i == 0 && this.open.lines().size() < 2) {
                return 0;
            }
            if (shown) {
                this.pen.smallMid(MessengerWords.when(at, this.state.service().clock()), this.x + this.w / 2, y + 1,
                        this.pen.dim());
            }
            return 12;
        }
    }

    /* Names over their words. */
    private final class Names extends Way {

        Names(final PagePen pen, final MessengerStatePayload.Open open, final int x, final int w) {
            super(pen, open, x, w);
        }

        @Override
        int draw(final int i, final int y, final boolean shown) {
            final MessengerStatePayload.Line line = this.line(i);
            if (!this.told(line).isEmpty()) {
                return this.tell(line, y, shown);
            }
            final MessengerList.Buddy c = MessengerList.buddy(this.pen.skin());
            int at = y;
            if (!this.goesOn(i)) {
                if (i > 0) {
                    at += 2;
                }
                if (shown) {
                    this.pen.small(PagePen.say(MessengerTexts.SAYS.with(this.name(line))), this.x + 5, at,
                            this.mine(line) ? MessengerLook.colours().mine() : MessengerLook.colours().theirs());
                }
                at += MessengerPaint.LINE_H;
            }
            if (this.shows(line)) {
                return at + this.drawPicture(line, this.x + 11, at + 1, shown, c.ground()) + 4 - y;
            }
            if (line.sent().isPresent()) {
                return at + this.card(line, this.x + 5, at, this.w - 10, c.foot(), c.hair(), shown) + 2 - y;
            }
            return at + this.broken(line.text(), this.x + 11, at, this.w - 18,
                    MessengerLook.ink(line.ink(), this.pen.ink()), shown) - y;
        }
    }

    /* Everything in text, the pictures one word away. */
    private final class Words extends Way {

        Words(final PagePen pen, final MessengerStatePayload.Open open, final int x, final int w) {
            super(pen, open, x, w);
        }

        @Override
        int draw(final int i, final int y, final boolean shown) {
            final MessengerStatePayload.Line line = this.line(i);
            final String told = this.told(line);
            if (!told.isEmpty()) {
                return this.starred(told, y, shown) + 2;
            }
            final MessengerStatePayload.Sent sent = line.sent().orElse(null);
            if (sent != null) {
                return this.sent(line, sent, y, shown);
            }
            final String who = "<" + this.name(line) + "> ";
            final int from = this.pen.smallW(who);
            if (shown) {
                this.pen.small(who, this.x + 5, y, this.mine(line) ? this.pen.accent()
                        : MessengerLook.colours().oldTheirs());
            }
            // The first of the words stands beside the name, the rest under it from the edge.
            final List<String> first = MessengerPaint.wrap(this.pen, line.text(), this.w - 12 - from);
            final int ink = MessengerLook.ink(line.ink(), this.pen.skin().listRowText(false));
            if (first.size() <= 1) {
                if (shown) {
                    MessengerPaint.words(this.pen, line.text(), this.x + 5 + from, y, ink);
                }
                return MessengerPaint.LINE_H + 2;
            }
            if (shown) {
                MessengerPaint.words(this.pen, first.getFirst(), this.x + 5 + from, y, ink);
            }
            final String rest = line.text().substring(Math.min(line.text().length(), first.getFirst().length()))
                    .strip();
            return MessengerPaint.LINE_H + 2
                    + this.broken(rest, this.x + 11, y + MessengerPaint.LINE_H, this.w - 18, ink, shown);
        }

        private int starred(final String words, final int y, final boolean shown) {
            if (shown) {
                this.pen.small("***", this.x + 5, y, this.pen.dim());
            }
            return this.broken(words, this.x + 22, y, this.w - 28, this.pen.dim(), shown);
        }

        private int sent(final MessengerStatePayload.Line line, final MessengerStatePayload.Sent sent, final int y,
                         final boolean shown) {
            final int tall = this.starred(PagePen.say(MessengerTexts.SENDS.with(this.name(line), sent.name(),
                    MessengerWords.size(sent.bytes()))), y, shown);
            final Text fate = fate(sent);
            final String how = !fate.isEmpty() ? PagePen.say(fate)
                    : sent.state() == Parcel.State.COMING ? sent.come() + "%" : "";
            if (!how.isEmpty()) {
                if (shown) {
                    this.pen.small(how, this.x + 22, y + tall, this.pen.dim());
                    if (sent.state() == Parcel.State.COMING && this.mine(line)) {
                        this.word("give_up." + line.id(), PagePen.say(MessengerTexts.CANCEL), this.x + 46, y + tall,
                                false, () -> MessengerLines.this.act(MessengerAct.GIVE_UP, this.open.room(), line));
                    }
                }
                return tall + MessengerPaint.LINE_H + 2;
            }
            final boolean seen = MessengerLines.this.looked.contains(line.id());
            if (shown) {
                int at = this.x + 22;
                if (sent.picture()) {
                    at = this.word("look." + line.id(), PagePen.say(MessengerTexts.PICTURE), at, y + tall, false,
                            () -> this.look(line.id())) + 8;
                }
                if (this.mine(line)) {
                    this.word("give_up." + line.id(), PagePen.say(MessengerTexts.CANCEL), at, y + tall, false,
                            () -> MessengerLines.this.act(MessengerAct.GIVE_UP, this.open.room(), line));
                } else {
                    at = this.word("take." + line.id(), PagePen.say(MessengerTexts.TAKE), at, y + tall, false,
                            () -> MessengerLines.this.act(MessengerAct.TAKE, this.open.room(), line)) + 8;
                    if (MessengerLog.isPrivate(this.open.room()) && !sent.picture()) {
                        this.word("turn_down." + line.id(), PagePen.say(MessengerTexts.NO), at, y + tall, false,
                                () -> MessengerLines.this.act(MessengerAct.TURN_DOWN, this.open.room(), line));
                    }
                }
            }
            final int under = tall + MessengerPaint.LINE_H + 2;
            return !seen ? under : under + this.drawPicture(line, this.x + 22, y + under, shown, this.pen.soft()) + 3;
        }

        private void look(final long id) {
            if (!MessengerLines.this.looked.remove(id)) {
                MessengerLines.this.looked.add(id);
            }
        }
    }

    /* A card to each turn, its speaker's face beside it and a band in their colour. */
    private final class Cards extends Way {

        Cards(final PagePen pen, final MessengerStatePayload.Open open, final int x, final int w) {
            super(pen, open, x, w);
        }

        @Override
        int draw(final int i, final int y, final boolean shown) {
            final MessengerStatePayload.Line line = this.line(i);
            if (!this.told(line).isEmpty()) {
                return this.tell(line, y, shown) + 2;
            }
            final boolean goesOn = this.goesOn(i);
            final boolean last = i + 1 >= this.open.lines().size() || !this.goesOn(i + 1);
            final int colour = this.mine(line) ? this.pen.accent() : MessengerLook.colours().roomGreen();
            final int ground = PagePen.mix(this.pen.page(), colour, 0.14);
            final int above = goesOn ? 0 : 13;
            final int inner;
            if (this.shows(line)) {
                inner = this.drawPicture(line, this.x + 34, y + above, false, ground) + 4;
            } else if (line.sent().isPresent()) {
                inner = 28;
            } else {
                inner = this.broken(line.text(), this.x + 34, y + above, this.w - 46, 0, false);
            }
            final int tall = above + inner + (last ? 3 : 0);
            if (shown) {
                this.pen.fill(this.x + 6, y, this.w - 12, tall, ground);
                this.pen.fill(this.x + 6, y, 2, tall, PagePen.mix(this.pen.page(), colour, 0.7));
                if (!goesOn) {
                    MessengerPaint.face(this.pen, MessengerLines.this.link, this.face(line), this.x + 12, y + 4, 16);
                    this.pen.strong(this.name(line), this.x + 34, y + 3, this.pen.ink());
                    this.pen.smallTo(MessengerWords.when(line.at(), this.state.service().clock()),
                            this.x + this.w - 10, y + 3, this.pen.dim());
                }
                if (this.shows(line)) {
                    this.drawPicture(line, this.x + 34, y + above, true, this.pen.soft());
                } else if (line.sent().isPresent()) {
                    this.card(line, this.x + 34, y + above, this.w - 46, this.pen.page(), this.pen.line(), true);
                } else {
                    this.broken(line.text(), this.x + 34, y + above, this.w - 46,
                            MessengerLook.ink(line.ink(), this.pen.ink()), true);
                }
            }
            return tall + (last ? GAP : 0);
        }
    }

    /* Balloons from each speaker's own side: of glass on the first of the Quince systems, flat on the later ones. */
    private final class Balloon extends Way {

        private final boolean flat;

        Balloon(final PagePen pen, final MessengerStatePayload.Open open, final int x, final int w) {
            super(pen, open, x, w);
            this.flat = pen.skin().form() != OsSkin.Form.PULP;
        }

        @Override
        int draw(final int i, final int y, final boolean shown) {
            final MessengerStatePayload.Line line = this.line(i);
            final int above = this.hour(i, y, shown);
            if (!this.told(line).isEmpty()) {
                return above + this.tell(line, y + above, shown);
            }
            final boolean mine = this.mine(line);
            final int most = this.w - 78;
            final int top = y + above;
            if (line.sent().isPresent() && !this.shows(line)) {
                final int wide = Math.min(most, 150);
                return above + this.card(line, mine ? this.x + this.w - 34 - wide : this.x + 34, top, wide,
                        this.pen.soft(), this.pen.line(), shown) + GAP;
            }
            final List<String> words = this.shows(line)
                    ? List.of() : MessengerPaint.wrap(this.pen, line.text(), most - 20);
            int inner = 0;
            for (final String part : words) {
                inner = Math.max(inner, MessengerPaint.wordsW(this.pen, part));
            }
            final int picture = this.shows(line) ? this.drawPicture(line, 0, 0, false, 0) : 0;
            final MessengerPictures.Drawn drawn = this.shows(line) ? this.picture(line) : null;
            final int wide = this.shows(line) ? (drawn == null ? PICTURE_W
                    : MessengerPaint.fitted(drawn, PICTURE_W, PICTURE_H)[0]) + 10 : inner + 20;
            final int tall = this.shows(line) ? picture + 10 : 8 + words.size() * MessengerPaint.LINE_H;
            if (shown) {
                final int bx = mine ? this.x + this.w - 34 - wide : this.x + 34;
                this.balloon(bx, top, wide, tall, mine);
                if (this.shows(line)) {
                    this.drawPicture(line, bx + 5, top + 5, true, this.pen.soft());
                } else {
                    int at = top + 5;
                    for (final String part : words) {
                        MessengerPaint.words(this.pen, part, bx + 10, at, this.ink(mine));
                        at += MessengerPaint.LINE_H;
                    }
                }
                if (i + 1 >= this.open.lines().size() || !this.goesOn(i + 1)) {
                    MessengerPaint.face(this.pen, MessengerLines.this.link, this.face(line),
                            mine ? this.x + this.w - 25 : this.x + 9, top + tall - 16, 16);
                }
            }
            return above + tall + GAP;
        }

        private int ink(final boolean mine) {
            final Balloons c = BALLOONS.get();
            return !this.flat ? c.ink() : mine ? c.flatMineInk() : this.pen.skin().isDark() ? c.darkInk() : c.ink();
        }

        private void balloon(final int bx, final int y, final int wide, final int tall, final boolean mine) {
            final Balloons c = BALLOONS.get();
            final int high = this.flat ? mine ? c.flatMine() : this.pen.skin().isDark() ? c.dark() : c.flatTheirs()
                    : mine ? c.mineTop() : c.theirsTop();
            final int low = this.flat ? high : mine ? c.mineFoot() : c.theirsFoot();
            this.pen.graphics().fillGradient(bx + 1, y, bx + wide - 1, y + tall, high, low);
            this.pen.graphics().fillGradient(bx, y + 1, bx + wide, y + tall - 1, high, low);
            if (!this.flat) {
                this.pen.fill(bx + 3, y + 1, wide - 6, 4, c.shine());
            }
            for (int k = 0; k < 3; k++) {
                this.pen.fill(mine ? bx + wide - 1 : bx - k, y + tall - 4 + k, k + 1, 1, low);
            }
        }
    }

    /* Today's: my words on the right in the system's own colour, the others' on the left under their names. */
    private final class Bubbles extends Way {

        Bubbles(final PagePen pen, final MessengerStatePayload.Open open, final int x, final int w) {
            super(pen, open, x, w);
        }

        @Override
        int draw(final int i, final int y, final boolean shown) {
            final MessengerStatePayload.Line line = this.line(i);
            if (!this.told(line).isEmpty()) {
                return this.tell(line, y, shown);
            }
            final boolean mine = this.mine(line);
            final boolean goesOn = this.goesOn(i);
            final int above = mine || goesOn ? 0 : 9;
            final int left = this.x + 32;
            final int most = this.w - 80;
            final int theirs = PagePen.mix(this.pen.page(), this.pen.accent(), this.pen.skin().isDark() ? 0.18 : 0.09);
            if (shown && above > 0) {
                this.pen.small(this.name(line), left, y, this.pen.dim());
                MessengerPaint.face(this.pen, MessengerLines.this.link, this.face(line), this.x + 10, y + 7, 16);
            }
            if (this.shows(line)) {
                final MessengerPictures.Drawn drawn = this.picture(line);
                final int wide = drawn == null ? PICTURE_W : MessengerPaint.fitted(drawn, PICTURE_W, PICTURE_H)[0];
                final int px = mine ? this.x + this.w - 10 - wide : left;
                return above + this.drawPicture(line, px, y + above, shown, theirs) + GAP;
            }
            if (line.sent().isPresent()) {
                final int wide = Math.min(most + 30, 160);
                return above + this.card(line, mine ? this.x + this.w - 10 - wide : left, y + above, wide, theirs,
                        this.pen.line(), shown) + GAP;
            }
            final List<String> words = MessengerPaint.wrap(this.pen, line.text(), most);
            int wide = 0;
            for (final String part : words) {
                wide = Math.max(wide, MessengerPaint.wordsW(this.pen, part));
            }
            wide += 12;
            final int tall = 5 + words.size() * MessengerPaint.LINE_H;
            if (shown) {
                final int bx = mine ? this.x + this.w - 10 - wide : left;
                this.pen.fill(bx, y + above, wide, tall, mine ? this.pen.accent() : theirs);
                int at = y + above + 4;
                for (final String part : words) {
                    MessengerPaint.words(this.pen, part, bx + 6, at, mine ? this.pen.skin().buttonText(true)
                            : MessengerLook.ink(line.ink(), this.pen.ink()));
                    at += MessengerPaint.LINE_H;
                }
                final String when = MessengerWords.hour(line.at());
                if (mine) {
                    this.pen.smallTo(when, bx - 4, y + above + 4, this.pen.dim());
                } else {
                    this.pen.small(when, bx + wide + 4, y + above + 4, this.pen.dim());
                }
            }
            return above + tall + GAP;
        }
    }

    /**
     * The glass balloons, mine and theirs each from top to foot, their words and the shine on them; then the flat ones,
     * mine with its words, theirs, and theirs on a dark desktop with its words.
     */
    private record Balloons(int mineTop, int mineFoot, int theirsTop, int theirsFoot, int ink, int shine, int flatMine,
                            int flatMineInk, int flatTheirs, int dark, int darkInk) {
    }
}
