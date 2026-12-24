---
section: freebsd_system
order: 336
---
# Wi-fi: ifconfig, wpa_passphrase e netif

Um computador com uma placa Wi-Fi entra na rede por um access point, sem precisar de cabo ([](jsc:wireless)). Ele só entra numa rede que você escolheu, e depois disso volta para ela sozinho sempre que estiver ao alcance. No FreeBSD você faz isso como no de verdade: o ifconfig cuida da placa, e o wpa_supplicant, que o serviço netif inicia, entra nas redes escritas em /etc/wpa_supplicant.conf.

> [!DEFINE] netif
> O script do boot que liga as interfaces de rede e inicia o wpa_supplicant na placa Wi-Fi.

## Procurando redes e entrando numa aberta

Sozinho, o ifconfig lista as interfaces: em0, a placa do cabo, lo0, a da própria máquina, e wlan0, a placa Wi-Fi. As linhas da wlan0 dizem em que rede ela está, ou no carrier, quando em nenhuma. O ifconfig wlan0 up list scan liga o rádio da placa e lista as redes que ela ouve, com o canal, o sinal e se pedem senha (RSN WPA). Já o ifconfig wlan0 down desliga o rádio. Numa rede aberta você entra pelo nome, como em ifconfig wlan0 ssid "Village Library".

```command
id: jsc:command/freebsd/ifconfig
```

## Entrando numa rede com senha

1. Digite wpa_passphrase, o nome da rede e a senha dela, como em wpa_passphrase Workshop tin-roof-7. Ele escreve o bloco da rede, com a chave já calculada a partir da senha.
2. Coloque o bloco no arquivo: wpa_passphrase Workshop tin-roof-7 >> /etc/wpa_supplicant.conf.
3. Digite service netif restart wlan0. O wpa_supplicant inicia de novo e entra na primeira rede do arquivo que estiver ao alcance. Deu certo quando aparece wlan0: link state changed to UP.

```command
id: jsc:command/freebsd/wpa_passphrase
```

```command
id: jsc:command/freebsd/service
```

## Se algo der errado

> [!PROBLEM] O ifconfig diz interface wlan0 does not exist.
> O computador não tem placa Wi-Fi. Coloque uma num dos slots de expansão ([](jsc:wireless)).

> [!PROBLEM] O service netif restart wlan0 não mostra link state changed to UP.
> A chave que está em /etc/wpa_supplicant.conf não é a da rede, ou nenhuma rede do arquivo está ao alcance. Escreva o bloco de novo com o wpa_passphrase, e veja o que tem por perto com ifconfig wlan0 up list scan.

> [!SEE] jsc:wireless, jsc:rc_services
