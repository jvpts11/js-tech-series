---
section: the_editors
order: 274
---
# Editores no prompt

Um arquivo guarda texto: uma anotação, uma configuração ou um programa. Para mudar esse texto, você precisa de um editor. No prompt, o editor toma a tela inteira enquanto você trabalha e devolve ela quando você sai, então ele serve num computador sem área de trabalho, e até por ssh, num que está em outro cômodo. Já a área de trabalho tem um editor próprio, numa janela ([](jsc:desktop_program_names)).

Quatro editores fazem isso: [vim](jsc:vim), [emacs](jsc:emacs), [vi](jsc:vi) e [ee](jsc:ee). Cada um tem as suas teclas, e a página dele mostra todas. Em qualquer um deles, as setas movem o cursor.

> [!DEFINE] Cursor
> A marca no texto que mostra onde vai entrar a próxima letra.

A {{table}} mostra quais o seu sistema tem.

Table: Os editores e os sistemas em que rodam

| Editor | Sistemas em que roda | Vem com o sistema |
| --- | --- | --- |
| `vim` | MC-DOS, Frames e todos os sistemas Unix | Não, você instala |
| `emacs` | MC-DOS, Frames e todos os sistemas Unix | Não, você instala |
| `vi` | FreeBSD, OpenBSD, NetBSD, UNIX System V, Solarix e PK-UX | Sim |
| `ee` | FreeBSD | Sim |

Qual escolher? O ee é o mais fácil, porque as teclas dele ficam escritas na tela, mas só o FreeBSD tem. No Emacs você digita como em qualquer janela, e ele compila um programa sem sair dali. O Vim e o vi pedem que você aprenda os modos primeiro, e pagam isso com velocidade.

O Linux e os sistemas da Quince não vêm com nenhum dos quatro, então instale um antes: o vim ou o emacs, pelo nome, a partir do Mirror, como em apt install vim, ou pelo disquete, com install vim ([](jsc:software_commands)). São programas da era Vintage, que você acha nas construções abandonadas dela ou compra de um Programador ([](jsc:programs)).

```table
{"caption": "Espaço livre em disco para instalar um editor", "heads": ["Editor", "Espaço livre em disco"], "rows": [[{"literal": "vim"}, {"amount": 8, "unit": "MB"}], [{"literal": "emacs"}, {"amount": 24, "unit": "MB"}]]}
```

## Abrindo um arquivo

Para abrir um editor, digite o nome dele, um espaço e o nome do arquivo. O arquivo nem precisa existir: o editor abre um vazio com esse nome, e ele é criado quando você salva pela primeira vez.

1. Digite o nome do editor, um espaço e o nome do arquivo, como em vim notes.txt, e aperte [[Enter]].
2. Escreva ou mude o texto, com as teclas desse editor.
3. Salve o arquivo e saia, também com as teclas dele.
4. De volta ao prompt, digite cat e o nome do arquivo para ver o que ficou nele.

## Se algo der errado

> [!PROBLEM] O prompt diz "bash: vim: comando não encontrado" e "digite 'help' para listar os comandos".
> O editor não está instalado neste computador. Instale ele ([](jsc:software_commands)) e digite o nome de novo. No FreeBSD, a mesma coisa aparece como "vim: não encontrado. Tente: apropos <palavra>, ou man intro".

> [!PROBLEM] Você digita ee ou vi, e o prompt diz que não encontrou o comando.
> O ee só vem com o FreeBSD, e o vi, só com os BSDs, o UNIX System V, o Solarix e o PK-UX. Nos outros sistemas, instale o vim ou o emacs.

> [!PROBLEM] Você digita só o nome do editor, e o prompt diz "uso: vim <arquivo>".
> Digite o nome de um arquivo depois do nome do editor, com um espaço entre os dois.

> [!PROBLEM] Você não consegue sair do editor.
> Cada um tem o seu jeito. No vim e no vi, aperte Esc, digite :q! e aperte Enter. No Emacs, aperte Ctrl+X e depois Ctrl+C. No ee, aperte Esc e depois Enter duas vezes.

> [!SEE] jsc:programs, jsc:the_systems
