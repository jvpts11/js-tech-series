---
section: cryptocurrency
order: 120
icon: jsc:server
---
# Staking de Ethera

O staking é como os blocos do Ethera são feitos depois do Merge, e como o ETA rende mais ETA desde o começo ([](jsc:ethera)). Um validador guarda 32 ETA; um programa num computador, o cliente validador, assina por ele uma vez a cada época, e em cada época em que assinou ele rende um pouco pelo stake. Os validadores rendem desde o primeiro dia, como os de verdade antes do Merge deles; a partir do Merge, também fazem os blocos.

> [!DEFINE] Validador
> 32 ETA em stake a partir de uma carteira, com um arquivo de chave com que um cliente validador assina.

> [!DEFINE] Época
> 32 slots de doze segundos, uns seis minutos. A cada época cada validador ativo é julgado: assinou, ou não assinou.

> [!DEFINE] Lightkeep
> O cliente validador do Ethera: um programa de prompt que assina, em segundo plano, por cada arquivo de chave de validador que o computador dele tem.

## Um validador seu

1. Troque a Carteira Cripto para ETA, e tenha pelo menos 32 ETA na carteira.
2. Na aba Staking, aperte Novo validador (32 ETA). Os 32 ETA saem da carteira, e o arquivo da chave, validator_1.key, é escrito ao lado do arquivo da carteira.
3. Instale o Lightkeep num computador que fica ligado, de preferência um servidor num rack, e coloque o arquivo da chave na pasta Wallets dele ou num pen drive conectado a ele.
4. No prompt dele, digite lightkeep validator start.
5. lightkeep validator status mostra cada chave: o saldo, como está, o último dever e o uptime.

Um validador novo espera na fila de ativação: quatro entram a cada época. Ativo, ele rende em cada época em que o Lightkeep assinou por ele, e perde o mesmo em cada época em que não assinou, enquanto o computador dele estava desligado ou o Lightkeep parado. A cada quatro épocas, o que ele tem acima de 32 ETA vai para a carteira, como recompensa de staking.

A taxa anual cai conforme há mais stake na cadeia: 470 sobre a raiz quadrada do ETA em stake, em porcentagem, entre 1% e 20%, e um pouco mais pelos blocos que um validador faz depois do Merge. A aba Staking e o Painel de Staking mostram essa taxa.

> [!WARNING]
> Nunca rode uma chave em duas máquinas. Uma cópia do arquivo da chave é um segundo assinante: a mesma chave assinando de dois computadores numa época sofre slashing. Um ETA é queimado, o validador para de render, e ele sai da cadeia 36 dias depois com o que sobrou.

```command
id: jsc:command/linux/lightkeep
```

## Sair

Selecione o validador na aba Staking e aperte Sair como validador. Ele entra na fila de saída, quatro por época, e continua assinando até sair; um dia depois, o stake dele volta para a carteira.

## Pools de staking

> [!DEFINE] Pool de Staking
> Um serviço num servidor de rack que faz stake de Ethera para muitas carteiras juntas, e divide as recompensas pelo que cada uma pôs.

> [!DEFINE] Painel de Staking
> O programa que mostra os pools de staking da rede, os stakers e os validadores deles.

Com menos de 32 ETA, um pool de staking faz stake do seu junto com o dos outros. Um Pool de Staking é um serviço num servidor de rack: instale-o a partir da Transition ([](jsc:network_services)). Cada 32 ETA no pool viram um validador que o servidor do pool assina enquanto está ligado, e as recompensas são divididas pelo stake, menos a taxa do pool.

Na aba Staking, aperte Entrar num pool de staking, escolha o pool, digite quanto ETA quer colocar em stake e aperte Fazer stake. Sair devolve o seu a partir do que o pool tem e ainda não colocou em stake; quando isso não basta, o pool manda um dos validadores dela para a fila de saída, e paga você quando o stake dele volta.

O Painel de Staking mostra os pools da rede. A {{table}} mostra as abas dele.

Table: As abas do Painel de Staking

| Aba | O que mostra |
| --- | --- |
| Pool | O servidor do pool, o que está em stake nele, os validadores ativos, o que ele tem e ainda não colocou em stake, e as taxas que recebeu. |
| Stakers | Cada staker, o que colocou em stake, a parte dele e o que rendeu. |
| Validadores | Cada validador do pool, o saldo, como está, o uptime e a última época. |
| Configurações | Só no próprio servidor do pool: o nome dele, a taxa de 0 a 100%, 10% no começo, e o endereço para onde a taxa vai. Sem esse endereço, o pool não cobra taxa. |

## Se algo der errado

> [!PROBLEM] O Lightkeep diz que não há arquivos de chave de validador aqui.
> Coloque o arquivo da chave, validator_1.key, na pasta Wallets do computador ou num pen drive conectado a ele. A Carteira Cripto o escreve ao lado da carteira que fez o stake.

> [!PROBLEM] Um validador fica em Esperando.
> Ele espera na fila de ativação, quatro por época. A aba Staking diz quantos estão na frente dele.

> [!PROBLEM] Um validador sofreu slashing.
> A chave dele rodou em dois computadores numa época. Deixe só uma cópia de cada arquivo de chave assinando. Para mudar um validador de computador, pare o Lightkeep no primeiro e espere a época seguinte antes de iniciá-lo no segundo.

> [!PROBLEM] A Carteira Cripto diz que staking é do Ethera.
> Aperte ETA no canto superior direito da carteira.
