---
section: fed_program_parts
order: 604
---
# The borderlink command

At the gateway's prompt, the borderlink command does what the window does. Every form starts with the word borderlink.

Table: The forms of the command

| Typed | What it does |
| --- | --- |
| `borderlink` | Lists the four ports and how their lines stand; borderlink ports does the same. |
| `borderlink port 2` | Shows port 2: its line and speed, its state, the far network, and what it allows. |
| `borderlink port 2 fill on` | Turns one switch of port 2 on; off turns it off. |
| `borderlink log` | Shows the gateway's own lines of the network's log. |

The switches you name are see, take, send (or receive), craft, fill, craftfor, store, call, relay and on. What each allows is in the table of the rights ([](jsc:fed_rights_table)).

```command
id: jsc:command/mc_net/borderlink
```

## If something goes wrong

> [!PROBLEM] The command says this machine is not a WAN Gateway Computer.
> Type it at the gateway's own prompt.

> [!PROBLEM] The command says there is no such port.
> A gateway has four ports, numbered 1 to 4: name one of them.

> [!PROBLEM] The command says the port has no card.
> Put a WAN Interface Card in the gateway: the first works port 1, the second port 2.

> [!SEE] jsc:fed_borderlink_window, jsc:fed_rights_table
