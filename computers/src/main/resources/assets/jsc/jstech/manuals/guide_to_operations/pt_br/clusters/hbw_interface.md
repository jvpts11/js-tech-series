---
section: clusters
order: 63
icon: jsc:hbw_interface
shows: [jsc:hbw_interface]
covers_family: jsc:hbw_interface
---
# Interface HBW

A Interface HBW é a porta de entrada de um supercomputador. Os racks dele conversam entre si por um cabo só deles, o cabo de malha, e é este bloco que liga essa malha ao backbone da sua rede. Sem ela, os racks não estão em rede nenhuma, e a rede nem fica sabendo que eles existem ([](jsc:supercomputers)).

Ela existe em três eras, e cada uma aceita os cabos da era dela e das anteriores ({{table}}).

Table: Os cabos mais novos que cada interface aceita

| Interface | Malha, até os racks | Backbone, até a rede |
| --- | --- | --- |
| Interface HBW, da Standard | Cabo de Alta Computação | Cabo de Fibra Óptica |
| Interface HBW Advanced | Cabo OSFP | Cabo de Fibra OM5 |
| Interface HBW Exa | Cabo Photonic Link | Cabo de Fibra CPO |

```scene
{"blocks": [{"state": "jsc:hbw_interface", "x": 0, "y": 0, "z": 0}], "caption": "Uma Interface HBW. Arraste para girar.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

## Como ligar

Todas as faces dela aceitam tanto o cabo de backbone quanto o cabo de malha, então use as que ficarem melhores na sua construção. E ela não gasta energia.

1. Coloque a interface entre a sua rede e os racks.
2. Ligue ela ao backbone, com um cabo de backbone direto até o Mainframe ou até um roteador que já esteja na rede ([](jsc:data_cables)). O mais fácil é o Cabo 10GBASE-CX4, da Transition: ele entra nas três interfaces, faz curva e não pede placa de fibra.
3. Passe o cabo de malha da interface até a traseira do primeiro rack, e continue passando por trás de cada um dos outros.
4. Olhe um nó na janela do rack dele. Quando ele parar de reclamar do cabo ou da interface, a ligação está certa.

A interface não tem janela própria. O supercomputador, os slots e os nós dele você acompanha no Gerenciador de Cluster ([](jsc:cluster_manager)), onde ele se chama SC-1, SC-2 e assim por diante, até você dar um nome a ele.

## Quais racks ela conta

A interface segue o cabo de malha que sai dela, por até 256 blocos de cabo, e conta cada Rack de Supercomputador que encosta a traseira nesse trecho. Os racks de qualquer outro trecho ficam de fora.

O trecho precisa ser de um tipo de cabo só. Se tiver um trecho de outro tipo do lado, ele é separado, e os racks dele não contam. Além disso, um rack só conta quando aceita o cabo do trecho, que tem que ser da era dele ou de uma anterior: o Rack de Supercomputador da Standard aceita o Cabo InfiniBand e o Cabo de Alta Computação, mas não o Cabo OSFP. E cada rack precisa encostar no trecho ele mesmo, porque a malha não atravessa um rack para chegar no próximo.

Um rack é de uma interface só. Então uma segunda interface no mesmo trecho não acrescenta nada enquanto a primeira estiver usando os racks. Para ter um segundo supercomputador, faça um trecho só dele, com racks só dele.

## Como fazer

A bancada de cada era monta a sua própria versão ([](jsc:electronics_workbench)). Aqui está a receita de cada era, da mais antiga à mais nova, e depois as receitas dos cabos de malha.

```recipes
type: jsc:standard_electronics
making: jsc:hbw_interface
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_hbw_interface
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_hbw_interface
```

```recipes
type: jsc:transition_electronics
making: jsc:infiniband_cable
```

```recipes
type: jsc:standard_electronics
making: jsc:hpc_cable
```

```recipes
type: jsc:advanced_electronics
making: jsc:osfp_cable
```

```recipes
type: jsc:exa_electronics
making: jsc:photonic_link_cable
```

## Se algo der errado

> [!PROBLEM] O supercomputador não aparece.
> Nem todos os racks dele estão no cabo de malha que chega à interface. Ligue todos eles nesse mesmo trecho.

> [!PROBLEM] Os nós dizem que a Interface HBW deles não está em rede nenhuma.
> O backbone não chega à interface. Siga o cabo desde o Mainframe, ou desde o roteador, até qualquer face dela, e veja se no caminho não tem um cabo de uma era mais nova que a da interface.

> [!PROBLEM] Um rack encosta no trecho, mas não conta.
> O rack é mais antigo que o cabo: o Rack de Supercomputador da Standard não aceita o Cabo OSFP. Use no trecho um cabo da era do rack ou de uma anterior.

> [!PROBLEM] O log da rede diz "Outra Interface HBW nos mesmos racks já usa os nós: esta não acrescenta nada".
> Tem duas interfaces no mesmo trecho de cabo de malha. Tire uma delas, ou dê a ela um trecho e racks próprios.

> [!SEE] jsc:data_cables, jsc:supercomputers
