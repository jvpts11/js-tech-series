---
section: clusters
order: 63
icon: jsc:hbw_interface
shows: [jsc:hbw_interface]
covers_family: jsc:hbw_interface
---
# Interface HBW

Um supercomputador não é um bloco só. Ele é formado por todos os Racks de Supercomputador ligados entre si por um cabo de malha, e você o encontra na Interface HBW, o único ponto onde ele se encontra com o resto da rede pelo backbone.

A Standard tem uma, a Advanced outra, que aceita o cabo OSFP, e a Exa outra, que aceita o Cabo de Enlace Fotônico.

A interface procura ao longo do cabo de alta computação que sai dela, por até 256 passos de cabo, e conta cada Rack de Supercomputador nesse trecho. Racks em qualquer outro trecho não são contados.

1. Conecte os racks do supercomputador à interface com cabo de alta computação.
2. Conecte a interface ao backbone da rede.

Todas as faces da interface aceitam tanto o cabo de backbone quanto o cabo de alta computação, até o cabo da sua própria era, então use as faces que combinarem com a sua construção. O trecho de cabo de alta computação precisa ser de um só tipo de cabo: um trecho de outro tipo ao lado é um trecho à parte, e os racks dele não são contados. Um Rack de Supercomputador é contado quando encosta no trecho, então não precisa de um cabo próprio até a interface.

Um rack só é contado quando aceita o cabo desse trecho, que é o cabo da era dele ou de uma anterior: o Rack de Supercomputador da era Standard aceita o Cabo InfiniBand e o Cabo de Alta Computação, mas não o Cabo OSFP. Cada rack precisa encostar no trecho por si mesmo, porque a malha não passa de um rack para o próximo.

A interface não tem janela própria e não precisa de energia própria. Você acompanha o seu supercomputador, os slots e os nós dele no Gerenciador de Cluster ([](jsc:cluster_manager)).

```scene
{"blocks": [{"state": "jsc:hbw_interface", "x": 0, "y": 0, "z": 0}], "caption": "Uma HBW Interface. Arraste para girá-la.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

## Como fazer

A bancada de cada era monta a sua própria versão ([](jsc:electronics_workbench)). Aqui está a receita de cada era, da mais antiga à mais nova.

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

## Se algo der errado

> [!PROBLEM] O supercomputador não é visto.
> Nem todos os seus racks estão no cabo de alta computação que chega à interface. Conecte todo rack a esse mesmo trecho de alta computação.

> [!PROBLEM] Um rack encosta no trecho, mas não é contado.
> O rack é mais antigo que o cabo: o Rack de Supercomputador da era Standard não aceita o Cabo OSFP. Passe o trecho com um cabo da era do rack ou de uma anterior.

> [!SEE] jsc:data_cables, jsc:supercomputers
