/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.messenger.MessengerAddress;
import dev.jstech.computers.messenger.MessengerBook;
import dev.jstech.computers.messenger.Mood;
import dev.jstech.computers.operation.payload.MessengerAct;
import dev.jstech.computers.operation.payload.MessengerStatePayload;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;

/**
 * Where somebody comes into the Messenger: who they are, their password and how the others are to see them, whether
 * this computer remembers them, and the way to an account of their own.
 */
final class MessengerDoor {

    private final AbstractMessengerWindow window;
    private final MessengerLink link;
    private final TextField address;
    private final TextField password;
    private Mood mood = Mood.FREE;
    private boolean remember = true;
    private boolean alone;
    /* Whether the address this computer remembers was already put in its field. */
    private boolean filled;

    private static final int HEAD_H = 40;
    private static final int LINE = 17;
    /* What the whole of it takes, with the larger face and with the smaller. */
    private static final int TALL = 262;
    private static final int WIDEST = 196;

    MessengerDoor(final AbstractMessengerWindow window) {
        this.window = window;
        this.link = window.link;
        this.address = window.field(MessengerAddress.MOST * 2 + 1);
        this.password = window.field(MessengerAddress.MOST_PASSWORD).setMasked(() -> true);
        this.address.setOnEnter(typed -> this.signIn());
        this.password.setOnEnter(typed -> this.signIn());
    }

    void hide() {
        this.address.setVisible(false);
        this.password.setVisible(false);
    }

    /** Whoever was signed in went out: the door is as it was before anybody came. */
    void reset() {
        this.filled = false;
        this.password.set("");
    }

    void render(final PagePen pen, final MessengerLook.Style style, final int left, final int y, final int whole,
                final int h) {
        final MessengerStatePayload state = this.link.state();
        final boolean blue = style == MessengerLook.Style.BUDDY;
        final MessengerList.Buddy c = MessengerList.buddy(pen.skin());
        final int ink = blue ? c.ink() : pen.ink();
        final int dim = blue ? c.dim() : pen.dim();
        if (blue) {
            pen.graphics().fillGradient(left, y, left + whole, y + h, pen.page(), c.doorFoot());
        } else {
            pen.fill(left, y, whole, h, style == MessengerLook.Style.TREE ? pen.soft() : pen.page());
        }
        // What was refused or told takes the place of the line under the picture of the program.
        if (blue) {
            pen.graphics().fillGradient(left, y, left + whole, y + HEAD_H, c.headTop(), c.headFoot());
            pen.fill(left, y + HEAD_H - 1, whole, 1, c.line());
        }
        final int w = Math.min(WIDEST, whole);
        final int x = left + (whole - w) / 2;
        ProgramIcons.draw(pen.graphics(), x + 14, y + 11, 16, 16, MessengerApp.ID, pen.skin().iconSet());
        pen.title(pen.cut(ProgramClient.nameOf("messenger"), w - 44), x + 38, y + 10, ink);
        pen.small(pen.cut(state.service().network(), w - 44), x + 38, y + 22, dim);
        if (!this.link.heard() || !state.service().online()) {
            this.hide();
            final int at = pen.wrap(PagePen.say(this.link.heard() ? MessengerTexts.NO_SERVICE : MessengerTexts.LOOKING),
                    x + 14, y + 56, w - 28, ink);
            if (this.link.heard()) {
                pen.wrap(PagePen.say(MessengerTexts.NO_SERVICE_ABOUT), x + 14, at + 4, w - 28, dim);
            }
            return;
        }
        if (!this.filled) {
            this.filled = true;
            this.address.set(state.door().address());
        }
        final int side = h >= TALL ? 48 : h >= TALL - 24 ? 32 : 0;
        int at = y + HEAD_H + (h >= TALL ? 12 : 6);
        if (side > 0) {
            final String picture = state.door().picture().isEmpty()
                    ? MessengerBook.SKIN + Minecraft.getInstance().getUser().getName() : state.door().picture();
            final int fx = x + (w - side) / 2;
            pen.fill(fx - 3, at - 3, side + 6, side + 6, pen.page());
            pen.outline(fx - 3, at - 3, side + 6, side + 6, blue ? c.line() : pen.line());
            MessengerPaint.face(pen, this.link, picture, fx, at, side);
            at += side + 8;
        }
        final int fw = w - 40;
        final int fx = x + 20;
        pen.small(PagePen.say(MessengerTexts.ADDRESS), fx, at, ink);
        AbstractMessengerWindow.place(this.address, true, fx, at + 9, fw);
        at += 26;
        pen.small(PagePen.say(MessengerTexts.PASSWORD), fx, at, ink);
        AbstractMessengerWindow.place(this.password, true, fx, at + 9, fw);
        at += 27;
        final String as = PagePen.say(MessengerTexts.COME_IN_AS);
        pen.small(as, fx, at, ink);
        final int mx = fx + pen.smallW(as) + 6;
        final String how = PagePen.say(this.mood.label());
        MessengerPaint.mood(pen, mx, at + 1, this.mood, blue ? c.headTop() : pen.page());
        pen.small(how, mx + 10, at, pen.ink());
        pen.glyph(MessengerLook.DOWN, mx + 13 + pen.smallW(how), at + 3, dim);
        final int menuY = at + 10;
        pen.spot("mood", mx - 2, at - 2, 24 + pen.smallW(how), 12, () -> this.window.openMenu(moods(this::come), mx,
                menuY));
        at += 14;
        this.tick(pen, "remember", MessengerTexts.REMEMBER.text(), this.remember, fx, at, blue, () -> {
            this.remember = !this.remember;
            this.alone &= this.remember;
        });
        this.tick(pen, "alone", MessengerTexts.ALONE.text(), this.alone, fx, at + 12, blue, () -> {
            this.alone = !this.alone;
            this.remember |= this.alone;
        });
        at += 27;
        pen.button("sign_in", x + (w - 60) / 2, at, 60, PagePen.say(MessengerTexts.SIGN_IN), true, this::signIn);
        at += LINE;
        final Text note = this.link.note();
        if (!note.isEmpty()) {
            at = pen.wrap(PagePen.say(note), fx, at, fw, MessengerLook.colours().asks()) + 2;
        }
        this.linkAt(pen, "make", MessengerTexts.MAKE_ACCOUNT.text(), x + w / 2, at, blue ? c.link() : pen.accent(),
                () -> ActiveDesktop.openDialogFor(this.window, MessengerAccountApp.making(this.link)));
        this.linkAt(pen, "forgot", MessengerTexts.FORGOT.text(), x + w / 2, at + 12, blue ? c.link() : pen.accent(),
                () -> this.link.send(MessengerAct.FORGOT, "", this.address.edit()));
        if (at + 34 < y + h) {
            pen.smallMid(PagePen.say(MessengerTexts.ACCOUNTS.of(state.service().accounts())), x + w / 2, y + h - 12,
                    dim);
        }
    }

    /** The four ways somebody shows themselves, as a menu that hands on the one picked. */
    static List<ContextMenu.Item> moods(final Consumer<Mood> picked) {
        final List<ContextMenu.Item> out = new ArrayList<>();
        for (final Mood each : Mood.values()) {
            out.add(new ContextMenu.Item(PagePen.say(each.label()), true, () -> picked.accept(each)));
        }
        return out;
    }

    /** Where the two fields are, for a test to press. */
    int[] addressPoint() {
        return this.address.center();
    }

    int[] passwordPoint() {
        return this.password.center();
    }

    private void come(final Mood as) {
        this.mood = as;
    }

    private void signIn() {
        final String who = this.address.edit().strip();
        if (!who.isEmpty()) {
            this.link.send(MessengerAct.SIGN_IN, "", who, MessengerAddress.lock(who, this.password.edit()),
                    this.remember ? "yes" : "no", this.alone ? "yes" : "no", this.mood.id());
            this.password.set("");
        }
    }

    private void tick(final PagePen pen, final String id, final Text what, final boolean on, final int x, final int y,
                      final boolean blue, final Runnable turn) {
        pen.fill(x, y, 8, 8, pen.page());
        pen.outline(x, y, 8, 8, blue ? MessengerList.buddy(pen.skin()).edge() : pen.line());
        if (on) {
            pen.glyph(MessengerLook.TICK, x + 1, y + 1, blue ? MessengerLook.colours().theirs() : pen.accent());
        }
        final String said = PagePen.say(what);
        pen.small(said, x + 13, y, pen.ink());
        pen.spot(id, x - 1, y - 2, 16 + pen.smallW(said), 12, turn);
    }

    private void linkAt(final PagePen pen, final String id, final Text what, final int middle, final int y,
                        final int colour, final Runnable does) {
        final String said = PagePen.say(what);
        final int wide = pen.smallW(said);
        pen.small(said, middle - wide / 2, y, colour);
        pen.fill(middle - wide / 2, y + 8, wide, 1, colour);
        pen.spot(id, middle - wide / 2 - 1, y - 2, wide + 2, 12, does);
    }
}
