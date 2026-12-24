---
section: clusters
order: 65
icon: jsc:server_router
shows: [jsc:server_router]
covers_family: jsc:server_router
---
# Roteador de Servidores

É com o Roteador de Servidores que você organiza um datacenter. Ele separa os Racks de Servidores em seções, uma para cada face dele que não seja a entrada ([](jsc:datacenters)). Cada seção passa a trabalhar como uma coisa só: os itens novos são divididos entre os servidores dela, e o Gerenciador de Cluster instala em todos de uma vez.

Cada era, da Legacy em diante, tem o seu, e as faces dele aceitam os cabos de dados da era dele e de todas as anteriores ([](jsc:data_cables)). Ele não gasta energia.

```scene
{"blocks": [{"state": "jsc:server_router[facing=south]", "x": 0, "y": 0, "z": 0}], "caption": "Um Roteador de Servidores. Arraste para girar.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

## As faces dele

Quando você coloca o roteador, a face de entrada fica virada para você. É por ela que a rede entra, e ela tem a etiqueta verde IN. Cada uma das outras cinco faces é de uma seção do datacenter, com etiqueta azul ({{table}}). Todas têm a porta de dados da série, com as luzes apontando para dentro na entrada e para fora nas seções.

Table: As faces, com você de frente para a entrada

| Etiqueta | Face |
| --- | --- |
| IN | A da frente, virada para você: a rede. |
| DC1 | À sua esquerda |
| DC2 | A de trás |
| DC3 | À sua direita |
| DC4 | A de cima |
| DC5 | A de baixo |

Um cabo na face IN nunca forma uma seção, e uma seção nunca se liga à rede pela face DC dela.

## Como montar

1. Coloque o roteador com a frente para o lado de onde vem o cabo da rede, e ligue a face IN à rede, no backbone do Mainframe ou por um roteador.
2. Passe um cabo de backbone de uma face DC por trás dos racks que você quer naquela seção. A traseira de cada rack precisa encostar no cabo. Da Standard em diante, com cabo de fibra, cada rack precisa também de uma Interface de Fibra Óptica ([](jsc:rack_equipment)).
3. Use outra face DC para cada outra seção.
4. Abra o roteador. Em SEÇÕES ele lista cada uma pela etiqueta, com os racks e os servidores dela.

## A janela dele

A {{table}} mostra a janela do Roteador de Servidores. A era dele aparece no canto.

Table: A janela do Roteador de Servidores

| Parte | O que mostra |
| --- | --- |
| NOME | O nome do roteador. Clique no campo e digite para mudar. O nome padrão de uma seção começa por ele. |
| ENTRADA | Para que lado a face IN está virada, ou nenhum quando o roteador não está em rede nenhuma. |
| RACKS | Quantos racks ele gerencia, contra o orçamento da era dele, em vermelho quando passa. |
| SEÇÕES | Cada seção pela etiqueta da face dela, de DC1 a DC5, com os racks e os servidores, como em 2R · 6S, e o modo de balanceamento. |

Clique no modo de uma seção para passar ela ao próximo modo ([](jsc:load_balancing)). Quando não tem seção nenhuma, a janela diz "Nenhuma seção de datacenter".

Um Roteador de Servidores gerencia um tanto de Racks de Servidores no total, somando todas as seções, e quem define isso é a era dele ({{table}}). Ele pega primeiro os mais próximos. Os que passam do orçamento ficam fora das seções e contam como não gerenciados, e a contagem fica vermelha. Mesmo assim eles continuam guardando itens, como um rack sem roteador nenhum.

Table: Quantos racks cada roteador gerencia

| Roteador de Servidores da | Racks, somando todas as seções |
| --- | --- |
| Legacy | 4 |
| Transition | 8 |
| Standard | 16 |
| Advanced | 32 |
| Exa | 64 |

O Gerenciador de Cluster trata cada seção como uma máquina só, até onde a placa dele alcança ([](jsc:cluster_management_computers)).

## Como fazer

A bancada de cada era monta a sua própria versão ([](jsc:electronics_workbench)). Aqui está a receita de cada era, da mais antiga à mais nova.

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_server_router
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_server_router
```

```recipes
type: jsc:standard_electronics
making: jsc:server_router
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_server_router
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_server_router
```

## Se algo der errado

> [!PROBLEM] A contagem de racks aparece em vermelho.
> Tem mais racks no roteador do que a era dele gerencia. Passe alguns para um segundo Roteador de Servidores, que tem o próprio orçamento, ou use um de uma era mais nova.

> [!PROBLEM] ENTRADA mostra nenhum.
> O roteador não está em rede nenhuma. Ligue a face IN dele à sua rede com cabo de dados.

> [!PROBLEM] A janela diz "Nenhuma seção de datacenter".
> Nenhuma face DC chega a um Rack de Servidores, ou o cabo de cada uma volta para o Mainframe. Ligue os racks em outra face ([](jsc:datacenters)).

> [!PROBLEM] Os racks ficaram do lado por onde a rede entra.
> O roteador foi colocado ao contrário. Quebre ele e coloque de novo, ficando do lado do cabo da rede.

> [!SEE] jsc:datacenters, jsc:load_balancing, jsc:cluster_manager
