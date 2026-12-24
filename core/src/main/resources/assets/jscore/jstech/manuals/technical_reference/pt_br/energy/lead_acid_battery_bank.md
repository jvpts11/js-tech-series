---
section: energy
order: 6
icon: jscore:lead_acid_battery_bank
covers: [jscore:lead_acid_battery_bank]
---
# Banco de Baterias de Chumbo-Ácido

## O que é

É a bateria básica, um bloco que guarda energia: placas de chumbo mergulhadas em ácido, dentro de uma caixa de aço, em baixa tensão.

![Banco de Baterias de Chumbo-Ácido](item:jscore:lead_acid_battery_bank)

## Para que serve

Para guardar energia para quando ninguém estiver produzindo. Ele enche enquanto os geradores fazem mais do que as máquinas gastam, e devolve quando eles fazem menos, então a linha não cai toda hora.

Table: O que ele guarda

| Propriedade | Valor |
| --- | --- |
| Armazenamento | 50 MJ |
| Recebe e entrega | 10 kW, 500 J por tick |
| Tensão | Baixa, 400 V |

Um joule é um FE, então um banco cheio tem 50.000.000 FE. Uma linha puxando os 10 kW inteiros leva mais ou menos uma hora e vinte para esvaziar ele.

## Como conseguir

Na crafting table, com quatro lingotes de ferro nos cantos, um lingote de cobre em cima e outro embaixo de um balde de água, e pó de redstone dos dois lados.

```recipes
type: minecraft:crafting
making: jscore:lead_acid_battery_bank
```

## Como usar

1. Coloque o banco e leve um Cabo de Cobre Isolado dele até a linha ([](jscore:insulated_copper_cable)). Ele pega o que está sobrando e devolve quando falta.
2. O medidor nos lados mostra o quanto ele está cheio, em quatro níveis. Para saber o valor exato, prenda o Alicate Amperímetro nele, ou olhe para ele com o Jade instalado ([](jscore:clamp_meter)).
3. Para mudar ele de lugar, quebre com uma picareta: a carga vai junto no item, e a dica diz quanto tem.
4. Para guardar mais, coloque mais bancos na mesma linha.

```scene
{"balloons": [{"number": 1, "part": {"x": 0, "y": 0, "z": 0}, "text": "Um Banco de Baterias de Chumbo-Ácido"}, {"number": 2, "part": {"x": 2, "y": 0, "z": 0}, "text": "Cabo de Cobre Isolado", "detail": "Cabos do mesmo tipo, lado a lado, se ligam."}, {"number": 3, "part": {"x": 4, "y": 0, "z": 0}, "text": "Um segundo banco na mesma linha"}], "blocks": [{"state": "jscore:lead_acid_battery_bank[charge=3,facing=north]", "x": 0, "y": 0, "z": 0}, {"state": "jscore:cable", "x": 1, "y": 0, "z": 0, "data": "{Wires:[{cable:\"jscore:insulated_copper_cable\"}],Links:[I;0,0,0,0,0,0,0,4144,0]}"}, {"state": "jscore:cable", "x": 2, "y": 0, "z": 0, "data": "{Wires:[{cable:\"jscore:insulated_copper_cable\"}],Links:[I;0,0,0,0,0,0,0,48,0]}"}, {"state": "jscore:cable", "x": 3, "y": 0, "z": 0, "data": "{Wires:[{cable:\"jscore:insulated_copper_cable\"}],Links:[I;0,0,0,0,0,0,0,8240,0]}"}, {"state": "jscore:lead_acid_battery_bank[charge=3,facing=north]", "x": 4, "y": 0, "z": 0}], "caption": "Dois bancos de baterias numa linha de Cabo de Cobre Isolado. Arraste para ver o outro lado.", "height": 120}
```

## O que pode dar errado

> [!PROBLEM] Ele não carrega nem entrega nada.
> Ele recebe e entrega por qualquer face, mas não empurra energia para um bloco que só está encostado nele. Passe um cabo entre os dois.

> [!PROBLEM] Ele nunca enche.
> As máquinas da linha gastam tudo o que os geradores fazem. Coloque mais um gerador, ou desligue algumas máquinas.
