---
section: world
order: 20
icon: minecraft:raw_iron
---
# Veios

## O que é

Os minérios ficam de um de dois jeitos, como o servidor escolher. Num mundo novo, ficam espalhados pela rocha, como os minérios do próprio jogo e os dos outros mods: nós de uns nove blocos de um minério, cada tipo entre as suas próprias alturas (a {{table}} e a {{table:+2}}). Os metais da primeira era do J's Computers ficam em uns trinta e cinco blocos de cada por chunk, perto da superfície; o cobalto, a prata e o lítio em uns vinte, mais fundo; os quatro da ardósia profunda em uns nove; o estanho em uns cinquenta. O ferro, o cobre e o ouro do próprio jogo ficam como o jogo os põe.

Um servidor pode escolher veios no lugar disso (`veins.enabled` em `jstech-balance.toml`). Um veio é um corpo de minério denso no meio e que vai rareando até sumir na borda, então um lugar não tem nada e o seguinte tem centenas de blocos de minério. Entre os veios um pouco de cada minério fica solto, em pequenos nós de um punhado de blocos: cavar em qualquer lugar encontra um pouco de cada tipo nas suas alturas, o bastante para começar, nunca o bastante para viver disso.

Sobre um veio, alguns pedaços do minério dele ficam no chão, como pedras soltas: de dois a quatro pedacinhos do próprio minério do veio juntos, umas oito dessas manchas sobre cada veio, em chão firme e nunca na água. Quebrados com a mão, dão um do minério, ferro bruto no caso do ferro.

> [!DEFINE] Zona
> Um quadrado do mundo de três chunks de lado. Uma zona tem no máximo um veio, e a maioria não tem nenhum.

## Para que serve

Saber onde cavar. Um veio de ferro perto da superfície alimenta uma fornalha por muito tempo; um veio de ouro lá embaixo vale um túnel comprido.

## Como conseguir

Todo mundo tem veios, e eles ficam onde a semente do mundo diz, iguais em todo servidor com essa semente. Estes são os veios da série; um modpack ou um mod pode mudá-los e acrescentar outros.

A {{table}} mostra os veios da série.

Table: Os veios da série

| Veio | O meio fica | Onde se encontra | De largura, de altura |
| --- | --- | --- | --- |
| Ferro | de y -48 a 96 | no Overworld, cerca de uma zona em seis | 20 blocos, 6 |
| Cobre | de y -16 a 112 | no Overworld, cerca de uma zona em oito | 22 blocos, 7 |
| Ouro | de y -64 a 32 | no Overworld, cerca de uma zona em vinte | 16 blocos, 5 |
| Ouro do Nether | de y 10 a 117 | no Nether, cerca de uma zona em cinco | 18 blocos, 6 |
| Estanho | de y -16 a 80 | no Overworld, cerca de uma zona em doze, em todo mundo | 18 blocos, 6 |

O J's Computers acrescenta os veios dos metais da sua cadeia, todos no Overworld, cada um na pedra e na ardósia profunda, exceto a fluorita, que fica na pedra, na ardósia profunda, no granito, no andesito e no tufo, e a última linha, que fica só na ardósia profunda. Um servidor pode desligá-los com `survival.own_chain` em `jscomputers-server.toml`, nos chunks feitos depois.

Table: Os veios da cadeia do J's Computers

| Veio | O meio fica | Onde se encontra | De largura, de altura |
| --- | --- | --- | --- |
| Chumbo, zinco, níquel, alumínio, tântalo, cromo, manganês, mercúrio | de y 0 a 80 | cerca de uma zona em dezesseis | 18 blocos, 6 |
| Fluorita | de y -32 a 80 | cerca de uma zona em dezesseis | 18 blocos, 6 |
| Cobalto, prata, lítio | de y -16 a 40 | cerca de uma zona em vinte e oito | 18 blocos, 6 |
| Zircônio, tungstênio, molibdênio, rutênio | de y -64 a 0, só na ardósia profunda | cerca de uma zona em sessenta e quatro | 18 blocos, 6 |

## Como usar

1. Andando pelo terreno, procure pedaços de minério no chão: um veio desse minério está embaixo deles, em algum ponto mais fundo da coluna e ao redor, e onde há vários o meio dele está perto.
2. Olhe onde o minério aparece na parede de uma caverna ou num penhasco: um veio é bem maior do que o que aparece, então cave em volta.
3. Siga-o para o lado em que o minério fica mais grosso: para lá está o meio.
4. Siga-o de uma rocha a outra: o mesmo veio põe minério de ferro na pedra e minério de ferro de ardósia profunda na ardósia profunda.
5. Com o instrumento de prospecção de um mod, saiba para que lado ficam os veios mais próximos e com que força cada um aparece; de pé dentro de um, o que ele tem e mais ou menos quanto.
6. Quando um veio se esgota, procure alguns chunks adiante: o próximo está a pelo menos uma zona de distância.

## O que pode dar errado

> [!PROBLEM] Nenhum minério em lugar nenhum, por chunks a fio.
> Cada tipo fica entre as suas próprias alturas: cave nelas, mais fundo para os metais das eras seguintes. Um terreno feito antes de o mundo pôr os minérios da série espalhados pode não ter nenhum: siga para um terreno ainda não visitado. Com veios, a maioria das zonas não tem veio, e entre elas só ficam pequenos nós: siga alguns chunks. Um servidor escolhe quanto minério fica solto entre os veios em `jstech-balance.toml` (`veins.loose`, 0 para nenhum).

> [!PROBLEM] O ferro do jogo sumiu de onde costumava ficar.
> Enquanto os minérios ficam em veios, o ferro, o cobre e o ouro espalhados do jogo não são postos. Um servidor desliga os veios em `jstech-balance.toml` (`veins.enabled`); só os chunks feitos depois mudam.

> [!PROBLEM] Um veio tem o seu minério numa rocha e não em outra.
> Um minério só fica numa rocha em que algum mod o tem: um bloco de um veio cujo material não tem minério nessa rocha fica como estava.
