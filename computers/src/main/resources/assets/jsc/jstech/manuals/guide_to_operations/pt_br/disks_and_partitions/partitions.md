---
section: disks_and_partitions
order: 29
icon: jsc:disk_vaultis_trench_20m
---
# Partições e sistemas de arquivos

Dá para dividir um disco em pedaços, chamados partições. Cada partição tem o sistema de arquivos dela, e para o computador funciona como se fosse um disco à parte: o Frames dá uma letra de unidade para ela, o Linux dá um nome como /dev/sdb1, e a rede guarda itens nela como em qualquer disco.

Você não é obrigado a dividir nada: um disco que ninguém dividiu conta como uma partição só, do tamanho dele, e na hora de instalar um sistema o instalador faz a divisão sozinho. Vale a pena fazer na mão para separar os seus arquivos do sistema, para colocar dois sistemas no mesmo disco ([](jsc:two_systems_on_a_disk)) ou para usar um sistema de arquivos que guarda snapshots. As ferramentas de cada sistema têm uma página só delas ([](jsc:disk_tools_of_each_system)). São elas, e os instaladores, que gravam no disco a tabela com a lista das partições.

> [!DEFINE] Tabela de partições
> A lista, no começo do disco, que diz onde cada partição começa e onde termina.

A {{table}} mostra os dois tipos de tabela.

Table: Os dois tipos de tabela

| Tabela | Usada em | Quanto cabe nela |
| --- | --- | --- |
| Master Boot Record (MBR) | Da Vintage à Transition | No máximo quatro partições, nos primeiros 2 TB do disco. Uma delas é a ativa, que é por onde a máquina inicia. |
| GUID Partition Table (GPT) | Standard em diante | Até 128 partições, no disco inteiro. |

As máquinas da Standard em diante iniciam por UEFI, e ele procura os sistemas numa partição própria, a partição EFI: 512 MB em FAT32, que todo instalador cria primeiro num disco GPT vazio. Ela guarda só o necessário para os sistemas iniciarem, e nunca aparece como um volume.

> [!DEFINE] Partição EFI
> A partição pequena, em FAT32, por onde uma máquina com UEFI inicia os sistemas dela.

## Sistemas de arquivos

O sistema de arquivos é o jeito como os dados ficam organizados numa partição, e é escolhido quando ela é formatada. Cada sistema só lê os que conhece, e uma máquina só cria os da era dela ou de uma mais antiga.

A {{table}} mostra os sistemas de arquivos.

Table: Os sistemas de arquivos

| Sistema de arquivos | Desde | Quem lê | Mudar o tamanho |
| --- | --- | --- | --- |
| `FAT12, FAT16` | Vintage | Todos os sistemas | Só desmontado |
| `FAT32` | Legacy | Todos os sistemas | Só desmontado |
| `NTFS` | Legacy | Frames; Linux, da Transition em diante | Aumenta e diminui em uso |
| `exFAT` | Transition | Frames; Linux, da Advanced em diante | Só desmontado |
| `ext2, ext3` | Legacy | Linux | Aumenta em uso; diminui só desmontado |
| `ext4` | Transition | Linux | Aumenta em uso; diminui só desmontado |
| `XFS` | Transition | Linux | Só aumenta |
| `btrfs` | Standard | Linux | Aumenta e diminui em uso |
| `UFS` | Vintage | UNIX, FreeBSD, OpenBSD, NetBSD, Solarix, PK-UX | Só desmontado |
| `ZFS` | Transition | FreeBSD, Solarix | Só aumenta |
| `VxFS` | Legacy | PK-UX | Aumenta em uso; diminui só desmontado |
| `HFS` | Vintage | Sistemas da Quince | Só desmontado |
| `HFS+` | Legacy | Sistemas da Quince | Só desmontado |
| `HFS+ (Journaled)` | Transition | Sistemas da Quince | Só desmontado |
| `APFS` | Advanced | Sistemas da Quince | Só desmontado |

Desmontado quer dizer que nenhum sistema está usando aquela partição na hora. Uma partição FAT12 tem no máximo 32 MB, uma FAT16 tem no máximo 2 GB, e um arquivo em FAT tem no máximo 4 GB. O btrfs e o ZFS guardam snapshots ([](jsc:snapshots)), e o ZFS também consegue manter o mesmo pool em dois discos ([](jsc:zfs_mirrors)). Já uma partição de swap não tem sistema de arquivos nenhum: é para lá que vai o que não coube na memória ([](jsc:swap)).

## Se algo der errado

> [!PROBLEM] Uma partição não aparece como unidade.
> O sistema que está rodando não lê o sistema de arquivos dela. Formate com um que ele leia, lembrando que isso apaga o que tem nela. O FAT32 todos leem.

> [!PROBLEM] A ferramenta não cria o sistema de arquivos que você escolheu.
> Ele é de uma era mais nova que a máquina.

> [!SEE] jsc:disks, jsc:disk_tools_of_each_system, jsc:local_storage
