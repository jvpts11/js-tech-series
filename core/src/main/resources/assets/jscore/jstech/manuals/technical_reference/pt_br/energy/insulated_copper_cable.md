---
section: energy
order: 5
icon: jscore:insulated_copper_cable
covers: [jscore:insulated_copper_cable]
---
# Cabo de Cobre Isolado

## O que é

O cabo básico: uma linha de baixa tensão da J's Energy, cobre em borracha preta, lançado como todo cabo da série no bloco de cabos compartilhado.

![Cabo de Cobre Isolado](item:jscore:insulated_copper_cable)

## Para que serve

Levar energia do que a produz ou guarda até o que a gasta, bloco a bloco. Enquanto a J's Energy está desligada, como vem de fábrica, ele leva FE até a máquina de qualquer mod.

Table: O que ele leva

| Propriedade | Valor |
| --- | --- |
| Tensão | Baixa, 400 V |
| O máximo que leva | 10 kW, 500 J por tick |
| O que perde | Um décimo do que leva a cada cem blocos |

## Como conseguir

Fabrique seis com uma fileira de barras de cobre entre duas fileiras de alga seca. Com o J's Industrial instalado, ele é o primeiro cabo desse mod, feito com a receita dele.

```recipes
type: minecraft:crafting
making: jscore:insulated_copper_cable
```

## Como usar

1. Lance-o de um armazenamento ou de um gerador até uma máquina.
2. Uma linha mais longa do que precisa perde mais no caminho: mantenha-a curta.

## O que pode dar errado

> [!PROBLEM] A máquina na ponta recebe menos do que precisa.
> A linha leva no máximo 10 kW e perde um pouco no caminho; lance uma segunda linha ou deixe-a mais curta.
