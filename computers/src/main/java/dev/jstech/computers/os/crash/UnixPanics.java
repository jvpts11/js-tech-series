/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.crash;

import java.util.ArrayList;
import java.util.List;

/**
 * The console pages of the Unixes that came with the Nitrogen (computers/docs/design/operating-systems.md): Solarix's
 * {@code panic[cpu0]} with its trap and its dump, NetBSD's panic with the debugger's trace, PK-UX's System Panic with
 * its stack trace and dump. Each in its kernel's own words, which are logs in every language.
 */
final class UnixPanics {

    private UnixPanics() {
    }

    /** The line Solarix logs for a process it ended for want of memory. */
    static String solarixKill(final CrashPages.Victim victim) {
        return "WARNING: Sorry, no swap space to grow stack for pid " + victim.pid() + " (" + victim.name()
                + "): process killed";
    }

    /** The line NetBSD logs for a process it killed for want of memory. */
    static String netBsdKill(final CrashPages.Victim victim) {
        return "UVM: pid " + victim.pid() + " (" + victim.name() + "), uid 0 killed: out of swap";
    }

    /** The line PK-UX logs for a process it killed for want of memory. */
    static String pkUxKill(final CrashPages.Victim victim) {
        return "vmunix: pid " + victim.pid() + " (" + victim.name() + ") killed: swap space exhausted";
    }

    /** Solarix going down: the cause, panic[cpu0] with the thread, the trap's registers, the dump and the reboot. */
    static List<String> solarix(final CrashCause cause, final CrashPages.Facts facts) {
        final List<String> out = new ArrayList<>();
        final String panic = switch (cause) {
            case HARDWARE -> {
                out.add("WARNING: [AFT0] Uncorrectable Memory Error on CPU0 Data access at TL=0");
                yield "BAD TRAP: type=31 rp=2a1001a3540 addr=0 mmu_fsr=0";
            }
            case THERMAL_TRIP -> {
                out.add("WARNING: Critical temperature on CPU0, system shutting down");
                yield "thermal trip on cpu0";
            }
            case POWER_SUPPLY -> {
                out.add("WARNING: Power supply " + (facts.part().isEmpty() ? "0" : facts.part()) + " failed");
                yield "power supply failure";
            }
            case UNSTABLE_POWER -> {
                out.add("WARNING: AC input unstable on power supply 0");
                yield "unstable power";
            }
            case INIT_KILLED -> {
                out.add(facts.typed());
                yield "init died (signal " + facts.signal() + ")";
            }
            case MEMORY -> {
                for (final CrashPages.Victim victim : facts.killed()) {
                    out.add(solarixKill(victim));
                }
                yield "kmem_alloc: out of kernel memory";
            }
        };
        out.add("");
        out.add("panic[cpu0]/thread=2a10001fd40: " + panic);
        out.add("");
        out.add("000002a10001f8e0 genunix:vpanic+70 (12a5c28, 2a10001fa48, 0, 0, 0, 0)");
        out.add("000002a10001f990 genunix:panic+24 (12a5c28, 0, 0, 0, 0, 0)");
        out.add("");
        out.add("syncing file systems... done");
        out.add("dumping to /dev/dsk/c0t0d0s1, offset 65536, content: kernel");
        out.add("100% done: " + facts.ramBytes() / 8_192 / 1_024
                + " pages dumped, compression ratio 3.12, dump succeeded");
        out.add("rebooting...");
        return out;
    }

    /** NetBSD going down: the cause, the panic, the debugger's trace and the reboot. */
    static List<String> netBsd(final CrashCause cause, final CrashPages.Facts facts) {
        final List<String> out = new ArrayList<>();
        final String panic = switch (cause) {
            case HARDWARE -> {
                out.add("cpu0: Machine check: bank 4 status 0xbe00000000800400");
                yield "machine check";
            }
            case THERMAL_TRIP -> {
                out.add("coretemp0: critical temperature, shutting down");
                yield "thermal trip";
            }
            case POWER_SUPPLY -> {
                out.add("acpi0: power supply failure (" + facts.part() + ")");
                yield "power supply failure";
            }
            case UNSTABLE_POWER -> {
                out.add("acpiacad0: AC line voltage unstable");
                yield "unstable power";
            }
            case INIT_KILLED -> {
                out.add(facts.typed());
                yield "init died (signal " + facts.signal() + ", exit 0)";
            }
            case MEMORY -> {
                for (final CrashPages.Victim victim : facts.killed()) {
                    out.add(netBsdKill(victim));
                }
                yield "uvm_fault: out of memory";
            }
        };
        out.add("panic: " + panic);
        out.add("cpu0: Begin traceback...");
        out.add("vpanic() at netbsd:vpanic+0x183");
        out.add("panic() at netbsd:panic+0x3c");
        out.add("cpu0: End traceback...");
        out.add("");
        out.add("dumping to dev 0,1 (offset=8, size=" + facts.ramBytes() / 4_096 + "):");
        out.add("dump succeeded");
        out.add("");
        out.add("rebooting...");
        return out;
    }

    /** PK-UX going down: the cause, the System Panic, its stack trace, the dump and the reboot. */
    static List<String> pkUx(final CrashCause cause, final CrashPages.Facts facts) {
        final List<String> out = new ArrayList<>();
        final String panic = switch (cause) {
            case HARDWARE -> {
                out.add("MCA: Machine Check Abort on CPU 0, corrected: no");
                yield "Machine Check Abort";
            }
            case THERMAL_TRIP -> {
                out.add("EMS: Over-temperature condition on cabinet 0, CPU 0");
                yield "System over temperature";
            }
            case POWER_SUPPLY -> {
                out.add("EMS: Power supply failure (" + facts.part() + ")");
                yield "Power supply failure";
            }
            case UNSTABLE_POWER -> {
                out.add("EMS: AC line voltage unstable");
                yield "AC power unstable";
            }
            case INIT_KILLED -> {
                out.add(facts.typed());
                yield "init died";
            }
            case MEMORY -> {
                for (final CrashPages.Victim victim : facts.killed()) {
                    out.add(pkUxKill(victim));
                }
                yield "Out of kernel memory";
            }
        };
        out.add("");
        out.add("System Panic:");
        out.add("panic: " + panic);
        out.add("Stack Trace:");
        out.add("  IP                  Function Name");
        out.add("  0xe000000000a4c5d0  panic+0x410");
        out.add("  0xe000000000b1e6f0  trap+0x2c0");
        out.add("End of Stack Trace");
        out.add("");
        out.add("Dump device table:  (start & size given in 1-Kbyte blocks)");
        out.add("Starting crash dump... " + facts.ramBytes() / 1_048_576 + " MB to /dev/vg00/lvol2");
        out.add("Dump complete.  Rebooting...");
        return out;
    }

    /**
     * NonStop OS losing a processor: the halt and its code, then the word that the backups in the partner took every
     * process over, which is what a Neverstop pair is for, and the processor's reload.
     */
    static List<String> nonStop(final CrashCause cause, final CrashPages.Facts facts) {
        final String why = switch (cause) {
            case HARDWARE -> "memory fault";
            case THERMAL_TRIP -> "processor over temperature";
            case POWER_SUPPLY -> "power supply failure (" + facts.part() + ")";
            case UNSTABLE_POWER -> "power unstable";
            case INIT_KILLED -> "system monitor stopped";
            case MEMORY -> "out of memory";
        };
        final List<String> out = new ArrayList<>();
        out.add("CPU 0 halted: " + why + ".  Halt code %11017");
        out.add("Backups in the partner processor take over as primaries.");
        out.add("");
        out.add("Saving the processor's memory... " + facts.ramBytes() / 1_048_576 + " MB to $SYSTEM.ZSYSDUMP");
        out.add("Reloading CPU 0...");
        return out;
    }
}
