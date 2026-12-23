/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.fs;

import dev.jstech.computers.api.machine.FileKindDef;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * The kinds of file other mods bring (computers/docs/design/api.md), by their extensions. A disk keeps such a file as
 * the text it is under the name it was given ({@link FileType#OTHER}); what is known of its kind is only what is shown
 * of it and what opens it.
 */
public final class BroughtFileKinds {

    private static final Map<String, FileKindDef> BY_EXTENSION = new HashMap<>();

    private BroughtFileKinds() {
    }

    /**
     * Declares one, while the game loads.
     *
     * @throws IllegalStateException when the computers, or another mod, know the extension already
     */
    public static void declare(final FileKindDef kind) {
        if (FileType.fromExtension(kind.extension()).isPresent()
                || BY_EXTENSION.putIfAbsent(kind.extension(), kind) != null) {
            throw new IllegalStateException("the kind of file ." + kind.extension() + " is known already");
        }
    }

    /** The kind files of that extension are, or null when no mod brought one. */
    @Nullable
    public static FileKindDef of(@Nullable final String extension) {
        return extension == null ? null : BY_EXTENSION.get(extension.toLowerCase(Locale.ROOT));
    }

    /** The programs its mod opens files of that extension with, the best first, by the paths of their ids. */
    static List<String> openersOf(final String extension) {
        final FileKindDef kind = of(extension);
        return kind == null ? List.of() : kind.opensWith().stream().map(ResourceLocation::getPath).toList();
    }
}
