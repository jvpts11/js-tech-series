/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.developer.mcp;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.jstech.core.text.Text;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** The JSON schema of a tool's arguments, written a property at a time. */
public final class McpSchema {

    private final JsonObject properties = new JsonObject();
    private final JsonArray required = new JsonArray();

    private static final String LEAST = "minimum";
    private static final String MOST = "maximum";

    private McpSchema() {
    }

    /** A schema with no arguments yet. */
    public static McpSchema object() {
        return new McpSchema();
    }

    /** A whole number from {@code least} to {@code most}. */
    public McpSchema whole(final String name, final String about, final long least, final long most,
                           final boolean needed) {
        final JsonObject property = property("integer", about);
        property.addProperty(LEAST, least);
        property.addProperty(MOST, most);
        return this.add(name, property, needed);
    }

    /** Words. */
    public McpSchema words(final String name, final String about, final boolean needed) {
        return this.add(name, property("string", about), needed);
    }

    /** One of {@code values}. */
    public McpSchema oneOf(final String name, final String about, final List<String> values, final boolean needed) {
        final JsonObject property = property("string", about);
        final JsonArray allowed = new JsonArray();
        values.forEach(allowed::add);
        property.add("enum", allowed);
        return this.add(name, property, needed);
    }

    /** True or false. */
    public McpSchema flag(final String name, final String about) {
        return this.add(name, property("boolean", about), false);
    }

    /** A place in the world: an object of its whole x, y and z. */
    public McpSchema place(final String name, final String about, final boolean needed) {
        final JsonObject property = property("object", about);
        final JsonObject axes = new JsonObject();
        for (final String axis : List.of("x", "y", "z")) {
            final JsonObject one = new JsonObject();
            one.addProperty("type", "integer");
            axes.add(axis, one);
        }
        property.add("properties", axes);
        final JsonArray all = new JsonArray();
        List.of("x", "y", "z").forEach(all::add);
        property.add("required", all);
        return this.add(name, property, needed);
    }

    /**
     * A point of a block: an object of its x, y and z from 0 to {@code most}, each a number that may have decimals, as
     * a model's coordinates do. None of them is needed by the schema: a face named beside it may give one.
     */
    public McpSchema point(final String name, final String about, final long most, final boolean needed) {
        final JsonObject property = property("object", about);
        final JsonObject axes = new JsonObject();
        for (final String axis : List.of("x", "y", "z")) {
            final JsonObject one = new JsonObject();
            one.addProperty("type", "number");
            one.addProperty(LEAST, 0);
            one.addProperty(MOST, most);
            axes.add(axis, one);
        }
        property.add("properties", axes);
        return this.add(name, property, needed);
    }

    /** The schema. */
    public JsonObject build() {
        final JsonObject out = new JsonObject();
        out.addProperty("type", "object");
        out.add("properties", this.properties.deepCopy());
        if (!this.required.isEmpty()) {
            out.add("required", this.required.deepCopy());
        }
        out.addProperty("additionalProperties", false);
        return out;
    }

    /**
     * What is wrong with the first number of {@code args} that lies outside what {@code schema} says it goes between, a
     * point's coordinates included; empty when every one is inside.
     */
    static Optional<Text> outside(final JsonObject schema, final JsonObject args) {
        if (!(schema.get("properties") instanceof JsonObject properties)) {
            return Optional.empty();
        }
        for (final Map.Entry<String, JsonElement> given : args.entrySet()) {
            if (!(properties.get(given.getKey()) instanceof JsonObject property)) {
                continue;
            }
            if (given.getValue() instanceof JsonObject within) {
                final Optional<Text> inner = outside(property, within);
                if (inner.isPresent()) {
                    return inner;
                }
            } else if (property.has(LEAST) && property.has(MOST) && given.getValue() instanceof JsonPrimitive number
                    && number.isNumber() && (number.getAsDouble() < property.get(LEAST).getAsDouble()
                    || number.getAsDouble() > property.get(MOST).getAsDouble())) {
                return Optional.of(McpWords.OUT_OF_BOUNDS.with(given.getKey(), property.get(LEAST).getAsString(),
                        property.get(MOST).getAsString(), number.getAsString()));
            }
        }
        return Optional.empty();
    }

    private McpSchema add(final String name, final JsonObject property, final boolean needed) {
        this.properties.add(name, property);
        if (needed) {
            this.required.add(name);
        }
        return this;
    }

    private static JsonObject property(final String type, final String about) {
        final JsonObject property = new JsonObject();
        property.addProperty("type", type);
        property.addProperty("description", about);
        return property;
    }
}
