---
section: peripherals
order: 69
icon: jsc:floppy_drive
covers_family: jsc:drives
---
# Unidades e mídias

Uma unidade lê mídias removíveis: um disquete ou um disco óptico que você coloca e depois retira. Você precisa de unidades para instalar sistemas e programas, e para levar arquivos de um computador para outro. Cada unidade é um periférico, ligado ao seu computador como qualquer outro dispositivo ([](jsc:peripheral_cables)).

```scene
{"blocks": [{"state": "jsc:floppy_drive[facing=south]", "x": 0, "y": 0, "z": 0}, {"state": "jsc:cd_drive[facing=south]", "x": 1, "y": 0, "z": 0}, {"state": "jsc:dvd_drive[facing=south]", "x": 2, "y": 0, "z": 0}], "caption": "Um Floppy Drive, um CD Drive e um DVD Drive. Arraste para girá-los.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.2}}
```

> [!DEFINE] Unidade vinculada
> Uma unidade ligada ao computador, na qual você coloca um disco ou um pen drive, como a Unidade de CD ou a Estação de Encaixe.

Quando você coloca uma unidade, a frente dela, com a fenda ou a bandeja, se vira para você, e o cabo dela se conecta no meio da parte de trás. Você também pode encostar a unidade no computador, sem cabo nenhum. Uma unidade não recebe cabo de energia próprio.

As mídias recebem o nome de seus formatos. CD significa compact disc, DVD significa digital versatile disc, e USB significa Universal Serial Bus. Uma mídia de memória somente leitura (ROM) só pode ser lida; uma regravável (RW ou RE) também pode receber gravações.

> [!DEFINE] Formato
> O tipo físico da mídia: disquete, CD, DVD, USB ou Blu-ray. Ele define quais unidades leem a mídia.

Cada unidade lê apenas alguns formatos. A tabela mostra o que cada unidade lê.

Table: Unidades e o que leem

| Unidade | Lê |
| --- | --- |
| Unidade de Disquete | Disquetes |
| Unidade de CD | CD-ROMs e CD-RWs |
| Unidade de DVD | DVD-ROMs e DVD-RWs, e CDs |
| Unidade de Blu-ray | BD-ROMs e BD-REs, e DVDs e CDs |
| Estação de Encaixe | Pen drives USB e discos de armazenamento |
| Porta USB do gabinete | Pen drives USB |

A Estação de Encaixe é uma unidade própria para discos de armazenamento. A porta USB da frente do gabinete recebe um pen drive ([](jsc:case_front)).

Table: Mídias e as unidades que as leem

| Mídia | Formato | Gravável | Lida por |
| --- | --- | --- | --- |
| Disquete | Disquete | Sim | Unidade de Disquete |
| CD-ROM | CD | Não | Unidade de CD, Unidade de DVD, Unidade de Blu-ray |
| CD-RW | CD | Sim | Unidade de CD, Unidade de DVD, Unidade de Blu-ray |
| DVD-ROM | DVD | Não | Unidade de DVD, Unidade de Blu-ray |
| DVD-RW | DVD | Sim | Unidade de DVD, Unidade de Blu-ray |
| BD-ROM | Blu-ray | Não | Unidade de Blu-ray |
| BD-RE | Blu-ray | Sim | Unidade de Blu-ray |
| Pen drive | USB | Sim | Estação de Encaixe, porta USB do gabinete |

Gravável significa que o computador pode gravar na mídia, além de lê-la.

> [!DEFINE] Bandeja
> A bandeja deslizante onde o disco fica. O botão de ejetar ao lado da unidade a move para fora e para dentro.

Um disquete entra na fenda da sua Unidade de Disquete, e um pen drive entra na sua porta, sem bandeja no caminho. Um disco óptico precisa da bandeja aberta antes.

1. Pressione o botão de ejetar ao lado da unidade para trazer a bandeja para fora.
2. Clique na unidade com o disco na mão, para que ele fique deitado na bandeja.
3. Pressione o botão de ejetar de novo, ou empurre a bandeja para dentro com a mão vazia.

Um computador vê uma unidade com a bandeja para fora como vazia. A bandeja também permanece fechada enquanto o computador lê o disco, isto é, enquanto ele instala a partir do disco. Para retirar um disco, agache e clique na unidade enquanto a bandeja estiver aberta.

## O que uma mídia guarda

Cada mídia guarda o que diz a sua caixa, em bytes. Um arquivo ocupa os seus próprios bytes em qualquer mídia, então numa mídia cabem tantos arquivos e padrões quanto os bytes dela permitem, e a dica dela diz quanto dela está livre. Um instalador sempre cabe na sua mídia: o sistema ocupa o seu espaço no disco em que você o instala, não na mídia.

Table: O que cada mídia guarda

| Mídia | Guarda | Era |
| --- | --- | --- |
| Disquete | 1,44 MB (1.474.560 bytes) | Vintage |
| CD-ROM e CD-RW | 700 MB (737.280.000 bytes) | Legacy |
| DVD-ROM e DVD-RW | 4,7 GB (4.700.372.992 bytes) | Transition |
| BD-ROM e BD-RE | 25 GB (25.025.314.816 bytes) | Advanced |
| Vaultis Pocket 8G | 8 GB (8.000.000.000 bytes) | Standard, USB 2.0 |
| Vaultis Pocket 16G | 16 GB (16.000.000.000 bytes) | Standard, USB 2.0 |
| Vaultis Pocket 32G | 32 GB (32.000.000.000 bytes) | Standard, USB 3.0 |
| Vaultis Pocket 64G | 64 GB (64.000.000.000 bytes) | Advanced, USB-C |

## Se algo der errado

> [!PROBLEM] Esta unidade de CD não consegue ler esse disco.
> Cada mídia vai em uma unidade do seu tipo: um CD vai na Unidade de CD, e um DVD na Unidade de DVD ou na Unidade de Blu-ray.

> [!PROBLEM] A bandeja está fechada - aperte o botão de ejetar para abri-la.
> Pressione o botão de ejetar ao lado da unidade.

> [!PROBLEM] A unidade está lendo - aguarde até terminar.
> O computador está instalando a partir do disco. Aguarde até a instalação terminar.

> [!PROBLEM] A unidade já contém um disco - agache e clique para ejetá-lo.
> Agache e clique na unidade enquanto a bandeja estiver aberta.

> [!SEE] jsc:dock_station, jsc:installing, jsc:case_front
