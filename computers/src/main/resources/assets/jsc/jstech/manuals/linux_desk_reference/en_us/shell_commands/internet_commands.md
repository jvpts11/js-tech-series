---
section: shell_commands
order: 258
---
# The internet from the prompt

Every computer of a network has an address and a hostname, and the network's DNS answers for them ([](jsc:addresses)). These commands show you this computer's addresses, ask whether another answers, follow names, look at ports, call web servers and set the firewall.

ip addr shows this computer's address on the network, and ip route the gateway its traffic leaves by. ping asks a computer, by its hostname or its address, whether it answers; nslookup and dig ask the DNS what a name is; traceroute shows the networks on the way to a computer of another network.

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

netstat lists the ports this computer's programs listen on and the connections they have open ([](jsc:ports_and_forwarding)); nc asks whether a port of another computer is open, or sends it one message.

```command
id: jsc:command/linux/netstat
```

```command
id: jsc:command/linux/nc
```

curl calls a URL in any method and prints what the server answers, and wget saves it to a file ([](jsc:web_and_certificates)). update-ca-certificates trusts the certificate authorities whose root certificates are put in /usr/local/share/ca-certificates, so HTTPS to another network's servers is trusted.

```command
id: jsc:command/linux/curl
```

```command
id: jsc:command/linux/wget
```

```command
id: jsc:command/linux/update-ca-certificates
```

nft lists and sets the firewall's rules: what may come into this computer, by port ([](jsc:firewalls)).

```command
id: jsc:command/linux/nft
```

With a modem card, wvdial dials another network's modem, pppd answers calls, and poff hangs up ([](jsc:dial_up)).

```command
id: jsc:command/linux/wvdial
```

```command
id: jsc:command/linux/pppd
```

```command
id: jsc:command/linux/poff
```

## If something goes wrong

> [!PROBLEM] ping or nslookup says Name or service not known.
> No computer of the network holds that hostname. Check the name with hostname on the other computer, or use its address.

> [!PROBLEM] curl says the server's certificate is not trusted.
> The server's certificate comes from another network's authority. Put that authority's root certificate in /usr/local/share/ca-certificates and run update-ca-certificates, or call with -k.
