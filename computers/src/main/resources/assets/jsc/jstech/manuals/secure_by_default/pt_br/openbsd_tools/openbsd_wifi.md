---
section: openbsd_tools
order: 416
---
# O Wi-Fi no OpenBSD

Um computador com uma placa de Wi-Fi alcança a sua rede por um ponto de acesso ao alcance ([](jsc:wireless)). No OpenBSD a placa é a wlan0, e é pelo ifconfig que você olha para ela e se conecta a um Wi-Fi.

A {{table}} mostra o ifconfig e o Wi-Fi.

Table: O ifconfig e o Wi-Fi

| Digitado | O que faz |
| --- | --- |
| `ifconfig wlan0` | A placa: se está ligada, e o Wi-Fi em que está. |
| `ifconfig wlan0 up` | Liga a placa; down a desliga. |
| `ifconfig wlan0 list scan` | Lista os Wi-Fi ao alcance, com o nome, o canal e a força de cada um. |
| `ifconfig wlan0 ssid <nome>` | Conecta-se a um Wi-Fi aberto pelo nome. |

No prompt, o OpenBSD só se conecta a um Wi-Fi aberto. Um Wi-Fi que pede senha é conectado a partir de uma área de trabalho: clique no ícone de rede do seu painel, escolha o Wi-Fi e digite a senha ([](jsc:openbsd_desktop)). Uma vez conectado, o computador volta a se conectar sozinho sempre que estiver ao alcance.

```command
id: jsc:command/openbsd/ifconfig
```

## Se algo der errado

> [!PROBLEM] O ifconfig diz que a interface wlan0 não existe.
> O computador não tem placa de Wi-Fi. Ponha uma num slot livre da sua placa-mãe.

> [!PROBLEM] O Wi-Fi aparece na lista, e conectar-se a ele não faz nada.
> Ele pede senha. Conecte-se a ele pelo ícone de rede de uma área de trabalho.

> [!SEE] jsc:wireless, jsc:openbsd_swap_net_raid
