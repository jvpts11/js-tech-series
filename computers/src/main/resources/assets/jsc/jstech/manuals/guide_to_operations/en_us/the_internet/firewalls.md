---
section: the_internet
order: 130
icon: jsc:mainframe
---
# Firewalls

A firewall decides who may talk to a computer. Each system has its own, as its original had in its time, and every connection in or out of the computer passes only what it lets through. A firewall has rules, each letting a port in or out or blocking it, and a policy for what no rule matches.

You need to set nothing to start with: a new system's firewall lets everything through until you set it. You come here to close a server to everything but the ports it serves, most of all when other networks reach yours ([](jsc:ports_and_forwarding)).

> [!DEFINE] Firewall
> The part of a system that decides which connections in and out of the computer pass.

Table: Each system's firewall

| System | Firewall | How it is set |
| --- | --- | --- |
| Frames 7 on | Frames Firewall with Advanced Security | its window, `wf.msc`, and `netsh advfirewall` |
| Frames XP | Frames Firewall | `netsh advfirewall` |
| Linux | nftables | `nft` |
| FreeBSD, OpenBSD | pf | `/etc/pf.conf`, loaded with `pfctl -f` |
| NetBSD | IP Filter | `/etc/ipf.conf`, loaded with `ipf -f` |
| Quince OS X on, Solarix 10 on, PK-UX | always open | nothing to set: everything passes |
| MC-DOS, MC-NET, Frames 95, Quince System, Quince OS 9, UNIX System V, Solarix 2 to 9 | none | their originals had none |

## Frames Firewall with Advanced Security

> [!DEFINE] Frames Firewall with Advanced Security
> The window where a Frames system's firewall rules are set, from Frames 7 on.

Open it from the Start menu or by typing `wf.msc`. Inbound Rules and Outbound Rules list the rules, each with its name, port, profile, action and whether it is on. To let a port in:

1. Pick Inbound Rules, and press New Rule... in the Actions pane.
2. Type a name, the port (or any) and whether it is TCP or UDP.
3. Choose Allow or Block, and the profiles it holds in.
4. Press OK. The rule is in the list, and it holds at once.

Disable Rule and Delete act on the rule picked, and Turn Firewall Off stops it all. `netsh advfirewall firewall add rule name="Shop" dir=in action=allow protocol=TCP localport=80` does the same from the Command Prompt.

## nftables, pf and IP Filter

On Linux, `nft list ruleset` shows the rules and the policies; `nft add rule inet filter input tcp dport 80 accept` lets port 80 in, and `nft chain inet filter input '{ policy drop; }'` blocks what no rule lets in. Let port 22 in before you drop the rest, or you lose ssh.

pf and IP Filter keep their rules in a file. Write `pass in proto tcp to port 80` or `block in all` lines in it, then load it: `pfctl -f /etc/pf.conf` (and `pfctl -sr` lists what is loaded), or `ipf -Fa -f /etc/ipf.conf` (and `ipfstat -io`). In pf the last rule that matches a connection decides.

## The ports other computers come in by

Two things a computer offers its network come in by ports of their own, which its firewall can close. {{table}} shows them.

Table: What closing a port stops

| Port | What comes in there | When it is closed |
| --- | --- | --- |
| 22 | The secure shell (ssh) and Courier's playbooks | ssh answers "Connection timed out", and Courier calls the computer unreachable. |
| 445 | The folders a Frames computer shares | Nobody sees or opens them. |
| 2049 | The folders a Linux, a BSD or another UNIX computer shares | Nobody sees or opens them. |

The port has to be open at both ends: let in on the computer that is reached, and out on the one that reaches it. To refuse the others altogether, whatever the port, use `config remote off` ([](jsc:remote_access)).

## If something goes wrong

> [!PROBLEM] A server stopped answering after a firewall change.
> A rule or the policy blocks its port coming in. List the rules and let the port in.

> [!PROBLEM] You closed port 22 and cannot reach a server by ssh any more.
> Work at its own monitor, or by its remote access controller ([](jsc:server_controller)), and let the port in again.

> [!PROBLEM] An edit to /etc/pf.conf does nothing.
> pf reads the file only when it is loaded. Run `pfctl -f /etc/pf.conf`.

> [!SEE] jsc:ports_and_forwarding, jsc:remote_access, jsc:services
