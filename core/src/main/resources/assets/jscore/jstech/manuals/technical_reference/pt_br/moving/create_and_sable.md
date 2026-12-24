---
section: moving
order: 21
icon: minecraft:piston
---
# Create e Sable

## O que é

Esta página explica como as estruturas móveis do J's Core, e os blocos dos mods feitos em cima dele, se dão com as contraptions do Create e com as naves do Sable, que é o mod que faz as naves do Create Aeronautics voarem. Os dois são opcionais.

## Para que serve

Para usar uma máquina da série enquanto ela é carregada, como um computador dentro de um trem do Create, e para que uma estrutura móvel não atravesse uma contraption ou uma nave.

## Como conseguir

Instale o Create, o Sable ou os dois. A série só funciona com eles nas versões em que foi testada.

Table: As versões que funcionam com a série

| Mod | Versões |
| --- | --- |
| Create | da 6.0.10 até antes da 6.1 |
| Sable | da 2.0.6 até antes da 2.1 |

## Como usar

1. Monte uma contraption com blocos da série e ligue como qualquer outra. Os blocos viajam funcionando, como se nem estivessem sendo carregados: a máquina continua trabalhando, uma rede a bordo usa os próprios cabos e a própria energia, e o wi-fi alcança a partir de onde a contraption está agora.
2. Pare a contraption no lugar. Cada bloco desce exatamente onde e como o Create coloca os dele. Se ela sair da dimensão sem parar, os blocos vão junto, e voltam onde ela voltar.
3. Se uma estrutura móvel encontrar uma contraption, trata ela como um obstáculo que se mexe. Ela pode até pousar numa que gira num rolamento e seguir viagem em cima.
4. Com o Sable instalado, a estrutura móvel faz o mesmo com uma nave, por mais rápido que a nave voe. E um bloco dentro da nave sente o mundo de onde a nave está agora, com o ar e o clima dali, e não de onde ela foi construída.

O Create não move nenhum bloco que faz parte de uma estrutura móvel, então um rolamento ou o montador de uma nave nunca arranca um pedaço dela. E uma estrutura móvel nunca é feita com blocos de uma nave.

Uma contraption que cai muito abaixo do último bloco da dimensão some, com tudo o que estava nela.

O J's Computers faz mais coisas com o Create, como girar um eixo por um programa ou segurar um trem na estação ([Create, no capítulo dele](jsc:create)).

## O que pode dar errado

> [!PROBLEM] Os blocos da série não viajam numa contraption, ou uma estrutura móvel ignora uma nave.
> Confira a versão do Create ou do Sable. Em qualquer outra, a série desliga a parte que conversa com aquele mod e escreve um aviso no log, com o mod, a versão dele e as versões testadas. O jogo continua, só que sem isso.

> [!PROBLEM] Uma máquina a bordo para por falta de energia.
> A linha dela ficou no chão. Leve também um gerador ou uma bateria, com um cabo que viaje junto.

> [!PROBLEM] Uma estrutura móvel não entra no lugar por onde uma nave passa.
> Com uma versão do Sable que não foi testada, a série não enxerga as naves dele nem pega os blocos delas, e recusa os blocos do lugar onde o Sable guarda as naves. Instale uma das versões da lista.

> [!SEE] jscore:physics_tool, jscore:vehicles
