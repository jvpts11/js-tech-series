/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.machine;

import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * A kind of file a mod brings, known by its extension: what every listing calls it, its icon, and the programs a
 * double click opens it with. What is in it is text, as in any file a program writes, and the mod's own to read.
 *
 * @param extension its extension, in lowercase and without the dot, one the computers do not know already
 * @param name      what a listing calls it: "Reactor drawing"
 * @param icon      where its icon is, in the mod's own files: {@code mymod:drawing} is drawn from
 *                  {@code textures/gui/file/drawing/<desktop>.png} of {@code mymod}; null for a plain page
 * @param opensWith the programs that open it, the best first, by their ids
 */
public record FileKindDef(String extension, TextKey name, @Nullable ResourceLocation icon,
                          List<ResourceLocation> opensWith) {

    private static final Pattern EXTENSION = Pattern.compile("[a-z0-9_]{1,8}");

    public FileKindDef {
        Objects.requireNonNull(name, "name");
        opensWith = List.copyOf(opensWith);
        if (!EXTENSION.matcher(extension).matches()) {
            throw new IllegalArgumentException("not an extension of up to eight letters and digits: " + extension);
        }
    }
}
