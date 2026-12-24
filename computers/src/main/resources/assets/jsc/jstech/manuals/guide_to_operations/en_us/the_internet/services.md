---
section: the_internet
order: 140
icon: jsc:mainframe
---
# Services

A service is a program the system starts by itself when it comes up, and starts again when it falls. A server's site or a program that listens on a port is usually one, so it is there without you starting it. Each system has its own way to make one.

> [!DEFINE] Service
> A program the system starts with itself and keeps running.

You need a program that is already built, an .asm file on the server's disk ([](jsc:sigma_compile)), and a system that keeps services: Linux, a BSD or Frames. The network's own services, such as the Messenger Service, need none of this: you install them, and they run ([](jsc:network_services)).

Table: Making a service

| System | How |
| --- | --- |
| Linux, but for Gentoo | a unit file in `/etc/systemd/system`, then `systemctl daemon-reload` and `systemctl enable --now name` |
| Gentoo | a script in `/etc/init.d`, then `rc-update add name` and `rc-service name start` |
| FreeBSD, NetBSD | a script in `/usr/local/etc/rc.d` (NetBSD `/etc/rc.d`), then `service name enable` and `service name start` |
| OpenBSD | `rcctl enable name` and `rcctl start name` |
| Frames | `sc create name binPath= C:\path\program.asm start= auto`, or the Services window |

## On Linux, step by step

A unit file names the program and when to start it again. This one runs a shop's site:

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

1. Write it with an editor as `/etc/systemd/system/shop.service`.
2. Type `systemctl daemon-reload`, so that the system reads the new file.
3. Type `systemctl enable --now shop`. It starts now, and with the system from then on.
4. Type `systemctl status shop`. It works when the answer says active (running).

`Restart=on-failure` starts it again only when it falls, `Restart=always` whenever it ends. A program falls when it stops on an error, ends with an exit code (anything but 0), is killed at once, or runs out of memory; stopping it with `systemctl stop` or `kill` is no fall. A service that falls five times in ten seconds is left down, and `systemctl status name` shows it as failed with its last lines.

## On Gentoo

Gentoo has no unit files and no systemctl. Its services are scripts, read by OpenRC. The same shop, in `/etc/init.d/shop`:

```listing
#!/sbin/openrc-run
description="The shop's site"
command="/root/shop.asm"
supervisor=supervise-daemon
respawn_delay=2
```

1. Write the script with an editor. The service takes the file's name, shop.
2. Type `rc-update add shop`, so that it starts with the system.
3. Type `rc-service shop start`, to start it now.
4. Type `rc-service shop status`. It works when the answer says started.

With `supervisor=supervise-daemon` the program is started again whenever it ends, after `respawn_delay` seconds. Leave the line out for a program that runs once. What the program is given after its name goes in `command_args`.

## The Services window

On Frames XP and newer, Services lists the system's own services (the firewall, the task scheduler, remote control and the print spooler) and the ones installed with `sc`. Pick one to Start, Stop or Restart it; Properties sets its startup type, Automatic, Manual or Disabled, and whether it starts again when it fails.

## If something goes wrong

> [!PROBLEM] systemctl says a service failed.
> Its program fell too many times in a row. Read `systemctl status name` for its last lines, fix the program, and start it again.

> [!PROBLEM] A service does not start with the system.
> It is not enabled. Run `systemctl enable name`, `rc-update add name`, `service name enable`, `rcctl enable name`, or set its startup type to Automatic.

> [!PROBLEM] systemctl does not find the service you wrote.
> Run `systemctl daemon-reload` after writing the file, and check that its name ends in .service.

> [!PROBLEM] sc create says the parameter is incorrect.
> binPath= takes the program's full path, with the drive, and a space after the equals sign.

> [!SEE] jsc:web_and_certificates, jsc:websites, jsc:firewalls
