/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProgramGlassTest {

    private ProgramGlass glass;

    @BeforeEach
    void open() {
        this.glass = new ProgramGlass();
    }

    @Test
    void keys_waitUntilTheProgramReadsThem() {
        assertFalse(this.glass.wantsKeys(), "a program that prints lines has them typed whole");
        assertFalse(this.glass.hasKey());
        assertTrue(this.glass.wantsKeys(), "asking for one is what has the terminal send them");

        this.glass.pressed('w', false);
        this.glass.pressed(ProgramGlass.ENTER, false);

        assertTrue(this.glass.waiting());
        assertEquals('w', this.glass.takeKey());
        assertEquals(ProgramGlass.ENTER, this.glass.takeKey());
        assertEquals(0, this.glass.takeKey(), "and none is 0");
    }

    @Test
    void keys_pastTheMostThatWaitAreLetGo() {
        for (int i = 0; i < ProgramGlass.MOST_KEYS + 10; i++) {
            this.glass.pressed('a', false);
        }
        int read = 0;
        while (this.glass.takeKey() != 0) {
            read++;
        }

        assertEquals(ProgramGlass.MOST_KEYS, read);
    }

    @Test
    void pressed_writesALineOnTheGlassWhileTheProgramReadsOne() {
        this.glass.takeOver(new ProgramConsole());
        for (final char letter : "yez".toCharArray()) {
            assertNull(this.glass.pressed(letter, true));
        }
        this.glass.pressed(ProgramGlass.BACKSPACE, true);
        this.glass.pressed('s', true);

        assertTrue(this.glass.screen().rows().getFirst().startsWith("yes "), this.glass.screen().rows().getFirst());
        assertEquals("yes", this.glass.pressed(ProgramGlass.ENTER, true));
        assertFalse(this.glass.waiting(), "none of them is a key to read as well");
    }

    @Test
    void takeOver_beginsWithWhatTheProgramPrinted() {
        final ProgramConsole console = new ProgramConsole();
        console.write("Loading");

        final SystemScreen screen = this.glass.takeOver(console);

        assertTrue(screen.rows().getFirst().startsWith("Loading"), screen.rows().getFirst());
        assertTrue(this.glass.drawing());
    }

    @Test
    void shot_putsBackTheGlassAsItWas() {
        final SystemScreen screen = this.glass.takeOver(new ProgramConsole());
        screen.colour(true, "#12AB34");
        screen.cursor(10, 4);
        screen.write("X");
        this.glass.pressed('q', false);

        final ProgramGlass again = new ProgramGlass();
        again.restore(this.glass.shot());

        assertEquals(this.glass.shot(), again.shot());
        assertEquals("#12AB34", again.screen().called(true));
        assertEquals('q', again.takeKey());
        assertTrue(ProgramGlass.Shot.NONE.empty() && new ProgramGlass().shot().empty());
    }
}
