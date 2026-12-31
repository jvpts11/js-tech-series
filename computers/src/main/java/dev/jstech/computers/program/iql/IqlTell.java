/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

/**
 * A TELL (computers/docs/design/databases.md): words the network says in a room of its Messenger, for whoever has it
 * open or carries a phone, so a job can tell its people what happened. {@code TELL 'The furnace is out of coal'}, or
 * {@code TELL 'Night shift is on' IN 'Factory'} for a room of that name. Pure: no part of the game.
 *
 * @param words what is said
 * @param room  the room's name, or empty for the first room that everybody is in
 */
public record IqlTell(String words, String room) implements IIqlRequest {

    static final String KEYWORD = "TELL";

    static IqlTell parse(final IqlCursor words) {
        words.expect(KEYWORD);
        final String said = words.name(IqlError.WHAT_TO_SAY);
        final String room = words.take("IN") ? words.name(IqlError.A_ROOM) : "";
        words.end();
        return new IqlTell(said, room);
    }
}
