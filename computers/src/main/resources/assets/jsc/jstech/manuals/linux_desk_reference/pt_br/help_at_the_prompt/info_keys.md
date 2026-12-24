---
section: help_at_the_prompt
order: 283
icon: jsc:guide_to_operations
---
# O info e as teclas dele

Com o info você lê todos os manuais da série num computador com Linux, pelo terminal, sem livro nenhum no inventário. O man mostra uma página; já o info mostra os manuais como telas ligadas umas às outras. Cada capítulo, seção e entrada de um manual é um nó, e os comandos deste computador ficam ao lado deles.

Ele vem com toda distribuição Linux, e não existe em nenhum outro sistema. Como as telas de ajuda, ele toma o terminal inteiro. Aperte q para sair e voltar ao prompt.

## Usando o info

1. Digite info e aperte [[Enter]] para abrir o diretório, que é a lista de todos os manuais e comandos.
2. Aperte [[Tab]] para escolher um link, e [[Enter]] para seguir. Um clique do mouse faz as duas coisas.
3. Aperte l para voltar ao nó de onde você veio, e d para voltar ao diretório.
4. Aperte q para sair.

Se você já sabe o que quer, digite o nome depois do info, como info graphics-cards, e ele abre direto ali. O nome pode ser de uma entrada, de um manual ou de um comando.

A {{table}} mostra as teclas.

Table: As teclas do info

| Tecla | O que faz |
| --- | --- |
| `q` | Sai do info. |
| `n, p` | Vão para o próximo nó e para o anterior. |
| `u` | Vai para o nó de cima. |
| `t` | Vai para o topo do manual. |
| `d` | Vai para o diretório de todos os manuais. |
| `l` | Volta para o último nó que você leu. |
| `h` | Mostra as teclas. |
| `m` | Pede o nome de um item do menu, ou só o começo dele. Aperte Enter depois. |
| `s ou /` | Pede um texto para procurar. Enter procura; Esc ou Ctrl+G desiste. |
| `Espaço, Page Down` | Descem uma tela. |
| `Backspace, Page Up` | Sobem uma tela. |
| `Cima, Baixo` | Andam uma linha. |
| `Tab, Shift+Tab` | Escolhem o próximo link e o anterior. |
| `Enter` | Segue o link escolhido. |

```command
id: jsc:command/linux/info
```

> [!DEFINE] nó
> Um pedaço de um manual do info, seja um capítulo, uma seção ou uma entrada, que você lê como uma tela só.

## Se algo der errado

> [!PROBLEM] O shell não encontra o info.
> Ele só existe no Linux. Use man <comando> nos outros sistemas Unix, ou help <comando> no MC-DOS, no MC-NET e no Frames.

> [!PROBLEM] Depois que você aperta m, o rodapé diz "Não há item de menu", um nome e "no nó".
> Nenhum item do menu deste nó começa assim, e nenhum nó tem esse nome. Confira se escreveu certo, ou escolha um link com Tab.

> [!PROBLEM] O rodapé diz "Não há ponteiro 'Próximo' para este nó.", ou o mesmo com Anterior ou Acima.
> Este nó não tem vizinho nessa direção. Use n, p, u ou l para ir a outro.

> [!PROBLEM] O rodapé diz "Não há nós anteriores."
> Você ainda não leu nenhum outro nó, então não tem para onde voltar. Leia um com n primeiro.

> [!PROBLEM] O rodapé diz "A busca falhou:" e o texto que você procurou.
> Esse texto não está neste manual. Tente uma palavra mais curta, ou abra outro manual pelo diretório e procure lá.

> [!SEE] jsc:man_pages, jsc:help_command
