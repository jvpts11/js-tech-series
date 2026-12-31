---
section: shell_commands
order: 253
---
# O que o computador anotou

Um computador com sistema Unix anota o que acontece com ele: cada vez que ligou, como desligou, os programas que você instalou e quem entrou pela rede. As linhas ficam no disco do sistema quando ele desliga, então é ali que você olha quando encontra apagado um computador que tinha deixado ligado.

A {{table}} mostra qual comando usar.

Table: Onde olhar

| Você quer saber | Digite |
| --- | --- |
| Por que o computador parou | `journalctl -p err` num Linux, `last -x` em qualquer Unix |
| O que aconteceu antes do último início | `journalctl -b -1` |
| Quando ele esteve ligado, e por quanto tempo | `last` |
| O que um serviço anotou | `journalctl -u nginx` |
| As linhas mais novas primeiro | `journalctl -r` |

> [!DEFINE] Diário do sistema
> O que o sistema anotou sobre si mesmo, uma linha para cada coisa que aconteceu, com o dia e a hora do mundo.

## Lendo o diário num Linux

O journalctl mostra o diário inteiro, da linha mais antiga para a mais nova. Quase nunca você vai querer tudo: -n 20 fica com as últimas vinte linhas, -b só com este início, e -b -1 com o início anterior.

```session
{"lines": [{"prompt": "player@ubuntu:~$ ", "text": "journalctl -p err", "typed": true}, {"text": "Dia 41 03:12 ubuntu systemd[1]: A energia caiu: a máquina parou sem desligar o sistema."}], "look": "jsc:guide/terminal/bash", "title": "Ubuntu"}
```

O Gentoo não tem journalctl, porque inicia os serviços de outro jeito. Nele, use o last.

```command
id: jsc:command/linux/journalctl
```

## Quando ele esteve ligado, em qualquer Unix

O last lista os inícios do computador e as sessões abertas nele, a mais nova primeiro, cada uma com a hora em que começou e a hora em que acabou. Um início marcado com crash acabou sem ninguém desligar o sistema. O -x mostra também os desligamentos, para você ver quais foram pedidos.

```command
id: jsc:command/linux/last
```

No Frames, as mesmas coisas estão no Visualizador de Eventos ([](jsc:event_viewer)), e nos sistemas da Quince, no programa chamado Console.

## Se algo der errado

> [!PROBLEM] O journalctl diz "Não há dados da inicialização pedida".
> O computador não ligou tantas vezes desde que o sistema foi instalado. O journalctl --list-boots mostra os inícios que existem.

> [!PROBLEM] O journalctl mostra "-- Nenhuma linha --".
> Nada combina com o que você pediu. Tire o -p ou o -u, e leia tudo.

> [!PROBLEM] O journalctl diz "Nível de log desconhecido".
> Depois do -p vai err, warning ou info.

> [!SEE] jsc:system_commands, jsc:server_tools, jsc:event_viewer
