/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.system;

/**
 * What a pure function may ask of the program that called it: room on its heap for what it makes, and nothing else.
 *
 * <p>A pure function reads its arguments and gives back an answer. The one thing it may do beyond that is make
 * something (a piece of text, a list), which has to go on the calling program's heap and weigh there what it weighs.
 */
public interface IPureContext {

    /** A fresh piece of text on the program's heap. */
    String text(String value, int line);

    /** Puts something the call made on the program's heap, weighing {@code bytes}, and gives it back. */
    <T> T allocate(T value, long bytes, int line);

    /** Changes what something already on the heap weighs, as a collection does when it grows or shrinks. */
    void resize(Object value, long bytes, int line);

    /**
     * Stops the program, as a heap with no room does, when a text of {@code characters} letters would not fit on it
     * now: asked before such a text is built, so a text too big for the program is never made at all.
     */
    void fitsText(long characters, int line);

    /**
     * Charges the program for work that grows with what it was given: {@code looks} letters read, or as much done on
     * something else. A call that only ever does the same small work asks nothing. One call that would do more than any
     * call may stops the program, so it is asked before the work rather than after.
     */
    void worked(long looks, int line);
}
