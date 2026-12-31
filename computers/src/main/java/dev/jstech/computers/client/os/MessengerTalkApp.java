/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.messenger.MessengerLog;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;

/** A conversation in a window of its own, on the desktops whose messengers gave each one its window. */
public final class MessengerTalkApp extends AbstractMessengerWindow {

    private final MessengerTalk talk;

    private static final int MENUS_H = 11;

    /** As a session brings it back, before it is told whose conversation it was. */
    public MessengerTalkApp(final IHostAddress host, final IHostAddress monitor, final ResourceLocation desktop) {
        this(MessengerLink.of(host, monitor), "", OsSkin.forDesktop(desktop));
    }

    private MessengerTalkApp(final MessengerLink link, final String room, final OsSkin skin) {
        super(link);
        this.skin = skin;
        this.talk = new MessengerTalk(this);
        link.attach(this, this::shown);
        this.talk.show(room);
    }

    /** Opens the conversation {@code room} of {@code link}'s Messenger, or brings its window forward. */
    static void open(final MessengerLink link, final String room, final OsSkin skin) {
        final String key = keyOf(room);
        if (ActiveDesktop.windowOpen(key)) {
            ActiveDesktop.openOrFocus(key);
        } else {
            ActiveDesktop.openApp(key, new MessengerTalkApp(link, room, skin));
        }
    }

    /** The key the window of the conversation {@code room} goes by, one to each. */
    public static String keyOf(final String room) {
        return MessengerApp.TALK_KEY + "/" + Integer.toHexString(room.hashCode());
    }

    private List<String> shown() {
        return this.talk.room().isEmpty() ? List.of() : List.of(this.talk.room());
    }

    @Override
    public String title() {
        final String name = this.link.nameOf(this.talk.room());
        return switch (MessengerLook.of(this.skin)) {
            case BUDDY -> PagePen.say(MessengerTexts.CONVERSATION.with(name));
            case GLASS -> MessengerLog.isPrivate(this.talk.room()) ? PagePen.say(MessengerTexts.TALK_WITH.with(name))
                    : name;
            default -> name;
        };
    }

    @Override
    public int defaultWidth() {
        return MessengerLook.of(this.skin) == MessengerLook.Style.TREE ? 290 : 320;
    }

    @Override
    public int defaultHeight() {
        return MessengerLook.of(this.skin) == MessengerLook.Style.TREE ? 214 : 252;
    }

    @Override
    public int minWidth() {
        return 220;
    }

    @Override
    public int minHeight() {
        return 160;
    }

    @Override
    protected int ground(final PagePen pen) {
        return MessengerLook.of(this.skin) == MessengerLook.Style.TREE ? pen.soft() : pen.page();
    }

    @Override
    protected void paint(final PagePen pen, final int x, final int y, final int w, final int h) {
        if (!OffscreenDesktop.drawingFace()) {
            this.link.beat(this, this::shown);
        }
        final MessengerLook.Style style = MessengerLook.of(this.skin);
        if (style == MessengerLook.Style.TREE) {
            this.talk.render(pen, style, x, y + MENUS_H, w, h - MENUS_H);
            pen.fill(x, y, w, MENUS_H, pen.soft());
            final int next = this.menuAt(pen, MessengerTexts.FILE, x + 5, y, () -> List.of(new ContextMenu.Item(
                    PagePen.say(MessengerTexts.CLOSE), true, () -> ActiveDesktop.closeWindowFor(this))));
            this.menuAt(pen, MessengerLog.isPrivate(this.talk.room()) ? MessengerTexts.PERSON : MessengerTexts.ACTIONS,
                    next, y, this.talk::menu);
            return;
        }
        // The skin may have changed to one that keeps every conversation in one window: this one is then of its own.
        this.talk.render(pen, style, x, y, w, h);
    }

    private int menuAt(final PagePen pen, final TextKey title, final int x, final int y,
                       final Supplier<List<ContextMenu.Item>> items) {
        final String said = PagePen.say(title);
        final int wide = pen.smallW(said);
        pen.small(said, x, y + 2, pen.ink());
        pen.spot("menu." + title.key(), x - 2, y, wide + 4, MENUS_H, () -> this.openMenu(items.get(), x - 2,
                y + MENUS_H));
        return x + wide + 7;
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        this.talk.scrolled((int) Math.signum(delta));
        return true;
    }

    @Override
    public void onClosed() {
        this.link.detach(this);
    }

    @Override
    public void onRestored() {
        this.link.attach(this, this::shown);
    }

    @Override
    public void shares(final SharedFields fields) {
        super.shares(fields);
        fields.text("room", this.talk::room, this.talk::show);
    }

    /** The conversation as its lines say it, for a test to read. */
    public String conversationText() {
        return this.talk.asText();
    }

    /** Where its words are typed, for a test to press. */
    public int[] composePoint() {
        return this.talk.wordsPoint();
    }
}
