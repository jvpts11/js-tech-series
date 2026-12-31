---
section: shell_software
order: 260
---
# Cuidando da rede pelo prompt

Alguns comandos mexem na própria rede: no motor, no índice, no Mirror e nas linhas para outras redes. Com eles você toma conta de uma rede inteira por um terminal, ou por ssh, de outro cômodo ([](jsc:remote_access)). O prompt só oferece cada um no computador que cuida daquela parte da rede. Em qualquer outro, ele diz que não conhece o comando.

A {{table}} mostra onde cada comando existe.

Table: Onde cada comando existe

| Comando | Onde existe |
| --- | --- |
| `iqlengine`, `services` | No Mainframe da rede, com o Midsoft IQL Server instalado |
| `analyze`, `reindex`, `vacuum` | No Mainframe da rede |
| `mirror` | Em qualquer computador que roda o Mirror Server |
| `cluster` | Num Computador de Gerenciamento de Cluster |
| `gateway` | Num computador com portas, para os Gateways de Rede ligados nele |
| `borderlink` | Num Computador Gateway WAN com o Nouvell BorderLink |
| `msgsvc` | Num servidor que roda o Serviço de Mensagens |
| `miningpool`, `stakingpool` | Num servidor que roda aquele pool |

O Mainframe é o computador que coordena a rede ([](jsc:mainframes)). Os comandos dele só existem enquanto ele está em uma.

## O motor e os serviços

O iqlengine inicia e para o Midsoft IQL Server, o motor que planeja o trabalho da rede ([](jsc:midsoft_iql_server)). Digite iqlengine start, iqlengine stop ou iqlengine status. No prompt do próprio Mainframe, iqlengine role subframe ou iqlengine role orchestrator dá esse papel ao motor dele ([](jsc:subframes)). O services lista os serviços da rede, cada um com o estado.

```command
id: jsc:command/linux/iqlengine
```

```command
id: jsc:command/linux/services
```

## O índice de armazenamento

O Mainframe guarda o índice de armazenamento, que é a lista de quais discos têm quais itens. É graças a ele que a rede acha um item sem ler todos os discos. Três comandos cuidam dele.

> [!DEFINE] Índice de armazenamento
> A lista do Mainframe que diz quais discos da rede têm quais itens.

> [!DEFINE] Entrada fantasma
> Um item que o índice de armazenamento ainda lista, mas que não está mais em disco nenhum.

A {{table}} mostra como cuidar do índice.

Table: Cuidando do índice

| Comando | O que faz | O que responde |
| --- | --- | --- |
| `analyze` | Confere o índice com os discos. | `ANALYZE concluído - 12 tipos reconciliados` |
| `reindex` | Lê todos os discos de novo e refaz o índice. O novo entra em uso um ou dois ticks depois. | `REINDEX iniciado - reconstruindo o catálogo a partir dos discos` |
| `vacuum` | Limpa as entradas fantasma. | `VACUUM liberou 3 entradas fantasmas` |

Se você tira um disco de uma baia ligada que não tem o Monitor de Integridade, o índice deixa de confiar nessa baia até você digitar reindex ([](jsc:network_services)). O Aprendendo IQL explica esses três trabalhos como instruções ([](jsc:maintenance_analyze_vacuum_reindex)).

```command
id: jsc:command/linux/analyze
```

```command
id: jsc:command/linux/reindex
```

```command
id: jsc:command/linux/vacuum
```

## O Mirror

O mirror cuida do Mirror Server do computador em que você digita, depois que o programa está instalado nele ([](jsc:mirror)). Sozinho, ele mostra o que o Mirror guarda; mirror upload lista o que dá para trazer do disco que está na unidade, e com o nome de um repositório, como em mirror upload debian, traz.

```command
id: jsc:command/linux/mirror
```

## Clusters e gateways

O cluster faz no prompt o que o Gerenciador de Cluster faz na janela dele ([](jsc:cluster_management_computers)). cluster list mostra os supercomputadores e datacenters da rede, cluster nodes com um nome mostra os servidores de um deles, cluster power liga e desliga, e cluster install coloca um sistema ou um programa neles.

O gateway faz o que o Gerenciador de Gateway faz com os Gateways de Rede ligados neste computador, que são a ponte para o ComputerCraft ([](jsc:network_gateway)). Ele lista todos, mostra o estado, as permissões, os computadores e o log de um, e muda as configurações dele.

O borderlink faz, num Computador Gateway WAN, o que o Nouvell BorderLink faz na janela dele ([](jsc:wan_gateways)). Ele lista as quatro portas, mostra uma, define o que o outro lado pode fazer aqui e mostra o log do gateway. Por exemplo, borderlink port 2 relay on deixa a rede da porta 2 passar pela sua para chegar às outras.

```command
id: jsc:command/linux/cluster
```

```command
id: jsc:command/linux/gateway
```

```command
id: jsc:command/linux/borderlink
```

## As conversas do Serviço de Mensagens

O msgsvc cuida das conversas que o Serviço de Mensagens guarda, no prompt do servidor que roda ele ([](jsc:messenger)). msgsvc list numera todas, msgsvc delete 2 apaga a segunda, msgsvc delete --all apaga todas, e msgsvc status diz o que o serviço guarda e quanto isso pesa. Uma conversa apagada some de todos os Messengers na hora.

```command
id: jsc:command/linux/msgsvc
```

## Os pools de um servidor

Um servidor que roda um Mining Pool ou um Staking Pool é cuidado pelo próprio prompt, então não precisa de área de trabalho ([](jsc:mining_pools), [](jsc:staking)). miningpool sozinho diz como o pool está: a taxa de hash, os mineradores, os blocos e quem está pedindo para entrar. Com uma palavra depois, ele muda o pool.

Table: As palavras do miningpool

| Digite | O que ele faz |
| --- | --- |
| `miningpool fee 2` | Coloca a taxa em 2 por cento de cada bloco. |
| `miningpool owner <endereço>` | Paga a taxa para esse endereço. |
| `miningpool name <nome>` | Dá outro nome ao pool. |
| `miningpool open`, `miningpool closed` | Deixa qualquer um entrar, ou só quem você aceitar. |
| `miningpool accept <minerador>`, `miningpool refuse <minerador>` | Responde a um minerador que pediu para entrar. |

O stakingpool aceita status, fee, owner e name, do mesmo jeito.

```command
id: jsc:command/linux/miningpool
```

```command
id: jsc:command/linux/stakingpool
```

## Se algo der errado

> [!PROBLEM] O prompt diz que não conhece o comando.
> Digite no computador que a primeira tabela indica para ele. Se é o Mainframe, veja se ele está numa rede: digite net.

> [!PROBLEM] O Mainframe não encontra o iqlengine nem o services.
> O motor dele é outro, ou ele não tem nenhum. Instale o Midsoft IQL Server nele ([](jsc:engines)).

> [!PROBLEM] O iqlengine diz que o Midsoft IQL Server já está em execução, ou já está parado.
> Ele já está do jeito que você pediu. Digite iqlengine status para conferir.

> [!PROBLEM] O mirror diz que o Mirror Server não está servindo.
> Coloque o computador numa rede, ou inicie o serviço de novo, se ele foi parado.

> [!SEE] jsc:mainframes, jsc:engine_services, jsc:mirror
