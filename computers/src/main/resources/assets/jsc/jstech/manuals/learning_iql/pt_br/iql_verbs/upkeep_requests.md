---
section: iql_verbs
order: 380
---
# MIGRATE, SCRUB, RESTORE e EXPORT

Estes pedidos cuidam do próprio armazenamento. Com eles você deixa nos discos rápidos o que mais usa, conserta itens corrompidos, traz um backup de volta e grava uma lista num arquivo. Cada um deixa uma linha no log de Operações.

A {{table}} mostra quais são.

Table: Os pedidos de manutenção

| Pedido | O que ele faz | Um exemplo |
| --- | --- | --- |
| `MIGRATE` | Passa itens para os discos de um tier: um item, os mais pedidos ou os menos pedidos. | `MIGRATE HOT 50 TO TIER nvme` |
| `SCRUB` | Lê todos os discos e conserta o que der para consertar com uma cópia ou com a paridade. | `SCRUB` |
| `BACKUP` | Roda agora uma das tarefas do Serviço de Backup, pelo nome. | `BACKUP 'nightly'` |
| `RESTORE` | Traz um backup de volta, como faz o Console de Backup. | `RESTORE BACKUP 'nightly'` |
| `EXPORT` | Grava uma tabela ou um log num arquivo do computador que pediu. | `EXPORT TABLE production.prices TO 'C:\exports\prices.csv'` |

> [!DEFINE] tier
> O tipo do disco: hdd, ssd ou nvme.

## Levando itens para outro tipo de disco

O MIGRATE aceita um item, como em MIGRATE 64 iron_ingot TO TIER hdd. Ele também aceita HOT e um número, para os tipos de item mais pedidos na última hora do log de Operações, ou COLD e um número, para os menos pedidos. Os itens vão para o servidor daquele tier com mais espaço, na velocidade dos discos, com uma SubOperação para cada tipo de item. A resposta diz quantos tipos estão indo.

Um disco NVMe entrega itens muito mais rápido que um disco rígido, então passar os HOT para nvme acelera o que você pede todo dia ([](jsc:databases_weight)). Se o MIGRATE for grande, termine ele com PRIORITY LOW, e o resto do seu trabalho passa na frente.

## Consertando os discos

O SCRUB lê os discos de todos os servidores, na velocidade deles, com uma SubOperação por servidor. Itens corrompidos numa baia com RAID 1 ou RAID 5, ou num espelho ZFS, voltam inteiros. Os que estão num disco sem cópia ficam para o Defrag, e ele só conta quantos são. O que foi consertado aparece no log de eventos da rede.

## Backups e arquivos

O RESTORE aceita o nome de uma tarefa de backup, e aí usa o backup mais novo dela, ou o id de um backup, como o console mostra. Quem faz os backups é o Serviço de Backup ([](jsc:backups)), e cada um deixa uma linha BACKUP no log.

EXPORT LOG OPERATIONS TO e um arquivo grava o log de Operações, e EXPORT LOG EVENTS TO grava o de eventos. A tabela ou o log vira texto, com uma linha para cada registro e vírgulas entre as colunas, até 4.096 linhas. Escreva o caminho do jeito do sistema daquele computador, entre aspas.

## Se algo der errado

> [!PROBLEM] <palavra> não é um tipo de disco: hdd, ssd ou nvme
> Depois de TIER vai um desses três.

> [!PROBLEM] nenhum servidor desta rede tem discos <tier> com espaço
> Coloque um disco desse tipo num servidor ([](jsc:storage_servers)), ou libere espaço nos que você já tem.

> [!PROBLEM] esta rede não tem backup de um job chamado <nome>, nem um com esse id
> Confira o nome no Console de Backup, em Restaurar.

> [!PROBLEM] não foi possível gravar <arquivo> neste computador
> Confira o caminho, e se o disco tem espaço.

> [!PROBLEM] O log de eventos diz que um disco está com mais da metade corrompida.
> Troque esse disco antes que ele morra.

> [!SEE] jsc:maintenance_analyze_vacuum_reindex, jsc:operations_catalogue
