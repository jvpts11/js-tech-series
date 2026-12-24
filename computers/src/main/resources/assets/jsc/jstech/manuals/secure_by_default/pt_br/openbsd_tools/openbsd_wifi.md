---
section: openbsd_tools
order: 416
---
# Wi-fi no OpenBSD

Um computador com uma placa de wi-fi chega à rede dele por um ponto de acesso ao alcance ([](jsc:wireless)). No OpenBSD, essa placa se chama wlan0, e é com o ifconfig que você vê como ela está e entra num wi-fi.

A {{table}} mostra o ifconfig e o wi-fi.

Table: O ifconfig e o wi-fi

| Você digita | O que ele faz |
| --- | --- |
| `ifconfig wlan0` | Mostra a placa: se ela está ligada, e em qual wi-fi. |
| `ifconfig wlan0 up` | Liga a placa; com down, desliga. |
| `ifconfig wlan0 list scan` | Lista os wi-fis ao alcance, com o nome, o canal e a força do sinal de cada um. |
| `ifconfig wlan0 ssid <nome>` | Entra num wi-fi aberto pelo nome. |

Pelo prompt, o OpenBSD só entra em wi-fi aberto. Se ele pede senha, entre por uma área de trabalho: clique no ícone de rede do painel, escolha o wi-fi e digite a senha ([](jsc:openbsd_desktop)). Depois da primeira vez, o computador volta a entrar nele sozinho, sempre que estiver ao alcance.

```command
id: jsc:command/openbsd/ifconfig
```

## Se algo der errado

> [!PROBLEM] O ifconfig diz que a interface wlan0 não existe.
> O computador não tem placa de wi-fi. Coloque uma num slot livre da placa-mãe.

> [!PROBLEM] O wi-fi aparece na lista, mas não acontece nada quando eu tento entrar.
> Ele pede senha. Entre pelo ícone de rede de uma área de trabalho.

> [!SEE] jsc:wireless, jsc:openbsd_swap_net_raid
