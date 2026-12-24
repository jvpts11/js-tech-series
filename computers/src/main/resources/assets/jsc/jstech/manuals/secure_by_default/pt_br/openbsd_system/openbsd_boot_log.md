---
section: openbsd_boot_steps
order: 405
---
# O que ele escreve enquanto liga

Enquanto liga, o OpenBSD conta tudo que está fazendo, uma linha por vez. Primeiro fala o kernel, que reconhece a máquina, e depois o rc, o script que coloca o sistema de pé.

```drawing jsc:boot 97 O OpenBSD ligando numa máquina da era Legacy.
{"system":"jsc:openbsd","name":"puffy","zoom":2}
```

## As linhas do kernel

Table: O que o kernel diz

| Linha | O que quer dizer |
| --- | --- |
| `booting hd0a:/bsd` | O kernel, bsd, está sendo lido da primeira partição do primeiro disco. |
| `OpenBSD 7.5 (GENERIC) #79` | A versão, e o nome e o número do kernel. |
| `real mem, avail mem` | A memória que a máquina tem, e a que sobra depois que o kernel pega a parte dele. |
| `cpu0` | O processador, com a velocidade e os núcleos. |
| `wd0, sd0, cd0` | Cada disco, com nome e tamanho, e a Unidade de CD. |
| `em0` | A placa de rede, quando um cabo liga a máquina a uma rede. |
| `root on wd0a` | Onde estão os arquivos do sistema, e onde está o swap. |

## As linhas do rc

O rc confere os sistemas de arquivos, liga o pf e a rede, e depois inicia em três rodadas o que o sistema roda em segundo plano: os primeiros (syslogd e pflogd), os de rede (o sshd, se você disse sim para ele) e os locais (o cron, e o xenodm, depois que você ligar ele). A última linha é a data, em UTC. Em seguida vem o prompt de login ([](jsc:openbsd_first_login)).

> [!SEE] jsc:openbsd_daemons, jsc:openbsd_boot_prompt
