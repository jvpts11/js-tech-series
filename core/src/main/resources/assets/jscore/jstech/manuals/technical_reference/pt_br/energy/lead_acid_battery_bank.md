---
section: energy
order: 6
icon: jscore:lead_acid_battery_bank
covers: [jscore:lead_acid_battery_bank]
---
# Banco de Baterias de Chumbo-Ácido

## O que é

A bateria básica: células de placas de chumbo em ácido, numa caixa de aço, em baixa tensão.

![Banco de Baterias de Chumbo-Ácido](item:jscore:lead_acid_battery_bank)

## Para que serve

Guardar energia para quando nada a produz e suavizar o que uma linha leva.

Table: O que ele guarda

| Propriedade | Valor |
| --- | --- |
| Armazenamento | 50 MJ |
| Recebe e entrega | 10 kW, 500 J por tick |
| Tensão | Baixa, 400 V |

## Como conseguir

Fabrique-o com quatro barras de ferro nos cantos, uma barra de cobre acima e abaixo de um balde de água e redstone nos lados. Com o J's Industrial instalado, ele é o primeiro banco de energia desse mod, feito com a receita dele.

```recipes
type: minecraft:crafting
making: jscore:lead_acid_battery_bank
```

## Como usar

1. Coloque-o numa linha: ele recebe o que a linha tem de sobra e devolve quando a linha fica curta.
2. O medidor nas laterais mostra o quanto está cheio, em quatro passos.

```scene
{"balloons": [{"number": 1, "part": {"x": 0, "y": 0, "z": 0}, "text": "Um Banco de Baterias de Chumbo-Ácido"}, {"number": 2, "part": {"x": 2, "y": 0, "z": 0}, "text": "Cabo de Cobre Isolado", "detail": "Cabos lado a lado da mesma linha se ligam."}, {"number": 3, "part": {"x": 4, "y": 0, "z": 0}, "text": "Um segundo banco na mesma linha"}], "blocks": [{"state": "jscore:lead_acid_battery_bank[charge=3,facing=north]", "x": 0, "y": 0, "z": 0}, {"state": "jscore:cable", "x": 1, "y": 0, "z": 0, "data": "{Wires:[{cable:\"jscore:insulated_copper_cable\"}],Links:[I;0,0,0,0,0,0,0,4144,0]}"}, {"state": "jscore:cable", "x": 2, "y": 0, "z": 0, "data": "{Wires:[{cable:\"jscore:insulated_copper_cable\"}],Links:[I;0,0,0,0,0,0,0,48,0]}"}, {"state": "jscore:cable", "x": 3, "y": 0, "z": 0, "data": "{Wires:[{cable:\"jscore:insulated_copper_cable\"}],Links:[I;0,0,0,0,0,0,0,8240,0]}"}, {"state": "jscore:lead_acid_battery_bank[charge=3,facing=north]", "x": 4, "y": 0, "z": 0}], "caption": "Dois bancos de baterias numa linha de Cabo de Cobre Isolado. Arraste para ver o outro lado.", "height": 120}
```

## O que pode dar errado

> [!PROBLEM] Ele não carrega nem entrega.
> Ele recebe e entrega por qualquer face, mas só por uma linha ligada a ele; lance um cabo até ele.
