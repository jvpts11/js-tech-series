---
section: mc_net_terminal
order: 113
icon: jsc:monitor
---
# Os comandos do MC-NET

Um comando é uma palavra que você digita no prompt, que no MC-NET fica no título Console ([](jsc:interactor_screen)). Digite a palavra, depois aquilo em que ela deve trabalhar, e aperte [[Enter]]: ping e o nome de um computador, por exemplo. O MC-NET tem as palavras dele, então, para listar os arquivos, você digita listfiles, e não dir.

Quando precisar de um comando, procure o nome dele nesta lista. São quatro grupos: a rede e o que ela guarda, os arquivos e o texto, a própria máquina, e os programas. Cada comando tem a página dele aqui embaixo, com as opções, os exemplos e os sistemas em que ele roda. No próprio prompt, help lista todos, e [[Tab]] completa a palavra que você começou.

Um programa que você instala pode trazer um comando dele, e aí a explicação está na página do programa: o miner fica na página sobre mineração ([](jsc:mining)), por exemplo, e o datacomp na próxima página ([](jsc:mc_net_compressor)).

## A rede e o que ela guarda

```command
id: jsc:command/mc_net/net
```

```command
id: jsc:command/mc_net/iql
```

```command
id: jsc:command/mc_net/interac
```

```command
id: jsc:command/mc_net/ssh
```

```command
id: jsc:command/mc_net/cluster
```

```command
id: jsc:command/mc_net/gateway
```

```command
id: jsc:command/mc_net/borderlink
```

```command
id: jsc:command/mc_net/ping
```

```command
id: jsc:command/mc_net/nslookup
```

## Os arquivos e o texto

```command
id: jsc:command/mc_net/listfiles
```

```command
id: jsc:command/mc_net/seefile
```

```command
id: jsc:command/mc_net/read
```

```command
id: jsc:command/mc_net/write
```

```command
id: jsc:command/mc_net/copy
```

```command
id: jsc:command/mc_net/rename
```

```command
id: jsc:command/mc_net/delete
```

```command
id: jsc:command/mc_net/findtext
```

```command
id: jsc:command/mc_net/sortlines
```

## A própria máquina

```command
id: jsc:command/mc_net/status
```

```command
id: jsc:command/mc_net/devices
```

```command
id: jsc:command/mc_net/msd
```

```command
id: jsc:command/mc_net/defrag
```

```command
id: jsc:command/mc_net/config
```

```command
id: jsc:command/mc_net/reboot
```

```command
id: jsc:command/mc_net/clear
```

```command
id: jsc:command/mc_net/memory
```

```command
id: jsc:command/mc_net/tasklist
```

```command
id: jsc:command/mc_net/end
```

```command
id: jsc:command/mc_net/findcommand
```

```command
id: jsc:command/mc_net/worldtime
```

```command
id: jsc:command/mc_net/format
```

```command
id: jsc:command/mc_net/run
```

```command
id: jsc:command/mc_net/help
```

```command
id: jsc:command/mc_net/echo
```

```command
id: jsc:command/mc_net/whoami
```

```command
id: jsc:command/mc_net/exit
```

```command
id: jsc:command/mc_net/set
```

```command
id: jsc:command/mc_net/runbackground
```

```command
id: jsc:command/mc_net/schedule
```

```command
id: jsc:command/mc_net/showcommands
```

```command
id: jsc:command/mc_net/listcmd
```

## Os programas

```command
id: jsc:command/mc_net/vim
```

```command
id: jsc:command/mc_net/emacs
```

```command
id: jsc:command/mc_net/programs
```

```command
id: jsc:command/mc_net/install
```

```command
id: jsc:command/mc_net/uninstall
```

```command
id: jsc:command/mc_net/store
```

```command
id: jsc:command/mc_net/iqlengine
```

```command
id: jsc:command/mc_net/services
```

```command
id: jsc:command/mc_net/netgetter
```

```command
id: jsc:command/mc_net/analyze
```

```command
id: jsc:command/mc_net/reindex
```

```command
id: jsc:command/mc_net/vacuum
```

```command
id: jsc:command/mc_net/scc
```

```command
id: jsc:command/mc_net/sgsc
```

```command
id: jsc:command/mc_net/sigma
```

```command
id: jsc:command/mc_net/sgpack
```

```command
id: jsc:command/mc_net/sgdb
```

```command
id: jsc:command/mc_net/msgsvc
```

O scp copia arquivos de e para outro computador que o ssh alcança, e o miningpool e o stakingpool cuidam do pool que um servidor roda ([](jsc:mining_pools), [](jsc:staking)).

```command
id: jsc:command/mc_net/scp
```

```command
id: jsc:command/mc_net/miningpool
```

```command
id: jsc:command/mc_net/stakingpool
```

## Se algo der errado

> [!PROBLEM] O prompt não conhece o comando.
> Ele é de outro sistema, ou precisa de uma rede ou de um programa que este computador não tem. Procure na lista acima qual comando faz esse trabalho, ou digite help para ver o que este computador oferece.

> [!SEE] jsc:interactor_screen, jsc:remote_control
