---
section: shell_commands
order: 253
---
# What the computer wrote down

A computer with a Unix system writes down what happens to it: each time it started, how it went down, the programs you installed and who came in over the network. The lines stay on the system disk when it goes off, so they are where you look when you find a computer dark that you left on.

{{table}} shows which command to use.

Table: Where to look

| You want to know | Type |
| --- | --- |
| Why the computer went down | `journalctl -p err` on a Linux, `last -x` on every Unix |
| What happened before the last start | `journalctl -b -1` |
| When it was up, and for how long | `last` |
| What one service wrote | `journalctl -u nginx` |
| The latest lines first | `journalctl -r` |

> [!DEFINE] Journal
> What the system wrote down about itself, one line for each thing that happened, with the day and the hour of the world.

## Reading the journal on a Linux

journalctl prints the whole journal, the oldest line first. You will seldom want all of it: -n 20 keeps the last twenty lines, -b only this start, and -b -1 the start before it.

```session
{"lines": [{"prompt": "player@ubuntu:~$ ", "text": "journalctl -p err", "typed": true}, {"text": "Day 41 03:12 ubuntu systemd[1]: The power was cut: the machine stopped with no shutdown."}], "look": "jsc:guide/terminal/bash", "title": "Ubuntu"}
```

Gentoo has no journalctl, as it starts its services another way. Use last there.

```command
id: jsc:command/linux/journalctl
```

## When it was up, on any Unix

last lists the starts of the computer and the sessions opened on it, the latest first, each with when it began and when it ended. A run that says crash ended with nobody having shut the system down. -x adds the shutdowns, so you see which ones were asked for.

```command
id: jsc:command/linux/last
```

On Frames the same things are in the Event Viewer ([](jsc:event_viewer)), and on Quince's systems in the program called Console.

## If something goes wrong

> [!PROBLEM] journalctl says "No such boot ID in journal".
> The computer has not started that many times since its system was installed. journalctl --list-boots shows the starts there are.

> [!PROBLEM] journalctl prints "-- No entries --".
> Nothing fits what you asked. Leave out -p or -u, and read everything.

> [!PROBLEM] journalctl says "Unknown log level".
> After -p goes err, warning or info.

> [!SEE] jsc:system_commands, jsc:server_tools, jsc:event_viewer
