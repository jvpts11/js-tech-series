---
section: cryptocurrency
order: 119
icon: jsc:gpu_vertex_gtx_1060
---
# O Ethera e o Merge

O Ethera (ETA) é a segunda cadeia do mundo. No começo você o minera, como minera o Teracoin, mas só em placas de vídeo: o proof of work dele lê uma tabela grande, o DAG, de forma aleatória a cada hash, então uma placa só o minera enquanto a memória de vídeo dela comporta o DAG inteiro. Processadores não servem para ele, e ASICs não conseguem minerá-lo. Depois, num bloco que o servidor define, vem o Merge: dali em diante nada é minerado, e os blocos são feitos por validadores, cada um com 32 ETA em stake ([](jsc:staking)).

> [!DEFINE] DAG
> A tabela que o proof of work do Ethera lê. Ela cresce 8 MB a cada época do DAG, uma sequência de 60 blocos, então uma placa que a comporta hoje para de minerar algum dia.

> [!DEFINE] O Merge
> O bloco em que o Ethera para de ser minerado e passa a ser proof of stake. A configuração merge_height do servidor diz qual, 20.000 no começo.

## Minerar Ethera

O Ethera é minerado com o mesmo Minerador Blockwright do Teracoin ([](jsc:mining)), indicando a moeda com --coin. Cada moeda guarda o próprio endereço, então defina um de Ethera uma vez:

1. Abra a Carteira Cripto e aperte ETA no canto superior direito: na primeira vez a carteira cria o endereço de Ethera dela, um endereço que começa com eta1q.
2. Copie-o na aba Receber.
3. No prompt do computador, digite miner --coin eta --address e o endereço.

O minerador lista cada placa, quanto da memória dela o DAG ocupa e quanto ela faz de hash; uma placa que o DAG vai ultrapassar em breve aparece com um aviso em vermelho. O Ethera é minerado sozinho: os Pools de Mineração são do Teracoin. Com miner start ele continua em segundo plano, como no Teracoin.

A {{table}} mostra quando o DAG passa de cada tamanho de placa, com as configurações iniciais do servidor.

Table: Quando o DAG passa de uma placa

| Memória de vídeo | O DAG passa dela na | Isso é mais ou menos o bloco |
| --- | --- | --- |
| 2 GB | época 30 | 1.800 |
| 3 GB | época 158 | 9.480 |
| 4 GB | época 286 | 17.160 |
| 6 GB ou mais | depois do Merge | nunca para |

O DAG do primeiro bloco ocupa 1,77 GB, então uma placa com menos memória nunca minera Ethera. Um bloco vem mais ou menos a cada quinze segundos e paga 2 ETA; a dificuldade acompanha os mineradores a cada dez blocos, como a do Teracoin.

## Depois do Merge

No bloco do Merge os mineradores param, cada um dizendo que o Ethera passou para proof of stake e em que dia, e que as placas dele ainda mineram Teracoin: miner --coin trc. A partir daí, os validadores fazem um bloco a cada slot de doze segundos. O rodapé da Carteira Cripto diz quando veio o Merge.

O operador do servidor configura o Ethera na seção [ethera] do jscomputers-server.toml: target_seconds (15), o tempo-alvo de um bloco minerado; reward (2), o que ele paga em ETA, que nunca tem halving; e merge_height (20.000), o bloco do Merge, 0 para fazer o Merge na hora.

## Se algo der errado

> [!PROBLEM] O minerador diz que nenhuma placa de vídeo aqui comporta o DAG do Ethera.
> O DAG passou da memória de todas as placas. Coloque uma placa com mais memória de vídeo, ou minere Teracoin com miner --coin trc.

> [!PROBLEM] O minerador diz que não tem endereço de Ethera para pagar.
> Troque a Carteira Cripto para ETA, copie o endereço eta1q dela e passe-o com miner --address.

> [!PROBLEM] O minerador diz que não há mais nada para minerar.
> O Ethera já passou pelo Merge. Faça stake dele ([](jsc:staking)), e minere Teracoin com as mesmas placas.
