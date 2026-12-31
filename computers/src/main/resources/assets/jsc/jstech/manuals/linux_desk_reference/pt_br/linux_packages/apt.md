---
section: linux_packages
order: 291
---
# apt, verbo por verbo

O apt é o gerenciador de pacotes do Ubuntu, do Debian, do Linux Mint e do ChromoOS: é com ele que você instala, remove e atualiza programas pelo nome. Digite apt, um verbo, como install, e o nome do programa, e ele busca no Mirror da rede ([](jsc:mirror_and_packages)). No Fedora esse comando não existe, e quem faz o trabalho é o dnf ([](jsc:dnf)).

Dá para pedir vários pacotes numa linha só, como em apt install vim emacs, e ele instala um depois do outro. Se um dos nomes não existir, o apt avisa e não instala nenhum. Ele também ignora palavras que começam com hífen, então apt install -y vim instala o vim normalmente.

Table: Os verbos do apt

| Comando | O que faz |
| --- | --- |
| `apt install <pacote>` | Procura o pacote no Mirror e instala. |
| `apt remove <pacote>` | Remove um pacote instalado. purge e erase fazem o mesmo. |
| `apt search [termo]` | Lista os pacotes do Mirror que têm o termo no nome ou na descrição. Os que você já tem aparecem marcados. |
| `apt list` | Lista os pacotes instalados, com o nome e a descrição. |
| `apt update` | Lê as listas de pacotes do Mirror. Não instala nada. |
| `apt upgrade` | Atualiza os pacotes instalados para as versões do Mirror. full-upgrade e dist-upgrade fazem o mesmo. |
| `apt list --upgradable` | Lista os pacotes que têm versão nova no Mirror, com a versão que você tem. Não instala nada. |

```command
id: jsc:command/linux/apt
```

## Instalando um programa

1. Digite apt search e uma palavra do nome do programa, e aperte ENTER.
2. Ache o nome do comando na primeira coluna da lista.
3. Digite apt install e esse nome, e aperte ENTER.
4. Espere a barra de progresso encher.

Pronto: digite o nome do programa no prompt, ou abra ele pelo menu se você tem uma área de trabalho.

Antes da barra, a instalação escreve estas linhas, nesta ordem ({{table}}).

Table: O que o apt escreve numa instalação

| Linha | O que significa |
| --- | --- |
| `Lendo listas de pacotes... Pronto` | Ele leu as listas de pacotes. |
| `Construindo árvore de dependências... Pronto` | Ele viu quais outros pacotes o programa precisa. |
| `Os NOVOS pacotes a seguir serão instalados:` | O nome do programa vem na linha seguinte. |
| `É preciso baixar <MB> MB de arquivos.` | O tamanho do download. |
| `Get:1 <endereço do Mirror> stable/main <pacote> <versão> [<MB> MB]` | O download a partir do Mirror. |

Para remover, ele escreve as mesmas duas primeiras linhas, e depois "Os pacotes a seguir serão REMOVIDOS:" e "Depois desta operação, <MB> MB de espaço em disco será liberado."

## O que está instalado aqui, com o dpkg

Por baixo do apt está o dpkg, que guarda a lista do que foi instalado neste computador. Ele não baixa nada, então funciona até sem rede.

Table: O que o dpkg responde

| Comando | O que ele faz |
| --- | --- |
| `dpkg -l [padrão]` | Lista os pacotes instalados, com as versões. Um padrão como gn\* lista só os que combinam. |
| `dpkg -s <pacote>` | Conta sobre um pacote: a versão, o tamanho e o que ele é. |
| `dpkg -L <pacote>` | Lista os arquivos de um pacote. |
| `dpkg -S <arquivo>` | Diz com qual pacote um arquivo veio. |
| `dpkg -r <pacote>` | Remove um pacote, como o apt remove. |
| `dpkg --print-architecture` | Mostra para qual arquitetura são os pacotes daqui, como amd64 ou arm64. |

```command
id: jsc:command/linux/dpkg
```

## Se algo der errado

> [!PROBLEM] bash: apt: comando não encontrado
> Esse sistema usa outro gerenciador. No Fedora é o dnf ([](jsc:dnf)), no Arch e no CachyOS o pacman, no Gentoo o emerge e no NixOS o nix-env.

> [!PROBLEM] E: não foi possível resolver mirror:// - conecte este computador a uma rede com um Mirror
> O computador não está numa rede com um Mirror ligado. Veja como resolver em [](jsc:mirror_and_packages).

> [!PROBLEM] E: não foi possível localizar o pacote <nome>
> O nome está errado, ou o Mirror ainda não tem esse programa. Procure com apt search. Se não aparecer, leve para o Mirror o disco em que ele vem.

> [!PROBLEM] E: <nome>: requisitos não atendidos (hardware ou espaço livre em disco)
> Falta espaço no disco, ou uma peça que o programa pede. Libere espaço, ou use um disco maior.

> [!PROBLEM] E: cinnamon precisa de hardware Standard ou posterior
> O computador é mais antigo que o programa. Use um computador Standard, ou instale o KDE Plasma ou o GNOME.

> [!PROBLEM] <nome> já é a versão mais recente
> Você não precisa fazer nada. Para atualizar tudo que está instalado, use apt upgrade.

> [!PROBLEM] Este computador ainda está configurando <nome>.
> Ele faz uma instalação por vez. Espere a primeira terminar.

> [!PROBLEM] <nome> não está instalado.
> Não tem nada com esse nome para remover. Veja o que está instalado com apt list.

> [!SEE] jsc:dnf, jsc:mirror_and_packages, jsc:what_is_missing
