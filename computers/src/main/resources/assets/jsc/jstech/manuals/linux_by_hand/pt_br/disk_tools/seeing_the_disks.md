---
section: disk_tools
order: 304
---
# Como ver os discos (lsblk)

Antes de mexer em um disco, olhe o que você tem. O lsblk mostra em uma tabela só todos os discos do computador, e as partições que você já criou neles. Ele responde na hora e não muda nada, então pode usar à vontade.

Ele ajuda em três momentos: para achar o seu disco, depois de dividir ele e depois de montar, para conferir se cada passo fez o que você queria. É só digitar lsblk, sem nada depois.

Table: As colunas do lsblk

| Coluna | O que ela diz |
| --- | --- |
| `NAME` | O nome do dispositivo, como sda para um disco, ou sda2 para a segunda partição dele. |
| `MAJ:MIN` | Dois números que o kernel usa para não confundir os dispositivos. Pode ignorar. |
| `RM` | Se o dispositivo é removível. Aqui todas as linhas mostram 0. |
| `SIZE` | O tamanho: 512M são 512 megabytes, e 1G é 1 gigabyte. |
| `RO` | É 1 quando o dispositivo só pode ser lido. A mídia ao vivo é assim, e os seus discos não. |
| `TYPE` | disk é um disco inteiro, part é uma partição, e loop é a mídia ao vivo. |
| `MOUNTPOINTS` | Onde o dispositivo está montado. Fica vazio quando ele não está. |

Nos tamanhos, M é megabyte, G é gigabyte e T é terabyte. A casa decimal só aparece quando precisa, e com ponto, não com vírgula: 512M, 1G, 1.5G, 4T.

## Como ler os nomes

O nome de um disco vem do slot em que ele está, e não de quantos discos você tem. O primeiro slot é o sda, o segundo é o sdb, e assim vai. Um slot vazio também gasta a letra dele, então um disco sozinho no terceiro slot é o sdc. Primeiro contam os slots do próprio computador, e depois a baia da frente do gabinete ([](jsc:case_front)).

Um disco NVMe tem outro tipo de nome. O primeiro é o nvme0n1, o segundo é o nvme1n1, e a partição leva um p antes do número: nvme0n1p1, nvme0n1p2. Onde uma página deste manual disser sda1, digite nvme0n1p1 se o seu disco for desses.

Veja o nome no lsblk e use exatamente ele em todos os comandos seguintes, porque o seu disco pode não ser o sda. Se você tem mais de um, dá para saber qual é qual pelo tamanho.

## Um disco com partições

Uma partição é um pedaço do disco com o seu próprio sistema de arquivos. O lsblk mostra as partições embaixo do disco delas: todas começam com uma barra em pé e um traço, menos a última, que começa com um acento grave e um traço. Um disco que você ainda não dividiu não tem nenhuma linha dessas. O mesmo vale para um disco que já tem outro sistema: ele continua lá, inteiro, só que a mídia lista apenas as partições que você cria por ela.

```session
{"lines": [{"prompt": "root@archiso ~ # ", "text": "lsblk", "typed": true}, {"text": "NAME      MAJ:MIN RM   SIZE RO TYPE MOUNTPOINTS"}, {"text": "loop0     7:0      0  1.1G  1 loop /run/archiso/airootfs"}, {"text": "sda       8:0      0     1G  0 disk"}, {"text": "|-sda1    8:1      0   512M  0 part /mnt/boot"}, {"text": "`-sda2    8:2      0   512M  0 part /mnt"}], "look": "jsc:guide/terminal/bash", "title": "Arch"}
```

Neste exemplo o disco é o sda, de 1G, dividido em duas partições. Quem cria elas é o fdisk, que está na próxima página. A coluna MOUNTPOINTS mostra onde o sistema novo está preso: o sda2 é o sistema de arquivos raiz, montado em /mnt, e o sda1 está montado em /mnt/boot. Já a linha loop0 é a mídia ao vivo de onde você está trabalhando. Ela só pode ser lida, e não é um disco para instalar nada. Repare que este disco é pequeno para caber na página, e o seu precisa de mais espaço ([](jsc:what_you_need)).

> [!DEFINE] Dispositivo
> Um disco ou uma partição que o sistema consegue ler e gravar, com o nome que o lsblk mostra.

> [!DEFINE] Tabela de partições
> A lista que fica no começo do disco e diz onde cada partição começa e termina.

> [!DEFINE] Sistema de arquivos
> O jeito de uma partição guardar arquivos: uma tabela com os nomes, as pastas e os dados. Cada partição tem o seu, e a ferramenta mkfs cria um vazio.

> [!DEFINE] Montar
> Prender um sistema de arquivos a uma pasta, para que os arquivos dele apareçam dentro dela.

> [!DEFINE] Ponto de montagem
> A pasta onde um sistema de arquivos está montado.

> [!DEFINE] Sistema de arquivos raiz
> O sistema de arquivos onde fica o sistema novo inteiro. Para ele, é a pasta mais alta de todas, a /.

## Se algo der errado

> [!PROBLEM] O seu disco não aparece no lsblk.
> Só conta um disco que esteja em um slot de disco do computador, ou na baia hot-swap dele. Coloque o disco lá e digite lsblk de novo.

> [!PROBLEM] O disco tem um nome diferente do que você esperava.
> A letra vem do slot em que o disco está. Use o nome que o lsblk mostra em todos os comandos seguintes.

> [!PROBLEM] As partições que você criou não aparecem.
> Você saiu do fdisk sem gravar. Abra ele de novo, crie as partições e saia com w ([](jsc:partitioning_with_fdisk)).

> [!SEE] jsc:disks, jsc:case_front, jsc:server_racks
