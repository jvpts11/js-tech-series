---
section: cryptocurrency
order: 120
icon: jsc:server
---
# Staking de Ethera

É pelo staking que os blocos do Ethera são feitos depois do Merge, e é também com ele que os seus ETA rendem mais ETA, desde o primeiro dia ([](jsc:ethera)). Funciona assim: um validador guarda 32 ETA, e um programa num computador, o cliente validador, assina por ele uma vez a cada época. A cada época assinada, ele rende um pouco, de acordo com o stake. Isso já vale antes do Merge, como foi com os validadores de verdade, e depois do Merge eles também passam a fazer os blocos. Com 32 ETA, você roda um validador só seu. Com menos que isso, você entra num pool de staking.

> [!DEFINE] Validador
> 32 ETA que uma carteira colocou em stake, com um arquivo de chave que o cliente validador usa para assinar.

> [!DEFINE] Época
> 32 slots de doze segundos, uns seis minutos. A cada época, o jogo vê se cada validador ativo assinou ou não.

> [!DEFINE] Lightkeep
> O cliente validador do Ethera: um programa de prompt que assina, em segundo plano, por todos os arquivos de chave de validador que estiverem no computador.

## Um validador só seu

1. Troque a Carteira Cripto para ETA, e tenha pelo menos 32 ETA nela.
2. Na aba Staking, aperte Novo validador (32 ETA). Os 32 ETA saem da carteira, e o arquivo da chave, validator_1.key, aparece do lado do arquivo da carteira.
3. Instale o Lightkeep num computador da era Transition em diante que fique sempre ligado: o melhor é um servidor num rack. Ele roda em todos os sistemas, e você consegue ele como qualquer programa da era Transition: num DVD das construções abandonadas, com um Programador, ou num Mirror ([](jsc:programs)). Coloque o arquivo da chave na pasta Wallets desse computador, ou num pen drive ligado nele.
4. No prompt dele, digite lightkeep validator start.
5. Digite lightkeep validator status. Ele mostra cada chave: o saldo, o estado, o último dever e o uptime. Deu certo quando a chave aparece como ativo e o último dever dela diz atestou.

Um validador novo entra numa fila, e só quatro são ativados a cada época. Depois de ativo, ele rende em cada época que o Lightkeep assinou por ele, e perde a mesma quantia em cada época que ficou sem assinatura, com o computador desligado ou o Lightkeep parado. A cada quatro épocas, o que ele tiver além dos 32 ETA vai para a carteira, como recompensa de staking.

Quanto mais ETA em stake na cadeia, menor o rendimento por ano: é 470 dividido pela raiz quadrada do total de ETA em stake, em porcentagem, sempre entre 1% e 20%, e mais um pouquinho pelos blocos que o validador faz depois do Merge. A aba Staking e o Painel de Staking mostram quanto está.

> [!WARNING]
> Nunca rode a mesma chave em duas máquinas. Uma cópia do arquivo da chave é um segundo assinante, e, se os dois assinarem na mesma época, o validador sofre slashing: um ETA é queimado, ele para de render, e sai da cadeia 36 dias do mundo depois, com o que sobrar.

```command
id: jsc:command/linux/lightkeep
```

## Como sair

Selecione o validador na aba Staking e aperte Sair como validador. Ele entra na fila de saída, de onde saem quatro por época, e continua assinando até a vez dele. Um dia do mundo depois de sair, o stake volta para a carteira. Então deixe o Lightkeep rodando até lá, senão ele perde ETA enquanto espera na fila.

## Pools de staking

> [!DEFINE] Pool de Staking
> Um serviço num servidor de rack que faz stake de Ethera para várias carteiras juntas, e divide as recompensas pelo quanto cada uma colocou.

> [!DEFINE] Painel de Staking
> O programa que mostra os pools de staking da rede, com os stakers e os validadores deles.

Se você tem menos de 32 ETA, um pool de staking junta os seus com os dos outros. O Pool de Staking é um serviço num servidor de rack, da era Transition em diante ([](jsc:network_services)). Cada 32 ETA que o pool junta viram um validador, e o servidor dele assina por esse validador enquanto estiver ligado. As recompensas são divididas pelo stake de cada um, menos a taxa do pool.

Na aba Staking, aperte Entrar num pool de staking, escolha o pool, digite quantos ETA você quer colocar e aperte Fazer stake. Para pegar de volta, aperte Sair: o pool paga com o que ele tem guardado e ainda não virou validador. Se isso não der, ele manda um dos validadores para a fila de saída, e paga você quando o stake dele voltar.

O Painel de Staking, da Blockwright, mostra os pools da rede, em qualquer computador dela que tenha área de trabalho. A {{table}} mostra as abas dele.

Table: As abas do Painel de Staking

| Aba | O que mostra |
| --- | --- |
| Pool | O servidor do pool, quanto está em stake, os validadores ativos, quanto o pool juntou e ainda não colocou em stake, e as taxas que ele recebeu. |
| Stakers | Cada staker: quanto ele colocou, qual é a parte dele e quanto já rendeu. |
| Validadores | Cada validador do pool: o saldo, o estado, o uptime e a última época. |
| Configurações | Só no próprio servidor do pool: o nome, a taxa, de 0 a 100% e que começa em 10%, e o endereço para onde ela vai. Sem esse endereço, o pool não cobra taxa. |

## Se algo der errado

> [!PROBLEM] O Lightkeep diz que não há nenhum arquivo de chave de validador aqui.
> Coloque o arquivo da chave, validator_1.key, na pasta Wallets do computador, ou num pen drive ligado nele. A Carteira Cripto cria esse arquivo do lado da carteira que fez o stake.

> [!PROBLEM] Um validador não sai de Esperando.
> Ele está na fila de ativação, que anda quatro por época. A aba Staking diz quantos estão na frente dele.

> [!PROBLEM] Um validador sofreu slashing.
> A chave dele rodou em dois computadores na mesma época. Deixe só uma cópia de cada chave assinando. Para levar um validador para outro computador, pare o Lightkeep no primeiro e espere a época seguinte antes de iniciar ele no segundo.

> [!PROBLEM] A Carteira Cripto diz que staking é do Ethera.
> Aperte ETA no canto superior direito da carteira.

> [!SEE] jsc:ethera, jsc:teracoin, jsc:network_services
