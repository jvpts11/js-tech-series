---
section: fed_gateway_parts
order: 602
---
# As cinco linhas, e as portas

Cada era tem a sua linha de longa distância. Ela corre entre exatamente duas pontas e nunca divide um bloco com outro cabo.

A {{table}} mostra as linhas de longa distância.

Table: As linhas de longa distância

| Era | Linha | Leva | Alcança |
| --- | --- | --- | --- |
| Vintage | Telephone Line | 1 item por tick | 2.000 cabos |
| Legacy | Leased Line | 8 itens por tick | 5.000 cabos |
| Transition | T3 Line | 24 itens por tick | 7.500 cabos |
| Standard | VLDC Cable | 64 itens por tick | 10.000 cabos |
| Advanced | Dark Fibre Cable | 256 itens por tick | 20.000 cabos |

As quatro portas ficam na traseira do gateway, uma no meio de cada bloco de baixo, numeradas de 1 a 4 da esquerda para a direita olhando por trás. A primeira WAN Interface Card nos seus slots opera a porta 1, a segunda a porta 2, e assim por diante, então uma porta sem placa não faz nada. Uma porta e uma placa aceitam a linha da sua própria era e de todas as mais antigas.

O que atravessa um caminho de várias linhas vai na velocidade da linha mais lenta dele.

> [!SEE] jsc:fed_gateway_computer, jsc:data_cables
