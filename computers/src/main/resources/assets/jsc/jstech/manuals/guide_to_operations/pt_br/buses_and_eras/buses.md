---
section: buses_and_eras
order: 124
icon: jsc:import_bus
shows: [jsc:import_bus, jsc:export_bus]
covers_family: jsc:buses
---
# Barramentos

Um barramento é uma peça fina que vai na face de um cabo de dados, encostada em um baú ou em uma máquina. Com ele ali, a rede alcança o que está naquele bloco sem você precisar levar nada na mão: o baú da mina se esvazia sozinho para dentro da rede, e a fornalha nunca fica sem minério.

```scene
{"balloons": [{"detail": "Pega os itens do baú que está em cima dele e leva para a rede.", "number": 1, "part": {"box": [2, 11, 2, 14, 16, 14], "x": 1, "y": 0, "z": 1}, "text": "O Barramento de Importação"}, {"detail": "Pega os itens da rede e coloca na fornalha que está em cima dele.", "number": 2, "part": {"box": [2, 11, 2, 14, 16, 14], "x": 5, "y": 0, "z": 1}, "text": "O Barramento de Exportação"}, {"number": 3, "part": {"x": 1, "y": 1, "z": 1}, "text": "O baú"}, {"number": 4, "part": {"x": 5, "y": 1, "z": 1}, "text": "A fornalha"}, {"detail": "Liga os dois barramentos à rede.", "number": 5, "part": {"x": 3, "y": 0, "z": 1}, "text": "O cabo de dados"}], "blocks": [{"data": "{Wires:[{cable:\"jsc:gigabit_cable\"}],Links:[I;32,0,0,0,0,0,0,0,0],Parts:[{Face:1b,Type:\"jsc:import_bus\",Data:{}}]}", "state": "jscore:cable", "x": 1, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:gigabit_cable\"}],Links:[I;48,0,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 2, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:gigabit_cable\"}],Links:[I;48,0,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 3, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:gigabit_cable\"}],Links:[I;48,0,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 4, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:gigabit_cable\"}],Links:[I;16,0,0,0,0,0,0,0,0],Parts:[{Face:1b,Type:\"jsc:export_bus\",Data:{}}]}", "state": "jscore:cable", "x": 5, "y": 0, "z": 1}, {"state": "minecraft:chest[facing=south]", "x": 1, "y": 1, "z": 1}, {"state": "minecraft:furnace[facing=south,lit=false]", "x": 5, "y": 1, "z": 1}], "caption": "Um Barramento de Importação tira os itens de um baú, e um Barramento de Exportação, no mesmo cabo, abastece uma fornalha. Arraste para ver os barramentos de lado.", "height": 120, "view": {"pitch": 30.0, "zoom": 1.35}}
```

> [!DEFINE] Barramento
> Uma peça fina, na face de um cabo de dados, que leva itens da rede para o bloco em que encosta, ou desse bloco para a rede.

Tudo o que um barramento leva de um lado para o outro é uma Operação ([](jsc:what_operations_are)), e quem executa as Operações é o Mainframe da rede. Então, sem um Mainframe na rede, nenhum barramento trabalha ([](jsc:mainframes)).

São três tipos, e cada barramento cuida de um bloco só, aquele em que ele encosta: um baú, um tanque ou uma máquina.

Table: Os tipos de barramento

| Tipo | O que faz |
| --- | --- |
| Barramento de Importação | Tira os itens do bloco e coloca na rede. |
| Barramento de Exportação | Tira os itens da rede e coloca no bloco. |
| Barramento de Armazenamento Externo | Não leva nada de um lado para o outro: a rede passa a usar o bloco como mais um lugar de guardar itens. |

> [!DEFINE] Barramento de Importação
> O barramento que tira os itens do bloco em que encosta e coloca na rede.

> [!DEFINE] Barramento de Exportação
> O barramento que tira os itens da rede e coloca no bloco em que encosta.

Eles também servem para fluidos ([](jsc:fluids)). Já o Barramento de Armazenamento Externo funciona de um jeito bem diferente, então tem uma página só dele ([](jsc:external_storage_bus)).

## Colocando um barramento no cabo

1. Leve um cabo de dados da sua rede até o baú ou a máquina, com uma face do cabo encostada no bloco ([](jsc:data_cables)).
2. Segure o barramento na mão.
3. Clique com o botão direito no cabo, na face em que o barramento deve ficar.
4. Clique com o botão direito no barramento já colocado para abrir a janela dele ([](jsc:bus_window)).
5. Diga o que ele deve levar. Enquanto você não listar nada, o Barramento de Importação leva tudo, e o de Exportação não envia nada ([](jsc:bus_filters_and_tags)).

Deu certo quando a aba ATIVIDADE da janela mostra um movimento com COMPLETED ([](jsc:bus_activity)).

Você não precisa acertar a face com perfeição. Se a face em que você clicar não encostar em nada, e só uma das outras encostar em um baú ou em uma máquina, o barramento vai para ela. Também dá para clicar direto no baú ou na máquina: aí ele vai para o cabo que encosta naquela face, ou para um que encoste em outro lado do bloco.

O cabo tem que ser de acesso ou de backbone, da mesma era do barramento ou de uma mais antiga ([](jsc:data_cables), [](jsc:eras)). Nos outros cabos ele não entra. Cada face aceita uma peça só, e uma face por onde passa um fio não aceita nenhuma.

Para tirar um barramento, agache e use nele uma chave inglesa, como a Chave Inglesa Básica ([](jscore:basic_wrench)), ou quebre ele com a mão mesmo. Ele volta para o seu inventário, e o cabo fica no lugar.

## Quando um barramento trabalha

Um barramento só trabalha quando tudo o que está na {{table}} for verdade. Se ele ficar parado, abra a janela dele e confira item por item.

Table: O que um barramento precisa para trabalhar

| Requisito | O que significa |
| --- | --- |
| O cabo está em uma rede | Num cabo sem rede, nada anda, e a luz da janela diz OFFLINE. |
| A rede tem um Mainframe | Sem um Mainframe ligado e com um sistema instalado, nenhum barramento trabalha. |
| Existe algo para levar | O Barramento de Exportação precisa do item no filtro e na rede, e o de Importação precisa de espaço na rede. |
| O barramento está em LIGADO | Em DESLIGADO, ele fica parado até você ligar de novo. |
| O modo dele permite | Em SOB DEMANDA, ele só trabalha enquanto o bloco do cabo recebe um sinal de redstone. |
| As condições dele estão valendo | Se uma delas não valer, ele espera. |

> [!DEFINE] Condição
> Uma regra que o barramento confere antes de trabalhar, como a quantidade de um item na rede ou a hora do dia.

Dá para ver de fora se um barramento está trabalhando: as luzes dele piscam enquanto ele tiver levado alguma coisa nos últimos 60 ticks, que são 3 segundos.

## Como fazer

A bancada de cada era monta os barramentos dela ([](jsc:electronics_workbench)). Aqui está a receita de cada era, da mais antiga à mais nova.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_import_bus
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_import_bus
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_import_bus
```

```recipes
type: jsc:standard_electronics
making: jsc:import_bus
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_import_bus
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_import_bus
```

## Se algo der errado

> [!PROBLEM] Aparece "Barramentos de armazenamento se instalam em cabos de acesso e de backbone da sua era ou de uma anterior" acima da hotbar.
> O cabo é de outra linha, ou de uma era mais nova que a do barramento. Use um cabo de acesso ou de backbone da mesma era, ou de uma mais antiga ([](jsc:data_cables)).

> [!PROBLEM] Aparece "Todas as faces do cabo ali já têm uma peça ou um fio atravessando".
> Não sobrou face para o barramento. Tire uma peça desse cabo, ou coloque mais um cabo ao lado do baú e use ele.

> [!PROBLEM] Aparece "As peças se instalam num cabo: coloque um ao lado do bloco e depois clique no cabo ou no bloco".
> Você clicou em um baú ou em uma máquina sem nenhum cabo encostado. Leve um cabo de dados até lá primeiro.

> [!PROBLEM] O barramento não leva nada.
> Confira os requisitos da {{table:-1}}. A aba ATIVIDADE mostra o que segurou o barramento e por quê ([](jsc:bus_activity)).

> [!PROBLEM] O barramento ficou na face errada.
> Tire ele dali e clique na face que encosta no baú ou na máquina.

> [!SEE] jsc:bus_filters_and_tags, jsc:buses_by_era
