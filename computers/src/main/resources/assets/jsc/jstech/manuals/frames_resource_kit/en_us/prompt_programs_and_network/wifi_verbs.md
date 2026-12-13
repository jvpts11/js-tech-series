---
section: prompt_programs_and_network
order: 248
---
# Wi-Fi verbs: netsh wlan

A computer with a Wi-Fi card joins its network through an access point instead of a cable ([](jsc:wireless)). It joins only a Wi-Fi network you picked; on Frames you pick it from the network icon of the tray, which asks the network key the first time. From then on the computer keeps a profile of that network and joins it by itself whenever it is in reach.

netsh is the network shell of Frames, from XP on. Its wlan context came with Frames 7: on XP, netsh says it does not know wlan, and the tray is the way.

> [!DEFINE] Profile
> What Frames keeps of a Wi-Fi network it has joined: its name and its key.

{{table}} shows the wlan verbs.

Table: The wlan verbs

| Verb | What it does |
| --- | --- |
| `netsh wlan show networks` | Lists the networks in reach, with how each is secured. |
| `netsh wlan show profiles` | Lists the networks the computer keeps a profile of. |
| `netsh wlan show interfaces` | Says whether the card is on a network, which one, and its signal. |
| `netsh wlan connect name=<network>` | Joins a network the computer keeps a profile of. |

A network new to the computer has no profile, so netsh wlan connect says there is no profile for it, as on the real Frames. Join it once from the tray, and netsh joins it from then on.

```command
id: jsc:command/frames/netsh
```

## If something goes wrong

> [!PROBLEM] netsh says There is no wireless interface on the system.
> The computer has no Wi-Fi card. Put one in its expansion slots ([](jsc:wireless)).

> [!PROBLEM] netsh says There is no profile assigned to the specified interface.
> The computer has not joined that network before. Join it from the network icon of the tray, typing its key.

> [!SEE] jsc:wireless, jsc:network_verbs
