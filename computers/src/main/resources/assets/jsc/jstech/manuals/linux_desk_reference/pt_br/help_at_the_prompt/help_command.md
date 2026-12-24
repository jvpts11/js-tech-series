---
section: help_at_the_prompt
order: 280
icon: jsc:guide_to_operations
---
# O comando help

O help é o comando que conta o que os outros fazem. Digite help sozinho, e ele lista os comandos deste computador, cada um com a sua utilidade. Digite help e o nome de um comando, e ele mostra a página desse comando: como se escreve, o que faz e as opções.

Todos os sistemas têm o help, menos o FreeBSD, o OpenBSD e o NetBSD, que têm o apropos e o man no lugar dele ([](jsc:man_pages)). No MC-DOS e no MC-NET, ele toma a tela inteira, com os manuais da série ao lado dos comandos, e você anda por ele com as teclas abaixo. Nos outros, ele só mostra a página como texto. As janelas de Ajuda da área de trabalho são outra coisa ([](jsc:help_on_a_computer)).

## Usando o help

1. Digite help e aperte [[Enter]] para listar os comandos deste computador.
2. Digite help, um espaço e um nome, como help ls no Linux ou help dir no MC-DOS, para ler a página desse comando.
3. No MC-DOS ou no MC-NET, aperte [[Esc]] quando terminar, para voltar ao prompt.

Num computador com muitos programas, a lista fica comprida. Num sistema Unix, passe ela pelo grep para ficar só com o que interessa: help | grep network. A busca é no texto em inglês, mesmo que a lista apareça em português ([](jsc:pipes_and_variables)).

## A tela cheia do MC-DOS e do MC-NET

A linha de cima da tela cheia diz o que você está lendo, como em "Ajuda do MC-DOS: dir". O mouse também funciona: clique num link, num botão ou num menu.

Table: As teclas da ajuda em tela cheia

| Tecla | O que faz |
| --- | --- |
| `Tab` | Vai para o próximo botão ou link. |
| `Shift+Tab` | Volta para o botão ou link anterior. |
| `Enter` | Segue o link escolhido, ou escolhe um item do menu. |
| `Cima, Baixo` | Rolam uma linha. |
| `Page Up, Page Down` | Andam uma página. |
| `Home, End` | Vão para o começo ou para o fim do tópico. |
| `F10 ou Alt+F` | Abre o menu Arquivo. |
| `Alt+S` | Abre o menu Pesquisar. |
| `F3` | Repete a última busca. |
| `Alt+C, Alt+N, Alt+B, Alt+I` | Mostram o conteúdo, o próximo tópico, o tópico anterior e o índice. |
| `Esc` | Fecha o menu ou a busca que está aberta, ou sai da ajuda se não há nada aberto. |
| `Alt+F4` | Sai da ajuda. |

Para procurar, aperte [[Alt]]+[[S]] e depois [[Enter]] no primeiro item do menu Pesquisar, "Localizar...". A tela pergunta "Localizar:". Digite a palavra e aperte [[Enter]]. Ela abre o comando com esse nome, ou a próxima entrada do manual que você está lendo em que a palavra aparece.

O segundo item, "Repetir Última Busca", passa para a seguinte. Se não há nenhuma, a tela diz "Nada encontrado."

```command
id: jsc:command/linux/help
```

> [!DEFINE] tópico
> Um assunto em que a ajuda em tela cheia se abre, como o nome de um comando ou um título do conteúdo.

> [!DEFINE] link
> Uma palavra do texto da ajuda que você escolhe com Tab e segue com Enter.

## Se algo der errado

> [!PROBLEM] A resposta é "comando inexistente:" e o nome que você digitou.
> Este computador não tem um comando com esse nome. Digite help sozinho para ver os que ele tem.

> [!PROBLEM] O shell não encontra o help.
> O FreeBSD, o OpenBSD e o NetBSD não têm esse comando. Digite apropos e uma palavra, ou man intro para ler a introdução.

> [!PROBLEM] A tela cheia não fecha.
> Aperte Esc uma vez para cada menu ou busca que estiver aberta, e mais uma para sair da ajuda.

> [!PROBLEM] A tela diz "Nada encontrado."
> Confira se a palavra está certa, ou tente uma mais curta. Ela procura no manual que você está lendo: abra outro pelo conteúdo, com Alt+C, e procure lá.

> [!SEE] jsc:man_pages, jsc:help_on_a_computer
