---
section: how_things_are_counted
order: 13
icon: jsc:disk_vaultis_trench_20m
---
# Itens como dados

A rede guarda os seus itens nos discos dos computadores, como dados. Por isso o tamanho de um disco diz quantos itens cabem nele: na hora de montar o seu armazenamento você conta itens, e não baús.

Todo item ocupa o mesmo espaço, não importa qual seja: um diamante ocupa o mesmo que um bloco de terra, e um pack de 64 itens ocupa 64 vezes o espaço de um. Um balde de fluido ocupa o mesmo que um item ([](jsc:fluids)).

O espaço de um item muda com a era do disco, porque os computadores antigos trabalhavam com palavras menores: 1 MB na Vintage, 16 MB na Legacy e 256 MB da Transition em diante. Na prática, um disco Vintage de 20 MB guarda 20 itens, e um disco de 1 terabyte (TB), da Transition em diante, guarda 4.096.

> [!DEFINE] Tamanho do item
> O espaço que um item ocupa num disco: 1 MB na Vintage, 16 MB na Legacy, 256 MB da Transition em diante.

A {{table}} mostra quantos itens cabem em cada tamanho de disco, da Transition em diante.

Table: Tamanhos de disco em itens, da Transition em diante

| Disco | Itens |
| --- | --- |
| 500 GB | 2.000 itens |
| 1 TB | 4.096 itens |
| 2 TB | 8.192 itens |
| 4 TB | 16.384 itens |
| 8 TB | 32.768 itens |

E os discos não param aí. Os discos rígidos chegam a 24 TB na era Advanced, onde cabem 98.304 itens, e a 320 TB na Exa. Já os NVMe da Exa chegam a 8 petabytes (PB), onde cabem 33.554.432 itens. A lista completa está na página dos discos ([](jsc:disks)).

O disco não é só para itens. O sistema, os programas e os seus arquivos também ocupam espaço nele, em megabytes, então num disco pequeno com um sistema grande sobra pouco para o resto.

A memória também é contada em itens, só que do jeito dela. Cada módulo segura um buffer de itens para o Mainframe, um item a cada 4 MB do tamanho do módulo ([](jsc:memory)). Se o buffer for pequeno demais, o processador fica parado esperando a memória.

E os discos não têm todos a mesma velocidade. Um SSD é 4 vezes mais rápido que um disco rígido, e um NVMe, 16 vezes ([](jsc:disks)).

> [!SEE] jsc:disks, jsc:units_and_ticks, jsc:fluids
