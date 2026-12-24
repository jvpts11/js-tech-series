---
section: multiblocks
order: 10
icon: jscore:structure_projector
covers: [jscore:structure_projector]
---
# Projetor de Estruturas

## O que é

É um projetor que mostra no mundo qualquer multibloco, de qualquer mod que você tenha, antes de você construir. Os blocos que faltam aparecem como fantasmas clarinhos, um bloco errado fica contornado de vermelho, e em cima da estrutura aparece quanto já está pronto. Não gasta energia.

![Projetor de Estruturas](item:jscore:structure_projector)

## Para que serve

Para montar um multibloco certo de primeira, bloco a bloco, sem ficar contando camada numa figura. Se você quiser que os blocos também sejam colocados para você, use o Construtor de Multiblocos nele ([](jscore:multiblock_builder)).

> [!DEFINE] Fantasma
> Um bloco claro e transparente no lugar em que ainda falta um bloco do multibloco. Olhe para ele, a até 32 blocos, para ver o contorno, qual bloco vai ali e em qual camada. Plantas e o próprio projetor não atrapalham.

## Como conseguir

Na crafting table, com ferro, vidro, redstone, um fragmento de ametista e um lingote de cobre.

```recipes
type: minecraft:crafting
making: jscore:structure_projector
```

## Como usar

1. Coloque o projetor antes do lugar em que o multibloco vai ficar, olhando para lá: ele mostra a estrutura do outro lado dele, na sua frente.
2. Use o projetor para abrir a tela e escolha o multibloco na lista.
3. Gire com o botão, espelhe se o multibloco deixar, e veja uma camada de cada vez com a roda da camada, ou só o que falta.
4. Construa em cima dos fantasmas, começando pela camada de baixo. Cada um some quando o bloco dele é colocado, e a contagem lá em cima acompanha. A tela diz quantos blocos de cada tipo ainda faltam.
5. Quando a contagem disser que não falta nada, o multibloco está completo. Tire o projetor dali, ou deixe para conferir a máquina depois.

## Um desenho feito no computador

O projetor também mostra um desenho que você fez num computador do J's Computers, no programa AutodeckCAD ([a página dele](jsc:autodeckcad)). Ligue um Cabo Periférico em qualquer lado do projetor, menos no que está virado para você e no que está virado para a estrutura. No AutodeckCAD, aperte Enviar ao projetor.

O desenho aparece no topo da lista, com o nome dele, e o projetor mostra como se fosse um multibloco: girado, espelhado, uma camada de cada vez ou só o que falta. Ele fica guardado até você mandar outro ou desligar o projetor. Sem cabo nenhum, o projetor funciona sozinho.

## O que pode dar errado

> [!PROBLEM] Não aparece nada.
> O projetor está desligado, você não escolheu um multibloco, ou está a mais de 64 blocos dele.

> [!PROBLEM] Um bloco continua contornado de vermelho.
> Tem outro bloco ali. Quebre esse e coloque o que o fantasma mostra.

> [!PROBLEM] Blocos sem fantasma, até o chão, aparecem contornados de vermelho.
> Ali o multibloco precisa ficar vazio, como o fosso de uma doca cavado no chão. Quebre tudo até não sobrar nada. Quando o multibloco fica enterrado, as camadas de baixo aparecem abaixo do projetor, e a que fica no chão aparece na altura dele.

> [!PROBLEM] Todos os blocos estão no lugar, e a máquina não funciona.
> A forma está certa, então o problema é outro. Veja na página da máquina de que energia, cabos e materiais ela precisa.
