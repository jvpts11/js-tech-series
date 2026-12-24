---
section: wifi_prompt_tools
order: 520
---
# FreeBSD and OpenBSD: ifconfig

FreeBSD and OpenBSD join the Wi-Fi from the prompt with no desktop at all. On both the card is wlan0, and you work it with ifconfig. ifconfig wlan0 up list scan switches its radio on and lists the Wi-Fi it hears, and ifconfig wlan0 ssid and a name joins an open one.

On FreeBSD, a Wi-Fi with a password is joined through wpa_supplicant, which the netif service starts:

1. Type wpa_passphrase, the Wi-Fi's name and its password, with >> /etc/wpa_supplicant.conf after them.
2. Type service netif restart wlan0. The card says wlan0: link state changed to UP once it is on.

On OpenBSD, the prompt joins only an open Wi-Fi: join one with a password from a desktop's network icon ([](jsc:openbsd_wifi)).

```command
id: jsc:command/freebsd/ifconfig
```

```command
id: jsc:command/openbsd/ifconfig
```

> [!SEE] jsc:freebsd_wifi, jsc:openbsd_wifi
