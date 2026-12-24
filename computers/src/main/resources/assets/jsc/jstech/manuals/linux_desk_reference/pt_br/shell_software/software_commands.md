---
section: shell_software
order: 259
---
# Instalando e removendo programas

Um sistema Unix vem com os comandos dele e pouca coisa além disso, então a primeira coisa que você faz num é colocar programas. Existem dois jeitos. Um gerenciador de pacotes traz um pacote pelo nome, a partir do Mirror, o serviço da rede que guarda todos ([](jsc:mirror)). Já o install instala um programa a partir do disco dele, numa unidade, sem precisar de rede.

Qual usar depende do que você tem. Se a sua rede tem um Mirror, use o gerenciador de pacotes. Se você só tem o disco, achado numa construção abandonada ou comprado de um Programador, use o install ([](jsc:programs)).

## Pelo nome, a partir do Mirror

Cada sistema já vem com o gerenciador de pacotes dele, que só funciona nele. A {{table}} mostra cada um e o que digitar.

Table: Os gerenciadores de pacotes

| Sistema | Gerenciador | Os verbos dele |
| --- | --- | --- |
| Ubuntu, Debian, Linux Mint e ChromoOS | `apt` | install, remove, search, list, update e upgrade |
| Fedora | `dnf` | Os mesmos do apt, e check-update |
| Arch Linux e CachyOS | `pacman` | \-S para instalar, -R para remover, -Ss para procurar, -Q para listar, -Syu para atualizar |
| Gentoo | `emerge` | O nome para instalar, --unmerge para remover, --search, --sync e --update @world |
| NixOS | `nix-env` | \-iA para instalar, -e para remover, -qa para procurar, -q para listar, -u para atualizar |
| FreeBSD | `pkg` | install, delete, search, info, update e upgrade |
| OpenBSD | `pkg_add` | O nome para instalar, pkg_delete para remover, pkg_info para listar, pkg_add -u para atualizar |
| Quince OS X em diante | `keg` | install, uninstall, search, list, outdated e upgrade |
| UNIX System V | `none` | Este sistema não tem gerenciador de pacotes: os programas vêm nos discos deles |

Então apt install vim traz o Vim para um computador com Ubuntu, e apt remove vim tira ele de lá. Cada gerenciador tem a sua página: o apt e o dnf, no Guia de Referência do Linux ([](jsc:apt), [](jsc:dnf)), o pacman ([](jsc:arch_pacman_in_system)), o pkg ([](jsc:pkg)) e o pkg_add ([](jsc:openbsd_packages)).

## A partir de um disco

1. Coloque o disco de instalação do programa numa unidade ligada ao computador.
2. Digite install e o nome do programa, como install screenfetch. A resposta diz que ele está configurando o programa.
3. Quando terminar, digite programs e veja se o seu está na lista.

O store lista todos os programas que existem, um por linha, com o que digitar para instalar cada um. A lista é a mesma em qualquer computador, então um programa que está nela ainda pode recusar o seu, e nesse caso o install diz por quê.

```command
id: jsc:command/linux/install
```

```command
id: jsc:command/linux/store
```

```command
id: jsc:command/linux/programs
```

## Removendo um programa

Nestes sistemas, quem remove é o gerenciador de pacotes, mesmo que o programa tenha vindo de um disco: o comando uninstall não existe aqui, porque é do DOS. Numa área de trabalho, a página Programas das Configurações também remove. Se você não sabe de onde veio um comando, digite which, e ele diz se foi o sistema ou um pacote que colocou ele ali ([](jsc:system_commands)).

## Dois programas que mostram o sistema

O screenfetch mostra um resumo do sistema ao lado do logo dele, com linhas como SO, Kernel, Tempo ativo, Pacotes e Shell. Como qualquer programa, ele precisa ser instalado antes.

> [!DEFINE] screenfetch
> Um programa que mostra o logo do seu sistema ao lado de um resumo da máquina: o sistema, o kernel, o tempo ativo, os pacotes e o shell.

```command
id: jsc:command/linux/screenfetch
```

Os sistemas mais novos, como o NixOS, o Linux Mint e o CachyOS, também já vêm com o fetch, sem instalar nada. Ele toma o terminal inteiro e fica girando o logo do seu sistema em três dimensões, sombreado com caracteres, ao lado do mesmo tipo de resumo. Qualquer tecla devolve o terminal.

> [!DEFINE] fetch
> Um programa dos sistemas da era Transition em diante que gira o logo do sistema em três dimensões ao lado de um resumo da máquina, até você apertar uma tecla.

```command
id: jsc:command/linux/fetch
```

## Se algo der errado

> [!PROBLEM] O install diz "programa inexistente".
> Ele não conhece esse nome. O store lista todos.

> [!PROBLEM] O install diz que o programa precisa do disco de instalação em uma unidade conectada.
> Coloque o disco numa unidade ligada ao computador e digite install de novo. Se a sua rede tem um Mirror, o gerenciador de pacotes não precisa de disco.

> [!PROBLEM] Um comando de pacotes diz que não foi possível resolver mirror.
> Coloque o computador numa rede que tenha um Mirror ([](jsc:mirror)).

> [!PROBLEM] Um comando de pacotes diz que não foi possível localizar o pacote.
> O Mirror não tem ele, ou o nome é outro. Procure com o próprio gerenciador, como em apt search vim.

> [!PROBLEM] O shell diz que não encontrou o screenfetch.
> Instale o screenfetch primeiro, e depois digite o nome dele de novo.

> [!SEE] jsc:programs, jsc:mirror, jsc:apt, jsc:dnf, jsc:arch_pacman_in_system, jsc:pkg
