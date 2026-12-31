---
section: prompt_system
order: 240
---
# Os comandos do próprio prompt

Alguns comandos são do próprio prompt. O help lista os comandos e explica cada um, o cls limpa a janela, o echo escreve as palavras que você der para ele, e o set guarda um valor com um nome. Quase todos existem em qualquer sistema, e a tabela mostra onde cada um roda.

Table: Onde rodam os comandos do próprio prompt

| Comando | Sistemas |
| --- | --- |
| `help (?, commands)` | Todos os sistemas, menos os BSD. |
| `cls` | O MC-DOS e as edições do Frames. |
| `version (ver)` | O MC-DOS e as edições do Frames. |
| `echo` | Todos os sistemas. |
| `whoami` | Todos os sistemas. |
| `exit (logout)` | Todos os sistemas. |
| `set` | Todos os sistemas. |

## help

Sozinho, o help lista os comandos que esta máquina pode rodar, um por linha, com um resumo de cada. No fim ele diz "'help <comando>' para detalhes". Na lista só entram os comandos que esta máquina tem, e não todos os da família dela ([](jsc:finding_a_command)).

O help <comando> mostra a página de um comando, como help dir. Nas edições do Frames ela é escrita ali mesmo, e a última linha traz os outros nomes do comando. No MC-DOS e no MC-NET, o help toma a tela inteira, com os manuais da série ao lado dos comandos ([](jsc:dos_help)).

Table: As teclas da ajuda em tela cheia

| Tecla | O que faz |
| --- | --- |
| `Tab` | Escolhe um botão ou um link. |
| `Enter` | Segue o botão ou o link escolhido. |
| `Alt+C` | Mostra o sumário. |
| `Alt+N` | Vai para o próximo tópico. |
| `Alt+B` | Volta para o tópico anterior. |
| `Alt+I` | Mostra o índice. |
| `Alt+S` | Procura uma palavra. |
| `F3` | Procura a mesma palavra de novo. |
| `Esc` | Sai da ajuda. |

```command
id: jsc:command/mc_dos/help
```

## cls, version e echo

O cls limpa a janela, e o histórico de rolagem vai junto.

```command
id: jsc:command/mc_dos/cls
```

O version mostra a linha "J's Computers Shell v1.0" na cor de destaque.

```command
id: jsc:command/mc_dos/version
```

O echo escreve as palavras que você der para ele, do jeito que você digitou. Com uma seta, vira um jeito rápido de criar um arquivo: echo comprar mais discos > NOTES.TXT ([](jsc:dos_text_tools)).

```command
id: jsc:command/mc_dos/echo
```

## whoami e exit

O whoami mostra o nome deste computador, o tipo e o nó dele, um por linha. Um computador sem nome mostra (sem nome). No meio de várias sessões remotas, é assim que você descobre onde está.

```command
id: jsc:command/mc_dos/whoami
```

O exit fecha uma sessão remota aberta com o ssh ([](jsc:network_verbs)) e também um Megashell iniciado nesta janela. Quando não sobra nenhum dos dois para fechar, ele fecha a janela do prompt. No MC-DOS, que não tem janelas, quem tira você do monitor é o [[Esc]].

```command
id: jsc:command/mc_dos/exit
```

## title

No Frames, o title dá outro nome à janela do prompt, o que ajuda quando você tem várias abertas: title Copiando para o arquivo. Sem nenhuma palavra depois dele, a janela volta a ter o nome dela.

```command
id: jsc:command/frames/title
```

## set e as variáveis

> [!DEFINE] Variável
> Um nome que a máquina guarda com um valor. Você dá o valor com o set, e usa ele de volta entre sinais de porcentagem.

Sozinho, o set lista os nomes que você definiu nesta máquina. O set NOME=valor dá um valor a um nome. E o set NOME= sem nada depois do sinal de igual esquece o nome. Os nomes têm letras, dígitos e sublinhados, e não começam com dígito.

Ele serve para não digitar um caminho comprido toda hora:

1. Digite set BASE=C:\\WORK para dar um valor a BASE.
2. Digite set para ver os nomes, e BASE está na lista.
3. Digite dir %BASE%. O prompt coloca o valor no lugar antes de o dir rodar, então ele lista C:\\WORK.
4. Digite set BASE= para esquecer o nome.

Um valor definido aqui é da máquina. Ele continua valendo no monitor, numa sessão aberta de outra máquina e depois de reiniciar. Alguns nomes já vêm com valor, como %COMPUTERNAME% ([](jsc:paths_and_drives)).

```command
id: jsc:command/mc_dos/set
```

## Se algo der errado

> [!PROBLEM] O help não toma a tela inteira.
> A ajuda em tela cheia só existe no MC-DOS e no MC-NET. Nas edições do Frames, o help escreve a lista ([](jsc:help_on_a_computer)).

> [!PROBLEM] O help diz "comando inexistente: NOME".
> Esse comando não existe nesta máquina. Digite help para ver a lista, ou listcmd, se o servidor deixar ([](jsc:finding_a_command)).

> [!PROBLEM] O set reclama do nome.
> Comece com uma letra, e use só letras, dígitos e sublinhados.

> [!PROBLEM] O set diz "uso: set NOME=valor".
> Falta o sinal de igual entre o nome e o valor: set NOME=valor.

> [!SEE] jsc:finding_a_command, jsc:help_on_a_computer, jsc:network_verbs
