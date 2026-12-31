/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.writing;

import dev.jstech.core.id.IStableName;

/** Which letters words are written in: the game's own, or its thin ones, each called what the system calls it. */
public enum TextFace implements IStableName {
    SANS("sans", "Geneva", "Lucida Grande"),
    MONO("mono", "Monaco", "Menlo");

    private final String name;
    private final String classicName;
    private final String laterName;

    TextFace(final String name, final String classicName, final String laterName) {
        this.name = name;
        this.classicName = classicName;
        this.laterName = laterName;
    }

    /** What SimpleText lists it as, and what a file it saves names it. */
    public String classicName() {
        return this.classicName;
    }

    /** What TextPad lists it as. */
    public String laterName() {
        return this.laterName;
    }

    @Override
    public String serializedName() {
        return this.name;
    }
}
