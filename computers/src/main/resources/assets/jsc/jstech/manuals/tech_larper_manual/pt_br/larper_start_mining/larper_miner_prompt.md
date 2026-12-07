---
section: larper_start_mining
order: 2
icon: jsc:mining_computer_transition
---
# O minerador no prompt

Todo computador que minera, o Mining Computer incluído, faz isso com o minerador Blockwright. Instale-o como instala qualquer programa ([](jsc:programs)) e use-o pelo prompt do computador: o Command Prompt ou o Megashell no Frames, um terminal no Linux, num BSD ou no UNIX, ou por ssh ([](jsc:remote_access)).

## Minerando pela primeira vez

1. Dê o seu endereço a ele: digite miner --address e o endereço que você copiou da sua carteira.
2. Ele começa a minerar na sua frente na hora, e diz quanto faz de hash, para quem minera e quem paga.
3. Digite Q para pará-lo.

O computador guarda o endereço. Rode miner de novo, sem endereço, e ele paga o mesmo, e diz isso por extenso nas primeiras linhas. Dê a miner --address outro endereço sempre que quiser que ele pague outro.

## Minerando enquanto você faz outra coisa

Digitado sozinho, miner minera só enquanto está na sua frente. miner start o mantém minerando em segundo plano, sempre que o computador está ligado, e miner stop o encerra. miner status diz como vai: o pool, o hashrate, a parte dele na rodada e o último pagamento.

Um minerador deixado minerando no prompt continua em segundo plano quando o mundo é carregado de novo: miner status o mostra, e miner stop o encerra.

## Escolhendo um pool

Sem pool nomeado, o minerador minera para o primeiro pool da rede dele, ou sozinho quando a rede não tem nenhum. miner --pool e o nome de um pool minera para esse pool; miner --alone minera só para você, mesmo com pools por perto. Um Mining Computer também pode começar a minerar sozinho: ligue Mine at start na tela dele ([](jsc:larper_mining_computer)).

```command
id: jsc:command/mc_net/miner
```

> [!SEE] jsc:larper_mining_pool, jsc:larper_when_it_fails
