/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.testkit.computers;

import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.internet.Domains;
import dev.jstech.computers.machine.FileService;
import dev.jstech.computers.messenger.MessengerAccount;
import dev.jstech.computers.messenger.MessengerBook;
import dev.jstech.computers.messenger.MessengerLine;
import dev.jstech.computers.messenger.MessengerLog;
import dev.jstech.computers.messenger.MessengerRoom;
import dev.jstech.computers.messenger.MessengerSessions;
import dev.jstech.computers.messenger.Mood;
import dev.jstech.computers.messenger.Parcel;
import dev.jstech.computers.os.fs.PixImage;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;

/**
 * A Messenger Service with people on it: whoever plays the test as Dev, five others with faces of their own who are
 * their friends, somebody who asks to be one, three rooms and what was said in them, a picture and a file. What a test
 * takes its pictures of, and nothing of it is a player's.
 */
public final class TestMessenger {

    /** The rooms made, and the conversations Dev has with Kai and with Mira. */
    public static final String CREW = "#1";
    public static final String POST = "#2";
    public static final String WITH_KAI = MessengerLog.privateRoom("dev", "kai");
    public static final String WITH_MIRA = MessengerLog.privateRoom("dev", "mira");
    private static final int SIDE = 24;
    /* Eight rows of a face: hair, skin, its shade, the white and the colour of an eye, a mouth. */
    private static final List<String> FACE = List.of("hhhhhhhh", "hhhhhhhh", "hsssssdh", "ssssssss", "swessews",
            "sssddsss", "ssmmmmss", "dssssssd");
    private static final Map<String, int[]> LOOKS = Map.of(
            "Dev", new int[] {0x3A2417, 0xB5836A, 0x3C3C8C}, "Kai", new int[] {0xC87A2A, 0xE8B890, 0x2A7A3A},
            "Mira", new int[] {0x7A3A8A, 0xD8A080, 0x3A5A9A}, "Otto", new int[] {0x2A2A2E, 0x8A5A40, 0x3A2A1A},
            "Lin", new int[] {0x1A1A22, 0xF0C8A0, 0x2A2A2A}, "Rosa", new int[] {0xA83A2A, 0xE0A888, 0x2A6A5A},
            "Bea", new int[] {0x5A3018, 0xC89070, 0x5A3A1A}, "Tom", new int[] {0xD8C070, 0xE8C0A0, 0x4A6AA0});

    private TestMessenger() {
    }

    /** Fills the service on the rack's first server, whose player is {@code player}; the server's disk keeps files. */
    public static MessengerBook fill(final ServerLevel level, final ServerRackBlockEntity rack, final String player) {
        final MessengerBook book = rack.messengerAt(0);
        final long now = level.getGameTime();
        if (Domains.of(level.getServer(), rack.networkUuid()).isEmpty()) {
            Domains.add(level.getServer(), rack.networkUuid(), "iron.net", false);
        }
        person(book, "Dev", player, "crafting rails until dark");
        person(book, "Kai", "Kai", "at the quarry, bring torches");
        person(book, "Mira", "Mira", "building, do not poke").mood(Mood.BUSY);
        person(book, "Otto", "Otto", "back at sunset").mood(Mood.AWAY);
        person(book, "Bea", "Bea", "");
        person(book, "Lin", "Lin", "").seen(now - 1L, "library");
        person(book, "Tom", "Tom", "").askPassword(true);
        person(book, "Rosa", "Rosa", "open for trade");
        final MessengerAccount dev = book.find("dev");
        for (final String friend : List.of("kai", "mira", "otto", "bea", "lin")) {
            dev.befriend(friend);
            book.find(friend).befriend("dev");
        }
        dev.askedBy("rosa", "Hi! I sell discs. Kai said you were looking for Otherside.");
        book.find("rosa").ask("dev", now);
        for (final String friend : List.of("kai", "mira")) {
            book.find("rosa").befriend(friend);
        }
        final MessengerRoom crew = book.makeRoom("dev", "Mine crew", "Digging the east side this week.",
                MessengerRoom.Reach.PRIVATE);
        for (final String one : List.of("kai", "mira", "otto", "bea")) {
            crew.people().put(one, one.length() < 5 && !one.equals("bea") && !one.equals("otto")
                    ? MessengerRoom.Role.INVITES : MessengerRoom.Role.TALKS);
        }
        final MessengerRoom post = book.makeRoom("rosa", "Trading post", "What everybody sells",
                MessengerRoom.Reach.OPEN);
        List.of("dev", "kai", "bea").forEach(one -> post.people().put(one, MessengerRoom.Role.TALKS));
        talk(level, rack, book, now);
        return book;
    }

    /** Says everybody but Lin and Tom is there now, on machines of their own, and Kai is writing to Dev. */
    public static void here(final ServerLevel level, final MessengerBook book) {
        // A little ahead of the game's time, so they stay as long as a test takes its pictures.
        final long at = level.getGameTime() + 4_000L;
        int n = 1;
        for (final Map.Entry<String, String> one : Map.of("kai", "Nebula S10", "mira", "studio", "otto", "workshop",
                "bea", "library", "rosa", "shop").entrySet()) {
            final MessengerSessions.Seat seat = new MessengerSessions.Seat(new UUID(7L, n++), one.getKey());
            book.sessions().sign(seat, one.getKey(), one.getValue(), at);
            if (one.getKey().equals("kai")) {
                book.sessions().writes(seat, WITH_KAI, at);
            }
        }
    }

    private static void talk(final ServerLevel level, final ServerRackBlockEntity rack, final MessengerBook book,
                             final long now) {
        say(book, WITH_MIRA, "dev", "looks great", now - 700L);
        say(book, POST, "rosa", "3 discs left", now - 600L);
        say(book, POST, "bea", "keep one for me", now - 590L);
        say(book, CREW, "kai", "found a big vein at y 14", now - 180L);
        book.log().add(CREW, "otto", "", now - 170L, MessengerLine.Kind.CAME, 0, false, null);
        say(book, CREW, "mira", "on my way with the cart", now - 140L);
        final FileService files = rack.unitHost(0).services().files();
        files.makeFolder("C:/var/lib/messenger");
        files.installFile("C:/var/lib/messenger/quarry.pix", quarry().encode());
        files.installFile("C:/var/lib/messenger/rails.sgs", "class Rails { }");
        book.log().add(CREW, "kai", "", now - 120L, MessengerLine.Kind.SENT, 0, false, new Parcel("quarry.pix", 38_912L,
                true, Parcel.State.HERE, now - 130L, now - 120L, "C:/var/lib/messenger/quarry.pix"));
        book.log().add(CREW, "mira", "", now - 110L, MessengerLine.Kind.SENT, 0, false, new Parcel("rails.sgs", 2_048L,
                false, Parcel.State.HERE, now - 115L, now - 110L, "C:/var/lib/messenger/rails.sgs"));
        say(book, CREW, "dev", "how many rails", now - 90L);
        say(book, CREW, "kai", "64, and the powered ones", now - 80L);
        say(book, WITH_KAI, "kai", "found a big vein at y 14", now - 100L);
        say(book, WITH_KAI, "kai", "can you send rails?", now - 98L);
        say(book, WITH_KAI, "dev", "how many", now - 60L);
        say(book, WITH_KAI, "kai", "64, and the powered ones :)", now - 40L);
        // Long on its way, so a picture finds it a little past the half.
        book.log().add(WITH_KAI, "kai", "", now - 30L, MessengerLine.Kind.SENT, 0, false, new Parcel("quarry_map.png",
                38_912L, false, Parcel.State.COMING, now - 6_000L, now + 4_000L, "C:/var/lib/messenger/quarry.pix"));
    }

    private static MessengerAccount person(final MessengerBook book, final String name, final String player,
                                           final String words) {
        final String address = name.toLowerCase(Locale.ROOT);
        book.make(address, name, face(name).encode(), "", player);
        final MessengerAccount account = book.find(address);
        account.words(words);
        return account;
    }

    private static void say(final MessengerBook book, final String room, final String from, final String text,
                            final long at) {
        book.log().add(room, from, text, at, MessengerLine.Kind.SAID, 0, false, null);
    }

    /* A face of three dots to each of its eight. */
    private static PixImage face(final String name) {
        final int[] look = LOOKS.get(name);
        final PixImage out = new PixImage(SIDE, SIDE);
        for (int y = 0; y < SIDE; y++) {
            for (int x = 0; x < SIDE; x++) {
                out.set(x, y, PixImage.nearest(switch (FACE.get(y * 8 / SIDE).charAt(x * 8 / SIDE)) {
                    case 'h' -> look[0];
                    case 's' -> look[1];
                    case 'd' -> darker(look[1], 0.86);
                    case 'w' -> 0xFFFFFF;
                    case 'e' -> look[2];
                    default -> darker(look[1], 0.6);
                }));
            }
        }
        return out;
    }

    /* A small picture of a hole dug in the ground, as somebody would take one. */
    private static PixImage quarry() {
        final PixImage out = new PixImage(92, 50);
        for (int x = 0; x < out.width(); x++) {
            final int i = x / 4;
            final int top = 5 + i * 7 % 3 + (i > 6 && i < 16 ? 3 : 0);
            for (int y = 0; y < out.height(); y++) {
                final int j = y / 4;
                final int v = (i * 13 + j * 29) % 17;
                out.set(x, y, PixImage.nearest(j < top ? 0x7AB0F0 : j == top && !(i > 6 && i < 16) ? 0x5AA040
                        : j <= top + 1 ? 0x8A6040 : v == 3 ? 0x4AD8D4 : v == 9 ? 0xE0B020 : 0x7A7A80));
            }
        }
        return out;
    }

    private static int darker(final int rgb, final double share) {
        return (int) ((rgb >> 16 & 0xFF) * share) << 16 | (int) ((rgb >> 8 & 0xFF) * share) << 8
                | (int) ((rgb & 0xFF) * share);
    }
}
