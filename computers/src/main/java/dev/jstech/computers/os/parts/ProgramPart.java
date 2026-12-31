/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.parts;

import dev.jstech.core.text.TextKey;
import java.util.List;

/**
 * One part of a large program, as its setup lists it: what it is called, what it is for, what it takes on the disk,
 * and whether the program can go without it (computers/docs/design/programs.md).
 *
 * @param id        what the program knows the part by, never shown
 * @param name      what the setup calls it
 * @param about     what the player gets with it, and goes without when it is left out
 * @param sizeKb    what it takes on the disk; none for one that only holds others under it, and for one that is a
 *                  program of its own, which takes its own room
 * @param required  whether the program does not run without it, so it cannot be left out
 * @param byDefault whether a setup nobody asked about parts puts it in
 * @param parent    the part it stands under and goes with, or empty for one of the first level
 * @param program   the program of its own this part brings with it, or empty
 * @param files     the files it puts in the program's folder, for the setup to name while it copies
 */
public record ProgramPart(String id, TextKey name, TextKey about, int sizeKb, boolean required, boolean byDefault,
                          String parent, String program, List<String> files) {

    public ProgramPart {
        files = List.copyOf(files);
    }

    /** A part the program does not run without. */
    static ProgramPart needed(final String id, final TextKey name, final TextKey about, final int sizeKb,
                              final String... files) {
        return new ProgramPart(id, name, about, sizeKb, true, true, "", "", List.of(files));
    }

    /** A part that goes in unless it is left out. */
    static ProgramPart usual(final String id, final TextKey name, final TextKey about, final int sizeKb,
                             final String... files) {
        return new ProgramPart(id, name, about, sizeKb, false, true, "", "", List.of(files));
    }

    /** A part that stays out unless it is asked for. */
    static ProgramPart extra(final String id, final TextKey name, final TextKey about, final int sizeKb,
                             final String... files) {
        return new ProgramPart(id, name, about, sizeKb, false, false, "", "", List.of(files));
    }

    /** The same part, standing under another. */
    ProgramPart under(final String above) {
        return new ProgramPart(this.id, this.name, this.about, this.sizeKb, this.required, this.byDefault, above,
                this.program, this.files);
    }

    /** The same part, bringing that program with it. */
    ProgramPart bringing(final String programId) {
        return new ProgramPart(this.id, this.name, this.about, this.sizeKb, this.required, this.byDefault, this.parent,
                programId, this.files);
    }

    /** Whether it is a program of its own. */
    public boolean bringsProgram() {
        return !this.program.isEmpty();
    }
}
