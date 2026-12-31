---
section: one_file
order: 302
---
# Instalando o NixOS à mão

O NixOS vem em dois discos. Um abre uma área de trabalho com um instalador, como o do Linux Mint ([](jsc:nixos_and_cachyos)). O outro abre num terminal, e é você quem divide o disco e escreve o arquivo da máquina. Os dois chegam no mesmo lugar.

Você precisa do disco que abre no terminal, de um computador da era Transition ou mais novo e, se quiser programas que não vêm no disco, de uma rede com um Mirror ([](jsc:installing)).

Esta página é para um computador da era Standard ou mais novo. Aqui o disco se chama sda, mas num computador com NVMe escreva nvme0n1, e nvme0n1p1 para a primeira partição. O comando lsblk mostra os nomes.

## O disco

1. Digite parted /dev/sda -- mklabel gpt e aperte [[Enter]]. O disco ganha uma tabela vazia, e tudo que tinha nele se perde.
2. Digite parted /dev/sda -- mkpart ESP fat32 1MB 512MB, para a partição que o firmware lê.
3. Digite parted /dev/sda -- mkpart root ext4 512MB 100%, para o sistema.
4. Digite parted /dev/sda -- set 1 esp on.
5. Digite mkfs.fat -F 32 -n boot /dev/sda1.
6. Digite mkfs.ext4 -L nixos /dev/sda2.

O nome depois do -n e do -L é uma etiqueta, e é por ela que você monta as partições:

1. Digite mount /dev/disk/by-label/nixos /mnt.
2. Digite mount --mkdir /dev/disk/by-label/boot /mnt/boot.

## O arquivo

1. Digite nixos-generate-config --root /mnt e aperte [[Enter]]. Ele escreve os dois arquivos do sistema novo.
2. Digite nano /mnt/etc/nixos/configuration.nix e aperte [[Enter]].
3. Mude o nome do computador e tire o # das linhas que quiser. A página do arquivo explica o que cada uma faz ([](jsc:nixos_configuration)).
4. Aperte [[Ctrl+O]], [[Enter]] e [[Ctrl+X]].

## O sistema

1. Digite nixos-install e aperte [[Enter]]. Ele lê o arquivo, busca os programas e grava o sistema.
2. Digite reboot, aperte [[Enter]] e tire o disco.

Deu certo quando o computador liga com o nome que você deu. Essa máquina é a geração 1.

> [!NOTE]
> A qualquer momento, digite nixos-help para abrir a página do arquivo.

## Se algo der errado

> [!PROBLEM] O nixos-install diz que /mnt não está montado.
> Monte primeiro a partição do sistema em /mnt, e depois a de boot em /mnt/boot.

> [!PROBLEM] O nixos-install diz que não existe configuration.nix.
> Digite nixos-generate-config --root /mnt depois de montar as partições.

> [!PROBLEM] O nixos-install diz que acabou o espaço.
> A partição do sistema é pequena para o que o arquivo pede. Aumente ela, ou tire programas do arquivo.

> [!PROBLEM] Ao reiniciar, aparece que o NixOS ainda não está instalado no disco.
> O nixos-install parou no meio. Leia a última coisa que ele disse, corrija e digite de novo.

> [!SEE] jsc:nixos_configuration, jsc:own_partitions
