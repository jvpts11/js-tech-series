---
section: disks_and_partitions
order: 31
icon: jsc:disk_vaultis_trench_20m
---
# Dois sistemas num disco

Um computador pode ter dois sistemas instalados, por exemplo, um Frames e um Linux, cada um numa partição do mesmo disco ([](jsc:partitions)), e você escolhe qual deles inicia. Se você tiver dois discos, dá até menos trabalho: é só instalar um sistema em cada um.

O instalador de cada sistema pergunta onde ele deve ficar, do jeito que o de verdade perguntava, e consegue colocar um sistema ao lado de outro no mesmo disco ({{table}}).

Table: Como cada instalador pergunta

| Instalador | O que ele pergunta |
| --- | --- |
| Frames XP | Mostra uma lista das partições e do espaço livre, em modo texto, e depois pergunta como formatar a que você escolher. |
| Frames 7 a 12 | Mostra uma tabela das partições, com Novo, Excluir, Formatar e Estender embaixo. |
| Ubuntu, Linux Mint | Se é para instalar ao lado do outro sistema: uma divisória diminui a partição dele, e você move ela com as setas. |
| NixOS, CachyOS | Se é para instalar ao lado do outro sistema, ou apagar o disco. |
| Debian, Fedora | Mostra cada disco com as partições dele, e onde o sistema vai ficar. |
| FreeBSD | Auto (ZFS), com um espelho num segundo disco se você quiser, ou Automático (UFS). |
| ChromoOS Flex | Qual disco apagar, porque ele usa o disco inteiro. |
| Arch Linux, Gentoo | Nada: quem cria as partições é você, no prompt ([](jsc:partitioning_with_fdisk)). |
| MC-NET | Nada: ele mesmo escolhe o disco. |
| Todos os outros | Qual disco. Se estiver vazio, ele usa o disco inteiro. Se já tiver um sistema, você escolhe entre apagar esse sistema e ficar ao lado dele, no espaço livre. |

Numa máquina com UEFI, o instalador primeiro cria a partição EFI, se o disco ainda não tiver uma. No Linux, nos BSD e no UNIX ele também cria uma partição de swap do tamanho da memória, se tiver espaço ([](jsc:swap)).

## Escolhendo qual sistema inicia

Com dois sistemas na máquina, alguém precisa perguntar qual deles vai iniciar. O menu do GRUB, que vem com o Linux, lista todos os outros sistemas, e da Standard em diante ele mostra os Frames como "Gerenciador de Inicialização do Frames", que fica na partição EFI. O Midsoft Boot Manager lista cada Frames com a partição dele. Já o FreeBSD, o OpenBSD e o UNIX não perguntam nada sobre outros sistemas. Seja qual for o caso, o menu de inicialização do firmware, que você abre com [[F12]] quando a máquina liga, tem uma linha para cada sistema de cada partição ([](jsc:boot_menu)).

Na Vintage ninguém pergunta nada: o disco inicia pela partição ativa e pronto. Para iniciar o outro sistema, torne a partição dele a ativa, com a opção 2 do FDISK no MC-DOS ou do fdisk no UNIX.

1. Instale o primeiro sistema ([](jsc:installing)) e deixe espaço livre no disco, ou deixe para o segundo instalador diminuir o primeiro.
2. Inicie o segundo instalador e escolha o espaço livre, ou a opção de instalar ao lado. Nunca escolha apagar o disco, porque isso apaga o primeiro sistema com tudo o que ele tem.
3. Quando a cópia acabar, reinicie. Escolha o sistema no menu de inicialização ou, na Vintage, mude a partição ativa.

Se um dos dois for um Frames, o Frames Resource Kit mostra o caminho em detalhes ([](jsc:two_systems)).

## Se algo der errado

> [!PROBLEM] O instalador diz que não há espaço.
> Libere espaço no disco antes, diminuindo um volume com uma ferramenta de disco.

> [!PROBLEM] Um disco MBR recusa uma partição nova.
> Ele já tem quatro, que é o máximo. Exclua uma, ou use um disco GPT.

> [!SEE] jsc:disk_tools_of_each_system, jsc:partitions
