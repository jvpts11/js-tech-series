---
section: cables
order: 31
icon: jscore:gas_cylinder
covers: [jscore:gas_cylinder]
---
# Cilindro de Gás

## O que é

Um cilindro estreito de aço com um registro de bronze que leva um gás na mão, como um balde leva um fluido: 10.000 mB, 50 litros a 200 vezes a pressão do ar, um cilindro por pilha. O ombro é pintado na cor que o código europeu dá ao gás de dentro, e um vazio mostra o aço do corpo.

A {{table}} mostra os ombros pelo código europeu.

Table: Ombros pelo código europeu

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

Um gás que o código não nomeia mostra a sua própria cor.

![Cilindro de Gás](item:jscore:gas_cylinder)

## Para que serve

Levar um gás na mão de onde ele é feito até onde é usado, e nomear um gás onde um gás é escolhido, como um balde nomeia um fluido.

## Como conseguir

Fabrique com sete placas de aço nos lados e no fundo e uma barra de bronze em cima, o registro. Num mundo em que nenhum mod faz placas de aço, sete barras de ferro ficam no lugar delas. O bronze sai de três barras de cobre e uma de estanho na bancada, que dão quatro.

```recipes
type: minecraft:crafting
making: jscore:gas_cylinder
```

```recipes
type: minecraft:crafting
making: jscore:bronze_ingot
```

## Como usar

1. Use-o num bloco que dá gás, a saída de gás de uma máquina ou um tanque: ele enche com o gás desse bloco.
2. Agachado, use-o num bloco que recebe gás, a entrada de gás de uma máquina ou um tanque: ele esvazia nele.
3. O ombro e a dica dizem qual gás ele leva, e a barra da dica quanto está cheio.

## O que pode dar errado

> [!PROBLEM] Ele não pega nada de um bloco cheio de gás.
> Ele leva um gás de cada vez: com gás dentro, só enche do mesmo gás. Esvazie-o antes.

> [!PROBLEM] O ombro mostra uma cor que a tabela não lista.
> O gás dentro é um que o código europeu não nomeia: o ombro fica com a cor do próprio gás.
