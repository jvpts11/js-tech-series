---
section: freebsd_system
order: 336
---
# Wi-Fi: ifconfig, wpa_passphrase and netif

A computer with a Wi-Fi card joins its network through an access point instead of a cable ([](jsc:wireless)). It joins only a Wi-Fi network you picked; from then on it joins that network by itself whenever it is in reach. FreeBSD does it as the real one does: ifconfig works the card, and wpa_supplicant, which the netif service starts, joins the networks /etc/wpa_supplicant.conf names.

> [!DEFINE] netif
> The startup script that brings the network interfaces up, and starts wpa_supplicant on the Wi-Fi card.

## Scanning and joining an open network

Typed alone, ifconfig lists the interfaces: em0, the card for a cable, lo0, the machine's own, and wlan0, the Wi-Fi card. The wlan0 lines say the network the card is on, or no carrier. ifconfig wlan0 up list scan switches the card's radio on and lists the networks it hears, with their channel, their signal and whether they ask for a key (RSN WPA). ifconfig wlan0 down switches the radio off. An open network joins by its name, as in ifconfig wlan0 ssid "Village Library".

```command
id: jsc:command/freebsd/ifconfig
```

## Joining a network with a password

1. Type wpa_passphrase, the network's name and its password, such as wpa_passphrase Workshop tin-roof-7. It prints the network's block, its key worked out from the password.
2. Add the block to the file: wpa_passphrase Workshop tin-roof-7 >> /etc/wpa_supplicant.conf.
3. Type service netif restart wlan0. wpa_supplicant starts again and joins the first network of the file that is in reach, and the card says wlan0: link state changed to UP.

```command
id: jsc:command/freebsd/wpa_passphrase
```

```command
id: jsc:command/freebsd/service
```

## If something goes wrong

> [!PROBLEM] ifconfig says interface wlan0 does not exist.
> The computer has no Wi-Fi card. Put one in its expansion slots ([](jsc:wireless)).

> [!PROBLEM] service netif restart wlan0 does not say link state changed to UP.
> The key in /etc/wpa_supplicant.conf is not the network's, or no network the file names is in reach. Write the block again with wpa_passphrase, and run ifconfig wlan0 up list scan to see what is in reach.

> [!SEE] jsc:wireless, jsc:rc_services
