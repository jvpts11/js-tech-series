/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import com.mojang.serialization.Codec;
import dev.jstech.computers.JsComputers;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

/**
 * The programs that go by another id than the one they were saved under: what a disc carries and what a disk has
 * installed say the new one from the moment they are read, so neither is left with a program there is no more.
 */
public final class RenamedPrograms {

    /** A program's id as a save keeps it, read as the one it goes by today. */
    public static final Codec<ResourceLocation> CODEC = ResourceLocation.CODEC.xmap(RenamedPrograms::today, id -> id);

    /* The Mirror was a service of the Mainframe before it was a server; Quince's browser had another's name. */
    private static final Map<String, String> TODAY = Map.of(
            id("mirror"), id("mirror_server"),
            id("expedition"), id("safaro"));

    private RenamedPrograms() {
    }

    /** The id the program saved as {@code id} goes by today: its own, for one never renamed. */
    public static ResourceLocation today(final ResourceLocation id) {
        final String now = TODAY.get(id.toString());
        return now == null ? id : ResourceLocation.parse(now);
    }

    /** The same, of an id written as text. */
    public static String today(final String id) {
        return TODAY.getOrDefault(id, id);
    }

    private static String id(final String path) {
        return JsComputers.MODID + ":" + path;
    }
}
