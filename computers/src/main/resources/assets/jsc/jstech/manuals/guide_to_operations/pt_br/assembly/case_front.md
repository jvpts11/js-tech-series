---
section: assembly
order: 16
icon: jsc:internal_cd_drive
covers_family: jsc:case_front
---
# A frente do gabinete

A frente de um Computador Pessoal, de um Computador de Crafting ou de um Computador de Gerenciamento de Cluster tem partes em que você pode clicar: o botão de energia, as baias das unidades e, da Transition em diante, as portas USB. É por ali que você dá ao computador os discos, os pendrives e até um disco rígido, sem precisar abrir o gabinete.

Cada uma dessas partes responde ao clique do seu jeito. Se o clique cair em qualquer outro ponto do gabinete, o que abre é a tela de montagem, e com um clique agachado a tampa lateral sai ou volta para o lugar.

```scene
{"balloons": [{"detail": "Clique nele para ligar ou desligar o computador.", "number": 1, "part": {"box": [12, 9, 15, 14, 12, 16], "x": 15, "y": 0, "z": 15}, "text": "Botão de energia"}, {"detail": "A primeira fica acesa enquanto o computador funciona, e a segunda pisca quando ele usa o disco.", "number": 2, "part": {"box": [9, 10, 15, 12, 12, 16], "x": 15, "y": 0, "z": 15}, "text": "Luzes de energia e de disco"}, {"detail": "O botão de ejetar abre e fecha a bandeja.", "number": 3, "part": {"box": [3, 13, 14, 13, 15, 16], "x": 15, "y": 0, "z": 15}, "text": "A Unidade de DVD Interna"}, {"detail": "Com a bandeja aberta, clique com um disco na mão para colocar ele nela. Para tirar, clique agachado.", "number": 4, "part": {"box": [4, 12, 14, 12, 13, 16], "x": 15, "y": 0, "z": 15}, "text": "A bandeja e seu disco"}, {"detail": "Para tirar o pendrive, clique na porta agachado.", "number": 5, "part": {"box": [1, 11, 15, 5, 13, 16], "x": 15, "y": 0, "z": 15}, "text": "Um pendrive"}, {"detail": "Clique nela com um pendrive na mão para conectar.", "number": 6, "part": {"box": [1, 9, 15, 5, 10, 16], "x": 15, "y": 0, "z": 15}, "text": "Uma porta USB livre"}], "blocks": [{"data": "{Hardware:{Size:15,Items:[{Slot:0,id:\"jsc:motherboard_atx_standard_lga1150\",count:1},{Slot:1,id:\"jsc:cpu_integra_centro_c5_4690k\",count:1},{Slot:2,id:\"jsc:ram_ddr3_8192\",count:1},{Slot:3,id:\"jsc:ram_ddr3_8192\",count:1},{Slot:6,id:\"jsc:gpu_vertex_gtx_970\",count:1},{Slot:10,id:\"jsc:psu_650g\",count:1},{Slot:11,id:\"jsc:disk_hdd_4t\",count:1},{Slot:12,id:\"jsc:disk_nvme_500g\",count:1},{Slot:13,id:\"jsc:internal_dvd_drive\",count:1}]},Front:{Size:4,Items:[{Slot:0,id:\"jsc:dvd_rom\",count:1},{Slot:2,id:\"jsc:usb_flash_drive\",count:1}]},Bay0TrayOpen:1b,Lamps:3}", "state": "jsc:personal_computer[facing=south]", "x": 15, "y": 0, "z": 15}], "caption": "A frente de um Computador Pessoal Standard: o botão de energia e suas duas luzes, uma unidade de DVD com a bandeja para fora e um pendrive numa porta USB. Arraste para ver o gabinete de lado.", "height": 130, "view": {"pitch": 15.0, "yaw": -20.0, "zoom": 1.4}}
```

Quando alguma coisa está para fora, como uma bandeja aberta ou um pendrive numa porta, basta mirar nela para o clique ir para ela. Já o botão de energia fica no alto da frente, e liga e desliga o computador com qualquer item na mão. Ele faz a mesma coisa que o ENERGIA da tela de montagem.

> [!DEFINE] Peça saliente
> Uma peça que fica para fora da frente do gabinete e recebe os próprios cliques.

Table: A frente do gabinete de cada era

| Era | Baias de 5,25 polegadas | Portas USB na frente |
| --- | --- | --- |
| Vintage | 1 baia | 0 portas USB |
| Legacy | 2 baias | 0 portas USB |
| Transition | 2 baias | 2 portas USB |
| Standard | 1 baia | 2 portas USB |
| Advanced, Exa e Singularity | 0 baias | 2 portas USB |

> [!DEFINE] Baia
> Um espaço na frente do gabinete para uma unidade de 5,25 polegadas.

O Computador Workstation tem as próprias baias, e no da Vintage são duas ([](jsc:workstation_computers)). E se o seu gabinete não tem baia nenhuma, tudo bem: uma unidade externa, ligada ao computador por cabo, lê os discos do mesmo jeito ([](jsc:drives)).

## O que vai numa baia

Uma baia vem vazia, e só serve para alguma coisa depois que você coloca uma peça nela. Existem quatro, uma por baia, e qualquer uma entra em qualquer baia, seja qual for a era do gabinete. Você monta essas peças na Bancada de Eletrônica da era delas ([](jsc:electronics_workbench)) e encaixa pela tela de montagem ([](jsc:assembly_screen)).

Table: As peças de uma baia

| Peça | Era | O que aceita |
| --- | --- | --- |
| Baia Hot-Swap de Disco | Vintage | Discos de armazenamento, pela frente |
| Unidade de CD Interna | Legacy | CDs |
| Unidade de DVD Interna | Transition | DVDs e CDs |
| Unidade de Blu-ray Interna | Advanced | Discos Blu-ray, DVDs e CDs |

As unidades internas funcionam igual às que ficam fora do gabinete ([as unidades](jsc:drives)). Para ler um disco, você deve:

1. Apertar o botão de ejetar na frente da unidade, e a bandeja sai.
2. Clicar na bandeja com o disco na mão, para colocar ele ali.
3. Apertar o botão de ejetar de novo, ou empurrar a bandeja com a mão vazia, para ela entrar. O computador só lê o disco com a bandeja fechada.

Para pegar o disco de volta, abra a bandeja e clique nela agachado.

Cada unidade só lê os discos que conhece: a de CD lê CDs, a de DVD lê DVDs e CDs, e a de Blu-ray lê os três.

> [!DEFINE] Bandeja
> A gaveta de uma unidade óptica, onde o disco vai apoiado.

## A Baia Hot-Swap de Disco

A Baia Hot-Swap de Disco recebe um disco de armazenamento pela frente do gabinete. Clique nela com o disco na mão para ele entrar, e com a mão vazia para tirar. Dá para fazer isso com o computador ligado ou desligado. O disco tem que ser da era do computador, ou de uma mais antiga ([](jsc:disks)).

> [!DEFINE] Hot-swap
> Uma peça que você pode tirar e colocar com o computador ligado.

Esse disco vale como qualquer outro do computador: ganha uma letra de unidade, pode receber um sistema, e o computador consegue iniciar por ele. Ele soma na capacidade e também no consumo de energia. A vantagem é que ele não ocupa nenhum slot de disco da placa-mãe, então mesmo com ela cheia ainda cabe mais um aqui.

## Portas USB

Para conectar um pendrive, que aqui é o Vaultis Pocket, clique numa porta com ele na mão. Para tirar, clique na porta agachado. O pendrive aparece como mais uma unidade do computador, e dá para instalar um sistema por ele ([Instalando um sistema](jsc:installing)). A porta também aceita a Vaultis Coldkey, que guarda as chaves de uma carteira de Teracoin ([](jsc:teracoin)).

## Se algo der errado

> [!PROBLEM] O disco não entra, e o jogo diz "A bandeja está fechada - aperte o botão de ejetar para abri-la."
> É só apertar o botão de ejetar, na frente da unidade, para a bandeja sair.

> [!PROBLEM] O jogo diz que a unidade não consegue ler esse disco.
> O disco não é do tipo daquela unidade. A de CD lê CDs, a de DVD lê DVDs e CDs, e a de Blu-ray lê os três, então use uma que leia o seu disco.

> [!PROBLEM] A bandeja não sai, e o jogo diz "A unidade está lendo - aguarde até terminar."
> O computador está usando o disco. Espere ele terminar.

> [!PROBLEM] O disco está na unidade, mas o computador não acha ele.
> A bandeja ainda está para fora. Empurre ela para dentro.

> [!PROBLEM] A unidade já tem um disco.
> Abra a bandeja com o botão de ejetar e clique nela agachado para tirar o disco.

> [!PROBLEM] A porta já tem um pendrive.
> Clique na porta agachado para tirar ele.

> [!PROBLEM] A baia já tem um disco.
> Clique na baia com a mão vazia para tirar o disco.

> [!PROBLEM] A baia hot-swap recusa um disco, e a mensagem diz que este computador não aceita esse disco.
> O disco é de uma era mais nova que a do computador. Use um da mesma era, ou de uma mais antiga.

> [!SEE] jsc:assembly_screen, jsc:drives, jsc:disks
