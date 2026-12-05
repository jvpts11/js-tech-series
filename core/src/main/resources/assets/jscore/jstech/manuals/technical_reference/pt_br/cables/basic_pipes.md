---
section: cables
order: 29
icon: jscore:copper_pipe
covers: [jscore:copper_pipe, jscore:iron_gas_pipe, jscore:vacuum_jacketed_pipe]
---
# Canos Básicos

## O que é

Três canos com vidro em todo o comprimento entre os trilhos da sua armação, que mostra o que passa dentro no seu nível, correndo para o lado em que vai. Canos de tipos diferentes dividem um bloco, cada um no seu lugar da cruz deles: o Cano de Cobre no meio, o Cano de Gás de Ferro em cima, o Cano com Camisa de Vácuo à direita. Um cano sozinho num bloco passa pelo meio dele. Cano e cabo nunca dividem um bloco.

![Cano de Cobre](item:jscore:copper_pipe)

![Cano de Gás de Ferro](item:jscore:iron_gas_pipe)

![Cano com Camisa de Vácuo](item:jscore:vacuum_jacketed_pipe)

## Para que serve

Levar líquidos e gases do que os produz até o que os usa ou guarda.

Table: O que cada um leva

| Propriedade | Valor |
| --- | --- |
| Cano de Cobre | Líquidos até 200 °C, 100 mB por tick |
| Cano de Gás de Ferro | Gases em baixa pressão, 100 mB por tick |
| Cano com Camisa de Vácuo | Líquidos dos mais frios até 200 °C, 400 mB por tick |

## Como conseguir

Fabrique seis com uma fileira de painéis de vidro entre duas fileiras de barras de cobre, ou de barras de ferro para o cano de gás; quatro canos criogênicos com ferro, painéis de vidro e obsidiana. Com o J's Industrial instalado, eles são os primeiros canos desse mod, feitos com as receitas dele.

```recipes
type: minecraft:crafting
making: jscore:copper_pipe
```

```recipes
type: minecraft:crafting
making: jscore:iron_gas_pipe
```

```recipes
type: minecraft:crafting
making: jscore:vacuum_jacketed_pipe
```

## Como usar

1. Lance um cano da saída de uma máquina até a entrada de outra: a máquina empurra pelo cano o que produz.
2. Dois tanques nunca derramam um no outro sozinhos: ajuste a ponta do que deve esvaziar para puxar, com a Chave Inglesa Básica.
3. Cada ponta pode ser ajustada à parte: o modo, a prioridade, a taxa, o canal e o filtro.

## O que pode dar errado

> [!PROBLEM] Um cano estoura ou racha e vaza.
> Um líquido quente ou frio demais para ele chegou até ele por um tempo. Use o cano feito para esse líquido.

> [!PROBLEM] Nada passa.
> A ponta do cano pode estar desligada, em outro canal, ou com um filtro que não deixa nada passar.
