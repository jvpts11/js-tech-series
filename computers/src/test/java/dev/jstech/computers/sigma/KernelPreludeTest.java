/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.vm.listing.AsmProgram;
import java.util.List;
import org.junit.jupiter.api.Test;

class KernelPreludeTest {

    private static final String KERNEL = """
            use kernel;

            void kmain(void) {
                mm_init();
                irq_install(IRQ_TIMER, timer_irq);
                irq_install(IRQ_KEYBOARD, kbd_irq);
            }

            void mm_init(void) {
            }

            void timer_irq(void) {
                schedule();
            }

            void kbd_irq(void) {
                int code = inb(PORT_KBD_DATA);
                if (code & 0x80)
                    return;
                tty_push((char) code);
            }

            struct task {
                int pid;
                int state;
                int priority;
                struct context ctx;
            };

            static struct task tasks[64];
            static int current = 0;

            void schedule(void) {
                int next = current;
                for (int i = 1; i <= 64; i++) {
                    int k = (current + i) % 64;
                    if (tasks[k].state == READY) { next = k; break; }
                }
                if (next != current) {
                    save_context(&tasks[current].ctx);
                    current = next;
                    load_context(&tasks[current].ctx);
                }
            }

            typedef int (*syscall_fn)(int a, int b, int c);

            static syscall_fn table[32] = {
                [SYS_EXIT] = sys_exit,
            };

            int sys_exit(int a, int b, int c) { return 0; }

            int syscall(int n, int a, int b, int c) {
                if (n < 0 || n >= 32 || table[n] == 0)
                    return -ENOSYS;
                return table[n](a, b, c);
            }
            """;

    @Test
    void with_addsTheLibraryOnlyWhenAFileUsesTheKernel() {
        final List<SourceFile> plain = List.of(new SourceFile("tool.sg", "use standard;\n"));
        assertEquals(plain, KernelPrelude.with(plain));
        final List<SourceFile> kernel = KernelPrelude.with(List.of(new SourceFile("main.sg", KERNEL)));
        assertEquals(2, kernel.size());
        assertEquals(KernelPrelude.FILE, kernel.get(1).name());
    }

    @Test
    void with_givesTheMachinesCallsOnlyToAKernel() {
        final String forAProgram = KernelPrelude.with(List.of(new SourceFile("crt0.sg",
                "use kernel;\nint write_char(int c) { return sys(SYS_WRITE, 1, c, 1); }\n"))).get(1).text();
        assertFalse(forAProgram.contains("on_boot"), forAProgram);
        final String forAKernel = KernelPrelude.with(List.of(new SourceFile("main.sg", KERNEL))).get(1).text();
        assertTrue(forAKernel.contains("on_boot") && forAKernel.contains("on_slice"), forAKernel);
    }

    @Test
    void kernel_isASystemTheMachineBoots() {
        final SigmaCompiler.Result built = SigmaCompiler.compile(List.of(new SourceFile("main.sg", KERNEL)),
                AsmProgram.DEFAULT_ISA, LanguageLevel.SIGMA);
        assertTrue(built.ok(), () -> String.join("\n", built.lines()));
        for (final String hook : List.of("OnBoot", "OnSlice", "OnKey", "OnSyscall")) {
            assertTrue(built.assembly().contains(hook), () -> hook + " is missing from:\n" + built.assembly());
        }
    }

    @Test
    void programOfTheSystem_reachesTheKernelWithSys() {
        final SigmaCompiler.Result checked = SigmaCompiler.checked(List.of(new SourceFile("crt0.sg",
                "use kernel;\nint write_char(int c) { return sys(SYS_WRITE, 1, c, 1); }\n")));
        assertTrue(DiagnosticBag.noErrors(checked.diagnostics()), () -> String.join("\n", checked.lines()));
    }

    @Test
    void systemCalls_areTheTwentyFourAKernelAnswers() {
        assertEquals(24, KernelPrelude.SYSTEM_CALLS.size());
        assertEquals("SYS_WRITE", KernelPrelude.SYSTEM_CALLS.get(5));
        assertEquals("SYS_TIME", KernelPrelude.SYSTEM_CALLS.get(17));
    }
}
