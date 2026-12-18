---
section: the_internet
order: 140
icon: jsc:mainframe
---
# Services

A service is a program the system starts by itself when it comes up, and starts again when it falls. A server's site or a program that listens on a port is usually one, so it is there without you starting it. Each system has its own way to make one.

> [!DEFINE] Service
> A program the system starts with itself and keeps running.

Table: Making a service

| System | How |
| --- | --- |
| Linux | a unit file in `/etc/systemd/system`, then `systemctl daemon-reload` and `systemctl enable --now name` |
| FreeBSD, NetBSD | a script in `/usr/local/etc/rc.d` (NetBSD `/etc/rc.d`), then `service name enable` and `service name start` |
| OpenBSD | `rcctl enable name` and `rcctl start name` |
| Frames | `sc create name binPath= C:\path\program.asm start= auto`, or the Services window |

A unit file names the program and when to start it again:

```listing
[Unit]
Description=The shop's site

[Service]
ExecStart=/root/shop.asm
Restart=on-failure
RestartSec=2

[Install]
WantedBy=multi-user.target
```

`Restart=on-failure` starts it again only when it falls, `Restart=always` whenever it ends. A program falls when it stops on an error, ends with an exit code (anything but 0), is killed at once, or runs out of memory; stopping it with `systemctl stop` or `kill` is no fall. A service that falls five times in ten seconds is left down, and `systemctl status name` shows it as failed with its last lines.

## The Services window

On Frames, Services lists the system's own services (the firewall, the task scheduler, remote control and the print spooler) and the ones installed with `sc`. Pick one to Start, Stop or Restart it; Properties sets its startup type, Automatic, Manual or Disabled, and whether it starts again when it fails.

## If something goes wrong

> [!PROBLEM] systemctl says a service failed.
> Its program fell too many times in a row. Read `systemctl status name` for its last lines, fix the program, and start it again.

> [!PROBLEM] A service does not start with the system.
> It is not enabled. Run `systemctl enable name`, `service name enable`, `rcctl enable name`, or set its startup type to Automatic.
