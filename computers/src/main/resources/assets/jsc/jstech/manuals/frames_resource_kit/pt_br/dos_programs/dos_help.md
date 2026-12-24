---
section: dos_programs
order: 208
---
# A ajuda, em tela cheia

Digite help no prompt e a ajuda do MC-DOS toma a tela inteira, no lugar do prompt. Nela estão todos os comandos do sistema e as páginas dos manuais. O que ela mostra vem do Kit de Recursos do Frames, o livro que você está lendo, e não é preciso ter o livro no inventário para usar.

Para ir direto a um comando, digite help e o nome dele, como help dir. Já se você digitar o nome do comando, um espaço e /?, a mesma página sai escrita no próprio prompt.

A tela da ajuda tem quatro partes, de cima para baixo, como mostra a {{table}}.

Table: As partes da tela de ajuda

| Parte | O que mostra |
| --- | --- |
| Linha de cima | Os menus Arquivo e Pesquisar, e o título do tópico. |
| Segunda linha | Quatro botões: Próximo, Voltar, Conteúdo e Índice. |
| Meio | O tópico, com os links dele. |
| Linha de baixo | As teclas, uma mensagem, ou o campo de Localizar. |

Para usar, você deve:

1. Digitar help no prompt e apertar [[Enter]].
2. Apertar [[Tab]] até chegar num botão ou num link, e [[Enter]] para seguir. Clicar com o mouse dá no mesmo.
3. Apertar [[Alt]]+[[N]] para o próximo tópico, [[Alt]]+[[B]] para voltar ao que você estava lendo antes, [[Alt]]+[[C]] para o Conteúdo e [[Alt]]+[[I]] para o Índice.
4. Apertar [[Alt]]+[[S]] para abrir o menu Pesquisar, escolher Localizar... e apertar [[Enter]].
5. Digitar as palavras que você procura e apertar [[Enter]].
6. Apertar [[Esc]] para sair da ajuda, ou [[Alt]]+[[F4]].

A {{table}} mostra todas as teclas.

Table: As teclas da ajuda

| Tecla | O que faz |
| --- | --- |
| `Tab` | Vai para o próximo botão ou link. Com Shift, volta. |
| `Enter` | Segue o botão ou o link em que você está. |
| `Cima e Baixo` | Rolam uma linha. |
| `Page Up e Page Down` | Rolam uma página. |
| `Home e End` | Vão para o começo e para o fim do tópico. |
| `F10 ou Alt+F` | Abre o menu Arquivo, que tem Sair. |
| `Alt+S` | Abre o menu Pesquisar, que tem Localizar... e Repetir Última Busca. |
| `Alt+C` | Mostra o Conteúdo. |
| `Alt+N` | Mostra o próximo tópico, o que vem depois deste no livro. |
| `Alt+B` | Volta ao tópico que você leu antes deste. |
| `Alt+I` | Mostra o Índice. |
| `F3` | Repete a última busca. |
| `Esc` | Fecha o menu ou o campo de Localizar que estiver aberto. Sem nada aberto, sai da ajuda. |
| `Alt+F4` | Sai da ajuda. |

A linha de baixo só mostra Alt+C=Conteúdo, Alt+N=Próximo e Alt+B=Voltar, mas o Alt+I e o Alt+S também funcionam.

Localizar procura primeiro um comando com exatamente aquele nome. Se não existir, vai para a próxima página do manual aberto que tenha, no título ou no texto, todas as palavras que você digitou, começando do tópico que está na tela e dando a volta no livro. Repetir Última Busca, ou [[F3]], procura as mesmas palavras de novo.

> [!DEFINE] Tópico
> Uma página da ajuda: a de um comando, ou uma página de um manual.

> [!DEFINE] Link
> Uma palavra da página que você alcança com o Tab e segue com o Enter.

## Se algo der errado

> [!PROBLEM] A linha de baixo diz "Nada encontrado."
> Nenhum comando e nenhuma página tem todas as palavras que você digitou. Tente menos palavras, ou o nome de um comando.

> [!PROBLEM] O Esc não sai da ajuda.
> Primeiro ele fecha o menu ou o campo de Localizar que está aberto. Aperte de novo, ou use [[Alt]]+[[F4]].

> [!SEE] jsc:help_on_a_computer, jsc:dos_prompt
