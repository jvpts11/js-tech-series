/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * The kernel library's own source, written in the new Σ, which a program that says {@code use kernel;} is built with
 * (computers/docs/design/player-systems.md).
 *
 * <p>It is the part of a kernel every kernel has: the numbers of the system calls and of the errors, the ports and
 * the interrupts, the table of interrupt handlers, the context a task is switched with, and the four calls the
 * machine makes on the kernel. The machine boots it at {@code kmain}, ends each slice with the timer's interrupt, hands
 * each key to the keyboard's, and asks {@code syscall} for each call a program makes; the kernel's own scheduler
 * chooses the next task with {@code load_context}. What the machine's hardware answers is the library's calls:
 * {@code inb}, {@code outb}, {@code tty_push} and the rest.
 */
public final class KernelPrelude {

    /** The file the kernel library's source is built as, which its messages name. */
    public static final String FILE = "kernel_library.sg";
    /** The most interrupts a kernel installs handlers for. */
    public static final int INTERRUPTS = 16;
    /** The system calls a kernel answers, by their names, in the order of their numbers. */
    public static final List<String> SYSTEM_CALLS = List.of("SYS_EXIT", "SYS_SPAWN", "SYS_OPEN", "SYS_CLOSE",
            "SYS_READ", "SYS_WRITE", "SYS_ALLOC", "SYS_FREE", "SYS_SEEK", "SYS_STAT", "SYS_MKDIR", "SYS_RMDIR",
            "SYS_UNLINK", "SYS_RENAME", "SYS_GETPID", "SYS_KILL", "SYS_SLEEP", "SYS_TIME", "SYS_PIPE", "SYS_DUP",
            "SYS_CHDIR", "SYS_GETCWD", "SYS_IOCTL", "SYS_YIELD");

    /* A line that brings the kernel in, and the start of a kernel. */
    private static final Pattern USES_KERNEL = Pattern.compile("(?m)^\\s*use\\s+kernel\\s*;");
    private static final Pattern STARTS_KERNEL = Pattern.compile("\\bvoid\\s+kmain\\s*\\(");
    private static final String SOURCE = """
            use kernel;

            /* What a task is switched with: the program it is, and where it was. */
            struct context {
                int pid;
                int at;
                long ticks;
            };

            /* A function an interrupt calls. */
            typedef void (*irq_handler)(void);

            /* The interrupts, the ports, and how a task stands. */
            enum { IRQ_TIMER = 0, IRQ_KEYBOARD = 1, IRQ_NET = 11, IRQ_DISK = 14 };
            enum { PORT_TIMER = 0x40, PORT_KBD_DATA = 0x60, PORT_KBD_STATUS = 0x64, PORT_SCREEN = 0xE9 };
            enum { READY, WAITING, ENDED };

            /* The system calls a program makes, by their numbers. */
            enum { %s, SYS_COUNT };

            /* What a call that failed gives back, negated. */
            enum { EPERM = 1, ENOENT = 2, EIO = 5, EBADF = 9, ENOMEM = 12, EACCES = 13, EEXIST = 17,
                   EINVAL = 22, ENOSPC = 28, ENOSYS = 38 };

            static irq_handler irq_table[%d];
            static int ran_last = 0;
            static int run_next = 0;

            /* Makes handler the function interrupt n calls. */
            void irq_install(int n, irq_handler handler) {
                if (n >= 0 && n < %d)
                    irq_table[n] = handler;
            }

            /* Raises interrupt n: its handler runs, when one is installed. */
            void irq_raise(int n) {
                if (n >= 0 && n < %d && irq_table[n] != NULL)
                    irq_table[n]();
            }

            /* Keeps in c the task that ran the slice just ended. */
            void save_context(struct context *c) {
                c->pid = ran_last;
            }

            /* Chooses the task in c to run the next slice. */
            void load_context(struct context *c) {
                run_next = c->pid;
            }
            """;
    /* What the machine calls on a kernel, which only the kernel itself is built with. */
    private static final String HOOKS = """

            /* What the machine calls: the kernel's start, each slice's end, each key, each system call. */
            void on_boot(void) {
                kmain();
                boot_done();
            }

            int on_slice(int ran) {
                ran_last = ran;
                run_next = 0;
                irq_raise(IRQ_TIMER);
                return run_next;
            }

            void on_key(void) {
                irq_raise(IRQ_KEYBOARD);
            }

            int on_syscall(int n, int a, int b, int c) {
                return syscall(n, a, b, c);
            }
            """;

    private KernelPrelude() {
    }

    /**
     * The sources, with the kernel library's own beside them when one of them brings the kernel in: with the calls
     * the machine makes on a kernel when one of them is the kernel itself, which starts at kmain.
     */
    public static List<SourceFile> with(final List<SourceFile> sources) {
        boolean wanted = false;
        boolean kernel = false;
        for (final SourceFile source : sources) {
            if (FILE.equals(source.name())) {
                return sources;
            }
            final boolean sigma = LanguageLevel.ofSource(source.name()) == LanguageLevel.SIGMA;
            wanted |= sigma && USES_KERNEL.matcher(source.text()).find();
            kernel |= sigma && STARTS_KERNEL.matcher(source.text()).find();
        }
        if (!wanted) {
            return sources;
        }
        final List<SourceFile> out = new ArrayList<>(sources);
        out.add(new SourceFile(FILE, source(kernel)));
        return out;
    }

    /** The kernel library's source, as a program is built with it: with the machine's calls for a kernel. */
    public static String source(final boolean kernel) {
        final String common = SOURCE.formatted(String.join(", ", SYSTEM_CALLS), INTERRUPTS, INTERRUPTS, INTERRUPTS);
        return kernel ? common + HOOKS : common;
    }
}
