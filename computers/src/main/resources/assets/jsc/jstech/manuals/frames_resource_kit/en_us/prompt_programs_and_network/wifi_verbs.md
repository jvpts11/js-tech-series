---
section: prompt_programs_and_network
order: 248
---
# Wi-Fi verbs: netsh wlan

netsh is the network shell of Frames, and its wlan part shows the Wi-Fi networks in reach and joins one, from the prompt. For that the computer needs a Wi-Fi card in it, and an access point within reach: that is how a computer joins its network with no cable ([](jsc:wireless)).

A computer joins only a Wi-Fi network you picked. The first time, pick it from the network icon of the tray, which asks the network key. From then on the computer keeps a profile of that network, and joins it by itself whenever it is in reach.

netsh comes with Frames XP and later. Its wlan context came with Frames 7: on XP, netsh says it does not find the wlan command, and the tray is the way.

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

A network new to the computer has no profile, and netsh does not ask for a key. Join it once from the tray, and netsh joins it from then on. When it works, it says "Connection request was completed successfully."

netsh has a second part, advfirewall, which sets the rules of this computer's firewall ([](jsc:firewalls)). Every edition with netsh has it. netsh advfirewall firewall show rule name=all lists the rules.

```command
id: jsc:command/frames/netsh
```

## If something goes wrong

> [!PROBLEM] netsh says "There is no wireless interface on the system."
> The computer has no Wi-Fi card. Put one in its expansion slots ([](jsc:wireless)).

> [!PROBLEM] netsh says "There is no profile", the network's name, and "assigned to the specified interface."
> The computer has not joined that network before, or the name is not written as the list shows it. Join it from the network icon of the tray, typing its key.

> [!PROBLEM] netsh wlan show networks lists none.
> No access point is in reach. Bring the computer nearer to one, or set another one up ([](jsc:wireless)).

> [!PROBLEM] netsh wlan show interfaces says "radio off".
> The card's radio is switched off. Turn the Wi-Fi on from the network icon of the tray.

> [!SEE] jsc:wireless, jsc:wifi_desktop_frames, jsc:wifi_prompt_frames, jsc:network_verbs
