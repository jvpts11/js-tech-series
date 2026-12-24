---
section: cryptocurrency
order: 119
icon: jsc:gpu_vertex_gtx_1060
---
# O Ethera e o Merge

O Ethera (ETA) é a segunda criptomoeda do mundo, com uma cadeia só dela, e fica na mesma Carteira Cripto ([](jsc:teracoin)). Você manda ETA para outros jogadores e coloca em stake para render mais. No começo ele é minerado, como o Teracoin, mas só com placas de vídeo: para cada hash, o proof of work dele lê pedaços aleatórios de uma tabela enorme, o DAG, então uma placa só consegue minerar enquanto o DAG inteiro couber na memória de vídeo dela. Processador não serve para isso, e ASIC nem consegue tentar. Depois, num bloco que o servidor define, vem o Merge. Dali em diante ninguém minera mais nada, e quem faz os blocos são os validadores, cada um com 32 ETA em stake ([](jsc:staking)).

> [!DEFINE] DAG
> A tabela que o proof of work do Ethera lê. Ela cresce 8 MB a cada época do DAG, que dura 60 blocos. Por isso, uma placa em que ela cabe hoje um dia para de minerar.

> [!DEFINE] O Merge
> O bloco em que o Ethera deixa de ser minerado e passa a ser proof of stake. Qual bloco é esse, quem diz é a configuração merge_height do servidor, que começa em 20.000.

## Minerando Ethera

O minerador é o mesmo do Teracoin, o da Blockwright ([](jsc:mining)): você só diz a moeda com --coin. Você precisa de um computador com ele instalado e de uma placa de vídeo com pelo menos 2 GB de memória. Cada moeda guarda o seu próprio endereço, então o de Ethera você define uma vez só:

1. Abra a Carteira Cripto e aperte ETA no canto superior direito. Na primeira vez, a carteira cria o endereço de Ethera dela, que começa com eta1q.
2. Copie esse endereço na aba Receber.
3. No prompt do computador, digite miner --coin eta --address e o endereço.

O minerador lista cada placa, quanto da memória dela o DAG ocupa e quantos hashes ela faz, e avisa em vermelho quando o DAG está perto de não caber mais numa delas. Ethera é sempre minerado sozinho, porque os Pools de Mineração são do Teracoin. Com miner start, ele continua em segundo plano, igual ao Teracoin.

A {{table}} mostra quando o DAG deixa de caber em cada tamanho de placa, com as configurações iniciais do servidor.

Table: Quando o DAG não cabe mais na placa

| Memória de vídeo | O DAG não cabe mais na | Isso é por volta do bloco |
| --- | --- | --- |
| 2 GB | época 30 | 1.800 |
| 3 GB | época 158 | 9.480 |
| 4 GB | época 286 | 17.160 |
| 6 GB ou mais | depois do Merge | nunca chega a parar |

O DAG já começa com 1,77 GB no primeiro bloco, então uma placa com menos memória que isso nunca minera Ethera. Sai um bloco a cada quinze segundos, mais ou menos, e ele paga 2 ETA. A dificuldade acompanha os mineradores a cada dez blocos, como a do Teracoin.

## Depois do Merge

No bloco do Merge todos os mineradores param, e cada um avisa que o Ethera passou para proof of stake, em que dia foi isso, e que as placas dele ainda servem para minerar Teracoin, com miner --coin trc. Daí em diante, os validadores fazem um bloco a cada slot de doze segundos. O rodapé da Carteira Cripto mostra em que bloco o Merge aconteceu.

O operador do servidor configura o Ethera na seção [ethera] do arquivo jscomputers-server.toml: target_seconds (15) é o tempo que um bloco minerado deve levar, reward (2) é quanto ele paga em ETA, um valor que nunca cai pela metade, e merge_height (20.000) é o bloco do Merge, sendo que 0 faz o Merge na hora.

## Se algo der errado

> [!PROBLEM] O minerador diz que nenhuma placa de vídeo daqui comporta o DAG do Ethera.
> O DAG ficou maior que a memória de todas as suas placas. Coloque uma com mais memória de vídeo, ou volte para o Teracoin com miner --coin trc.

> [!PROBLEM] O minerador diz que não tem nenhum endereço de Ethera para pagar.
> Troque a Carteira Cripto para ETA, copie o endereço que começa com eta1q e passe para ele com miner --address.

> [!PROBLEM] O minerador diz que não há mais nada para minerar.
> O Merge do Ethera já aconteceu. Coloque os seus ETA em stake ([](jsc:staking)), e use as mesmas placas para minerar Teracoin.

> [!SEE] jsc:teracoin, jsc:mining, jsc:staking
