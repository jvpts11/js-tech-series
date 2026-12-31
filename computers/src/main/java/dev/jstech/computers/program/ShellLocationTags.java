/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.Nullable;

/** Where the shells of a machine's terminal windows stand, written down with its world. */
final class ShellLocationTags {

    private static final String SHELLS = "Shells";
    private static final String TERMINAL = "Terminal";
    private static final String DRIVE = "Drive";
    private static final String DIR = "Dir";
    private static final String MEGASHELL = "Megashell";
    private static final String UNDER_CMD = "UnderCmd";
    private static final String NIX = "Nix";
    private static final String PROGRAMS = "Programs";

    private ShellLocationTags() {
    }

    /** Writes down where the shells of {@code terminals} stand. */
    static void save(final ShellLocations locations, final Collection<Integer> terminals, final CompoundTag tag) {
        final ListTag out = new ListTag();
        for (final ShellLocations.Kept one : locations.kept(terminals)) {
            final CompoundTag shell = new CompoundTag();
            shell.putInt(TERMINAL, one.terminal());
            if (one.spot() != null) {
                shell.putString(DRIVE, String.valueOf(one.spot().drive()));
                shell.putString(DIR, one.spot().dir());
            }
            if (one.megashell() != null) {
                shell.putBoolean(MEGASHELL, one.megashell());
            }
            if (one.underCmd() != null) {
                shell.putBoolean(UNDER_CMD, one.underCmd());
            }
            final ListTag nix = new ListTag();
            for (final List<String> brought : one.nixShells()) {
                final CompoundTag each = new CompoundTag();
                final ListTag programs = new ListTag();
                brought.forEach(program -> programs.add(StringTag.valueOf(program)));
                each.put(PROGRAMS, programs);
                nix.add(each);
            }
            if (!nix.isEmpty()) {
                shell.put(NIX, nix);
            }
            out.add(shell);
        }
        if (!out.isEmpty()) {
            tag.put(SHELLS, out);
        }
    }

    /** Puts back what {@link #save} wrote. */
    static void load(final ShellLocations locations, final CompoundTag tag) {
        for (final Tag each : tag.getList(SHELLS, Tag.TAG_COMPOUND)) {
            final CompoundTag shell = (CompoundTag) each;
            final String drive = shell.getString(DRIVE);
            final List<List<String>> nix = new ArrayList<>();
            for (final Tag one : shell.getList(NIX, Tag.TAG_COMPOUND)) {
                final List<String> brought = new ArrayList<>();
                ((CompoundTag) one).getList(PROGRAMS, Tag.TAG_STRING)
                        .forEach(program -> brought.add(program.getAsString()));
                nix.add(brought);
            }
            locations.restore(new ShellLocations.Kept(shell.getInt(TERMINAL),
                    drive.isEmpty() ? null : new ShellLocations.Spot(drive.charAt(0), shell.getString(DIR)),
                    flag(shell, MEGASHELL), flag(shell, UNDER_CMD), nix));
        }
    }

    @Nullable
    private static Boolean flag(final CompoundTag shell, final String name) {
        return shell.contains(name) ? shell.getBoolean(name) : null;
    }
}
