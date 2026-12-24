---
section: energy
order: 5
icon: jscore:insulated_copper_cable
covers: [jscore:insulated_copper_cable]
---
# Cabo de Cobre Isolado

## O que é

É o cabo de energia básico: cobre coberto de borracha preta, que vai no mesmo bloco de cabos que todos os outros da série ([](jscore:cable_block)).

![Cabo de Cobre Isolado](item:jscore:insulated_copper_cable)

## Para que serve

Para levar energia de quem produz ou guarda até quem gasta, de bloco em bloco. Ele leva FE até a máquina de qualquer mod. Só que, num mundo em que o dono ligou a J's Energy, ele vira a linha de baixa tensão dela, e aí uma máquina que só aceita FE precisa de um conversor no meio ([](jscore:fe_converters)).

Table: O que ele leva

| Propriedade | Valor |
| --- | --- |
| Tensão | Baixa, 400 V |
| O máximo que leva | 10 kW, 500 J por tick |
| O que perde | Um décimo do que leva a cada cem blocos |

Um joule é um FE, então isso dá 500 FE por tick: dois Geradores a Carvão do J's Industrial já enchem uma linha.

## Como conseguir

Seis saem de uma vez na crafting table, com uma fileira de lingotes de cobre entre duas fileiras de algas secas.

```recipes
type: minecraft:crafting
making: jscore:insulated_copper_cable
```

## Como usar

1. Leve o cabo de um gerador ou de uma bateria até a máquina. Ele se encaixa sozinho em qualquer face que receba ou entregue energia.
2. Deixe a linha curta: quanto mais longa, mais energia se perde no caminho.
3. Para ver o que está passando, prenda o Alicate Amperímetro nele ([](jscore:clamp_meter)).

## O que pode dar errado

> [!PROBLEM] A máquina lá na ponta recebe menos do que precisa.
> A linha leva no máximo 10 kW e ainda perde um pouco no caminho. Passe uma segunda linha, tingida de outra cor para que as duas não se liguem, ou encurte o trajeto.

> [!PROBLEM] A máquina lá na ponta não recebe nada.
> Olhe as duas pontas do cabo. Se ele não tem encaixe no bloco, ou está numa face que não recebe energia, ou aquela ponta foi deixada em Desligada com a chave ([](jscore:basic_wrench)).

> [!SEE] jscore:lead_acid_battery_bank
