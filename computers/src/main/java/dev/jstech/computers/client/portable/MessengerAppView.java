/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.os.MessengerPictures;
import dev.jstech.computers.client.os.MessengerTexts;
import dev.jstech.computers.client.os.MessengerWords;
import dev.jstech.computers.client.portable.IAppKit.Tone;
import dev.jstech.computers.client.portable.MessengerState.Field;
import dev.jstech.computers.client.portable.MessengerState.Page;
import dev.jstech.computers.client.portable.MobileCanvas.Align;
import dev.jstech.computers.messenger.MessengerAddress;
import dev.jstech.computers.messenger.MessengerBook;
import dev.jstech.computers.messenger.MessengerLog;
import dev.jstech.computers.messenger.Mood;
import dev.jstech.computers.messenger.Parcel;
import dev.jstech.computers.messenger.Tie;
import dev.jstech.computers.operation.payload.MessengerAct;
import dev.jstech.computers.operation.payload.MessengerFoundPayload;
import dev.jstech.computers.operation.payload.MessengerStatePayload;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload.Action;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.MobileSystem;
import dev.jstech.computers.portable.PortableMessenger;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The Messenger on a telephone (computers/docs/design/wireless.md): the same account as on a computer, with its
 * conversations first, its people, its rooms and oneself behind the marks at the foot. A conversation shows what was
 * said in it, one's own words on the right, and takes what is typed; somebody who asks to be a friend is answered on a
 * page of their own.
 */
@PaletteHolder
final class MessengerAppView implements IMobileAppView {

    private static final int ASK_EVERY = 30;
    private static final float LINE_H = 9.0F;
    private static final float ROW = 23.5F;
    private static final float FOOT = 24.0F;
    private static final float SMALL = MobileCanvas.SMALL;
    private static final float TINY = 1.0F;
    /* The little line under a balloon's words that says when they were said. */
    private static final float WHEN_H = 6.0F;
    private static final String[] SEND = {"X...", "XXX.", "XXXX", "XXX.", "X..."};
    /* What is typed for a smile, and the smile drawn for it, its marks over it. */
    private static final String TYPED_SMILE = ":)";
    private static final float SMILE_W = 8.0F;
    private static final String[] SMILE = {".XXXXX.", "XXXXXXX", "XX.X.XX", "XXXXXXX", "X.XXX.X", "XX...XX", ".XXXXX."};
    private static final String[] SMILE_MARKS = {".......", ".......", "..X.X..", ".......", ".X...X.", "..XXX..",
        "......."};
    /* The network's own mark: one machine over two others. */
    private static final String[] NETWORK = {"..XXX..", "..XXX..", "...X...", ".XXXXX.", ".X...X.", "XXX.XXX", "XXX.XXX"};
    /* The marks of its four pages. */
    private static final String[][] MARKS = {
        {"XXXXXX.", "X....X.", "X....XX", "XXXXXXX", ".X...X."},
        {"..XX...", "..XX...", ".XXXX..", "XXXXXX.", "XXXXXX."},
        {".X.X...", "XXXXX..", ".X.X...", "XXXXX..", ".X.X..."},
        {"..XXX..", "..XXX..", ".XXXXX.", ".XXXXX.", ".XXXXX."}};
    private static final TextKey[] NAMES = {MessengerAppTexts.TALKS, MessengerAppTexts.PEOPLE, MessengerAppTexts.ROOMS,
        MessengerAppTexts.YOU};
    private static final List<Page> ORDER = List.of(Page.TALKS, Page.PEOPLE, Page.ROOMS, Page.YOU);
    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "mobile/messenger",
            new Colours(0xFF34C759, 0xFFFF3B30, 0xFFFF9500, 0xFFB0B0B6, 0xFF8A8A90, 0xFFF8F8FA, 0xFF1C1C1E, 0xFF2A8A5A,
                    0xFFC0702A, 0xFF5A6AC0, 0xFF8A4A9A, 0xFFFFFFFF, 0xFFF4C430, 0xFF4A3410));

    @Override
    public int askEvery() {
        return ASK_EVERY;
    }

    @Override
    @Nullable
    public PortableActionPayload ask(final UUID device, final MobileAppState state) {
        final MessengerState at = PortableViews.session(device).messenger();
        return action(device, MessengerAct.LOOK, "", at.room().isEmpty() ? List.of() : List.of(at.room()));
    }

    /** What {@code act} about {@code room} is sent as from the telephone {@code device}. */
    static PortableActionPayload action(final UUID device, final MessengerAct act, final String room,
                                        final List<String> words) {
        return new PortableActionPayload(device, Action.MESSENGER, room, PortableMessenger.text(act, words),
                Optional.empty(), 0L);
    }

    @Override
    public void paint(final AppPage page) {
        final MessengerState at = page.session().messenger();
        final MessengerStatePayload view = PortableApps.messenger();
        if (at.entered()) {
            this.entered(page, at, view);
        }
        if (view == null || !view.service().online()) {
            page.kit().bar(page.c(), MobileApp.MESSENGER, page.top(), MobileParts.name(MobileApp.MESSENGER), null,
                    false);
            if (view != null) {
                page.kit().note(page.c(), page.top() + 34, say(MessengerAppTexts.NO_MESSENGER), Tone.DIM);
            }
            return;
        }
        if (view.me().isEmpty()) {
            this.door(page, at, view);
            return;
        }
        if (!at.room().isEmpty()) {
            this.talk(page, at, view);
            return;
        }
        if (!at.asking().isEmpty()) {
            this.ask(page, at, view);
            return;
        }
        final boolean qos = page.frame().model().system().family() == MobileFamily.QOS;
        final int on = ORDER.indexOf(at.page());
        float top;
        float bottom = page.bottom();
        if (qos) {
            top = this.title(page, view, say(NAMES[on]));
            bottom = page.c().height() - FOOT;
        } else {
            top = page.kit().bar(page.c(), MobileApp.MESSENGER, page.top(), MobileParts.name(MobileApp.MESSENGER), null,
                    false);
            final List<String> names = List.of(say(NAMES[0]), say(NAMES[1]), say(NAMES[2]), say(NAMES[3]));
            top = page.kit().tabs(page.c(), top, names, on,
                    List.of(to(at, Page.TALKS), to(at, Page.PEOPLE), to(at, Page.ROOMS), to(at, Page.YOU)));
        }
        switch (at.page()) {
            case TALKS -> this.talks(page, at, view, top, bottom);
            case PEOPLE -> this.people(page, at, view, top, bottom);
            case ROOMS -> this.rooms(page, at, view, top, bottom);
            case YOU -> this.you(page, at, view, top);
        }
        if (qos) {
            this.foot(page, at, view);
        }
        if (page.frame().model().system().family() == MobileFamily.FRAMES_POCKET) {
            page.keys(null, List.of(new IAppKit.Entry(say(NAMES[0]), to(at, Page.TALKS)),
                    new IAppKit.Entry(say(NAMES[1]), to(at, Page.PEOPLE)), new IAppKit.Entry(say(NAMES[2]),
                            to(at, Page.ROOMS)), new IAppKit.Entry(say(NAMES[3]), to(at, Page.YOU))), on);
        }
    }

    /* The page's name large on the qPhone X with oneself beside it, and on the bar on the ones before it. */
    private float title(final AppPage page, final MessengerStatePayload view, final String name) {
        final MobileCanvas c = page.c();
        final MessengerStatePayload.Me me = view.me().orElseThrow();
        if (page.frame().model().system() != MobileSystem.QOS_2017) {
            return page.kit().bar(c, MobileApp.MESSENGER, page.top(), name, null, false) + 3;
        }
        c.text(name, 8, page.top() + 5, page.kit().ink(Tone.TEXT), 2.0F, Align.LEFT, true);
        this.face(page, me.picture(), c.width() - 24, page.top() + 4, 16);
        this.dot(c, c.width() - 8, page.top() + 19, me.mood(), page.kit().ink(Tone.SURFACE));
        c.press(c.width() - 28, page.top(), 28, 24, to(page.session().messenger(), Page.YOU));
        return page.top() + 24;
    }

    /* The four pages in the bar at the foot, the one open in the phone's own colour, and how many ask. */
    private void foot(final AppPage page, final MessengerState at, final MessengerStatePayload view) {
        final MobileCanvas c = page.c();
        final Colours k = COLOURS.get();
        final boolean dark = page.kit().dark(MobileApp.MESSENGER);
        final float y = c.height() - FOOT;
        c.rect(0, y, c.width(), FOOT, dark ? k.footDark() : k.foot());
        c.rect(0, y, c.width(), 0.5F, page.kit().ink(Tone.LINE));
        final float cell = c.width() / (float) NAMES.length;
        for (int n = 0; n < NAMES.length; n++) {
            final int colour = ORDER.get(n) == at.page() ? page.kit().ink(Tone.ACCENT) : k.soft();
            final float cx = (n + 0.5F) * cell;
            c.glyph(MARKS[n], cx - 3.5F, y + 4, colour, 1);
            c.text(c.fit(say(NAMES[n]), cell - 2, TINY), cx, y + 11.5F, colour, TINY, Align.CENTRE, false);
            c.press(n * cell, y, cell, FOOT, to(at, ORDER.get(n)));
        }
        final int asks = asks(view);
        if (asks > 0) {
            c.disc(cell * 1.5F + 8, y + 5, 3.5F, k.busy());
            c.text(String.valueOf(asks), cell * 1.5F + 8, y + 2, k.light(), TINY, Align.CENTRE, false);
        }
    }

    /* Every conversation by its last line; what is looked for in its place while something is typed above. */
    private void talks(final AppPage page, final MessengerState at, final MessengerStatePayload view, final float top,
                       final float bottom) {
        float y = this.search(page, at, top) + 4;
        if (!at.words(Field.FIND).isBlank()) {
            this.found(page, at, y, bottom);
            return;
        }
        if (view.talks().isEmpty()) {
            page.kit().note(page.c(), y + 14, say(MessengerAppTexts.NO_TALKS), Tone.DIM);
            return;
        }
        final int rows = (int) Math.max(1, (bottom - y) / ROW);
        final int from = page.firstRow(view.talks().size(), rows);
        for (int n = from; n < Math.min(view.talks().size(), from + rows); n++) {
            final MessengerStatePayload.Talk talk = view.talks().get(n);
            final MessengerStatePayload.Room room = view.room(talk.room());
            final MessengerStatePayload.Person other = MessengerWords.otherOf(view, talk.room());
            if (room != null || other != null) {
                this.row(page, y, other, room, MessengerWords.last(view, talk), talk.last().map(line ->
                        MessengerWords.when(line.at(), view.service().clock())).orElse(""), talk.unread(),
                        MobileTap.run(() -> this.open(page, talk.room())));
            }
            y += ROW;
        }
    }

    /* Whoever asks first, the friends who are here, those who are not, and whom one asked. */
    private void people(final AppPage page, final MessengerState at, final MessengerStatePayload view, final float top,
                        final float bottom) {
        float y = this.search(page, at, top) + 4;
        if (!at.words(Field.FIND).isBlank()) {
            this.found(page, at, y, bottom);
            return;
        }
        final List<MessengerStatePayload.Person> rows = new ArrayList<>();
        for (final Tie tie : List.of(Tie.ASKS, Tie.FRIENDS, Tie.ASKED)) {
            view.people().stream().filter(p -> p.tie() == tie && p.here()).forEach(rows::add);
            view.people().stream().filter(p -> p.tie() == tie && !p.here()).forEach(rows::add);
        }
        final int most = (int) Math.max(1, (bottom - y) / ROW);
        final int from = page.firstRow(rows.size(), most);
        for (int n = from; n < Math.min(rows.size(), from + most); n++) {
            final MessengerStatePayload.Person person = rows.get(n);
            this.row(page, y, person, null, person.tie() == Tie.ASKS ? say(MessengerTexts.WANTS_FRIEND)
                    : MessengerWords.beside(person, view.service().clock()), "", 0, this.tapOn(page, at, view, person));
            y += ROW;
        }
    }

    private void rooms(final AppPage page, final MessengerState at, final MessengerStatePayload view, final float top,
                       final float bottom) {
        float y = this.search(page, at, top) + 4;
        if (!at.words(Field.FIND).isBlank()) {
            this.found(page, at, y, bottom);
            return;
        }
        final int most = (int) Math.max(1, (bottom - y) / ROW);
        final int from = page.firstRow(view.rooms().size(), most);
        for (int n = from; n < Math.min(view.rooms().size(), from + most); n++) {
            final MessengerStatePayload.Room room = view.rooms().get(n);
            final String line = say(MessengerAppTexts.ROOM_LINE.of(room.people(), room.people(), room.here()));
            this.row(page, y, null, room, line, "", 0, MobileTap.run(() -> this.open(page, room.key())));
            y += ROW;
        }
    }

    /* Oneself: the picture, the mood that a touch turns, the words beside one's name, and the way out. */
    private void you(final AppPage page, final MessengerState at, final MessengerStatePayload view, final float top) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        final MessengerStatePayload.Me me = view.me().orElseThrow();
        final float mid = c.width() / 2.0F;
        this.face(page, me.picture(), mid - 16, top + 6, 32);
        c.text(me.name(), mid, top + 42, kit.ink(Tone.TEXT), MobileCanvas.NORMAL, Align.CENTRE, true);
        c.text(c.fit(MessengerAddress.at(me.address(), view.service().domain()), c.width() - 8, SMALL), mid, top + 53,
                kit.ink(Tone.DIM), SMALL, Align.CENTRE, false);
        float y = top + 66;
        this.dot(c, 14, y + 4, me.mood(), kit.ink(Tone.SURFACE));
        c.text(say(me.mood().label()), 22, y, kit.ink(Tone.TEXT), SMALL);
        c.press(6, y - 4, c.width() - 12, 14, MobileTap.run(() -> this.send(page, MessengerAct.MOOD, "",
                MessengerState.after(me.mood()).id())));
        y += 14;
        final boolean typing = at.typing() == Field.WORDS;
        y = kit.field(c, 7, y, c.width() - 14, typing ? at.words(Field.WORDS) : me.words(),
                say(MessengerAppTexts.WORDS), typing, MobileTap.run(() -> {
                    at.words(Field.WORDS, me.words());
                    at.typeInto(Field.WORDS);
                })) + 6;
        if (!view.service().open()) {
            kit.button(c, 7, y, c.width() - 14, say(MessengerAppTexts.SIGN_OUT), false, MobileTap.run(() -> {
                this.send(page, MessengerAct.SIGN_OUT, "");
                at.page(Page.TALKS);
            }));
        }
    }

    /* Somebody asks to be a friend: who they are, their words and the three answers. */
    private void ask(final AppPage page, final MessengerState at, final MessengerStatePayload view) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        final MessengerStatePayload.Person person = view.person(at.asking());
        if (person == null || person.tie() != Tie.ASKS) {
            at.asking("");
            return;
        }
        final float top = kit.bar(c, MobileApp.MESSENGER, page.top(), say(MessengerAppTexts.ASKS), null, true) + 4;
        final float mid = c.width() / 2.0F;
        this.face(page, person.picture(), mid - 16, top + 4, 32);
        c.text(person.name(), mid, top + 40, kit.ink(Tone.TEXT), MobileCanvas.NORMAL, Align.CENTRE, true);
        c.text(c.fit(person.shown(), c.width() - 8, SMALL), mid, top + 51, kit.ink(Tone.DIM), SMALL, Align.CENTRE,
                false);
        float y = top + 62;
        if (!person.words().isBlank()) {
            for (final String line : c.wrap("\"" + person.words() + "\"", c.width() - 16, SMALL)) {
                c.text(line, mid, y, kit.ink(Tone.TEXT), SMALL, Align.CENTRE, false);
                y += LINE_H;
            }
            y += 3;
        }
        final float each = (c.width() - 24) / 2.0F;
        kit.button(c, 10, y, each, say(MessengerTexts.BE_FRIENDS), true, this.answer(page, at, MessengerAct.ACCEPT));
        y = kit.button(c, 14 + each, y, each, say(MessengerTexts.NOT_NOW), false,
                this.answer(page, at, MessengerAct.NOT_NOW)) + 5;
        c.text(say(MessengerTexts.BLOCK), mid, y, COLOURS.get().busy(), SMALL, Align.CENTRE, false);
        c.press(mid - 20, y - 3, 40, 13, this.answer(page, at, MessengerAct.BLOCK));
        y += 16;
        final List<MessengerStatePayload.Person> asked = view.people().stream()
                .filter(other -> other.tie() == Tie.ASKED).toList();
        if (!asked.isEmpty() && y + 34 < page.bottom()) {
            y = kit.section(c, y, say(MessengerAppTexts.YOU_ASKED));
            for (final MessengerStatePayload.Person one : asked) {
                if (y + ROW > page.bottom()) {
                    break;
                }
                this.row(page, y, one, null, say(MessengerAppTexts.WAITING), "", 0, null);
                y += ROW;
            }
        }
    }

    /* A conversation: who with, the newest line at the foot, and the field under it. */
    private void talk(final AppPage page, final MessengerState at, final MessengerStatePayload view) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        final float w = c.width();
        final MessengerStatePayload.Room room = view.room(at.room());
        final MessengerStatePayload.Person other = MessengerWords.otherOf(view, at.room());
        final String name = room != null ? MessengerWords.roomName(room) : other == null ? "" : other.name();
        final MessengerStatePayload.Open open = view.open(at.room());
        final String under = open != null && !open.writing().isEmpty() ? say(MessengerTexts.WRITING.with(
                MessengerWords.nameOf(view, open.writing().getFirst())))
                : room != null ? say(MessengerAppTexts.ROOM_LINE.of(room.people(), room.people(), room.here()))
                : other == null ? null : other.here() ? say(other.mood().label())
                : MessengerWords.beside(other, view.service().clock());
        final float top = this.head(page, room, other, name, under == null ? "" : under);
        final float fieldY = page.bottom() - 17;
        kit.field(c, 5, fieldY, w - 26, at.words(Field.MESSAGE), say(MessengerAppTexts.SAY),
                at.typing() == Field.MESSAGE, MobileTap.run(() -> at.typeInto(Field.MESSAGE)));
        c.disc(w - 11, fieldY + 6.5F, 6.5F, kit.ink(Tone.ACCENT));
        c.glyph(SEND, w - 12, fieldY + 4, kit.ink(Tone.SURFACE), 1);
        c.press(w - 18, fieldY, 18, 13, MobileTap.run(() -> this.say(page, at)));
        if (open == null) {
            return;
        }
        c.clipped(0, top, w, fieldY - 3 - top, () -> this.lines(page, view, open, room != null, top, fieldY - 5));
    }

    /* Who a conversation is with, over it, and how they are under their name; returns where the lines begin. */
    private float head(final AppPage page, @Nullable final MessengerStatePayload.Room room,
                       @Nullable final MessengerStatePayload.Person other, final String name, final String under) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        final float w = c.width();
        if (!kit.plainBar()) {
            final float foot = kit.bar(c, MobileApp.MESSENGER, page.top(), name, null, true);
            c.text(c.fit(under, w - 10, TINY), w / 2, foot - 1, kit.ink(Tone.DIM), TINY, Align.CENTRE, false);
            return foot + 8;
        }
        final float top = page.top();
        kit.bar(c, MobileApp.MESSENGER, top, "", null, true);
        if (room != null) {
            c.rounded(17, top + 2, 16, 16, 4, tile(room.key()), null);
            c.text("#", 25, top + 6, COLOURS.get().light(), MobileCanvas.NORMAL, Align.CENTRE, false);
        } else if (other != null) {
            this.face(page, other.picture(), 17, top + 2, 16);
            this.dot(c, 33, top + 17, other.mood(), kit.ink(Tone.SURFACE));
        }
        c.text(c.fit(name, w - 44, SMALL), 38, top + 3, kit.ink(Tone.TEXT), SMALL, Align.LEFT, true);
        c.text(c.fit(under, w - 44, TINY), 38, top + 12, kit.ink(Tone.DIM), TINY);
        c.rect(0, top + 21, w, 0.5F, kit.ink(Tone.LINE));
        return top + 23;
    }

    private void lines(final AppPage page, final MessengerStatePayload view, final MessengerStatePayload.Open open,
                       final boolean room, final float top, final float foot) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        final float w = c.width();
        final String me = view.me().orElseThrow().address();
        final int first = page.toLastRow(open.lines().size(), 1);
        float y = foot;
        for (int n = Math.min(open.lines().size() - 1, first); n >= 0 && y > top; n--) {
            final MessengerStatePayload.Line line = open.lines().get(n);
            final String told = MessengerWords.told(view, line);
            if (!told.isEmpty()) {
                y -= LINE_H + 3;
                c.text(c.fit(told, w - 10, SMALL), w / 2, y, kit.ink(Tone.DIM), SMALL, Align.CENTRE, false);
                continue;
            }
            final boolean mine = line.from().equals(me);
            final boolean named = room && !mine;
            final float left = named ? 26 : 6;
            final MessengerStatePayload.Sent sent = line.sent().orElse(null);
            if (sent != null && sent.picture() && sent.state() == Parcel.State.HERE) {
                y -= 50;
                final float at = y;
                final float px = mine ? w - 78 : left;
                c.rect(px, at, 72, 46, kit.ink(Tone.LINE));
                MessengerPictures.with((in, what) -> this.send(page, MessengerAct.PICTURE, in, what), open.room(),
                        String.valueOf(line.id()), drawn -> c.on(px, at, g -> MessengerPictures.draw(g, drawn, 0, 0, 72,
                                46)));
            } else {
                final String said = sent == null ? line.text()
                        : sent.name() + ", " + MessengerLog.sizeText(sent.bytes()) + " - "
                                + say(MessengerAppTexts.ON_A_COMPUTER);
                final List<String> wrapped = c.wrap(said.isEmpty() ? " " : said, w * 0.66F, SMALL);
                // When it was said stands small under the words, inside the balloon.
                final String when = MessengerWords.when(line.at(), view.service().clock());
                float wide = c.width(when, TINY);
                for (final String part : wrapped) {
                    wide = Math.max(wide, wordsW(c, part));
                }
                final float h = 6 + LINE_H * wrapped.size() + WHEN_H;
                y -= h;
                final float bx = mine ? w - wide - 18 : left;
                c.rounded(bx, y, wide + 12, h, 5, mine ? kit.ink(Tone.ACCENT) : kit.ink(Tone.SURFACE), null);
                final int ink = kit.ink(mine ? Tone.SURFACE : Tone.TEXT);
                for (int k = 0; k < wrapped.size(); k++) {
                    words(c, wrapped.get(k), bx + 6, y + 3.5F + k * LINE_H, ink);
                }
                c.text(when, bx + 6 + wide, y + h - WHEN_H - 1.5F, mine ? ink : kit.ink(Tone.DIM), TINY, Align.RIGHT,
                        false);
            }
            if (named && line.from().equals(view.service().network())) {
                // The network itself, telling of a craft done or a store running low.
                c.rounded(6, y, 16, 16, 4, kit.ink(Tone.ACCENT), null);
                c.glyph(NETWORK, 8.75F, y + 2.75F, COLOURS.get().light(), 1.5F);
                y -= LINE_H;
                c.text(line.from(), 26, y, kit.ink(Tone.DIM), SMALL);
            } else if (named) {
                this.face(page, MessengerWords.pictureOf(view, line.from()), 6, y, 16);
                y -= LINE_H;
                c.text(MessengerWords.nameOf(view, line.from()), 26, y, kit.ink(Tone.DIM), SMALL);
            }
            y -= 5;
        }
    }

    /* Before anybody is signed in: the account this telephone remembers, or making one. */
    private void door(final AppPage page, final MessengerState at, final MessengerStatePayload view) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        final float w = c.width();
        final boolean making = at.making();
        final float top = kit.bar(c, MobileApp.MESSENGER, page.top(), making ? say(MessengerAppTexts.MAKE)
                : MobileParts.name(MobileApp.MESSENGER), null, making);
        this.face(page, view.door().picture().isEmpty() || making ? MessengerBook.SKIN + me() : view.door().picture(),
                w / 2 - 12, top + 5, 24);
        float y = top + 34;
        if (making) {
            y = this.field(page, at, y, Field.NAME, MessengerAppTexts.NAME);
        }
        if (!making && at.words(Field.ADDRESS).isEmpty() && at.typing() != Field.ADDRESS) {
            at.words(Field.ADDRESS, view.door().address());
        }
        y = this.field(page, at, y, Field.ADDRESS, MessengerAppTexts.ADDRESS);
        final TextKey password = making ? MessengerAppTexts.NO_PASSWORD : MessengerAppTexts.PASSWORD;
        y = this.field(page, at, y, Field.PASSWORD, password);
        if (!making) {
            y = kit.toggle(c, y, say(MessengerAppTexts.ALONE), at.alone(), MobileTap.run(at::turnAlone)) + 2;
        }
        y = kit.button(c, 7, y, w - 14, say(making ? MessengerAppTexts.MAKE : MessengerAppTexts.SIGN_IN), true,
                MobileTap.run(() -> this.comeIn(page, at))) + 4;
        if (!making) {
            y = kit.button(c, 7, y, w - 14, say(MessengerAppTexts.MAKE), false, MobileTap.run(() -> {
                at.making(true);
                at.words(Field.NAME, me());
                at.words(Field.ADDRESS, MessengerAddress.of(me()));
            })) + 4;
        }
        if (!view.note().isEmpty()) {
            for (final String line : c.wrap(MobileTexts.say(view.note()), w - 14, SMALL)) {
                c.text(line, 7, y, kit.ink(Tone.BAD), SMALL);
                y += LINE_H;
            }
        }
    }

    private float field(final AppPage page, final MessengerState at, final float y, final Field field,
                        final TextKey hint) {
        final String words = field == Field.PASSWORD ? "*".repeat(at.words(field).length()) : at.words(field);
        return page.kit().field(page.c(), 7, y, page.c().width() - 14, words, say(hint), at.typing() == field,
                MobileTap.run(() -> at.typeInto(field))) + 4;
    }

    private float search(final AppPage page, final MessengerState at, final float y) {
        return page.kit().field(page.c(), 7, y, page.c().width() - 14, at.words(Field.FIND),
                say(MessengerAppTexts.FIND), at.typing() == Field.FIND, MobileTap.run(() -> at.typeInto(Field.FIND)));
    }

    /* Who and what goes by what is typed, asked of the service each time it changes. */
    private void found(final AppPage page, final MessengerState at, final float top, final float bottom) {
        final String wanted = at.words(Field.FIND);
        if (!wanted.equals(at.found())) {
            at.found(wanted);
            this.send(page, MessengerAct.FIND, "", wanted);
        }
        final MessengerFoundPayload found = PortableApps.messengerFound();
        if (found == null || !found.asked().equals(wanted)) {
            return;
        }
        float y = top;
        for (final MessengerStatePayload.Person person : found.people()) {
            if (y + ROW > bottom) {
                return;
            }
            this.row(page, y, person, null, person.shown(), "", 0, MobileTap.run(() -> {
                if (person.tie() == Tie.NONE) {
                    this.send(page, MessengerAct.ASK, "", person.address(), "");
                }
                at.words(Field.FIND, "");
                this.open(page, MessengerLog.privateRoom(PortableApps.messenger().me().orElseThrow().address(),
                        person.address()));
            }));
            y += ROW;
        }
        for (final MessengerStatePayload.Room room : found.rooms()) {
            if (y + ROW > bottom) {
                return;
            }
            this.row(page, y, null, room, room.network().isEmpty() ? room.about() : room.network(), "", 0,
                    MobileTap.run(() -> {
                        if (room.role().isEmpty()) {
                            this.send(page, MessengerAct.ENTER, room.key());
                        }
                        at.words(Field.FIND, "");
                        this.open(page, room.key());
                    }));
            y += ROW;
        }
    }

    /* A row: a face or a room's tile, a name with a line under it, when at the right and how much is new. */
    private void row(final AppPage page, final float y, @Nullable final MessengerStatePayload.Person person,
                     @Nullable final MessengerStatePayload.Room room, final String under, final String when,
                     final int unread, @Nullable final MobileTap tap) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        final float w = c.width();
        if (room != null) {
            c.rounded(8, y, 18, 18, 4, tile(room.key()), null);
            c.text("#", 17, y + 5, COLOURS.get().light(), MobileCanvas.NORMAL, Align.CENTRE, false);
        } else if (person != null) {
            this.face(page, person.picture(), 9, y + 1, 16);
            this.dot(c, 25, y + 16, person.mood(), kit.ink(Tone.SURFACE));
        }
        final String name = room != null ? MessengerWords.roomName(room) : person == null ? "" : person.name();
        final float timeW = when.isEmpty() ? 0 : c.width(when, TINY) + 4;
        c.text(c.fit(name, w - 40 - timeW, SMALL), 32, y + 1, kit.ink(Tone.TEXT), SMALL, Align.LEFT, unread > 0);
        c.text(when, w - 7, y + 1.5F, kit.ink(Tone.DIM), TINY, Align.RIGHT, false);
        c.text(c.fit(under, w - (unread > 0 ? 52 : 40), TINY), 32, y + 11, kit.ink(Tone.DIM), TINY);
        if (unread > 0) {
            c.disc(w - 12, y + 13, 5, kit.ink(Tone.ACCENT));
            c.text(String.valueOf(Math.min(99, unread)), w - 12, y + 10, COLOURS.get().light(), TINY, Align.CENTRE,
                    false);
        }
        c.rect(32, y + 21, w - 32, 0.5F, kit.ink(Tone.LINE));
        if (tap != null) {
            c.press(0, y - 1, w, ROW, tap);
        }
    }

    private void face(final AppPage page, final String picture, final float x, final float y, final int side) {
        page.c().on(x, y, g -> MessengerPictures.face(g, (room, what) -> this.send(page, MessengerAct.PICTURE, room,
                what), picture, 0, 0, side));
    }

    private void dot(final MobileCanvas c, final float x, final float y, final Mood mood, final int ground) {
        final Colours k = COLOURS.get();
        c.disc(x, y, 3.5F, ground);
        c.disc(x, y, 2.5F, switch (mood) {
            case FREE -> k.free();
            case BUSY -> k.busy();
            case AWAY -> k.away();
            case OFF -> k.off();
        });
    }

    /* Words with every ":)" in them a smile, as on a computer. */
    private static void words(final MobileCanvas c, final String words, final float x, final float y, final int ink) {
        float at = x;
        int from = 0;
        for (int next = words.indexOf(TYPED_SMILE); next >= 0; next = words.indexOf(TYPED_SMILE, from)) {
            at += c.text(words.substring(from, next), at, y, ink, SMALL);
            c.glyph(SMILE, at, y - 0.5F, COLOURS.get().smile(), 1.0F);
            c.glyph(SMILE_MARKS, at, y - 0.5F, COLOURS.get().smileMarks(), 1.0F);
            at += SMILE_W;
            from = next + TYPED_SMILE.length();
        }
        c.text(words.substring(from), at, y, ink, SMALL);
    }

    private static float wordsW(final MobileCanvas c, final String words) {
        float wide = c.width(words, SMALL);
        for (int at = words.indexOf(TYPED_SMILE); at >= 0; at = words.indexOf(TYPED_SMILE, at + 1)) {
            wide += SMILE_W - c.width(TYPED_SMILE, SMALL);
        }
        return wide;
    }

    private static int tile(final String key) {
        final Colours k = COLOURS.get();
        return switch (Math.floorMod(key.hashCode(), 4)) {
            case 0 -> k.roomGreen();
            case 1 -> k.roomOrange();
            case 2 -> k.roomBlue();
            default -> k.roomViolet();
        };
    }

    /* What it does */

    private MobileTap tapOn(final AppPage page, final MessengerState at, final MessengerStatePayload view,
                            final MessengerStatePayload.Person person) {
        return person.tie() == Tie.ASKS ? MobileTap.run(() -> at.asking(person.address()))
                : MobileTap.run(() -> this.open(page, MessengerLog.privateRoom(view.me().orElseThrow().address(),
                        person.address())));
    }

    private MobileTap answer(final AppPage page, final MessengerState at, final MessengerAct act) {
        final String who = at.asking();
        return MobileTap.run(() -> {
            this.send(page, act, "", who);
            at.asking("");
        });
    }

    private void open(final AppPage page, final String room) {
        page.session().messenger().room(room);
        page.state().askSoon();
    }

    /* Enter in a field does what the field is for. */
    private void entered(final AppPage page, final MessengerState at, @Nullable final MessengerStatePayload view) {
        switch (at.typing()) {
            case MESSAGE -> this.say(page, at);
            case ADDRESS, PASSWORD, NAME -> this.comeIn(page, at);
            case WORDS -> {
                if (view != null && view.me().isPresent()) {
                    this.send(page, MessengerAct.WORDS, "", at.words(Field.WORDS));
                }
                at.typeInto(Field.NONE);
            }
            default -> at.typeInto(Field.NONE);
        }
    }

    private void say(final AppPage page, final MessengerState at) {
        final String said = at.words(Field.MESSAGE).strip();
        if (!at.room().isEmpty() && !said.isEmpty()) {
            this.send(page, MessengerAct.SAY, at.room(), said, "0");
            at.words(Field.MESSAGE, "");
        }
    }

    private void comeIn(final AppPage page, final MessengerState at) {
        final String address = at.words(Field.ADDRESS).strip();
        final String lock = MessengerAddress.lock(address, at.words(Field.PASSWORD));
        if (address.isEmpty()) {
            return;
        }
        if (at.making()) {
            this.send(page, MessengerAct.MAKE, "", address, at.words(Field.NAME), MessengerBook.SKIN + me(), lock,
                    at.mood().id());
            at.making(false);
        } else {
            this.send(page, MessengerAct.SIGN_IN, "", address, lock, "yes", at.alone() ? "yes" : "no", at.mood().id());
        }
        at.words(Field.PASSWORD, "");
        at.typeInto(Field.NONE);
    }

    private void send(final AppPage page, final MessengerAct act, final String room, final String... words) {
        PacketDistributor.sendToServer(action(page.device(), act, room, List.of(words)));
    }

    private static MobileTap to(final MessengerState at, final Page page) {
        return MobileTap.run(() -> at.page(page));
    }

    private static int asks(final MessengerStatePayload view) {
        return (int) view.people().stream().filter(person -> person.tie() == Tie.ASKS).count();
    }

    private static String say(final TextKey key) {
        return MobileTexts.say(key);
    }

    private static String say(final Text text) {
        return MobileTexts.say(text);
    }

    private static String me() {
        return Minecraft.getInstance().getUser().getName();
    }

    /**
     * Available, busy, away and not here; the words of a page not open and the ground of the foot, pale and dark; the
     * four colours of a room's tile; words on colour; and a smile with its marks.
     */
    private record Colours(int free, int busy, int away, int off, int soft, int foot, int footDark, int roomGreen,
                           int roomOrange, int roomBlue, int roomViolet, int light, int smile, int smileMarks) {
    }
}
