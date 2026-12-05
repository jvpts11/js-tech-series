/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.vm.program.InputSent;
import java.util.HashMap;
import java.util.Map;

/**
 * Where the machine reaches a kernel the player wrote in the new Σ (computers/docs/design/player-systems.md): the
 * calls its kernel library answers for it, and the codes the keyboard sends to its port.
 *
 * <p>The keyboard speaks as a PC's does: each key a code when it goes down and the same code with its top bit set
 * when it comes up, a capital letter or a sign written with Shift wrapped in Shift's own two codes. The kernel's
 * keyboard driver reads them at port 0x60 and turns them back into characters with its own map.
 */
public final class KernelHooks {

    /** The kernel's calls the machine makes: a slice's end, a key at the port, and a program's system call. */
    public static final String ON_SLICE = "OnSlice";
    public static final String ON_KEY = "OnKey";
    public static final String ON_SYSCALL = "OnSyscall";
    /** How many values a system call carries: its number, then three. */
    public static final int SYSCALL_VALUES = 4;
    /** What a system call no kernel answers gets back, negated, as a real kernel's missing call does. */
    public static final int ENOSYS = 38;
    /** The most instructions a kernel spends answering one system call, out of its own credits. */
    public static final int SYSCALL_BUDGET = 4_096;
    /** The ports of the machine's hardware, as the kernel library names them. */
    public static final int PORT_TIMER = 0x40;
    public static final int PORT_KEYBOARD = 0x60;
    public static final int PORT_KEYBOARD_STATUS = 0x64;
    public static final int PORT_SCREEN = 0xE9;
    /** What a port with nothing behind it reads, as an empty bus does. */
    public static final int NOTHING = 0xFF;

    /* The codes of the keys, and of the Shift key going down and coming up. */
    private static final int SHIFT = 0x2A;
    private static final int RELEASED = 0x80;
    private static final int ENTER = 0x1C;
    private static final int BACKSPACE = 0x0E;
    private static final int TAB = 0x0F;
    private static final int ESCAPE = 0x01;
    /* The machine's own key numbers for the keys that are not characters. */
    private static final int KEY_ENTER = 257;
    private static final int KEY_BACKSPACE = 259;
    private static final int KEY_TAB = 258;
    private static final int KEY_ESCAPE = 256;
    /* Each row of the keyboard: its first key's code, its keys plain, and its keys with Shift. */
    private static final Map<Character, Integer> PLAIN = new HashMap<>();
    private static final Map<Character, Integer> SHIFTED = new HashMap<>();

    static {
        row(0x02, "1234567890-=", "!@#$%^&*()_+");
        row(0x10, "qwertyuiop[]", "QWERTYUIOP{}");
        row(0x1E, "asdfghjkl;'`", "ASDFGHJKL:\"~");
        row(0x2B, "\\zxcvbnm,./", "|ZXCVBNM<>?");
        PLAIN.put(' ', 0x39);
    }

    private KernelHooks() {
    }

    /**
     * The codes the keyboard sends for what came from the monitor, down and up, or none for what is no key a PC's
     * keyboard has.
     */
    public static int[] codesOf(final InputSent sent) {
        if (InputSent.KEY.equals(sent.kind())) {
            final int code = switch (sent.key()) {
                case KEY_ENTER -> ENTER;
                case KEY_BACKSPACE -> BACKSPACE;
                case KEY_TAB -> TAB;
                case KEY_ESCAPE -> ESCAPE;
                default -> 0;
            };
            return code == 0 ? new int[0] : new int[] {code, code | RELEASED};
        }
        if (!InputSent.CHAR.equals(sent.kind()) || sent.character().length() != 1) {
            return new int[0];
        }
        final char c = sent.character().charAt(0);
        final Integer plain = PLAIN.get(c);
        if (plain != null) {
            return new int[] {plain, plain | RELEASED};
        }
        final Integer shifted = SHIFTED.get(c);
        return shifted == null ? new int[0]
                : new int[] {SHIFT, shifted, shifted | RELEASED, SHIFT | RELEASED};
    }

    private static void row(final int first, final String plain, final String shifted) {
        for (int i = 0; i < plain.length(); i++) {
            PLAIN.put(plain.charAt(i), first + i);
            SHIFTED.put(shifted.charAt(i), first + i);
        }
    }
}
