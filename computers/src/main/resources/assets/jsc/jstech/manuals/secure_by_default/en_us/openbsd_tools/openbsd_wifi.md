---
section: openbsd_tools
order: 416
---
# Wi-Fi on OpenBSD

A computer with a Wi-Fi card reaches its network through an access point in reach ([](jsc:wireless)). On OpenBSD the card is wlan0, and ifconfig is how you look at it and join a Wi-Fi with it.

{{table}} shows ifconfig and the Wi-Fi.

Table: ifconfig and the Wi-Fi

| Typed | What it does |
| --- | --- |
| `ifconfig wlan0` | The card: whether it is up, and the Wi-Fi it is on. |
| `ifconfig wlan0 up` | Switches the card on; down switches it off. |
| `ifconfig wlan0 list scan` | Lists the Wi-Fi in reach, with its name, its channel and how strong it is. |
| `ifconfig wlan0 ssid <name>` | Joins an open Wi-Fi by its name. |

At the prompt, OpenBSD joins only an open Wi-Fi. A Wi-Fi that asks for a password is joined from a desktop: click the network icon on its panel, pick the Wi-Fi and type the password ([](jsc:openbsd_desktop)). Once joined, the computer joins it again by itself whenever it is in reach.

```command
id: jsc:command/openbsd/ifconfig
```

## If something goes wrong

> [!PROBLEM] ifconfig says interface wlan0 does not exist.
> The computer has no Wi-Fi card. Put one in a free slot of its board.

> [!PROBLEM] The Wi-Fi is listed, and joining it does nothing.
> It asks for a password. Join it from a desktop's network icon.

> [!SEE] jsc:wireless, jsc:openbsd_swap_net_raid
