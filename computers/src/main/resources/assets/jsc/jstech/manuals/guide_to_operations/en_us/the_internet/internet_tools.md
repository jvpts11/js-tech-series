---
section: the_internet
order: 160
icon: jsc:mainframe
---
# The internet tools

Each system has the network tools its original had, in their own words. The book of each system prints every one's page, so you find them where you read about that system.

Table: The tools

| Tool | What it does | Where |
| --- | --- | --- |
| `ipconfig`, `ip addr`, `ifconfig` | Show the computer's addresses, its gateway and its name server. | Frames; Linux; the BSDs, Solarix, PK-UX |
| `ping` | Sends four echoes to a computer and times them. | Every system with a network |
| `nslookup`, `dig` | Ask the name server for a name. | Every system; dig on the Unix systems |
| `tracert`, `traceroute` | Show every network a connection crosses to reach a computer. | Frames; the Unix systems |
| `netstat` | Lists the ports the programs listen on and the connections open. | Frames, Linux, FreeBSD, NetBSD, Solarix, PK-UX |
| `nc` | Checks a port, or sends a single message to it. | Linux, the BSDs, Solarix, PK-UX |
| `curl`, `wget` | Call a URL, or save what it answers. | See [](jsc:web_and_certificates) |

A call takes about 0.4 ms inside a network, 18 ms more for every border it crosses, and a telephone call adds the modems' lag ([](jsc:dial_up)).

## If something goes wrong

> [!PROBLEM] ping says the host could not be found.
> The name is not known on this network. Use the full name of a computer of another network, with its domain.

> [!PROBLEM] traceroute stops at a border.
> The far network gives this one no way in: no federation, or no right on its gateway's port.
