---
section: iql_verbs
order: 380
---
# MIGRATE, SCRUB, RESTORE e EXPORT

Você usa estes pedidos para cuidar do próprio armazenamento. Cada um deixa uma linha no log de Operações.

A {{table}} mostra os pedidos.

Table: Os pedidos de manutenção

| Pedido | O que faz | Um exemplo |
| --- | --- | --- |
| `MIGRATE` | Move itens para os discos de um tier: um item, os mais pedidos, ou os menos. | `MIGRATE HOT 50 TO TIER nvme` |
| `SCRUB` | Lê todos os discos e conserta o que uma cópia ou paridade consegue consertar. | `SCRUB` |
| `RESTORE` | Coloca um backup de volta, como faz o Backup Console. | `RESTORE BACKUP 'nightly'` |
| `EXPORT` | Grava uma tabela ou um log num arquivo do computador que pede. | `EXPORT TABLE production.prices TO 'C:\exports\prices.csv'` |

> [!DEFINE] tier
> O tipo de disco: hdd, ssd ou nvme.

MIGRATE aceita um item (MIGRATE 64 iron_ingot TO TIER hdd), HOT e um número para os itens mais pedidos na última hora do log de Operações, ou COLD e um número para os menos pedidos. Ele os move para o servidor daquele tier com mais espaço, na velocidade dos discos, com uma SubOperação por servidor.

SCRUB lê os discos de todos os servidores na velocidade deles, com uma SubOperação por servidor. Itens corrompidos numa baia com RAID 1 ou RAID 5, ou num espelho ZFS, voltam inteiros. Os que estão num disco sem cópia ficam para o Defrag e são contados. O log de eventos da rede diz o que foi consertado.

EXPORT LOG OPERATIONS e EXPORT LOG EVENTS gravam os logs. Os próprios jobs do Backup Service fazem os backups, e cada um deixa uma linha BACKUP.

## Se algo der errado

> [!PROBLEM] O tier é desconhecido.
> Use hdd, ssd ou nvme.

> [!PROBLEM] O log de eventos diz que um disco passou da metade corrompido.
> Troque esse disco antes que ele morra.

> [!SEE] jsc:maintenance_analyze_vacuum_reindex, jsc:operations_catalogue
