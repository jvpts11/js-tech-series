---
section: the_internet
order: 130
icon: jsc:mainframe
---
# Firewalls

Each system has its own firewall, as its original had in its time, and every connection in or out of the computer passes only what it lets through. A firewall has rules, each letting a port in or out or blocking it, and a policy for what no rule matches. A new system's firewall lets everything through until you set it.

> [!DEFINE] Firewall
> The part of a system that decides which connections in and out of the computer pass.

Table: Each system's firewall

| System | Firewall | How it is set |
| --- | --- | --- |
| Frames XP on | Frames Firewall with Advanced Security | its window, `wf.msc`, and `netsh advfirewall` |
| Linux | nftables | `nft` |
| FreeBSD, OpenBSD, Quince OS X | pf | `/etc/pf.conf`, loaded with `pfctl -f` |
| NetBSD | IP Filter | `/etc/ipf.conf`, loaded with `ipf -f` |
| MC-DOS, Frames 95, the classic Quince systems, Solarix 2 to 9 | none | their originals had none |

## Frames Firewall with Advanced Security

> [!DEFINE] Frames Firewall with Advanced Security
> The window where a Frames system's firewall rules are set, from Frames XP on.

Open it from the Start menu or by typing `wf.msc`. Inbound Rules and Outbound Rules list the rules, each with its name, port, profile, action and whether it is on. New Rule... in the Actions pane makes one: its name, its port (or any), TCP or UDP, Allow or Block, and the profiles it holds in. Disable Rule and Delete act on the rule picked, and Turn Firewall Off stops it all. `netsh advfirewall firewall add rule name="Shop" dir=in action=allow protocol=TCP localport=80` does the same from the Command Prompt.

## nftables, pf and IP Filter

On Linux, `nft list ruleset` shows the rules and the policies; `nft add rule inet filter input tcp dport 80 accept` lets port 80 in, and `nft chain inet filter input '{ policy drop; }'` blocks what no rule lets in.

pf and IP Filter keep their rules in a file. Write `pass in proto tcp to port 80` or `block in all` lines in it, then load it: `pfctl -f /etc/pf.conf` (and `pfctl -sr` lists what is loaded), or `ipf -Fa -f /etc/ipf.conf` (and `ipfstat -io`). In pf the last rule that matches a connection decides.

## If something goes wrong

> [!PROBLEM] A server stopped answering after a firewall change.
> A rule or the policy blocks its port coming in. List the rules and let the port in.

> [!PROBLEM] An edit to /etc/pf.conf does nothing.
> pf reads the file only when it is loaded. Run `pfctl -f /etc/pf.conf`.
