---
section: peripherals
order: 72
icon: jsc:dock_station
shows: [jsc:dock_station]
---
# A Dock Station

A Dock Station, ou simplesmente dock, serve para o computador ler discos de armazenamento e pen drives USB pelo lado de fora. Ela tem três baias para discos e uma porta USB para um pen drive. É útil para ver o que tem num disco que saiu de outro computador sem abrir gabinete nenhum, para levar arquivos de um lugar para outro e para instalar um sistema a partir de um pen drive. Você liga ela ao computador como qualquer aparelho ([](jsc:peripheral_cables)), com um cabo de qualquer era. Existe uma só, da era Standard.

```scene
{"balloons": [{"detail": "Recebe um disco rígido (HDD).", "number": 1, "part": {"box": [5, 7, 2, 14, 15, 5], "x": 15, "y": 0, "z": 15}, "text": "A baia de 3,5\""}, {"detail": "Recebe um SSD.", "number": 2, "part": {"box": [2, 5, 7, 9, 12, 10], "x": 15, "y": 0, "z": 15}, "text": "A baia de 2,5\""}, {"detail": "Recebe um disco NVMe.", "number": 3, "part": {"box": [2, 4, 11, 14, 6, 15], "x": 15, "y": 0, "z": 15}, "text": "A gaveta M.2"}, {"detail": "Recebe um pen drive USB.", "number": 4, "part": {"box": [11, 1, 15, 14, 3, 16], "x": 15, "y": 0, "z": 15}, "text": "A porta USB"}, {"number": 5, "part": {"x": 15, "y": 0, "z": 14}, "text": "O Cabo Periférico"}, {"number": 6, "part": {"x": 12, "y": 0, "z": 14}, "text": "O computador"}], "blocks": [{"state": "jsc:personal_computer[facing=south]", "x": 12, "y": 0, "z": 14}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,4144,0,0,0,0,0]}", "state": "jscore:cable", "x": 13, "y": 0, "z": 14}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,48,0,0,0,0,0]}", "state": "jscore:cable", "x": 14, "y": 0, "z": 14}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,2072,0,0,0,0,0]}", "state": "jscore:cable", "x": 15, "y": 0, "z": 14}, {"data": "{LinkedOwner:3298534940672L,MediaSlot:{Size:1,Items:[{Slot:0,id:\"jsc:usb_flash_drive\",count:1}]},Bays:{Size:3,Items:[{Slot:0,id:\"jsc:disk_hdd_500g\",count:1},{Slot:1,id:\"jsc:disk_ssd_500g\",count:1},{Slot:2,id:\"jsc:disk_nvme_500g\",count:1}]}}", "state": "jsc:dock_station[facing=south,loaded=true]", "x": 15, "y": 0, "z": 15}], "caption": "Uma Dock Station ligada a um Computador Pessoal, com um disco em cada uma das três baias e um pen drive na porta. Arraste a cena para ver a parte de trás.", "height": 120, "view": {"zoom": 1.35}}
```

> [!DEFINE] Baia
> Um lugar da dock que recebe um disco, de um tamanho só.

A dock tem três degraus, com uma baia em cada um. O disco rígido e o SSD ficam em pé nos encaixes deles, e o NVMe deitado embaixo da tampa transparente do degrau da frente, então dá para ver de longe o que está nela. Quando você coloca a dock, a frente dela, com a porta, vira para você, e o cabo encaixa no meio da parte de trás. Cabo de energia ela não usa.

Table: As baias e a porta

| Lugar | O que recebe | O que está escrito na dock |
| --- | --- | --- |
| Baia do degrau de trás | Um disco rígido (HDD) | 3.5 |
| Baia do degrau do meio | Um SSD | 2.5 |
| Baia do degrau da frente | Um disco NVMe (Non-Volatile Memory Express) | M.2 |
| Porta, na frente | Um pen drive USB | nada |

A frente também conta o que o computador está vendo. Em cima de cada tamanho aparece a letra que o computador deu àquele disco, com um traço embaixo: verde com o disco lá parado, e piscando enquanto o computador lê ou grava nele. A luzinha na ponta de cada degrau faz a mesma coisa. Já a luz azul, à direita, fica acesa enquanto a dock estiver ligada a um computador. Se esse computador estiver desligado, a janela da dock avisa do lado do nome dele, "desligado", e os discos esperam.

Em cada baia vai um disco, do tamanho dela, e ele precisa ser da era da dock, a Standard, ou de uma mais antiga. Além de discos e pen drives, mais nada entra nela: disquetes, CDs e companhia vão nas unidades deles ([](jsc:drives)).

## Colocando e tirando

1. Clique na dock com um disco na mão, e ele vai para a baia do tamanho dele.
2. Clique na dock com um pen drive na mão, e ele vai para a porta USB.
3. Clique num disco, ou no pen drive, com a mão vazia, e é ele que sai. Quando você olha para um deles, aparece um contorno em volta.
4. Agache e clique com a mão vazia para tirar tudo, uma coisa de cada vez: primeiro o pen drive, depois os discos, da frente para trás.
5. Clique em qualquer outro ponto da dock com a mão vazia para abrir a janela dela.

O instalador de um sistema pode estar num pen drive na dock, então dá para instalar um sistema a partir dela ([](jsc:installing)).

## A janela

A janela mostra o que tem em cada baia e na porta, e você também pode colocar e tirar os discos por ali.

Table: As partes da janela

| Parte | O que mostra |
| --- | --- |
| Linha de ligação | "Ligada a um computador" quando a dock está ligada a um, e "Nenhum computador ligado" quando não está. |
| Linhas das baias | Cada baia, vazia ou com o disco dela e quanto dele está usado. |
| Linha da porta | A porta USB, vazia ou com o pen drive. |
| Letras | A letra de unidade que o computador deu a cada disco e ao pen drive. |

> [!DEFINE] Letra de unidade
> O nome curto que o computador dá a uma unidade ou a um disco na dock, para os programas encontrarem ele, como o C: de sempre.

Para o computador, cada disco na dock é uma unidade externa, que ele pode abrir e em que pode copiar arquivos. Isso só vale enquanto a dock estiver ligada a ele.

## Como fazer

A Dock Station é montada na Bancada de Eletrônica Standard, ou na de uma era mais nova ([](jsc:electronics_workbench)).

```recipes
type: jsc:standard_electronics
making: jsc:dock_station
```

## Se algo der errado

> [!PROBLEM] Essa gaveta já tem um disco - clique nele com a mão vazia para tirar.
> Em cada baia vai um disco só. Tire antes o que já está lá.

> [!PROBLEM] A dock diz "Não está ligada a um computador" ou "Nenhum computador ligado".
> Ligue a dock a um computador com um cabo periférico ([](jsc:peripheral_cables)).

> [!PROBLEM] Esta estação de dock não consegue ler esse disco.
> Disquete, CD, DVD e Blu-ray não vão na dock. Use uma unidade que leia esse formato ([](jsc:drives)).

> [!PROBLEM] Você clica na dock com algo na mão e ela só abre a janela.
> O que você está segurando não é um disco nem um pen drive, então para a dock foi um clique comum.

> [!PROBLEM] Novo demais para esta Dock Station: uma dock Standard aceita discos da sua era ou mais antigos.
> O disco é da Advanced ou da Exa. Coloque ele num computador da era dele.

> [!SEE] jsc:drives, jsc:disks, jsc:installing
