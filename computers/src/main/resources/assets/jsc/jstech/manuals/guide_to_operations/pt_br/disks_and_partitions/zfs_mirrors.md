---
section: disks_and_partitions
order: 33
icon: jsc:disk_vaultis_trench_20m
---
# Espelhos ZFS

Um pool ZFS pode ficar em dois discos ao mesmo tempo, com o mesmo conteúdo nos dois. A vantagem aparece quando a corrupção estraga uma parte dele ([](jsc:corruption_and_the_defrag)): o ZFS conserta essa parte usando o outro disco, assim que alguém lê ela ou quando você faz um scrub, que lê o pool inteiro. Você não perde nada, e nem precisa fazer nada.

Para isso você precisa de um computador com FreeBSD e dois discos, e o espelho é criado na hora de instalar o sistema. Depois não dá mais para colocar um segundo disco num pool.

> [!DEFINE] Pool ZFS
> O armazenamento que o ZFS mantém em um disco, ou em dois que se espelham.

> [!DEFINE] Espelho
> Um pool guardado por inteiro em dois discos, para um consertar o outro.

> [!DEFINE] Scrub
> Ler um pool inteiro para achar e consertar o que está estragado.

Quem cria o espelho é o instalador do FreeBSD: escolha Auto (ZFS) e, no passo Configuração do ZFS, o segundo disco. Esse segundo disco não aparece como um volume, ele serve só para o pool se consertar. O pool de verdade fica no primeiro disco, então o espelho não substitui um backup: se você tirar o primeiro disco, o que está nele vai junto ([](jsc:backups)).

No FreeBSD, o zpool status mostra como o pool está, e o zpool scrub lê ele inteiro. Os dois também funcionam no Solarix 10 em diante, só que lá o pool tem um disco só.

```session
{"lines": [{"prompt": "root@freebsd:~ # ", "text": "zpool scrub zroot", "typed": true}, {"prompt": "root@freebsd:~ # ", "text": "zpool status zroot", "typed": true}, {"text": "  pool: zroot"}, {"text": " state: ONLINE"}, {"text": "  scan: scrub repaired 8M in 00:00:00 with 0 errors on Day 4 10:12"}, {"text": "config:"}, {"text": ""}, {"text": "        NAME        STATE     READ WRITE CKSUM"}, {"text": "        zroot       ONLINE       0     0     0"}, {"text": "          mirror-0  ONLINE       0     0     0"}, {"text": "            ada0p4  ONLINE       0     0     2  (repaired)"}, {"text": "            ada1p4  ONLINE       0     0     0"}, {"text": ""}, {"text": "errors: No known data errors"}], "look": "jsc:guide/terminal/sh", "title": "FreeBSD"}
```

A coluna CKSUM conta quantas vezes o pool achou uma parte estragada e consertou. A linha scan diz o que o último scrub consertou, e quando.

Sem o segundo disco, o pool fica DEGRADED: continua funcionando e ainda acha o que está estragado, mas não tem de onde consertar. Aí só resta o Defrag, ou voltar a um snapshot.

## Se algo der errado

> [!PROBLEM] O zpool status diz DEGRADED.
> O segundo disco não está na máquina, ou morreu. Coloque ele de volta. Enquanto isso o pool funciona, só não tem como se consertar.

> [!PROBLEM] A linha errors mostra erros de dados depois de um scrub.
> O pool não tem um segundo disco para se consertar. Rode o Defrag, ou volte a um snapshot.

```command
id: jsc:command/freebsd/zpool
```

> [!SEE] jsc:snapshots, jsc:corruption_and_the_defrag
