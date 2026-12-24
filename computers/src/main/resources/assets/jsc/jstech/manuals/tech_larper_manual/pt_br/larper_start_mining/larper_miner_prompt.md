---
section: larper_start_mining
order: 2
icon: jsc:mining_computer_transition
---
# O minerador no prompt

Todo computador que minera, até mesmo o Computador de Mineração, usa o Minerador Blockwright para isso. Ele roda em qualquer sistema, da era Transition em diante. Instale ele como qualquer outro programa ([](jsc:programs)) e depois é só usar o prompt do computador: o Prompt de Comando ou o Megashell no Frames, um terminal no Linux, num BSD ou no UNIX, ou de longe, por ssh ([](jsc:remote_access)).

## A primeira vez a gente nunca esquece

1. Dê o seu endereço a ele: digite miner --address e, na mesma linha, o endereço que você copiou da sua carteira.
2. Ele já começa a minerar ali na sua frente, e mostra quanto está fazendo de hash, para quem minera e quem recebe.
3. Aperte Q quando quiser parar.

Como saber se funcionou? A cada bloco novo da cadeia aparece uma linha com o número, a dificuldade e a recompensa dele. Se foi a sua máquina que achou, o minerador avisa em verde e o prêmio aparece na sua carteira.

O computador guarda o endereço, então nas próximas vezes basta digitar miner, sem mais nada: ele paga o mesmo endereço, e mostra qual é logo nas primeiras linhas. Para trocar, use miner --address de novo com o outro endereço.

## Minerando enquanto você faz outra coisa

Digitado sozinho, o miner só minera enquanto está aberto na sua frente. Para ele continuar em segundo plano sempre que o computador estiver ligado, use miner start, e para encerrar, miner stop. O miner status conta como vão as coisas: o pool, o hashrate, a sua parte na rodada e o último pagamento.

Se você deixar o miner aberto no prompt e sair do mundo, ele continua em segundo plano quando o mundo for carregado de novo: o miner status mostra que ele está lá, e o miner stop acaba com ele.

## Escolhendo um pool

Se você não disser nada, ele minera para o primeiro pool da rede, ou sozinho, se a rede não tiver nenhum. Com miner --pool e o nome de um pool, ele minera para aquele; com miner --alone, só para você, mesmo que a rede esteja cheia de pools. Já um Computador de Mineração consegue começar sozinho, sem ninguém digitar nada: ligue MINERAR AO LIGAR na tela dele ([](jsc:larper_mining_computer)).

## Outra moeda

Com miner --coin eta você minera Ethera, a segunda moeda do mundo, só com as placas de vídeo e só até o dia em que ela deixa de ser minerada ([](jsc:ethera)). O Ethera tem um endereço próprio, da mesma carteira, e não tem pools. Para voltar ao Teracoin, use miner --coin trc.

```command
id: jsc:command/mc_net/miner
```

> [!SEE] jsc:larper_mining_pool, jsc:larper_when_it_fails
