---
section: fab
order: 43
icon: jsc:blank_film
covers: [jsc:blank_film, jsc:phototool_vintage, jsc:phototool_legacy, jsc:phototool_transition, jsc:phototool_standard, jsc:phototool_advanced, jsc:phototool_exa]
---
# Imprimindo um filme

Duas coisas da cadeia são desenhos feitos em filme:

- A fotoferramenta é o desenho das trilhas de uma placa, uma para cada era. O Gravador de Placas usa ela para gravar a placa ([](jsc:board_machines)). Ela nunca se gasta, fica só emprestada para a máquina, então uma serve para todas as placas da era.
- O Layout é o desenho de um chip Vintage. A Estação de Litografia Vintage consegue gravar a máscara do chip a partir dele ([](jsc:mask_writing)), e nisso ele se gasta.

Os dois são impressos em Filme Virgem pela impressora de um computador. O filme você faz na Bancada de Eletrônica Vintage: uma chapa fina de PVC e um pó de prata, que é a emulsão, dão dois.

## A primeira fotoferramenta, sem computador

A fotoferramenta da Vintage não precisa de impressora. Coloque um Filme Virgem numa bandeja da bancada Vintage, e ele sai com as trilhas coladas à mão. Por isso dá para fazer a sua primeira placa, e o seu primeiro computador com ela, sem ter outro computador antes. Já as fotoferramentas das outras eras e todos os Layouts só saem da impressora.

```recipes
type: jsc:vintage_electronics
making: jsc:phototool_vintage
```

## Pela impressora

Você imprime o filme pelo computador em que a impressora está ligada ([](jsc:printers)), com o Midsoft Lithography, o mesmo programa que grava as máscaras das Estações de Litografia. A página das máscaras diz onde conseguir ele ([](jsc:mask_writing)).

1. Instale o Midsoft Lithography no computador em que a impressora está ligada ([](jsc:programs)).
2. Coloque Filme Virgem na bandeja da impressora.
3. Abra o programa: digite litho no prompt, ou abra Litografia na área de trabalho.
4. Se o computador também tiver uma estação ou uma Injetora ligada, passe até aparecer a impressora: com a tecla [[S]] na tela de texto, ou pelo menu Estação na janela.
5. Escolha o tipo e depois o filme: na tela de texto, com as setas e [[Tab]]; na janela, com as abas e a lista.
6. Aperte [[W]] na tela de texto, ou Imprimir Filme na janela.

A impressora leva o tempo de uma página, gasta um Filme Virgem da bandeja e deixa o filme pronto na saída. Qualquer computador ligado imprime qualquer filme em qualquer impressora.

```table
{"caption": "As listas do programa", "heads": ["Lista", "Os filmes dela"], "rows": [[{"words": "Layouts"}, {"words": "os da Vintage: o do chip de memória, o do chip controlador, o de cada chip gráfico e os dos processadores 68000, 486, P5, K5, P6 e K6"}], [{"words": "Fotoferramentas"}, {"words": "a fotoferramenta de cada era, com as camadas da placa gravada dela"}]]}
```

Os outros processadores Vintage não têm Layout: grave a máscara deles pela aba Máscaras da própria estação.

```command
id: jsc:command/mc_net/litho
```

O Filme Virgem é feito na Bancada de Eletrônica Vintage:

```recipes
type: jsc:vintage_electronics
making: jsc:blank_film
```

## Se algo der errado

> [!PROBLEM] O programa diz que nenhuma Estação de Litografia está ligada a este computador.
> Ligue uma impressora no computador pelo cabo dela. O programa mostra uma impressora do mesmo jeito que mostra uma estação.

> [!PROBLEM] Ele manda pôr Filme Virgem na bandeja da impressora.
> A bandeja está com papel, com um mapa ou vazia. Coloque Filme Virgem nela e imprima de novo.

> [!PROBLEM] Ele diz que a fila da impressora está cheia.
> A impressora já tem o máximo de documentos esperando. Imprima o filme quando um deles sair.

> [!SEE] jsc:mask_writing, jsc:board_machines
