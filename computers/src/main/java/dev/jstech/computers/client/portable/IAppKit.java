/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.MobileSystem;
import java.util.List;
import java.util.function.IntConsumer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * How a family of mobile systems draws the inside of its apps (computers/docs/design/wireless.md): each family draws
 * every app with its own parts, in its year's look: the
 * bar with the app's name, the tabs, the lists and their rows, the buttons, the switches, the fields typed into, and
 * the panels its settings are made of. An app says what it shows and what each part does; the kit says how it looks
 * and marks what can be pressed.
 *
 * <p>Frames Pocket keeps its tabs and its actions in the Menu of its right soft key, as the Pocket PC did; the others
 * draw them on the page.
 */
public sealed interface IAppKit permits FramesPocketKit, QosKit, DroidixKit {

    /** How far apart the lines of small words stand. */
    float NOTE_PITCH = 9.0F;

    /** The kit of {@code system}, as its settings have it drawn. */
    static IAppKit of(final MobileSystem system, final MobileStyle style) {
        return switch (system.family()) {
            case FRAMES_POCKET -> new FramesPocketKit(system, style);
            case QOS -> new QosKit(system, style);
            case DROIDIX -> new DroidixKit(system, style);
        };
    }

    /** Whether {@code app}'s page is dark in this look, which its status bar is drawn over. */
    boolean dark(MobileApp app);

    /** Fills the page of {@code app} with its ground. */
    void ground(MobileCanvas c, MobileApp app);

    /** The colour of a tone in this look. */
    int ink(Tone tone);

    /** How its settings have the words read on its pages. */
    MobileStyle style();

    /**
     * Draws the app's bar from {@code top}: its title, an arrow back when {@code back}, and {@code right} at its end;
     * returns where the page under it starts.
     */
    float bar(MobileCanvas c, MobileApp app, float top, String title, @Nullable String right, boolean back);

    /** Whether an app's bar is the page's own ground, its title at the left: a face and two lines fit on it. */
    default boolean plainBar() {
        return false;
    }

    /**
     * The large title a first page has where the look writes one, over a plain ground; the app's bar on the others.
     * Returns where the page under it starts.
     */
    float heading(MobileCanvas c, float top, String title);

    /**
     * Draws the tabs {@code labels} from {@code y}, {@code on} chosen; returns where the page under them starts. On
     * Frames Pocket they go in the Menu, and nothing is drawn.
     */
    float tabs(MobileCanvas c, float y, List<String> labels, int on, List<MobileTap> taps);

    /**
     * The heads of a list's two columns, as Frames Pocket's lists have them; nothing on the others. Returns where
     * the list starts.
     */
    float columns(MobileCanvas c, float y, String left, String right);

    /** A section's name, in capitals; returns where what is under it starts. */
    float section(MobileCanvas c, float y, String label);

    /**
     * A row of a list from {@code y}: an item's icon when there is one, its name and its value on the right in
     * {@code tone}; {@code chosen} marks the one picked. Returns where the next row starts.
     */
    float row(MobileCanvas c, float y, @Nullable ItemStack icon, String name, String value, Tone tone,
              @Nullable MobileTap tap, boolean chosen);

    /** A button {@code w} wide at {@code (x, y)}, filled when {@code primary}; returns its foot. */
    float button(MobileCanvas c, float x, float y, float w, String label, boolean primary, MobileTap tap);

    /** A row with a switch at its end, on or off; returns where the next row starts. */
    float toggle(MobileCanvas c, float y, String label, boolean on, MobileTap tap);

    /** A field typed into, {@code w} wide, showing its words or, when none, what goes in it; returns its foot. */
    float field(MobileCanvas c, float x, float y, float w, String typed, String placeholder, boolean focused,
                MobileTap tap);

    /** A bar {@code w} wide filled to {@code share}, from 0 to 1, in {@code tone}. */
    void meter(MobileCanvas c, float x, float y, float w, float share, Tone tone);

    /** The ground of a card from {@code (x, y)}, {@code w} by {@code h}: a panel of its own where the look has one. */
    void card(MobileCanvas c, float x, float y, float w, float h);

    /** A line of small words, centred across the page. */
    void note(MobileCanvas c, float y, String words, Tone tone);

    /** The same over as many lines as it takes, for words longer than the page is wide; returns where it ends. */
    default float notes(final MobileCanvas c, final float y, final String words, final Tone tone) {
        float at = y;
        for (final String line : c.wrap(words, c.width() - 10, MobileCanvas.SMALL)) {
            note(c, at, line, tone);
            at += NOTE_PITCH;
        }
        return at;
    }

    /** Where an app's page ends, above what {@link #keys} draws at its foot. */
    float bottom(MobileCanvas c);

    /**
     * The foot of the page: Frames Pocket's soft keys, the left one doing {@code left}, the right one opening the
     * Menu of {@code menu}, {@code chosen} of it marked; the home bar where a qOS device has no home button; nothing
     * on the others.
     */
    void keys(MobileCanvas c, @Nullable Entry left, List<Entry> menu, int chosen, boolean menuOpen,
              MobileTap toggleMenu);

    /** How far apart the rows of a list are. */
    float rowPitch();

    /**
     * Whether a tap on a list's row only picks it, the left soft key opening what is picked, as Frames Pocket's lists
     * worked; false where a tap opens the row at once.
     */
    boolean picksBeforeOpening();

    /** A panel of the settings from {@code y}, its rows on the look's own ground; returns where the next one starts. */
    float panel(MobileCanvas c, float y, List<IRow> rows);

    /** Words explaining what is over them, on as many lines as they take; returns where what is under them starts. */
    float words(MobileCanvas c, float y, String said);

    /**
     * The first page of the settings from {@code y}: its groups of entries, each with its icon, its name and its
     * value; Frames Pocket's tabs of icons. Returns where it ends.
     */
    float directory(MobileCanvas c, float y, Directory directory);

    /**
     * A question over the page, which goes dim: its title, what it says and its two answers, the second the one that
     * does it. Nothing under it is pressed.
     */
    void dialog(MobileCanvas c, String title, String body, Entry no, Entry yes);

    /** The tones a page's parts are drawn in. */
    enum Tone {
        /** What a page says. */
        TEXT,
        /** What is said under it, or beside it, quieter. */
        DIM,
        /** The look's own colour: links, what is chosen. */
        ACCENT,
        /** What is well. */
        GOOD,
        /** What wants looking at. */
        WARN,
        /** What is wrong. */
        BAD,
        /** The rules between rows. */
        LINE,
        /** What a card or a bubble is filled with, over the page's ground. */
        SURFACE
    }

    /** A soft key's word, or an entry of the Menu, and what pressing it does. */
    record Entry(String label, MobileTap tap) {
    }

    /** A row of a settings' panel. */
    sealed interface IRow permits Link, Switch, Choice, Slider, Act {
    }

    /** A row that opens a page, or only says something with no {@code tap}: its name and what it is set to. */
    record Link(String label, String value, @Nullable MobileTap tap) implements IRow {
    }

    /** A row with a switch, and what it does said under its name where a look has room for it. */
    record Switch(String label, String under, boolean on, MobileTap tap) implements IRow {
    }

    /** One of the things one is chosen from. */
    record Choice(String label, boolean chosen, MobileTap tap) implements IRow {
    }

    /** A row that does something at once, its name in {@code tone}. */
    record Act(String label, Tone tone, MobileTap tap) implements IRow {
    }

    /**
     * A row with a slider.
     *
     * @param share how far along it is, from 0 to 1
     * @param less  the glyph at its start
     * @param more  the glyph at its end
     * @param slide what drawing it along does
     */
    record Slider(float share, String[] less, String[] more, MobileTap.ISlide slide) implements IRow {
    }

    /**
     * The first page of the settings.
     *
     * @param groups its groups of entries, in order
     * @param tab    the group shown, where a look shows one at a time under its tabs
     * @param choose chooses another
     */
    record Directory(List<Group> groups, int tab, IntConsumer choose) {

        public Directory {
            groups = List.copyOf(groups);
        }
    }

    /** A group of the settings' entries, by the name a look's tab gives it. */
    record Group(String name, List<Setting> entries) {

        public Group {
            entries = List.copyOf(entries);
        }
    }

    /**
     * An entry of the settings' first page.
     *
     * @param glyph  its mark, drawn over {@code colour}
     * @param colour the colour of its icon
     * @param label  its name
     * @param value  what it is set to, or what it is about; empty for nothing
     * @param tap    opens its page
     */
    record Setting(String[] glyph, int colour, String label, String value, MobileTap tap) {
    }
}
