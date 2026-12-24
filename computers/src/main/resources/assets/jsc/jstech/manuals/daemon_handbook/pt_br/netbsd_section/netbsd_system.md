---
section: netbsd_section
order: 390
---
# O pkgsrc, o swap e a área de trabalho do NetBSD

O NetBSD é o BSD que roda em quase tudo: x86, 68k, PowerPC, SPARC, ARM ou Itanic. Por isso ele é o sistema daquela máquina esquisita para a qual ninguém mais faz nada, e também de uma antiga, porque pede pouco: 1.024 MB de disco e 8 MB de memória, em hardware Legacy ou mais novo. Quem faz é a Flagstaff Foundation. A mesma mídia serve para todas as máquinas, e o instalador descobre sozinho em qual está.

Ele abre num prompt de texto, com o shell sh. Para instalar, você precisa do CD dele, que consegue como o de qualquer outro sistema ([](jsc:installing)).

1. Inicie o computador pelo CD.
2. Escolha "a: Instalar o NetBSD no disco rígido" com as setas e aperte [[Enter]].
3. Escolha o disco, e "b: Sim" quando ele perguntar "Vamos continuar?". Ele apaga tudo que está nesse disco.
4. Digite o hostname da máquina, espere a cópia, tire o CD e reinicie.

## Programas pelo pkgsrc

O NetBSD compila os programas a partir do código, com o pkgsrc, a árvore de receitas que fica em /usr/pkgsrc. A árvore e o código vêm do Mirror da rede, que precisa ter os pacotes do NetBSD ([](jsc:mirror)).

1. Na primeira vez, digite cvs checkout pkgsrc, que monta a árvore em /usr/pkgsrc. Depois disso, o cvs update atualiza ela.
2. Entre na pasta do programa, como em cd /usr/pkgsrc/editors/vim.
3. Digite make install e espere compilar. O make daqui funciona como o do FreeBSD ([](jsc:ports_build)).

> [!DEFINE] pkgsrc
> A árvore de receitas do NetBSD, uma por programa, que compila o programa nesta máquina.

```command
id: jsc:command/netbsd/cvs
```

## A área de trabalho

A área de trabalho do próprio NetBSD é o X com o gerenciador de janelas CTWM, e é minúscula: 4 MB de disco. Compile como qualquer programa, em /usr/pkgsrc/x11/ctwm, e digite reboot. Ela tem quatro espaços de trabalho, com as caixinhas deles no canto de cima, na esquerda, uma lista das janelas abertas no canto da direita, e um menu que abre com o botão direito no fundo vazio. KDE Plasma, GNOME, Cinnamon e CDE também rodam no NetBSD ([](jsc:desktops)).

> [!DEFINE] CTWM
> O gerenciador de janelas que o X do NetBSD abre, com os espaços de trabalho, o gerenciador de ícones e os programas do próprio X: xterm, xedit, xcalc e xman.

## Swap

O swapctl -l lista cada área de swap da máquina, com quanto dela está em uso, e o swapctl -s dá o total ([](jsc:swap)).

```command
id: jsc:command/netbsd/swapctl
```

## O firewall

O firewall do NetBSD é o IPFilter. O ipf -f carrega as regras de um arquivo, como o /etc/ipf.conf, e o ipfstat -io mostra as que estão valendo, o que pode entrar e o que pode sair ([](jsc:firewalls)).

```command
id: jsc:command/netbsd/ipf
```

```command
id: jsc:command/netbsd/ipfstat
```

## Se algo der errado

> [!PROBLEM] O cvs não acha nenhum Mirror.
> O computador não está numa rede com um Mirror ligado. Coloque ele em uma ([](jsc:mirror)).

> [!PROBLEM] O make diz que não tem nenhum alvo para compilar.
> Você não está na pasta de um programa. Entre nela primeiro, em /usr/pkgsrc.

> [!PROBLEM] Você digitou pkg ou apt, e o comando não existe.
> O NetBSD não tem nenhum dos dois: ele compila os programas com o pkgsrc.

> [!SEE] jsc:ports_build, jsc:install_a_desktop, jsc:the_systems
