/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.messenger.Tie;
import dev.jstech.computers.operation.payload.MessengerAct;
import dev.jstech.computers.operation.payload.MessengerStatePayload;
import dev.jstech.computers.operation.payload.NetworkNodeInfo;

/** Somebody asks to be friends: who they are, where from, their words, whom both know, and the three answers. */
final class MessengerAskApp extends AbstractMessengerWindow {

    private final String address;

    MessengerAskApp(final MessengerLink link, final String address) {
        super(link);
        this.address = address;
    }

    @Override
    public String title() {
        return PagePen.say(MessengerTexts.ASKS_TITLE);
    }

    @Override
    public int defaultWidth() {
        return 220;
    }

    @Override
    public int defaultHeight() {
        return DesktopWindow.windowHeightFor(154);
    }

    @Override
    protected void paint(final PagePen pen, final int x, final int y, final int w, final int h) {
        final MessengerStatePayload.Person person = this.link.state().person(this.address);
        if (person == null || person.tie() != Tie.ASKS) {
            ActiveDesktop.closeDialog(this); // answered, here or on another machine
            return;
        }
        MessengerPaint.face(pen, this.link, person.picture(), x + 14, y + 12, 32);
        pen.title(pen.cut(person.name(), w - 66), x + 58, y + 13, pen.ink());
        pen.small(pen.cut(person.shown(), w - 66), x + 58, y + 25, pen.dim());
        final boolean far = !person.network().isEmpty();
        if (far) {
            MachinePictures.large(pen.graphics(), x + 57, y + 34, NetworkNodeInfo.KIND_WAN_GATEWAY, "", pen.skin(),
                    0.67F);
        }
        pen.small(pen.cut(PagePen.say(far ? MessengerTexts.FROM_NETWORK.with(person.network())
                : MessengerTexts.FROM_HERE.text()), w - 80), x + (far ? 72 : 58), y + 36, pen.dim());
        int at = y + 54;
        if (!person.words().isBlank()) {
            final int lines = MessengerPaint.wrap(pen, PagePen.say(MessengerTexts.QUOTED.with(person.words())), w - 40)
                    .size();
            pen.fill(x + 14, at, w - 28, 7 + lines * PagePen.LINE_H, PagePen.mix(pen.page(), pen.accent(), 0.07));
            pen.wrap(PagePen.say(MessengerTexts.QUOTED.with(person.words())), x + 20, at + 4, w - 40, pen.ink());
            at += 13 + lines * PagePen.LINE_H;
        }
        if (!person.common().isEmpty()) {
            final String both = PagePen.say(MessengerTexts.BOTH_KNOW.with(person.common()));
            at = pen.wrap(both, x + 14, at, w - 28, pen.dim()) + 5;
        }
        int bx = x + 14;
        bx += pen.button("accept", bx, at, 0, PagePen.say(MessengerTexts.BE_FRIENDS), true,
                () -> this.answer(MessengerAct.ACCEPT)) + 5;
        bx += pen.button("not_now", bx, at, 0, PagePen.say(MessengerTexts.NOT_NOW), false,
                () -> this.answer(MessengerAct.NOT_NOW)) + 5;
        pen.button("block", bx, at, 0, PagePen.say(MessengerTexts.BLOCK), false, () -> this.answer(MessengerAct.BLOCK));
        at += 20;
        pen.fill(x, at, w, 1, pen.line());
        pen.wrap(PagePen.say(MessengerTexts.QUIET.with(person.name())), x + 14, at + 6, w - 28, pen.dim());
    }

    private void answer(final MessengerAct act) {
        this.link.send(act, "", this.address);
        ActiveDesktop.closeDialog(this);
    }
}
