---
section: shell_commands
order: 259
---
# Wi-Fi from the prompt

A computer with a Wi-Fi card joins its network through an access point instead of a cable ([](jsc:wireless)). It joins only a Wi-Fi network you picked, giving the password once; from then on it joins that network by itself whenever it is in reach. On a desktop you pick it from the network icon of the panel. At the prompt, each age of Linux has its own tools.

> [!DEFINE] SSID
> The name of a Wi-Fi network, as its access points carry it. The Network Manager of the network's Mainframe sets it.

## nmcli, from the Transition on

The nmcli command of NetworkManager lists the networks in reach, the strongest first, and joins one. Give the password once, after the word password; a network joined before needs only its name. Typed alone, nmcli says which network the card is on.

{{table}} shows what nmcli does.

Table: What nmcli does

| Words | What it does |
| --- | --- |
| `dev wifi list` | Lists the networks in reach: the one the card is on marked with a star, the channel, the signal and the security. |
| `dev wifi connect <ssid> password <password>` | Joins the network and keeps it, so the computer joins it by itself from then on. |
| `radio wifi off` | Switches the card's radio off, and leaves the network. on switches it back on. |
| `con show` | Lists the networks the computer keeps. |

```command
id: jsc:command/linux/nmcli
```

## The wireless tools and wpa_supplicant, on the Legacy

The Linux of the Legacy has no NetworkManager. The iwlist command scans for the networks in reach, and iwconfig shows the card and the network it is on. iwconfig also joins an open network by its name, as in iwconfig wlan0 essid "Village Library".

A network with a password is joined by wpa_supplicant. First the wpa_passphrase command works out the network's key from its password and prints it as a block; add the block to the file wpa_supplicant reads, with wpa_passphrase Workshop tin-roof-7 >> /etc/wpa_supplicant.conf. Then wpa_supplicant -B -i wlan0 -c /etc/wpa_supplicant.conf joins the first network of the file that is in reach. Like the real tools, iwconfig and wpa_supplicant say nothing when they succeed: type iwconfig to see the network the card is on.

```command
id: jsc:command/linux/iwlist
```

```command
id: jsc:command/linux/iwconfig
```

```command
id: jsc:command/linux/wpa_passphrase
```

```command
id: jsc:command/linux/wpa_supplicant
```

## If something goes wrong

> [!PROBLEM] nmcli says Secrets were required, but not provided.
> The password is not the network's. The network's Mainframe shows it in the Wireless tab of its Network Manager ([](jsc:network_manager)).

> [!PROBLEM] nmcli says No network with SSID found.
> The network is not in reach, or its name is written another way. Run nmcli dev wifi list and copy the name as it is shown.

> [!PROBLEM] iwconfig shows Not-Associated after wpa_supplicant.
> The key in /etc/wpa_supplicant.conf is not the network's, or no network the file names is in reach. Write the block again with wpa_passphrase, and run iwlist scan to see what is in reach.

> [!SEE] jsc:wireless, jsc:network_commands
