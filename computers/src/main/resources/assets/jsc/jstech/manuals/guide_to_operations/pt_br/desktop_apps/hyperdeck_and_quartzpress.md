---
section: desktop_apps
order: 86
icon: jsc:monitor
---
# HyperDeck, QuartzPress e AltiVec

Três coisas das máquinas mais antigas da Quince.

## HyperDeck

O HyperDeck guarda pilhas de cartões. O Início mostra as pilhas e o nível do usuário; o Catálogo de Itens tem um cartão para cada item que a rede guarda, com quantos há e uma nota que você digita para ele. As setas vão de cartão em cartão, Procurar... procura um item pelo seu nome.

O botão Pedir mais roda um script. Como vem, ele lê quantos itens do cartão a rede guarda e, abaixo de 64 itens, pede à rede que fabrique o que falta. No nível de usuário Scripting, o menu Objetos abre o script do botão para ser escrito, na própria linguagem do HyperDeck:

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

> [!DEFINE] Pilha
> Um conjunto de cartões, cada um com os seus campos e botões, que o HyperDeck percorre um de cada vez.

## QuartzPress

O QuartzPress diagrama uma publicação. Cada página vem de uma mestra: a A põe uma imagem sobre uma manchete e duas colunas, a B uma manchete sobre o texto sozinho. Com a ferramenta de conteúdo você digita na caixa que escolhe; a ferramenta de caixa de imagem muda a sua imagem; a paleta Medidas mostra a caixa escolhida e liga o seu negrito, itálico e sublinhado. A paleta Diagramação lista as páginas: uma abre uma página, uma mestra se aplica à página aberta.

Arquivo, Imprimir... abre a folha de impressão. Numa Impressora de Grande Escala a publicação sai como um livro encadernado, a sua manchete de topo o título do livro, quantas cópias forem pedidas; numa impressora de páginas sai como palavras.

## AltiVec

Um PowerPC a partir do G4 tem AltiVec: os programas de mídia, o qTunes e os editores de imagem e de vídeo, fazem as suas contas nele quatro de cada vez, por isso pedem um quarto do processador, e o qTunes importa uma música quatro vezes mais rápido.

> [!DEFINE] Quince System Profiler
> A janela da Quince com o hardware da máquina: o seu processador, a sua memória, e se ele tem AltiVec.

> [!SEE] jsc:programs
