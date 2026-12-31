---
section: editions
order: 232
---
# Frames 11

O Frames 11 é a quinta edição, a da era Advanced. Ele precisa de um computador Advanced ou mais novo e ocupa 20.480 MB, que são 80 itens de um disco Advanced. Só o Frames 12 ocupa mais.

Ele se instala de um pen drive, que vai na [Dock Station](jsc:dock_station) ou numa porta USB da frente do gabinete ([](jsc:case_front)), e segura 8.192 MB de RAM para ele.

O pen drive aparece num baú das construções abandonadas da Advanced ([](jsc:abandoned_buildings)), e um Programador Mestre também vende ([](jsc:computer_villagers)).

```table
{"caption": "O Frames 11 em resumo", "rows": [[{"words": "Era mínima"}, {"words": "Advanced"}], [{"words": "Mídia de instalação"}, {"words": "Pen drive, na Dock Station"}], [{"words": "Ocupação"}, {"amount": 20480, "unit": "MB"}], [{"words": "RAM própria"}, {"amount": 8192, "unit": "MB"}], [{"words": "Versão que ele informa"}, {"words": "Frames NT 10.0"}]]}
```

```drawing jsc:desktop 97 O Frames 11, com a barra de tarefas centralizada.
{"system":"jsc:frames_11"}
```

## Instalando o Frames 11

1. Espetar o pen drive do Frames 11 na Dock Station e iniciar o computador por ele. Se ele não iniciar, abrir o Menu de Inicialização ([](jsc:boot_menu)).
2. Na página "Instalar o Frames 11", apertar Avançar.
3. Na página "Onde você quer instalar o Frames 11?", escolher um disco.
4. Na página "Nomeie este PC", dar um nome ao computador.
5. Esperar a cópia, que tem o título "Instalando Frames 11" e passa por "Copiando arquivos", "Criando as pastas do sistema", "Adicionando os programas embutidos" e "Configurando a entrada de boot".
6. Quando aparecer "O Setup terminou.", tirar o pen drive e apertar Reiniciar.

As páginas do instalador são cartões claros, com uma pergunta em cada um. Todas estão explicadas em [](jsc:frames_setup_7_10_11).

## O que só ele tem

O visual é o moderno: uma barra de tarefas escura, com tudo no centro, e um menu Iniciar que flutua acima dela, com uma caixa de pesquisa, os programas fixados e os últimos arquivos que você abriu ([](jsc:start_menus)). O menu do botão direito é um cartão claro. Num arquivo, o que mais se usa, como Renomear e Excluir, fica lado a lado no alto dele, cada um com uma figurinha.

O programa de arquivos é o Explorador de Arquivos, como no Frames 10, só que com uma barra de comandos no lugar da faixa de opções: Novo, depois Recortar, Copiar, Colar, Renomear, Compartilhar e Excluir em figuras, e depois Ordenar, Exibir e Filtro. Ele abre no Início, que tem uma Galeria, e o Este Computador mostra só as unidades ([](jsc:file_explorer)).

O Gerenciador de Dispositivos é o plano, moderno. Os efeitos ficam em Personalizar > Efeitos visuais, numa chave só, "Efeitos de animação", com a explicação "Janelas abrem, fecham e minimizam com movimento, os painéis deslizam". A ajuda é a janela Obter Ajuda ([](jsc:frames_help)). O navegador é o Ledge.

Num computador novo, ele diz "Oi.", como o Frames 10. Quando ele inicia, a legenda do som é "Frames 11 toca", e quando algo dá errado é "Erro do Frames 11". A tela de abertura é quase preta, com a marca do fabricante no meio e um anel de pontos girando embaixo.

## O Megashell

O Frames 11 vem com dois shells: o Prompt de Comando, que toda edição tem ([](jsc:command_prompt)), e o Megashell, um programa separado, no menu Iniciar. O Megashell apareceu no Frames 7, e desde então toda edição vem com os dois.

> [!DEFINE] Megashell
> O segundo shell do Frames, do Frames 7 em diante: um prompt com comandos próprios, ao lado do Prompt de Comando.

Também dá para digitar megashell no Prompt de Comando. Os comandos dele estão na página [](jsc:programs_by_name).

## Encaixe nas bordas

O encaixe nas bordas ajeita uma janela contra a borda da tela. Ele existe no Frames 11 e no 12, e também nas áreas de trabalho KDE, GNOME e Cinnamon do Linux ([](jsc:unix_desktops)). No Frames 95, no XP, no 7 e no 10, não.

> [!DEFINE] Encaixe nas bordas
> Ajeitar uma janela contra a borda da tela ao soltar ela ali.

> [!DEFINE] Área útil
> A parte da tela que a barra de tarefas não cobre.

O lugar em que você solta decide o que acontece. O que conta é a seta do mouse, e não a borda da janela:

Table: As bordas e o que cada uma faz

| Onde você solta | O que a janela faz |
| --- | --- |
| A até 4 pixels do topo da área útil | Maximiza, e ocupa a área útil toda. |
| A até 4 pixels da borda esquerda da tela | Ocupa a metade esquerda da área útil. |
| A até 4 pixels da borda direita da tela | Ocupa a metade direita da área útil. |
| Em qualquer outro lugar | Fica onde você soltou. |

Ela só encaixa quando você solta, não enquanto arrasta. Então leve a seta até a borda e aí solte o botão do mouse.

Uma janela maximizada desse jeito, quando você restaura, volta para o lugar e o tamanho que tinha. Já uma que ocupa metade da tela fica desse tamanho até você redimensionar.

## A página GPU

A página GPU fica no Gerenciador de Tarefas e mostra a GPU do computador, que é a placa que desenha a imagem dos monitores. O Frames 10 e o 12 têm a mesma página. Nela você vê o quanto a placa está ocupada, e quais monitores e janelas estão usando a memória de vídeo. É o lugar para olhar quando um monitor não acende ou um programa gráfico não abre.

> [!DEFINE] Memória de vídeo
> A memória da placa de vídeo, que os monitores e as janelas gráficas usam.

Table: O que a página GPU mostra

| Parte da página | O que ela diz |
| --- | --- |
| Título e nome da placa | GPU e, à direita, em letra pequena, o nome da placa. |
| Gráficos dos motores | O quanto cada um dos quatro motores da placa está ocupado, em por cento: 3D, Cópia, Decodificação de Vídeo e Computação. |
| Gráfico da memória | O quanto a memória está cheia: "Uso de memória dedicada da GPU" para uma placa, ou "Uso de memória compartilhada da GPU" para gráficos integrados. |
| Utilização | O quanto a placa está ocupada, em por cento. |
| Memória dedicada, ou Memória compartilhada | A memória em uso, e o total. |
| Núcleos | Quantos núcleos ela tem, e a velocidade deles em MHz ou GHz. |
| Slot | O slot PCI Express (PCIe) em que a placa está, ou "No processador" para gráficos integrados. |
| Usada por | Uma linha para cada monitor ou janela gráfica que usa a memória de vídeo, com o quanto usa. |

A página mostra a primeira placa de vídeo do computador. Se não houver placa, ela mostra os gráficos do processador, quando ele tem, e aí a memória é dividida com o computador.

A utilização sobe com duas coisas: a memória cheia soma até 50 por cento, e cada janela gráfica aberta soma 20 por cento. Ela fica em 0 por cento quando ninguém usa a memória de vídeo, e nunca passa de 100 por cento. Um minerador de Teracoin trabalhando é um caso à parte: ele deixa o motor de Computação quase no máximo, em 97 por cento.

Um monitor aceso usa a memória de vídeo em blocos. Uma janela gráfica usa um quarto de um bloco, ou um bloco inteiro quando ocupa a tela toda. No monitor, o tamanho do bloco depende da era do monitor. Na janela, da era do computador.

```table
{"caption": "Memória de vídeo por era", "heads": ["Era", "Um bloco de monitor", "Janela", "Janela em tela cheia"], "rows": [[{"words": "Vintage"}, {"amount": 256, "unit": "KB"}, {"amount": 64, "unit": "KB"}, {"amount": 256, "unit": "KB"}], [{"words": "Legacy"}, {"amount": 4, "unit": "MB"}, {"amount": 1, "unit": "MB"}, {"amount": 4, "unit": "MB"}], [{"words": "Transition"}, {"amount": 16, "unit": "MB"}, {"amount": 4, "unit": "MB"}, {"amount": 16, "unit": "MB"}], [{"words": "Standard"}, {"amount": 64, "unit": "MB"}, {"amount": 16, "unit": "MB"}, {"amount": 64, "unit": "MB"}], [{"words": "Advanced"}, {"amount": 256, "unit": "MB"}, {"amount": 64, "unit": "MB"}, {"amount": 256, "unit": "MB"}], [{"words": "Exa"}, {"amount": 1024, "unit": "MB"}, {"amount": 256, "unit": "MB"}, {"amount": 1024, "unit": "MB"}]]}
```

Esses tamanhos são estimativas. A tabela dá o bloco de 16 cores, e um monitor Vintage que só mostra preto e branco usa 64 KB por bloco. A página escreve em KB o que tem menos de 1 MB, em MB o que tem menos de 1 GB, e daí para cima em GB, com uma casa depois da vírgula.

## Se algo der errado

> [!PROBLEM] O instalador diz "O Frames 11 precisa de hardware da era Advanced ou mais recente; esta máquina é da era Standard."
> Um computador Standard não roda o Frames 11. O Frames 10 roda ([](jsc:frames_10)).

> [!PROBLEM] Uma janela solta no meio da tela não encaixa.
> Só as bordas da tabela encaixam uma janela. Arraste até a seta chegar numa delas, e solte.

> [!PROBLEM] Uma janela não encaixa no Frames 10.
> O Frames 10 não tem encaixe nas bordas. Mova e redimensione a janela na mão.

> [!PROBLEM] O monitor diz "O computador não tem saída de vídeo: instale uma placa de vídeo".
> Coloque uma placa de vídeo no computador ([](jsc:graphics_cards)).

> [!PROBLEM] O monitor fica apagado e diz "Memória de vídeo insuficiente". Ele acende quando a placa tiver espaço.
> Desligue outro monitor, ou use uma placa com mais memória ([](jsc:graphics_cards)).

> [!PROBLEM] Uma janela gráfica não abre, e a área de trabalho diz "Memória de vídeo insuficiente".
> Desligue um monitor ou feche um programa gráfico.

> [!PROBLEM] A página GPU diz "Este computador não tem gráficos."
> O computador não tem placa de vídeo, e o processador também não tem gráficos. Coloque uma placa de vídeo ([](jsc:graphics_cards)).

> [!SEE] jsc:graphics_cards, jsc:monitors, jsc:frames_10, jsc:frames_12
