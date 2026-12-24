---
section: fab
order: 43
icon: jsc:mould_blank
covers: [jsc:mould_blank]
---
# Cortando um molde

O molde é a forma de aço em que a Injetora aperta o plástico derretido, e cada peça tem o dela ([](jsc:board_machines)). Ele nunca se gasta: é só emprestado para a máquina durante o trabalho, então um molde faz quantas peças daquelas você quiser. Quem corta os moldes é a própria Injetora, e ela também corta, do mesmo jeito, duas ferramentas que não são moldes:

- Molde: faz o corpo de plástico de cada soquete, slot e conector, a estrutura da ventoinha de cada era, a moldura de cada gabinete, monitor, mainframe e rack de servidores, e a tampa da bomba de cada cooler líquido.
- Matriz de extrusão: faz a capa de cada cabo, que é empurrada através dela.
- Gabarito de placa: é a base de aço em que a placa-mãe é montada. Tem um para cada formato (as placas EATX de dois soquetes têm um só delas) e um para cada placa da Quince, da Sun, da Prophet e da Pakard. Ele fica emprestado enquanto a placa é montada, na Linha de Montagem Eletrônica ou na bandeja da bancada.

Todos começam como um Bloco de Molde Virgem, que são quatro chapas de aço e uma pepita de cromo transformadas num bloco só na Bancada de Eletrônica.

## Um molde Vintage, na própria Injetora

Como não existe era antes da Vintage, os moldes, gabaritos e matrizes dela a Injetora corta sozinha, sem computador, igual a um pantógrafo copiando um modelo:

1. Coloque um Bloco de Molde Virgem no slot de molde da Injetora.
2. Abra a aba Pantógrafo, que é a sexta.
3. Escolha a família com as setas, e a ferramenta na lista. Para rolar a lista, use a roda do mouse.
4. Aperte Cortar. A telinha faz a contagem, e o molde fica no lugar do bloco virgem.

O molde que está no slot já está pronto para trabalhar, é só levar o plástico. Para guardar ele, ou para levar um gabarito até onde ele é usado, tire à mão.

## Um molde das outras eras, pelo computador

O molde de qualquer era depois da Vintage você corta pelo computador ligado na Injetora, com o Midsoft Lithography, o mesmo programa que grava as máscaras das Estações de Litografia. A página das máscaras diz onde conseguir ele ([](jsc:mask_writing)).

1. Passe um [cabo periférico](jsc:peripheral_cables) da Porta Periférica, que fica atrás da torre da Injetora, até um computador, e instale o Midsoft Lithography nele.
2. Coloque um Bloco de Molde Virgem no slot de molde da Injetora.
3. Abra o programa: digite litho no prompt, ou abra Litografia na área de trabalho.
4. Escolha a família e depois o molde: na tela de texto, com as setas e [[Tab]]; na janela, com as abas e a lista.
5. Aperte [[W]] na tela de texto, ou Cortar Molde na janela.

A Injetora leva o tempo de uma etapa para cortar o molde, 10 segundos, e o computador reserva 8 MB de memória enquanto isso. Qualquer computador ligado corta qualquer molde, até os da Vintage. No fim, o molde fica no lugar do bloco virgem, e a Injetora já pode moldar a peça nele.

Só não dá para cortar um molde enquanto ela está moldando uma peça: espere a peça sair.

```table
{"caption": "As listas do programa", "heads": ["Lista", "Os moldes dela"], "rows": [[{"words": "Soquetes"}, {"words": "o corpo de cada soquete de processador"}], [{"words": "Slots"}, {"words": "o corpo de cada slot de memória e de expansão"}], [{"words": "Conectores"}, {"words": "o corpo de cada conector de armazenamento e de energia"}], [{"words": "Ventoinhas"}, {"words": "a estrutura de ventoinha de cada era"}], [{"words": "Molduras"}, {"words": "a moldura de cada gabinete, computador pessoal, monitor, mainframe e rack de servidores e a da unidade de disquete, as tampas das bombas dos coolers líquidos e a capa do braço robótico"}], [{"words": "Cabos"}, {"words": "a matriz de extrusão da capa de cada cabo"}], [{"words": "Gabaritos"}, {"words": "o gabarito de cada formato de placa-mãe e de cada placa da Quince, da Sun, da Prophet e da Pakard"}]]}
```

```command
id: jsc:command/mc_net/litho
```

O Bloco de Molde Virgem é feito na Bancada de Eletrônica Vintage:

```recipes
type: jsc:vintage_electronics
making: jsc:mould_blank
```

## Se algo der errado

> [!PROBLEM] O programa diz que nenhuma Estação de Litografia está ligada a este computador.
> Passe um cabo periférico da Porta Periférica, atrás da torre da Injetora, até o computador. O programa mostra uma Injetora ligada do mesmo jeito que mostra uma estação.

> [!PROBLEM] Ele manda pôr um Bloco de Molde Virgem na injetora.
> A Injetora não tem o que cortar. Coloque um Bloco de Molde Virgem no slot de molde e corte de novo.

> [!PROBLEM] Ele diz que a injetora está moldando.
> Ela está usando o molde que tem para fazer uma peça. Espere a peça sair, tire o molde, coloque um bloco virgem e corte o novo.

> [!PROBLEM] A telinha da aba Pantógrafo diz Recusado.
> A Injetora está sem Bloco de Molde Virgem, ou já está moldando ou cortando. Deixe o mouse em cima de Cortar para ler qual é o caso.

> [!PROBLEM] A ferramenta que eu quero não está na aba Pantógrafo.
> Ali só aparecem as da Vintage. As das outras eras você corta por um computador ligado na Injetora.

> [!SEE] jsc:board_machines, jsc:mask_writing
