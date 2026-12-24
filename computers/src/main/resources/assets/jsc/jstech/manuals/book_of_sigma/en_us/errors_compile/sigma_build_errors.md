---
section: errors_compile
order: 490
---
# Build refusals

The compiler can also refuse a build for two reasons that have nothing to do with mistakes in your text. The first is a form the language has but the compiler does not build yet: two kinds of lambda. The second is a target processor that runs only Sigma. {{table}} shows both.

Table: Refusals while building

| Code | Message | What it means and the fix |
| --- | --- | --- |
| `S4011` | a lambda that keeps a variable a loop declares is not built yet | A lambda uses a variable declared by a for or a foreach, or inside the loop. Write a method that takes the value and gives the lambda back, and call it in the loop. |
| `S4011` | a lambda inside another one that keeps its variable is not built yet | The inner lambda uses a variable or a parameter of the outer one. Write a method that takes that value and gives the inner lambda back. |
| `S4011` | a string with holes that was never reduced is not built yet | You should not meet this one: interpolated strings are built. If you do, join the pieces with + instead. |
| `S4012` | IA-16 runs Σ only; write it in Σ, in a Σ project | A Sigma# program asked for the IA-16 instruction set, the oldest one. Write the program in Sigma, or build it for x86 or a newer set. |

The place an S4011 names is the method that holds the lambda, not the lambda itself. The message of S4012 is shown at line 1, column 1 of the file.

This is how a lambda in a loop is written so that it builds. The method Printer takes the number, so each lambda keeps a value of its own, and the program prints 0, 1 and 2, one number a line:

```sgs Printers.sgs
using System.*;
using System.IO.*;
using System.Collections.*;

namespace Printers;

class Program
{
    static Action Printer(int n)
    {
        return () => { Console.PrintLine("" + n); };
    }

    static void Main()
    {
        List<Action> all = new List<Action>();
        for (int i = 0; i < 3; i++)
        {
            all.Add(Printer(i));
        }
        foreach (Action one in all)
        {
            one();
        }
    }
}
```

## A system built of parts

When you build a system of parts with `sigma build --os` ([](jsc:player_os_parts)), the build checks the system before it writes anything, so a machine never boots a kernel that cannot run. These refusals name no file and no line. They read like this: "S4102 error: the kernel has no kmain, where the machine starts it". Below, the kernel means everything in the folders kernel, drivers, fs and init, which are built together.

Table: Refusals while building a system of parts

| Code | Message | What it means and the fix |
| --- | --- | --- |
| `S4101` | boot.bin takes <bytes> bytes, and a boot sector holds 512 | The boot part is too long: each instruction of its listing counts 4 bytes, so 128 of them fit. Make the boot part do less: it only has to say what it loads. |
| `S4102` | the kernel has no kmain, where the machine starts it | Write a `void kmain(void)` in the kernel's files. |
| `S4103` | the kernel has no mm_init: write its memory manager, which hands the machine's pages out | Write an `mm_init` that sets up the pages of memory. |
| `S4104` | the kernel has no schedule: the timer's interrupt would have nothing to choose the next task with | Write a `schedule` that chooses the next task. |
| `S4105` | the kernel installs no handler for the timer's interrupt, IRQ_TIMER: no task would ever change | Install a handler with `irq_install(IRQ_TIMER, ...)`. |
| `S4106` | the kernel installs no handler for the keyboard's interrupt, IRQ_KEYBOARD: no key would ever be read | Install a handler with `irq_install(IRQ_KEYBOARD, ...)`, usually in the keyboard's driver. |
| `S4107` | the kernel has no syscall: no program could call into it | Write a `syscall` that answers the calls the system's programs make. |
| `S4108` | no handler for <calls>: a program that makes one of those calls gets ENOSYS | A warning, not a refusal: the system call table leaves those calls out. Add them to the table when a program needs them. |
| `S4109` | the system has no <part> folder: a system is built from boot, kernel, drivers, fs, init, shell, libstd and setup | The folder is not there, or holds no source file. A system needs at least its boot and kernel parts. |
| `S4110` | <file> is Σ#: the boot sector and the kernel's parts are written in Σ | Write that file in Sigma, as a .sg file. Only the shell and the setup may be Sigma#. |
| `S4111` | <project> says <key> is <value>, which is not one of <choices> | The .osproj file gives a value it may not give. Change it to one of the choices the message lists. |

## If something goes wrong

> [!PROBLEM] It says a lambda is not built yet.
> Move the lambda into a method of its own that takes the value it keeps, as the example above does.

> [!PROBLEM] It says IA-16 runs Σ only.
> Your Sigma# program targets the oldest instruction set, IA-16, which runs only Sigma. Write it in Sigma, in a Sigma project, or pick x86 for a computer from the Legacy era on.

> [!SEE] jsc:sigma_compile_errors
