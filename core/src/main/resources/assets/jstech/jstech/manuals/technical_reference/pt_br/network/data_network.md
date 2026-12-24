---
section: network
order: 2
icon: minecraft:redstone
---
# A rede

## O que é

A rede é um conjunto de computadores ligados por cabos de dados em volta de um computador grande, o Mainframe. Cada rede tem um Mainframe só no comando, e toda máquina ligada ali faz parte dela.

## Para que serve

A rede guarda os seus itens como dados nos discos dela, devolve quando você pede, leva coisas de uma máquina para outra e ainda crafta para você. As máquinas do J's Industrial também entram nela, por meio de um [Computador Controlador Industrial](jsindustrial:industrial_controller_computer).

> [!DEFINE] Operação
> Um pedido que a rede atende: guarde isto, me dê aquilo, crafte isso. Cada um espera numa fila do Mainframe até ficar pronto.

## Como conseguir

A rede vem com o J's Computers. A {{table}} mostra do que a menor rede que já serve para alguma coisa precisa.

Table: As partes de uma rede

| Parte | O que ela faz |
| --- | --- |
| Um Mainframe, com um sistema instalado | Comanda a rede |
| Um Rack de Servidores, com um servidor e discos | Guarda os seus itens |
| Um Computador Pessoal, com sistema e monitor | É onde você coloca os itens e pede de volta |
| Um roteador | Liga o seu computador ao cabo do Mainframe |
| Cabos de dados | Ligam tudo isso |

Tirando o roteador e os cabos, tudo aí precisa de energia.

## Como usar

1. Monte o Mainframe, coloque as peças, leve energia até ele e instale um sistema.
2. Leve o cabo de backbone dele até a traseira de um Rack de Servidores com servidores e discos, que é onde os itens ficam, e até um roteador.
3. Leve o cabo de acesso do roteador até a traseira do seu Computador Pessoal.
4. No computador, abra o programa Rede e coloque um item. Depois peça de volta: se ele vier, a rede está funcionando.

O Guia de Operações monta tudo isso com você, passo a passo ([a sua primeira rede](jsc:first_network)).

## O que pode dar errado

> [!PROBLEM] Tem dois Mainframes, e nada funciona.
> Quem comanda uma rede é um Mainframe só. Separe os cabos, para cada um ter a sua rede, ou dê para o segundo o papel de Subframe, que ajuda o primeiro ([a página dele](jsc:subframes)).

> [!PROBLEM] O Mainframe está ligado, mas nada fica guardado.
> Ele está sem sistema instalado, e aí segura todos os pedidos, ou nenhum servidor da rede tem disco.

> [!PROBLEM] O seu computador não está na rede.
> Um Computador Pessoal entra por um roteador, com o cabo de acesso na traseira dele. O cabo de backbone não encaixa nele.
