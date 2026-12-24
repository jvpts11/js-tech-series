---
section: prompt_programs_and_network
order: 245
---
# Internet verbs: ipconfig, ping and the rest

These verbs tell you why one computer does not reach another, or why a website does not open. Every computer of a network has an address and a hostname, and the network's DNS turns one into the other ([](jsc:addresses)). With them you see this computer's addresses, ask whether another answers, follow names and look at ports.

They need the computer to be on a network, and there is nothing to install. MC-DOS has only ping and nslookup.

When something does not answer, go through it in this order:

1. Type ipconfig. With an IPv4 Address on the list, this computer is on its network.
2. Type ping and the name of the other computer. Replies mean that the way is open and it is on.
3. If ping cannot find the name, type nslookup and the name, to see what the DNS says of it.
4. If the computer answers and its program does not, type netstat -a on that computer, and see whether the program listens on its port.
5. If it listens and still nothing comes, look at the firewall on the way ([](jsc:firewalls)).

Table: The verbs, and the editions that have them

| Verb | What it does | From |
| --- | --- | --- |
| `ipconfig` | Shows this computer's address and the gateway; with /all, its name and the DNS too. | Frames 95 |
| `ping` | Asks a computer four times whether it answers. | Frames 95, MC-DOS |
| `nslookup` | Asks the DNS what a name is. | Frames 95, MC-DOS |
| `tracert` | Shows the networks on the way to a computer of another network. | Frames 95 |
| `netstat` | Lists the connections open here; with -a, the ports the programs listen on too. | Frames 95 |
| `sc` | Installs a program as a service, and starts, stops and sets it. | Frames 95 |
| `certutil` | Adds a root certificate to the trusted store. | Frames 95 |
| `services.msc` | Opens Services, which does in a window what sc does. | Frames XP |
| `wf.msc` | Opens Frames Firewall with Advanced Security. | Frames 7 |
| `curl` | Calls a URL and prints the answer. | Frames 10 |

## Addresses and names

```command
id: jsc:command/frames/ipconfig
```

```command
id: jsc:command/frames/ping
```

```command
id: jsc:command/frames/nslookup
```

```command
id: jsc:command/frames/tracert
```

## Ports and services

netstat works with the ports, the numbered doors a computer's programs listen at ([](jsc:ports_and_forwarding)).

```command
id: jsc:command/frames/netstat
```

A service is a program that runs in the background, with no window and nobody at the computer ([](jsc:services)).

```command
id: jsc:command/frames/sc
```

```command
id: jsc:command/frames/services.msc
```

The firewall's rules say what may come in ([](jsc:firewalls)). From Frames XP on, netsh advfirewall sets them at the prompt ([](jsc:wifi_verbs)).

```command
id: jsc:command/frames/wf.msc
```

## The web

certutil -addstore Root and a certificate file adds another network's root certificate to the trusted store, so that HTTPS to its servers is trusted ([](jsc:web_and_certificates)).

```command
id: jsc:command/frames/certutil
```

```command
id: jsc:command/frames/curl
```

## If something goes wrong

> [!PROBLEM] ping says "Ping request could not find host NAME. Please check the name and try again."
> No computer of the network holds that name. Check the other computer's name, or use its address, which ipconfig shows when you type it there.

> [!PROBLEM] ping says "Request timed out."
> The name is right, but the computer does not answer. It is off, or the line to it is cut.

> [!PROBLEM] The prompt does not know ipconfig or ping.
> The computer is on no network. Join it to one ([](jsc:data_cables)).

> [!SEE] jsc:addresses, jsc:names_and_domains, jsc:network_verbs
