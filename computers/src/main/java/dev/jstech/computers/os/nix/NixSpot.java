/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.nix;

/**
 * A place in one of a machine's .nix files, which is what an error points at.
 *
 * @param file   the file's own name, as it stands in {@code /etc/nixos}
 * @param line   its line, from 1
 * @param column where on it, from 1
 * @param length how many letters of it
 */
public record NixSpot(String file, int line, int column, int length) {

    /** The same place, as long as from it to the end of {@code last}, which is on the same line. */
    NixSpot upTo(final NixSpot last) {
        return last.line == line && last.column >= column
                ? new NixSpot(file, line, column, last.column + last.length - column) : this;
    }

    /** The same place, that many letters of it. */
    NixSpot first(final int letters) {
        return new NixSpot(file, line, column, letters);
    }
}
