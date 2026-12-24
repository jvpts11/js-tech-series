---
section: starships
order: 8
icon: jsspace:ship_pad
covers: [jsspace:ship_pad, jsspace:ship_pad_plate, jsspace:ship_pad_truss, jsspace:ship_pad_step, jsspace:ship_pad_mast]
---
# Plataforma de Pouso de Naves

## O que é

É o heliponto da sua base, só que para naves: uma plataforma redonda e elevada, que o piloto automático encontra sozinho. O piso, de Placas de Plataforma de Naves, tem vinte e um blocos de diâmetro e fica três blocos acima do chão, em cima de uma armação de Treliça de Plataforma de Naves. De um lado desce uma escada de Degraus de Plataforma de Naves, e em quatro cantos fica um Mastro de Luz de Plataforma de Naves, com seis blocos de altura. O terminal, que é o bloco chamado Plataforma de Pouso de Naves, fica no piso, perto do topo da escada.

Quando está completa, ela aparece inteira com a forma final: o anel de toque, a faixa de perigo e a cruz amarela no piso, luzes ciano em volta da borda e, nos mastros, holofotes e lâmpadas vermelhas que acendem no escuro.

Também existe uma versão rente ao chão: um octógono das mesmas placas, com a mesma largura, dez blocos do meio até cada lado e catorze na diagonal. O terminal vai em cima das placas, no mesmo lugar em que ficaria na versão alta. A pintura e as luzes da borda são iguais.

## Para que serve

Para a nave voltar para casa sozinha, com o piloto automático em POUSO. Ele acha qualquer plataforma que você pode usar a até 512 blocos e pousa bem no meio, não importa para que lado ela foi construída. E lá da órbita ela também aparece na página DEST da nave, na lista de lugares onde descer.

Não confunda com a [plataforma dos foguetes](jsspace:landing_platform): os estágios pousam naquela, não nesta.

## Como conseguir

No menu criativo, aba J's Space.

## Como usar

```multiblock
id: jsspace:ship_pad
caption: A Plataforma de Pouso de Naves, pronta
height: 120
```

1. Monte a armação com dois blocos de altura: uma coluna no meio e um anel de postes reforçados em volta. Se for a versão rente ao chão, coloque o octógono de placas direto no terreno e pule para o passo 3.
2. Coloque o piso em cima, a escada descendo da borda e os mastros nos cantos. O [Projetor de Estruturas](jscore:structure_projector) do J's Core mostra cada bloco, e um [Construtor de Multiblocos](jscore:multiblock_builder) usado nele monta tudo, com o terminal por último.
3. Coloque o terminal no piso, perto do topo da escada. Quem coloca vira o dono da plataforma.
4. Para dividir ela com os outros, o dono gira a chave na aba Proteção do terminal, e libera para a equipe ou para todo mundo.
5. A até 512 blocos dali, aperte [[J]] no comando da nave até chegar em POUSO ([pilotar uma nave](jsspace:flying_a_ship)). Ela vem voando alto, freia quando chega perto e desce pairando em cima do meio.

## O que pode dar errado

> [!PROBLEM] O POUSO não escolhe a plataforma.
> Ou ela não está formada, ou fica em outro mundo ou a mais de 512 blocos, ou você não tem permissão para usar, ou já tem uma nave em cima dela.

> [!PROBLEM] A plataforma não se forma.
> Falta um bloco, ou tem um bloco errado. O Projetor de Estruturas mostra qual.

> [!CAUTION]
> Se você desmontar a plataforma, ou quebrar o terminal, o POUSO não acha mais ela.
