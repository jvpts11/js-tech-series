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
import dev.jstech.computers.messenger.Tie;
import dev.jstech.computers.operation.payload.MessengerAct;
import dev.jstech.computers.operation.payload.MessengerFoundPayload;
import dev.jstech.computers.operation.payload.MessengerStatePayload;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * Midsoft Messenger (computers/docs/design/programs.md): the program where the other end is another player. Whoever has
 * an account signs in, on any computer of the network or on their telephone, and finds their friends, their rooms and
 * everything said while they were away, which the server that runs the service keeps for them.
 *
 * <p>Each desktop has it as its own day's messengers were: a list of friends with a window to each conversation on the
 * older ones, a tab to each on the free desktops, and everything side by side today.
 */
public final class MessengerApp extends AbstractMessengerWindow implements MessengerList.IPicked {

    private final MessengerDoor door;
    private final MessengerList list;
    private final MessengerTalk talk;
    private final SearchBox search = new SearchBox("find", MessengerTexts.FIND_SOMEONE);
    private final TextField words;
    /* The conversations with a tab, on a desktop that has tabs. */
    private final List<String> tabs = new ArrayList<>();
    private boolean saying;
    private boolean signedIn;
    private String asked = "";
    private long typedAt;

    /** The Messenger's id and the key its window goes by; then what starts the key of a conversation's own window. */
    static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "messenger");
    static final String KEY = JsComputers.MODID + ":messenger";
    static final String TALK_KEY = KEY + "/talk";

    private static final int MENUS_H = 11;
    private static final int BUDDY_HEAD = 42;
    private static final int BUDDY_FOOT = 25;
    private static final int TABS_LIST = 132;
    private static final int PANES_LIST = 128;
    private static final int TAB_H = 14;
    private static final long SETTLED_MS = 250L;

    public MessengerApp(final IHostAddress host, final IHostAddress monitor, final ResourceLocation desktop) {
        super(MessengerLink.of(host, monitor));
        this.skin = OsSkin.forDesktop(desktop);
        this.door = new MessengerDoor(this);
        this.list = new MessengerList(this.link, this);
        this.talk = new MessengerTalk(this);
        this.words = this.field(MessengerAccount.MOST_WORDS).setOnEnter(this::sayOfMe).setOnBlur(() ->
                this.saying = false).setRevertOnEscape(true);
        this.words.setVisible(false);
        this.link.attach(this, this::shown);
    }

    /** What this window has open: the conversation beside its list, on a desktop that shows one there. */
    private List<String> shown() {
        return this.style().ownWindows() || this.talk.room().isEmpty() ? List.of() : List.of(this.talk.room());
    }

    private MessengerLook.Style style() {
        return MessengerLook.of(this.skin);
    }

    @Override
    public String title() {
        if (this.signedIn && this.style() == MessengerLook.Style.GLASS) {
            return PagePen.say(MessengerTexts.FRIENDS_WINDOW);
        }
        final String name = ProgramClient.nameOf("messenger");
        return this.style() == MessengerLook.Style.TABS && !this.talk.room().isEmpty()
                ? this.link.nameOf(this.talk.room()) + " - " + name : name;
    }

    @Override
    public int defaultWidth() {
        return switch (this.style()) {
            case BUDDY -> 192;
            case TREE -> 164;
            case GLASS -> 150;
            case TABS -> 420;
            case PANES -> 468;
        };
    }

    @Override
    public int defaultHeight() {
        return this.style().ownWindows() ? 288 : 280;
    }

    @Override
    public int minWidth() {
        return this.style().ownWindows() ? 142 : 260;
    }

    @Override
    public int minHeight() {
        return 200;
    }

    @Override
    protected void paint(final PagePen pen, final int x, final int y, final int w, final int h) {
        if (!OffscreenDesktop.drawingFace()) {
            this.link.beat(this, this::shown);
            this.lookFor();
        }
        final MessengerLook.Style style = this.style();
        final MessengerStatePayload.Me me = this.link.me();
        if (this.signedIn != (me != null)) {
            this.signedIn = me != null;
            this.door.reset();
        }
        if (me == null) {
            this.talk.hide();
            this.words.setVisible(false);
            this.door.render(pen, style, x, y, w, h);
            return;
        }
        this.door.hide();
        if (style.ownWindows()) {
            this.talk.hide();
        }
        switch (style) {
            case BUDDY -> this.buddy(pen, me, x, y, w, h);
            case TREE -> this.tree(pen, me, x, y, w, h);
            case GLASS -> this.glass(pen, me, x, y, w, h);
            case TABS -> this.tabs(pen, me, x, y, w, h);
            case PANES -> this.panes(pen, me, x, y, w, h);
        }
    }

    /* Frames XP's list: its menus, who one is on a shade of blue, the friends, and what can be added at the foot. */
    private void buddy(final PagePen pen, final MessengerStatePayload.Me me, final int x, final int y0, final int w,
                       final int h0) {
        final MessengerList.Buddy c = MessengerList.buddy(pen.skin());
        this.menus(pen, x, y0, w);
        final int y = y0 + MENUS_H;
        final int h = h0 - MENUS_H;
        final int foot = y + h - BUDDY_FOOT;
        final int asks = this.link.asks();
        this.list.render(pen, MessengerLook.Style.BUDDY, x, y + BUDDY_HEAD + 21, w, foot - y - BUDDY_HEAD - 22,
                this.groups(), "");
        pen.graphics().fillGradient(x, y, x + w, y + BUDDY_HEAD, c.headTop(), c.headFoot());
        pen.fill(x, y + BUDDY_HEAD - 1, w, 1, c.line());
        pen.fill(x + 5, y + 7, 28, 28, pen.page());
        MessengerPaint.face(pen, this.link, me.picture(), x + 7, y + 9, 24);
        pen.spot("me", x + 5, y + 7, 28, 28, this::account);
        final int named = pen.title(pen.cut(me.name(), w - 100), x + 39, y + 7, c.ink());
        this.mood(pen, me, x + 45 + named, y + 9, c.dim(), PagePen.mix(c.headTop(), c.headFoot(), 0.25));
        this.sayingAt(pen, me, x + 39, y + 20, w - 46, c.ink());
        if (asks > 0) {
            this.asksAt(pen, asks, x + 39, y + 30);
        }
        this.search.render(pen, x + 7, y + BUDDY_HEAD + 5, w - 14);
        pen.fill(x, foot, w, BUDDY_FOOT, c.foot());
        pen.fill(x, foot, w, 1, c.line());
        final int next = this.linkAt(pen, "add", MessengerLook.PLUS, MessengerTexts.ADD_FRIEND, x + 9, foot + 8,
                c.link(), this::add);
        this.linkAt(pen, "make_room", MessengerLook.TALK, MessengerTexts.MAKE_ROOM, Math.max(next, x + w / 2),
                foot + 8, c.link(), this::makeRoom);
    }

    /* Frames 95's: menus, who one is, the tree, three buttons, and how many are here. */
    private void tree(final PagePen pen, final MessengerStatePayload.Me me, final int x, final int y0, final int w,
                      final int h) {
        pen.fill(x, y0, w, h, pen.soft());
        this.menus(pen, x, y0, w);
        final int y = y0 + MENUS_H + 1;
        pen.skin().field(pen.graphics(), x + 3, y, w - 6, 22, false);
        MessengerPaint.face(pen, this.link, me.picture(), x + 6, y + 3, 16);
        pen.spot("me", x + 5, y + 2, 18, 18, this::account);
        final int ink = pen.skin().listRowText(false);
        pen.strong(pen.cut(me.name(), w - 80), x + 28, y + 3, ink);
        this.mood(pen, me, x + 28, y + 12, ink, pen.page());
        final int asks = this.link.asks();
        if (asks > 0) {
            this.asksAt(pen, asks, x + w - 6 - pen.smallW(PagePen.say(MessengerTexts.NEW_ASKS.of(asks))), y + 3);
        }
        this.search.render(pen, x + 3, y + 25, w - 6);
        final int top = y + 41;
        final int foot = y0 + h - 31;
        pen.skin().field(pen.graphics(), x + 3, top, w - 6, foot - top - 3, false);
        this.list.render(pen, MessengerLook.Style.TREE, x + 4, top + 4, w - 9, foot - top - 10, this.groups(), "");
        final int each = (w - 12) / 3;
        pen.button("talk", x + 4, foot, each, PagePen.say(MessengerTexts.TALK), true, this::talkToSelected);
        pen.button("add", x + 6 + each, foot, each, PagePen.say(MessengerTexts.ADD), false, this::add);
        pen.button("make_room", x + 8 + each * 2, foot, each, PagePen.say(MessengerTexts.ROOM), false, this::makeRoom);
        final MessengerStatePayload.Service service = this.link.state().service();
        final String note = PagePen.say(this.link.note());
        pen.small(pen.cut(note.isEmpty() ? PagePen.say(MessengerTexts.HERE_OF.with(service.here(),
                service.accounts())) : note, w - 10), x + 5, y0 + h - 12, pen.ink());
        this.sayingAt(pen, me, x + 5, y0 + h - 13, w - 10, pen.ink());
    }

    /* Quince's: who one is over a slim list, and one mark at the foot to add somebody or something. */
    private void glass(final PagePen pen, final MessengerStatePayload.Me me, final int x, final int y, final int w,
                       final int h) {
        final int foot = y + h - 13;
        final int asks = this.link.asks();
        final int head = asks > 0 ? 42 : 31;
        this.list.render(pen, MessengerLook.Style.GLASS, x, y + head + 17, w, foot - y - head - 17, this.groups(), "");
        pen.fill(x, y, w, head, pen.page());
        MessengerPaint.face(pen, this.link, me.picture(), x + w - 28, y + 4, 22);
        pen.spot("me", x + w - 28, y + 4, 22, 22, this::account);
        pen.title(pen.cut(me.name(), w - 60), x + 18, y + 5, pen.ink());
        MessengerPaint.mood(pen, x + 7, y + 6, me.mood(), pen.page());
        this.sayingAt(pen, me, x + 18, y + 17, w - 50, pen.dim());
        pen.spot("mood", x + 4, y + 3, w - 40, 12, () -> this.openMenu(this.moods(me), x + 6, y + 15));
        if (asks > 0) {
            this.asksAt(pen, asks, x + 18, y + 28);
        }
        pen.fill(x, y + head, w, 1, pen.line());
        this.search.render(pen, x + 3, y + head + 2, w - 6);
        final boolean pulp = pen.skin().form() == OsSkin.Form.PULP;
        final MessengerList.Glass c = MessengerList.glass();
        pen.graphics().fillGradient(x, foot, x + w, y + h, pulp ? c.headTop() : pen.soft(),
                pulp ? c.headFoot() : pen.soft());
        pen.glyph(MessengerLook.PLUS, x + 8, foot + 3, pen.ink());
        pen.spot("plus", x + 4, foot, 16, 13, () -> this.openMenu(this.adding(), x + 6, foot - 24));
        pen.small(pen.cut(PagePen.say(this.link.note()), w - 28), x + 22, foot + 3, pen.dim());
    }

    /* The free desktops': the people as a tree, and a tab to each conversation beside them. */
    private void tabs(final PagePen pen, final MessengerStatePayload.Me me, final int x, final int y, final int w,
                      final int h) {
        final int lw = TABS_LIST;
        this.list.render(pen, MessengerLook.Style.TABS, x, y + 48, lw, h - 49, this.groups(), this.talk.room());
        pen.fill(x, y, lw, 28, pen.soft());
        MessengerPaint.face(pen, this.link, me.picture(), x + 6, y + 6, 16);
        pen.spot("me", x + 5, y + 5, 18, 18, this::account);
        pen.small(pen.cut(me.name(), lw - 60), x + 27, y + 5, pen.ink());
        this.mood(pen, me, x + 27, y + 15, pen.dim(), pen.soft());
        this.sayingAt(pen, me, x + 27, y + 15, lw - 30, pen.dim());
        pen.glyph(MessengerLook.PLUS, x + lw - 14, y + 7, pen.accent());
        pen.spot("plus", x + lw - 18, y + 3, 15, 14, () -> this.openMenu(this.adding(), x + lw - 14, y + 16));
        this.search.render(pen, x + 5, y + 32, lw - 10);
        pen.fill(x + lw, y, 1, h, pen.line());
        final int rx = x + lw + 1;
        final int rw = w - lw - 1;
        final int top = this.tabs.isEmpty() ? y : y + TAB_H;
        pen.fill(rx, y, rw, h, pen.page());
        this.talk.render(pen, MessengerLook.Style.TABS, rx, top, rw, y + h - top);
        if (!this.tabs.isEmpty()) {
            this.strip(pen, rx, y, rw);
        }
        final int asks = this.link.asks();
        if (asks > 0) {
            this.asksAt(pen, asks, x + 6, y + h - 11);
        }
    }

    private void strip(final PagePen pen, final int x, final int y, final int w) {
        pen.fill(x, y, w, TAB_H, pen.soft());
        int at = x + 3;
        for (final String room : List.copyOf(this.tabs)) {
            final int unread = this.unread(room);
            final String name = this.link.nameOf(room);
            final String said = unread > 0 && !room.equals(this.talk.room()) ? name + " (" + unread + ")" : name;
            final int wide = pen.smallW(said) + 22;
            if (at + wide > x + w) {
                break; // the rest are still in the list beside them
            }
            final boolean on = room.equals(this.talk.room());
            pen.fill(at, y + 2, wide, 12, on ? pen.page() : PagePen.mix(pen.soft(), pen.line(), 0.4));
            pen.outline(at, y + 2, wide, 13, pen.line());
            if (on) {
                pen.fill(at, y + 2, wide, 1, pen.accent());
                pen.fill(at + 1, y + 13, wide - 2, 2, pen.page());
            }
            pen.small(said, at + 6, y + 4, pen.ink());
            pen.spot("tab." + room, at, y + 2, wide - 12, 12, () -> this.talk.show(room));
            pen.glyph(MessengerLook.CROSS, at + wide - 10, y + 5, pen.dim());
            pen.spot("shut." + room, at + wide - 12, y + 2, 12, 12, () -> this.shut(room));
            at += wide + 2;
        }
    }

    /* Today's: every conversation by its last line, and the one open beside them. */
    private void panes(final PagePen pen, final MessengerStatePayload.Me me, final int x, final int y, final int w,
                       final int h) {
        final int lw = PANES_LIST;
        final int rail = PagePen.mix(pen.page(), pen.accent(), pen.skin().isDark() ? 0.10 : 0.07);
        pen.fill(x, y, lw, h, rail);
        final int asks = this.link.asks();
        final int top = y + (asks > 0 ? 56 : 45);
        if (this.search.empty()) {
            this.list.talks(pen, x, top, lw, y + h - top, this.talk.room());
        } else {
            this.list.found(pen, x, top, lw, y + h - top, this.foundGroup(), this.talk.room());
        }
        pen.fill(x, y, lw, top - y - 1, rail);
        MessengerPaint.face(pen, this.link, me.picture(), x + 8, y + 5, 16);
        pen.spot("me", x + 8, y + 5, 16, 16, this::account);
        pen.strong(pen.cut(me.name(), lw - 60), x + 30, y + 5, pen.ink());
        this.mood(pen, me, x + 30, y + 15, pen.dim(), rail);
        this.sayingAt(pen, me, x + 30, y + 14, lw - 34, pen.dim());
        pen.glyph(MessengerLook.PLUS, x + lw - 15, y + 9, pen.accent());
        pen.spot("plus", x + lw - 19, y + 5, 15, 15, () -> this.openMenu(this.adding(), x + lw - 15, y + 20));
        this.search.render(pen, x + 7, y + 27, lw - 14);
        if (asks > 0) {
            this.asksAt(pen, asks, x + 9, y + 44);
        }
        pen.fill(x + lw, y, 1, h, pen.line());
        this.talk.render(pen, MessengerLook.Style.PANES, x + lw + 1, y, w - lw - 1, h);
    }

    /* Parts */

    /* The menus of the older desktops, small enough for a list of friends. */
    private void menus(final PagePen pen, final int x, final int y, final int w) {
        pen.fill(x, y, w, MENUS_H, pen.soft());
        int at = x + 5;
        if (this.style() == MessengerLook.Style.TREE) {
            at = this.menuAt(pen, MessengerTexts.FILE, at, y, this::fileMenu);
            at = this.menuAt(pen, MessengerTexts.PEOPLE, at, y, this::peopleMenu);
            at = this.menuAt(pen, MessengerTexts.ROOMS, at, y, this::roomsMenu);
        } else {
            at = this.menuAt(pen, MessengerTexts.FILE, at, y, this::fileMenu);
            at = this.menuAt(pen, MessengerTexts.CONTACTS, at, y, this::peopleMenu);
            at = this.menuAt(pen, MessengerTexts.ACTIONS, at, y, this::roomsMenu);
            at = this.menuAt(pen, MessengerTexts.TOOLS, at, y, () -> List.of(new ContextMenu.Item(
                    PagePen.say(MessengerTexts.YOUR_ACCOUNT), true, this::account)));
        }
        this.menuAt(pen, MessengerTexts.HELP, at, y, () -> List.of(new ContextMenu.Item(
                PagePen.say(MessengerTexts.MESSENGER_HELP), ActiveDesktop.launches("jsc:help_viewer"),
                () -> ActiveDesktop.openProgramById("help_viewer"))));
    }

    private int menuAt(final PagePen pen, final TextKey title, final int x, final int y,
                       final Supplier<List<ContextMenu.Item>> items) {
        final String said = PagePen.say(title);
        final int wide = pen.smallW(said);
        if (pen.over(x - 2, y, wide + 4, MENUS_H)) {
            pen.fill(x - 2, y, wide + 4, MENUS_H, pen.skin().listHover());
        }
        pen.small(said, x, y + 2, pen.ink());
        pen.spot("menu." + title.key(), x - 2, y, wide + 4, MENUS_H, () -> this.openMenu(items.get(), x - 2,
                y + MENUS_H));
        return x + wide + 7;
    }

    private List<ContextMenu.Item> fileMenu() {
        return List.of(new ContextMenu.Item(PagePen.say(MessengerTexts.SIGN_OUT),
                        !this.link.state().service().open(), this::signOut),
                new ContextMenu.Item(PagePen.say(MessengerTexts.CLOSE), true,
                        () -> ActiveDesktop.closeWindowFor(this)));
    }

    private List<ContextMenu.Item> peopleMenu() {
        return List.of(new ContextMenu.Item(PagePen.say(MessengerTexts.TALK), !this.list.selected().isEmpty(),
                this::talkToSelected), new ContextMenu.Item(PagePen.say(MessengerTexts.ADD_FRIEND), true, this::add),
                new ContextMenu.Item(PagePen.say(MessengerTexts.YOUR_ACCOUNT), true, this::account));
    }

    private List<ContextMenu.Item> roomsMenu() {
        return List.of(new ContextMenu.Item(PagePen.say(MessengerTexts.MAKE_ROOM), true, this::makeRoom));
    }

    private List<ContextMenu.Item> adding() {
        return List.of(new ContextMenu.Item(PagePen.say(MessengerTexts.ADD_FRIEND), true, this::add),
                new ContextMenu.Item(PagePen.say(MessengerTexts.MAKE_ROOM), true, this::makeRoom));
    }

    private List<ContextMenu.Item> moods(final MessengerStatePayload.Me me) {
        final List<ContextMenu.Item> out = new ArrayList<>(MessengerDoor.moods(mood ->
                this.link.send(MessengerAct.MOOD, "", mood.id())));
        out.add(ContextMenu.Item.separator());
        out.add(new ContextMenu.Item(PagePen.say(MessengerTexts.SAY_SOMETHING_OF_YOU), true, () -> this.sayOf(me)));
        out.add(new ContextMenu.Item(PagePen.say(MessengerTexts.YOUR_ACCOUNT), true, this::account));
        out.add(new ContextMenu.Item(PagePen.say(MessengerTexts.SIGN_OUT), !this.link.state().service().open(),
                this::signOut));
        return out;
    }

    /* How one is, with what else can be said and done of oneself behind it. */
    private void mood(final PagePen pen, final MessengerStatePayload.Me me, final int x, final int y, final int colour,
                      final int ground) {
        final String how = PagePen.say(me.mood().label());
        MessengerPaint.mood(pen, x, y, me.mood(), ground);
        pen.small(how, x + 10, y, colour);
        final int wide = pen.smallW(how);
        pen.glyph(MessengerLook.DOWN, x + 13 + wide, y + 3, colour);
        pen.spot("mood", x - 2, y - 2, wide + 22, 12, () -> this.openMenu(this.moods(me), x, y + 10));
    }

    /* The words beside one's name, or the field they are written in. */
    private void sayingAt(final PagePen pen, final MessengerStatePayload.Me me, final int x, final int y,
                          final int room, final int colour) {
        final MessengerLook.Style style = this.style();
        this.words.setVisible(this.saying);
        if (this.saying) {
            place(this.words, true, x - 2, y - 3, room);
            return;
        }
        // Where a look has its mood on that line, the words stand elsewhere: beside one's name to the others.
        if (style == MessengerLook.Style.BUDDY || style == MessengerLook.Style.GLASS) {
            final boolean none = me.words().isEmpty();
            pen.small(pen.cut(none ? PagePen.say(style == MessengerLook.Style.GLASS ? me.mood().label()
                    : MessengerTexts.SAY_SOMETHING_OF_YOU) : me.words(), room), x, y, none ? pen.dim() : colour);
            pen.spot("words", x, y - 1, room, 10, () -> this.sayOf(me));
        }
    }

    private void asksAt(final PagePen pen, final int asks, final int x, final int y) {
        final String said = PagePen.say(MessengerTexts.NEW_ASKS.of(asks));
        pen.small(said, x, y, MessengerLook.colours().asks());
        pen.spot("asks", x - 1, y - 1, pen.smallW(said) + 2, 11, this::seeAsk);
    }

    private int linkAt(final PagePen pen, final String id, final String[] glyph, final TextKey what, final int x,
                       final int y, final int colour, final Runnable does) {
        final String said = PagePen.say(what);
        pen.glyph(glyph, x, y, colour);
        pen.small(said, x + 11, y, colour);
        final int wide = 11 + pen.smallW(said);
        if (pen.over(x, y - 2, wide, 12)) {
            pen.fill(x + 11, y + 8, wide - 11, 1, colour);
        }
        pen.spot(id, x - 2, y - 3, wide + 4, 14, does);
        return x + wide + 8;
    }

    /* What the list shows: everybody, or who goes by what was typed. */
    private List<MessengerGroup> groups() {
        return this.search.empty() ? MessengerGroup.of(this.link.state()) : List.of(this.foundGroup());
    }

    private MessengerGroup foundGroup() {
        final MessengerFoundPayload found = this.link.found();
        return found.asked().equals(this.search.words()) ? MessengerGroup.found(found.people(), found.rooms())
                : MessengerGroup.found(List.of(), List.of());
    }

    /* Asks the service who goes by what is typed, once the typing pauses. */
    private void lookFor() {
        final String wanted = this.search.words();
        if (!wanted.equals(this.asked)) {
            this.asked = wanted;
            this.typedAt = System.currentTimeMillis();
        } else if (this.typedAt > 0L && System.currentTimeMillis() - this.typedAt >= SETTLED_MS) {
            this.typedAt = 0L;
            if (!wanted.isBlank()) {
                this.link.send(MessengerAct.FIND, "", wanted);
            }
        }
    }

    private int unread(final String room) {
        for (final MessengerStatePayload.Talk each : this.link.state().talks()) {
            if (each.room().equals(room)) {
                return each.unread();
            }
        }
        return 0;
    }

    /* What it does */

    @Override
    public void open(final MessengerGroup.Row row) {
        if (row.person() != null && row.person().tie() == Tie.ASKS) {
            ActiveDesktop.openDialogFor(this, new MessengerAskApp(this.link, row.person().address()));
            return;
        }
        if (row.room() != null && row.room().role().isEmpty()) {
            this.link.send(MessengerAct.ENTER, row.room().key());
            this.search.clear();
        }
        this.openTalk(row.talk(this.link));
    }

    /** Opens the conversation whose window would go by {@code key}, when there is one. */
    void openTalkOf(final String key) {
        for (final MessengerStatePayload.Talk talk : this.link.state().talks()) {
            if (MessengerTalkApp.keyOf(talk.room()).equals(key)) {
                this.openTalk(talk.room());
                return;
            }
        }
    }

    /** Opens the conversation {@code room}: in a window of its own, or beside the list. */
    void openTalk(final String room) {
        if (this.style().ownWindows()) {
            MessengerTalkApp.open(this.link, room, this.skin);
            return;
        }
        if (this.style() == MessengerLook.Style.TABS && !this.tabs.contains(room)) {
            this.tabs.add(room);
        }
        this.talk.show(room);
    }

    @Override
    public void menu(final MessengerGroup.Row row, final int x, final int y) {
        final List<ContextMenu.Item> items = new ArrayList<>();
        items.add(new ContextMenu.Item(PagePen.say(row.room() != null && row.room().role().isEmpty()
                ? MessengerTexts.COME_IN : MessengerTexts.TALK), true, () -> this.open(row)));
        if (row.person() != null) {
            this.personMenu(row.person(), items);
        } else {
            items.add(new ContextMenu.Item(PagePen.say(MessengerTexts.SETTINGS), row.room().owned(), () ->
                    ActiveDesktop.openDialogFor(this, MessengerRoomApp.settling(this.link, row.room().key()))));
            items.add(new ContextMenu.Item(PagePen.say(MessengerTexts.LEAVE), !row.room().role().isEmpty(), () -> {
                this.link.send(MessengerAct.LEAVE, row.room().key());
                this.shut(row.room().key());
            }));
        }
        this.openMenu(items, x, y);
    }

    private void personMenu(final MessengerStatePayload.Person person, final List<ContextMenu.Item> items) {
        final String who = person.address();
        switch (person.tie()) {
            case ASKS -> items.add(new ContextMenu.Item(PagePen.say(MessengerTexts.SEE_ASK), true, () ->
                    ActiveDesktop.openDialogFor(this, new MessengerAskApp(this.link, who))));
            case FRIENDS, ASKED -> items.add(new ContextMenu.Item(PagePen.say(MessengerTexts.REMOVE_FRIEND), true, () ->
                    this.link.send(MessengerAct.DROP, "", who)));
            case NONE -> items.add(new ContextMenu.Item(PagePen.say(MessengerTexts.ASK_FRIEND), true, () ->
                    this.link.send(MessengerAct.ASK, "", who, "")));
            default -> {
                // Somebody kept out is only let in again.
            }
        }
        final boolean out = person.tie() == Tie.BLOCKED;
        items.add(new ContextMenu.Item(PagePen.say(out ? MessengerTexts.UNBLOCK : MessengerTexts.BLOCK), true, () ->
                this.link.send(out ? MessengerAct.UNBLOCK : MessengerAct.BLOCK, "", who)));
    }

    private void shut(final String room) {
        final int at = this.tabs.indexOf(room);
        this.tabs.remove(room);
        if (this.talk.room().equals(room)) {
            this.talk.show(this.tabs.isEmpty() ? "" : this.tabs.get(Math.max(0, Math.min(at, this.tabs.size() - 1))));
        }
    }

    private void talkToSelected() {
        for (final MessengerGroup group : this.groups()) {
            for (final MessengerGroup.Row row : group.rows()) {
                if (row.id().equals(this.list.selected())) {
                    this.open(row);
                    return;
                }
            }
        }
    }

    private void seeAsk() {
        for (final MessengerStatePayload.Person person : this.link.state().people()) {
            if (person.tie() == Tie.ASKS) {
                ActiveDesktop.openDialogFor(this, new MessengerAskApp(this.link, person.address()));
                return;
            }
        }
    }

    private void add() {
        ActiveDesktop.openDialogFor(this, MessengerPickApp.adding(this.link));
    }

    private void makeRoom() {
        ActiveDesktop.openDialogFor(this, MessengerRoomApp.making(this.link, List.of()));
    }

    private void account() {
        ActiveDesktop.openDialogFor(this, MessengerAccountApp.changing(this.link));
    }

    private void signOut() {
        this.link.send(MessengerAct.SIGN_OUT, "");
        this.tabs.clear();
        this.talk.show("");
    }

    private void sayOf(final MessengerStatePayload.Me me) {
        this.words.set(me.words());
        this.words.setVisible(true);
        this.root.focus(this.words);
        this.saying = true;
    }

    private void sayOfMe(final String said) {
        this.saying = false;
        this.link.send(MessengerAct.WORDS, "", said);
    }

    /* The window */

    @Override
    public void onClosed() {
        this.link.detach(this);
    }

    @Override
    public void onRestored() {
        this.link.attach(this, this::shown);
    }

    /** The conversation shown, those with a tab, and what is typed; whose Messenger it is the machine says. */
    @Override
    public void shares(final SharedFields fields) {
        super.shares(fields);
        fields.words("tabs", () -> this.tabs, told -> {
            this.tabs.clear();
            this.tabs.addAll(told);
        })
                .text("room", this.talk::room, this.talk::show)
                .text("search", this.search::words, this.search::show)
                .on("saying", () -> this.saying, told -> {
                    this.saying = told;
                    this.words.setVisible(told);
                });
    }

    @Override
    public void renderTooltip(final GuiGraphics g, final Font font, final int x, final int y, final int w, final int h,
                              final int mouseX, final int mouseY) {
        // Everything it has to say is on its face.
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
        return this.signedIn && !this.menuOpen() && this.goes(key, modifiers) || this.search.keyPressed(key, modifiers)
                || super.keyPressed(key, scanCode, modifiers);
    }

    /* The keys that find somebody and go from one conversation to the next; whether the key is one of them. */
    private boolean goes(final int key, final int modifiers) {
        if ((modifiers & GLFW.GLFW_MOD_CONTROL) != 0) {
            if (key == GLFW.GLFW_KEY_F) {
                this.root.focus(null);
                this.search.enter();
                return true;
            }
            return key == GLFW.GLFW_KEY_TAB && this.nextTalk((modifiers & GLFW.GLFW_MOD_SHIFT) != 0 ? -1 : 1);
        }
        // A list with the conversations in windows of their own is walked with the arrows, and Enter opens one.
        if (!this.style().ownWindows() || this.takesTyping()) {
            return false;
        }
        switch (key) {
            case GLFW.GLFW_KEY_UP -> this.choose(-1);
            case GLFW.GLFW_KEY_DOWN -> this.choose(1);
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> this.talkToSelected();
            default -> {
                return false;
            }
        }
        return true;
    }

    /* The conversation after the one shown, or before it, in the order the window has them. */
    private boolean nextTalk(final int by) {
        final List<String> rooms = switch (this.style()) {
            case TABS -> this.tabs;
            case PANES -> this.link.state().talks().stream().map(MessengerStatePayload.Talk::room).toList();
            default -> List.of();
        };
        if (rooms.isEmpty()) {
            return false;
        }
        final int at = rooms.indexOf(this.talk.room());
        this.openTalk(rooms.get(at < 0 ? 0 : Math.floorMod(at + by, rooms.size())));
        return true;
    }

    private void choose(final int by) {
        final List<String> rows = this.groups().stream().flatMap(group -> group.rows().stream())
                .map(MessengerGroup.Row::id).toList();
        if (!rows.isEmpty()) {
            final int at = rows.indexOf(this.list.selected());
            this.list.select(rows.get(at < 0 ? 0 : Math.clamp(at + by, 0, rows.size() - 1)));
        }
    }

    @Override
    public boolean takesTyping() {
        return this.search.typing() || super.takesTyping();
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        final int notches = (int) Math.signum(delta);
        final MessengerLook.Style style = this.style();
        final int list = style == MessengerLook.Style.TABS ? TABS_LIST : PANES_LIST;
        if (style.ownWindows() || this.pointerX < this.left + list) {
            this.list.scrolled(notches);
        } else {
            this.talk.scrolled(notches);
        }
        return true;
    }

    /* For a test to read and to press */

    /** The conversation the window shows, as its lines say it. */
    public String conversationText() {
        return this.talk.asText();
    }

    /** Whether the network's Messenger Service answered, which is what lets anything be said. */
    public boolean online() {
        return this.link.state().service().online();
    }

    /**
     * Where what was drawn under the name {@code id} stands in a window of the Messenger's up over it, such as the one
     * that makes an account; null when no such window shows it.
     */
    public static int @Nullable [] pointInDialog(final DesktopWindow over, final String id) {
        return over != null && over.app() instanceof AbstractMessengerWindow window ? window.point(id) : null;
    }

    /** The address of whoever is signed in here, or null at the door. */
    @Nullable
    public String signedInAs() {
        return this.link.me() == null ? null : this.link.me().address();
    }

    /** Where the conversation's words are typed, and the door's address and password. */
    public int[] composePoint() {
        return this.talk.wordsPoint();
    }

    public int[] addressPoint() {
        return this.door.addressPoint();
    }

    public int[] passwordPoint() {
        return this.door.passwordPoint();
    }
}
