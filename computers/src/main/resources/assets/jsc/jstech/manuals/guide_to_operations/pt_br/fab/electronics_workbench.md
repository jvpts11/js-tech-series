---
section: fab
order: 35
icon: jsc:vintage_electronics_workbench
covers_family: jsc:electronics_workbench
shows: [jsc:vintage_electronics_workbench, jsc:legacy_electronics_workbench, jsc:transition_electronics_workbench, jsc:standard_electronics_workbench, jsc:advanced_electronics_workbench, jsc:exa_electronics_workbench]
---
# A Bancada de Eletrônica

Tudo o que é eletrônico num computador começa numa Bancada de Eletrônica, uma para cada era, da Vintage à Exa. Uma bancada monta as peças da sua era e de todas as eras anteriores, e a bancada da era seguinte. É a sua própria bancada, usada à mão: nada chega às suas bandejas pelos lados, e nenhuma Crafting Interface a opera.

```scene
{"blocks": [{"state": "jsc:vintage_electronics_workbench[facing=south]", "x": 0, "y": 0, "z": 0}, {"state": "jsc:legacy_electronics_workbench[facing=south]", "x": 1, "y": 0, "z": 0}, {"state": "jsc:transition_electronics_workbench[facing=south]", "x": 2, "y": 0, "z": 0}, {"state": "jsc:standard_electronics_workbench[facing=south]", "x": 3, "y": 0, "z": 0}, {"state": "jsc:advanced_electronics_workbench[facing=south]", "x": 4, "y": 0, "z": 0}, {"state": "jsc:exa_electronics_workbench[facing=south]", "x": 5, "y": 0, "z": 0}], "caption": "As Bancadas de Eletrônica, da Vintage, à esquerda, à Exa. Arraste-as para girá-las.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.5}}
```

> [!DEFINE] Bancada de Eletrônica
> A bancada de uma era onde as peças da cadeia são montadas à mão, com os ingredientes postos nas suas nove bandejas.

Ponha cada ingrediente que a peça pede numa bandeja só dele, em qualquer bandeja e em qualquer ordem, com pelo menos a quantidade que a peça leva, e não deixe mais nada nas bandejas. Uma peça que leva mais de uma coisa do que cabe numa pilha a pede em duas bandejas: os maiores soquetes levam 64 folhas de cobre numa e o resto em outra. A peça aparece apagada ao lado das bandejas assim que a bancada a reconhece, e o sulco se enche na cor da ferramenta da era conforme ela fica pronta.

A bancada trabalha como uma fornalha: cada peça leva o seu tempo, e você pode fechar a janela enquanto isso. A peça pronta espera na bandeja da peça até você pegá-la, e a bancada começa a próxima enquanto as bandejas ainda tiverem o bastante.

Ela puxa energia pela tomada das costas e por nenhum outro lugar, enquanto trabalha. A régua de tomada da janela tem uma luz acesa enquanto a energia chega à bancada, o que ela consome e a energia que guarda. As peças de cada era são um tipo de receita próprio, que os visualizadores de receitas mostram com as bancadas que as fazem.

A {{table}} mostra cada bancada, o seu consumo enquanto trabalha e onde ela é feita.

Table: Cada bancada, o seu consumo enquanto trabalha e onde ela é feita

| Bancada | Consumo | Feita em |
| --- | --- | --- |
| Bancada de Eletrônica Vintage | 40 W | uma mesa de trabalho |
| Bancada de Eletrônica Legacy | 60 W | a bancada Vintage |
| Bancada de Eletrônica Transition | 300 W | a bancada Legacy |
| Bancada de Eletrônica Standard | 80 W | a bancada Transition |
| Bancada de Eletrônica Advanced | 120 W | a bancada Standard |
| Bancada de Eletrônica Exa | 180 W | a bancada Advanced |

![A Bancada de Eletrônica Vintage](item:jsc:vintage_electronics_workbench)

Na bancada Vintage, as primeiras coisas a fazer são o armário do terminal de toda máquina da cadeia e o motor elétrico:

```recipes
type: jsc:vintage_electronics
making: jsc:machine_terminal
```

```recipes
type: jsc:vintage_electronics
making: jscore:electric_motor
```

## Gabaritos, corpos, estruturas, molduras e capas

Uma placa-mãe é montada no gabarito do seu formato, "Gabarito de Placa (ATX)": na bancada o gabarito fica na sua bandeja e nunca se gasta. Um soquete, um slot ou um conector pede o seu próprio corpo de plástico, um ventilador de gabinete a sua própria estrutura, um gabinete, um monitor ou um rack a sua própria moldura e um cabo a sua própria capa. A Injetora os faz com os moldes e as matrizes que você corta ([](jsc:board_machines), [](jsc:mould_cutting)).

## Se algo der errado

> [!PROBLEM] A bancada não começa.
> Uma bandeja tem algo que a peça não leva, falta quantidade de um ingrediente, a peça é de uma era mais nova que a bancada, ou nenhuma energia chega às suas costas.

> [!PROBLEM] A bancada parou com a peça pela metade.
> A bandeja da peça está cheia: tire as peças prontas.

> [!PROBLEM] Um funil não põe nada na bancada.
> Ela não recebe nada pelos lados: ponha os ingredientes à mão.

> [!SEE] jsc:chain_parts
