/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable.app;

import dev.jstech.core.text.TextBounds;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * An app made by a player as a list of apps shows it (computers/docs/design/wireless.md): the home, the store and the
 * settings.
 *
 * @param id       the name it goes by: its package's
 * @param title    its name
 * @param maker    who made it
 * @param version  its version
 * @param game     whether it is a game
 * @param about    what it does
 * @param colour   its icon's colour, without its alpha
 * @param icon     its icon's drawing, twelve rows of twelve
 * @param chars    how much it weighs, in characters
 * @param installs how many portables it is on, which the store's charts go by; nought where nobody asked
 */
public record AppCard(String id, String title, String maker, String version, boolean game, String about, int colour,
                      List<String> icon, int chars, int installs) {

    private static final int MOST_ID = 64;
    private static final int MOST_VERSION = 16;
    /* What a character takes on the wire at most, as UTF-8 writes it. */
    private static final int BYTES = 3;

    public static final StreamCodec<ByteBuf, AppCard> STREAM_CODEC = StreamCodec.of(
            (buf, card) -> {
                ByteBufCodecs.stringUtf8(MOST_ID).encode(buf, card.id());
                ByteBufCodecs.stringUtf8(AppFacts.MOST_TITLE * BYTES).encode(buf, card.title());
                ByteBufCodecs.stringUtf8(AppFacts.MOST_MAKER * BYTES).encode(buf, card.maker());
                ByteBufCodecs.stringUtf8(MOST_VERSION).encode(buf, card.version());
                ByteBufCodecs.BOOL.encode(buf, card.game());
                ByteBufCodecs.stringUtf8(AppFacts.MOST_ABOUT * BYTES).encode(buf, card.about());
                ByteBufCodecs.INT.encode(buf, card.colour());
                ByteBufCodecs.stringUtf8(AppFacts.ICON * AppFacts.ICON).encode(buf, String.join("", card.icon()));
                ByteBufCodecs.VAR_INT.encode(buf, card.chars());
                ByteBufCodecs.VAR_INT.encode(buf, card.installs());
            },
            buf -> new AppCard(ByteBufCodecs.stringUtf8(MOST_ID).decode(buf),
                    ByteBufCodecs.stringUtf8(AppFacts.MOST_TITLE * BYTES).decode(buf),
                    ByteBufCodecs.stringUtf8(AppFacts.MOST_MAKER * BYTES).decode(buf),
                    ByteBufCodecs.stringUtf8(MOST_VERSION).decode(buf), ByteBufCodecs.BOOL.decode(buf),
                    ByteBufCodecs.stringUtf8(AppFacts.MOST_ABOUT * BYTES).decode(buf), ByteBufCodecs.INT.decode(buf),
                    rows(ByteBufCodecs.stringUtf8(AppFacts.ICON * AppFacts.ICON).decode(buf)),
                    ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.VAR_INT.decode(buf)));

    public AppCard {
        title = TextBounds.clip(title, AppFacts.MOST_TITLE);
        maker = TextBounds.clip(maker, AppFacts.MOST_MAKER);
        about = TextBounds.clip(about, AppFacts.MOST_ABOUT);
        icon = List.copyOf(icon);
    }

    /** The card of {@code app}, weighing {@code chars}, on {@code installs} portables. */
    public static AppCard of(final AppPackage app, final int chars, final int installs) {
        final AppFacts facts = app.facts();
        return new AppCard(app.id(), facts.title(), facts.maker(), facts.version(), facts.game(), facts.about(),
                facts.colour(), facts.icon(), chars, installs);
    }

    private static List<String> rows(final String squares) {
        final String all = squares + ".".repeat(Math.max(0, AppFacts.ICON * AppFacts.ICON - squares.length()));
        final String[] rows = new String[AppFacts.ICON];
        for (int n = 0; n < rows.length; n++) {
            rows[n] = all.substring(n * AppFacts.ICON, (n + 1) * AppFacts.ICON);
        }
        return List.of(rows);
    }
}
