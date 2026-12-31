/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.messenger.MessengerAccount;
import dev.jstech.computers.messenger.MessengerAddress;
import dev.jstech.computers.messenger.MessengerBook;
import dev.jstech.computers.messenger.Mood;
import dev.jstech.computers.operation.payload.MessengerAct;
import dev.jstech.computers.operation.payload.MessengerDeskPayload;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * The Messenger Service's own window, at the server that runs it (computers/docs/design/programs.md): who has an
 * account and how they are, with a new password for whoever lost theirs; the rooms; what is kept, by its size and
 * never by its words; and the two rules it is run by.
 */
public final class MessengerServiceApp extends AbstractMessengerWindow {

    private final SearchBox search = new SearchBox("find", MessengerServiceTexts.FIND);
    /* The one field its foot has, and a second beside it to make an account: a password, or an address and a name. */
    private final TextField first;
    private final TextField second;
    private Tab tab = Tab.ACCOUNTS;
    private String selected = "";
    private Asking asking = Asking.NOTHING;
    private boolean sure;
    private int scroll;
    private int shown;
    private int fits = 1;

    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "messenger_service");
    private static final int ACCOUNT_ROW = 20;
    private static final int ROW = 14;
    private static final int FOOT = 26;

    /** Its pages. */
    private enum Tab {

        ACCOUNTS("accounts", MessengerServiceTexts.ACCOUNTS),
        ROOMS("rooms", MessengerServiceTexts.ROOMS),
        KEEPS("keeps", MessengerServiceTexts.KEEPS),
        RULES("rules", MessengerServiceTexts.RULES);

        private final String id;
        private final TextKey title;

        Tab(final String id, final TextKey title) {
            this.id = id;
            this.title = title;
        }
    }

    /** What the foot is asking for now. */
    private enum Asking {
        NOTHING, PASSWORD, ACCOUNT
    }

    public MessengerServiceApp(final IHostAddress host, final IHostAddress monitor) {
        super(MessengerLink.of(host, monitor));
        this.first = this.field(MessengerAccount.MOST_WORDS).setOnEnter(typed -> this.done());
        this.second = this.field(MessengerBook.MOST_NAME).setOnEnter(typed -> this.done());
    }

    @Override
    public ResourceLocation iconId() {
        return ID;
    }

    @Override
    public String title() {
        final String name = ProgramClient.nameOf("messenger_service");
        final MessengerDeskPayload desk = this.link.desk();
        return desk.there() ? PagePen.say(MessengerServiceTexts.TITLE.with(name, desk.host())) : name;
    }

    @Override
    public int defaultWidth() {
        return 460;
    }

    @Override
    public int defaultHeight() {
        return 282;
    }

    @Override
    public int minWidth() {
        return 320;
    }

    @Override
    public int minHeight() {
        return 170;
    }

    @Override
    protected void paint(final PagePen pen, final int x, final int y, final int w, final int h) {
        if (!OffscreenDesktop.drawingFace()) {
            this.link.beatDesk();
        }
        final MessengerDeskPayload desk = this.link.desk();
        if (!desk.there()) {
            this.first.setVisible(false);
            this.second.setVisible(false);
            final TextKey why = this.link.deskHeard() ? MessengerServiceTexts.NOT_HERE : MessengerServiceTexts.LOOKING;
            pen.wrap(PagePen.say(why), x + 12, y + 12, w - 24, pen.dim());
            return;
        }
        int at = x + 10;
        for (final Tab each : Tab.values()) {
            final String said = PagePen.say(each.title);
            final int wide = pen.font().width(said);
            Draw.text(pen.graphics(), pen.font(), said, at, y + 5, each == this.tab ? pen.ink() : pen.dim());
            if (each == this.tab) {
                pen.fill(at, y + 15, wide, 2, pen.accent());
            }
            pen.spot("tab." + each.id, at - 4, y + 2, wide + 8, 15, () -> this.go(each));
            at += wide + 16;
        }
        pen.fill(x, y + 17, w, 1, pen.line());
        final int top = y + 25;
        this.figures(pen, desk, x + 10, top, w - 20);
        switch (this.tab) {
            case ACCOUNTS -> this.accounts(pen, desk, x, top + 34, w, y + h);
            case ROOMS -> this.rooms(pen, desk, x, top + 34, w, y + h);
            case KEEPS -> this.keeps(pen, desk, x, top + 34, w, y + h);
            case RULES -> this.rules(pen, desk, x + 10, top + 38, w - 20);
        }
    }

    private void figures(final PagePen pen, final MessengerDeskPayload desk, final int x, final int y, final int w) {
        final String[] values = {String.valueOf(desk.accounts().size()), String.valueOf(desk.here()),
            String.valueOf(desk.rooms().size()), MessengerWords.size(desk.bytes())};
        final TextKey[] names = {MessengerServiceTexts.FIGURE_ACCOUNTS, MessengerServiceTexts.FIGURE_HERE,
            MessengerServiceTexts.FIGURE_ROOMS, MessengerServiceTexts.FIGURE_DISK};
        final int wide = (w - 18) / values.length;
        for (int i = 0; i < values.length; i++) {
            final int bx = x + i * (wide + 6);
            pen.fill(bx, y, wide, 27, pen.soft());
            pen.headline(values[i], bx + 7, y + 7, pen.ink());
            pen.smallTo(pen.cut(PagePen.say(names[i]), wide - 16 - pen.headlineW(values[i])), bx + wide - 5, y + 13,
                    pen.dim());
        }
    }

    private void accounts(final PagePen pen, final MessengerDeskPayload desk, final int x, final int y, final int w,
                          final int bottom) {
        this.search.render(pen, x + 10, y, 120);
        final String make = PagePen.say(MessengerTexts.MAKE_ACCOUNT);
        final int makeW = pen.smallW(make) + 14;
        pen.button("make", x + w - 10 - makeW, y, makeW, make, true, () -> this.ask(Asking.ACCOUNT));
        final int[] cols = {x + 10, x + w * 30 / 100, x + w * 45 / 100, x + w * 58 / 100, x + w * 77 / 100};
        final int head = y + 19;
        this.heads(pen, x, head, w, cols, MessengerServiceTexts.PERSON, MessengerServiceTexts.STATE,
                MessengerServiceTexts.FRIENDS, MessengerServiceTexts.LAST_HERE);
        final List<MessengerDeskPayload.Account> rows = desk.accounts().stream().filter(account ->
                this.search.finds(account.name(), account.address())).toList();
        final int foot = bottom - FOOT;
        this.fits(rows.size(), (foot - head - 14) / ACCOUNT_ROW);
        int at = head + 14;
        for (int i = this.scroll; i < Math.min(rows.size(), this.scroll + this.fits); i++) {
            final MessengerDeskPayload.Account account = rows.get(i);
            final boolean on = account.address().equals(this.selected);
            if (on || pen.over(x, at - 2, w, ACCOUNT_ROW)) {
                pen.fill(x + 2, at - 2, w - 4, ACCOUNT_ROW - 1, on ? pen.skin().listSelect() : pen.skin().listHover());
            }
            final int ground = on ? pen.skin().listSelect() : pen.page();
            final int ink = pen.skin().listRowText(on);
            final int dim = on ? PagePen.mix(ink, ground, 0.35) : pen.dim();
            MessengerPaint.face(pen, this.link, account.picture(), cols[0], at, 16);
            pen.small(pen.cut(account.name(), cols[1] - cols[0] - 26), cols[0] + 22, at, ink);
            pen.small(pen.cut(MessengerAddress.at(account.address(), desk.domain()), cols[1] - cols[0] - 26),
                    cols[0] + 22, at + 8, dim);
            MessengerPaint.mood(pen, cols[1], at + 5, account.mood(), ground);
            pen.small(PagePen.say(account.mood().label()), cols[1] + 11, at + 4, ink);
            pen.small(String.valueOf(account.friends()), cols[2], at + 4, dim);
            pen.small(pen.cut(PagePen.say(account.mood() != Mood.OFF ? MessengerTexts.NOW_AT.with(account.place())
                    : MessengerWords.lastHere(account.lastAt(), desk.clock())), cols[4] - cols[3] - 4), cols[3], at + 4,
                    dim);
            if (account.asks()) {
                pen.small(PagePen.say(MessengerServiceTexts.ASKED), cols[4], at + 4, MessengerLook.colours().asks());
            }
            pen.fill(x + 10, at + ACCOUNT_ROW - 3, w - 20, 1, PagePen.mix(pen.page(), pen.line(), 0.5));
            pen.spot("account." + account.address(), x, at - 2, w, ACCOUNT_ROW, () -> this.select(account.address()));
            at += ACCOUNT_ROW;
        }
        if (rows.isEmpty()) {
            pen.small(PagePen.say(MessengerServiceTexts.NOBODY), x + 10, at + 2, pen.dim());
        }
        pen.scrolled(x + w - 4, head + 12, this.fits * ACCOUNT_ROW, this.scroll, rows.size(), this.fits,
                to -> this.scroll = to);
        this.accountFoot(pen, desk, x, foot, w);
    }

    /* What can be done with the account picked, or the fields of what is being asked. */
    private void accountFoot(final PagePen pen, final MessengerDeskPayload desk, final int x, final int y,
                             final int w) {
        pen.fill(x, y, w, 1, pen.line());
        MessengerDeskPayload.Account picked = null;
        for (final MessengerDeskPayload.Account account : desk.accounts()) {
            picked = account.address().equals(this.selected) ? account : picked;
        }
        if (picked == null && this.asking == Asking.PASSWORD) {
            this.asking = Asking.NOTHING;
        }
        this.first.setVisible(this.asking != Asking.NOTHING);
        this.second.setVisible(this.asking == Asking.ACCOUNT);
        if (this.asking != Asking.NOTHING) {
            this.askingFoot(pen, picked, x, y, w);
            return;
        }
        final Text note = desk.note();
        int right = x + w - 10;
        if (picked != null) {
            final TextKey delete = this.sure ? MessengerServiceTexts.SURE : MessengerServiceTexts.DELETE;
            right = this.footButton(pen, "delete", delete, right, y, this::deletePicked);
            right = this.footButton(pen, "send_out", MessengerServiceTexts.SEND_OUT, right, y, () ->
                    this.link.send(MessengerAct.DESK_SEND_OUT, "", this.selected));
            right = this.footButton(pen, "password", MessengerServiceTexts.NEW_PASSWORD, right, y, () ->
                    this.ask(Asking.PASSWORD));
        }
        if (!note.isEmpty() || picked == null) {
            pen.small(pen.cut(PagePen.say(note), right - x - 16), x + 10, y + 9, pen.dim());
        } else {
            pen.strong(pen.cut(picked.name(), right - x - 20), x + 10, y + 9, pen.ink());
        }
    }

    private void askingFoot(final PagePen pen, @Nullable final MessengerDeskPayload.Account picked, final int x,
                            final int y, final int w) {
        int right = this.footButton(pen, "cancel", MessengerTexts.CANCEL, x + w - 10, y, () ->
                this.asking = Asking.NOTHING);
        final boolean password = this.asking == Asking.PASSWORD;
        final String go = PagePen.say(password ? MessengerServiceTexts.SET : MessengerServiceTexts.MAKE);
        final int goW = pen.smallW(go) + 14;
        right -= goW;
        pen.button("go", right, y + 6, goW, go, true, this::done);
        if (password && picked != null) {
            final String said = pen.cut(PagePen.say(MessengerServiceTexts.PASSWORD_FOR.with(picked.name())), 170);
            pen.small(said, x + 10, y + 9, pen.ink());
            final int from = x + 16 + pen.smallW(said);
            place(this.first, true, from, y + 6, Math.min(130, right - from - 6));
            return;
        }
        final String address = PagePen.say(MessengerServiceTexts.NEW_ADDRESS);
        final String name = PagePen.say(MessengerServiceTexts.NEW_NAME);
        pen.small(address, x + 10, y + 9, pen.ink());
        final int one = x + 15 + pen.smallW(address);
        final int each = Math.max(40, (right - one - pen.smallW(name) - 22) / 2);
        place(this.first, true, one, y + 6, each);
        pen.small(name, one + each + 8, y + 9, pen.ink());
        place(this.second, true, one + each + 13 + pen.smallW(name), y + 6, each);
    }

    private int footButton(final PagePen pen, final String id, final TextKey label, final int right, final int y,
                           final Runnable does) {
        final String said = PagePen.say(label);
        final int wide = pen.smallW(said) + 14;
        pen.button(id, right - wide, y + 6, wide, said, false, does);
        return right - wide - 5;
    }

    private void rooms(final PagePen pen, final MessengerDeskPayload desk, final int x, final int y, final int w,
                       final int bottom) {
        this.noFields();
        final int[] cols = {x + 10, x + w * 36 / 100, x + w * 52 / 100, x + w * 64 / 100, x + w * 82 / 100};
        this.heads(pen, x, y, w, cols, MessengerServiceTexts.ROOM, MessengerServiceTexts.OPEN_TO,
                MessengerServiceTexts.PEOPLE, MessengerServiceTexts.OWNER, MessengerServiceTexts.SIZE);
        final int foot = bottom - FOOT;
        this.fits(desk.rooms().size(), (foot - y - 14) / ROW);
        int at = y + 14;
        for (int i = this.scroll; i < Math.min(desk.rooms().size(), this.scroll + this.fits); i++) {
            final MessengerDeskPayload.Room room = desk.rooms().get(i);
            final boolean on = this.rowGround(pen, "room." + room.key(), room.key(), x, at, w);
            final int ink = pen.skin().listRowText(on);
            MessengerPaint.tile(pen, room.key(), cols[0], at, 9);
            pen.small(pen.cut(room.name(), cols[1] - cols[0] - 18), cols[0] + 14, at + 1, ink);
            pen.small(PagePen.say(room.reach().label()), cols[1], at + 1, ink);
            pen.small(String.valueOf(room.people()), cols[2], at + 1, ink);
            pen.small(pen.cut(room.owner(), cols[4] - cols[3] - 4), cols[3], at + 1, ink);
            pen.small(MessengerWords.size(room.bytes()), cols[4], at + 1, ink);
            at += ROW;
        }
        pen.scrolled(x + w - 4, y + 12, this.fits * ROW, this.scroll, desk.rooms().size(), this.fits,
                to -> this.scroll = to);
        pen.fill(x, foot, w, 1, pen.line());
        if (desk.rooms().stream().anyMatch(room -> room.key().equals(this.selected))) {
            this.footButton(pen, "delete", this.sure ? MessengerServiceTexts.SURE : MessengerServiceTexts.DELETE,
                    x + w - 10, foot, this::deletePicked);
        }
    }

    private void keeps(final PagePen pen, final MessengerDeskPayload desk, final int x, final int y, final int w,
                       final int bottom) {
        this.noFields();
        final int[] cols = {x + 10, x + w * 52 / 100, x + w * 64 / 100, x + w * 79 / 100};
        this.heads(pen, x, y, w, cols, MessengerServiceTexts.CONVERSATION, MessengerServiceTexts.LINES,
                MessengerServiceTexts.SIZE, MessengerServiceTexts.LAST_SAID);
        final int foot = bottom - FOOT;
        this.fits(desk.kept().size(), (foot - y - 14) / ROW);
        int at = y + 14;
        for (int i = this.scroll; i < Math.min(desk.kept().size(), this.scroll + this.fits); i++) {
            final MessengerDeskPayload.Kept kept = desk.kept().get(i);
            final boolean on = this.rowGround(pen, "kept." + kept.room(), kept.room(), x, at, w);
            final int ink = pen.skin().listRowText(on);
            if (kept.alone()) {
                pen.glyph(MessengerLook.LOCK, cols[0], at + 1, on ? ink : pen.dim());
            } else {
                MessengerPaint.tile(pen, kept.room(), cols[0] - 1, at, 9);
            }
            pen.small(pen.cut(kept.names(), cols[1] - cols[0] - 18), cols[0] + 14, at + 1, ink);
            pen.small(String.valueOf(kept.lines()), cols[1], at + 1, ink);
            pen.small(MessengerWords.size(kept.bytes()), cols[2], at + 1, ink);
            pen.small(MessengerWords.when(kept.saidAt(), desk.clock()), cols[3], at + 1, ink);
            at += ROW;
        }
        if (desk.kept().isEmpty()) {
            pen.small(PagePen.say(MessengerServiceTexts.NOTHING_KEPT), x + 10, at + 1, pen.dim());
        }
        pen.scrolled(x + w - 4, y + 12, this.fits * ROW, this.scroll, desk.kept().size(), this.fits,
                to -> this.scroll = to);
        pen.fill(x, foot, w, 1, pen.line());
        int right = x + w - 10;
        if (!desk.kept().isEmpty()) {
            right = this.footButton(pen, "delete_all", MessengerServiceTexts.DELETE_ALL, right, foot, () ->
                    this.link.send(MessengerAct.DESK_DELETE_ALL, ""));
        }
        if (desk.kept().stream().anyMatch(kept -> kept.room().equals(this.selected))) {
            right = this.footButton(pen, "delete", MessengerServiceTexts.DELETE, right, foot, () ->
                    this.link.send(MessengerAct.DESK_DELETE_KEPT, this.selected));
        }
        pen.small(pen.cut(PagePen.say(MessengerServiceTexts.OWN_TALK), right - x - 16), x + 10, foot + 9, pen.dim());
    }

    private void rules(final PagePen pen, final MessengerDeskPayload desk, final int x, final int y, final int w) {
        this.noFields();
        final int next = this.rule(pen, "rule.accounts", MessengerServiceTexts.RULE_ACCOUNTS,
                MessengerServiceTexts.RULE_ACCOUNTS_ABOUT, !desk.open(), x, y, w, () ->
                        this.link.send(MessengerAct.DESK_RULE, "", "open", desk.open() ? "no" : "yes"));
        this.rule(pen, "rule.far", MessengerServiceTexts.RULE_FAR, MessengerServiceTexts.RULE_FAR_ABOUT,
                desk.federated(), x, next + 10, w, () -> this.link.send(MessengerAct.DESK_RULE, "", "federated",
                        desk.federated() ? "no" : "yes"));
    }

    private int rule(final PagePen pen, final String id, final TextKey title, final TextKey about, final boolean on,
                     final int x, final int y, final int w, final Runnable turn) {
        pen.fill(x, y, 9, 9, pen.page());
        pen.outline(x, y, 9, 9, on ? pen.accent() : pen.line());
        if (on) {
            pen.glyph(MessengerLook.TICK, x + 1, y + 1, pen.accent());
        }
        pen.strong(PagePen.say(title), x + 15, y + 1, pen.ink());
        pen.spot(id, x - 2, y - 2, 20 + pen.strongW(PagePen.say(title)), 13, turn);
        return pen.wrap(PagePen.say(about), x + 15, y + 12, w - 20, pen.dim());
    }

    /* Parts */

    private void heads(final PagePen pen, final int x, final int y, final int w, final int[] cols,
                       final TextKey... names) {
        pen.head(x, y, w);
        for (int i = 0; i < names.length; i++) {
            pen.small(PagePen.say(names[i]), cols[i], y + 2, pen.dim());
        }
    }

    private boolean rowGround(final PagePen pen, final String id, final String key, final int x, final int y,
                              final int w) {
        final boolean on = key.equals(this.selected);
        if (on || pen.over(x, y - 2, w, ROW)) {
            pen.fill(x + 2, y - 2, w - 4, ROW - 1, on ? pen.skin().listSelect() : pen.skin().listHover());
        }
        pen.spot(id, x, y - 2, w, ROW, () -> this.select(key));
        return on;
    }

    private void fits(final int rows, final int room) {
        this.fits = Math.max(1, room);
        this.shown = rows;
        this.scroll = Math.max(0, Math.min(this.scroll, rows - this.fits));
    }

    private void noFields() {
        this.first.setVisible(false);
        this.second.setVisible(false);
    }

    private void go(final Tab to) {
        this.tab = to;
        this.selected = "";
        this.sure = false;
        this.scroll = 0;
        this.asking = Asking.NOTHING;
    }

    private void select(final String key) {
        this.selected = key;
        this.sure = false;
        if (this.asking == Asking.PASSWORD) {
            this.asking = Asking.NOTHING;
        }
    }

    private void ask(final Asking what) {
        this.asking = what;
        this.first.set("");
        this.second.set("");
        this.first.setMasked(() -> this.asking == Asking.PASSWORD);
        this.first.setVisible(true);
        this.root.focus(this.first);
    }

    private void done() {
        final String typed = this.first.edit().strip();
        if (typed.isEmpty()) {
            return;
        }
        if (this.asking == Asking.PASSWORD) {
            this.link.send(MessengerAct.DESK_LOCK, "", this.selected, MessengerAddress.lock(this.selected,
                    typed.substring(0, Math.min(typed.length(), MessengerAddress.MOST_PASSWORD))));
        } else if (this.asking == Asking.ACCOUNT) {
            final String name = this.second.edit().isBlank() ? typed : this.second.edit().strip();
            this.link.send(MessengerAct.DESK_MAKE, "", typed, name, "");
        }
        this.asking = Asking.NOTHING;
    }

    /* The first press asks to be sure, on the button itself; the second deletes. */
    private void deletePicked() {
        if (!this.sure) {
            this.sure = true;
            return;
        }
        this.sure = false;
        if (this.tab == Tab.ROOMS) {
            this.link.send(MessengerAct.DESK_DELETE_ROOM, this.selected);
        } else {
            this.link.send(MessengerAct.DESK_DELETE_ACCOUNT, "", this.selected);
        }
        this.selected = "";
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        this.search.leave();
        super.mouseClicked(window, mouseX, mouseY, button);
    }

    @Override
    public boolean charTyped(final char c) {
        return this.search.charTyped(c) || super.charTyped(c);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return this.search.keyPressed(key, modifiers) || super.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean takesTyping() {
        return this.search.typing() || super.takesTyping();
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        this.scroll = Math.max(0, Math.min(Math.max(0, this.shown - this.fits),
                this.scroll - (int) Math.signum(delta)));
        return true;
    }

    @Override
    public void shares(final SharedFields fields) {
        super.shares(fields);
        fields.one("tab", () -> this.tab, this::go, Tab.values())
                .text("selected", () -> this.selected, this::select)
                .one("asking", () -> this.asking, told -> this.asking = told, Asking.values())
                .on("sure", () -> this.sure, told -> this.sure = told)
                .number("scroll", () -> this.scroll, told -> this.scroll = Math.max(0, told));
    }

    /** What the service last said, for a test to read. */
    public MessengerDeskPayload desk() {
        return this.link.desk();
    }
}
