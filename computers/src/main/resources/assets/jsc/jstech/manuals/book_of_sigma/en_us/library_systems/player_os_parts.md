---
section: library_systems
order: 479
---
# A system built of parts, in Sigma

You can write an operating system the way the first ones were written: in Sigma, part by part, each part real work. It is the long road: a system written as one class in Sigma# is far less of it ([](jsc:system_os_library)). Take this one to see how a kernel, a scheduler and a keyboard driver work, on a machine that runs what you wrote.

Its folder holds a .osproj that says what the system is, and a folder for each part. You do not start from nothing: in Virtual Studio's New Project, choose Operating System in Sigma ([](jsc:virtual_studio)). Every part is there and already does its work, so its first build boots.

{{table}} shows the parts of a system.

Table: The parts of a system

| Part | What it does | Written in |
| --- | --- | --- |
| `boot` | The boot sector: the first code the machine runs, at most 512 bytes of it. It says what it loads. | Sigma |
| `kernel` | Starts at kmain. Hands the memory out in pages, chooses a task at the end of each slice, and answers the system calls. | Sigma |
| `drivers` | Drive the screen, the keyboard, the disk and the network through the machine's ports. A device with no driver does not exist for the system. | Sigma |
| `fs` | Its own file system, or nothing, when the .osproj keeps the mod's fs_fat. | Sigma |
| `init` | The first task: starts the shell and hands it the keyboard. | Sigma |
| `shell` | Reads a line and answers it. | Sigma or Sigma# |
| `libstd` | What the system's programs are built with, to call its kernel. | Sigma |
| `setup` | Says how the system is installed. | Sigma or Sigma# |

A system needs at least boot and kernel. A driver is known by the name of its file: screen, vga or graphics, sound, net, disk, cd, usb and printer.

The .osproj is a text file with a key and a value a line ({{table}}). A line that starts with \# says nothing, and a key you leave out keeps the value in the last column.

Table: What the .osproj says

| Key | What it says | When left out |
| --- | --- | --- |
| `name` | What the system is called. | The build stops: a system has to have a name. |
| `version` | Its version. | `1.0` |
| `author` | Who wrote it. | The name of the computer it is built on |
| `era` | The oldest era of hardware it installs on: Vintage, Legacy, Transition, Standard or Advanced. | `Standard` |
| `isa` | The instruction set it is built for: IA16, IA32, X86_64, M68K, PowerPC or ARM64. | `X86_64` |
| `memory` | The memory it keeps for itself, in megabytes (MB). | `64` |
| `fs` | fs_fat for the mod's file system, or own for the one in the fs part. | `fs_fat` |

## The kernel library

A part brings the kernel library in with use kernel;. It gives the numbers a kernel speaks in: the interrupts IRQ_TIMER and IRQ_KEYBOARD, the ports PORT_KBD_DATA, PORT_KBD_STATUS, PORT_SCREEN and PORT_TIMER, the system calls SYS_EXIT to SYS_YIELD, and the errors such as ENOSYS. It gives struct context, what a task is switched with, and these calls.

{{table}} shows the calls of the kernel library.

Table: The calls of the kernel library

| Call | What it does |
| --- | --- |
| `inb(port)`, `outb(port, value)` | Read and write the machine's ports: 0x60 the keyboard's next code, 0x64 whether one waits, 0x40 the timer's ticks, and 0xE9 the screen, a character at a time. |
| `irq_install(n, handler)` | Makes handler the function interrupt n calls. |
| `save_context(c)`, `load_context(c)` | Keep in c the task that ran the slice just ended, and choose the task in c to run the next one. |
| `tty_push(c)` | Types a character into the tty: shown on the screen, and the line handed to the program in front at its end. |
| `task_count()`, `task_pid(i)` | The programs the machine runs, which the scheduler takes in as tasks. |
| `spawn(path)`, `focus(pid)` | Start a program of the system, and hand it the keyboard. |
| `mem_kb()`, `disk_mb()`, `disk_label()`, `net_name()` | What the machine has of memory, disk and network. |
| `sys(n, a, b, c)` | A program's system call into the kernel, which its syscall answers. |

These calls are the machine's hardware, which a part written in Sigma# reaches with `using Kernel.*;` ({{table}}).

Table: The kernel library's calls in Sigma#

| In Sigma | In Sigma# |
| --- | --- |
| `inb`, `outb` | `Hardware.In`, `Hardware.Out` |
| `tty_push` | `Hardware.TtyPush` |
| `mem_kb`, `disk_mb`, `disk_label`, `net_name` | `Hardware.MemoryKb`, `Hardware.DiskMb`, `Hardware.DiskLabel`, `Hardware.NetName` |
| `task_count`, `task_pid` | `Hardware.TaskCount`, `Hardware.TaskPid` |
| `spawn`, `focus` | `Hardware.Spawn`, `Hardware.Focus` |
| `sys` | `Hardware.Syscall` |
| `boot_progress`, how far the kernel has come up, which the coming-up page's bar shows | `Hardware.BootProgress` |
| `boot_done`, called for you once kmain returns | `Hardware.BootDone` |

## How the machine runs it

The machine runs the boot sector first, and shows what it prints. Then it starts the kernel as its process 1, at kmain, and the system is up when kmain returns. At the end of each slice the machine raises the timer's interrupt: the kernel's scheduler runs, and the task it loads with load_context runs next. Each key at the monitor puts its codes at port 0x60, as a PC's keyboard sends them, and raises the keyboard's interrupt. Each sys a program calls is answered by the kernel's syscall, out of the kernel's own credits.

This is the heart of a keyboard's driver: it reads the code, turns it into a character with its map, and types it.

```sg kbd.sg
use kernel;

static char keymap[64] = "\0\01234567890-=\0\tqwertyuiop[]\n\0asdfghjkl;'`\0\\zxcvbnm,./\0*\0 ";

void kbd_irq(void) {
    int code = inb(PORT_KBD_DATA);
    if (code & 0x80)
        return;
    if (code < 64)
        tty_push(keymap[code]);
}

void kbd_init(void) {
    irq_install(IRQ_KEYBOARD, kbd_irq);
}
```

## Building it

Type sigma build --os and the system's folder, such as sigma build --os Lantern. It builds the system part by part, and says each part in a line. It holds the kernel to what a machine needs before it boots one: kmain, a memory manager called mm_init, a scheduler called schedule, handlers for the timer's and the keyboard's interrupts, and syscall. A system call its table leaves out is a warning, since a program that makes it gets ENOSYS.

Then the build writes boot.bin, kernel.img and the listings of the shell and the setup in the folder's obj, apart from the sources, and the system's image and install files in out, as any system's build does. If a blank medium waits in one of the machine's drives, the installer goes onto it as well. How to install it from there is in [](jsc:system_os_library). Installed, the system has its boot sector and kernel at its own root.

> [!DEFINE] Interrupt
> A call the machine makes on the kernel when something happens, such as a slice ending or a key going down.

> [!DEFINE] Port
> A number the kernel reads or writes to reach a device of the machine.

## If something goes wrong

> [!PROBLEM] The build says boot.bin takes more bytes than a boot sector holds.
> A boot sector holds 512 bytes of code. Keep the boot part to what it says and what it loads.

> [!PROBLEM] The build says the kernel has no kmain, no mm_init, no schedule or no syscall.
> Write the function it names: the machine calls each of them.

> [!PROBLEM] The build says a file is Σ#, and that the kernel's parts are written in Σ.
> A .sgs file is in one of the parts that take Sigma alone. Only the shell and the setup may be in Sigma#.

> [!PROBLEM] The build warns that a system call has no handler.
> Add the call to the table in syscall.sg, as [SYS_RENAME] = sys_rename, and write its handler.

> [!PROBLEM] The screen says nothing when a key goes down.
> The keyboard's driver installs no handler for IRQ_KEYBOARD, or its map turns the code into nothing.

> [!SEE] jsc:system_os_library, jsc:sigma_c_programs
