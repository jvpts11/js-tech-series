---
section: energy
order: 1
icon: minecraft:redstone
---
# Energia (FE)

## O que é

Energia é o que faz as máquinas e os computadores funcionarem. Ela é contada em FE, a mesma unidade que quase todo mod de máquinas usa, então o gerador de outro mod faz as máquinas da série funcionarem, e o contrário também.

As telas da série muitas vezes mostram isso em unidades de verdade: joules (J) para a quantidade e watts (W) para a velocidade com que ela passa. Um FE vale um joule, então 1 FE por tick são 20 W, e um gerador de 5 kW faz 250 FE por tick.

## Para que serve

O gerador faz a energia, o cabo leva, e a máquina gasta enquanto trabalha. Já a bateria guarda para depois.

> [!DEFINE] Tick
> O compasso do jogo: 20 ticks são um segundo. Então 40 FE por tick são 800 FE por segundo.

> [!DEFINE] Buffer
> A energia que uma máquina consegue guardar, como se tivesse uma bateria pequena dentro. É o que mantém a máquina trabalhando mais um pouco quando a energia para de chegar.

## Como conseguir

Você precisa de um gerador. O J's Industrial tem o [Gerador a Carvão](jsindustrial:coal_generator), que você pega na aba criativa dele e queima carvão, carvão vegetal, tábuas ou troncos. O J's Core e o J's Computers não têm nenhum, então, sem o J's Industrial, use o gerador de qualquer outro mod que faça FE.

## Como usar

1. Coloque um gerador e dê a ele o que queimar.
2. Encoste as máquinas nele, ou leve Cabo de Cobre Isolado dele até elas ([](jscore:insulated_copper_cable)).
3. Olhe a barra de energia da máquina: ela sobe enquanto a energia chega, e a máquina começa a trabalhar assim que tiver o bastante.
4. Coloque um Banco de Baterias de Chumbo-Ácido na linha para guardar o que sobrar ([](jscore:lead_acid_battery_bank)).

## O que pode dar errado

> [!PROBLEM] A máquina trabalha aos trancos.
> Ela gasta mais por tick do que os geradores fazem. Coloque mais um gerador, ou deixe menos máquinas ligadas ao mesmo tempo.

> [!PROBLEM] O gerador tem combustível, mas nada recebe energia.
> Não tem nada encostado nele e nenhum cabo sai dele, então ligue uma máquina ali. O Gerador a Carvão só queima o que as máquinas puxam: se ele está parado com combustível dentro, não é defeito, é que ninguém está pedindo energia.

> [!PROBLEM] Você não sabe para onde a energia está indo.
> Prenda o Alicate Amperímetro na linha ou na máquina, que ele mostra ([](jscore:clamp_meter)).
