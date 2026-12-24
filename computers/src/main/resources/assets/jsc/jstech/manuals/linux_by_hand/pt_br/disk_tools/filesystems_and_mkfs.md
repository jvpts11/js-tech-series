---
section: disk_tools
order: 306
---
# Como dar um sistema de arquivos a uma partição

Uma partição é só um espaço vazio até ganhar um sistema de arquivos, que é quem decide como os arquivos são guardados. A raiz do sistema novo usa o ext4 (fourth extended file system), e a partição de sistema EFI usa o FAT (File Allocation Table).

Cada comando daqui cria um sistema de arquivos, e apaga o que você tinha colocado naquela partição antes. Então confira o nome antes de apertar [[Enter]].

Se o seu computador tem UEFI, digite os dois nesta ordem, com os nomes que o lsblk deu às suas partições:

1. Digite mkfs.fat -F 32 /dev/sda1 e aperte [[Enter]], para a partição de sistema EFI.
2. Digite mkfs.ext4 /dev/sda2 e aperte [[Enter]], para a raiz.

Se ele é mais antigo e tem BIOS, só existe a raiz, e ela é o disco inteiro: digite mkfs.ext4 /dev/sda ([](jsc:firmware_for_install)). Quando o prompt voltar, digite blkid. Ele lista os sistemas de arquivos que você criou, com o tipo e o UUID de cada um. O próximo passo é montar ([](jsc:mounting)).

## A raiz: mkfs.ext4

O ext4 é o sistema de arquivos onde os Linux guardam a raiz. Quem cria ele é o mkfs.ext4, com o nome da partição depois: mkfs.ext4 /dev/sda2. A forma mais longa, mkfs -t ext4 /dev/sda2, faz a mesma coisa.

Você pode criar um ext4 em mais de uma partição. A raiz vai ser a que você montar em /mnt, ou em /mnt/gentoo no Gentoo.

O tempo depende do disco. Um HD leva 140 ticks, que são 7 segundos. Um SSD leva 35 ticks, e um NVMe leva 24, que é o mínimo possível. São 20 ticks por segundo ([](jsc:units_and_ticks)).

Enquanto trabalha, a ferramenta mostra estas linhas, nesta ordem:

Table: O que o mkfs.ext4 mostra

| Linha | O que ela diz |
| --- | --- |
| `mke2fs 1.47.1 (20-May-2024)` | A versão do mke2fs, o programa que o mkfs.ext4 usa para criar o ext4. |
| `Criando sistema de arquivos com N blocos de 4k e M inodes` | Quantos blocos de 4 kibibytes (KiB) e quantos inodes ele tem, o que depende do tamanho. |
| `UUID do sistema de arquivos: e um identificador` | O identificador deste sistema de arquivos, um UUID (universally unique identifier), sempre o mesmo naquela partição. |
| `Cópias de segurança do superbloco armazenadas nos blocos:` | Só aparece se ele passar de 128 megabytes (MB): são os blocos que guardam cópias do cabeçalho. |
| `Alocando tabelas de grupo:` | Uma contagem, que acaba em pronto. |
| `Gravando tabelas de inodes:` | Uma contagem, que acaba em pronto. |
| `Criando journal (N blocos):` | Aparece quando ele tem journal, e depois vem pronto. |
| `Gravando superblocos e informações de contabilidade do sistema de arquivos:` | O último passo, uma contagem que acaba em pronto. |

## A partição de sistema EFI: mkfs.fat

Digite mkfs.fat -F 32 /dev/sda1, com o nome da sua partição de sistema EFI. A ferramenta nem confere o -F 32, mas digite ele mesmo assim, como na vida real. O mkfs.vfat é a mesma ferramenta com outro nome.

Ela espera um pouquinho e escreve uma linha só: "mkfs.fat 4.2 (2021-01-31)". São 17 ticks em um HD, e 8 em um SSD ou NVMe. A partição fica formatada, mas não montada: isso é com você, no próximo passo.

> [!DEFINE] ext4
> O sistema de arquivos do Linux que a raiz usa. Quem cria ele é o programa mke2fs.

> [!DEFINE] FAT
> O sistema de arquivos simples que o firmware lê na partição de sistema EFI. Também chamam ele de FAT32 ou vfat.

> [!DEFINE] Bloco
> A unidade em que o ext4 guarda os dados: 4 KiB, ou 4.096 bytes.

> [!DEFINE] Inode
> O registro de um arquivo ou de uma pasta, que diz o que ele é e onde estão os dados dele. A quantidade é decidida quando o sistema de arquivos é criado.

> [!DEFINE] Superbloco
> O cabeçalho de um sistema de arquivos, com o tamanho e a organização dele. As cópias de segurança são cópias desse cabeçalho.

> [!DEFINE] Journal
> Uma área pequena onde o ext4 anota cada mudança antes de fazer ela de verdade, para que uma queda não estrague o sistema de arquivos.

> [!DEFINE] UUID
> Um identificador único, um número comprido que é o nome de um sistema de arquivos. A tabela do sistema novo, /etc/fstab, pode chamar ele pelo UUID, e aí não importa o nome que o disco tenha.

## Se algo der errado

> [!PROBLEM] Uso: mkfs.ext4 /dev/<dispositivo>
> Faltou dizer a partição. Digite mkfs.ext4 /dev/sda2, com o nome que o lsblk mostra.

> [!PROBLEM] mke2fs: Arquivo ou diretório inexistente ao tentar determinar o tamanho do sistema de arquivos
> Essa partição ainda não existe. Crie ela no fdisk, ou confira o número no lsblk.

> [!PROBLEM] mke2fs: sda1 é a partição EFI System.
> É nela que vai o bootloader, então ela não pode ser ext4. Use mkfs.fat -F 32 /dev/sda1 nela, e o mkfs.ext4 na outra.

> [!PROBLEM] /dev/sda contém uma tabela de partições gpt.
> Você digitou o disco inteiro, e ele já está dividido. Use uma das partições, como /dev/sda2.

> [!PROBLEM] /dev/sda2 está montado; não vou criar um sistema de arquivos aqui!
> Essa partição já é a raiz do sistema novo, então já tem o seu sistema de arquivos. Se você quer recomeçar o sistema, nem precisa formatar: instale a base de novo, e tudo o que foi feito em cima da antiga é esquecido.

> [!PROBLEM] Uso: mkfs.fat -F 32 /dev/<partição>
> Faltou dizer a partição. Digite mkfs.fat -F 32 /dev/sda1, com o nome que o lsblk mostra.

> [!PROBLEM] mkfs.fat: não foi possível abrir sda1: Arquivo ou diretório inexistente
> Essa partição não existe. Crie ela no fdisk, ou confira o número no lsblk.

> [!PROBLEM] mkfs.fat: sda1 não é uma partição EFI System.
> Mude o tipo dela antes: abra fdisk /dev/sda, digite t 1 uefi e depois w. Então rode o mkfs.fat de novo.

> [!PROBLEM] mkfs.fat: /dev/sda1 contém um sistema de arquivos montado.
> Ela já está formatada e montada. Pode seguir para o próximo passo.

> [!SEE] jsc:firmware, jsc:disks, jsc:units_and_ticks
