---
section: mc_net_terminal
order: 113
icon: jsc:monitor
---
# The network commands

A command is a word you type at the prompt, which MC-NET keeps under the Console heading ([](jsc:interactor_screen)). Type the word, what it works on, and press [[Enter]]: ping and a computer's name, for example. MC-NET has its own words for things, so a file is listed with listfiles and not with dir.

When you need a command, find its name in this list. The commands come in four groups: the network and its data, the files and the text, the machine itself, and its software. Each has its own page below, with its options, its examples and the systems it runs on. At the prompt itself, help lists them all, and [[Tab]] finishes a word you began.

A program you install may bring a command of its own, which is on the page of that program: miner on the page about mining ([](jsc:mining)), for example, or datacomp on the next page ([](jsc:mc_net_compressor)).

## The network and its data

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

## The files and the text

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

## The machine itself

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

## Its software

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

scp copies files to and from another computer that ssh reaches, and miningpool and stakingpool look after the pool a server runs ([](jsc:mining_pools), [](jsc:staking)).

```command
id: jsc:command/mc_net/scp
```

```command
id: jsc:command/mc_net/miningpool
```

```command
id: jsc:command/mc_net/stakingpool
```

## If something goes wrong

> [!PROBLEM] The prompt does not know the command.
> It is another system's word, or it needs a network or a program that this computer does not have. Look for its work in the list above, or type help to see what this computer offers.

> [!SEE] jsc:interactor_screen, jsc:remote_control
