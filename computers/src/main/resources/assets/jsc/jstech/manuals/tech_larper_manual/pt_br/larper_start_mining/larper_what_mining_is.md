---
section: larper_start_mining
order: 1
icon: jsc:tech_larper_manual
---
# O que é minerar, e do que você precisa

Teracoin, TRC para encurtar, é a criptomoeda do mundo: uma cadeia de blocos para o servidor inteiro. Minerar é como os TRC são feitos. Um minerador gasta o seu hashrate tentando achar o próximo bloco da cadeia, e quem o acha recebe a recompensa do bloco no endereço que o minerador foi mandado pagar.

> [!DEFINE] Hashrate
> Quantas tentativas por segundo um minerador faz no próximo bloco. Mais hashrate acha blocos mais vezes.

> [!DEFINE] Endereço de pagamento
> O endereço da sua carteira, que o minerador paga com o que ganha. Ele começa com trc1q, ou trc1z.

## Do que você precisa

1. Uma carteira. Instale a Crypto Wallet em qualquer computador da Transition em diante, deixe-a fazer uma carteira e copie o endereço da carteira na aba Receive ([](jsc:teracoin)).
2. Algo que faça hash: qualquer computador com o minerador Blockwright instalado ([](jsc:larper_miner_prompt)), um Mining Computer com placas de vídeo nos risers ([](jsc:larper_mining_computer)) ou um ASIC ([](jsc:larper_asics)).
3. Energia para ele. Minerar custa os watts de tudo o que faz hash, todo o tempo em que roda.
4. Para um pool, uma rede: o minerador e o servidor de rack que roda o pool, ligados por cabos de dados ([](jsc:larper_mining_pool)).

## Sozinho ou num pool

Minerando sozinho, a recompensa inteira de um bloco é sua, mas só quando a sua máquina acha o bloco ela mesma, e uma máquina pequena pode levar dias. Num pool, cada bloco que o pool acha é dividido pelo trabalho que cada minerador deu desde o último: menos de cada vez, mas toda vez. O status do minerador diz quanto tempo um bloco levaria sozinho, para você escolher.

Table: Quem minera quanto

| Minerador | Hashrate | Consome |
| --- | --- | --- |
| O processador de um computador | a sua capacidade | os watts do computador |
| Um rig da Transition com quatro placas | cerca de 13.600 H/s | os watts das suas peças |
| Um rig da Standard com seis GTX 1060 | cerca de 157.000 H/s | os watts das suas peças |
| Um rig da Advanced com oito RX 6600 | cerca de 467.000 H/s | os watts das suas peças |
| ASIC Forge S1 (Standard) | 1.000.000 H/s | 1.400 W |
| ASIC Forge A2 (Advanced) | 10.000.000 H/s | 3.200 W |

Um rig faz o que as suas placas fazem juntas, então o mesmo rig faz mais ou menos com outras placas: oito RX 580 fazem cerca de 233.000 H/s.

> [!SEE] jsc:teracoin, jsc:larper_miner_prompt, jsc:larper_mining_pool
