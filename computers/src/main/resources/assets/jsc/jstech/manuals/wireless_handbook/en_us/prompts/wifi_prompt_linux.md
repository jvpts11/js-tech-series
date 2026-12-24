---
section: wifi_prompt_tools
order: 519
---
# Linux: nmcli, and the wireless tools

On a computer with no desktop, or when you would rather type, you join the Wi-Fi from the prompt. From the Transition on, Linux has NetworkManager, and you list and join the Wi-Fi with its nmcli. Give the password once, after the word password; a Wi-Fi joined before needs only its name.

{{table}} shows what nmcli does.

Table: What nmcli does

| Typed | What it does |
| --- | --- |
| `nmcli dev wifi list` | Lists the Wi-Fi in reach: the one the card is on marked with a star, the channel, the signal and the security. |
| `nmcli dev wifi connect <name> password <password>` | Joins the Wi-Fi and keeps it, so the computer joins it by itself from then on. |
| `nmcli radio wifi off` | Switches the card's radio off; on switches it back on. |
| `nmcli con show` | Lists the Wi-Fi the computer keeps. |

The Linux of the Legacy has no NetworkManager. There, iwlist scan lists what is in reach, and iwconfig shows the card and joins an open Wi-Fi by its name. A Wi-Fi with a password takes wpa_supplicant:

1. Type wpa_passphrase, the Wi-Fi's name and its password, with >> /etc/wpa_supplicant.conf after them, to add its block to the file.
2. Type wpa_supplicant -B -i wlan0 -c /etc/wpa_supplicant.conf. It joins the first Wi-Fi of the file that is in reach.
3. Type iwconfig to see that the card is on it: like the real tools, wpa_supplicant says nothing when it succeeds.

```command
id: jsc:command/linux/nmcli
```

```command
id: jsc:command/linux/wpa_supplicant
```

The Linux Desk Reference has every tool in full ([](jsc:wifi_commands)).

> [!SEE] jsc:wifi_commands, jsc:wifi_prompt_bsd
