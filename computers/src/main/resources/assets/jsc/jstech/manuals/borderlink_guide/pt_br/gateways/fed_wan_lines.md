---
section: fed_gateway_parts
order: 602
---
# As cinco linhas, e as portas

Cada era tem a sua linha de longa distância, e uma Placa de Interface WAN que faz ela funcionar. A linha vai de uma ponta a outra, sempre duas, e nunca divide um bloco com outro cabo.

A {{table}} mostra as linhas de longa distância.

Table: As linhas de longa distância

| Era | Linha | A placa dela | Leva | Alcança |
| --- | --- | --- | --- | --- |
| Vintage | Linha Telefônica | Placa de Modem | 1 item por tick | 2.000 cabos |
| Legacy | Linha Dedicada | Placa T1 | 8 itens por tick | 5.000 cabos |
| Transition | Linha T3 | Placa T3 | 24 itens por tick | 7.500 cabos |
| Standard | Cabo VLDC | Placa VLDC | 64 itens por tick | 10.000 cabos |
| Advanced | Cabo de Fibra Escura | Placa de Transporte Óptico | 256 itens por tick | 20.000 cabos |

Tanto a porta quanto a placa aceitam a linha da era delas e todas as mais antigas. Na prática, quem escolhe a linha é o mais velho dos dois gateways: se numa ponta tem um da era Legacy, use uma Linha Dedicada ou uma Linha Telefônica. Um gateway da era Exa usa as placas e as linhas das eras anteriores, porque nenhuma placa faz funcionar o Cabo de Fibra de Núcleo Oco, que é o da própria Exa.

As quatro portas ficam atrás do gateway, uma no meio de cada bloco de baixo, numeradas de 1 a 4, da esquerda para a direita, olhando por trás. A primeira Placa de Interface WAN nos slots dele cuida da porta 1, a segunda da porta 2, e assim por diante, então uma porta sem placa não faz nada. A luz do lado de cada número fica verde com a linha no ar, vermelha quando ela cai, e apagada quando não tem placa.

Quando o caminho passa por várias linhas, tudo anda na velocidade da mais lenta delas.

> [!SEE] jsc:fed_gateway_computer, jsc:data_cables
