/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.supercomputer;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextCodecs;

/**
 * A text in a cell of an answer's row, so the window says it in its reader's language: an event's name, an alert, why
 * a job was not taken.
 */
public final class AnswerText {

    private static final String CELL = "|";
    private static final String NONE = "\"\"";

    private AnswerText() {
    }

    /** {@code text} as a cell holds it: in JSON, without the bar that parts the cells. */
    public static String cell(final Text text) {
        return TextCodecs.CODEC.encodeStart(JsonOps.INSTANCE, text).result().map(JsonElement::toString).orElse(NONE)
                .replace(CELL, "/");
    }

    /** The text a cell holds; empty for a cell that holds none. */
    public static Text read(final String cell) {
        if (cell.isEmpty()) {
            return Text.EMPTY;
        }
        try {
            return TextCodecs.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(cell)).result().orElse(Text.EMPTY);
        } catch (final JsonParseException notText) {
            return Text.EMPTY;
        }
    }
}
