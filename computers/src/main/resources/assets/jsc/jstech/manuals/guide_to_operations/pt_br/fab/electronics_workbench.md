---
section: fab
order: 35
icon: jsc:vintage_electronics_workbench
covers_family: jsc:electronics_workbench
shows: [jsc:vintage_electronics_workbench, jsc:legacy_electronics_workbench, jsc:transition_electronics_workbench, jsc:standard_electronics_workbench, jsc:advanced_electronics_workbench, jsc:exa_electronics_workbench]
---
# A Bancada de Eletrônica

A Bancada de Eletrônica é o lugar onde você monta as peças de computador à mão. Tudo que é eletrônico passa por uma delas. Existe uma para cada era, da Vintage à Exa, e cada bancada monta as peças da era dela, as de todas as eras anteriores e também a bancada da era seguinte. Ela é só para uso manual: nada entra nas bandejas pelos lados, e nenhuma Interface de Crafting comanda uma bancada.

```scene
{"blocks": [{"state": "jsc:vintage_electronics_workbench[facing=south]", "x": 0, "y": 0, "z": 0}, {"state": "jsc:legacy_electronics_workbench[facing=south]", "x": 1, "y": 0, "z": 0}, {"state": "jsc:transition_electronics_workbench[facing=south]", "x": 2, "y": 0, "z": 0}, {"state": "jsc:standard_electronics_workbench[facing=south]", "x": 3, "y": 0, "z": 0}, {"state": "jsc:advanced_electronics_workbench[facing=south]", "x": 4, "y": 0, "z": 0}, {"state": "jsc:exa_electronics_workbench[facing=south]", "x": 5, "y": 0, "z": 0}], "caption": "As Bancadas de Eletrônica, da Vintage, à esquerda, até a Exa. Arraste para girar.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.5}}
```

> [!DEFINE] Bancada de Eletrônica
> A bancada de uma era, onde você monta à mão as peças da cadeia com os ingredientes que coloca nas nove bandejas dela.

A {{table}} mostra cada bancada, quanto ela gasta trabalhando e onde ela é feita.

Table: Cada bancada, o consumo dela trabalhando e onde ela é feita

| Bancada | Consumo | Feita em |
| --- | --- | --- |
| Bancada de Eletrônica Vintage | 40 W | uma crafting table |
| Bancada de Eletrônica Legacy | 60 W | bancada Vintage |
| Bancada de Eletrônica Transition | 300 W | bancada Legacy |
| Bancada de Eletrônica Standard | 80 W | bancada Transition |
| Bancada de Eletrônica Advanced | 120 W | bancada Standard |
| Bancada de Eletrônica Exa | 180 W | bancada Advanced |

![A Bancada de Eletrônica Vintage](item:jsc:vintage_electronics_workbench)

## Montando uma peça

Para montar uma peça, você deve:

1. Colocar a bancada no chão e levar um cabo com energia até a tomada que fica nas costas dela. Ela não recebe energia por nenhum outro lado ([](jscore:fe_energy)).
2. Ver no seu visualizador de receitas o que a peça leva ([](jsc:jei_and_emi)). As peças de cada era são um tipo de receita separado, que aparece junto com as bancadas que montam elas.
3. Abrir a bancada e colocar cada ingrediente numa bandeja só dele. A bandeja e a ordem não importam, só a quantidade, que tem que ser pelo menos a que a peça pede. E não deixar mais nada nas bandejas.
4. Esperar. A peça aparece apagada ao lado das bandejas assim que a bancada reconhece a receita, e o sulco vai se enchendo com a cor da ferramenta daquela era.
5. Pegar a peça pronta na bandeja dela.

A bancada funciona como uma fornalha: cada peça leva o tempo dela, e você pode fechar a janela enquanto isso. A peça pronta fica esperando na bandeja, e a bancada já começa outra se ainda tiver ingrediente suficiente.

Algumas peças levam mais de um ingrediente do que cabe numa pilha, e aí ele vai em duas bandejas: os maiores soquetes pedem 64 folhas de cobre numa e o resto em outra.

A régua de tomadas desenhada na janela tem uma luz que fica acesa enquanto chega energia, e mostra também o consumo e quanta energia a bancada tem guardada. Ela só gasta enquanto trabalha.

## O que fazer primeiro

Na bancada Vintage, comece pelo Terminal de Máquina, que vai em todas as máquinas da cadeia, e pelo Motor Elétrico:

```recipes
type: jsc:vintage_electronics
making: jsc:machine_terminal
```

```recipes
type: jsc:vintage_electronics
making: jscore:electric_motor
```

Com os dois, você já constrói o Britador, a primeira máquina da cadeia ([](jsc:building_chain_machines)).

## Gabaritos, corpos, estruturas, molduras e capas

Toda placa-mãe é montada em cima do gabarito do formato dela, como o "Suporte de Placa (ATX)". Ele fica na bandeja dele e nunca se gasta, então um só serve para sempre. Já outras peças levam um pedaço de plástico feito sob medida: o soquete, o slot e o conector pedem o corpo deles, a ventoinha de gabinete pede a estrutura, o gabinete, o monitor e o rack pedem a moldura, e o cabo pede a capa. Quem faz tudo isso é a Injetora, com os moldes e as matrizes que você corta ([](jsc:board_machines), [](jsc:mould_cutting)).

Se você precisa de muitas peças iguais, uma Linha de Montagem Eletrônica faz as mesmas receitas sem ninguém por perto ([](jsc:electronics_assembly_lines)).

## Se algo der errado

> [!PROBLEM] A bancada não começa.
> Pode ser que tenha alguma coisa numa bandeja que a peça não leva, que falte quantidade de algum ingrediente, que a peça seja de uma era mais nova que a bancada, ou que não esteja chegando energia nas costas dela.

> [!PROBLEM] A bancada parou com a peça pela metade.
> A bandeja da peça pronta está cheia, então tire as peças de lá. Se não for isso, a energia acabou: a bancada guarda a peça do jeito que está e continua quando a energia voltar.

> [!PROBLEM] O funil não coloca nada na bancada.
> Nada entra pelos lados dela. Coloque os ingredientes à mão.

> [!SEE] jsc:chain_parts
