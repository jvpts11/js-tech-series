---
section: arch_finish
order: 317
icon: jsc:cd_rom
---
# Como instalar pacotes com o pacman

De dentro do sistema novo, o pacman -S já deixa programas instalados para quando ele iniciar. Os pacotes grub e efibootmgr estão no CD. Qualquer outro vem de um Mirror ([](jsc:mirror)), então a rede precisa ter um. Cada programa instalado assim é um pacote, com os arquivos dele e a lista do que ele precisa.

Este passo é opcional: tudo isso também dá para instalar depois, com o sistema já rodando.

Digite pacman -S, um espaço e o nome dos programas que você quer. O nome é o do comando do programa, e ele tem que estar no Mirror e rodar em Linux. Para uma área de trabalho, por exemplo, é kde-plasma, gnome ou cde.

1. Confira se você está dentro do sistema novo.
2. Digite pacman -S e os nomes, como em pacman -S kde-plasma.
3. Quando ele perguntar, digite Y ou aperte [[Enter]] para instalar, ou n para desistir.

Antes de mudar qualquer coisa, o pacman pergunta "Continuar com a instalação? [Y/n]". Se a resposta começar com n, ele para e nada é instalado. Com qualquer outra, até uma vazia, ele segue.

```session
{"lines": [{"prompt": "[root@archiso /]# ", "text": "pacman -S efibootmgr", "typed": true}, {"text": ":: Proceed with installation? [Y/n]"}], "look": "jsc:guide/terminal/zsh", "title": "Arch Linux"}
```

Cada programa que você pede fica anotado, e está no sistema novo quando a instalação termina. O pacote grub também é o que o bootloader precisa ([](jsc:arch_bootloader)). Já um serviço, que é um programa que roda em segundo plano, não dá para colocar aqui: instale depois, com o sistema rodando.

## O pacman no sistema instalado

Depois que o Arch Linux inicia pelo seu disco, o pacman continua sendo o gerenciador de pacotes dele. Aí o pacman -S instala na hora, e ele também sabe procurar, listar, atualizar e remover. Para procurar, instalar e atualizar, ele precisa do Mirror. Para listar e remover, basta o que já está no computador.

Table: O que o pacman faz no sistema instalado

| O que digitar | O que faz |
| --- | --- |
| `pacman -S <pacote>` | Instala o pacote do Mirror. |
| `pacman -Ss [termo]` | Procura no Mirror os pacotes que têm esse termo no nome. |
| `pacman -Q` | Lista os pacotes instalados neste computador. |
| `pacman -Sy` | Lê de novo as listas do Mirror. |
| `pacman -Syu` | Atualiza todos os pacotes instalados para a versão que o Mirror tem. |
| `pacman -R <pacote>` | Remove o pacote. |
| `pacman -Qu` | Lista os pacotes instalados que têm uma versão mais nova no Mirror, com a versão que você tem e a nova. |

```command
id: jsc:command/linux/pacman
```

## Se algo der errado

> [!PROBLEM] Aparece "erro: alvo não encontrado:" e o nome que você digitou.
> O Mirror não tem um programa com esse nome para Linux, esta máquina não consegue rodar ele, ou ele é um serviço. Confira se o nome está certo, e veja os programas do Mirror ([](jsc:programs)).

> [!PROBLEM] Aparece "erro: nenhum alvo especificado (use -h para ajuda)".
> Você digitou só opções, sem nenhum nome. Coloque o nome de um programa depois do -S.

> [!PROBLEM] Aparece "erro: nenhuma operação especificada (use -h para ajuda)".
> O comando precisa de -S e do nome de um programa. Digite pacman -S, um espaço e o nome.

> [!PROBLEM] Aparece "erro: você não pode realizar esta operação a menos que seja root no novo", e depois "sistema (arch-chroot /mnt primeiro)".
> Você está na mídia ao vivo. Entre antes, com arch-chroot /mnt ([](jsc:arch_chroot)).

> [!PROBLEM] Aparece "erro: falha ao obter o arquivo 'extra.db' de mirror://network : Não foi possível resolver o host: network".
> O programa não está no CD, e este computador não alcança um Mirror. Termine a instalação sem ele, e instale quando o computador estiver em uma rede com um Mirror ([](jsc:mirror)).

> [!SEE] jsc:programs
