/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.edit.project;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * What a new system written in Σ starts as (computers/docs/design/player-systems.md): its {@code .osproj} and a
 * folder for each part, every one already doing its work, so the first build boots.
 *
 * <p>The boot sector says what it loads. The kernel hands the machine's memory out in pages, installs the timer's
 * interrupt and chooses a task at the end of each slice, and answers the system calls its table names. The drivers
 * drive the screen, the keyboard, the disk and the network through the machine's ports. Init starts the shell and
 * hands it the keyboard; the shell, in Σ#, answers a few commands through the kernel's calls. The library its programs
 * are built with reaches the kernel the same way, and the setup says how the system is installed.
 */
public final class SystemPartsTemplate {

    /** The source a new system's studio opens first: where its kernel starts. */
    public static final String FIRST = "kernel/main.sg";

    private static final String BOOT = """
            use standard;

            /* The boot sector: the first code the machine runs, which says what it loads. */
            int main(void) {
                printf("%s boot 1.0\\n");
                printf("loading kernel.img\\n");
                return 0;
            }
            """;

    private static final String MAIN = """
            use kernel;
            use standard;

            /* Where the machine starts the kernel, once the boot sector has loaded it. */
            void kmain(void) {
                printk("%s kernel 1.0\\n");
                mm_init();
                boot_progress(15);
                irq_install(IRQ_TIMER, timer_irq);
                sched_init();
                boot_progress(30);
                screen_init();
                kbd_init();
                boot_progress(50);
                disk_init();
                boot_progress(70);
                net_init();
                boot_progress(85);
                init();
                boot_progress(100);
            }

            /* The timer's interrupt, at the end of every slice: the scheduler chooses the next task. */
            void timer_irq(void) {
                schedule();
            }
            """;

    private static final String TTY = """
            use kernel;

            /* Writes text on the screen, a character at a time, through the screen's driver. */
            void printk(char *s) {
                for (int i = 0; s[i] != 0; i++)
                    screen_putc(s[i]);
            }
            """;

    private static final String MM = """
            use kernel;
            use standard;

            /*
             * The machine's memory in pages of 4 KB, a byte each, 1 while it is taken; the kernel keeps the first
             * 1 in 32. A page is looked for from the first that may be free, so neither boot nor a page walks them all.
             */
            static char *page_map;
            static int pages = 0;
            static int pages_free = 0;
            static int first_free = 0;

            void mm_init(void) {
                char line[80];
                pages = (int) (mem_kb() / 4);
                page_map = calloc(pages, 1);
                first_free = pages / 32;
                memset(page_map, 1, first_free);
                pages_free = pages - first_free;
                sprintf(line, "memory   %d KB, %d pages of 4 KB, %d free\\n", (int) mem_kb(), pages, pages_free);
                printk(line);
            }

            int page_alloc(void) {
                for (int i = first_free; i < pages; i++) {
                    if (page_map[i] == 0) {
                        page_map[i] = (char) 1;
                        pages_free--;
                        first_free = i + 1;
                        return i;
                    }
                }
                return -ENOMEM;
            }

            int page_free(int page) {
                if (page < 0 || page >= pages || page_map[page] == 0)
                    return -EINVAL;
                page_map[page] = (char) 0;
                pages_free++;
                if (page < first_free)
                    first_free = page;
                return 0;
            }
            """;

    private static final String SCHED = """
            use kernel;

            struct task {
                int pid;
                int state;
                int priority;
                struct context ctx;     /* what the machine saves for it */
            };

            static struct task tasks[64];
            static int current = 0;

            void sched_init(void) {
                printk("sched    round robin, 64 tasks, slices of 64 instructions\\n");
            }

            /* The programs the machine runs, taken into the table as tasks ready to run. */
            static void refresh(void) {
                int count = task_count();
                for (int i = 0; i < 64; i++) {
                    tasks[i].state = i < count ? READY : ENDED;
                    tasks[i].pid = i < count ? task_pid(i) : 0;
                    tasks[i].ctx.pid = tasks[i].pid;
                }
            }

            /* The timer interrupt calls this at the end of every slice. */
            void schedule(void) {
                refresh();
                int next = current;
                for (int i = 1; i <= 64; i++) {
                    int k = (current + i) % 64;
                    if (tasks[k].state == READY) {
                        next = k;
                        break;
                    }
                }
                save_context(&tasks[current].ctx);
                current = next;
                load_context(&tasks[current].ctx);
            }
            """;

    private static final String SYSCALL = """
            use kernel;

            typedef int (*syscall_fn)(int a, int b, int c);

            static syscall_fn table[32] = {
                [SYS_EXIT]  = sys_exit,   [SYS_WRITE] = sys_write,
                [SYS_ALLOC] = sys_alloc,  [SYS_FREE]  = sys_free,
                [SYS_TIME]  = sys_time,   [SYS_YIELD] = sys_yield,
            };

            int sys_exit(int code, int b, int c) { return 0; }
            int sys_write(int fd, int ch, int n) { screen_putc((char) ch); return 1; }
            int sys_alloc(int a, int b, int c) { return page_alloc(); }
            int sys_free(int page, int b, int c) { return page_free(page); }
            int sys_time(int a, int b, int c) { return inb(PORT_TIMER); }
            int sys_yield(int a, int b, int c) { return 0; }

            /* Every call a program makes into the system comes here. */
            int syscall(int n, int a, int b, int c) {
                if (n < 0 || n >= 32 || table[n] == 0)
                    return -ENOSYS;
                return table[n](a, b, c);
            }
            """;

    private static final String SCREEN = """
            use kernel;

            /* The text screen: each character written to its port. */
            void screen_putc(char c) {
                outb(PORT_SCREEN, c);
            }

            void screen_init(void) {
                printk("screen   text, 80 columns by 25 rows, on port 0xE9\\n");
            }
            """;

    private static final String KBD = """
            use kernel;

            /* The keyboard: IRQ 1, the code of each key on port 0x60, as a PC's keyboard sends it. */
            static char keymap[64] = "\\0\\01234567890-=\\0\\tqwertyuiop[]\\n\\0asdfghjkl;'`\\0\\\\zxcvbnm,./\\0*\\0 ";
            static char shifted[64] = "\\0\\0!@#$%^&*()_+\\0\\tQWERTYUIOP{}\\n\\0ASDFGHJKL:\\"~\\0|ZXCVBNM<>?\\0*\\0 ";
            static int shift = 0;

            void kbd_irq(void) {
                int code = inb(PORT_KBD_DATA);
                if (code == 0x2A || code == 0xAA) {
                    shift = code == 0x2A ? 1 : 0;   /* Shift down, or let go */
                    return;
                }
                if (code & 0x80)
                    return;                     /* a key let go */
                if (code == 0x0E) {
                    tty_push((char) 8);         /* backspace */
                    return;
                }
                if (code < 64)
                    tty_push(shift ? shifted[code] : keymap[code]);
            }

            void kbd_init(void) {
                irq_install(IRQ_KEYBOARD, kbd_irq);
                printk("irq      timer every slice, keyboard on 1\\n");
            }
            """;

    private static final String DISK = """
            use kernel;
            use standard;

            /* The disk the system is on, its partition kept by the mod's fs_fat. */
            void disk_init(void) {
                char line[80];
                sprintf(line, "disk0    %d MB, partition 1 FAT32 %s mounted on /\\n", (int) disk_mb(), disk_label());
                printk(line);
            }
            """;

    private static final String NET = """
            use kernel;
            use standard;

            /* The network card, linked to the data network the machine is on. */
            void net_init(void) {
                char line[80];
                char *net = net_name();
                if (strlen(net) == 0) {
                    printk("net0     not linked to a network\\n");
                    return;
                }
                sprintf(line, "net0     linked to %s\\n", net);
                printk(line);
            }
            """;

    private static final String INIT = """
            use kernel;
            use standard;

            /*
             * The first task: starts the shell and hands it the keyboard. Its line is written first: once the shell
             * runs it writes on the same screen, slice by slice beside the kernel.
             */
            void init(void) {
                char line[80];
                printk("init     starting the shell ............ [ ok ]\\n\\n");
                int shell = spawn("shell.asm");
                if (!shell) {
                    sprintf(line, "init     the shell did not start: %s\\n", last_error());
                    printk(line);
                    return;
                }
                focus(shell);
            }
            """;

    private static final String SHELL = """
            using System.IO.*;
            using System.OS.*;
            using Kernel.*;

            namespace Shell;

            /* The system's shell: a line read from the tty, a command answered on the screen. */
            class Shell {
                /* SYS_TIME's number, the kernel's call that answers the timer's ticks. */
                const int SysTime = 17;

                static void Main() {
                    Screen.Write("%s 1.0\\nType help for the commands.\\n");
                    while (true) {
                        Screen.Write("> ");
                        string line = Console.ReadLine();
                        if (line == "help") {
                            Screen.Write("help  time  exit\\n");
                        } else if (line == "time") {
                            Screen.Write("tick " + Hardware.Syscall(SysTime, 0, 0, 0) + "\\n");
                        } else if (line == "exit") {
                            Screen.Write("The shell has ended. Restart the computer to start it again.\\n");
                            return;
                        } else if (line != "") {
                            Screen.Write(line + ": no such command\\n");
                        }
                    }
                }
            }
            """;

    private static final String CRT0 = """
            use kernel;

            /* What the system's programs call the kernel with. */
            int write_char(int c) {
                return sys(SYS_WRITE, 1, c, 1);
            }
            """;

    private static final String STDIO = """
            use kernel;

            /* Writes text and a line's end on the system's screen. */
            int kputs(char *s) {
                int n = 0;
                for (; s[n] != 0; n++)
                    write_char(s[n]);
                write_char('\\n');
                return n;
            }
            """;

    private static final String STRING = """
            use kernel;

            /* How many characters come before the zero. */
            int kstrlen(char *s) {
                int n = 0;
                while (s[n] != 0)
                    n++;
                return n;
            }
            """;

    private static final String SETUP = """
            using System.IO.*;

            namespace Setup;

            /* How the system is installed: what its build left in out, and where it goes. */
            class Setup {
                static void Main() {
                    Console.PrintLine("%s setup");
                    Console.PrintLine("Burn out\\\\%s-1.0.img to a disc with Easy Disc Creator, or copy out\\\\media"
                            + " to a USB stick, and start the machine from it.");
                }
            }
            """;

    private SystemPartsTemplate() {
    }

    /** Every file of a new system called {@code name}, by its path inside the project's folder. */
    public static Map<String, String> files(final String name) {
        final Map<String, String> files = new LinkedHashMap<>();
        files.put(name + "." + OsProject.EXTENSION, new OsProject(name, "1.0", "", "Standard", "X86_64", 64,
                OsProject.FS_FAT).write());
        files.put("boot/boot.sg", BOOT.formatted(name));
        files.put(FIRST, MAIN.formatted(name));
        files.put("kernel/tty.sg", TTY);
        files.put("kernel/mm.sg", MM);
        files.put("kernel/sched.sg", SCHED);
        files.put("kernel/syscall.sg", SYSCALL);
        files.put("drivers/screen.sg", SCREEN);
        files.put("drivers/kbd.sg", KBD);
        files.put("drivers/disk.sg", DISK);
        files.put("drivers/net.sg", NET);
        files.put("init/init.sg", INIT);
        files.put("shell/shell.sgs", SHELL.formatted(name));
        files.put("libstd/crt0.sg", CRT0);
        files.put("libstd/stdio.sg", STDIO);
        files.put("libstd/string.sg", STRING);
        files.put("setup/Setup.sgs", SETUP.formatted(name, name));
        return files;
    }
}
