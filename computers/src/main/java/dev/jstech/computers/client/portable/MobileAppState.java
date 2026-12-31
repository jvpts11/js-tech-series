/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.portable.PortableNotebook;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wireless.NetworkWifi;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * Where the apps of one portable are on its player's game: the network app's tab, the item or the craft chosen, how
 * many, what the search says and whether the deposit is open; the item the alerts are choosing or setting a level
 * for; the picture chosen in the gallery; what the camera last did; how near the map is. Kept while the player is in
 * the world, so an app opens where it was left.
 */
public final class MobileAppState implements IMobileTyping {

    private int networkTab;
    @Nullable
    private StorageKey item;
    @Nullable
    private StorageKey picked;
    private long amount = DEFAULT_AMOUNT;
    private String search = "";
    private boolean depositing;
    private boolean pickingWatch;
    @Nullable
    private StorageKey watching;
    private int picture = -1;
    private Text cameraNote = Text.EMPTY;
    private long cameraNotedAt;
    private int zoom = 1;
    private Field typing = Field.NONE;
    private boolean menuOpen;
    private long askedAt = Long.MIN_VALUE;
    private int walletPage;
    private String walletTo = "";
    private String walletAmount = "";
    /* Whether a send waits for the wallet's answer, and why the last one did not go, 0 for nothing to say. */
    private boolean walletSending;
    private int walletRefusal;
    /* The Wi-Fi network whose password is asked, by its id, and what has been typed of it. */
    private String wifiAsked = "";
    private String wifiPassword = "";
    /*
     * The note open in the notes app: its number, NO_NOTE for none, and below that for one the device has not numbered
     * yet, each new one its own; and its words.
     */
    private int noteNumber = NO_NOTE;
    private int lastNew = NO_NOTE;
    /* The new note sent whose number has not come back, 0 for none. */
    private int awaited;
    private boolean noteLeft;
    private String noteText = "";
    private int noteSeen;
    private boolean noteChanged;
    /* The line of the note picked, for the bubble that copies it; -1 for none, ALL_LINES for the whole note. */
    private int noteLine = -1;
    private boolean sharing;
    /* The notes closed with changes not yet sent to the device, which the app sends in turn, one a tick. */
    private final List<NoteDraft> unsaved = new ArrayList<>();
    /* The song row picked in the music player, which its soft key or a second tap plays. */
    private int song = -1;

    /** The tabs of the network app. */
    public static final int STOCK = 0;
    public static final int DEVICE = 1;
    public static final int CRAFT = 2;
    /** The Crypto Wallet's pages: its balance and history, sending, and its address. */
    public static final int WALLET_MAIN = 0;
    public static final int WALLET_SEND = 1;
    public static final int WALLET_RECEIVE = 2;
    /* The longest an amount typed runs: twelve digits, a point and eight places. */
    private static final int MOST_AMOUNT = 21;
    /* The letters of an address. */
    private static final int ADDRESS_LETTERS = 35;
    /** How many a request or a craft starts at. */
    public static final long DEFAULT_AMOUNT = 16L;
    /** The level a new watch starts at. */
    public static final long DEFAULT_LEVEL = 64L;
    /** The longest a search or a message runs. */
    public static final int MOST_TYPED = 200;
    private static final int MOST_ZOOM = 4;
    /* How long what the camera last did is said. */
    private static final long CAMERA_NOTE_MILLIS = 4_000L;
    /** The notes app's note number for none open, and the line pick of all of it. */
    public static final int NO_NOTE = -2;
    public static final int ALL_LINES = -2;

    public int networkTab() {
        return networkTab;
    }

    @Nullable
    public StorageKey item() {
        return item;
    }

    /** The row picked in a list, on a look where a tap picks before the soft key opens it. */
    @Nullable
    public StorageKey picked() {
        return picked;
    }

    /** Picks {@code key} in a list. */
    public void pick(@Nullable final StorageKey key) {
        picked = key;
    }

    public long amount() {
        return amount;
    }

    public String search() {
        return search;
    }

    public boolean depositing() {
        return depositing;
    }

    public boolean pickingWatch() {
        return pickingWatch;
    }

    @Nullable
    public StorageKey watching() {
        return watching;
    }

    public int picture() {
        return picture;
    }

    /** What the camera last did, for a few seconds after it did it; empty once they are over. */
    public Text cameraNote() {
        return System.currentTimeMillis() - cameraNotedAt > CAMERA_NOTE_MILLIS ? Text.EMPTY : cameraNote;
    }

    /** How many blocks each pixel of the map covers: 1, 2 or 4. */
    public int zoom() {
        return zoom;
    }

    public Field typing() {
        return typing;
    }

    /** Whether Frames Pocket's Menu is open over the page. */
    public boolean menuOpen() {
        return menuOpen;
    }

    /** Opens the Menu, or closes it. */
    public void toggleMenu() {
        menuOpen = !menuOpen;
    }

    /** Closes the Menu, as choosing from it does. */
    public void closeMenu() {
        menuOpen = false;
    }

    /** Chooses the network app's tab {@code tab}, at its list. */
    public void networkTab(final int tab) {
        networkTab = tab;
        item = null;
        depositing = false;
        typing = Field.NONE;
    }

    /** Chooses {@code key} in the network app's stock or crafts, at the amount it starts at. */
    public void choose(@Nullable final StorageKey key) {
        item = key;
        amount = DEFAULT_AMOUNT;
        typing = Field.NONE;
    }

    /** Changes how many by {@code by}, never below one. */
    public void addAmount(final long by) {
        amount = Math.max(1L, amount + by);
    }

    /** Opens or closes the deposit. */
    public void deposit(final boolean open) {
        depositing = open;
    }

    /** Starts or stops choosing an item to watch. */
    public void pickWatch(final boolean picking) {
        pickingWatch = picking;
        typing = picking ? Field.SEARCH : Field.NONE;
    }

    /** Sets the level of {@code key}, or stops, with null. */
    public void watching(@Nullable final StorageKey key) {
        watching = key;
        pickingWatch = false;
        typing = Field.NONE;
    }

    /** The Crypto Wallet's page shown. */
    public int walletPage() {
        return walletPage;
    }

    /** Shows the Crypto Wallet's page {@code page}, nothing being typed. */
    public void walletPage(final int page) {
        walletPage = page;
        typing = Field.NONE;
        walletSending = false;
        walletRefusal = 0;
    }

    /** The address typed to send to. */
    public String walletTo() {
        return walletTo;
    }

    /** The amount typed to send, in TRC. */
    public String walletAmount() {
        return walletAmount;
    }

    /** A send is asked: what was typed stays in its fields until the wallet says how it went. */
    public void walletSend() {
        walletSending = true;
        walletRefusal = 0;
    }

    /** Whether a send still waits for the wallet's answer, so a second press never sends the same coins twice. */
    public boolean walletSending() {
        return walletSending;
    }

    /** A send went: the form empties and, unless the player has gone elsewhere since, the first page comes back. */
    public void walletSent() {
        walletTo = "";
        walletAmount = "";
        walletSending = false;
        walletRefusal = 0;
        if (walletPage == WALLET_SEND) {
            walletPage = WALLET_MAIN;
        }
        if (typing == Field.WALLET_TO || typing == Field.WALLET_AMOUNT) {
            typing = Field.NONE;
        }
    }

    /** A send did not go, for {@code why}, one of the wallet's notes: what was typed stays, to be put right. */
    public void walletRefused(final int why) {
        walletSending = false;
        walletRefusal = why;
    }

    /** Why the last send did not go, one of the wallet's notes; 0 for nothing to say. */
    public int walletRefusal() {
        return walletRefusal;
    }

    /** Chooses the gallery's picture numbered {@code number}; -1 for none. */
    public void picture(final int number) {
        picture = number;
    }

    /** What the camera last did, said under its shutter. */
    public void cameraNote(final Text note) {
        cameraNote = note;
        cameraNotedAt = System.currentTimeMillis();
    }

    /** Brings the map nearer, with {@code nearer}, or takes it further. */
    public void zoom(final boolean nearer) {
        zoom = nearer ? Math.max(1, zoom / 2) : Math.min(MOST_ZOOM, zoom * 2);
    }

    /** Types into {@code field}. */
    public void typeInto(final Field field) {
        typing = field;
    }

    /** Adds {@code letter} to what is being typed; false when nothing is. */
    @Override
    public boolean type(final char letter) {
        switch (typing) {
            case SEARCH -> search = clip(search + letter);
            case WALLET_TO -> {
                walletTo = walletTo.length() < ADDRESS_LETTERS && Character.isLetterOrDigit(letter)
                        ? walletTo + Character.toLowerCase(letter) : walletTo;
                walletRefusal = 0;
            }
            case WALLET_AMOUNT -> {
                walletAmount = walletAmount.length() < MOST_AMOUNT
                        && (Character.isDigit(letter) || letter == '.' && walletAmount.indexOf('.') < 0)
                        ? walletAmount + letter : walletAmount;
                walletRefusal = 0;
            }
            case WIFI_PASSWORD -> wifiPassword = wifiPassword.length() < NetworkWifi.MOST_PASSWORD
                    ? wifiPassword + letter : wifiPassword;
            case NOTE -> {
                noteText = clipNote(noteText + letter);
                noteChanged = true;
                noteLine = -1;
            }
            case NONE -> {
                return false;
            }
        }
        return true;
    }

    /** The Wi-Fi network picked to join, by its id, whose password is being asked; empty when none is. */
    public String wifiAsked() {
        return wifiAsked;
    }

    /** What has been typed of the password of the Wi-Fi picked. */
    public String wifiPassword() {
        return wifiPassword;
    }

    /** Asks for the password of the Wi-Fi of {@code network}, by its id, the field taking the keys. */
    public void askWifi(final String network) {
        wifiAsked = network;
        wifiPassword = "";
        typing = Field.WIFI_PASSWORD;
    }

    /** Leaves the password asked, joined or not. */
    public void closeWifi() {
        wifiAsked = "";
        wifiPassword = "";
        typing = Field.NONE;
    }

    /** Takes the last letter of what is being typed; false when nothing is. */
    @Override
    public boolean erase() {
        switch (typing) {
            case SEARCH -> search = search.isEmpty() ? search : search.substring(0, search.length() - 1);
            case WALLET_TO -> {
                walletTo = walletTo.isEmpty() ? walletTo : walletTo.substring(0, walletTo.length() - 1);
                walletRefusal = 0;
            }
            case WALLET_AMOUNT -> {
                walletAmount = walletAmount.isEmpty() ? walletAmount
                        : walletAmount.substring(0, walletAmount.length() - 1);
                walletRefusal = 0;
            }
            case WIFI_PASSWORD -> wifiPassword = wifiPassword.isEmpty() ? wifiPassword
                    : wifiPassword.substring(0, wifiPassword.length() - 1);
            case NOTE -> {
                noteText = noteText.isEmpty() ? noteText : noteText.substring(0, noteText.length() - 1);
                noteChanged = true;
                noteLine = -1;
            }
            case NONE -> {
                return false;
            }
        }
        return true;
    }

    /**
     * Goes back a step inside an app, from an item to its list, from the deposit to the device, from a level to the
     * watched items; false when the app is at its first page and the system goes back.
     */
    @Override
    public boolean back() {
        if (menuOpen) {
            menuOpen = false;
            return true;
        }
        if (item != null || depositing) {
            item = null;
            depositing = false;
            typing = Field.NONE;
            return true;
        }
        if (pickingWatch || watching != null) {
            pickingWatch = false;
            watching = null;
            typing = Field.NONE;
            return true;
        }
        if (walletPage != WALLET_MAIN) {
            walletPage(WALLET_MAIN);
            return true;
        }
        if (!wifiAsked.isEmpty()) {
            closeWifi();
            return true;
        }
        if (sharing) {
            sharing = false;
            return true;
        }
        if (noteOpen()) {
            closeNote();
            return true;
        }
        return false;
    }

    /** Opens the note numbered {@code number}, its title the first line of what the editor shows. */
    public void openNote(final int number, final String title, final String text) {
        noteNumber = number;
        noteText = text.isEmpty() ? title : title + "\n" + text;
        noteSeen = noteText.length();
        noteChanged = false;
        noteLine = -1;
        sharing = false;
        typing = Field.NOTE;
    }

    /** Starts a new note. */
    public void newNote() {
        lastNew--;
        openNote(lastNew, "", "");
    }

    /** Whether a note is open. */
    public boolean noteOpen() {
        return noteNumber != NO_NOTE;
    }

    /** The open note's number, below NO_NOTE for one the device has not numbered yet. */
    public int noteNumber() {
        return noteNumber;
    }

    /** What the open note says, its title the first line. */
    public String noteText() {
        return noteText;
    }

    /** The line picked, -1 for none, ALL_LINES for all. */
    public int noteLine() {
        return noteLine;
    }

    /** Picks the line {@code line} of the note, or none for -1, or all of it for ALL_LINES. */
    public void pickLine(final int line) {
        noteLine = line;
    }

    /** What the line picked says, the whole note for ALL_LINES; empty for none. */
    public String pickedText() {
        if (noteLine == ALL_LINES) {
            return noteText;
        }
        final String[] lines = noteText.split("\n", -1);
        return noteLine >= 0 && noteLine < lines.length ? lines[noteLine] : "";
    }

    /** Takes the line picked out of the note, as Cut does once it has copied it. */
    public void cutPicked() {
        if (noteLine == ALL_LINES) {
            noteText = "";
        } else {
            final List<String> lines = new ArrayList<>(List.of(noteText.split("\n", -1)));
            if (noteLine < 0 || noteLine >= lines.size()) {
                return;
            }
            lines.remove(noteLine);
            noteText = String.join("\n", lines);
        }
        noteLine = -1;
        noteChanged = true;
    }

    /** Pastes {@code text} at the end of the note. */
    public void paste(final String text) {
        if (text.isEmpty()) {
            return;
        }
        noteText = clipNote(noteText + text);
        noteLine = -1;
        noteChanged = true;
    }

    /** Starts a new line in the note, as Enter does in it. */
    public boolean newLine() {
        if (typing != Field.NOTE || !noteOpen()) {
            return false;
        }
        noteText = clipNote(noteText + "\n");
        noteChanged = true;
        return true;
    }

    /** Whether the list of computers a note is shared to is open. */
    public boolean sharing() {
        return sharing;
    }

    /** Opens or closes the list of computers a note is shared to. */
    public void share(final boolean open) {
        sharing = open;
    }

    /**
     * Closes the note open, keeping what changed to be sent to the device. A note of the device left with no words is
     * sent empty, which deletes it, as a phone does; a new one never written to leaves nothing.
     */
    public void closeNote() {
        if (noteOpen() && noteChanged && !noteText.isBlank()) {
            final int end = noteText.indexOf('\n');
            unsaved.add(new NoteDraft(noteNumber, end < 0 ? noteText : noteText.substring(0, end),
                    end < 0 ? "" : noteText.substring(end + 1)));
        } else if (noteChanged && (noteNumber >= 0 || noteNumber == awaited)) {
            unsaved.add(new NoteDraft(noteNumber, "", ""));
        }
        noteLeft |= noteOpen();
        noteNumber = NO_NOTE;
        noteText = "";
        noteChanged = false;
        noteLine = -1;
        sharing = false;
        typing = Field.NONE;
    }

    /**
     * The note closed with changes, to be sent to the device, once; null for none, and for a new one whose first words
     * are on their way: it goes once the device has given it its number, so it is never written twice.
     */
    @Nullable
    public NoteDraft takeUnsaved() {
        return unsaved.isEmpty() || awaited != 0 && unsaved.getFirst().number() < NO_NOTE ? null
                : unsaved.removeFirst();
    }

    /** Whether the open note grew since this was last asked, so its end is brought into sight. */
    public boolean takeNoteTyped() {
        final boolean grew = noteText.length() > noteSeen;
        noteSeen = noteText.length();
        return grew;
    }

    /** Whether a note was closed since this was last asked, which the device is told. */
    public boolean takeNoteLeft() {
        final boolean left = noteLeft;
        noteLeft = false;
        return left;
    }

    /**
     * The device's answer to a new note sent as {@code asked}: it is the note {@code number} from now on, whether it
     * is still open or was closed meanwhile; -1 when the device had no room for it, which it says itself.
     */
    public void numbered(final int asked, final int number) {
        if (asked >= NO_NOTE || asked != awaited) {
            return;
        }
        awaited = 0;
        if (noteNumber == asked && number >= 0) {
            noteNumber = number;
        }
        if (number < 0) {
            unsaved.removeIf(draft -> draft.number() == asked);
        } else {
            unsaved.replaceAll(draft -> draft.number() == asked
                    ? new NoteDraft(number, draft.title(), draft.text()) : draft);
        }
    }

    /**
     * The open note as it would be saved now, or null when nothing changed, while it has no words, or while a new one
     * waits for its number.
     */
    @Nullable
    public NoteDraft draftIfChanged() {
        if (!noteOpen() || !noteChanged || noteText.isBlank() || awaited != 0 && noteNumber < NO_NOTE) {
            return null;
        }
        final int end = noteText.indexOf('\n');
        return new NoteDraft(noteNumber, end < 0 ? noteText : noteText.substring(0, end),
                end < 0 ? "" : noteText.substring(end + 1));
    }

    /** The open note was sent as it is, with nothing left to send; a new one waits for the number the device gives. */
    public void noteSent() {
        if (noteOpen()) {
            noteChanged = false;
            if (noteNumber < NO_NOTE) {
                awaited = noteNumber;
            }
        }
    }

    /** The song row picked in the music player, -1 for none. */
    public int song() {
        return song;
    }

    /** Picks the song row {@code index}. */
    public void pickSong(final int index) {
        song = index;
    }

    /**
     * A note to be written on the device.
     *
     * @param number its number, below NO_NOTE for a new one
     * @param title  its first line
     * @param text   the rest
     */
    public record NoteDraft(int number, String title, String text) {

        /** Whether nothing is left of it, so it is deleted rather than written. */
        public boolean empty() {
            return title.isEmpty() && text.isEmpty();
        }
    }

    /** Whether it is time to ask again what the open app shows, every {@code every} ticks, at {@code now}. */
    public boolean dueToAsk(final long now, final int every) {
        // Never asked, or asked in another world whose clock is behind this one's: ask now.
        if (askedAt != Long.MIN_VALUE && now >= askedAt && now - askedAt < every) {
            return false;
        }
        askedAt = now;
        return true;
    }

    /** Asks again at the next chance: something was just done that changes what the app shows. */
    public void askSoon() {
        askedAt = Long.MIN_VALUE;
    }

    /* Typed words cut to what one search or message may hold. */
    private static String clip(final String typed) {
        return typed.length() > MOST_TYPED ? typed.substring(0, MOST_TYPED) : typed;
    }

    /* A note's words cut to what a note may hold, its title line and its text. */
    private static String clipNote(final String typed) {
        final int most = PortableNotebook.MOST_TITLE + 1 + PortableNotebook.MOST_TEXT;
        return typed.length() > most ? typed.substring(0, most) : typed;
    }

    /** What the keys type into. */
    public enum Field {
        NONE,
        SEARCH,
        WALLET_TO,
        WALLET_AMOUNT,
        WIFI_PASSWORD,
        NOTE
    }
}
