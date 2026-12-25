---
section: shell_commands
order: 260
---
# sudo, systemctl and the Data Compressor

These three are for whoever looks after a Linux computer: sudo runs a command as its administrator, systemctl minds the services that run behind the prompt, and datacomp says what the Data Compressor of a storage server is doing.

## sudo

sudo runs a command as the administrator, root, or as the user you name with -u. You are allowed every command here with or without it, so you never need it. It is there for the commands you copy from elsewhere, which often begin with it, to work as they are written: sudo apt install vim does the same as apt install vim.

```command
id: jsc:command/linux/sudo
```

## systemctl

A service is a program the system runs behind the prompt, such as the one that answers ssh or the one that runs your scheduled lines. systemctl manages them on every Linux but Gentoo, which has rc-service and rc-update for that ([](jsc:root_and_services)), with rc-status to list them ([](jsc:process_tools)). The BSDs have service and rcctl instead.

{{table}} shows what to type.

Table: What systemctl does

| Type | What it does |
| --- | --- |
| `systemctl` | Lists the services, with whether each is loaded and running. |
| `systemctl status cron` | Says the same of one service. For one of your own, it adds its memory and the last lines of its log. |
| `systemctl start cron` | Starts a service now. stop and restart stop it and start it again. |
| `systemctl enable --now shop` | Has a service of your own start with the system, and starts it now. disable takes that back. |
| `systemctl daemon-reload` | Reads the unit files again, after you changed one. |
| `systemctl is-active cron` | Answers active or inactive, for a script you write to test. |

The service that runs your scheduled lines is named cron on Ubuntu, Debian and NixOS, crond on Fedora and cronie on Arch Linux and CachyOS; stop it, and no scheduled line runs. The one that lets other computers in is ssh on Ubuntu and Debian and sshd on the others.

You can make a service of your own program too: write a unit file for it in /etc/systemd/system ([](jsc:services)).

```command
id: jsc:command/linux/systemctl
```

## datacomp

The Data Compressor is a package you install on a server: it packs the items kept on the server's bay drives, a fifth more on each drive, at two more ticks for every read. Its package is named datacomp too ([](jsc:software_commands)). Type datacomp status to see whether it is packing, which drives it acts on and how much it has packed so far. On a server with no drive bays it is installed all the same and stays idle, and installing it there says so.

```command
id: jsc:command/linux/datacomp
```

## If something goes wrong

> [!PROBLEM] systemctl says a unit could not be found.
> Type systemctl alone and copy the name from the first column. A unit file you have just written needs systemctl daemon-reload first.

> [!PROBLEM] systemctl says a job failed because the control process exited with error code.
> The program would not start. Type systemctl status and the service, and read the last lines of its log.

> [!PROBLEM] The shell does not find datacomp.
> The Data Compressor is not installed on this server. Install it, then type the command again.

> [!SEE] jsc:services, jsc:processes_and_jobs
