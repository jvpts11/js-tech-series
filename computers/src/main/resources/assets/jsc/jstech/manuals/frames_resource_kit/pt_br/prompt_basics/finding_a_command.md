---
section: prompt_basics
order: 235
---
# Encontrando um comando

Você não precisa decorar os comandos: o próprio prompt lista todos eles, e cada um tem uma página que explica como digitar. Digite help, e aparece tudo que esta máquina tem. Digite help e um nome, como help dir, e você lê a página daquele comando. E se só lembra como o nome começa, digite as primeiras letras e aperte [[Tab]] para completar.

Table: Jeitos de ver os comandos

| Jeito | O que mostra |
| --- | --- |
| `help` | Os comandos desta máquina, um por linha, com para que cada um serve. O Frames escreve a lista ali mesmo; o MC-DOS e o MC-NET abrem a ajuda deles na tela inteira. |
| `help NOME` | A página de um comando. |
| `NOME /?` | A mesma página, escrita no prompt. |
| `programs` | Os programas instalados nesta máquina ([](jsc:software_verbs)). |
| `listcmd` | Todos os comandos e todos os programas desta máquina, numa lista só. |

No MC-DOS, o help é um programa à parte, com sumário, índice e busca ([](jsc:dos_help)). O [[Esc]] sai dele.

## Por que um comando não aparece

Nem toda máquina tem todos os comandos. Cada um tem um escopo: os sistemas em que ele funciona e as partes que a máquina precisa ter, como um disco para os comandos de arquivo ou uma rede para o iql. Outros vêm com um programa, e só existem depois que esse programa é instalado. Quando falta alguma coisa, o comando não aparece no help, e se você digitar ele, o prompt responde como a qualquer palavra que não conhece.

> [!DEFINE] Escopo
> Os sistemas e as partes de uma máquina de que um comando precisa para existir nela.

A resposta a uma palavra desconhecida muda conforme o sistema:

Table: O que o prompt responde a uma palavra que não conhece

| Sistema | O que ele diz |
| --- | --- |
| MC-DOS | "comando não encontrado: NOME", e depois "digite 'help' para listar os comandos" |
| Frames 95 | "Comando ou nome de arquivo inválido" |
| Frames XP em diante | "'NOME' não é reconhecido como um comando interno ou externo, um programa operável ou um arquivo em lotes." |

## O listcmd

O listcmd lista tudo que esta máquina consegue rodar. A lista tem um título COMANDOS, com um comando por linha, e depois um título PROGRAMAS, com o nome e o id de cada programa. Ele vem desligado, e quem liga é o servidor, com a opção prompt.list_commands no arquivo jscomputers-server.toml.

```command
id: jsc:command/mc_dos/listcmd
```

No Linux e nos outros sistemas Unix, quem abre a página de um comando é o man. Esses comandos são explicados nos livros de Unix, em [como achar ajuda](jsc:man_pages).

## Se algo der errado

> [!PROBLEM] O prompt não conhece a palavra que você digitou.
> Ela não é um comando desta máquina, e nenhum programa com esse nome está instalado. Confira se escreveu certo, ou digite help para ver a lista.

> [!PROBLEM] O prompt não conhece o listcmd.
> O servidor está com o listcmd desligado. Use o help para ver os comandos.

> [!PROBLEM] Falta um comando no help.
> Esta máquina não tem alguma coisa de que ele precisa, como um disco, uma rede ou uma porta para periféricos. Ou então ele vem com um programa que você ainda não instalou, ou com uma edição mais nova do Frames.

> [!PROBLEM] A página deste livro diz que o comando vem depois que um programa é instalado.
> Instale esse programa primeiro ([](jsc:software_verbs)), e aí a máquina passa a ter o comando.

> [!SEE] jsc:prompt_window, jsc:help_on_a_computer, jsc:the_systems
