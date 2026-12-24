---
section: library_basics
order: 442
---
# Computer: what the machine is

A program can ask the machine it runs on what it is: its name, its processor, its system, its memory and its disks. That is how one program fits itself to many computers, or warns you when a disk is nearly full. The answers are pictures taken when you ask, not views that update by themselves.

You read the machine through Computer, a type whose members you read directly: write Computer.Name, with no object to make first. In Sigma#, it is in System.Machine.

```sgs Room.sgs
using System.IO.*;
using System.Machine.*;

namespace Garage;

class Room
{
    static void Main()
    {
        Console.PrintLine(Computer.Name + ", " + Computer.RamMb + " MB");
        foreach (DiskInfo disk in Computer.Disks())
        {
            long free = disk.CapacityMb - disk.UsedMb;
            Console.PrintLine(disk.Mount + ": " + free + " MB free");
        }
    }
}
```

This program prints the computer's name and memory, and then how much room each of its drives has left.

{{table}} shows the members of Computer.

Table: Computer members

| Member | What it gives |
| --- | --- |
| `Computer.Name` | The name you gave the machine, or what kind of machine it is. |
| `Computer.Cpu` | The processor (CPU), as a CpuInfo record. Sigma# only. |
| `Computer.Os` | The system, as an OsInfo record. Sigma# only. |
| `Computer.RamMb` | The memory in megabytes (MB), as a whole number. |
| `Computer.FreeRamMb` | The memory free now, in megabytes (MB). Sigma# only. |
| `Computer.Online` | Whether the machine is switched on. |
| `Computer.Disks()` | A list of DiskInfo records, one for each drive. Sigma# only. |
| `Computer.Programs()` | The ids of the programs installed on it, as a list of text. Sigma# only. |
| `Computer.Processes()` | A list of ProcessInfo records, one for each program that is running. Sigma# only. |

Name, RamMb and Online work in Sigma too. The rest are Sigma# only. Each value costs 5 instructions, and each of the three lists costs 30 instructions.

Computer.Online says nothing about the network: Network.Online does ([](jsc:network_watches)). For the machine's power, heat, Wi-Fi and disk health, version 3 has types of their own ([](jsc:library_readings)).

## The records

A record is a value with fixed fields, and you read each field by its name. These are the records the Computer members give back.

{{table}} shows the records of Computer.

Table: Records of Computer

| Record | Fields | What each field holds |
| --- | --- | --- |
| `CpuInfo` | `CpuInfo.Mhz, CpuInfo.Cores, CpuInfo.Era, CpuInfo.Architecture` | Mhz: the clock of the fastest processor, in megahertz (MHz). Cores: the cores of all the processors together. Era: the era of the first processor. Architecture: the id of the instruction set it runs, such as jsc:x86_64. |
| `DiskInfo` | `DiskInfo.Mount, DiskInfo.UsedMb, DiskInfo.CapacityMb` | Mount: the drive letter. UsedMb and CapacityMb: megabytes used and in all. |
| `OsInfo` | `OsInfo.Id, OsInfo.Name` | The system's id and its name, both empty text when there is none. |
| `ProcessInfo` | `ProcessInfo.Id, ProcessInfo.Name, ProcessInfo.State, ProcessInfo.HeldBytes` | The process number, its name, its state as text (running, parked, input, finished or halted), and the bytes of memory it holds. |

The era names are vintage, legacy, transition, standard, advanced, exa and singularity, written in lower case. A drive with no disc in it reads 0 for both its sizes.

> [!DEFINE] Architecture
> The instruction set a processor runs. A program built for one runs on that processor and on every newer one of its line.

> [!DEFINE] Mount
> The drive letter a disk is reached by.

> [!DEFINE] Property
> A value that belongs to an object or a record, and that you read by its name, such as Computer.Name.

## If something goes wrong

> [!PROBLEM] A value looks out of date.
> Ask again. Each read takes a new picture of the machine, and the record you keep in a variable never changes.

> [!PROBLEM] The compiler says that Sigma has no 'Computer.Cpu'.
> Use Sigma#, which offers it, or use one of the three members Sigma has.

> [!PROBLEM] Your program compares the era or the architecture and never finds a match.
> The era is written in lower case, as standard, and the architecture is an id, as jsc:x86_64, not the name on the box. Print the value once to see it.

> [!SEE] jsc:library_readings, jsc:the_systems, jsc:processors, jsc:eras
