/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.messenger.MessengerAccount;
import dev.jstech.computers.messenger.Tie;
import dev.jstech.computers.operation.payload.MessengerAct;
import dev.jstech.computers.operation.payload.MessengerFoundPayload;
import dev.jstech.computers.operation.payload.MessengerStatePayload;
import dev.jstech.core.client.gui.component.TextField;
import java.util.ArrayList;
import java.util.List;

/** Finds somebody: to ask them to be friends, with a few words, or to bring them into a room. */
final class MessengerPickApp extends AbstractMessengerWindow {

    private final TextField whom;
    private final TextField words;
    /* The room somebody is brought into, or empty when somebody is asked to be a friend. */
    private final String room;
    private String asked = "";
    private String chosen = "";
    private long typedAt;

    private static final int ROW_H = 17;
    private static final long SETTLED_MS = 250L;

    private MessengerPickApp(final MessengerLink link, final String room) {
        super(link);
        this.room = room;
        this.whom = this.field(MessengerAccount.MOST_WORDS).setOnEnter(typed -> this.go());
        this.words = this.field(MessengerAccount.MOST_WORDS).setOnEnter(typed -> this.go());
    }

    /** To ask somebody to be a friend. */
    static MessengerPickApp adding(final MessengerLink link) {
        return new MessengerPickApp(link, "");
    }

    /** To bring somebody into {@code room}. */
    static MessengerPickApp inviting(final MessengerLink link, final String room) {
        return new MessengerPickApp(link, room);
    }

    @Override
    public String title() {
        return PagePen.say(this.room.isEmpty() ? MessengerTexts.ADD_FRIEND : MessengerTexts.INVITE_SOMEONE);
    }

    @Override
    public int defaultWidth() {
        return 230;
    }

    @Override
    public int defaultHeight() {
        return DesktopWindow.windowHeightFor(204);
    }

    @Override
    protected void paint(final PagePen pen, final int x, final int y, final int w, final int h) {
        this.lookFor();
        final boolean adding = this.room.isEmpty();
        pen.small(PagePen.say(MessengerTexts.WHOM), x + 12, y + 8, pen.dim());
        place(this.whom, true, x + 12, y + 17, w - 24);
        final int foot = y + h - (adding ? 48 : 22);
        final int top = y + 35;
        pen.skin().field(pen.graphics(), x + 12, top, w - 24, foot - top - 5, false);
        final List<MessengerStatePayload.Person> people = this.people();
        int at = top + 3;
        for (final MessengerStatePayload.Person person : people) {
            if (at + ROW_H > foot - 6) {
                break;
            }
            final boolean on = person.address().equals(this.chosen);
            if (on || pen.over(x + 14, at, w - 28, ROW_H)) {
                pen.fill(x + 14, at, w - 28, ROW_H - 1, on ? pen.skin().listSelect() : pen.skin().listHover());
            }
            MessengerPaint.face(pen, this.link, person.picture(), x + 17, at + 2, 12);
            final int ink = pen.skin().listRowText(on);
            final String name = pen.cut(person.name(), 80);
            pen.small(name, x + 34, at + 4, ink);
            pen.smallTo(pen.cut(person.shown(), w - 60 - pen.smallW(name)), x + w - 17, at + 4,
                    on ? ink : pen.dim());
            pen.spot("person." + person.address(), x + 14, at, w - 28, ROW_H, () -> this.choose(person.address()));
            at += ROW_H;
        }
        if (people.isEmpty()) {
            pen.wrap(PagePen.say(adding ? MessengerTexts.FAR_ABOUT : MessengerTexts.NOBODY_FOUND), x + 18, top + 5,
                    w - 36, pen.dim());
        }
        if (adding) {
            pen.small(PagePen.say(MessengerTexts.WITH_WORDS), x + 12, foot, pen.dim());
            place(this.words, true, x + 12, foot + 9, w - 24);
        } else {
            this.words.setVisible(false);
        }
        final int by = y + h - 18;
        final String go = PagePen.say(adding ? MessengerTexts.ASK : MessengerTexts.BRING);
        final int goW = pen.smallW(go) + 18;
        final int noW = pen.smallW(PagePen.say(MessengerTexts.CANCEL)) + 14;
        pen.small(pen.cut(PagePen.say(this.link.note()), w - goW - noW - 34), x + 12, by + 3,
                MessengerLook.colours().asks());
        pen.button("cancel", x + w - 12 - noW, by, noW, PagePen.say(MessengerTexts.CANCEL), false,
                () -> ActiveDesktop.closeDialog(this));
        pen.button("go", x + w - 16 - noW - goW, by, goW, go, true, this::go);
    }

    /* Who goes by what is typed; with nothing typed, the friends one may bring along. */
    private List<MessengerStatePayload.Person> people() {
        final List<MessengerStatePayload.Person> out = new ArrayList<>();
        final MessengerFoundPayload found = this.link.found();
        if (!this.whom.edit().isBlank()) {
            if (found.asked().equals(this.whom.edit())) {
                out.addAll(found.people());
            }
        } else if (!this.room.isEmpty()) {
            this.link.state().people().stream().filter(person -> person.tie() == Tie.FRIENDS).forEach(out::add);
        }
        final MessengerStatePayload.Open open = this.link.state().open(this.room);
        if (open != null) {
            out.removeIf(person -> open.members().stream().anyMatch(member ->
                    member.address().equals(person.address())));
        } else if (this.room.isEmpty()) {
            out.removeIf(person -> person.tie() == Tie.FRIENDS);
        }
        return out;
    }

    private void lookFor() {
        final String wanted = this.whom.edit();
        if (!wanted.equals(this.asked)) {
            this.asked = wanted;
            this.chosen = "";
            this.typedAt = System.currentTimeMillis();
        } else if (this.typedAt > 0L && System.currentTimeMillis() - this.typedAt >= SETTLED_MS) {
            this.typedAt = 0L;
            if (!wanted.isBlank()) {
                this.link.send(MessengerAct.FIND, "", wanted);
            }
        }
    }

    private void choose(final String address) {
        this.chosen = address;
    }

    /* The one picked, or, with nobody picked, whoever was typed: the service says when there is nobody of that name. */
    private void go() {
        final List<MessengerStatePayload.Person> people = this.people();
        final String who = !this.chosen.isEmpty() ? this.chosen : people.size() == 1 ? people.getFirst().address()
                : this.whom.edit().strip();
        if (who.isEmpty()) {
            return;
        }
        if (this.room.isEmpty()) {
            this.link.send(MessengerAct.ASK, "", who, this.words.edit());
        } else {
            this.link.send(MessengerAct.INVITE, this.room, who);
        }
        this.whom.set("");
        this.words.set("");
        this.chosen = "";
    }

    @Override
    public void shares(final SharedFields fields) {
        super.shares(fields);
        fields.text("chosen", () -> this.chosen, told -> this.chosen = told);
    }

    /** Where the name is typed, for a test to press. */
    int[] whomPoint() {
        return this.whom.center();
    }
}
