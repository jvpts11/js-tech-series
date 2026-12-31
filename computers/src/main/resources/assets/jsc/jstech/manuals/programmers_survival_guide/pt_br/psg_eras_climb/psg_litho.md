---
section: psg_eras_climb
order: 2
icon: jsc:mask_blank
---
# Midsoft Lithography

Da Legacy em diante, nenhuma máquina faz mais os próprios desenhos. Quem faz é um computador, com um programa só: o Midsoft Lithography. Ele comanda três máquinas, cada uma ligada no computador por um cabo periférico.

Table: O que o programa faz, e em qual máquina

| Máquina ligada | O que colocar nela | O que o programa faz |
| --- | --- | --- |
| Uma Estação de Litografia, Legacy ou mais nova | uma Máscara Virgem | a máscara de um chip |
| A Injetora | um Bloco de Molde Virgem | um molde, um gabarito de placa ou uma matriz de extrusão |
| Uma impressora | Filme Virgem | uma fotoferramenta, o desenho de uma placa |

> [!DEFINE] Máscara, molde e fotoferramenta
> Os três desenhos da cadeia: a máscara é de um chip, o molde é de uma peça de plástico e a fotoferramenta é de uma placa. Nenhum deles se gasta, então faça um de cada e guarde num baú.

## Deixando tudo pronto

1. Ache o disquete do programa nas construções abandonadas da Vintage, principalmente nos escritórios da Midsoft, ou compre de um Programador ([](jsc:abandoned_buildings), [](jsc:computer_villagers)).
2. Escolha o computador. O programa pede dois núcleos de processador, e os processadores da Vintage e da Legacy só têm um. Nessas duas eras, use um Computador Workstation com dois processadores, como dois Integra Pentix Pro na Placa-mãe MF EATX Vintage ([](jsc:workstation_computers)). Da Transition em diante, basta um processador de dois núcleos.
3. Coloque o disquete numa Unidade de Disquete ligada no computador e digite install litho no prompt.
4. Passe um Cabo Periférico Vintage da Porta Periférica da máquina até o computador. A impressora se liga do mesmo jeito.

## Gravando a primeira máscara

A primeira máscara de toda era é a de Controlador, porque é esse o chip que a próxima bancada pede.

1. Abra a janela da estação e coloque uma Máscara Virgem no slot de máscara.
2. No computador, digite litho e aperte [[Enter]]. Numa área de trabalho, abra Litografia.
3. Aperte [[Tab]] até acender Memória. É nessa lista que ficam o chip de memória e o chip controlador da era.
4. Desça com as setas até a Máscara de Controlador.
5. Aperte [[W]], ou Gravar Máscara na janela. A estação leva 20 segundos.
6. Pronto: a máscara fica no lugar da virgem, e a estação já expõe através dela. Pode trazer os wafers.

Para gravar outra, espere a estação ficar sem wafer, tire a máscara e coloque outra virgem.

```command
id: jsc:command/mc_dos/litho
```

## Cortando um molde e imprimindo um filme

Se o computador tiver mais de uma máquina ligada, a tecla [[S]] passa para a próxima; na janela, é o menu Estação. O resto não muda: [[Tab]] escolhe o tipo, as setas escolhem o desenho e [[W]] faz.

- Na Injetora, corte os moldes dos soquetes, slots e molduras da era nova antes de partir para a primeira placa-mãe dela. Toda placa também pede o gabarito do formato dela.
- Na impressora, faça a fotoferramenta de cada era, que é por onde o Gravador de Placas grava as placas daquela era. A da Vintage você fez à mão; as outras só saem impressas.

## Onde fica cada máscara

Table: As listas do programa

| Lista | O que tem nela |
| --- | --- |
| Processadores | uma máscara para cada família de processadores |
| Gráficos | uma máscara para cada família de placas de vídeo |
| Memória | o chip de memória e o chip controlador |
| Luz | os lasers das unidades de disco óptico e, na Standard, os LEDs |
| Portáteis, Hashing | os chips dos telefones e tablets, e os das máquinas de mineração |

E como saber qual máscara um processador pede? Segure a tecla do manual em cima do processador que você quer: a receita dele diz o chip, e a página do chip diz a máscara.

## Se algo der errado

> [!PROBLEM] O programa não abre e fala de núcleos de processador.
> O computador só tem um núcleo. Coloque um segundo processador, o que na Vintage e na Legacy pede um Computador Workstation.

> [!PROBLEM] Ele diz que nenhuma Estação de Litografia está ligada a este computador.
> O cabo não chega na Porta Periférica da estação, ou a estação é uma Vintage, que não usa computador e grava as máscaras na própria aba Máscaras.

> [!PROBLEM] A máscara que eu quero não está na lista.
> A lista só mostra o que essa estação e esse computador conseguem fazer. Na estação ArF, as máscaras da Standard só aparecem com um computador Transition ou mais novo.

> [!SEE] jsc:mask_writing, jsc:mould_cutting, jsc:film_printing
