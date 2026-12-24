---
section: peripherals
order: 73
icon: jsc:printer
shows: [jsc:printer]
covers_family: jsc:printers
---
# Impressoras

A impressora passa um documento do computador para o papel. Cada era tem a sua, e cada uma imprime do seu jeito, como as impressoras de verdade daquela época. O caminho é simples: ligue a impressora a um computador, coloque papel na bandeja dela e imprima por um programa.

Dá para imprimir imagem também. Uma folha com imagem pode ir numa moldura de item, onde ela ocupa a moldura inteira, então é um bom jeito de decorar a base. Para ler uma folha de Papel Impresso, clique com o botão direito com ela na mão.

```scene
{"blocks": [{"state": "jsc:printer[facing=south]", "x": 0, "y": 0, "z": 0}], "caption": "Uma impressora. Arraste para girar.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

A {{table}} mostra as impressoras.

Table: As impressoras

| Impressora | Era | Tinta | Cor |
| --- | --- | --- | --- |
| Epsilon FX-80 | Vintage | Matricial | Preto e branco |
| Pakard DeskJot 940 | Legacy | Jato de tinta, em pontos grossos | Colorida |
| Pakard FotoSmart C4280 | Transition | Jato de tinta, em pontos finos | Colorida |
| Pakard LaserJot 1102 | Standard | Laser, com toner | Preto e branco |
| Epsilon EcoTonk ET-2720 | Advanced | Tanque de tinta, a imagem como ela é | Colorida |
| Epsilon EcoTonk ET-5880 | Exa | Tanque de tinta, a imagem como ela é | Colorida |

Se você esquecer qual imprime em cores, a descrição do item diz: "Imprime em preto e branco" ou "Imprime em cores". A janela de impressão também mostra Mono ou Colorida ao lado do nome da impressora.

A FX-80 desenha com pontinhos pretos, uma passada a cada oito linhas. A DeskJot deixa faixas na imagem, e a FotoSmart usa as mesmas tintas em pontos mais finos. A LaserJot usa toner, e as duas EcoTonk imprimem a imagem exatamente como ela é.

Quando você coloca a impressora, a frente dela vira para você e o cabo encaixa no meio da parte de trás, ou você encosta ela no computador. Cabo de energia ela não usa. Clique nela com a mão vazia, ou com qualquer coisa que não vá na bandeja, para abrir a janela dela.

## Imprimindo por um programa

O Editor, o Paint e o Exceed têm um botão de imprimir, e [[Ctrl]]+[[P]] faz a mesma coisa. Outros programas também imprimem: o QuartzPress ([](jsc:hyperdeck_and_quartzpress)) e o StellarOffice Writer imprimem os documentos deles, e o Planejador de Crafting, o log do Gerenciador de Rede e outros imprimem o que estão mostrando. A janela de impressão abre por cima do programa:

1. Escolha uma impressora na lista das que estão ligadas ao computador. A janela mostra o status dela, onde ela está e quanto papel tem na bandeja.
2. Em Intervalo de páginas, deixe Todas, ou escolha Páginas e diga a primeira e a última.
3. Escolha quantas Cópias você quer e a Orientação: Retrato ou Paisagem.
4. Aperte Imprimir. Antes disso, a janela já mostra quantas folhas da bandeja o documento vai gastar.

Se você tiver mais de uma impressora, a janela já começa na padrão. No Frames 95, a pasta Impressoras mostra todas as do computador: clique com o botão direito numa delas para definir como padrão, pausar a impressão ou limpar a fila.

## Quanto tempo leva uma página

Table: Ticks por página

| Impressora | Ticks por página |
| --- | --- |
| Epsilon FX-80 | 144 ticks |
| Pakard DeskJot 940 | 120 ticks |
| Pakard FotoSmart C4280 | 100 ticks |
| Pakard LaserJot 1102 | 70 ticks |
| Epsilon EcoTonk ET-2720 | 110 ticks |
| Epsilon EcoTonk ET-5880 | 110 ticks |

Um segundo tem 20 ticks. Quanto menos ticks por página, mais rápida é a impressora.

## O papel e a saída

Clique com o botão direito na impressora, com papel na mão, para encher a bandeja. Cada página gasta uma folha. Se o papel acabar, o trabalho fica esperando, com o status "sem papel".

A bandeja guarda uma coisa só de cada vez, e alguns trabalhos pedem outra coisa em vez de papel:

Table: O que vai na bandeja

| Na bandeja | O que imprime |
| --- | --- |
| Papel | Documentos e imagens, e também Mapas Sísmicos ([](jsc:seismic_maps)) |
| Mapas vazios | Cópias de um mapa escaneado |
| Filme Virgem | Os filmes usados para fazer chips e placas ([](jsc:film_printing)) |
| Empty Schematics, com o Create instalado | Schematics do Create, vindos do AutodeckCAD |

Com o Create instalado, o AutodeckCAD consegue imprimir um desenho como um Schematic do Create ([](jsc:autodeckcad)). A impressora usa um Empty Schematic da bandeja, igual à Schematic Table do Create, e o Schematic já sai pronto para o Schematicannon. Se não tiver nenhum na bandeja, o trabalho espera com o status "sem Empty Schematic".

A impressora tem três lugares na saída. Cada cópia pronta de um documento vai para um deles, como um Papel Impresso só, não importa quantas páginas tenha. Quando os três enchem, o status passa a ser "retire as folhas". Pegue as folhas pela janela da impressora: um shift-clique manda a folha para o seu inventário.

## A fila

A fila é a lista de trabalhos esperando para imprimir, e o primeiro é o que está imprimindo agora. Cabem 16 trabalhos nela, e cada um pode pedir de 1 a 99 cópias. Com a fila cheia, a impressora recusa o próximo. Na janela dela, PAUSAR para a impressão, RETOMAR continua, e CANCELAR cancela o trabalho que está imprimindo, mas as folhas que ele já usou não voltam.

A janela de impressão diz como a impressora está: "Pronta", "Imprimindo", "Pausada", "Sem papel" ou "Bandeja de saída cheia", ou então o que falta na bandeja, como em "Precisa de um mapa vazio".

## A janela da impressora

Table: As partes da janela

| Parte | O que mostra |
| --- | --- |
| FILA | Os trabalhos esperando para imprimir. |
| AGORA | O trabalho que está imprimindo. |
| FOLHA | O andamento do trabalho, folha por folha. |
| SAÍDA | Os lugares da saída e as folhas que estão neles. |
| PAPEL | As folhas que sobraram na bandeja, com a nota "folhas da bandeja, uma por página". |
| PAUSAR, RETOMAR, CANCELAR | Botões para parar a impressão, continuar ou cancelar o trabalho. |

## Imprimindo pela linha de comando

Também dá para mandar um arquivo para a impressora com um comando. No prompt do MC-DOS é o PRINT, e no shell do Linux, do FreeBSD e do UNIX System V é o lp. Cada um está explicado por completo no livro do MC-DOS ([](jsc:dos_printing)) e nos livros de Linux ([](jsc:printing)).

A {{table}} mostra os comandos de impressão.

Table: Os comandos de impressão

| Comando | Sistema | O que faz |
| --- | --- | --- |
| `PRINT` | MC-DOS | Imprime arquivos de texto enquanto você faz outra coisa. |
| `lp` | Linux, FreeBSD e UNIX System V | Manda arquivos para uma impressora. A opção -d diz qual impressora, e a -n, quantas cópias. |
| `lpstat` | Linux, FreeBSD e UNIX System V | Mostra a fila de impressão e se cada impressora está parada. |

Para o lp, cada impressora tem um nome, que você passa com -d. O mesmo nome começa o número do pedido que o lp responde: o nome, um traço e um número.

Table: O nome de cada impressora no lp

| Impressora | Nome no lp |
| --- | --- |
| Epsilon FX-80 | `epsilon` |
| Pakard DeskJot 940 | `deskjot` |
| Pakard FotoSmart C4280 | `fotosmart` |
| Pakard LaserJot 1102 | `laserjot` |
| Epsilon EcoTonk ET-2720 | `ecotonk` |
| Epsilon EcoTonk ET-5880 | `ecotonk5880` |

## Copiando mapas e livros

Um scanner consegue transformar um mapa num arquivo .map ([](jsc:scanners)), e a impressora faz o caminho de volta: coloque mapas vazios na bandeja, mande imprimir o arquivo por um programa, pelo PRINT ou pelo lp, e sai o mesmo mapa, já desenhado. Sem mapa vazio na bandeja, o trabalho espera com o status "sem mapa vazio". Um .map só imprime no mundo do scanner que leu ele.

Já livros não saem por aqui: só quem imprime livro é a Impressora de Grande Escala, que é uma máquina à parte ([](jsc:large_scale_printer)).

## Como fazer

A bancada de cada era monta a impressora dela ([](jsc:electronics_workbench)). Aqui está a receita de cada era, da mais antiga à mais nova.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_printer
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_printer
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_printer
```

```recipes
type: jsc:standard_electronics
making: jsc:printer
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_printer
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_printer
```

## Se algo der errado

> [!PROBLEM] Não sai nada.
> Olhe o status. "sem papel" quer dizer que não tem papel na bandeja, então coloque mais. "sem mapa vazio", "sem Filme Virgem" e "sem Empty Schematic" dizem o que o trabalho precisa no lugar do papel. "retire as folhas" quer dizer que a saída está cheia, então tire as folhas de lá.

> [!PROBLEM] Nenhuma impressora está ligada a este computador.
> Ligue a impressora ao computador com um cabo periférico ([](jsc:peripheral_cables)).

> [!PROBLEM] O jogo diz "A bandeja de papel está cheia".
> Não cabe mais nada na bandeja, ou ela está com outra coisa, como mapas vazios. Tire o que está nela pela janela da impressora: um shift-clique manda para o seu inventário.

> [!PROBLEM] A impressora diz que não aceita mais documentos: a fila está cheia.
> Espere a fila andar, ou cancele o trabalho com CANCELAR.

> [!PROBLEM] Uma imagem colorida saiu em preto e branco.
> Use uma impressora que imprima em cores: a da Legacy, a da Transition, a da Advanced ou a da Exa.

> [!PROBLEM] O comando lp diz que o destino é "non-existent".
> Use o nome de uma impressora ligada ao computador. O lpstat mostra quais são.

> [!PROBLEM] O arquivo não é um mapa que um scanner deste mundo leu.
> Um .map só imprime do jeito que foi escaneado, neste mundo. Se ele foi alterado, ou veio de outro mundo, não imprime.

> [!SEE] jsc:peripheral_cables, jsc:dos_printing, jsc:printing
