---
section: prompt_programs_and_network
order: 246
---
# Cuidando da rede pelo prompt

Alguns comandos mexem na própria rede: no motor dela, na lista de itens, no Mirror, nos clusters e nos gateways. Cada um só existe no prompt do computador que guarda aquela parte da rede. Em qualquer outro, o prompt diz que não conhece o comando. Só que você não precisa ir até lá: o ssh leva você ao prompt daquele computador ([](jsc:network_verbs)).

A {{table}} mostra onde cada um existe.

Table: Onde cada comando existe

| Comando | Onde ele existe |
| --- | --- |
| `iqlengine` | No Mainframe da rede, com o Midsoft IQL Server instalado |
| `services` | No Mainframe da rede, com o Midsoft IQL Server instalado |
| `analyze` | No Mainframe da rede |
| `reindex` | No Mainframe da rede |
| `vacuum` | No Mainframe da rede |
| `mirror` | Num computador com o Mirror Server instalado, no Frames mas não no MC-DOS |
| `cluster` | Num Computador de Gerenciamento de Cluster |
| `gateway` | Num computador com portas, para os Gateways de Rede dele |
| `borderlink` | Num Computador Gateway WAN com o Nouvell BorderLink |
| `msgsvc` | Num servidor com o Serviço de Mensagens |
| `quizkit` | Num computador com o Quizkit instalado |

Os comandos do Mainframe só existem enquanto ele está numa rede. Um Mainframe com MC-DOS ou Frames tem eles no Prompt de Comando dele.

## O motor e os serviços

O iqlengine liga e desliga o Midsoft IQL Server, que é o motor que planeja o trabalho da rede ([](jsc:midsoft_iql_server)). Digite iqlengine start, iqlengine stop ou iqlengine status. No prompt do próprio Mainframe, iqlengine role subframe ou iqlengine role orchestrator dá esse papel ao motor dele ([](jsc:subframes)). Já o services lista os serviços da rede, com o estado de cada um.

```command
id: jsc:command/mc_dos/iqlengine
```

```command
id: jsc:command/mc_dos/services
```

## O índice de armazenamento

O Mainframe guarda o índice de armazenamento, que é a lista de quais discos têm quais itens. É por causa dele que a rede acha um item sem ler todos os discos. O índice se mantém certo sozinho conforme os itens entram e saem. Três comandos cuidam dele quando alguma coisa aconteceu sem ele ver, como um disco arrancado.

> [!DEFINE] Índice de armazenamento
> A lista que o Mainframe guarda de quais discos da rede têm quais itens.

> [!DEFINE] Entrada fantasma
> Um item que ainda está no índice, mas que nenhum disco tem mais.

A {{table}} mostra como cuidar dele.

Table: Cuidando do índice

| Comando | O que faz | O que responde |
| --- | --- | --- |
| `analyze` | Confere o índice com os discos. | ANALYZE concluído - 12 tipos reconciliados |
| `reindex` | Lê todos os discos de novo e refaz o índice. O novo entra no lugar um ou dois ticks depois. | REINDEX iniciado - reconstruindo o catálogo a partir dos discos |
| `vacuum` | Limpa as entradas fantasmas. | VACUUM liberou 3 entradas fantasmas |

Quando você tira um disco de uma baia que está funcionando e não tem o Monitor de Integridade, o índice deixa de confiar nessa baia até você digitar reindex ([](jsc:network_services)). O livro Aprendendo IQL mostra as mesmas três tarefas como instruções ([](jsc:maintenance_analyze_vacuum_reindex)).

```command
id: jsc:command/mc_dos/analyze
```

```command
id: jsc:command/mc_dos/reindex
```

```command
id: jsc:command/mc_dos/vacuum
```

## O Mirror

O mirror cuida do Mirror Server do computador em que você digita ele, depois que o programa está instalado ali ([](jsc:mirror)). Sozinho, ele mostra o que o servidor guarda. O mirror upload lista o que o disco da unidade pode trazer, e mirror upload com um repositório traz.

```command
id: jsc:command/frames/mirror
```

## Clusters e gateways

O cluster faz no prompt o que o Gerenciador de Cluster faz na janela dele ([](jsc:cluster_management_computers)). Ele lista os supercomputadores e os datacenters da rede, mostra os nós de um deles, liga e desliga esses nós, e instala um sistema ou um programa neles.

O gateway faz o mesmo que o Gerenciador de Gateway, com os Gateways de Rede ligados às portas deste computador, que são a ponte para o ComputerCraft ([](jsc:network_gateway)). Ele lista todos, mostra o estado, as permissões, os computadores e o log de um deles, e muda as configurações dele.

O borderlink faz, num Computador Gateway WAN, o que o Nouvell BorderLink faz na janela dele ([](jsc:wan_gateways)). Ele lista as quatro portas, mostra uma delas, define o que a outra ponta pode fazer aqui e mostra o log do gateway: borderlink port 2 relay on.

```command
id: jsc:command/mc_dos/cluster
```

```command
id: jsc:command/mc_dos/gateway
```

```command
id: jsc:command/mc_dos/borderlink
```

## As conversas do Serviço de Mensagens

O msgsvc, no prompt do servidor que roda o Serviço de Mensagens, cuida das conversas que ele guarda ([](jsc:messenger)). O msgsvc list numera as conversas, msgsvc delete 2 apaga a segunda, msgsvc delete --all apaga todas, e msgsvc status diz o que o serviço guarda e quanto isso pesa. Uma conversa apagada some de todos os Messengers na hora.

```command
id: jsc:command/mc_dos/msgsvc
```

## Computadores quânticos

Num computador da era Exa, depois de instalar o Quizkit pelo Mirror, quizkit backends lista os computadores quânticos da sua rede, quizkit jobs diz no que eles estão trabalhando, e quizkit shor com o endereço de uma carteira procura a chave dela ([](jsc:quizkit)).

```command
id: jsc:command/frames/quizkit
```

## Os pools de um servidor

Um servidor que roda um Mining Pool ou um Staking Pool tem um comando para ele, então não precisa de área de trabalho ([](jsc:mining_pools), [](jsc:staking)). miningpool sozinho diz como o pool está: a taxa de hash, os mineradores, os blocos e quem está pedindo para entrar. Com uma palavra depois, ele muda o pool: miningpool fee 2 coloca a taxa em 2 por cento, e miningpool accept com um nome deixa aquele jogador entrar. O stakingpool faz o mesmo num Staking Pool.

```command
id: jsc:command/mc_dos/miningpool
```

```command
id: jsc:command/mc_dos/stakingpool
```

## Se algo der errado

> [!PROBLEM] O prompt diz que não conhece o comando.
> Digite ele no prompt do computador que a tabela indica. Para iqlengine, services, mirror, borderlink, msgsvc e quizkit, instale o programa antes.

> [!PROBLEM] O iqlengine diz que o Midsoft IQL Server já está em execução.
> Ele já está trabalhando. Digite iqlengine status para conferir.

> [!PROBLEM] O iqlengine diz que o Midsoft IQL Server já está parado.
> Digite iqlengine start para ligar ele.

> [!PROBLEM] O mirror diz que o Mirror Server não está servindo.
> Ligue o computador a uma rede, ou ligue o serviço de novo se ele foi parado.

> [!PROBLEM] O borderlink diz: "não há porta 5: as portas vão de 1 a 4"
> Um gateway tem quatro portas. Digite borderlink sozinho para ver quais são.

> [!SEE] jsc:mainframes, jsc:engine_services, jsc:mirror
