/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.machine;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import org.jetbrains.annotations.ApiStatus;

/**
 * A machine's face as a picture of its own (its mod drew it: the machine from its best side) and where on it what the
 * game draws itself stands, in the face's pixels from its top left: its ports, the slots the menu places and the
 * picture lets into the body; its panel meter, its LCD, its switch and the words beside it; the glasses of its tanks;
 * the lamps that climb with its work; and the words written on it. What of the picture moves as the machine works is
 * in the same file, read by the player's game alone. Both sides read this: the menu for its slots, the screen for the
 * rest.
 *
 * @param plate   the machine's name as its name plate writes it, short, when the picture gives one; the screen's
 *                title otherwise
 * @param ports   its ports, each with the slot it shows
 * @param meter   its panel meter, for a machine that draws power and has room for one
 * @param lcd     its LCD
 * @param toggle  its switch and the words on and off
 * @param feeds   the glasses of its tanks
 * @param words   the words written on it
 * @param lamps   the rows of lamps that climb as far as its work is done
 * @param chances where the chance of each byproduct is written, in their order: the top left of a slot it goes over
 * @param tray    the row of outputs under the face, a sorter's bins, when the machine has one
 */
@ApiStatus.Experimental
public record FacePicture(Optional<String> plate, List<Port> ports, Optional<Meter> meter, Box lcd, Toggle toggle,
                          List<Feed> feeds, List<Word> words, List<Lamps> lamps, List<Place> chances,
                          Optional<Tray> tray) {

    /** A point of the face. */
    public record Place(int x, int y) {

        public static final Codec<Place> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.fieldOf("x").forGetter(Place::x), Codec.INT.fieldOf("y").forGetter(Place::y))
                .apply(i, Place::new));
    }

    /** A port: the top left of the slot let into the body there, and the slot of the machine it shows. */
    public record Port(int x, int y, int slot) {

        public static final Codec<Port> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.fieldOf("x").forGetter(Port::x), Codec.INT.fieldOf("y").forGetter(Port::y),
                Codec.INT.fieldOf("slot").forGetter(Port::slot)).apply(i, Port::new));
    }

    /**
     * A row of outputs the screen shows under the face, as a sorter's bins, on a band of the face's own plate: the
     * translation key of what the row is called, written at its left; the machine's slots in it, from the left; the
     * mark written under each bin, a letter or a sign, when anything is; and the band's colour and its letters'
     * (RRGGBB), taken from the face's picture.
     */
    public record Tray(String label, List<Integer> slots, List<String> marks, String colour, String ink) {

        public static final Codec<Tray> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.STRING.fieldOf("label").forGetter(Tray::label),
                Codec.INT.listOf().fieldOf("slots").forGetter(Tray::slots),
                Codec.STRING.listOf().optionalFieldOf("marks", List.of()).forGetter(Tray::marks),
                Codec.STRING.fieldOf("colour").forGetter(Tray::colour),
                Codec.STRING.fieldOf("ink").forGetter(Tray::ink)).apply(i, Tray::new));

        public Tray {
            slots = List.copyOf(slots);
            marks = List.copyOf(marks);
        }

        /** The band's colour, opaque ARGB. */
        public int argb() {
            return 0xFF << 24 | Integer.parseInt(this.colour, 16);
        }

        /** Its letters' colour, opaque ARGB. */
        public int inkArgb() {
            return 0xFF << 24 | Integer.parseInt(this.ink, 16);
        }
    }

    /** A box of the face, its top left and its size. */
    public record Box(int x, int y, int w, int h) {

        public static final Codec<Box> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.fieldOf("x").forGetter(Box::x), Codec.INT.fieldOf("y").forGetter(Box::y),
                Codec.INT.fieldOf("w").forGetter(Box::w), Codec.INT.fieldOf("h").forGetter(Box::h))
                .apply(i, Box::new));
    }

    /** The panel meter's face, and where the middle and the top of its range engraved stand, when the picture says. */
    public record Meter(int x, int y, int w, int h, Optional<Place> label) {

        public static final Codec<Meter> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.fieldOf("x").forGetter(Meter::x), Codec.INT.fieldOf("y").forGetter(Meter::y),
                Codec.INT.fieldOf("w").forGetter(Meter::w), Codec.INT.fieldOf("h").forGetter(Meter::h),
                Place.CODEC.optionalFieldOf("label").forGetter(Meter::label)).apply(i, Meter::new));
    }

    /** The switch's top left, and where its words on and off stand, when the picture says. */
    public record Toggle(int x, int y, Optional<Place> on, Optional<Place> off) {

        public static final Codec<Toggle> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.fieldOf("x").forGetter(Toggle::x), Codec.INT.fieldOf("y").forGetter(Toggle::y),
                Place.CODEC.optionalFieldOf("on").forGetter(Toggle::on),
                Place.CODEC.optionalFieldOf("off").forGetter(Toggle::off)).apply(i, Toggle::new));
    }

    /**
     * The glass of a tank, lying, what it holds reaching along it towards the machine and named over it: the top left
     * of its name, its width, and the machine's tank it shows (its liquid tanks in, then out, then each state of
     * matter's in turn, in then out); what is written over it while it is empty, when anything is; and, for a machine
     * whose ports fill whichever of its tanks is free, the liquid it shows, by its id (or a few joined by '|'), in
     * whichever of its liquid tanks holds it, among its tanks in when its tank is one of those and its tanks out
     * otherwise, empty while none holds it or has room.
     */
    public record Feed(int x, int y, int w, int tank, Optional<String> name, Optional<String> fluid) {

        /** How far under the top of its name its glass begins. */
        public static final int GLASS_Y = 6;
        /** How tall its glass is. */
        public static final int GLASS_HEIGHT = 5;
        /** How tall it is, its name and its glass. */
        public static final int HEIGHT = GLASS_Y + GLASS_HEIGHT;

        public static final Codec<Feed> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.fieldOf("x").forGetter(Feed::x), Codec.INT.fieldOf("y").forGetter(Feed::y),
                Codec.INT.fieldOf("w").forGetter(Feed::w), Codec.INT.fieldOf("tank").forGetter(Feed::tank),
                Codec.STRING.optionalFieldOf("name").forGetter(Feed::name),
                Codec.STRING.optionalFieldOf("fluid").forGetter(Feed::fluid)).apply(i, Feed::new));
    }

    /**
     * A word written on the face, small: its text (which its mod may translate, or read live), its top left and its
     * colour (RRGGBB).
     */
    public record Word(String text, int x, int y, String colour) {

        public static final Codec<Word> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.STRING.fieldOf("text").forGetter(Word::text), Codec.INT.fieldOf("x").forGetter(Word::x),
                Codec.INT.fieldOf("y").forGetter(Word::y), Codec.STRING.fieldOf("colour").forGetter(Word::colour))
                .apply(i, Word::new));

        /** Its colour, opaque ARGB. */
        public int argb() {
            return 0xFF << 24 | Integer.parseInt(this.colour, 16);
        }
    }

    /**
     * A row of lamps lit one after another from its foot up as the work goes from nothing to done: the top left of the
     * highest, how large each is, how far each is from the next, and how many there are.
     */
    public record Lamps(int x, int y, int w, int h, int pitch, int count) {

        public static final Codec<Lamps> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.fieldOf("x").forGetter(Lamps::x), Codec.INT.fieldOf("y").forGetter(Lamps::y),
                Codec.INT.fieldOf("w").forGetter(Lamps::w), Codec.INT.fieldOf("h").forGetter(Lamps::h),
                Codec.INT.fieldOf("pitch").forGetter(Lamps::pitch), Codec.INT.fieldOf("count").forGetter(Lamps::count))
                .apply(i, Lamps::new));
    }

    public static final Codec<FacePicture> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.optionalFieldOf("plate").forGetter(FacePicture::plate),
            Port.CODEC.listOf().fieldOf("ports").forGetter(FacePicture::ports),
            Meter.CODEC.optionalFieldOf("meter").forGetter(FacePicture::meter),
            Box.CODEC.fieldOf("lcd").forGetter(FacePicture::lcd),
            Toggle.CODEC.fieldOf("switch").forGetter(FacePicture::toggle),
            Feed.CODEC.listOf().optionalFieldOf("feeds", List.of()).forGetter(FacePicture::feeds),
            Word.CODEC.listOf().optionalFieldOf("words", List.of()).forGetter(FacePicture::words),
            Lamps.CODEC.listOf().optionalFieldOf("lamps", List.of()).forGetter(FacePicture::lamps),
            Place.CODEC.listOf().optionalFieldOf("chances", List.of()).forGetter(FacePicture::chances),
            Tray.CODEC.optionalFieldOf("tray").forGetter(FacePicture::tray)).apply(i, FacePicture::new));

    public FacePicture {
        ports = List.copyOf(ports);
        feeds = List.copyOf(feeds);
        words = List.copyOf(words);
        lamps = List.copyOf(lamps);
        chances = List.copyOf(chances);
    }

    /**
     * The picture described at {@code path} on the classpath of {@code owner}'s jar (the mod's own resources, which a
     * server holds as a player's game does), or none when there is none there.
     *
     * @throws IllegalStateException when the file is there but says no picture
     */
    public static Optional<FacePicture> read(final Class<?> owner, final String path) {
        return json(owner, path).map(file -> CODEC.parse(JsonOps.INSTANCE, file).getOrThrow(
                problem -> new IllegalStateException("the face " + path + " says no picture: " + problem)));
    }

    /**
     * The whole file at {@code path} on the classpath of {@code owner}'s jar, for what reads the rest of it: what of
     * the picture moves. None when there is none there.
     */
    @ApiStatus.Internal
    public static Optional<JsonElement> json(final Class<?> owner, final String path) {
        try (InputStream in = owner.getResourceAsStream(path)) {
            if (in == null) {
                return Optional.empty();
            }
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                return Optional.of(JsonParser.parseReader(reader));
            }
        } catch (final IOException e) {
            throw new IllegalStateException("the face " + path + " could not be read", e);
        }
    }
}
