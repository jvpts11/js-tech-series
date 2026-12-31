---
section: prompt_system
order: 241
---
# The machine: status, config, devices, reboot, date and mem

These verbs ask the machine about itself, and change how it behaves. status, config, devices and reboot are on every system, so what you learn here works at any prompt. date and mem are those of MC-DOS and the Frames editions.

Table: The verbs of the machine

| Verb | What it does |
| --- | --- |
| `status` | Shows whether the computer runs, how much work it does and its network. |
| `config` | Shows and changes its settings. |
| `devices (dev, peripherals)` | Lists the devices joined to it. |
| `reboot (restart)` | Restarts it. |
| `date (time)` | Tells the day and the hour of the world. |
| `mem` | Shows its memory. |

## status

The first line of status reads ONLINE in green, or OFFLINE in red. Then come three rows.

> [!DEFINE] Tick
> The game's beat. A second is 20 of them.

{{table}} shows the rows of status.

Table: The rows of status

| Row | What it shows |
| --- | --- |
| `cpu` | The processing rate, in it/t (items a tick). |
| `ram` | The memory buffer, in it: how many items it holds on their way. |
| `network` | linked, with the network's id in brackets, or -- when there is no network. |

```command
id: jsc:command/mc_dos/status
```

## config

config with no words lists this computer's settings, each with its key and its value. With a key and a value after it, it changes one, and answers with the key and "set". Most of the settings are also in the Settings window of a desktop; on MC-DOS, config is the only place for them.

{{table}} shows the settings you are likeliest to want.

Table: Settings of the machine

| Key | What it does |
| --- | --- |
| `name` | The computer's name, which whoami shows and its window carries. |
| `hostname` | The name the network knows it by. |
| `remote on or off` | Whether other computers may open a shell here with ssh and run programs here. It is on at first. |
| `netshare` | How much of the items on the system disk the network may take, in thousandths, from 0 to 1000 ([](jsc:local_storage)). |
| `share FOLDER [read or write]` | Opens a folder to the network. A shared folder shows as \\\\<host>\\<name>. |
| `unshare NAME` | Closes a shared folder. |
| `volume` | How loud the computer is, from 0 to 100. |
| `theme` | Applies a preset of accent colour and wallpaper to a desktop. |

For example, config netshare 500 lets the network take half of the items on the disk, and config share C:\\WORK write opens the folder WORK so that other computers can write to it ([](jsc:shared_folders)).

```session
{"lines": [{"prompt": "C:\\> ", "text": "config netshare 500", "typed": true}, {"text": "netshare set"}], "look": "jsc:guide/terminal/dos", "title": "MC-DOS"}
```

```command
id: jsc:command/mc_dos/config
```

## devices and reboot

> [!DEFINE] Peripheral
> A device that is joined to a computer, such as a monitor, a drive or a printer.

devices lists the peripherals joined to this computer. Only a computer with ports for peripherals has this verb, so a server in a rack does not.

```command
id: jsc:command/mc_dos/devices
```

reboot restarts the computer at once. reboot --firmware restarts it into the firmware's Setup instead, with no key to press in time ([](jsc:setup_utility)). The prompt says "The system is going down for reboot NOW!" and then restarts.

> [!WARNING] reboot starts at once, with no question first. Save your work before you type it.

```command
id: jsc:command/mc_dos/reboot
```

## date and mem

date prints the day and the time by the world's clock. The first day is day 0. A day starts at 06:00 by that clock, as the sun rises.

> [!DEFINE] World clock
> The one clock that the whole world uses. Jobs, and the times of files, are read from it.

```command
id: jsc:command/mc_dos/date
```

mem shows how much memory the computer has, how much is held right now, and how much is promised to what runs. Free is what is left once the promised memory is taken away, so it tells you whether one more program fits.

> [!DEFINE] Committed memory
> Memory promised to running programs. It can be more than the memory in use at this moment.

Table: The rows of mem

| Row | What it shows |
| --- | --- |
| Total memory | All the memory the computer has, in MB. |
| In use | The memory held at this moment. |
| Committed | The memory promised to running programs, in MB. |
| Free | Total memory minus committed memory, never below zero, in MB. |

On Frames, a program can still open with 0 MB free, in the page file ([](jsc:frames_memory)).

```command
id: jsc:command/mc_dos/mem
```

## ver, systeminfo and shutdown

ver prints the system and its version, on MC-DOS and on every Frames.

```command
id: jsc:command/mc_dos/ver
```

From Frames XP on, systeminfo prints everything there is to know about the machine in one list: its name, its system, how long it has been up, its processor, its memory and its network.

```command
id: jsc:command/frames/systeminfo
```

shutdown turns the computer off with /s, and starts it again with /r. /t 60 waits a minute first and counts it at the prompt; [[Ctrl+C]] there calls it off.

```command
id: jsc:command/frames/shutdown
```

## How fast it is, and what its graphics cards do

si opens Morton SysInfo, which shows the parts of the machine and how many times an IMB PC XT it is. It is a program you install first, on MC-DOS or on Frames ([](jsc:benchmarks)).

```command
id: jsc:command/mc_dos/si
```

envya-smi comes with the driver of an Envya graphics card, so it is there on a computer that has one. It shows how hot each card is, what it draws, how much of its memory is taken and what is on it. envya-smi -l 1 shows it again each second until you press [[Ctrl+C]].

```command
id: jsc:command/frames/envya-smi
```

## If something goes wrong

> [!PROBLEM] unknown setting: NAME
> The machine has no setting with that key. Type config alone to list the settings.

> [!PROBLEM] netshare needs a number from 0 to 1000
> Give a whole number from 0 to 1000. 1000 is everything on the disk, 0 is nothing.

> [!PROBLEM] config share says that this computer already shares as many folders as it can.
> Close one with config unshare NAME, then share the new one.

> [!PROBLEM] another folder is already shared as NAME
> Two folders with the same name cannot both be shared. Rename one, or unshare the old folder first.

> [!PROBLEM] nothing is shared as NAME
> Check the name. config unshare takes the name the share was given, which config lists under shares.

> [!PROBLEM] devices is not in help.
> This computer has no ports for peripherals, so it has no devices verb. Use a computer with a port, or read [](jsc:peripheral_cables).

> [!SEE] jsc:setup_utility, jsc:shared_folders, jsc:peripheral_cables
