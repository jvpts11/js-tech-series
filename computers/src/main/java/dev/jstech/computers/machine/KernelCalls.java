/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.os.player.SystemRun;
import dev.jstech.computers.vm.program.Halt;
import dev.jstech.computers.vm.program.Numbers;
import dev.jstech.computers.vm.system.MemberId;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Map;

/**
 * The machine's hardware, as the parts of a system of the player's own reach it from the new Σ with {@code use
 * kernel;} (computers/docs/design/player-systems.md): its ports, the tty its keyboard types into, what it has of
 * memory, disk and network, the programs it runs, and a program's calls into its kernel.
 *
 * <p>A port with nothing behind it reads 0xFF and takes what is written to it without a word, as a real bus does.
 */
@TextHolder
final class KernelCalls {

    private static final String INT = "int";
    private static final String STRING = "string";
    private static final String HARDWARE = "Hardware";
    /** The character a backspace is, which takes the last one typed back. */
    private static final char BACKSPACE = 8;
    private static final TextKey ONLY_A_SYSTEM = TextKey.of("jsc.service.kernel.only_a_system",
            "%s answers only on a machine running a system a player wrote");
    private static final TextKey NOT_STARTED = TextKey.of("jsc.service.kernel.not_started", "%s could not be started");

    private KernelCalls() {
    }

    static void bind(final Map<MemberId, MachineCalls.Binding<?>> bindings) {
        hardware(bindings, "In", (system, call, target, arguments, line) ->
                in(run(system, "inb", line), system, number(arguments, 0)), INT);
        hardware(bindings, "Out", (system, call, target, arguments, line) -> {
            out(run(system, "outb", line), number(arguments, 0), number(arguments, 1));
            return null;
        }, INT, INT);
        hardware(bindings, "TtyPush", (system, call, target, arguments, line) -> {
            tty(run(system, "tty_push", line), system, (char) Numbers.toInt(arguments[0]));
            return null;
        }, "char");
        hardware(bindings, "MemoryKb", (system, call, target, arguments, line) -> system.memoryKb());
        hardware(bindings, "DiskMb", (system, call, target, arguments, line) -> system.diskSizeMb());
        hardware(bindings, "DiskLabel", (system, call, target, arguments, line) -> system.diskLabel());
        hardware(bindings, "NetName", (system, call, target, arguments, line) -> system.networkName());
        hardware(bindings, "TaskCount", (system, call, target, arguments, line) -> system.tasks().size());
        hardware(bindings, "TaskPid", (system, call, target, arguments, line) -> {
            final List<Integer> tasks = system.tasks();
            final int at = number(arguments, 0);
            return at >= 0 && at < tasks.size() ? tasks.get(at) : 0;
        }, INT);
        hardware(bindings, "Spawn", (system, call, target, arguments, line) -> {
            run(system, "spawn", line);
            final int pid = system.spawn(String.valueOf(arguments[0]));
            if (pid == 0) {
                call.failed(NOT_STARTED.with(String.valueOf(arguments[0])).english());
            }
            return pid;
        }, STRING);
        hardware(bindings, "Focus", (system, call, target, arguments, line) -> {
            run(system, "focus", line);
            system.focus(number(arguments, 0));
            return null;
        }, INT);
        hardware(bindings, "Syscall", (system, call, target, arguments, line) -> system.syscall(number(arguments, 0),
                number(arguments, 1), number(arguments, 2), number(arguments, 3)), INT, INT, INT, INT);
        // How far the kernel has come up, which the bar of the machine's coming-up page shows.
        hardware(bindings, "BootProgress", (system, call, target, arguments, line) -> {
            run(system, "boot_progress", line).progress(number(arguments, 0));
            return null;
        }, INT);
        // The kernel is up once its kmain returns: the machine shows its screen, and starts what it registered.
        hardware(bindings, "BootDone", (system, call, target, arguments, line) -> {
            run(system, "boot_done", line).finish();
            return null;
        });
    }

    /* What a port reads: the keyboard's next code and whether one waits, the timer's ticks, or an empty bus. */
    private static int in(final SystemRun run, final PlayerSystemService system, final int port) {
        return switch (port) {
            case KernelHooks.PORT_KEYBOARD -> run.takeKey();
            case KernelHooks.PORT_KEYBOARD_STATUS -> run.hasKey() ? 1 : 0;
            case KernelHooks.PORT_TIMER -> (int) system.ticks();
            default -> KernelHooks.NOTHING;
        };
    }

    /* What a port does with a value written to it: the screen's port writes it as a character. */
    private static void out(final SystemRun run, final int port, final int value) {
        if (port != KernelHooks.PORT_SCREEN) {
            return;
        }
        if (value == BACKSPACE) {
            run.screen().backspace();
        } else {
            run.screen().write(String.valueOf((char) value));
        }
        run.screenChanged();
    }

    /*
     * A character typed into the system's tty: shown on its screen, a backspace taking the last one back, and the
     * line handed to the program the input goes to when it ends.
     */
    private static void tty(final SystemRun run, final PlayerSystemService system, final char c) {
        if (c == 0) {
            return;
        }
        if (c == BACKSPACE) {
            if (run.untype()) {
                run.screen().backspace();
                run.screenChanged();
            }
            return;
        }
        run.screen().write(String.valueOf(c));
        run.screenChanged();
        if (c == '\n') {
            system.lineTyped(run.takeLine());
        } else {
            run.type(String.valueOf(c));
        }
    }

    /* The system's run, for a call that answers only on a machine running a player's system. */
    private static SystemRun run(final PlayerSystemService system, final String asked, final int line) {
        final SystemRun run = system.run();
        if (run == null) {
            throw new Halt(Halt.Reason.REFUSED, line, ONLY_A_SYSTEM.with(asked));
        }
        return run;
    }

    private static int number(final Object[] arguments, final int at) {
        return at < arguments.length ? Numbers.toInt(arguments[at]) : 0;
    }

    private static void hardware(final Map<MemberId, MachineCalls.Binding<?>> bindings, final String name,
                                 final MachineCalls.IServiceFunction<PlayerSystemService> function,
                                 final String... parameters) {
        MachineCalls.bind(bindings, MachineServices::system, HARDWARE, name, function, parameters);
    }
}
