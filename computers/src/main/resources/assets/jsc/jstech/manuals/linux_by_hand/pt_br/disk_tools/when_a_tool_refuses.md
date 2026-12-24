---
section: disk_tools
order: 308
---
# O que cada erro de disco quer dizer

Quase toda mensagem começa com o nome da ferramenta, como fdisk, mkfs.ext4 ou mount. Quando uma delas barrar você, procure a mensagem da {{table}} até a {{table:+4}}. Se a mensagem é uma frase comum, como O dispositivo não contém uma tabela de partições reconhecida, ela costuma ser só um aviso.

O lsblk nunca recusa nada: ele sempre mostra a tabela dele.

A {{table}} mostra as mensagens do fdisk:

Table: As mensagens do fdisk

| Mensagem | O que quer dizer, e o que fazer |
| --- | --- |
| `fdisk: uso incorreto` | Faltou o disco: digite fdisk /dev/sda. |
| `fdisk: não foi possível abrir /dev/sda2: Arquivo ou diretório inexistente` | O computador não tem um disco com esse nome: use o nome de um disco do lsblk, e não o de uma partição. |
| `O dispositivo não contém uma tabela de partições reconhecida.` | É só um aviso: o disco ainda não tem partições. Digite g para criar uma GPT. |
| `Nenhuma partição foi definida ainda!` | O t e o d precisam de uma partição: crie uma antes, com n. |
| `Nenhum setor livre disponível.` | O disco está cheio, uma partição anterior ficou com o resto, ou já existem 128 partições: apague a última com d. |
| `Valor fora do intervalo.` | O tamanho ou o número não cabe no disco, ou tem casa decimal: use um tamanho menor e inteiro, ou um número da lista. |
| `Falha ao interpretar o tipo de partição 'swap'.` | Esse tipo não existe: digite 1 para EFI System, 20 para Linux filesystem, ou L para ver a lista. |
| `x: comando desconhecido` | A letra x não é um comando do editor: digite m para ver quais existem. |
| `Tipo da partição 'Linux filesystem' alterado para 'EFI System'.` | Deu certo, não precisa fazer nada. |

Quando o mkfs.ext4 recusa, a mensagem é uma destas:

Table: As mensagens do mkfs.ext4

| Mensagem | O que quer dizer, e o que fazer |
| --- | --- |
| `Uso: mkfs.ext4 /dev/<dispositivo>` | Faltou a partição: diga uma, como /dev/sda2. |
| `mke2fs: Arquivo ou diretório inexistente ao tentar determinar o tamanho do sistema de arquivos` | A partição ainda não existe: crie ela no fdisk, ou confira o número. |
| `mke2fs: sda1 é a partição EFI System.` | Você digitou a partição de sistema EFI: use mkfs.fat -F 32 nela, e o mkfs.ext4 em outra. |
| `/dev/sda contém uma tabela de partições gpt.` | Você digitou o disco inteiro, e ele já está dividido: use uma partição, como sda2. |
| `/dev/sda2 está montado; não vou criar um sistema de arquivos aqui!` | Essa partição já é a raiz, e já tem o seu sistema de arquivos: siga para o próximo passo. |

O mkfs.fat tem as dele:

Table: As mensagens do mkfs.fat

| Mensagem | O que quer dizer, e o que fazer |
| --- | --- |
| `Uso: mkfs.fat -F 32 /dev/<partição>` | Faltou a partição: diga uma, como /dev/sda1. |
| `mkfs.fat: não foi possível abrir sda1: Arquivo ou diretório inexistente` | A partição não existe: crie ela no fdisk, ou confira o número. |
| `mkfs.fat: sda1 não é uma partição EFI System.` | O tipo dela ainda não é EFI System: abra o fdisk, digite t 1 uefi e depois w, e tente de novo. |
| `mkfs.fat: /dev/sda1 contém um sistema de arquivos montado.` | Ela já está formatada e montada: siga para o próximo passo. |

E o mount recusa com estas, quase sempre porque uma pasta ou uma partição ainda não está pronta:

Table: As mensagens do mount

| Mensagem | O que quer dizer, e o que fazer |
| --- | --- |
| `mount: uso incorreto` | Faltou uma parte: diga a partição e a pasta. |
| `mount: opção não reconhecida '--rbind/sys'` | Faltou um espaço depois da opção, ou ela não existe: confira a linha. |
| `mount: /mnt/boot: o ponto de montagem não existe.` | A raiz ainda não foi montada: monte ela antes. |
| `mount: /mnt/data: o ponto de montagem não existe.` | Essa pasta não serve para montar um disco: use /mnt ou /mnt/gentoo, ou a pasta boot, boot/efi ou efi dentro dela. |
| `mount: /mnt/boot: tipo de sistema de arquivos errado em /dev/sda1.` | A partição de sistema EFI não está em FAT: rode mkfs.fat -F 32 nela antes. |
| `mount: /mnt: tipo de sistema de arquivos errado, opção inválida, superbloco inválido em /dev/sda2.` | Essa partição não tem um ext4: rode mkfs.ext4 nela antes. |
| `mount: /mnt: /dev/sdb1 já montado ou ponto de montagem ocupado.` | O sistema base está em outra partição, que é a raiz: continue com ela. |

Quando um mount ou um bind dá certo, ele não responde nada. O silêncio é a resposta boa.

## Se algo der errado

> [!PROBLEM] A mesma mensagem volta depois que você arrumou alguma coisa.
> Digite lsblk e compare o nome que você digitou com o que aparece lá. O nome vem do slot em que o disco está.

> [!PROBLEM] A mensagem não está nestas tabelas.
> Veja o nome da ferramenta no começo dela, leia a tabela dessa ferramenta e confira o nome no lsblk. As mensagens do próprio shell estão explicadas junto com os comandos dele ([](jsc:medium_shell)).

> [!SEE] jsc:seeing_the_disks, jsc:partitioning_with_fdisk, jsc:mounting
