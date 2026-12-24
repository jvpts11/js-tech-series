---
section: gentoo_install
order: 318
icon: jsc:usb_flash_drive
---
# Como o Gentoo é instalado

O Gentoo não tem um instalador que faça o trabalho por você. A mídia dele abre um shell com um passo a passo, e é você quem digita tudo, usando as ferramentas de verdade. O caminho geral, que vale para qualquer sistema, está em [Instalando um sistema](jsc:installing).

O que você ganha no fim é um sistema montado na sua própria máquina, a partir do código-fonte. Uma base pequena já vem pronta no CD, só para você ter com o que trabalhar. O kernel, o bootloader e todo programa que você colocar são compilados do código, então a instalação demora. Pelo menos quem decide quantas compilações rodam ao mesmo tempo é você ([](jsc:make_conf)).

> [!DEFINE] Compilar
> Transformar o código-fonte, que é o texto que um programador escreve, em um programa que o computador consegue rodar.

> [!DEFINE] Kernel
> O programa central do sistema operacional. Ele controla o hardware e roda os outros programas.

O Gentoo é um Linux da era Legacy, e ocupa 4.096 MB do disco depois de instalado. O gerenciador de pacotes dele é o Portage, que instala os programas compilando eles.

> [!DEFINE] Portage
> O gerenciador de pacotes do Gentoo. Ele lê receitas de compilação e compila cada programa do código-fonte.

O passo a passo é o arquivo /root/install.txt, na própria mídia, e está sempre em inglês. Para ler, digite less /root/install.txt e aperte [[Enter]]. A tabela dos passos diz qual página deste livro explica cada um ([](jsc:the_walkthrough)).

Um passo demorado segura o terminal até acabar. Se quiser parar no meio, aperte [[Ctrl]]+[[C]] ([](jsc:medium_shell)).

No passo a passo, os passos com asterisco são aqueles sem os quais o sistema não inicia. Quem decide se os outros também são cobrados é a configuração install_by_hand.gentoo_every_step, que vem desligada.

Table: O que é cobrado de você

| Configuração | O que é cobrado |
| --- | --- |
| `false` | Só os passos com asterisco (é o padrão). |
| `true` | Também os bind mounts, um perfil, a atualização do @world, o link do kernel e um nome para a máquina. |

Tudo de que a base é feita está no CD, então dá para instalar o Gentoo sem rede nenhuma, até no primeiro [Mainframe](jsc:mainframes) de uma rede. As áreas de trabalho, os outros programas e as versões mais novas vêm de um [Mirror](jsc:mirror), durante a instalação ou depois dela.

O sistema novo é construído em /mnt/gentoo. Um arquivo que você escreve em outro lugar, como na /root, é da mídia: ele ajuda enquanto você instala, mas não vai para o sistema novo.

## Se algo der errado

> [!PROBLEM] Um arquivo que você escreveu não está no sistema instalado.
> O sistema instalado recebe as configurações que a instalação pede, e não todo arquivo que você digitou ([](jsc:what_the_hand_files_do)). Escreva o arquivo de novo com o sistema já rodando.

> [!PROBLEM] Todos os passos sumiram, e a mídia começou do zero.
> O CD saiu da unidade, você escolheu ele de novo na lista do firmware, ou saiu do mundo no meio da primeira instalação de um computador novo ([](jsc:installing_by_hand)). Em qualquer um desses casos, começa outra instalação. Se você só desligou o computador, basta ligar de novo, e ela continua.

> [!PROBLEM] Você travou, e não sabe qual é o próximo passo.
> Cada recusa diz qual passo está faltando. Faça esse passo e tente de novo.

> [!SEE] jsc:installing, jsc:the_systems
