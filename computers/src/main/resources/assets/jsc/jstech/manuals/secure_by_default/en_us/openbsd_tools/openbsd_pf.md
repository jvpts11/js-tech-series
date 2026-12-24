---
section: openbsd_guards
order: 412
---
# pf, the firewall

pf is OpenBSD's firewall: the part of the system that decides what the network may bring in and send out. It always runs, and you find its rules in /etc/pf.conf, one to a line. Each line passes or blocks something, and the last line that matches a connection decides it: so the rules a new system comes with, which end in pass, let everything through until you write your own.

```conf /etc/pf.conf
# See pf.conf(5) and /etc/examples/pf.conf

set skip on lo

block return    # block stateless traffic
pass            # establish keep-state
```

> [!DEFINE] Firewall
> What decides, connection by connection, what a computer lets in from its network and lets out.

## Closing the door

Say your computer serves a website and you reach it by ssh, and nothing else should come in:

1. Open /etc/pf.conf in an editor ([](jsc:terminal_editors)).
2. At its end, under the line pass, write block in all: from there on, nothing comes in, and what goes out still passes.
3. Under that, write pass in proto tcp to port 22 for ssh, and pass in proto tcp to port 80 for the website.
4. Type pfctl -f /etc/pf.conf to load the file. Until you do, nothing has changed.
5. Type pfctl -sr to read back the rules pf runs by.

{{table}} shows what pfctl does.

Table: What pfctl does

| Typed | What it does |
| --- | --- |
| `pfctl -f /etc/pf.conf` | Loads the rules of the file in place of the old ones. |
| `pfctl -sr` | Lists the rules pf runs by. |
| `pfctl -si` | Says how long pf has run and what its state table holds: the connections it keeps, and how many it has searched, added and removed. |
| `pfctl -d` | Switches pf off, and everything passes; `pfctl -e` switches it on again. |
| `pfctl -F all` | Clears the rules, so everything passes. |

```command
id: jsc:command/openbsd/pfctl
```

## If something goes wrong

> [!PROBLEM] You wrote a rule and nothing changed.
> pf reads its file only when it is told to. Type pfctl -f /etc/pf.conf.

> [!PROBLEM] ssh to this computer answers Connection timed out.
> A rule blocks port 22. Sit at the computer itself, let the port in, and load the file again.

> [!SEE] jsc:openbsd_doas, jsc:openbsd_daemons, jsc:firewalls
