---
section: wifi_trouble_messages
order: 527
---
# Every message, and what to do

Each message is given as it is shown, with what you do about it. These are the ones a desktop shows:

Table: On a desktop

| Message | What to do |
| --- | --- |
| `The password is not right.` | Type the Wi-Fi's password again; the Wireless tab of the network's Network Manager shows it. |
| `The network keys do not match.` | Frames XP asks the key twice: type the same key in both boxes. |
| `No Wi-Fi networks in reach` | Move the computer within an access point's reach, or put one up near it. |
| `Wi-Fi is off` | Switch the Wi-Fi on with the list's own switch. |

At a prompt, nmcli and the system answer with these messages:

Table: At a prompt

| Message | What to do |
| --- | --- |
| `Error: Connection activation failed: Secrets were required, but not provided.` | The password is not the Wi-Fi's: type nmcli's connect again with the right one. |
| `Error: No network with SSID ... found.` | Run nmcli dev wifi list and copy the name as it is shown. |
| `There is no wireless interface on the system.` | The computer has no Wi-Fi card: put one in. |
| `There is no profile assigned to the specified interface.` | Join the Wi-Fi once from the tray, typing its key. |
| `interface wlan0 does not exist` | The computer has no Wi-Fi card: put one in. |

A portable has one message of its own:

Table: On a portable

| Message | What to do |
| --- | --- |
| `No Wi-Fi in reach` | Walk within an access point's reach, or put one up near you. |

Placing an access point has its own two messages ([](jsc:wifi_mounting)).

> [!PROBLEM] A computer with a card stays off the network, and its Wi-Fi is in the list.
> You have not picked it on this computer yet, or the password changed: pick it again and type the password.

> [!PROBLEM] A computer's panel shows no Wi-Fi list.
> Its system had no Wi-Fi of its own ([](jsc:wifi_network_icon)). Install a later one, or give the computer a cable.

> [!PROBLEM] A computer with a card and a cable never uses the Wi-Fi.
> The cable carries it. Take the cable away if you want it on the Wi-Fi.

> [!SEE] jsc:wifi_network_icon, jsc:wifi_portable_join
