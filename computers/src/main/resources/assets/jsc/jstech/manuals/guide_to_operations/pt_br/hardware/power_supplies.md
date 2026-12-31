---
section: hardware
order: 24
icon: jsc:psu_200
covers_family: jsc:power_supplies
---
# Fontes de alimentação

Quase toda peça gasta energia, e quem dá essa energia é a fonte. O processador, a memória, a placa de vídeo, os discos e as placas de expansão consomem watts, cada um os seus, e a fonte precisa dar conta de todos somados.

A fonte não cria energia: ela puxa de um cabo. Este mod não tem gerador nenhum, então a energia vem de qualquer mod que faça J's Energy ou FE. O cabo pode chegar por qualquer face do computador.

São dezessete fontes, de 200 W a 33.000 W, cada uma com a sua eficiência. Ao contrário do processador e do disco, a fonte não liga para eras: qualquer uma entra em qualquer computador. Você monta uma na Bancada de Eletrônica da era dela ([](jsc:electronics_workbench)).

> [!DEFINE] Eficiência
> Quanto da energia puxada da linha chega de verdade às peças. Numa fonte de 80%, 300 W de peças puxam 375 W da linha. Esse número não entra na verificação da montagem.

A {{table}} mostra todas elas.

Table: As fontes de alimentação

| Fonte de alimentação | Era | Potência | Eficiência |
| --- | --- | --- | --- |
| MF PowerBasic 200 | Vintage | 200 W | 80% |
| MF PowerBasic 300 | Vintage | 300 W | 80% |
| MF PowerBasic 350 | Legacy | 350 W | 80% |
| MF PowerBasic 500B | Legacy | 500 W | 80% |
| MF PowerBasic 450B | Transition | 450 W | 85% |
| MF PowerGold 650G | Standard | 650 W | 90% |
| MF PowerGold 850G | Standard | 850 W | 90% |
| MF PowerGold 1000G | Advanced | 1.000 W | 90% |
| MF PowerPlat 1200P | Advanced | 1.200 W | 92% |
| MF PowerPlat 1600P | Advanced | 1.600 W | 92% |
| MF ServerPSU 2000P | Advanced | 2.000 W | 94% |
| MF ServerPSU 3000P (Redundante) | Advanced | 3.000 W | 94% |
| MF PowerTitan 1600T | Exa | 1.600 W | 94% |
| MF PowerTitan 2200T | Exa | 2.200 W | 94% |
| MF ServerPSU 5500T (Redundante) | Exa | 5.500 W | 96% |
| MF ServerPSU 12000T (Redundante) | Exa | 12.000 W | 96% |
| MF ServerPSU 33000T (Redundante) | Exa | 33.000 W | 97% |

## Escolhendo uma

A montagem soma o consumo dos processadores, da memória, dos discos e das placas de expansão. Se der mais do que a fonte aguenta, a montagem é recusada e o computador não liga ([Quando a montagem é recusada](jsc:build_refusals)).

Essa conta você não precisa fazer. A tela de montagem de todo computador tem o indicador CONSUMO, que mostra os watts das peças ao lado dos da fonte, com um medidor que fica âmbar depois de quatro quintos do limite e vermelho quando passa dele. Assim você vê o total enquanto escolhe as peças. A dica ainda diz quantos watts a fonte puxa da linha, e quanto isso dá em FE por tick.

Vale a pena deixar uma folga: uma fonte trabalhando com metade do limite ou menos dura oito vezes mais, como o fim desta página explica.

## A energia que um computador puxa

Um computador ligado puxa da linha os watts das peças divididos pela eficiência da fonte. Ele aceita J's Energy, na classe de baixa tensão, ou FE, de qualquer cabo que traga energia. Parado, ele gasta mais ou menos um terço do total, e só chega ao total quando está trabalhando no máximo. Por isso, na hora de escolher o gerador, olhe o CONSUMO, e não o que um computador quieto está gastando. Um nobreak encostado nele também alimenta ([](jsc:upses)).

Sem energia, o computador não liga. Se ela acabar com ele funcionando, ele apaga na hora, e o log de eventos da rede registra. Um servidor de Minecraft pode desligar esse gasto, e aí os computadores funcionam de graça: é o draw_energy, em [power], no arquivo jscomputers-server.toml.

## Quando a energia cai

Um computador que perde a energia, em vez de ser desligado, para de repente. Quando a linha ainda traz alguma energia, só que menos do que ele precisa, a energia fica instável, e o sistema cai numa tela vermelha antes de apagar; uma fonte que falha tem a tela dela. O que as Operations do Mainframe estavam carregando se perde, e o log diz o que foi. Na próxima vez que ligar, o sistema verifica os discos que estavam em uso: leva dois segundos se eles tiverem journal, até um minuto se não tiverem, e no MC-DOS nem acontece. Já quem desliga o computador pelo botão não perde nada.

Um nobreak segura os computadores durante a queda, ou desliga eles direito quando a bateria está acabando ([](jsc:upses)).

## A fonte se desgasta

Uma fonte ligada se desgasta aos poucos, até um dia falhar. Quanto mais perto do limite dela as peças chegam, mais rápido isso acontece: até a metade do limite, ela dura oito vezes mais do que em carga total, e até quatro quintos, três vezes mais. A {{table}} mostra quanto cada modelo aguenta em carga total, com um quinto de variação para mais ou para menos.

Table: Quanto uma fonte dura em carga total

| Modelo | Em carga total | Com metade do limite ou menos |
| --- | --- | --- |
| MF PowerBasic | 60 dias de jogo | 480 dias de jogo |
| MF PowerGold | 100 dias de jogo | 800 dias de jogo |
| MF PowerPlat e PowerTitan | 150 dias de jogo | 1.200 dias de jogo |
| MF ServerPSU, Advanced | 250 dias de jogo | 2.000 dias de jogo |
| MF ServerPSU, Exa | 300 dias de jogo | 2.400 dias de jogo |

O calor corta esse tempo pela metade: num computador que ficou lento de tão quente, ou num rack quente demais, a fonte se gasta duas vezes mais rápido ([](jsc:cooling)).

O desgaste aparece numa barrinha embaixo da fonte, como a durabilidade de uma ferramenta, e vai junto com ela se você tirar do computador. Com 80%, a fonte fica degradada, e você é avisado toda vez que ligar o computador. Com 100%, ela falha, e o computador apaga até você colocar outra. Não jogue a queimada fora: o Britador tira dela pó de ferro e pepitas de cobre, às vezes com alumínio e estanho, e rende mais quando a fonte tinha duas unidades. A 3000P e as ServerPSU da Exa têm duas unidades: se uma falhar, a outra segura tudo. Um servidor de Minecraft pode desligar o desgaste: é o psu_failures, em [hardware], no mesmo arquivo.

## Se algo der errado

> [!PROBLEM] O computador não liga, ou a montagem diz "PSU insuficiente".
> As peças pedem mais do que a fonte dá. Use uma fonte de mais watts.

> [!PROBLEM] O computador não liga, e o indicador CONSUMO diz SEM ENERGIA.
> Não chega energia a ele. Passe um cabo de um gerador ou de uma bateria até ele.

> [!PROBLEM] O computador apagou, e o botão de energia diz "Falha da fonte".
> A fonte se gastou. Coloque uma nova, de preferência com mais folga.

> [!PROBLEM] O computador cai numa tela vermelha que fala de energia instável.
> A linha traz menos do que ele gasta. Coloque mais um gerador ou uma bateria, ou tire máquinas dessa linha.

> [!PROBLEM] O computador liga e fica um tempão verificando o disco.
> Da última vez, ele apagou de repente. Deixe terminar, que a verificação não apaga nada.

> [!SEE] jsc:upses, jsc:build_refusals, jsc:disks, jsc:processors
