/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.unify;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * The copies a modpack takes out of the game, as its list is written: each copy's id with the id of the item its id
 * leads to from then on. With no game types, so a unit test reads and writes one.
 *
 * @param removed each copy, by id, and the item that takes its place
 * @param faults  the lines left out, each with why, for the log
 */
public record RemovalList(Map<String, String> removed, List<String> faults) {

    /** A list that takes nothing out. */
    public static final RemovalList NONE = new RemovalList(Map.of(), List.of());

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final String REMOVED = "removed";
    private static final String ABOUT = "about";
    /** What the file says of itself, at its top, for whoever opens it. */
    private static final String[] WORDS = {
        "Items taken out of the game: each one's id, and the id it leads to from then on, in every world, chest and recipe.",
        "Read once, as the game starts. The server and every player need the same list.",
        "Written by the studio, on its Recipes tab. An item taken off the list comes back; what became another stays it."
    };

    public RemovalList {
        removed = Map.copyOf(removed);
        faults = List.copyOf(faults);
    }

    /**
     * Reads a list. A line that names no two items, leads to itself or leads to an item that is taken out too is left
     * out and told in {@link #faults}; one that leads to an item of neither the game nor the Core is as well, since
     * only those are certain to be there.
     */
    public static RemovalList read(final String text) {
        final List<String> faults = new ArrayList<>();
        final Map<String, String> removed = new TreeMap<>();
        try {
            final JsonElement whole = JsonParser.parseString(text);
            if (!whole.isJsonObject() || !(whole.getAsJsonObject().get(REMOVED) instanceof JsonObject list)) {
                return new RemovalList(Map.of(), List.of("it has no \"" + REMOVED + "\""));
            }
            for (final Map.Entry<String, JsonElement> line : list.entrySet()) {
                final String to = line.getValue().isJsonPrimitive() ? line.getValue().getAsString() : "";
                final String fault = fault(line.getKey(), to, list);
                if (fault.isEmpty()) {
                    removed.put(line.getKey(), to);
                } else {
                    faults.add(line.getKey() + ": " + fault);
                }
            }
        } catch (final JsonParseException | IllegalStateException unreadable) {
            return new RemovalList(Map.of(), List.of("it cannot be read: " + unreadable.getMessage()));
        }
        return new RemovalList(removed, faults);
    }

    /** The list as its file. */
    public String write() {
        final JsonObject whole = new JsonObject();
        for (int i = 0; i < WORDS.length; i++) {
            whole.addProperty(ABOUT + (i == 0 ? "" : "_" + (i + 1)), WORDS[i]);
        }
        final JsonObject list = new JsonObject();
        new TreeMap<>(this.removed).forEach(list::addProperty);
        whole.add(REMOVED, list);
        return GSON.toJson(whole) + "\n";
    }

    /** This list with those copies on it as well. */
    public RemovalList with(final Map<String, String> more) {
        final Map<String, String> all = new TreeMap<>(this.removed);
        all.putAll(more);
        return new RemovalList(all, List.of());
    }

    /** Whether an item of that id may stand for one taken out: the game's own or the Core's. */
    public static boolean mayStand(final String id) {
        return id.startsWith("minecraft:") || id.startsWith("jscore:");
    }

    private static String fault(final String from, final String to, final JsonObject list) {
        if (from.indexOf(':') < 1 || to.indexOf(':') < 1) {
            return "both sides are written as mod:item";
        }
        if (mayStand(from)) {
            return "an item of the game or of the Core is not taken out";
        }
        if (!mayStand(to)) {
            return "it leads to " + to + ", which is neither the game's nor the Core's";
        }
        return list.has(to) ? "it leads to " + to + ", which is taken out too" : "";
    }
}
