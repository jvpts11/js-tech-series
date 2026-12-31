---
section: starting_a_computer
order: 11
icon: jsc:mainframe
---
# The firmware of Sun, Pakard, IMB and Quince

Most computers have a PC's firmware ([](jsc:firmware)). The machines of four makers do not: Sun, Pakard, IMB and Quince wrote their own, and each is used in its own way. Everything you can change in a PC's Setup you can change in these too: what the machine starts from first, whether it starts by itself, starting something once, installing a system and erasing a disk.

Table: Whose firmware a machine has

| Machine | Its firmware |
| --- | --- |
| Sun's computers, servers and the Starflare | OpenBoot, a prompt that says `ok` |
| Pakard's Hyperdomes | The boot console, a menu of commands |
| Pakard's other machines with an Itanic | The EFI Boot Manager, a list |
| A Mainframe of the Vintage, the Legacy or the Transition | The operator's console, a panel you fill in |
| A Mainframe from the Standard on | The Hardware Management Console, with buttons |
| A Quince | One for each generation, at the end of this page |

## Getting there, and leaving

Press any key while the machine tests itself. On a Quince, press [[DEL]] or [[F12]], or switch the machine on while sneaking. In the window of its parts, hold [[Shift]] and click POWER for the same.

The machine then **stands at its firmware**: it has started nothing, and it waits there until you tell it what to start, even if you close the monitor or leave the world. A machine that finds nothing to start stands there too, and says why.

> [!DEFINE] To stand at the firmware
> To be switched on with no system running, waiting for you. A machine that stands there only because nothing could be started goes on by itself as soon as you give it a system or a medium.

You can also have a machine stop there every time it is switched on. Each firmware has a setting for it, and the table of each one below says which.

## Sun: OpenBoot

```drawing jsc:firmware 97 OpenBoot, after the machine was asked what is on its buses.
{"house":"openboot"}
```

You type a word and press [[Enter]]. A device is called by a short name: `disk0` and `disk1` are the disks by their place, `cdrom` is the drive and `net` is the network.

Table: The words of OpenBoot

| Word | What it does |
| --- | --- |
| `boot` | Starts what the machine starts by itself |
| `boot disk1` | Starts from that device, this once. `boot cdrom` installs what is on the disc |
| `probe-scsi` | Lists the disks and the drives that answer |
| `devalias` | Lists the short names, and what each device holds |
| `printenv` | Reads the settings |
| `setenv boot-device disk1` | Makes that disk the first one |
| `setenv auto-boot? false` | Has the machine stop here every time. `true` undoes it |
| `format disk1` | Erases a disk. You have to say it twice |
| `raid raid1` | Sets the array of a server's drives ([](jsc:raid_arrays)) |
| `reset-all` | Tests the machine again |
| `power-off` | Switches it off |

## Pakard: the boot console and the Boot Manager

The Hyperdome's console lists its **cells**, which are the two halves of its cabinet. The first one with a processor and memory is the machine. The second reads as empty until it has both, and then it stands by.

```drawing jsc:firmware 97 The boot console of a Hyperdome with both of its halves filled.
{"house":"pakard_console"}
```

Under them is a menu of commands. Only the capitals need typing, so `bo` is enough for `BOot`. `sea` lists the devices as `P0`, `P1` and so on, `bo p1` starts from one of them, and `pa pri p1` makes a disk the first one. `co` opens a second menu, where `au off` has the machine stop here every time; `ser` opens the one where `fo p2` erases a disk; and `ma` comes back. `he` and a command, as in `he bo`, says what that command is for.

Pakard's other machines have a list instead. The arrows choose a line and [[Enter]] starts it. [[B]] opens the order of the disks: [[Enter]] puts the chosen one first and [[F]], twice, erases it. The first line there says whether the machine starts by itself. On a server, [[S]] sets the array.

```drawing jsc:firmware 97 The EFI Boot Manager.
{"house":"pakard_efi"}
```

## IMB: the consoles of a Mainframe

The older Mainframes have an **operator's console**. The devices that answered are at the foot, each with an address. Pick one with the arrows, or type its address, and press [[F5]], which the panel calls PF5.

```drawing jsc:firmware 97 The operator's console of an early Mainframe.
{"house":"imb_console"}
```

Table: The panel of the operator's console

| On the panel | What it is |
| --- | --- |
| LOAD UNIT ADDRESS | The device to start from. PF6 keeps it as the first one |
| LOAD TYPE | NORMAL starts at once; CLEAR tests the machine first |
| LOAD PARAMETER | Which system of the disk, when it has more than one |
| AUTOMATIC LOAD | NO has the machine stop here every time |
| PF9, PF10 | Tests the machine again; erases the disk, pressed twice |

From the Standard on, a Mainframe is set up at the **Hardware Management Console**. It shows the machine as one partition, `LP1`, with the processors and the memory it has. **Load** starts it from the device in the panel, and a click on that device changes it. **Activate** tests everything and then starts what it starts by itself. **Stop** cuts the power, **Reset** only tests it again, and **Disks** lists the disks, with a button to erase each. The box at the right reports what is wrong: a load that failed, a worn supply, empty bays.

```drawing jsc:firmware 97 The Hardware Management Console of an Exa Mainframe.
{"house":"imb_hmc"}
```

## Quince: one for each generation

Table: The firmware of each Quince

| Era | What it has |
| --- | --- |
| Vintage | No setup at all. With nothing to start, it shows a disk with a question mark until you give it one |
| Legacy | Open Firmware, a prompt |
| Transition, Standard | The Startup Manager, a row of pictures |
| Advanced, Exa | The recovery, with the Startup Disk and the Startup Security Utility |

At Open Firmware's prompt, `q-boot` goes on starting and `shut-down` switches the machine off. `printenv` and `setenv` work as Sun's do, but a device ends in a colon: `hd:` is the first disk, `hd1:` the second, `cd:` the disc and `enet:` the network. `dir hd:,\` lists what is on a disk.

In the Startup Manager, the arrow under a picture starts it this once. Hold [[Ctrl]] and the machine always starts from it.

```drawing jsc:firmware 97 The Startup Manager of a white qRusset.
{"house":"quince_efi"}
```

On the Advanced and the Exa, the gear among the start-up options opens the recovery ([](jsc:quince_installing)). Its **Startup Security Utility** says which systems the machine may start:

Table: The three levels of Startup Security

| Level | What starts |
| --- | --- |
| Full Security | Only the newest of Quince's systems the machine can run. A new machine comes like this |
| Reduced Security | Any of Quince's systems |
| No Security | Anything: Linux, and a system you wrote yourself |

```drawing jsc:firmware 97 The Startup Security Utility.
{"house":"quince_chip"}
```

## If something goes wrong

> [!PROBLEM] I put Linux in a new Quince, and it does not start.
> Its Startup Security does not allow it. Switch the machine on while sneaking, choose Options, open the Startup Security Utility and choose No Security.

> [!PROBLEM] The machine stops at its firmware every time.
> Either it finds nothing to start, and says so, or it was told to stop there: set `auto-boot?` to `true`, `au on`, AUTOMATIC LOAD to YES, or tick "Load by itself when switched on".

> [!PROBLEM] The prompt answers with a question mark, or says "unknown word".
> It does not know the word. Type `help` to see the ones it knows.
