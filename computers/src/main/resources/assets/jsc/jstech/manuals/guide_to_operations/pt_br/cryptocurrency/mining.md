---
section: cryptocurrency
order: 115
icon: jsc:mining_computer_standard
shows: [jsc:mining_computer_standard]
covers: [jsc:mining_computer_transition, jsc:mining_computer_standard, jsc:mining_computer_advanced, jsc:mining_computer_exa, jsc:motherboard_mng_exa, jsc:mining_riser_exa, jsc:motherboard_mng_transition, jsc:motherboard_mng_standard, jsc:motherboard_mng_advanced, jsc:mining_riser_transition, jsc:mining_riser_standard, jsc:mining_riser_advanced, jsc:asic_forge_s1, jsc:asic_forge_a2]
---
# Mineração: o minerador, o Computador de Mineração e os ASICs

Minerar é como os TRC são feitos. Um minerador gasta o seu hashrate procurando o próximo bloco, e a recompensa do bloco vai para o endereço de pagamento do minerador: o endereço da sua carteira, da aba Receber. Minerar consome os watts das peças que mineram, e esse é o seu custo de verdade.

> [!DEFINE] Hashrate
> Quantos hashes por segundo um minerador tenta. Um processador minera na sua capacidade, uma placa de vídeo a dez vezes a sua potência.

> [!DEFINE] Minerador Blockwright
> O programa que minera num computador, no prompt ou em segundo plano.

## O minerador no prompt

Instale o Minerador Blockwright e dê a ele o seu endereço: miner --address e o endereço. Digite miner para vê-lo minerar, e Q para parar. miner start minera em segundo plano, sempre que o computador está ligado, e miner stop encerra; miner status diz como vai. miner --pool e o nome de um pool minera para esse pool, e miner --alone só para você.

O computador guarda o endereço: rode miner de novo e ele paga o mesmo, e diz isso por extenso; miner --address dá outro. Um minerador deixado minerando no prompt continua em segundo plano quando o mundo é carregado de novo, e miner stop o encerra.

miner --coin eta minera Ethera no lugar, só nas placas de vídeo, até o Merge do Ethera, e miner --coin trc volta para o Teracoin; cada moeda guarda o próprio endereço ([](jsc:ethera)).

```command
id: jsc:command/mc_net/miner
```

## O Computador de Mineração

O Computador de Mineração é um rig de mineração: uma estrutura aberta que segura uma placa de mineração, um processador, memória, uma fonte, um disco e placas de vídeo em risers, tudo à vista. O da Transition ocupa um bloco e leva 4 placas; o da Standard, o da Advanced e o da Exa têm dois blocos de largura e levam 6, 8 e 8. É um computador de verdade, sem precisar de monitor: você o alcança por ssh ([](jsc:remote_access)) ou o acompanha no Painel de Mineração.

```scene
{"blocks": [{"state": "jsc:mining_computer_transition[facing=south]", "x": 0, "y": 0, "z": 0}, {"state": "jsc:mining_computer_standard[facing=south]", "x": 3, "y": 0, "z": 0}, {"state": "jsc:mining_computer_advanced[facing=south]", "x": 6, "y": 0, "z": 0}, {"state": "jsc:mining_computer_exa[facing=south]", "x": 9, "y": 0, "z": 0}], "caption": "Os Computadores de Mineração da Transition, da Standard, da Advanced e da Exa. Arraste-os para girá-los.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

O rig vira a frente para você quando você o coloca. O segundo bloco de um rig do Standard em diante fica à sua esquerda quando você olha para a frente dele, então deixe esse bloco livre: com qualquer coisa no caminho, nada é colocado, e partículas mostram o que atrapalha. Todo bloco do rig aceita energia, o cabo de acesso da era dele ou de uma mais antiga, e um Cabo Periférico, em qualquer face ([](jsc:power_supplies)).

1. Coloque o Computador de Mineração e abra-o.
2. Ponha a placa de mineração da sua era, um processador, memória, uma fonte, um disco e um riser para cada placa que ele vai levar.
3. Desligue-o. Com uma placa de vídeo na mão, mire num riser livre e use-o para encaixar a placa. Agache com a mão vazia para tirar uma placa.
4. Instale um sistema e o minerador, defina o endereço de pagamento e ligue Minerar ao ligar para ele minerar sempre que estiver ligado.

Um riser leva as placas da sua era ou mais antigas. Num riser uma placa minera com toda a sua potência: a mineração ignora o corte do slot.

## Os ASICs

Um ASIC é um bloco feito só para minerar, pela Blockwright. Ele não tem sistema: a sua janela define o endereço de pagamento e o pool. Dê energia a ele e ponha-o na rede com um cabo de dados; ele minera enquanto tiver os seus watts.

```scene
{"blocks": [{"state": "jsc:asic_forge_s1[facing=south]", "x": 0, "y": 0, "z": 0}, {"state": "jsc:asic_forge_a2[facing=south]", "x": 2, "y": 0, "z": 0}], "caption": "O Blockwright Forge S1 e o Forge A2. Arraste-os para girá-los.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.3}}
```

1. Coloque o ASIC, e leve energia e o cabo de acesso da era dele, ou de uma era mais antiga, a qualquer face dele.
2. Clique nele para abrir a janela dele.
3. Digite o endereço da sua carteira no campo sob PAGA PARA, e aperte DEFINIR.
4. Aperte o botão sob POOL para passar o ASIC ao próximo pool da rede dele, ou aperte Sozinho para minerar sozinho ([](jsc:mining_pools)).

O topo da janela diz o que o ASIC faz: MINERANDO, ou por que não minera. SEM ENERGIA quer dizer que nenhuma energia chega a ele, SEM ENDEREÇO que ele não tem endereço de pagamento, SEM POOL que o pool dele não está na rede dele, e AGUARDANDO que o dono do pool ainda não o aceitou.

Table: O que minera quanto

| Minerador | Hashrate | Consome |
| --- | --- | --- |
| Um rig Transition de quatro placas | cerca de 13.600 H/s | os watts das suas peças |
| Um rig Standard de seis GTX 1060 | cerca de 157.000 H/s | os watts das suas peças |
| Um rig Advanced de oito RX 6600 | cerca de 467.000 H/s | os watts das suas peças |
| Forge S1 (Standard) | 1.000.000 H/s | 1.400 W |
| Forge A2 (Advanced) | 10.000.000 H/s | 3.200 W |

Um rig faz o que as suas placas fazem juntas, então o mesmo rig faz mais ou menos com outras placas: oito RX 580 fazem cerca de 233.000 H/s.

## Como fazer

A bancada de cada era monta a sua própria versão ([](jsc:electronics_workbench)). Aqui está a receita de cada era, da mais antiga à mais nova.

```recipes
type: jsc:transition_electronics
making: jsc:mining_computer_transition
```

```recipes
type: jsc:standard_electronics
making: jsc:mining_computer_standard
```

```recipes
type: jsc:advanced_electronics
making: jsc:mining_computer_advanced
```

```recipes
type: jsc:exa_electronics
making: jsc:mining_computer_exa
```

## Se algo der errado

> [!PROBLEM] Uma placa não encaixa num riser.
> Desligue o rig, mire num riser livre e confira se a placa é da era do riser ou mais antiga.

> [!PROBLEM] O minerador diz que não tem endereço para pagar.
> Dê um a ele: miner --address e o endereço da sua carteira, ou o endereço na janela do ASIC.

> [!PROBLEM] O minerador diz que nada na máquina faz hashes.
> Ponha um processador, ou encaixe placas de vídeo nos risers do rig.

> [!PROBLEM] A barra de ação diz "Desligue o rig primeiro".
> As placas só entram e saem com o rig desligado. Desligue-o, e então encaixe ou tire a placa.

> [!PROBLEM] A barra de ação diz "Ponha um riser aqui primeiro, na tela do rig".
> Esse lugar não tem riser. Abra a tela de montagem do rig e ponha um riser nesse lugar.

> [!PROBLEM] Um rig Standard ou Advanced não é colocado.
> Ele tem dois blocos de largura, e o bloco à esquerda dele, quando você olha para a frente dele, não está livre. Libere-o e coloque o rig de novo.

> [!PROBLEM] A janela de um ASIC diz SEM ENERGIA.
> Nenhuma energia chega a ele. Leve um cabo que traga energia a qualquer face dele.

> [!PROBLEM] A janela de um ASIC diz SEM POOL.
> O pool que ele escolheu não está na rede dele. Aperte o botão sob POOL para outro pool da rede, ou Sozinho para minerar sozinho.

> [!SEE] jsc:teracoin, jsc:mining_pools
