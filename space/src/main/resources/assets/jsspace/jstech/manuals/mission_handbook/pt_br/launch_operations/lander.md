---
section: launch_operations
order: 5
icon: jsspace:landing_leg
covers: [jsspace:lander_ladder, jsspace:lander_leg, jsspace:landing_leg, jsspace:leg_actuator, jsspace:leg_mount, jsspace:descent_foil]
---
# Módulo Lunar e Pernas de Pouso

## O que é

É aquilo em que o foguete se apoia quando chega ao chão, e existem dois jeitos de fazer isso. O primeiro são as Pernas de Pouso, uma peça de uma camada só, com três ou cinco blocos de largura: uma Perna de Pouso em cada canto, Atuadores da Perna do lado e, na maior, um Suporte da Perna no meio de cada lado.

O segundo é o módulo lunar, que vem em duas peças, cada uma com cinco blocos de largura e três de altura. O Estágio de Descida tem o Motor de Descida embaixo de duas camadas de Manta de Descida, uma Perna do Módulo Lunar no meio de cada lado e a Escada do Módulo Lunar num deles. Em cima dele vai o Estágio de Subida, que é a cabine, com lugar para uma pessoa. Tanto o módulo quanto as pernas viajam dobrados e se abrem na hora de pousar.

## Para que serve

Para pousar onde só paraquedas não resolve, como na [Lua](jsspace:the_moon) e em [Marte](jsspace:mars), freando com o motor. As pernas têm outro uso também: um estágio gasto que tenha pernas e motor consegue voltar para uma [plataforma de pouso](jsspace:landing_platform).

Na hora de ir embora, o estágio de subida decola e deixa o de descida para trás, servindo de base, igual aos módulos da Apollo. A diferença é que o nosso leva a tripulação até em casa: ele tem escudo térmico para frear no ar do Overworld, paraquedas para descer e propelente para sair da Lua e fazer a viagem de volta.

## Como conseguir

No menu criativo, aba J's Space.

## Como usar

1. Na tela do Projeto de Foguete, ponha as Pernas de Pouso em cima do motor do estágio, embaixo dos tanques. Dobradas, elas ficam encostadas no tanque.
2. Se for usar o módulo lunar, ponha o estágio de descida em cima de um Anel de Instrumentos de cinco blocos, no topo do foguete, e o estágio de subida em cima dele. Quando o pouso começa, o módulo solta tudo o que está embaixo, que some no espaço, e desce sozinho.
3. Marque o pouso no [computador de voo](jsspace:flight_computer) e guarde propelente para frear.
4. Depois de pousar, clique na escotilha da frente da cabine para sair, e volte pela escada. Ela abre para dentro, e se fecha sozinha quando o módulo decola.

### Um foguete para a Lua

O módulo guarda os dois estágios dele para a Lua. Isso quer dizer que a subida e a viagem de ida saem só dos estágios que estão embaixo, e eles precisam somar 13.500 m/s: 9.400 para chegar à órbita e mais 4.100 até a Lua. Some esses estágios você mesmo na tela do Projeto de Foguete, porque a barra de Destinos conta os do módulo também, e aí parece que dá quando não dá.

O foguete da {{table}} chega a uns 14.000. Todas as peças têm cinco blocos de largura, e do lado do primeiro motor vão quatro boosters, cada um com um Motor de Nível do Mar e um Tanque de 12 camadas em cima.

Table: Um foguete para a Lua, de cima para baixo, e a altura de cada peça em blocos

| Peça | Blocos |
| --- | --- |
| Estágio de Subida do Módulo Lunar | 3 |
| Estágio de Descida do Módulo Lunar | 3 |
| Anel de Instrumentos | 1 |
| Anel de Separação | 1 |
| Tanque, 5 camadas | 5 |
| Motor de Vácuo | 4 |
| Anel de Separação | 1 |
| Tanque, 12 camadas | 12 |
| Motor de Vácuo | 4 |
| Anel de Separação | 1 |
| Tanque, 28 camadas | 28 |
| Motor de Nível do Mar | 3 |

O estágio de subida tem o delta-v contado para voltar, 2.600 m/s, e o propelente dele vai evaporando no chão da Lua. Por isso, fique de olho no DISP da página TRAN: a volta custa 900 m/s, e com menos que isso o módulo sobe até a órbita e não sai mais de lá. Como na Lua não tem janela para esperar, EXEC decola na hora. Então só aperte depois de sentar, e não demore no passeio.

## O que pode dar errado

> [!WARNING]
> Um módulo sem pernas, ou que chegou sem propelente para frear, se espatifa.

> [!PROBLEM] O pouso não começa.
> O foguete não tem pernas, ou não tem propelente para frear, e o servidor desligou a queda no pouso. Nesse caso ele fica na órbita.

> [!PROBLEM] O módulo avisa Decolagem suspensa.
> Nenhum estágio em cima do de descida tem motor e propelente para subir. Conserte o estágio de subida: motor furado não acende, e tanque furado vaza.

> [!PROBLEM] A tela diz que uma peça não encaixa.
> A parte de baixo dela não tem a mesma largura do topo da que está embaixo. O módulo lunar tem cinco blocos de largura, então faça o foguete dele todo com peças de cinco.
