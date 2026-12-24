---
section: par_machines_parts
order: 600
---
# Nós e velocidade

Um supercomputador é um monte de servidores trabalhando como se fossem um só: Racks de Supercomputador amarrados por um cabo de malha, que encontram a rede num ponto só, a Interface HBW. Cada servidor lá dentro é um nó. A rede entrega a ele aqueles trabalhos que um computador sozinho levaria a vida toda para terminar, e ele divide cada um entre os nós. É um mutirão, só que ninguém pede churrasco no final.

> [!DEFINE] Nó
> Um dos servidores de um supercomputador: um computador completo, de duas unidades de rack de altura, com um sistema no próprio disco.

O menor supercomputador possível é um nó num rack só, numa rede com o Mainframe ligado. Você precisa da Interface HBW e de um cabo de backbone para ligar ela à rede, do Rack de Supercomputador, do Cabo de Alta Computação, que vai da interface até a traseira do rack, e de um Nó de Supercomputador com as peças e o sistema dele. O Guia de Operações monta um passo a passo ([](jsc:supercomputers)).

A velocidade de um nó vem dos processadores (os núcleos, o clock e quanto cada ciclo rende) e das placas de vídeo dele. Um nó desligado, ou que você ainda não terminou de configurar, não soma nada.

> [!DEFINE] Rpeak
> O máximo que a máquina faria na teoria, com os processadores e as placas de vídeo de todos os nós a toda velocidade.

> [!DEFINE] Rmax
> O que ela alcança de verdade, medido pelo LINPACK: cerca de 0,7 do Rpeak.

O nome da máquina é o que você deu à Interface HBW. Sem nome, ela vira SC- e um número.

> [!PROBLEM] O meu supercomputador é mais lento do que os nós prometem.
> Um nó sem sistema, ou desligado, não soma nada, e um nó num rack quente fica lento. Passe o mouse em cada um na janela do rack, que ele diz do que está sofrendo. E, quando o rack tiver vários, resfrie ele com água ([](jsc:liquid_cooling)).

> [!SEE] jsc:supercomputers, jsc:hbw_interface
