---
section: shell_commands
order: 261
---
# Os processos em árvore, e a prioridade deles

Além do ps e do kill ([](jsc:processes_and_jobs)), existem ferramentas que mostram todos os processos com os números deles, inclusive as janelas da área de trabalho, e que mudam quanto do processador cada um recebe. Use quando o computador estiver lento e você quiser saber quem é o culpado. Elas já vêm com o sistema.

O htop mostra um medidor para cada núcleo do processador, até 8, e um para a memória, e depois todos os processos na árvore que eles formam a partir do primeiro, cada um com o usuário, a prioridade, o nice, a memória e a fatia de um processador. O pstree mostra só a árvore de nomes. Os dois mostram uma vez e devolvem o prompt, como o top faz aqui: para números novos, digite o comando de novo.

Num Mainframe, o htop termina com o motor da rede e o índice que ele mantém na memória: quanto dele cabe e, quando falta memória, que parte fica esperando no disco e o que dá mais espaço para ele.

A {{table}} mostra em que sistemas cada ferramenta existe.

Table: Onde cada ferramenta existe

| Ferramenta | Sistemas |
| --- | --- |
| `htop` | Linux, FreeBSD, OpenBSD e NetBSD |
| `pstree` | Linux |
| `renice` | Todos os sistemas Unix |
| `killall` | Linux, FreeBSD, OpenBSD e NetBSD |
| `rc-status` | Gentoo |
| `top` | Linux e FreeBSD |
| `dtrace` | FreeBSD, e Solarix 10 em diante |

> [!DEFINE] Nice
> O lugar de um processo na fila dos processadores: -20 é o mais favorecido, e 19, o menos.

Para abrir espaço para o que importa:

1. Digite htop e procure o processo com a maior fatia do processador. O número dele está na primeira coluna.
2. Digite renice 10 -p e esse número. O processo continua, só que com uma fatia menor.
3. Se você não precisa dele, acabe com ele: kill e o número, ou killall e o nome.

O killall encerra todos os processos com aquele nome, e o killall -l lista os sinais que dá para mandar. No Gentoo, o rc-status lista os serviços que o OpenRC, o ajudante do primeiro processo, inicia, e diz se cada um está rodando; nas outras distribuições, quem faz isso é o systemctl ([](jsc:root_services_and_compressor)).

```command
id: jsc:command/linux/htop
```

```command
id: jsc:command/linux/pstree
```

```command
id: jsc:command/linux/renice
```

```command
id: jsc:command/linux/killall
```

```command
id: jsc:command/linux/rc-status
```

## No FreeBSD e no Solarix

No FreeBSD, o top -S mostra também os processos do próprio sistema: o idle, as threads do kernel e as interrupções. No FreeBSD e no Solarix 10 em diante, o DTrace conta o que cada programa faz: dtrace -n com uma sonda conta as chamadas de sistema de cada programa, e dtrace -l diz quantas sondas existem.

```command
id: jsc:command/freebsd/top
```

```command
id: jsc:command/freebsd/dtrace
```

## Se algo der errado

> [!PROBLEM] O renice diz "Processo inexistente".
> O processo já acabou, ou o número é outro. Digite htop e pegue o número na primeira coluna.

> [!PROBLEM] O killall diz que nenhum processo foi encontrado.
> Escreva o nome como o htop mostra na última coluna, sem a pasta que vem antes dele.

> [!SEE] jsc:processes_and_jobs
