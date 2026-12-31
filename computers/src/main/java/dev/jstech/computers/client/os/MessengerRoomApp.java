/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.messenger.MessengerRoom;
import dev.jstech.computers.messenger.Tie;
import dev.jstech.computers.operation.payload.MessengerAct;
import dev.jstech.computers.operation.payload.MessengerStatePayload;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.TextField;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A room's settings, for its owner, and the same window to make one: what it is called and is for, who can find it, and
 * who is in it with what each may do. Nothing changes until it is saved.
 */
final class MessengerRoomApp extends AbstractMessengerWindow {

    private final TextField name;
    private final TextField about;
    /* The room settled, or empty for one about to be made. */
    private final String room;
    /* What each person was given here and is not saved yet: a role's id, or that they are taken out. */
    private final Map<String, String> given = new LinkedHashMap<>();
    private MessengerRoom.Reach reach = MessengerRoom.Reach.PRIVATE;
    private boolean read;
    private boolean sure;
    private int scroll;

    private static final int ROW_H = 17;
    private static final String OUT = "out";

    private MessengerRoomApp(final MessengerLink link, final String room, final List<String> invited) {
        super(link);
        this.room = room;
        this.name = this.field(MessengerRoom.MOST_NAME);
        this.about = this.field(MessengerRoom.MOST_ABOUT);
        invited.forEach(who -> this.given.put(who, MessengerRoom.Role.TALKS.id()));
    }

    /** To make a room, with those in it from the start. */
    static MessengerRoomApp making(final MessengerLink link, final List<String> invited) {
        return new MessengerRoomApp(link, "", invited);
    }

    /** To change {@code room}. */
    static MessengerRoomApp settling(final MessengerLink link, final String room) {
        return new MessengerRoomApp(link, room, List.of());
    }

    @Override
    public String title() {
        return this.room.isEmpty() ? PagePen.say(MessengerTexts.MAKE_ROOM)
                : PagePen.say(MessengerTexts.SETTINGS_OF.with(this.link.nameOf(this.room)));
    }

    @Override
    public int defaultWidth() {
        return 260;
    }

    @Override
    public int defaultHeight() {
        return DesktopWindow.windowHeightFor(222);
    }

    @Override
    protected void paint(final PagePen pen, final int x, final int y, final int w, final int h) {
        final MessengerStatePayload state = this.link.state();
        final MessengerStatePayload.Room kept = state.room(this.room);
        if (!this.room.isEmpty() && kept == null) {
            ActiveDesktop.closeDialog(this); // deleted, or left, meanwhile
            return;
        }
        if (!this.read && kept != null) {
            this.read = true;
            this.name.set(MessengerWords.roomName(kept));
            this.about.set(kept.about());
            this.reach = kept.reach();
        }
        final int half = (w - 36) / 2;
        pen.small(PagePen.say(MessengerTexts.NAME), x + 14, y + 8, pen.dim());
        place(this.name, true, x + 14, y + 17, half);
        pen.small(PagePen.say(MessengerTexts.ABOUT), x + 22 + half, y + 8, pen.dim());
        place(this.about, true, x + 22 + half, y + 17, half);
        pen.strong(PagePen.say(MessengerTexts.WHO_FINDS), x + 14, y + 38, pen.ink());
        final int box = (w - 38) / 3;
        int bx = x + 14;
        for (final MessengerRoom.Reach each : MessengerRoom.Reach.values()) {
            final boolean on = each == this.reach;
            pen.fill(bx, y + 49, box, 36, on ? pen.skin().listSelect() : pen.page());
            pen.outline(bx, y + 49, box, 36, on ? pen.accent() : pen.line());
            final int ink = pen.skin().listRowText(on);
            pen.small(PagePen.say(each.label()), bx + 5, y + 54, ink);
            pen.wrap(PagePen.say(each.told()), bx + 5, y + 64, box - 8, on ? PagePen.mix(ink, pen.skin().listSelect(),
                    0.3) : pen.dim());
            pen.spot("reach." + each.id(), bx, y + 49, box, 36, () -> this.reach = each);
            bx += box + 5;
        }
        pen.strong(PagePen.say(MessengerTexts.PEOPLE), x + 14, y + 91, pen.ink());
        final int foot = y + h - 19;
        this.people(pen, state, x + 14, y + 102, w - 28, foot - y - 107);
        if (!this.room.isEmpty()) {
            pen.button("delete", x + 14, foot, 0, PagePen.say(this.sure ? MessengerTexts.DELETE_SURE
                    : MessengerTexts.DELETE_ROOM), false, this::delete);
        } else {
            pen.button("bring", x + 14, foot, 0, PagePen.say(MessengerTexts.INVITE_SOMEONE), false,
                    () -> this.openMenu(this.friends(), x + 14, foot - 60));
        }
        final String save = PagePen.say(this.room.isEmpty() ? MessengerTexts.MAKE : MessengerTexts.SAVE);
        final int saveW = Math.max(44, pen.smallW(save) + 14);
        final int noW = Math.max(44, pen.smallW(PagePen.say(MessengerTexts.CANCEL)) + 12);
        pen.button("cancel", x + w - 18 - saveW - noW, foot, noW, PagePen.say(MessengerTexts.CANCEL), false,
                () -> ActiveDesktop.closeDialog(this));
        pen.button("save", x + w - 14 - saveW, foot, saveW, save, true, this::save);
    }

    private void people(final PagePen pen, final MessengerStatePayload state, final int x, final int y, final int w,
                        final int h) {
        final List<String> rows = new ArrayList<>();
        final Map<String, MessengerRoom.Role> roles = new LinkedHashMap<>();
        final MessengerStatePayload.Open open = state.open(this.room);
        if (open != null) {
            open.members().forEach(member -> roles.put(member.address(), member.role()));
        } else {
            state.me().ifPresent(me -> roles.put(me.address(), MessengerRoom.Role.OWNER));
            this.given.keySet().forEach(who -> roles.putIfAbsent(who, MessengerRoom.Role.TALKS));
        }
        rows.addAll(roles.keySet());
        final int fits = Math.max(1, h / ROW_H);
        this.scroll = Math.max(0, Math.min(this.scroll, rows.size() - fits));
        int at = y;
        for (int i = this.scroll; i < Math.min(rows.size(), this.scroll + fits); i++) {
            final String who = rows.get(i);
            final String now = this.given.getOrDefault(who, roles.get(who).id());
            final boolean out = OUT.equals(now);
            pen.fill(x, at + ROW_H - 2, w, 1, pen.line());
            MessengerPaint.face(pen, this.link, MessengerWords.pictureOf(state, who), x + 1, at + 1, 12);
            pen.small(pen.cut(MessengerWords.nameOf(state, who), 72), x + 19, at + 4, out ? pen.dim() : pen.ink());
            final MessengerRoom.Role role = MessengerRoom.Role.byId(now);
            final String said = PagePen.say(out ? MessengerTexts.REMOVED : role.label());
            pen.small(said, x + 96, at + 4, pen.dim());
            if (role != MessengerRoom.Role.OWNER) {
                final int menuY = at + 12;
                if (!out) {
                    pen.glyph(MessengerLook.DOWN, x + 100 + pen.smallW(said), at + 6, pen.dim());
                }
                pen.spot("role." + who, x + 94, at, 60, ROW_H - 2, () -> this.openMenu(this.roles(who), x + 96, menuY));
                final String remove = PagePen.say(MessengerTexts.REMOVE);
                if (!out) {
                    pen.smallTo(remove, x + w - 1, at + 4, MessengerLook.colours().bad());
                    pen.spot("remove." + who, x + w - 2 - pen.smallW(remove), at, pen.smallW(remove) + 3, ROW_H - 2,
                            () -> this.takeOut(who));
                }
            }
            at += ROW_H;
        }
        pen.scrolled(x + w + 4, y, fits * ROW_H, this.scroll, rows.size(), fits, to -> this.scroll = to);
    }

    private List<ContextMenu.Item> roles(final String who) {
        final List<ContextMenu.Item> out = new ArrayList<>();
        for (final MessengerRoom.Role role : List.of(MessengerRoom.Role.INVITES, MessengerRoom.Role.TALKS)) {
            out.add(new ContextMenu.Item(PagePen.say(role.label()), true, () -> this.given.put(who, role.id())));
        }
        return out;
    }

    /* The friends not in it yet, each brought in by being picked. */
    private List<ContextMenu.Item> friends() {
        final List<ContextMenu.Item> out = new ArrayList<>();
        for (final MessengerStatePayload.Person person : this.link.state().people()) {
            if (person.tie() == Tie.FRIENDS && !this.given.containsKey(person.address())) {
                out.add(new ContextMenu.Item(person.name(), true, () -> this.given.put(person.address(),
                        MessengerRoom.Role.TALKS.id())));
            }
        }
        return out;
    }

    private void takeOut(final String who) {
        if (this.room.isEmpty()) {
            this.given.remove(who);
        } else {
            this.given.put(who, OUT);
        }
    }

    private void save() {
        final List<String> words = new ArrayList<>(List.of(this.name.edit(), this.about.edit(), this.reach.id()));
        if (this.room.isEmpty()) {
            words.addAll(this.given.keySet());
            this.link.send(MessengerAct.MAKE_ROOM, "", words);
        } else {
            this.given.forEach((who, role) -> {
                words.add(who);
                words.add(role);
            });
            this.link.send(MessengerAct.SETTINGS, this.room, words);
        }
        ActiveDesktop.closeDialog(this);
    }

    /* The first press asks to be sure, on the button itself; the second deletes. */
    private void delete() {
        if (!this.sure) {
            this.sure = true;
            return;
        }
        this.link.send(MessengerAct.DELETE_ROOM, this.room);
        ActiveDesktop.closeDialog(this);
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        this.scroll = Math.max(0, this.scroll - (int) Math.signum(delta));
        return true;
    }

    @Override
    public void shares(final SharedFields fields) {
        super.shares(fields);
        fields.on("read", () -> this.read, told -> this.read = told)
                .one("reach", () -> this.reach, told -> this.reach = told, MessengerRoom.Reach.values())
                .on("sure", () -> this.sure, told -> this.sure = told)
                .number("scroll", () -> this.scroll, told -> this.scroll = Math.max(0, told));
    }

    /** Where the name is typed, for a test to press. */
    int[] namePoint() {
        return this.name.center();
    }
}
