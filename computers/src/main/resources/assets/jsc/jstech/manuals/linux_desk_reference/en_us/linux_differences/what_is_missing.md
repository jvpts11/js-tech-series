---
section: linux_differences
order: 294
---
# What a Linux here does not have, and why

Many commands you may know from other Linux systems are not in the shell here. Most of them would have nothing to do: there are no user accounts yet, and files keep no permissions. The table lists the common ones, and what to do instead.

Nothing in this world logs in with a password yet, so a step that set one would be setting nothing. Every command runs as the user player, and there is no other user to switch to.

{{table}} shows the commands you may expect.

Table: Commands you may expect

| Command | What to do here |
| --- | --- |
| `su, useradd, usermod, adduser` | There are no other users. Every command runs as player. |
| `chmod, chown` | The shell keeps no file permissions to change. |
| `journalctl`, on Gentoo | Type last for when the computer was up and how it went down ([](jsc:system_log)). |
| `systemctl`, on Gentoo | Gentoo runs its services with OpenRC: use rc-service, rc-update and rc-status ([](jsc:root_and_services)). |
| `ifconfig` | Type ip ([](jsc:internet_commands)). |
| `shutdown, poweroff` | Use the power button of the computer. To restart it, type reboot. |
| `nano` | Install vim or emacs, or use the desktop's own editor ([](jsc:editors_overview)). |
| `git` | Knot does its work here ([](jsc:knot_and_knothub)). |
| `docker, kubectl` | harborer and helmsman ([](jsc:containers_and_helmsman)). |

Some commands are here, and do less than you may expect:

- sudo runs the command after it, and changes nothing else: player may do everything already. So a line copied from elsewhere, with sudo in front, works as it is ([](jsc:root_services_and_compressor)).
- passwd sets no user's password. It sets the admin password a server asks a Cluster Manager for, and works on a server alone ([](jsc:ai_and_supercomputers_at_the_prompt)).
- systemctl lists, starts and stops the services of the system ([](jsc:root_services_and_compressor)). A service you install starts by itself, so most of the time you do not need it.

When a command is missing, the shell says "command not found" with the word you typed, and adds a dim line: "type 'help' to list commands".

## If something goes wrong

> [!PROBLEM] bash: chmod: command not found
> There are no file permissions to change in this world.

> [!PROBLEM] bash: vim: command not found
> The command is a program's, and the program is not installed. Install it with your package manager ([](jsc:apt), [](jsc:dnf)).

> [!PROBLEM] command not found, for a command another page shows.
> It belongs to another system: each family has its own words. Type help, or apropos and a word for what you want to do ([](jsc:whatis_and_apropos)).

> [!SEE] jsc:apt, jsc:dnf
