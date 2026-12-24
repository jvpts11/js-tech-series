---
section: hardware
order: 22
icon: jsc:disk_vaultis_trench_20m
covers_family: jsc:disks
---
# Discos

O disco guarda tudo o que precisa continuar lá depois que o computador desliga: o sistema, os programas, os seus arquivos e também os itens que você armazena. O tamanho dele é contado em itens, como explica a página [Itens como dados](jsc:items_as_data).

Um computador até liga sem disco, mas não acha nenhum sistema para rodar. Por isso, coloque um e depois instale um sistema nele ([](jsc:installing)). O disco novo não precisa de preparo, porque é o próprio instalador que divide e formata ele ([](jsc:partitions)).

São três tipos, e a diferença entre eles é a velocidade. O disco rígido é o mais lento, o SSD é quatro vezes mais rápido que ele, e o NVMe, dezesseis vezes.

> [!DEFINE] Disco rígido (HDD)
> O tipo de disco mais lento do mod.

> [!DEFINE] SSD
> Um disco sem partes móveis, quatro vezes mais rápido que um disco rígido.

> [!DEFINE] NVMe
> O tipo de disco mais rápido do mod. O nome vem de Non-Volatile Memory Express, um padrão de armazenamento.

> [!DEFINE] Latência
> Quantos ticks um disco demora para começar uma transferência. A tabela mostra os valores padrão.

A {{table}} compara os três.

```table
{"caption": "Os tipos de disco", "heads": ["Tipo", "Velocidade", "Demora para começar (padrão)", "Consumo"], "rows": [[{"words": "Disco rígido (HDD)"}, {"literal": "x1"}, {"words": "10 ticks"}, {"amount": 6, "unit": "W"}], [{"words": "SSD"}, {"literal": "x4"}, {"words": "3 ticks"}, {"amount": 3, "unit": "W"}], [{"words": "NVMe"}, {"literal": "x16"}, {"words": "1 tick"}, {"amount": 5, "unit": "W"}]]}
```

A dica de um disco diz com que velocidade ele lê e quanto demora para achar o que vai ler, o que depende só do tipo: 120 MB/s e 10 ms no disco rígido, 500 MB/s e 0,1 ms no SSD, 3.500 MB/s e 0,02 ms no NVMe. Ela também diz qual sistema está instalado nele e quanto espaço já está ocupado.

## Qual disco serve

Um disco serve num computador da era dele ou de uma mais nova. Se ele for mais novo que o computador, não entra em lugar nenhum: nem num slot de disco, nem na baia hot-swap, nem na baia de um rack. Segure ele em cima do slot, e a janela diz de que era o computador precisaria ser. Já a Dock Station ([](jsc:dock_station)) aceita discos da Standard ou mais antigos.

A {{table}} mostra quais discos existem em cada era. Você monta um na Bancada de Eletrônica da era dele ([](jsc:electronics_workbench)).

Table: Os discos de cada era

| Era | Discos rígidos | SSDs | NVMe |
| --- | --- | --- | --- |
| Vintage | 20, 100 e 200 MB | nenhum | nenhum |
| Legacy | 4, 20 e 40 GB | nenhum | nenhum |
| Transition | 500 GB a 2 TB | 64 GB | nenhum |
| Standard | 4 e 8 TB | 500 GB a 4 TB | 500 GB a 2 TB |
| Advanced | 12 a 24 TB | 8 TB | 4 e 8 TB |
| Exa | 36 a 320 TB | 16 TB | 16 TB a 8 PB |

Todos são da Vaultis: os discos rígidos são o Trench HDD, o Link IDE-HDD e o Keep HDD; os SSDs, o Link SATA-SSD e o Swift SSD; os NVMe, o Bolt NVMe. A Exa tem ainda três discos computacionais, os Vaultis Bolt NVMe CS de 16, 64 e 256 TB. Eles guardam o mesmo que um NVMe comum do mesmo tamanho, mas têm um processador próprio, que faz parte do trabalho de uma consulta e alivia a rede ([](jsc:near_data)).

A placa-mãe tem um número limitado de slots de disco. O disco da baia hot-swap não ocupa nenhum deles ([](jsc:case_front)). E lembre que cada disco também consome energia, como mostra a {{table:-2}}.

## Quanto cabe em cada um

O tamanho é contado em itens da era do disco. Num disco Vintage de 20 MB cabem 20 itens, e num de 1 TB, de uma era mais nova, cabem 4.096 ([Unidades e ticks](jsc:units_and_ticks)). O sistema e os programas usam esse mesmo espaço.

Table: Tamanhos de disco

| Tamanho | Itens | Em que tipos existe |
| --- | --- | --- |
| 20 MB | 20 itens | Só disco rígido |
| 100 MB | 100 itens | Só disco rígido |
| 200 MB | 200 itens | Só disco rígido |
| 4 GB | 256 itens | Só disco rígido |
| 20 GB | 1.280 itens | Só disco rígido |
| 40 GB | 2.560 itens | Só disco rígido |
| 64 GB | 256 itens | Só SSD |
| 500 GB | 2.000 itens | Disco rígido, SSD e NVMe |
| 1 TB | 4.096 itens | Disco rígido, SSD e NVMe |
| 2 TB | 8.192 itens | Disco rígido, SSD e NVMe |
| 4 TB | 16.384 itens | Disco rígido, SSD e NVMe |
| 8 TB | 32.768 itens | Disco rígido, SSD e NVMe |
| 12 TB | 49.152 itens | Só disco rígido |
| 16 TB | 65.536 itens | Disco rígido, SSD e NVMe |
| 20 TB | 81.920 itens | Só disco rígido |
| 24 TB | 98.304 itens | Só disco rígido |
| 36 TB | 147.456 itens | Só disco rígido |
| 44 TB | 180.224 itens | Só disco rígido |
| 60 TB | 245.760 itens | Só disco rígido |
| 64 TB | 262.144 itens | Só NVMe |
| 100 TB | 409.600 itens | Só disco rígido |
| 192 TB | 786.432 itens | Só disco rígido |
| 256 TB | 1.048.576 itens | Só NVMe |
| 320 TB | 1.310.720 itens | Só disco rígido |
| 512 TB | 2.097.152 itens | Só NVMe |
| 1 PB | 4.194.304 itens | Só NVMe |
| 2 PB | 8.388.608 itens | Só NVMe |
| 4 PB | 16.777.216 itens | Só NVMe |
| 8 PB | 33.554.432 itens | Só NVMe |

O que está num disco continua nele quando você tira ele do computador. É só colocar em outro, ou numa Dock Station, que os arquivos e os itens aparecem lá.

## Se algo der errado

> [!PROBLEM] O disco não entra no slot de disco.
> Ele é de uma era mais nova que a do computador. Use um da mesma era, ou de uma mais antiga.

> [!PROBLEM] A montagem diz que há discos demais.
> Passe discos para a Baia Hot-Swap de Disco, ou use uma placa-mãe com mais slots de disco ([as recusas da montagem](jsc:build_refusals)).

> [!PROBLEM] O computador liga, mas não acha por onde iniciar.
> O disco está vazio, ou o sistema dele foi feito para outro processador. Instale um sistema ([](jsc:no_bootable_device)).

> [!PROBLEM] Uma parte do disco aparece em vermelho.
> Alguma coisa nele se corrompeu. Rode o Defrag nele ([](jsc:corruption_and_the_defrag)).

> [!SEE] jsc:case_front, jsc:items_as_data, jsc:the_systems, jsc:partitions
