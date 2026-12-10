---
section: wifi_prompt_tools
order: 520
---
# FreeBSD e OpenBSD: ifconfig

Nos dois BSDs a placa é a wlan0, e você a opera com o ifconfig. ifconfig wlan0 up list scan liga o seu rádio e lista as Wi-Fi que ela ouve, e ifconfig wlan0 ssid e um nome conecta uma aberta.

No FreeBSD, uma Wi-Fi com senha se conecta pelo wpa_supplicant, que o serviço netif inicia:

1. Digite wpa_passphrase, o nome da Wi-Fi e a sua senha, com >> /etc/wpa_supplicant.conf depois deles.
2. Digite service netif restart wlan0. A placa diz wlan0: link state changed to UP quando está nela.

No OpenBSD, o prompt só conecta uma Wi-Fi aberta: conecte uma com senha pelo ícone de rede de uma área de trabalho ([](jsc:openbsd_wifi)).

```command
id: jsc:command/freebsd/ifconfig
```

```command
id: jsc:command/openbsd/ifconfig
```

> [!SEE] jsc:freebsd_wifi, jsc:openbsd_wifi
