---
section: cables
order: 29
icon: jscore:copper_pipe
covers: [jscore:copper_pipe, jscore:iron_gas_pipe, jscore:vacuum_jacketed_pipe]
---
# Canos Básicos

## O que é

São três canos que levam líquidos e gases entre máquinas e tanques. Eles têm vidro no comprimento todo, então dá para ver o que está passando ali dentro, o quanto o cano está cheio e para que lado a coisa corre.

![Cano de Cobre](item:jscore:copper_pipe)

![Cano de Gás de Ferro](item:jscore:iron_gas_pipe)

![Cano com Camisa de Vácuo](item:jscore:vacuum_jacketed_pipe)

Canos de tipos diferentes cabem no mesmo bloco, cada um no seu lugar: o Cano de Cobre fica no meio, o Cano de Gás de Ferro em cima e o Cano com Camisa de Vácuo à direita. Sozinho no bloco, o cano passa pelo meio dele. Já cano e cabo nunca ficam no mesmo bloco.

## Para que serve

Para levar líquidos e gases de quem produz até quem usa ou guarda. Escolha o cano pelo que você vai passar nele: a {{table}} mostra o que cada um aguenta.

Table: O que cada um leva

| Propriedade | Valor |
| --- | --- |
| Cano de Cobre | Líquidos de -73 °C a 200 °C, 100 mB por tick |
| Cano de Gás de Ferro | Gases em baixa pressão, 100 mB por tick |
| Cano com Camisa de Vácuo | Líquidos dos mais frios até 200 °C, 400 mB por tick |

Nitrogênio Líquido, Oxigênio Líquido e os outros líquidos muito abaixo de zero precisam do Cano com Camisa de Vácuo: ele tem duas paredes com vácuo no meio, e é isso que segura o frio lá dentro.

## Como conseguir

Os três são craftados na crafting table. Uma fileira de vidraças entre duas fileiras de lingotes de cobre dá seis Canos de Cobre, e a mesma receita com lingotes de ferro dá seis Canos de Gás de Ferro. Já ferro, vidraças e obsidiana dão quatro Canos com Camisa de Vácuo.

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

1. Leve o cano da saída de uma máquina até a entrada da outra, do mesmo jeito que você coloca um cabo: um clique coloca um, e segurando o clique e olhando mais adiante você coloca um trecho inteiro ([](jscore:cable_block)).
2. Para máquinas, é só isso: a máquina empurra sozinha para o cano o que ela produz, e você vê a coisa passando pelo vidro.
3. Já entre dois tanques nada passa sozinho. Use a Chave Inglesa Básica na ponta que encosta no tanque que vai esvaziar, até aparecer Puxar ([](jscore:basic_wrench)).
4. Para ajustar mais coisas numa ponta, agache e use a chave nela. Abre uma tela com o modo, a prioridade, a taxa, o canal, o filtro e o que a redstone faz com aquela ponta.

## O que pode dar errado

> [!PROBLEM] Um cano estoura ou racha, e vaza tudo.
> Ele passou uns cinco segundos levando um líquido quente demais ou frio demais para ele. Coloque o cano feito para aquele líquido ({{table:-1}}).

> [!PROBLEM] Não passa nada.
> A ponta pode estar desligada, num canal diferente do das outras pontas, esperando um sinal de redstone, ou com um filtro que barra tudo. Entre dois tanques, uma das pontas tem que estar em Puxar. Com a Chave Inglesa Básica na mão, o que passa no cano aparece ao lado da mira.

> [!PROBLEM] Passa menos do que a máquina produz.
> Cada cano tem um limite por tick ({{table:-1}}), e a Sonda de Rede mostra o quanto a linha está cheia ([](jscore:network_probe)). Coloque uma segunda linha, tingida de outra cor para que as duas não se liguem uma na outra.

> [!SEE] jscore:gas_vent, jscore:gas_cylinder
