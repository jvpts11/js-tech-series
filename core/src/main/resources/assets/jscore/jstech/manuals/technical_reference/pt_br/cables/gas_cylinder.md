---
section: cables
order: 31
icon: jscore:gas_cylinder
covers: [jscore:gas_cylinder]
---
# Cilindro de Gás

## O que é

É um cilindro fino de aço, com um registro de bronze, que leva um gás na mão, do mesmo jeito que um balde leva um fluido. Cabem 10.000 mB nele (50 litros a 200 vezes a pressão do ar), e cada cilindro ocupa um slot. O ombro dele é pintado com a cor que a norma europeia dá para o gás que está dentro, e o vazio fica com o aço à mostra.

A {{table}} mostra as cores dessa norma.

Table: A cor do ombro pela norma europeia

| Propriedade | Valor |
| --- | --- |
| Cloro, flúor | Amarelo: tóxico e corrosivo |
| Argônio | Verde-escuro |
| Hidrogênio | Vermelho: inflamável |
| Oxigênio | Branco |
| Nitrogênio | Preto |
| Criptônio, neônio, xenônio | Verde vivo: inerte |
| Hélio | Marrom |
| Dióxido de carbono | Cinza |

Um gás que a norma não cita aparece com a cor dele mesmo.

![Cilindro de Gás](item:jscore:gas_cylinder)

## Para que serve

Para levar um gás na mão de onde ele é feito até onde ele é usado, sem precisar de cano entre um e outro. Ele também serve para dizer qual gás você quer nos lugares em que se escolhe um, como o balde faz com os fluidos: no [filtro de um barramento](jsc:bus_filters_and_tags) ou num [padrão](jsc:patterns) do J's Computers, por exemplo.

## Como conseguir

Na crafting table, com sete chapas de aço nos lados e no fundo e um lingote de bronze em cima, que é o registro. Se nenhum mod do seu mundo faz chapas de aço, sete lingotes de ferro entram no lugar delas. O bronze também sai da crafting table: três lingotes de cobre e um de estanho dão quatro ([](jscore:shared_materials)).

```recipes
type: minecraft:crafting
making: jscore:gas_cylinder
```

```recipes
type: minecraft:crafting
making: jscore:bronze_ingot
```

## Como usar

1. Para encher, use o cilindro num bloco que solta gás, como a saída de gás de uma máquina ou um tanque: ele pega o gás daquele bloco.
2. Para esvaziar, agache e use o cilindro num bloco que recebe gás, como a entrada de gás de uma máquina ou um tanque.
3. O ombro e a dica dizem qual gás está dentro, e a barra na dica mostra o quanto ele está cheio.
4. Para indicar um gás que você ainda não tem, use um cilindro vazio no ar: abre uma lista com todos os gases. Clique em um e aperte Marcar. O cilindro fica com a cor daquele gás, vale por ele num padrão e só enche com ele.
5. Para tirar a marca, agache e use o cilindro no ar.

## O que pode dar errado

> [!PROBLEM] Ele não pega nada de um bloco cheio de gás.
> O cilindro leva um gás só de cada vez: com gás dentro, ou marcado para um gás, ele só enche com aquele. Esvazie o cilindro antes, ou tire a marca.

> [!PROBLEM] O ombro está com uma cor que não aparece na tabela.
> A norma europeia não cita o gás que está dentro, então o ombro fica com a cor do próprio gás.

> [!SEE] jscore:basic_pipes, jscore:gas_vent
