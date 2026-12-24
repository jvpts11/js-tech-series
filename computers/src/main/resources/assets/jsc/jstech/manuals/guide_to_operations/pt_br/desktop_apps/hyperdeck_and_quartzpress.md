---
section: desktop_apps
order: 86
icon: jsc:monitor
---
# HyperDeck, QuartzPress e AltiVec

Esta página junta três coisas das máquinas mais antigas da Quince: o HyperDeck guarda cartões sobre os seus itens e pede mais deles à rede, o QuartzPress monta livros e páginas para imprimir, e o AltiVec deixa os programas de mídia mais leves em um PowerPC.

O HyperDeck e o QuartzPress são da própria Quince e só rodam nos sistemas dela ([](jsc:quince_computers)). Nenhum sistema vem com eles. Os discos estão nas construções abandonadas da era de cada um ([](jsc:abandoned_buildings)) e à venda com o Programador ([](jsc:computer_villagers)): o HyperDeck vem em um disquete da era Vintage, e o QuartzPress em um CD da era Legacy.

## HyperDeck

O HyperDeck trabalha com pilhas de cartões. O Início mostra as pilhas e o nível do usuário. O Catálogo de Itens tem um cartão para cada item que a rede guarda, com a quantidade e uma nota que você mesmo escreve. As setas passam de um cartão para outro, e Procurar... acha um item pelo nome. Para isso tudo funcionar, o computador precisa estar em uma rede que já guarda alguma coisa ([](jsc:first_network)).

O botão Pedir mais roda um script. O que vem de fábrica olha quantos itens daquele cartão a rede tem e, se forem menos de 64 itens, pede à rede para craftar o que falta. É claro que isso só dá certo com um item que a rede sabe craftar ([](jsc:asking_for_a_craft)). No nível de usuário Scripting, o menu Objetos abre o script do botão para você mudar, na linguagem do próprio HyperDeck:

```
on mouseUp
  put field "Item" into what
  put the count of what in the network into n
  if n < 64 then
    craft 64 - n of what
  end if
  go to next card
end mouseUp
```

Table: O que um script sabe dizer

| Linha | O que faz |
| --- | --- |
| `put 5 into n` | Guarda um valor com um nome. |
| `if n < 64 then`, `else`, `end if` | Só faz as linhas do meio quando o teste dá certo. O teste usa <, >, =, <= ou >=. |
| `craft 10 of what` | Pede à rede para craftar essa quantidade. |
| `answer "Done"` | Mostra as palavras em um aviso. |
| `go to next card`, `go to previous card`, `go home` | Vai para outro cartão, ou para o Início. |

Um valor pode ser um número, palavras entre aspas, um nome em que você guardou algo, `field "Item"` ou `the count of what in the network`. Dois valores se juntam com &, + ou -.

O que você escreve no HyperDeck, tanto o script do botão como a nota de cada cartão, fica no arquivo hyperdeck.cfg, na raiz do disco do computador. Ele é salvo um segundo depois da última tecla e quando a janela fecha. É um arquivo de texto comum, então dá para copiar para a raiz do disco de outro Quince: os cartões de lá passam a ter as suas notas e o seu script.

> [!DEFINE] Pilha
> Um conjunto de cartões, cada um com os seus campos e botões, que o HyperDeck mostra um de cada vez.

## QuartzPress

O QuartzPress diagrama uma publicação de até 100 páginas. Toda página parte de uma página mestra: a A tem uma imagem em cima de uma manchete e duas colunas, e a B só a manchete em cima do texto. O menu Página insere uma página de qualquer das duas.

Com a ferramenta de conteúdo você digita na caixa que escolher, e com a ferramenta de caixa de imagem troca a imagem dela. A paleta Medidas mostra a caixa escolhida e liga o negrito, o itálico e o sublinhado. A paleta Diagramação lista as páginas: clique em uma página para abrir, ou em uma mestra para aplicar na página aberta.

Arquivo, Imprimir... abre a janela de impressão. Em uma Impressora de Grande Escala a publicação sai como um livro encadernado, com o nome do topo da capa como título, em até 99 cópias ([](jsc:large_scale_printer)). Já em uma impressora comum só saem as palavras ([](jsc:printers)).

## AltiVec

O AltiVec é uma parte do processador que os PowerPC têm do G4 em diante. Com ele os programas de mídia, que são o qTunes e os editores de imagem e de vídeo, fazem quatro contas de uma vez. Por isso eles pedem só um quarto do processador, e o qTunes importa uma música quatro vezes mais rápido. Você não precisa ligar nada. Para saber se o seu Quince tem AltiVec, abra o Quince System Profiler.

> [!DEFINE] Quince System Profiler
> A janela da Quince que mostra o hardware da máquina: o processador, a memória, e se tem AltiVec.

## Se algo der errado

> [!PROBLEM] O Catálogo de Itens diz que a rede ainda não guarda nada, ou que este computador não está em nenhuma rede.
> Ligue o cabo de rede do computador a um roteador, e guarde alguma coisa na rede.

> [!PROBLEM] O HyperDeck diz que os scripts abrem para ser escritos no nível Scripting.
> Vá ao Início, escolha Scripting em Nível do Usuário, e abra o menu Objetos de novo.

> [!PROBLEM] O HyperDeck diz "Não entendo:" e uma linha.
> Ele não conhece essa linha do script. Compare com a tabela acima.

> [!PROBLEM] O QuartzPress diz que nenhuma impressora está ligada a este computador.
> Ligue uma impressora a ele com um cabo periférico ([](jsc:printers)).

> [!SEE] jsc:programs
