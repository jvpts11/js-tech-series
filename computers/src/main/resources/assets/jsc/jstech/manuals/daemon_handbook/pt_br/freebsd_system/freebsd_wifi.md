---
section: freebsd_system
order: 336
---
# Wi-Fi: ifconfig, wpa_passphrase e netif

Um computador com placa Wi-Fi entra na rede por um access point em vez de um cabo ([](jsc:wireless)). Ele só entra numa rede Wi-Fi que você escolheu; daí em diante entra sozinho sempre que ela está ao alcance. O FreeBSD faz isso como o de verdade: o ifconfig mexe na placa, e o wpa_supplicant, que o serviço netif inicia, entra nas redes que o /etc/wpa_supplicant.conf nomeia.

> [!DEFINE] netif
> O script de inicialização que sobe as interfaces de rede e inicia o wpa_supplicant na placa Wi-Fi.

## Procurando redes e entrando numa rede aberta

Digitado sozinho, o ifconfig lista as interfaces: em0, a placa do cabo, lo0, a da própria máquina, e wlan0, a placa Wi-Fi. As linhas do wlan0 dizem a rede em que a placa está, ou no carrier. ifconfig wlan0 up list scan liga o rádio da placa e lista as redes que ela ouve, com o canal, o sinal e se pedem chave (RSN WPA). ifconfig wlan0 down desliga o rádio. Uma rede aberta entra pelo nome, como em ifconfig wlan0 ssid "Village Library".

```command
id: jsc:command/freebsd/ifconfig
```

## Entrando numa rede com senha

1. Digite wpa_passphrase, o nome da rede e a senha dela, como wpa_passphrase Workshop tin-roof-7. Ele mostra o bloco da rede, com a chave calculada a partir da senha.
2. Acrescente o bloco ao arquivo: wpa_passphrase Workshop tin-roof-7 >> /etc/wpa_supplicant.conf.
3. Digite service netif restart wlan0. O wpa_supplicant recomeça e entra na primeira rede do arquivo que estiver ao alcance, e a placa diz wlan0: link state changed to UP.

```command
id: jsc:command/freebsd/wpa_passphrase
```

```command
id: jsc:command/freebsd/service
```

## Se algo der errado

> [!PROBLEM] O ifconfig diz interface wlan0 does not exist.
> O computador não tem placa Wi-Fi. Ponha uma nos slots de expansão dele ([](jsc:wireless)).

> [!PROBLEM] O service netif restart wlan0 não diz link state changed to UP.
> A chave em /etc/wpa_supplicant.conf não é a da rede, ou nenhuma rede que o arquivo nomeia está ao alcance. Escreva o bloco de novo com o wpa_passphrase e rode ifconfig wlan0 up list scan para ver o que está ao alcance.

> [!SEE] jsc:wireless, jsc:rc_services
