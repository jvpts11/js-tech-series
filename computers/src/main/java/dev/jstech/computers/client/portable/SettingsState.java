/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload.Action;
import dev.jstech.computers.portable.MobileLock;
import dev.jstech.computers.portable.MobileSetting;
import dev.jstech.core.client.motion.MotionClock;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Where the settings of one portable are on its player's game (computers/docs/design/wireless.md): the pages open one
 * inside the other, what is searched for, the lock's secret being changed, how many times the build number was tapped,
 * how far erasing it has got, and the sliders being drawn along, which show where the finger is before the server has
 * heard.
 */
public final class SettingsState implements IMobileTyping {

    private final UUID device;
    private final Deque<SettingsPage> pages = new ArrayDeque<>();
    private int tab;
    private String search = "";
    private boolean searching;
    private int buildTaps;
    private int erasing;
    private final Map<MobileSetting, Integer> drawn = new EnumMap<>(MobileSetting.class);
    /* The lock being set: its kind, the secret it asks for now, the new one, and what is being asked. */
    private MobileLock wanted = MobileLock.NONE;
    private String known = "";
    private String fresh = "";
    private Asked asked = Asked.FRESH;
    private boolean differed;
    private final LockEntry entry = new LockEntry();
    /* The tries the server had answered when the secret it asks for now was sent it, -1 while none is on its way. */
    private int sentAt = -1;
    private int answered;

    /** The taps on the build number that turn Developer options on. */
    public static final int DEVELOPER_TAPS = 7;
    private static final int MOST_SEARCH = 24;

    SettingsState(final UUID device) {
        this.device = device;
    }

    /** The page shown. */
    public SettingsPage page() {
        return pages.isEmpty() ? SettingsPage.ROOT : pages.peek();
    }

    /** Opens {@code page} inside the one shown. */
    public void open(final SettingsPage page) {
        pages.push(page);
        searching = false;
        erasing = 0;
        buildTaps = 0;
    }

    /** Goes to the first page, as opening the settings anew does. */
    public void first() {
        pages.clear();
        searching = false;
        search = "";
        erasing = 0;
        buildTaps = 0;
        sentAt = -1;
    }

    /** The tab of the first page shown, on a look that has them. */
    public int tab() {
        return tab;
    }

    /** Shows the first page's tab {@code to}. */
    public void tab(final int to) {
        tab = to;
    }

    /** What is searched for. */
    public String search() {
        return search;
    }

    /** Whether the search field takes the letters. */
    public boolean searching() {
        return searching;
    }

    /** Has the search field take the letters. */
    public void startSearch() {
        searching = true;
    }

    /** The build number is tapped: how many more taps turn Developer options on, none when this one did. */
    public int tapBuild() {
        buildTaps++;
        return Math.max(0, DEVELOPER_TAPS - buildTaps);
    }

    /** How far erasing the device has got: 0 not asked, 1 asked once, 2 asked again. */
    public int erasing() {
        return erasing;
    }

    /** Asks about erasing it once more, or puts the question away. */
    public void erasing(final boolean on) {
        erasing = on ? erasing + 1 : 0;
    }

    /** What {@code setting} shows: where its slider is drawn to now, or what {@code setup} says. */
    public int value(final MobileSetup setup, final MobileSetting setting) {
        return drawn.getOrDefault(setting, setup.value(setting));
    }

    /** Its slider is drawn to {@code value}. */
    public void draw(final MobileSetting setting, final int value) {
        drawn.put(setting, value);
    }

    /** Sets out to lock with {@code kind}, first asking the secret of {@code now}, when it asks for one. */
    public void setLock(final MobileLock kind, final MobileLock now) {
        open(SettingsPage.LOCK_SECRET);
        wanted = kind;
        known = "";
        fresh = "";
        differed = false;
        sentAt = -1;
        asked = now.asks() ? Asked.KNOWN : Asked.FRESH;
        entry.start(now.asks() ? now : kind);
    }

    /** What is being asked of the lock's secret. */
    public Asked asked() {
        return asked;
    }

    /** Whether the new secret given again was not the same, and is asked for once more. */
    public boolean differed() {
        return differed;
    }

    /** The secret being given. */
    public LockEntry entry() {
        return entry;
    }

    /** A digit was pressed for the secret asked. */
    void digit(final char digit, final Consumer<PortableActionPayload> send) {
        if (sentAt < 0) {
            given(entry.digit(digit), send);
        }
    }

    /** The finger went up at the end of the pattern asked. */
    void lift(final Consumer<PortableActionPayload> send) {
        if (sentAt < 0) {
            given(entry.lift(), send);
        }
    }

    /** The server said how the device is set up: its word stands again, and the secret known was right or not. */
    void told(final MobileSetup setup, final Consumer<PortableActionPayload> send) {
        drawn.clear();
        answered = setup.guard().answered();
        if (sentAt < 0 || answered <= sentAt) {
            return;
        }
        sentAt = -1;
        if (setup.guard().wrong() > 0) {
            entry.wrong(MotionClock.now());
        } else if (wanted.asks()) {
            asked = Asked.FRESH;
            entry.start(wanted);
        } else {
            keep(send);
        }
    }

    @Override
    public boolean type(final char letter) {
        if (page() == SettingsPage.LOCK_SECRET) {
            digit(letter, PacketDistributor::sendToServer);
            return true;
        }
        if (!searching || letter < ' ' || search.length() >= MOST_SEARCH) {
            return searching;
        }
        search += letter;
        return true;
    }

    @Override
    public boolean erase() {
        if (page() == SettingsPage.LOCK_SECRET) {
            return entry.rub();
        }
        if (!searching || search.isEmpty()) {
            return false;
        }
        search = search.substring(0, search.length() - 1);
        return true;
    }

    @Override
    public boolean back() {
        if (erasing > 0) {
            erasing = 0;
            return true;
        }
        if (pages.isEmpty()) {
            final boolean typing = searching || !search.isEmpty();
            searching = false;
            search = "";
            return typing;
        }
        pages.pop();
        return true;
    }

    /* The secret asked for, given whole: the one it asks for now goes to the server, the new one is asked twice. */
    private void given(final String secret, final Consumer<PortableActionPayload> send) {
        if (secret.isEmpty()) {
            return;
        }
        switch (asked) {
            case KNOWN -> {
                known = secret;
                sentAt = answered;
                send.accept(PortableActionPayload.texted(device, Action.OPEN_LOCK, "", secret, 0L));
            }
            case FRESH -> {
                fresh = secret;
                differed = false;
                asked = Asked.AGAIN;
                entry.start(wanted);
            }
            case AGAIN -> {
                if (secret.equals(fresh)) {
                    keep(send);
                    return;
                }
                differed = true;
                asked = Asked.FRESH;
                entry.start(wanted);
            }
        }
    }

    /* The new lock goes to the server, with the secret it asks for now, and the page goes back to the lock's. */
    private void keep(final Consumer<PortableActionPayload> send) {
        send.accept(PortableActionPayload.texted(device, Action.SET_LOCK, wanted.serializedName(), known + "\n" + fresh,
                0L));
        if (page() == SettingsPage.LOCK_SECRET) {
            pages.pop();
        }
    }

    /** What is asked of a lock's secret as it is changed. */
    public enum Asked {
        /** The one it asks for now. */
        KNOWN,
        /** The new one. */
        FRESH,
        /** The new one, given again. */
        AGAIN
    }
}
