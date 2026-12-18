---
section: prompt_programs_and_network
order: 245
---
# Internet verbs: ipconfig, ping and the rest

Every computer of a network has an address and a hostname, and the network's DNS answers for them ([](jsc:addresses)). These verbs show you this computer's addresses, ask whether another answers, follow names and look at ports; MC-DOS has ping and nslookup as well.

ipconfig shows this computer's address and the gateway, ping asks a computer whether it answers, nslookup asks the DNS what a name is, and tracert shows the networks on the way to a computer of another network.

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

netstat lists the ports this computer's programs listen on and the connections they have open ([](jsc:ports_and_forwarding)).

```command
id: jsc:command/frames/netstat
```

sc installs a program as a service and starts, stops and sets it, and services.msc opens Services, which does the same in a window ([](jsc:services)). wf.msc opens Frames Firewall with Advanced Security, where the rules say what may come in ([](jsc:firewalls)).

```command
id: jsc:command/frames/sc
```

```command
id: jsc:command/frames/services.msc
```

```command
id: jsc:command/frames/wf.msc
```

certutil -addstore Root adds another network's root certificate to the trusted store, so HTTPS to its servers is trusted; Frames 10 and later also have curl, which calls a URL and prints the answer ([](jsc:web_and_certificates)).

```command
id: jsc:command/frames/certutil
```

```command
id: jsc:command/frames/curl
```

## If something goes wrong

> [!PROBLEM] ping says Ping request could not find host.
> No computer of the network holds that name. Check the other computer's name, or use its address from ipconfig.
