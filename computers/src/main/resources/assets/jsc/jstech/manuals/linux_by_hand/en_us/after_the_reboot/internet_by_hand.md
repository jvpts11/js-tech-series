---
section: after_the_reboot
order: 332
---
# The internet on a system built by hand

A system installed by hand joins its network like any other: on a data cable it has an address and a hostname, and the network's DNS answers for it ([](jsc:addresses)). The tools you use are the ones every Linux has.

ip addr and ip route show the address and the gateway; ping asks a computer whether it answers; nslookup and dig ask the DNS; traceroute shows the way to another network.

```command
id: jsc:command/linux/ip
```

```command
id: jsc:command/linux/ping
```

```command
id: jsc:command/linux/nslookup
```

```command
id: jsc:command/linux/dig
```

```command
id: jsc:command/linux/traceroute
```

netstat lists the ports listened on and the connections open, and nc tries a port of another computer ([](jsc:ports_and_forwarding)).

```command
id: jsc:command/linux/netstat
```

```command
id: jsc:command/linux/nc
```

curl and wget call web servers; update-ca-certificates trusts another network's certificate authority ([](jsc:web_and_certificates)). nft sets the firewall ([](jsc:firewalls)).

```command
id: jsc:command/linux/curl
```

```command
id: jsc:command/linux/wget
```

```command
id: jsc:command/linux/update-ca-certificates
```

```command
id: jsc:command/linux/nft
```

With a modem card, wvdial dials, pppd answers and poff hangs up ([](jsc:dial_up)).

```command
id: jsc:command/linux/wvdial
```

```command
id: jsc:command/linux/pppd
```

```command
id: jsc:command/linux/poff
```
