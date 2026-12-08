---
section: multiblocks
order: 10
icon: jscore:structure_projector
covers: [jscore:structure_projector]
---
# Projetor de Estruturas

## O que é

Um projetor que mostra no mundo qualquer multibloco de qualquer mod que você tenha, antes de você construí-lo: os blocos que ainda faltam como fantasmas pálidos, um bloco errado contornado de vermelho, e acima da estrutura quanto já está no lugar.

![Projetor de Estruturas](item:jscore:structure_projector)

## Para que serve

Montar um multibloco certo de primeira, bloco a bloco, sem contar camadas numa figura.

> [!DEFINE] Fantasma
> Um bloco pálido e transparente onde ainda vai um bloco do multibloco. Olhe para um, de até 32 blocos de distância, para contorná-lo e ver qual bloco e em qual camada; plantas e o projetor não atrapalham.

## Como conseguir

Faça-o numa mesa de trabalho, de ferro, vidro, redstone, um fragmento de ametista e um lingote de cobre. No criativo, pegue-o da aba J's Tech.

```recipes
type: minecraft:crafting
making: jscore:structure_projector
```

## Como usar

1. Coloque-o do lado de cá de onde o multibloco vai ficar, olhando para lá: ele mostra o multibloco depois de si, na sua frente.
2. Use-o para abrir a tela e escolher o multibloco na lista.
3. Gire-o com o botão giratório, espelhe-o se ele deixar, e mostre-o uma camada de cada vez com a roda da camada, ou só o que ainda falta.
4. Construa sobre os fantasmas: cada um some quando seu bloco é colocado, e a contagem acima acompanha.

## O que pode dar errado

> [!PROBLEM] Nada aparece.
> O interruptor está desligado, nenhum multibloco foi escolhido, ou você está a mais de 64 blocos.

> [!PROBLEM] Um bloco continua contornado de vermelho.
> Outro bloco está ali. Quebre-o e coloque o que o fantasma mostra.

> [!PROBLEM] Blocos sem fantasma, até o chão, aparecem contornados de vermelho.
> Ali o multibloco precisa ficar vazio, como a cova de uma doca cavada no chão: quebre-os até não sobrar nada. Um multibloco enterrado mostra as camadas enterradas abaixo do projetor, com a camada que fica sobre o chão no nível dele.
