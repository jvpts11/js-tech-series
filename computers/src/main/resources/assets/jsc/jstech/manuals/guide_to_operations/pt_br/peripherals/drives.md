---
section: peripherals
order: 69
icon: jsc:floppy_drive
covers_family: jsc:drives
---
# Unidades e mídias

Uma unidade, o famoso drive, é o aparelho que lê disquetes, CDs, DVDs e outras mídias que você coloca e tira. É por ela que os sistemas e os programas entram no computador, e também é um jeito de levar arquivos de um computador para outro. Cada unidade é um periférico, ligada ao computador como qualquer outro aparelho ([](jsc:peripheral_cables)). As de CD, DVD e Blu-ray também existem em versão interna, que vai numa baia na frente do gabinete e não precisa de cabo ([](jsc:case_front)).

```scene
{"blocks": [{"state": "jsc:floppy_drive[facing=south]", "x": 0, "y": 0, "z": 0}, {"state": "jsc:cd_drive[facing=south]", "x": 1, "y": 0, "z": 0}, {"state": "jsc:dvd_drive[facing=south]", "x": 2, "y": 0, "z": 0}], "caption": "Uma Unidade de Disquete, uma Unidade de CD e uma Unidade de DVD. Arraste para girar.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.2}}
```

> [!DEFINE] Unidade vinculada
> Uma unidade ligada ao computador, em que você coloca um disco ou um pen drive, como a Unidade de CD ou a Dock Station.

Quando você coloca uma unidade, a frente dela, com a fenda ou a bandeja, vira para você, e o cabo encaixa no meio da parte de trás. Se preferir, encoste a unidade no computador e nem precisa de cabo. Ela também não usa cabo de energia.

O nome da mídia diz o formato dela: CD vem de compact disc, DVD de digital versatile disc e USB de Universal Serial Bus. As que terminam em ROM são só de leitura, e as que terminam em RW ou RE são regraváveis, ou seja, o computador também consegue gravar nelas.

> [!DEFINE] Formato
> O tipo físico da mídia: disquete, CD, DVD, USB ou Blu-ray. É ele que decide quais unidades conseguem ler a mídia.

Cada unidade só lê alguns formatos, como mostra a tabela.

Table: Unidades e o que cada uma lê

| Unidade | Lê |
| --- | --- |
| Unidade de Disquete | Disquetes |
| Unidade de CD | CD-ROMs e CD-RWs |
| Unidade de DVD | DVD-ROMs e DVD-RWs, e também CDs |
| Unidade de Blu-ray | BD-ROMs e BD-REs, e também DVDs e CDs |
| Dock Station | Pen drives USB e discos de armazenamento |
| Porta USB do gabinete | Pen drives USB |

A Dock Station é um caso à parte, porque ela também lê os discos de armazenamento do computador. Já a porta USB na frente do gabinete recebe um pen drive ([](jsc:case_front)).

Table: Mídias e as unidades que leem cada uma

| Mídia | Formato | Dá para gravar | Quem lê |
| --- | --- | --- | --- |
| Disquete | Disquete | Sim | Unidade de Disquete |
| CD-ROM | CD | Não | Unidade de CD, Unidade de DVD, Unidade de Blu-ray |
| CD-RW | CD | Sim | Unidade de CD, Unidade de DVD, Unidade de Blu-ray |
| DVD-ROM | DVD | Não | Unidade de DVD, Unidade de Blu-ray |
| DVD-RW | DVD | Sim | Unidade de DVD, Unidade de Blu-ray |
| BD-ROM | Blu-ray | Não | Unidade de Blu-ray |
| BD-RE | Blu-ray | Sim | Unidade de Blu-ray |
| Pen drive | USB | Sim | Dock Station, porta USB do gabinete |

Onde diz que dá para gravar, o computador consegue escrever na mídia, além de ler.

As mídias que já vêm com um sistema ou um programa você encontra nas construções abandonadas do mundo ([](jsc:abandoned_buildings)). As regraváveis, vazias, você faz na Bancada de Eletrônica da era de cada uma ([](jsc:electronics_workbench)), e o Easy Disc Creator copia uma mídia para outra ([](jsc:easy_disc_creator)).

> [!DEFINE] Bandeja
> A gaveta em que o disco fica deitado. O botão de ejetar, ao lado dela, faz a bandeja sair e entrar.

O disquete entra direto na fenda da unidade, e o pen drive entra direto na porta. Já um CD, DVD ou Blu-ray precisa da bandeja aberta:

1. Aperte o botão de ejetar, ao lado da bandeja, para ela sair.
2. Clique na unidade com o disco na mão, para ele ficar na bandeja.
3. Aperte o botão de ejetar de novo, ou empurre a bandeja com a mão vazia.

Enquanto a bandeja estiver para fora, o computador vê a unidade como vazia. Ela também não abre enquanto o computador estiver lendo o disco, ou seja, durante uma instalação. Para tirar o disco, abra a bandeja, agache e clique na unidade com a mão vazia. A Unidade de Disquete não tem bandeja, então basta agachar e clicar que o disquete já sai.

## O que cabe em cada mídia

Em cada mídia cabe o que está escrito nela, em bytes. Um arquivo ocupa o próprio tamanho em qualquer mídia, então vai caber a quantidade de arquivos e de padrões que os bytes dela permitirem, e a descrição do item mostra quanto ainda está livre. Um instalador sempre cabe na mídia dele, porque quem ocupa espaço é o sistema instalado, no disco em que você instalar. Os quatro Vaultis Pocket são os pen drives.

Table: Quanto cabe em cada mídia

| Mídia | Cabe | Era |
| --- | --- | --- |
| Disquete | 1,44 MB (1.474.560 bytes) | Vintage |
| CD-ROM e CD-RW | 700 MB (737.280.000 bytes) | Legacy |
| DVD-ROM e DVD-RW | 4,7 GB (4.700.372.992 bytes) | Transition |
| BD-ROM e BD-RE | 25 GB (25.025.314.816 bytes) | Advanced |
| Vaultis Pocket 8G | 8 GB (8.000.000.000 bytes) | Standard, USB 2.0 |
| Vaultis Pocket 16G | 16 GB (16.000.000.000 bytes) | Standard, USB 2.0 |
| Vaultis Pocket 32G | 32 GB (32.000.000.000 bytes) | Standard, USB 3.0 |
| Vaultis Pocket 64G | 64 GB (64.000.000.000 bytes) | Advanced, USB-C |

## Como fazer

Cada unidade é montada na bancada da era dela ([](jsc:electronics_workbench)), e também funciona nos computadores das eras seguintes, com o cabo do próprio computador. A receita da Dock Station está na página dela ([](jsc:dock_station)).

```recipes
type: jsc:vintage_electronics
making: jsc:floppy_drive
```

```recipes
type: jsc:legacy_electronics
making: jsc:cd_drive
```

```recipes
type: jsc:transition_electronics
making: jsc:dvd_drive
```

```recipes
type: jsc:advanced_electronics
making: jsc:blu_ray_drive
```

## Se algo der errado

> [!PROBLEM] Esta unidade de CD não consegue ler esse disco.
> A unidade precisa ler o formato da mídia: um CD vai na Unidade de CD, na de DVD ou na de Blu-ray, e um DVD vai na de DVD ou na de Blu-ray.

> [!PROBLEM] O computador não vê o disco.
> Empurre a bandeja para dentro: com ela para fora, a unidade conta como vazia. Depois veja se a unidade está ligada, pelo cabo ou encostada no computador ([](jsc:peripheral_cables)), e se ela não foi desativada ([](jsc:disable_device)).

> [!PROBLEM] A bandeja está fechada - aperte o botão de ejetar para abri-la.
> Aperte o botão de ejetar, ao lado da bandeja.

> [!PROBLEM] A unidade está lendo - aguarde até terminar.
> O computador está instalando a partir do disco. Espere a instalação acabar.

> [!PROBLEM] A unidade já contém um disco - agache e clique para ejetá-lo.
> Abra a bandeja com o botão de ejetar, depois agache e clique na unidade com a mão vazia.

> [!SEE] jsc:dock_station, jsc:installing, jsc:case_front
