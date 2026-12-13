---
section: clusters
order: 65
icon: jsc:server_router
shows: [jsc:server_router]
covers_family: jsc:server_router
---
# Roteador de Servidores

O Roteador de Servidores é como você organiza um datacenter. Ele agrupa os Racks de Servidores em seções, uma para cada uma das suas faces além do uplink ([](jsc:datacenters)). Cada era, do Legacy em diante, tem o seu, e as suas faces aceitam os cabos de dados da sua era e de todas as anteriores ([](jsc:data_cables)).

Coloque-o virado para você: a parte de trás dele, a face do lado oposto a você, é o uplink. O roteador não precisa de energia própria.

1. Ligue a sua face de uplink à rede.
2. Ligue uma seção de racks a cada uma das suas outras faces.
3. Abra-o para ver cada seção e a sua contagem de racks.

Um Roteador de Servidores gerencia um número de Racks de Servidores no total, entre as seções, que a sua era define: 4 no Legacy, 8 no Transition, 16 no Standard e 32 no Advanced. A sua janela mostra a era no canto e a contagem de racks contra esse orçamento. Os racks além dele são contados como não gerenciados, e o roteador mostra a contagem de racks em vermelho.

```scene
{"blocks": [{"state": "jsc:server_router[facing=south]", "x": 0, "y": 0, "z": 0}], "caption": "Um Server Router. Arraste para girá-lo.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

A {{table}} mostra a janela do Roteador de Servidores.

Table: A janela do Roteador de Servidores

| Parte | O que mostra |
| --- | --- |
| NOME | O nome do roteador. Clique no campo e digite para renomeá-lo; o nome padrão de uma seção começa por ele. |
| ENTRADA | A face do uplink dele, ou nenhum enquanto o roteador não está em nenhuma rede. |
| RACKS | Os racks que ele gerencia, contra o orçamento da sua era, em vermelho quando passa dele. |
| SEÇÕES | A face de cada seção, os racks e os servidores dela, como 2R · 6S, e o modo de balanceamento dela. |

Clique no modo de uma seção para passar essa seção ao modo seguinte ([](jsc:load_balancing)). Sem nenhuma seção, a janela diz "Nenhuma seção de datacenter".

O Gerenciador de Cluster executa cada seção como uma única máquina, na medida em que o seu cartão alcança ([](jsc:cluster_management_computers)).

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

## Se algo der errado

> [!PROBLEM] A contagem de racks aparece em vermelho.
> Há mais racks no roteador do que a sua era gerencia. Mova alguns para um segundo Roteador de Servidores, que tem orçamento próprio, ou use um roteador de uma era mais nova.

> [!PROBLEM] ENTRADA mostra nenhum.
> O roteador não está em nenhuma rede. Ligue a parte de trás dele à sua rede com cabo de dados.

> [!PROBLEM] A janela diz "Nenhuma seção de datacenter".
> Nenhuma face além da parte de trás alcança um Rack de Servidores, ou o cabo de cada face leva de volta ao Mainframe. Ligue os seus racks a outra face ([](jsc:datacenters)).

> [!SEE] jsc:datacenters, jsc:load_balancing
