---
section: world
order: 20
icon: minecraft:raw_iron
---
# Veios

## O que é

Esta página fala dos minérios da série e de como eles ficam embaixo da terra. Existem dois jeitos, e quem escolhe é o dono do mundo: espalhados, que é como o mundo vem, ou em veios.

Espalhados, eles ficam como os minérios do jogo e dos outros mods: em nós de uns nove blocos, cada tipo na sua faixa de altura (a {{table}} e a {{table:+3}}). Os metais da primeira era do J's Computers dão uns trinta e cinco blocos de cada por chunk, perto da superfície. O cobalto, a prata e o lítio dão uns vinte, mais fundo. Já na ardosiabissal, o zircônio, o tungstênio, o molibdênio e o rutênio dão uns nove, e a ilmenita e o magnésio, uns cinco. O estanho dá uns cinquenta. O ferro, o cobre e o ouro do jogo continuam como o jogo faz.

Em veios, cada minério fica em corpos enormes, cheios no meio e que vão rareando até sumir na borda. Então um lugar não tem nada, e o seguinte tem centenas de blocos. Entre um veio e outro sobra um pouco de cada minério solto, em nós de um punhado de blocos: cavando em qualquer lugar você acha um pouco de tudo, o bastante para começar, mas nunca para viver disso.

> [!NOTE]
> Quem liga os veios é o dono do mundo, nas configurações do J's Core, na lista de Mods: "Os minérios ficam em veios", em Veios (`veins.enabled` no `jstech-balance.toml`). Só muda o terreno criado dali em diante.

Em cima de um veio, alguns pedaços do minério ficam no chão, como pedras soltas. São de dois a quatro pedacinhos juntos, em uns oito pontos por veio, sempre em chão firme e nunca na água. Quebre com a mão, e cada um dá um minério: ferro bruto, no caso do ferro.

> [!DEFINE] Zona
> Um quadrado do mundo com três chunks de lado. Cada zona tem no máximo um veio, e a maioria não tem nenhum.

## Para que serve

Para você saber onde cavar: em que altura cada minério fica, espalhado ou não, e, num mundo com veios, qual veio vale o túnel. Um veio de ferro perto da superfície abastece uma fornalha por muito tempo.

## Como conseguir

Com os minérios espalhados, é só cavar na altura que as tabelas mostram. Com veios, eles ficam onde a semente do mundo manda, iguais em todo servidor com a mesma semente. Um modpack ou um mod pode mudar os veios e colocar outros.

A {{table}} mostra os veios do J's Core, que existem com qualquer mod da série.

Table: Os veios da série

| Veio | O meio fica | Onde tem | De largura e de altura |
| --- | --- | --- | --- |
| Ferro | de y -48 a 96 | no Overworld, mais ou menos uma zona em seis | 20 blocos, 6 |
| Cobre | de y -16 a 112 | no Overworld, mais ou menos uma zona em oito | 22 blocos, 7 |
| Ouro | de y -64 a 32 | no Overworld, mais ou menos uma zona em vinte | 16 blocos, 5 |
| Ouro do Nether | de y 10 a 117 | no Nether, mais ou menos uma zona em cinco | 18 blocos, 6 |
| Estanho | de y -16 a 80 | no Overworld, mais ou menos uma zona em doze | 18 blocos, 6 |

Com o J's Industrial instalado, os depósitos dele entram no lugar dos quatro veios do Overworld aí de cima. Cada depósito junta os minerais que se formam juntos na natureza, mais uma parte do minério comum do metal deles. A {{table}} mostra quais são.

Table: Os depósitos do J's Industrial

| Depósito | Os minérios dele | O meio fica | Onde tem |
| --- | --- | --- | --- |
| Ferro bandado | Hematita, magnetita | de y -48 a 64 | mais ou menos uma zona em dez |
| Ferro sedimentar | Siderita, hematita, pirita | de y 0 a 80 | mais ou menos uma zona em dezessete |
| Pórfiro de cobre | Calcopirita, pirita, magnetita | de y -32 a 48 | mais ou menos uma zona em dezessete |
| Zona oxidada | Malaquita, cuprita | de y 40 a 96, mais em terra seca | mais ou menos uma zona em dezessete |
| Escarnito | Magnetita, calcopirita, malaquita em cima | de y -16 a 48 | mais ou menos uma zona em vinte |
| Sulfeto maciço | Pirita, calcopirita | de y -48 a 32 | mais ou menos uma zona em vinte |
| Greisen de estanho | Cassiterita | de y 0 a 64 | mais ou menos uma zona em dezessete |
| Ouro epitermal | Eletro | de y 16 a 96 | mais ou menos uma zona em vinte e cinco |

O J's Computers acrescenta os veios dos metais que ele usa, todos no Overworld. Os das três primeiras linhas ficam na pedra e na ardosiabissal, a fluorita também no granito, no andesito e no tufo, e os das duas últimas linhas, só na ardosiabissal. O servidor pode desligar tudo isso com `survival.own_chain`, no `jscomputers-server.toml`, para os chunks criados depois. A {{table}} mostra quais são.

Table: Os veios do J's Computers

| Veio | O meio fica | Onde tem | De largura e de altura |
| --- | --- | --- | --- |
| Chumbo, zinco, níquel, alumínio, tântalo, cromo, manganês, mercúrio | de y 0 a 80 | mais ou menos uma zona em dezesseis | 18 blocos, 6 |
| Fluorita | de y -32 a 80 | mais ou menos uma zona em dezesseis | 18 blocos, 6 |
| Cobalto, prata, lítio | de y -16 a 40 | mais ou menos uma zona em vinte e oito | 18 blocos, 6 |
| Zircônio, tungstênio, molibdênio, rutênio | de y -64 a 0, só na ardosiabissal | mais ou menos uma zona em sessenta e quatro | 18 blocos, 6 |
| Ilmenita, magnésio | de y -64 a 0, só na ardosiabissal | mais ou menos uma zona em cento e quatorze | 18 blocos, 6 |

## Como usar

Se os minérios do mundo ficam espalhados, abra um túnel na altura do minério que você quer, ou procure nas paredes das cavernas dessa altura. Se ficam em veios, primeiro ache o veio:

1. Andando pelo terreno, procure pedaços de minério no chão. Tem um veio daquele minério embaixo deles, em algum ponto mais fundo ali por perto, e, onde vários aparecem juntos, você está perto do meio.
2. Num tablet ou celular do J's Computers, abra o app Prospecção: ele aponta para os veios a até 64 blocos e diz se o sinal de cada um é forte ou fraco ([os apps de um portátil](jsc:portable_apps)).
3. Repare onde o minério aparece na parede de uma caverna ou num penhasco. O veio é bem maior do que o pedaço que aparece, então cave em volta.
4. Siga para o lado em que tem mais minério, que é onde fica o meio. O mesmo veio atravessa as rochas: na pedra ele é minério de ferro, e na ardosiabissal, minério de ferro de ardosiabissal.
5. Quando o veio acabar, procure uns chunks adiante: o próximo está a pelo menos uma zona dali.

## O que pode dar errado

> [!PROBLEM] Você cava chunks e chunks e não acha minério nenhum.
> Cada tipo tem a sua altura, então cave nela, mais fundo para os metais das eras seguintes. O terreno criado antes de você instalar o mod não tem nenhum: vá para um lugar que ninguém visitou ainda. Com veios, a maioria das zonas não tem veio, e no meio só tem nós pequenos, então ande mais uns chunks. O dono do mundo define quanto minério fica solto entre os veios (`veins.loose` no `jstech-balance.toml`, 0 para nenhum).

> [!PROBLEM] O ferro do jogo sumiu de onde sempre ficava.
> Enquanto os minérios ficam em veios, o jogo não espalha mais o ferro, o cobre e o ouro dele. Desligando os veios, eles voltam nos chunks criados depois.

> [!PROBLEM] O veio tem minério numa rocha e não tem em outra.
> Um minério só existe nas rochas para as quais algum mod fez ele. Onde não existe, o bloco do veio continua sendo a rocha que era.

> [!PROBLEM] O app Prospecção diz que não tem nenhum veio por perto.
> Não tem nenhum a até 64 blocos, ou os minérios deste mundo ficam espalhados: o app só acha veios.
