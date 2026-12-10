---
section: openbsd_guards
order: 412
---
# pf, the firewall

pf is OpenBSD's firewall: the part of the system that decides what the network may bring in and send out. It always runs, you find its rules in /etc/pf.conf, and the installed rules block what comes in unasked for and let the rest pass.

```conf /etc/pf.conf
# See pf.conf(5) and /etc/examples/pf.conf

set skip on lo

block return    # block stateless traffic
pass            # establish keep-state
```

> [!DEFINE] Firewall
> What decides, connection by connection, what a computer lets in from its network and lets out.

pfctl -si says how long pf has run and what its state table holds: how many connections it keeps, and how many it has searched, added and removed. What its rules let through and what they stop comes with the network's own security.

```command
id: jsc:command/openbsd/pfctl
```

> [!SEE] jsc:openbsd_doas, jsc:openbsd_daemons
