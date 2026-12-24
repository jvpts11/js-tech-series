---
section: starting_a_computer
order: 6
icon: jsc:floppy_disk
---
# O Menu de Inicialização e o gerenciador de inicialização

Entre o botão de energia e o seu sistema podem aparecer dois menus diferentes. O Menu de Inicialização é do firmware, e inicia um disco ou uma mídia só desta vez: é o que você usa para rodar um instalador ou para iniciar por outro disco uma única vez. Já o gerenciador de inicialização é do sistema, e serve para escolher entre os sistemas que estão nos seus discos.

## O Menu de Inicialização

Aperte [[F12]] enquanto o autoteste roda ([](jsc:turning_on)), e o Menu de Inicialização mostra todos os discos e mídias que podem iniciar o computador. A {{table}} mostra as teclas dele.

Table: As teclas do Menu de Inicialização

| Tecla | O que faz |
| --- | --- |
| `Cima e Baixo` | Escolhem uma linha da lista. |
| `Enter` | Inicia pela linha escolhida. |
| Qualquer outra | Fecha o menu, e o computador inicia como sempre. |

```text
{"text": "O título da tela é Menu de Inicialização. Nas máquinas com a BIOS azul aparece \"Menu de Inicialização  (somente nesta inicialização)\"."}
```

O computador não guarda essa escolha, então na próxima vez ele volta a seguir a ordem de inicialização ([](jsc:firmware)). Para mudar a ordem de vez, use o Setup ([](jsc:setup_utility)).

## Os gerenciadores de inicialização

Alguns sistemas têm um menu próprio, que aparece antes de eles começarem: no Linux é o GRUB, e o FreeBSD tem o carregador dele. O Midsoft Boot Manager, do Frames, só aparece quando o computador tem mais de um sistema para escolher ([](jsc:two_systems)).

Se você não fizer nada, ele conta 5 segundos e inicia sozinho a linha destacada. Aperte qualquer tecla para parar a contagem e escolher com calma, ou [[Enter]] para iniciar na hora. O GRUB ainda tem uma linha que leva ao Setup do firmware, a Configurações de Firmware.

A ajuda da tela diz: "Use as teclas Cima e Baixo para selecionar qual entrada será destacada. Pressione Enter para inicializar a entrada selecionada."

Num servidor, a opção boot.show_boot_menu decide se as máquinas param no gerenciador toda vez que ligam. Ela vem ligada. Se você desligar, o sistema escolhido inicia direto. A opção fica no arquivo jscomputers-server.toml.

> [!DEFINE] Gerenciador de inicialização
> O menu do próprio sistema, que aparece antes de ele começar. É nele que você escolhe qual dos sistemas de um disco vai iniciar.

```drawing jsc:boot_loader 97 O GRUB, um gerenciador de inicialização, com o Debian e o Frames XP para escolher.
{"system":"jsc:debian","beside":["jsc:frames_xp"]}
```

## Se algo der errado

> [!PROBLEM] O F12 não faz nada.
> O Menu de Inicialização só abre durante o autoteste, e só quando há algum disco ou mídia que possa iniciar o computador ([](jsc:no_bootable_device)).

> [!PROBLEM] O gerenciador inicia o sistema errado.
> Aperte Cima ou Baixo até destacar o sistema que você quer, e depois Enter. A primeira tecla que você apertar já para a contagem.

> [!PROBLEM] O computador para no gerenciador toda vez que liga.
> Desligue a opção boot.show_boot_menu no arquivo jscomputers-server.toml.

> [!SEE] jsc:two_systems, jsc:help_on_a_computer, jsc:firmware
