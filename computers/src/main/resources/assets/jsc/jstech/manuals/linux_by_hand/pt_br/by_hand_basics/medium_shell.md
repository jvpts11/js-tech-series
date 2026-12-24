---
section: by_hand_basics
order: 303
---
# Os comandos da mídia e o Ctrl+C

O shell da mídia conhece uma lista fechada de comandos. Quase todos são as ferramentas de verdade da instalação, com o nome que elas têm. Alguns, como help, exit e reboot, são da própria mídia.

Se você digitar uma palavra que ele não conhece, a recusa vem do jeito do shell daquele sistema: o bash no Gentoo, o zsh no Arch Linux. Cada sistema tem os seus comandos, então um comando que é só do outro também é recusado.

A {{table}} mostra os comandos que os dois têm:

Table: Comandos dos dois sistemas

| Grupo | Comandos |
| --- | --- |
| Arquivos e pastas | `ls, du, cat, less, more, cd, echo, nano, mkdir` |
| Discos | `lsblk, blkid, fdisk, mkfs, mkfs.ext4, mkfs.fat, mkfs.vfat, mount, umount` |
| Entrar no sistema novo | `chroot` |
| Configurações | `source, export, env-update, hwclock, hostname` |
| Bootloader | `grub-install, grub-mkconfig` |
| Da própria mídia | `help, clear, exit, reboot` |

E cada um tem os seus, que o outro recusa:

Table: Comandos de um sistema só

| Sistema | Comandos dele |
| --- | --- |
| Arch Linux | `pacstrap, genfstab, pacman, mkinitcpio, arch-chroot` |
| Gentoo | `wget, tar, emerge-webrsync, emerge, eselect, genkernel, make` |

Muitos desses comandos não dizem nada quando dão certo, como os de verdade: é o caso de mount, umount, cd, mkdir, source, export e env-update. Se o prompt voltou sem mensagem nenhuma, deu certo.

O prompt mostra onde você está. Fora do sistema novo ele traz o nome da mídia, e dentro dele muda, como na tabela. O que vem antes do # é a pasta atual. Você começa em ~, que é a pasta do root, a /root, e entra no sistema novo pela /, que é a pasta mais alta dele.

Table: O prompt

| Sistema | Fora do sistema novo | Dentro do sistema novo |
| --- | --- | --- |
| Arch Linux | `root@archiso ~ #` | `[root@archiso /]#` |
| Gentoo | `livecd ~ #` | `(chroot) livecd / #` |

O ls lista os nomes que estão em uma pasta. Com ls -l, cada nome ganha uma linha, com o tamanho, e o total aparece em cima. O du diz quanto uma pasta ocupa, uma linha para cada pasta dentro dela, e o du -s dá só o total. Os dois aceitam -h, que mostra os tamanhos em K, M e G em vez de blocos, e as letras podem ir juntas: ls -lh.

O [[Tab]] também completa o que você está digitando aqui ([](jsc:shell_prompt)): um comando da mídia, um arquivo ou uma pasta, um disco depois de fdisk e uma partição depois de mkfs.ext4.

Você pode colocar vários comandos na mesma linha, como os guias que a gente acha por aí costumam fazer. Com && entre dois, o segundo só roda se o primeiro deu certo. Com um ponto e vírgula, ele roda de qualquer jeito. Se um dos comandos demora, a linha espera ele terminar e continua dali, mesmo que você feche o mundo e abra de novo. Só o nano, e o reboot depois de um comando demorado, precisam de uma linha só para eles.

Pipes este shell não tem. Já > e >> funcionam depois de echo, lsblk, blkid e genfstab: com > a resposta do comando substitui o que está no arquivo, e com >> ela vai para o fim dele.

## Como entrar e sair do sistema novo

Para entrar no sistema novo, use o chroot, que os dois sistemas têm, ou o arch-chroot, que é só do Arch Linux. Lá dentro, os comandos e os arquivos são os do sistema novo. Para sair, digite exit, e você volta para a pasta /root da mídia. Se você já estiver fora, o exit só escreve logout.

## Como editar um arquivo com o nano

O nano é o editor de texto da mídia. Digite nano, um espaço e o nome do arquivo. Se ele ainda não existe, é criado quando você salvar. Você anda pelo texto com as setas, e as duas linhas no pé da tela lembram os comandos: ali, ^ quer dizer [[Ctrl]] e M- quer dizer [[Alt]].

Table: As teclas do nano que você vai usar

| Tecla | O que faz |
| --- | --- |
| `Ctrl+O` | Salva. O nano pergunta "Nome do arquivo para gravar:", e o Enter mantém o nome. |
| `Ctrl+X` | Sai. Se o arquivo mudou, o nano pergunta "Salvar buffer modificado?": Y e depois Enter salvam, e N descarta a mudança. |
| `Ctrl+K` | Recorta a linha em que você está. |
| `Ctrl+U` | Cola o que você recortou. |
| `Ctrl+W` | Procura um texto. |
| `Alt+U` | Desfaz a última mudança. |

## O editor de partições

O fdisk abre um editor de partições que toma o terminal inteiro. Cada comando dele é uma letra, às vezes com um valor depois, digitada sozinha na linha e seguida de [[Enter]]. O capítulo [Os discos](jsc:preparing_disks) mostra uma sessão completa.

A {{table}} mostra os comandos dele.

Table: Comandos do editor de partições

| Comando | O que faz |
| --- | --- |
| `m` | Mostra a ajuda do editor. Digitar help dá no mesmo. |
| `g` | Cria uma tabela de partições nova e vazia (GUID Partition Table, GPT). |
| `p` | Mostra a tabela como ela está agora. |
| `n` | Cria uma partição. Com n 512M, ela já nasce com 512 MB. |
| `t` | Muda o tipo de uma partição: t 1 uefi marca a partição 1 para a UEFI. |
| `d` | Apaga uma partição. |
| `w` | Grava a tabela no disco. É o único comando que mexe no disco. |
| `q` | Sai sem gravar, e tudo o que você digitou desde que abriu o editor se perde. |

## Ctrl+C

Aperte [[Ctrl]]+[[C]] para parar a ferramenta que está rodando. O prompt volta, e o que ela não terminou fica sem fazer.

O que você digita enquanto uma ferramenta roda não se perde. Cada linha que você termina com [[Enter]] entra em uma fila, de até 16 linhas, e roda na ordem quando o prompt voltar. Se você apertar [[Ctrl]]+[[C]], a fila é descartada junto com a ferramenta.

Sem nenhuma ferramenta rodando, [[Ctrl]]+[[C]] não faz nada. As que demoram são pacstrap, pacman, mkinitcpio, emerge, emerge-webrsync, genkernel, make, wget, tar, grub-install, grub-mkconfig, fdisk e as mkfs. O que elas escrevem vai aparecendo enquanto rodam.

> [!WARNING] No fdisk, [[Ctrl]]+[[C]] descarta tudo o que você digitou desde que abriu o editor, igual ao q. Só o w grava no disco.

## Se algo der errado

> [!PROBLEM] bash: pacstrap: comando não encontrado (Gentoo), ou zsh: comando não encontrado: wget (Arch Linux).
> Essa palavra não é um comando do seu sistema. Confira na {{table:-4}}: o pacstrap é do Arch Linux, e o wget é do Gentoo.

> [!PROBLEM] O shell da mídia de instalação não tem pipes: digite um comando por linha.
> A linha tem um |. Digite cada comando na sua própria linha.

> [!PROBLEM] emerge: comando não encontrado, e a mensagem diz que o gerenciador de pacotes é do sistema novo.
> Entre primeiro no sistema novo, com chroot /mnt/gentoo /bin/bash, e digite o emerge lá ([o capítulo Gentoo](jsc:gentoo)).

> [!PROBLEM] mkinitcpio: comando não encontrado, e a mensagem diz que ele é do sistema novo.
> Entre primeiro no sistema novo, com arch-chroot /mnt, e digite o mkinitcpio lá ([o capítulo Arch](jsc:arch)).

> [!PROBLEM] grub-install: comando não encontrado, e a mensagem diz que ele é do sistema novo.
> Entre primeiro no sistema novo, e digite o comando de novo.

> [!PROBLEM] chroot: não foi possível mudar o diretório raiz para '/mnt': Arquivo ou diretório inexistente
> A pasta que você digitou não é a do sistema novo. No Gentoo, digite chroot /mnt/gentoo /bin/bash. No Arch Linux, arch-chroot /mnt.

> [!PROBLEM] chroot: falha ao executar o comando '/bin/bash': Arquivo ou diretório inexistente
> O sistema base ainda não foi instalado, ou o disco dele não está montado. Monte a raiz ([](jsc:mounting)) e instale a base, com o pacstrap no Arch Linux ou descompactando o stage 3 no Gentoo.

> [!PROBLEM] fdisk: não foi possível abrir /dev/sdc: Arquivo ou diretório inexistente
> Esse disco não existe. Digite lsblk para ver os discos que o shell enxerga.

> [!PROBLEM] nano: /mnt/gentoo é um diretório
> O nano abre arquivos, e não pastas. Digite o nome de um arquivo depois de nano.

> [!SEE] jsc:installing, jsc:firmware_for_install
