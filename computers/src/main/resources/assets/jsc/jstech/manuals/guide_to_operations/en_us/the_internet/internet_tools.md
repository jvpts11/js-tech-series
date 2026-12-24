---
section: the_internet
order: 160
icon: jsc:mainframe
---
# The internet tools

These are the commands that tell you why two computers do not hear each other. Each system has the network tools its original had, in their own words, and none of them has to be installed. You type them at the prompt of the computer whose connection you doubt. The book of each system prints every one's page, so you find them where you read about that system ([](jsc:library)).

Table: The tools

| Tool | What it does | Where |
| --- | --- | --- |
| `ipconfig`, `ip addr`, `ifconfig` | Show the computer's addresses, its gateway and its name server. | Frames; Linux; the BSDs, Solarix, PK-UX, UNIX System V |
| `ping` | Sends four echoes to a computer and times them. | Every system with a network |
| `nslookup`, `dig` | Ask the name server for a name. | Every system; dig on the Unix systems |
| `tracert`, `traceroute` | Show every network a connection crosses to reach a computer. | Frames; the Unix systems |
| `netstat` | Lists the ports the programs listen on and the connections open. | Frames, Linux, the BSDs, Solarix, PK-UX, UNIX System V |
| `nc` | Checks a port, or sends a single message to it. | Linux, the BSDs, Solarix, PK-UX |
| `curl`, `wget` | Call a URL, or save what it answers. | See [](jsc:web_and_certificates) |

## Finding a fault, step by step

Say a page on the computer named `web01` does not open. Ask one thing at a time, from the nearest to the farthest:

1. Type `ipconfig`, `ip addr` or `ifconfig -a`. Has this computer an address? With none, it is on no network.
2. Type `ping web01`. An answer means that the name is known, and that the computer is on.
3. Type `nslookup web01` if ping does not find the name. It says which address the name server gives for it.
4. Type `nc -zv web01` and the number of the port, such as port 80. It says whether that port is open. A closed port means that no program listens there, or that a firewall is in the way ([](jsc:firewalls)).
5. On web01 itself, type `netstat`. It lists the ports its programs listen on.

A call takes about 0.4 ms inside a network, 18 ms more for every border it crosses, and a telephone call adds the modems' lag ([](jsc:dial_up)).

## If something goes wrong

> [!PROBLEM] The prompt does not know the command.
> Some tools exist only while the computer is on a network, and each system has its own names for them. Check the cable, then the table above.

> [!PROBLEM] ping says the host could not be found.
> The name is not known on this network. Use the full name of a computer of another network, with its domain.

> [!PROBLEM] traceroute stops at a border.
> The far network gives this one no way in: no federation, or no right on its gateway's port.

> [!SEE] jsc:addresses, jsc:names_and_domains, jsc:ports_and_forwarding
