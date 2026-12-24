---
section: the_editors
order: 277
---
# vi

O vi é o editor que já vem com o FreeBSD, o OpenBSD, o NetBSD, o UNIX System V, o Solarix e o PK-UX, então nesses sistemas dá para editar um arquivo na hora, sem instalar nada. Por dentro ele é igual ao [Vim](jsc:vim): as mesmas teclas, os mesmos modos e os mesmos comandos de dois-pontos. Leia aquela página para usar ele.

1. Digite vi e o nome de um arquivo, como em vi notes.txt.
2. Aperte i e digite o seu texto.
3. Aperte [[Esc]], digite :wq e aperte [[Enter]] para salvar o arquivo e sair.

O que muda é a aparência e o que ele diz. O vi não mostra o nome do arquivo: a linha de baixo só tem as mensagens da tabela, então também não aparece -- INSERÇÃO -- para dizer em que modo você está. Na dúvida, aperte [[Esc]], e você está no modo normal. Cores ele também não tem.

Quem decide qual vi você recebe é o sistema. O UNIX System V tem o original, com as palavras dele. Os outros têm o nvi.

> [!DEFINE] nvi
> A versão do vi que os BSDs fizeram para eles, com as mesmas teclas.

A {{table}} mostra o que cada um diz.

Table: O que cada vi diz

| Quando | nvi | UNIX System V |
| --- | --- | --- |
| Você abre um arquivo que existe | `hello.txt: sem alterações: linha 1` | `"hello.txt" 3 linhas, 42 caracteres` |
| Você abre um arquivo que ainda não existe | `hello.txt: novo arquivo: linha 1` | `"hello.txt" [Novo arquivo]` |
| Você grava o arquivo com :w | `hello.txt: 3 linhas, 42 caracteres` | `"hello.txt" 3 linhas, 42 caracteres` |

Os números contam as linhas e os caracteres do texto: neste exemplo, o arquivo tem 3 linhas e 42 caracteres.

```command
id: jsc:command/freebsd/vi
```

## Se algo der errado

> [!PROBLEM] Você digita vi, e o prompt diz que não encontrou o comando.
> O Linux, os sistemas da Quince, o MC-DOS e o Frames não têm o vi. Neles, instale o [vim](jsc:vim).

> [!PROBLEM] O que você digita não aparece no texto.
> Você está no modo normal, em que uma letra é um comando. Aperte i e digite.

> [!PROBLEM] A linha de baixo diz E37: nenhuma gravação desde a última alteração (adicione ! para forçar).
> Digite :w para salvar, e depois :q. Ou digite :q! para sair sem salvar.

> [!SEE] jsc:vim, jsc:the_systems
