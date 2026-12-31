---
section: desktop_environments
order: 263
icon: jsc:monitor
---
# Instalando uma área de trabalho

Um sistema que abre no prompt passa a ter janelas quando você coloca uma área de trabalho nele. No Linux e nos BSDs tem dois jeitos de fazer isso: escolher uma durante a instalação do sistema, ou acrescentar depois, pelo terminal. Um Linux já traz as dele no próprio disco, então o primeiro jeito não precisa de rede. Nos outros casos ela vem do Mirror, o servidor de pacotes da rede ([](jsc:mirror)).

O Mirror responde quando o computador está numa rede que tem um, seja por cabo de dados ou por wi-fi. Ele só oferece as áreas de trabalho que tem guardadas, e o disco de um sistema leva todas as daquele sistema para lá ([](jsc:mirror_servers)). Qual escolher, e o que cada uma pede, está na página delas ([](jsc:desktops)).

## Durante a instalação do sistema

Os instaladores do Ubuntu, do Debian, do Fedora, do FreeBSD, do NixOS e do CachyOS têm uma página para isso. Os Linux oferecem as que vêm no disco deles; o FreeBSD oferece as do Mirror, e pula a página quando nenhum responde. Gentoo, Arch Linux e UNIX System V não têm essa página.

1. Se for o FreeBSD, ligue o computador a uma rede com um Mirror.
2. Abra o instalador do sistema.
3. Na página da área de trabalho, escolha uma, ou só o terminal.
4. Deixe o instalador terminar. A área de trabalho entra como uma etapa separada.
5. Reinicie o computador para ela abrir.

## Depois da instalação

Com o sistema já rodando, você coloca uma pelo terminal: digite o comando de instalar do gerenciador de pacotes, e o nome dela ([](jsc:software_commands)).

A {{table}} mostra como é em cada um.

Table: Como instalar em cada gerenciador

| Gerenciador de pacotes | Sistemas | O que digitar |
| --- | --- | --- |
| apt | Debian, Ubuntu, Linux Mint | `apt install <nome>` |
| dnf | Fedora | `dnf install <nome>` |
| pacman | Arch Linux, CachyOS | `pacman -S <nome>` |
| emerge | Gentoo | `emerge <nome>` |
| nix-env | NixOS | `nix-env -iA nixos.<nome>` |
| pkg | FreeBSD | `pkg install <nome>` |
| pkg_add | OpenBSD | `pkg_add <nome>` |

O nome é um destes: kde-plasma, gnome, cinnamon ou cde. O id também serve, como kde_plasma, e maiúscula ou minúscula tanto faz.

Quando acabar, digite reboot, e ela abre junto com o computador. No OpenBSD ainda falta um passo ([](jsc:openbsd_desktop)).

O Gentoo compila a área de trabalho a partir do código, ali mesmo no terminal, e o prompt só volta quando ele termina.

É a era do computador que define quais você pode usar: KDE Plasma, GNOME e CDE da Legacy em diante, e Cinnamon da Standard em diante. Num computador Vintage não entra nenhuma.

O UNIX System V instala os programas a partir de mídias e não tem gerenciador de pacotes. A única área de trabalho dele, o CDE, vem num disco próprio ([](jsc:cde_on_system_v)).

Deu certo quando o computador abre com janelas e um painel, em vez do prompt. Ele não sumiu: está no terminal da área de trabalho.

## Se algo der errado

> [!PROBLEM] O instalador não oferece nenhuma área de trabalho.
> O instalador veio pela rede, de um Mirror que não tem nenhuma para este sistema, ou este é um FreeBSD e nenhum Mirror responde. Instale o Linux pelo disco, envie o disco do sistema para o Mirror, ou coloque uma depois da instalação.

> [!PROBLEM] não foi possível resolver mirror:// - conecte este computador a uma rede com um Mirror
> Ligue o computador a uma rede com um Mirror e tente de novo.

> [!PROBLEM] O gerenciador de pacotes diz "não foi possível localizar o pacote" e o nome.
> O nome está errado, ou o Mirror ainda não tem essa. Os nomes são kde-plasma, gnome, cinnamon e cde. Envie o disco do seu sistema para o Mirror, que as áreas de trabalho vão junto.

> [!PROBLEM] cinnamon precisa de hardware Standard ou posterior
> O computador é mais antigo que ela. Use um dessa era ou mais novo.

> [!PROBLEM] requisitos não atendidos (hardware ou espaço livre em disco)
> Falta espaço no disco, ou o hardware não basta. Libere espaço e tente de novo.

> [!PROBLEM] este computador não pode armazenar programas instalados
> Ele não tem disco para guardar programas. Coloque um.

> [!PROBLEM] A mensagem "Este computador ainda está configurando" e o nome de uma área de trabalho.
> Outra instalação ainda está rodando. Espere ela terminar.

> [!PROBLEM] Instalação cancelada. Nada foi instalado.
> A instalação parou no meio, então nada mudou. Repita os passos acima.

> [!PROBLEM] O gerenciador de pacotes diz "<nome> já é a versão mais recente".
> Ela já está instalada. Reinicie o computador, porque ela só abre na próxima inicialização.

> [!SEE] jsc:desktops, jsc:the_systems, jsc:installing, jsc:mirror
