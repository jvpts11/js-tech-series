---
section: library_systems
order: 475
---
# System.OS: an operating system of your own

You can write an operating system of your own in Sigma#, and boot it on any computer of its era. It is a class that implements ISystem, in the namespace System.OS. The machine runs it as its process 1, and draws its pages, its files and its windows for it, so even a weak machine keeps up.

This page is about that class. You can also make a system in parts, as a real one is made, with a boot sector, a kernel and drivers in Sigma ([](jsc:player_os_parts)).

> [!DEFINE] System
> The class that implements ISystem: it declares what the system is, and its events run the machine.

> [!DEFINE] Kernel
> The rules a system runs by: how it shares the processor, its file system, its drivers, what it does when the memory runs out, and its shell.

## What a system says

{{table}} shows what a system declares.

Table: What a system declares

| Property | What it says |
| --- | --- |
| `Name, Version, Author` | The system's name, its version and who wrote it, as text. |
| `Era` | The oldest era of hardware the system installs on. |
| `Isa` | The instruction set the system is built for. |
| `MemoryMb` | The memory the system keeps for itself, in megabytes (MB). |
| `Kernel` | One of the mod's kernels, or one of the system's own. |

You write each of these with => and a value the compiler knows: one written out, or one the library names. The compiler reads them to know the system before it runs.

{{table}} shows the events of a system:

Table: Events of a system

| Event | When it runs |
| --- | --- |
| `OnBoot()` | Once, as the machine comes up. It has to call Boot.Done, which says the system is up. |
| `OnTick()` | On every tick while the system is up. |
| `OnInput(InputEvent e)` | When a key is pressed, a letter is typed, or the mouse moves or clicks on the system's own screen. |
| `OnShutdown()` | Once, as the machine goes down. |
| `int OnSchedule(List<int> ready)` | Optional. Before each slice, with the numbers of the processes ready to run, on a kernel of its own. It gives the number of the process that runs next. |
| `int OnOutOfMemory(string asker, int mb)` | Optional. When a program asks for more memory than the machine has, on a kernel of its own. It gives Memory.Refuse, Memory.GoDown, or the number of a process to end. |

A system names its era and its instruction set with these members:

Table: Era and Isa members

| Member | What it is |
| --- | --- |
| `Era.Vintage, Era.Legacy, Era.Transition, Era.Standard, Era.Advanced, Era.Exa` | The eras of hardware. |
| `Isa.IA16, Isa.IA32, Isa.X86_64` | The instruction sets of the PC, from the oldest. |
| `Isa.M68K, Isa.PowerPC, Isa.ARM64` | Those of the Macintosh, the 68k first. |
| `Isa.SPARCv7, Isa.SPARCv8, Isa.SPARCv9, Isa.IA64` | Those of the workstations and the big servers. |
| `Isa.ARM32, Isa.ARMv9` | The older and the newer ARM. |
| `Era.Name, Isa.Name` | The era or the instruction set, as text. |

A system takes one of the mod's kernels, or builds its own, with these members:

Table: Kernel members

| Member | What it does |
| --- | --- |
| `Kernel.Of(name)` | One of the mod's kernels, with all its rules: dos, win9x, nt, linux, freebsd, unix or net_min. |
| `Kernel.Own()` | A kernel of the system's own, which you choose the rules of with the members below. |
| `Kernel.Scheduler(kind), Kernel.Scheduler(kind, slice)` | How the processor is shared: none, cooperative or preemptive, with a slice of 16 to 256 instructions. A slice is 64 instructions when you give none. |
| `Kernel.FileSystem(kind)` | The file system: dos, posix or flat. |
| `Kernel.Drivers(classes)` | The devices the system drives, named in one text with commas: text, graphics, sound, network, disks, optical, usb and printer. |
| `Kernel.MemoryRule(rule)` | What happens when the memory runs out: refuse, end or down. |
| `Kernel.Shell(family)` | The shell: dos, posix, mc-net, or own for a screen the system writes itself. |
| `Kernel.Name` | The kernel's name, as text. |

Which should you take? A system on one of the mod's kernels installs what that kernel's own systems install, so one on linux takes the programs of Linux. A system with a kernel of its own runs only programs in Sigma and Sigma#, and desktop packages. Take one of the mod's first, and a kernel of its own when you want to write the rules.

## The rules of a kernel of its own

You choose each rule after Kernel.Own(), one after another: Kernel.Own().Scheduler("preemptive", 32).Drivers("text, disks").Shell("own"). What you leave out is preemptive with slices of 64 instructions, a posix file system and shell, every driver, and a memory rule of end, which ends the process that holds the most.

With no scheduler, only the system and the program in front run, and the others wait. A cooperative program runs until it calls Processes.Yield, waits or ends. A preemptive kernel shares the processor in slices, and a program of high priority gets two slices a round, a low one sits out one round in two, and an idle one runs only when every other program waits.

A device with no driver is not there for the system: with no sound driver it plays nothing, and with no network driver it is on no network.

This system runs on the linux kernel, and starts a desktop of its own ([](jsc:system_desktop_library)):

```sgs LanternOs.sgs
using System.OS.*;
namespace Lantern;

class LanternOs : ISystem {
    public string Name => "Lantern OS";
    public string Version => "1.2";
    public string Author => "Alex";
    public Era Era => Era.Legacy;
    public Isa Isa => Isa.IA32;
    public int MemoryMb => 48;
    public Kernel Kernel => Kernel.Of("linux");

    public void OnBoot() {
        Boot.Line("Lighting the lantern...");
        Boot.Done();
        Desktop.Start("lantern-desktop");
    }
    public void OnTick() { }
    public void OnInput(InputEvent e) { }
    public void OnShutdown() { }
}
```

## From the source to a machine that runs it

1. Put the system's sources in a folder of their own. Virtual Studio's Operating System project in Sigma# makes one with a system that already boots ([](jsc:virtual_studio)).
2. Put a blank disc or stick that can be written in one of the computer's drives, if you want the installer on it at once.
3. Type sigma build --os and the folder, such as sigma build --os Lantern. The build says the system it read, writes its installer onto the blank medium, and leaves the system's image and install files in the folder's out.
4. Start another computer from that medium, and install the system as you install any other ([](jsc:installing)).

There are two more ways to install it. Easy Disc Creator burns the image in out onto a disc later ([](jsc:easy_disc_creator)). And sgpack --publish with the folder puts the system on the network's Mirror, where every machine of the network can boot its installer through the firmware ([](jsc:network_boot)).

A class in the system's folder that implements IScript is a service of the system: the build writes it out beside the system, and Services.Start starts it by the name of its class ([](jsc:system_processes_library)).

## If something goes wrong

> [!PROBLEM] The build stops with S3062.
> The system leaves out a property it has to declare. Add it, written with =>.

> [!PROBLEM] The build stops with S3065.
> A rule was chosen after Kernel.Of, which takes one of the mod's kernels as it is. Start from Kernel.Own() instead.

> [!PROBLEM] The build says it is another player's system.
> Somebody built a system of the same author, name and version first. Change one of the three in yours.

> [!PROBLEM] The machine stays on the page it shows while it comes up.
> Nothing called Boot.Done. Call it at the end of OnBoot.

> [!PROBLEM] The system goes down on its own page as soon as it starts.
> The page names the error and its line. Fix that line, build again and install again.

> [!SEE] jsc:system_screen_library, jsc:system_processes_library, jsc:system_desktop_library
