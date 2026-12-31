---
section: library_systems
order: 477
---
# Processes, memory, disks, services and drivers

With these you read the machine your system runs on, and run its programs. They are types of System.OS: write using System.OS.\*; at the top of the file. Any program can use Processes, Disk, Memory and Drivers, on any system. Only a system you wrote has Services of its own ([](jsc:system_os_library)).

{{table}} shows the members of Processes:

Table: Processes members

| Member | What it does |
| --- | --- |
| `Processes.Start(path), Processes.Start(path, args)` | Starts a program from the disk, and gives its Process. args is a List of texts, which the program reads as Program.Args. |
| `Processes.Stop(pid, signal)` | Stops the process with that number. The signal is a text, such as "TERM"; the process stops whichever you write. |
| `Processes.List()` | Every process the machine runs, as a List of ProcessInfo records. |
| `Processes.SetPriority(pid, level)` | Gives the process a priority: high, normal, low or idle. |
| `Processes.Yield()` | Gives the rest of the turn to the next program. |
| `Processes.Current` | The process that asks. |

A ProcessInfo has four values: Id, Name, State and HeldBytes. Written whole, in Console.PrintLine(info), it gives only the name of its type, as any class does, so write the value you want: info.Name. More on it and on a Process is in [](jsc:computer_info) and [](jsc:programs_and_processes).

The room on the system's disk and in the machine's memory is read with these members:

Table: Disk and Memory members

| Member | What it gives |
| --- | --- |
| `Disk.FreeMb, Disk.SizeMb` | The room left on the system's disk and its size, in megabytes (MB). |
| `Disk.Mounted()` | A List of the drives the machine reads, disks and media, the system's own first. |
| `Memory.TotalMb, Memory.FreeMb` | The machine's memory and what is free of it, in megabytes (MB). |
| `Memory.HeldBy(pid)` | What one process holds, in megabytes (MB). |
| `Memory.Ledger()` | A List of texts, one for each process: its number, its name and what it holds. |
| `Memory.Refuse, Memory.GoDown` | What OnOutOfMemory gives to refuse, and to go down. |
| `Memory.Alloc, Memory.AllocZeroed, Memory.Resize, Memory.Free` | The program's own raw memory, which pointers reach, from version 3 ([](jsc:sigma_pointers)). |
| `Memory.Copy, Memory.Fill, Memory.Compare` | Bytes of raw memory moved, set or compared, one instruction for every 64 of them. |

A service is a program that stays up while the system is up, and that you start and stop by its name. Services, and the devices the system drives, are handled with these members:

Table: Services and Drivers members

| Member | What it does |
| --- | --- |
| `Services.Register(name, path)` | Names a program on the disk as a service. The registered ones start when the system comes up, in the order you registered them, up to 64 of them. |
| `Services.Start(name), Services.Stop(name)` | Starts or stops a service. Start gives true when the service is up, and Stop when it was up and is stopped. |
| `Services.Status(name)` | running, stopped or unknown. |
| `Drivers.Devices()` | The devices the system drives, as a List of Device records. |
| `Drivers.Has(class)` | Whether the machine has a device of that class that the system drives. |
| `Device.Name, Device.Class` | A device's name, and its class: text, graphics, sound, network, disks or optical. |

Services.Start also starts a service you never registered: a class of the system's own code that implements IScript, by the name of its class.

These lines, in a system's OnBoot, name a service and check the sound before a greeting:

```sgs Watchman.sgs
Services.Register("watchman", "/Lantern/watchman.asm");
if (Drivers.Has("sound")) {
    Boot.Line("Sound card found");
}
Boot.Done();
```

Sigma reaches the members that take and give plain values through Standard, and leaves what gives a list or a process to Sigma#.

## If something goes wrong

> [!PROBLEM] Services.Start gives false.
> No program is at the path you registered, or none of that name is in the system's folder. Build the service into that folder.

> [!PROBLEM] The program stops and says Services.Register answers only on a machine running a system a player wrote.
> You ran it on one of the mod's systems. There, write a program that stays up instead ([](jsc:sigma_entry_points)).

> [!PROBLEM] The program stops and says there is no process of that number here.
> The process ended before you stopped it. Read Processes.List() again.

> [!SEE] jsc:system_os_library
