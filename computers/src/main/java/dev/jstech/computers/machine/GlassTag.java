/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.vm.program.ProgramGlass;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

/**
 * The keys a program reads and the glass it draws on, as they are saved with it ({@link SnapshotTag}). Most programs
 * have neither, and nothing of them is written.
 */
final class GlassTag {

    private static final String READS_KEYS = "reads_keys";
    private static final String KEYS = "keys";
    private static final String ROWS = "rows";
    private static final String FORE = "fore";
    private static final String BACK = "back";
    private static final String CURSOR = "cursor";
    private static final String COLOURS = "colours";
    private static final String HIDDEN = "hidden";
    private static final String TYPING = "typing";

    private GlassTag() {
    }

    static CompoundTag write(final ProgramGlass.Shot shot) {
        final CompoundTag tag = new CompoundTag();
        tag.putBoolean(READS_KEYS, shot.readsKeys());
        tag.putIntArray(KEYS, shot.keys());
        if (!shot.rows().isEmpty()) {
            final ListTag rows = new ListTag();
            shot.rows().forEach(row -> rows.add(StringTag.valueOf(row)));
            tag.put(ROWS, rows);
            tag.putIntArray(FORE, shot.foregrounds());
            tag.putIntArray(BACK, shot.backgrounds());
            tag.putIntArray(CURSOR, shot.cursor());
            tag.putIntArray(COLOURS, shot.colours());
            tag.putBoolean(HIDDEN, !shot.cursorShown());
            tag.putString(TYPING, shot.typing());
        }
        return tag;
    }

    static ProgramGlass.Shot read(final CompoundTag tag) {
        final List<String> rows = new ArrayList<>();
        for (final Tag row : tag.getList(ROWS, Tag.TAG_STRING)) {
            rows.add(row.getAsString());
        }
        return new ProgramGlass.Shot(tag.getBoolean(READS_KEYS),
                Arrays.stream(tag.getIntArray(KEYS)).boxed().toList(), rows, tag.getIntArray(FORE),
                tag.getIntArray(BACK), tag.getIntArray(CURSOR), tag.getIntArray(COLOURS), !tag.getBoolean(HIDDEN),
                tag.getString(TYPING));
    }
}
