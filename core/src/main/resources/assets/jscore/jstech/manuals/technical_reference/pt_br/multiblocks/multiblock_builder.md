---
section: multiblocks
order: 11
icon: jscore:multiblock_builder
covers: [jscore:multiblock_builder]
---
# Construtor de Multiblocos

## O que é

Um instrumento de mão que constrói para você um multibloco em volta do terminal dele, bloco a bloco, do seu inventário: diz o que vai colocar e quanto de cada um você tem, e pergunta o que vai onde um lugar aceita vários blocos.

![Construtor de Multiblocos](item:jscore:multiblock_builder)

## Para que serve

Construir um multibloco grande sem colocar cada bloco dele à mão.

## Como conseguir

Faça-o numa mesa de trabalho, de cobre, vidro, redstone e um lingote de ferro. No criativo, pegue-o da aba J's Tech.

```recipes
type: minecraft:crafting
making: jscore:multiblock_builder
```

## Como usar

1. Coloque o terminal do multibloco e use o construtor nele: ele fica mirado nele, e o mostrador diz o que falta e o que você tem. Ou use-o num Projetor de Estruturas que mostre o multibloco: ele o constrói onde o projetor o mostra, com terminal e tudo, que é o jeito para um terminal que fica longe do chão.
2. Na página de escolhas, escolha com as setas o que vai onde um lugar aceita vários blocos.
3. Aperte OK: primeiro ele tira o que estiver onde o multibloco precisa ficar vazio ou onde vai outro bloco, de cima para baixo, e devolve os blocos a você; depois constrói, um bloco de cada vez, como você os colocaria. HOLD o segura e o faz continuar.
4. MOSTRAR mostra os fantasmas do multibloco enquanto você o segura; LUZ acende o mostrador.

## O que pode dar errado

> [!PROBLEM] Ele diz que não mira um multibloco que conheça.
> O bloco não é o terminal de um multibloco, ou o projetor não mostra nada. Use-o no próprio terminal, ou escolha o multibloco no projetor.

> [!PROBLEM] Ele para com um motivo.
> Acabou um bloco, você se afastou demais, um lugar está protegido, ou algo que ele não move está no caminho, como a rocha-matriz. O mostrador diz qual; resolva e aperte OK de novo.
