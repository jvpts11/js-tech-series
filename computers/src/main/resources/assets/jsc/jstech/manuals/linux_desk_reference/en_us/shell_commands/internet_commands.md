---
section: shell_commands
order: 258
---
# The internet from the prompt

These commands find out why two computers do not talk to each other, and call the web servers of your network. Every computer of a network has an address and a hostname, and the network's DNS, the service that knows the names, answers for them ([](jsc:addresses)). The commands come with the system, and most of them exist only while the computer is on a network.

The pages here are those of Linux. {{table}} says what the other systems call each one.

Table: The same tools on each system

| To see | Linux | The BSDs | Solarix, PK-UX and UNIX System V |
| --- | --- | --- | --- |
| Your own addresses | `ip addr` | `ifconfig` | `ifconfig -a` |
| Whether a computer answers | `ping` | `ping` | `ping` |
| What a name is | `nslookup, dig` | `nslookup, dig` | `nslookup, dig` |
| The ports in use | `netstat` | `netstat` | `netstat` |
| The rules of the firewall | `nft` | `pfctl`, and `ipfstat` on NetBSD | none |

When a computer does not answer, ask from the nearest thing to the farthest:

1. Type ip addr. It shows this computer's address; if the shell does not find ip, the computer is on no network.
2. Type ping and the other computer's hostname, such as ping vault. If it answers, the name and the way are good.
3. Type nslookup and the name, if ping does not know it. It shows the address the DNS has for that name.
4. Type nc -zv, the name and a port, to ask whether a program there listens on it.

## Addresses and names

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

## Ports

A port is a numbered door of a computer that a program listens at ([](jsc:ports_and_forwarding)). netstat lists the ports this computer's programs listen on and the connections they have open; nc asks whether a port of another computer is open, or sends it one message.

```command
id: jsc:command/linux/netstat
```

```command
id: jsc:command/linux/nc
```

## Web servers

curl calls a URL in any method and prints what the server answers, and wget saves it to a file ([](jsc:web_and_certificates)). UNIX System V and PK-UX have neither. update-ca-certificates trusts the certificate authorities whose root certificates are put in /usr/local/share/ca-certificates, so HTTPS to another network's servers is trusted.

```command
id: jsc:command/linux/curl
```

```command
id: jsc:command/linux/wget
```

```command
id: jsc:command/linux/update-ca-certificates
```

## The firewall and the modem

nft lists and sets the firewall's rules: what may come into this computer, by port ([](jsc:firewalls)).

```command
id: jsc:command/linux/nft
```

With a modem card in the computer, wvdial dials another network's modem, pppd answers calls, and poff hangs up. The number to dial goes in the file /etc/wvdial.conf first ([](jsc:dial_up)).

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

> [!PROBLEM] The shell does not find ip, ping or netstat.
> The computer is on no network, or its system calls the tool another name, as the table shows. Type net to see whether it has a network.

> [!PROBLEM] ping says Name or service not known, or nslookup says Non-existent domain.
> No computer of the network holds that hostname. Check the name with hostname on the other computer, or use its address. A computer of another network needs its full name, with the domain ([](jsc:names_and_domains)).

> [!PROBLEM] ping finds the computer, but no echo comes back.
> It is switched off. Turn it on. If it answers ping but not nc, no program listens on that port, or a firewall closes it ([](jsc:firewalls)).

> [!PROBLEM] curl says SSL certificate problem: unable to get local issuer certificate.
> The server's certificate comes from another network's authority. Put that authority's root certificate in /usr/local/share/ca-certificates and run update-ca-certificates, or call with -k to take it as it is.

> [!SEE] jsc:network_commands, jsc:internet_tools, jsc:addresses
