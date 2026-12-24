---
section: world
order: 13
icon: jscore:atmosphere_detector
covers: [jscore:atmosphere_detector]
---
# Detector de Atmosfera

## O que é

É um medidor de ar. Ele lê o ar em volta dele, seja o de uma sala selada ou o de fora, e mostra do que esse ar é feito, a pressão e a sala em que ele está. Não gasta energia.

![Detector de Atmosfera](item:jscore:atmosphere_detector)

## Para que serve

Para saber se dá para respirar numa sala antes de tirar o capacete, e para achar por onde ela está perdendo ar. Você precisa dele onde o ar de fora não serve: na Lua, em Marte ou dentro de uma nave do J's Space. No Overworld ele só mostra ar comum.

> [!DEFINE] Sala selada
> Um espaço fechado por todos os lados com blocos que seguram o ar. Ela tem o próprio ar: cheia de oxigênio, dá para respirar nela até na Lua, mas um buraco deixa tudo escapar.

> [!DEFINE] Quilopascal
> A unidade de pressão do visor, kPa. No nível do mar o ar tem uns 101 kPa, e para respirar o oxigênio precisa ter mais de 16 kPa disso.

Bloco inteiro, vidro e porta fechada seguram o ar. Já laje, escada, cerca e porta aberta deixam ele passar. E um espaço com mais de 16.384 blocos conta como ar livre, a não ser que o servidor tenha mudado esse limite.

A {{table}} ajuda a entender o que ele mostra.

Table: O que o ar faz com você

| O ar | O que acontece |
| --- | --- |
| Oxigênio acima de 16 kPa | Dá para respirar |
| Oxigênio abaixo de 16 kPa | Você sufoca |
| Oxigênio acima de 50 kPa | Envenena você aos poucos |
| Dióxido de carbono acima de 1% | Dor de cabeça |
| Sem ar | Vácuo: você sufoca |

## Como conseguir

Ele não tem receita. Pegue na aba criativa J's Tech.

## Como usar

1. Coloque o detector dentro da sala, ou na parede dela: na parede, ele lê a sala que está ao lado.
2. Use o detector para abrir a tela. O AR mostra cada gás e quanto tem dele, a pressão, e se ela está caindo ou subindo.
3. A SALA desenha a sala vista de cima, com os vazamentos marcados, o tamanho dela e quantos vazamentos tem. Se nenhuma sala segura o ar ali, aparece AR LIVRE.
4. Aperte MOSTRAR para ver o contorno da sala no mundo, com os vazamentos acesos, enquanto você anda por ela. Aperte de novo para parar.
5. Feche todos os vazamentos e espere a pressão mostrar ESTÁVEL. Só aí tire o capacete.

## O que pode dar errado

> [!PROBLEM] A lâmpada HIPÓXIA está acesa.
> Tem pouco oxigênio para respirar. Encha a sala de oxigênio, ou fique de capacete.

> [!PROBLEM] A lâmpada VAZANDO está acesa.
> A sala está perdendo ar em algum lugar. Mostre ela no mundo e feche os vazamentos acesos: pode ser um bloco faltando, uma porta aberta ou uma laje onde devia ter um bloco inteiro.

> [!PROBLEM] A lâmpada VÁCUO está acesa.
> Não tem ar nenhum: a sala está aberta para o espaço, ou nunca foi enchida.

> [!PROBLEM] Aparece AR LIVRE numa sala que você fechou.
> Tem uma saída que você não viu, como uma laje no teto, ou a sala é maior do que o servidor permite.
