---
section: shell_commands
order: 253
---
# Machine and system information

These commands tell you about the computer you use: which system it runs, what it is called, how it is doing and how it is set. They come with every Unix system, so there is nothing to install. Type them when you sit down at a computer you do not know, or reach one over the network and want to be sure which one it is.

uname -a names the system and its kernel, hostname the computer, status says whether it is on, how much work it can do and whether it is on a network, and date gives the day and the hour of the world, the clock its scheduled jobs go by. uptime says how long the computer has been up since it last started, and its load: how many of its processors the programs keep busy.

```command
id: jsc:command/linux/uname
```

```command
id: jsc:command/linux/hostname
```

```command
id: jsc:command/linux/date
```

```command
id: jsc:command/linux/uptime
```

```command
id: jsc:command/linux/status
```

On a Linux, hostnamectl puts the computer's name, its system, its kernel and its processor on one screen, and hostnamectl set-hostname workshop-pc gives it another name. Gentoo has no hostnamectl, as it starts its services another way; hostname does the same there.

```command
id: jsc:command/linux/hostnamectl
```

## Changing a setting with config

config on its own lists the settings of the computer, each with what it is now. With a key and a value it changes one, as in config darkmode on. The Settings program of a desktop changes the same ones in a window ([](jsc:this_pc_and_desktop_tools)).

{{table}} shows the settings you will want most.

Table: Some settings of config

| Setting | What it takes |
| --- | --- |
| `hostname` | The name the network knows the computer by, which the prompt shows: lower case letters, digits and hyphens. The command hostname sets it, and so does writing it to /etc/hostname. |
| `name` | A free name for you to tell the computer by, such as Workshop PC. |
| `netshare` | How much of the system disk the network may read, a number from 0 to 1000 in thousandths: 500 is half ([](jsc:local_storage)). |
| `share` | A folder to open to the other computers, and read or write after it ([](jsc:shared_folders)). |
| `clock` | 12h or 24h. |
| `volume` | The sound, in percent. |
| `cron` | on or off: whether the computer runs its scheduled lines ([](jsc:processes_and_jobs)). |

```command
id: jsc:command/linux/config
```

## Restarting, and what is linked

reboot restarts the computer. With --firmware it opens the setup of the [firmware](jsc:firmware) instead of the system, where you choose which disk starts first. devices lists the monitors, drives, printers and other peripherals linked to the computer.

```command
id: jsc:command/linux/reboot
```

```command
id: jsc:command/linux/devices
```

The fsck command repairs a corrupted disk, as the Defrag does on MC-DOS and Frames ([](jsc:corruption_and_the_defrag)). On Quince's systems, that is the work of Disk Utility, on the desktop.

```command
id: jsc:command/linux/fsck
```

## Small helpers

which says where a command comes from: the system, or a package you installed. whoami prints who you are, echo prints the text you give it, and clear empties the screen. set, export and unset are for variables ([](jsc:pipes_and_variables)).

```command
id: jsc:command/linux/which
```

```command
id: jsc:command/linux/whoami
```

```command
id: jsc:command/linux/echo
```

```command
id: jsc:command/linux/clear
```

```command
id: jsc:command/linux/set
```

```command
id: jsc:command/linux/export
```

```command
id: jsc:command/linux/unset
```

You will not find a version command on these systems. It belongs to MC-DOS and the Frames systems, where it shows the shell's version; here uname -a answers that question.

## If something goes wrong

> [!PROBLEM] The config command says unknown setting, followed by the name you typed.
> Run config with no argument to see the setting names.

> [!PROBLEM] The config command says netshare needs a number from 0 to 1000.
> Give a whole number in that range, with no percent sign.

> [!PROBLEM] hostname answers with what a hostname is made of.
> The name has a capital, a space or a sign in it. Use lower case letters, digits and hyphens, such as workshop-pc, at most 63 characters.

> [!PROBLEM] You changed the name with config name, and the prompt still shows the old one.
> The prompt shows the hostname. Type hostname and the new name.

> [!SEE] jsc:devices_commands, jsc:shell_prompt
