---
section: openbsd_tools
order: 415
---
# ping, dig, curl, nc and ppp

Every computer of a network has an address and a hostname, and the network's DNS answers for them ([](jsc:addresses)). On OpenBSD you ask after them with these.

ping asks a computer, by its hostname or its address, whether it answers; nslookup and dig ask the DNS what a name is; traceroute shows the networks on the way to a computer of another network.

```command
id: jsc:command/openbsd/ping
```

```command
id: jsc:command/openbsd/nslookup
```

```command
id: jsc:command/openbsd/dig
```

```command
id: jsc:command/openbsd/traceroute
```

nc asks whether a port of another computer is open, or sends it one message ([](jsc:ports_and_forwarding)); curl calls a URL in any method and prints the answer ([](jsc:web_and_certificates)).

```command
id: jsc:command/openbsd/nc
```

```command
id: jsc:command/openbsd/curl
```

With a modem card, ppp dials another network's modem with a label of /etc/ppp/ppp.conf, and pppctl hangs up or says whom the modem is talking to ([](jsc:dial_up)).

```command
id: jsc:command/openbsd/ppp
```

```command
id: jsc:command/openbsd/pppctl
```

> [!SEE] jsc:addresses, jsc:names_and_domains, jsc:openbsd_pf
