---
section: fab
order: 46
icon: jsc:large_scale_printer_print_unit
covers: [jsc:large_scale_printer_paper_feeder, jsc:large_scale_printer_perfect_binder, jsc:large_scale_printer_print_unit, jsc:large_scale_printer_inking_unit, jsc:large_scale_printer_terminal]
---
# A Impressora de Grande Escala

A Impressora de Grande Escala é a única máquina que imprime livros, e imprime aos montes: cópias de livro escrito, de livro com pena, de livro encantado e dos livros da ajuda. Quem manda o livro para ela é um computador, na forma de um arquivo, e esse arquivo você consegue passando o livro num scanner ([](jsc:scanners)).

Ela é uma máquina da Legacy, com 4 blocos de largura, 3 de altura e 3 de profundidade. É feita de Carcaça de Máquina e quatro blocos de trabalho: o Alimentador de Papel, a Unidade de Impressão, a Unidade de Tintagem e a Encadernadora. A energia entra pela Entrada de Energia, que fica nas costas.

```table
{"caption": "O tamanho da máquina, o tempo da etapa e o consumo", "heads": ["Máquina", "Tamanho", "Etapa", "Consumo"], "rows": [[{"words": "Impressora de Grande Escala"}, {"words": "4 × 3 × 3"}, {"amount": 2, "unit": "s"}, {"amount": 2000, "unit": "W"}]]}
```

```multiblock
id: jsc:chain/large_scale_printer
caption: A Impressora de Grande Escala, montada
height: 160
```

```recipes
type: minecraft:crafting
making: jsc:large_scale_printer_terminal
```

## Imprimindo um livro

Para imprimir um livro, você deve:

1. Construir a máquina e levar energia até a Entrada de Energia ([](jsc:building_chain_machines)).
2. Passar um [cabo periférico](jsc:peripheral_cables) de um computador até a Porta Periférica dela. Pronto, ela já é uma impressora desse computador.
3. Colocar papel no alimentador, à mão ou pela Entrada de Itens, com um barramento ou um funil. Cada livro gasta só 3 papéis e leva 2 segundos.
4. Passar o livro que você quer copiar num scanner desse computador. Um livro comum vira um arquivo .book, e um livro encantado, um .ench ([](jsc:scanners)).
5. Abrir o arquivo no Editor, apertar Imprimir, escolher a Impressora de Grande Escala e quantas cópias você quer, até 64. A ajuda do computador imprime do mesmo jeito os livros dos sistemas e das linguagens ([](jsc:help_on_a_computer)).

O livro escrito sai igual ao que foi escaneado, e o livro com pena sai como livro com pena. Já o livro encantado sai com todos os encantamentos, no nível em que estavam na hora do scanner.

## A aba Fila

A janela dela tem uma aba a mais, a Fila, que mostra os trabalhos esperando, até 16. PAUSAR para a impressão, CONTINUAR segue de onde parou, e CANCELAR desiste do trabalho que está imprimindo, só que o papel já usado não volta.

O botão embaixo de LIVROS PARA escolhe para onde vai o que ela imprime: para a rede do computador ligado nela (REDE), ou para um baú ao lado da Saída de Itens (BAÚ). Se não tiver nenhum dos dois, os livros ficam esperando na máquina.

## Se algo der errado

> [!PROBLEM] Nenhuma Impressora de Grande Escala está ligada a este computador.
> Passe um cabo periférico do computador até a Porta Periférica da máquina, e confira se ela está formada.

> [!PROBLEM] Este servidor não deixa imprimir livros encantados.
> A configuração printing.enchanted_books do servidor está desligada, então livro encantado não sai.

> [!PROBLEM] O arquivo não é um livro encantado que um scanner deste mundo leu.
> Um .ench só imprime do jeito que foi escaneado, e no mesmo mundo. Se foi alterado ou veio de outro mundo, não imprime.

> [!PROBLEM] O alimentador precisa de 3 folhas de papel por livro.
> Coloque papel no alimentador. Se o papel está lá e nada sai há um tempo, ela pode estar esperando energia, ou lugar para os livros na rede ou no baú ao lado da saída.

> [!SEE] jsc:building_chain_machines, jsc:printers, jsc:scanners
