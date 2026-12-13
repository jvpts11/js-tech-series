---
section: openbsd_boot_steps
order: 405
---
# O que ele escreve enquanto sobe

Iniciado, o OpenBSD escreve o que faz, uma linha de cada vez: primeiro o kernel, que encontra a máquina, depois o rc, o script que sobe o sistema.

```drawing jsc:boot 97 O OpenBSD subindo numa máquina Legacy.
{"system":"jsc:openbsd","name":"puffy","zoom":2}
```

## As linhas do kernel

Table: O que o kernel diz

| Linha | O que quer dizer |
| --- | --- |
| `booting hd0a:/bsd` | O kernel, bsd, é lido da primeira partição do primeiro disco. |
| `OpenBSD 7.5 (GENERIC) #79` | A versão, e o nome e o número do kernel. |
| `real mem, avail mem` | A memória que a máquina tem, e o que sobra depois que o kernel pega a sua parte. |
| `cpu0` | O processador, a sua velocidade e os seus núcleos. |
| `wd0, sd0, cd0` | Cada disco com o seu nome e o seu tamanho, e o CD Drive. |
| `em0` | A placa de rede, quando um cabo liga a máquina a uma rede. |
| `root on wd0a` | Onde estão os arquivos do sistema, e onde está o seu swap. |

## As linhas do rc

O rc confere os sistemas de arquivos, liga o pf, sobe a rede, e então inicia o que o sistema roda em segundo plano em três rodadas: os primeiros (syslogd, pflogd), os de rede (sshd, quando você disse sim a ele) e os locais (cron, e o xenodm depois que você o liga). A última linha é a data, em UTC. Então vem o prompt de login ([](jsc:openbsd_first_login)).

> [!SEE] jsc:openbsd_daemons, jsc:openbsd_boot_prompt
