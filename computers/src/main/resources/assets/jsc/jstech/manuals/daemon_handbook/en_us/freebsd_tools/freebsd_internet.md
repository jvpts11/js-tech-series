---
section: freebsd_tools
order: 341
---
# The internet from the prompt

Every computer of a network has an address and a hostname, and the network's DNS answers for them ([](jsc:addresses)). FreeBSD gives you these tools for it, and NetBSD, Quince and the other Unixes of this book have the ones their originals had: each page says which systems run it.

ping asks a computer, by its hostname or its address, whether it answers; nslookup and dig ask the DNS what a name is; traceroute shows the networks on the way to a computer of another network.

```command
id: jsc:command/freebsd/ping
```

```command
id: jsc:command/freebsd/nslookup
```

```command
id: jsc:command/freebsd/dig
```

```command
id: jsc:command/freebsd/traceroute
```

netstat lists the ports this computer's programs listen on and the connections they have open; nc asks whether a port of another computer is open, or sends it one message ([](jsc:ports_and_forwarding)).

```command
id: jsc:command/freebsd/netstat
```

```command
id: jsc:command/freebsd/nc
```

curl calls a URL in any method and prints the answer, and wget saves it to a file. certctl trust adds another network's root certificate to the trust store, so HTTPS to its servers is trusted ([](jsc:web_and_certificates)).

```command
id: jsc:command/freebsd/curl
```

```command
id: jsc:command/freebsd/wget
```

```command
id: jsc:command/freebsd/certctl
```

pfctl loads and shows the firewall's rules, pf's, as OpenBSD's does ([](jsc:firewalls)).

```command
id: jsc:command/freebsd/pfctl
```

With a modem card, ppp dials another network's modem with a label of /etc/ppp/ppp.conf, and pppctl hangs up or says whom the modem is talking to ([](jsc:dial_up)).

```command
id: jsc:command/freebsd/ppp
```

```command
id: jsc:command/freebsd/pppctl
```

## If something goes wrong

> [!PROBLEM] ping gets no answer from a computer you know is on.
> The two computers are not on the same network, or a firewall on the way drops it. Ask the DNS for the name with nslookup, then look at the rules with pfctl -sr ([](jsc:firewalls)).

> [!PROBLEM] The commands say this computer is on no network.
> No cable and no Wi-Fi joins it to a Mainframe's network. Join it to one first ([](jsc:first_network), [](jsc:freebsd_wifi)).

> [!SEE] jsc:internet_tools, jsc:internet_commands
