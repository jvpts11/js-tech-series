---
section: shell_commands
order: 261
---
# Os processos em árvore, e a sua prioridade

Além do ps e do kill, todo Unix e todo Linux têm ferramentas que mostram a você os processos com os seus números e mudam quanto dos processadores cada um recebe.

O htop mostra um medidor para cada núcleo do processador, a memória e o swap, e depois cada processo na árvore que eles formam a partir do primeiro processo, cada um com o seu usuário, a sua prioridade, o seu nice, a sua memória e a sua parcela de um processador. O pstree mostra a árvore sozinha. Os dois mostram uma vez, como o top faz aqui. Num Mainframe, o htop termina com o motor da rede e o índice que ele mantém na memória: quanto dele cabe e, quando a memória é curta, que parte espera no disco e o que lhe dá mais espaço.

> [!DEFINE] Nice
> O lugar de um processo na fila dos processadores, de -20 para o mais favorecido a 19 para o menos.

O renice dá outro nice a um processo em execução: `renice 10 -p 1234` dá a esse processo uma parcela menor dos processadores. O killall encerra cada processo em execução de um nome, como o kill encerra um pelo seu número, e o killall -l lista os sinais que você pode enviar. No Gentoo, o rc-status lista os serviços que o OpenRC inicia e se cada um está iniciado.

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

No FreeBSD, o top -S mostra também os processos do próprio sistema: o idle, as threads do kernel e as interrupções. No Solarix 10 e mais novos e no FreeBSD, o DTrace conta o que cada programa faz: o dtrace -n com uma sonda conta as chamadas de sistema de cada programa, e o dtrace -l diz quantas sondas há.

```command
id: jsc:command/freebsd/top
```

```command
id: jsc:command/freebsd/dtrace
```

> [!SEE] jsc:processes_and_jobs
