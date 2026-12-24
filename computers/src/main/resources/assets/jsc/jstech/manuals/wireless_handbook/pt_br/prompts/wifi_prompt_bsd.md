---
section: wifi_prompt_tools
order: 520
---
# FreeBSD e OpenBSD: o ifconfig

O FreeBSD e o OpenBSD entram no Wi-Fi pelo prompt, sem precisar de área de trabalho. Nos dois, a placa se chama wlan0, e você mexe nela com o ifconfig: ifconfig wlan0 up list scan liga o rádio dela e lista os Wi-Fi que ela escuta, e ifconfig wlan0 ssid e um nome entra num Wi-Fi aberto.

No FreeBSD, um Wi-Fi com senha passa pelo wpa_supplicant, que quem inicia é o serviço netif:

1. Digite wpa_passphrase, o nome do Wi-Fi e a senha dele, e no final >> /etc/wpa_supplicant.conf.
2. Digite service netif restart wlan0. Quando a placa entra, aparece wlan0: link state changed to UP.

Já no OpenBSD, o prompt só entra num Wi-Fi aberto. Num com senha, entre pelo ícone de rede de uma área de trabalho ([](jsc:openbsd_wifi)).

```command
id: jsc:command/freebsd/ifconfig
```

```command
id: jsc:command/openbsd/ifconfig
```

> [!SEE] jsc:freebsd_wifi, jsc:openbsd_wifi
