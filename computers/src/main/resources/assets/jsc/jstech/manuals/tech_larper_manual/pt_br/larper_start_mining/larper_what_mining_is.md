---
section: larper_start_mining
order: 1
icon: jsc:tech_larper_manual
---
# O que é minerar, e do que você precisa

Teracoin, ou TRC para os íntimos, é a criptomoeda do mundo: uma única cadeia de blocos para o servidor inteiro. É minerando que os TRC aparecem. O minerador gasta o hashrate dele tentando achar o próximo bloco dessa cadeia, e quem acha primeiro leva a recompensa do bloco, paga no endereço que você tiver dado ao minerador.

E o que você faz com TRC? Imprime itens numa impressora 3D ([](jsc:printers_3d)), compra nas lojas e nos sites de outros jogadores ([](jsc:opensouk)) ou manda para um amigo.

> [!DEFINE] Hashrate
> Quantas tentativas por segundo um minerador faz para achar o próximo bloco, medidas em hashes por segundo (H/s). Quanto mais hashrate, mais blocos você acha.

> [!DEFINE] Endereço de pagamento
> O endereço da sua carteira, para onde o minerador manda o que ganha. Ele começa com trc1q ou com trc1z.

## Do que você precisa

1. Uma carteira. Instale a Carteira Cripto em qualquer computador da era Transition em diante que tenha um sistema com desktop, crie uma carteira nela e copie o endereço na aba Receber ([](jsc:teracoin)).
2. Alguma coisa que faça hashes: um computador da era Transition em diante com o Minerador Blockwright instalado ([](jsc:larper_miner_prompt)), um Computador de Mineração cheio de placas de vídeo nos risers ([](jsc:larper_mining_computer)) ou um ASIC ([](jsc:larper_asics)).
3. Energia. Tudo que faz hash gasta watts o tempo todo em que está minerando, e essa é a conta que você paga ([](jsc:power_supplies)).
4. Para entrar num pool, uma rede: o minerador e o servidor de rack que roda o pool precisam estar ligados por cabos de dados ([](jsc:larper_mining_pool)). Já para minerar sozinho, você não precisa de rede.

A Carteira Cripto, o Minerador Blockwright, o Pool de Mineração e o Painel de Mineração são programas da era Transition, todos feitos pela Blockwright. Você acha os discos deles em construções abandonadas dessa era ([](jsc:abandoned_buildings)), compra de um Programador que chegou ao nível 3 ([](jsc:computer_villagers)) ou instala pelo nome, depois que o Mirror da sua rede tiver esses pacotes ([](jsc:mirror)).

## Sozinho ou em grupo

Minerando sozinho, a recompensa do bloco é toda sua, só que você precisa achar o bloco, e uma máquina fraquinha pode levar dias para isso. Já num pool, cada bloco que o grupo acha é dividido conforme o trabalho que cada minerador fez desde o último: vem menos por vez, mas vem sempre. Quando você minera sozinho, o comando miner status diz quanto tempo um bloco deve demorar para você, então dá para fazer a conta antes de decidir.

A {{table}} compara as máquinas com que você pode minerar.

Table: Quem minera quanto

| Minerador | Hashrate | Consumo |
| --- | --- | --- |
| O processador de um computador | a capacidade dele | os watts do computador |
| Um rig da era Transition com quatro placas | cerca de 13.600 H/s | os watts das peças dele |
| Um rig da era Standard com seis GTX 1060 | cerca de 157.000 H/s | os watts das peças dele |
| Um rig da era Advanced com oito RX 6600 | cerca de 467.000 H/s | os watts das peças dele |
| ASIC Forge S1 (Standard) | 1.000.000 H/s | 1.400 W |
| ASIC Forge A2 (Advanced) | 10.000.000 H/s | 3.200 W |

Um rig rende o que as placas dele rendem somadas, então o mesmo rig minera mais ou menos dependendo do que você coloca nele: com oito RX 580, por exemplo, ele faz cerca de 233.000 H/s. Uma placa de vídeo faz por segundo dez vezes a potência dela, que é o número que aparece na página das placas ([](jsc:graphics_cards)).

Sai um bloco a cada dois minutos, mais ou menos, não importa quanta gente esteja minerando: quanto mais hashrate entra na cadeia, mais difícil ela fica. Por isso, a mesma máquina ganha menos num servidor em que todo mundo teve a mesma ideia que você ([](jsc:teracoin)).

> [!SEE] jsc:teracoin, jsc:larper_miner_prompt, jsc:larper_mining_pool
