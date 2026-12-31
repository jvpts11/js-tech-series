---
section: desktop_apps
order: 82
icon: jsc:monitor
---
# Calculadora, Paint e Exceed

Aqui estão três programas da área de trabalho que lidam com números e imagens: a Calculadora faz contas, o Paint desenha, e o Exceed é uma planilha que consegue perguntar à rede o que ela tem guardado.

A Calculadora já vem com toda área de trabalho. Os outros dois você instala ([](jsc:programs)). Os discos deles estão nas construções abandonadas da era de cada um ([](jsc:abandoned_buildings)) e também à venda com o Programador ([](jsc:computer_villagers)); se o Mirror da sua rede já tem o programa, dá para instalar pelo nome.

Table: De onde vem cada um

| Programa | Quem faz | Vem em | Nome dele | Precisa de |
| --- | --- | --- | --- | --- |
| Calculadora | Quem fez o seu sistema | A própria área de trabalho | `calc` | Nada mais |
| Paint | Bellwether Labs | Um CD da era Legacy | `paint` | 48 megabytes (MB) de disco |
| Exceed | Midsoft | Um DVD da era Standard | `exceed` | 64 MB de disco; no Frames, o XP ou mais novo |

## A Calculadora

A Calculadora resolve a conta que você digita, com parênteses, potências, raízes, logaritmos e as funções trigonométricas. Use os botões dela ou o teclado, e aperte = ou [[Enter]] para ver a resposta. Cabem no máximo 256 caracteres em uma conta.

Depois da resposta, se você digitar um operador a conta continua a partir dela. Se digitar um número, começa outra.

Table: Teclas da Calculadora

| Tecla | O que faz |
| --- | --- |
| `DEG` | Alterna sin, cos e tan entre graus e radianos. |
| `C` | Limpa a conta. |
| `<-` | Apaga um caractere. A tecla Backspace faz o mesmo. |
| `=` | Mostra a resposta. Enter faz o mesmo. |
| `sin, cos, tan` | As funções trigonométricas. |
| `^` | Eleva um número a uma potência. |
| `sqrt` | A raiz quadrada. |
| `ln` | O logaritmo natural. |
| `log` | O logaritmo na base 10. |
| `!` | O fatorial do número que vem antes. |
| `pi, e` | As constantes pi e e. |

## Se algo der errado

> [!PROBLEM] A tela mostra Erro.
> Confira os parênteses, os sinais e os nomes das funções, e digite a conta de novo.

## Paint

O Paint desenha uma imagem em uma camada só, com uma paleta de 256 cores. Uma imagem nova tem 64 por 48 pixels, e uma que você abre pode ter até 128 por 128. Depois de salva, ela vira um arquivo .pix de mais ou menos 1 KB.

As ferramentas ficam em uma coluna do lado, cada uma em um botão com a sua letra, e as cores em uma faixa embaixo. A faixa não mostra todas de uma vez: gire a roda do mouse para ver o resto.

Table: Ferramentas do Paint

| Ferramenta | Letra | O que faz |
| --- | --- | --- |
| Lápis | P | Desenha com a cor escolhida. |
| Borracha | E | Apaga uma parte da imagem. |
| Preencher | F | Preenche uma área com a cor escolhida. |
| Conta-gotas | D | Pega uma cor da própria imagem. |
| Linha, Retângulo, Elipse | L, R, O | Desenha a forma escolhida. |

O botão direito do mouse apaga, com qualquer ferramenta que desenhe. No alto ficam os botões Novo, Abrir, Salvar, Desfazer, o zoom, Imprimir e Papel de parede. Desfazer volta até 24 passos. Papel de parede põe o seu desenho no fundo da área de trabalho, depois que você salva ele. Imprimir manda a imagem para uma impressora, uma por página ([](jsc:printers)).

O Paint abre três tipos de arquivo: o .pix dele mesmo, um .map lido por um scanner ([](jsc:scanners)), e um .png, que é a foto tirada por um celular. Qualquer um deles é salvo como .pix.

Dá para tirar uma foto da tela também. [[Print Screen]] copia a área de trabalho inteira, e [[Alt]]+[[Print Screen]], só a janela da frente. Abra o Paint e aperte [[Ctrl]]+[[V]]: a imagem abre ali, já num tamanho que o Paint consegue guardar.

Table: Teclas do Paint

| Tecla | O que faz |
| --- | --- |
| `Ctrl+N, Ctrl+O, Ctrl+S, Ctrl+P` | Novo, Abrir, Salvar e Imprimir. |
| `Ctrl+Z, Ctrl+Y` | Desfaz, e refaz o que você desfez. |
| `Ctrl+A` | Seleciona a imagem inteira, com uma linha tracejada em volta. [[Esc]] tira a seleção. |
| `Ctrl+C, Ctrl+X` | Copia a imagem inteira, ou recorta. |
| `Ctrl+V` | Cola a última imagem copiada. |
| `Delete` | Apaga tudo, depois de selecionar. |

## Se algo der errado

> [!PROBLEM] O Paint diz "Salve primeiro" quando você aperta Papel de parede.
> O fundo da área de trabalho é lido de um arquivo, então a imagem precisa ter um. Aperte Salvar, dê um nome a ela, e aperte Papel de parede de novo.

> [!PROBLEM] O Paint diz "Imagem grande demais para salvar".
> Diminua a imagem e salve de novo.

> [!PROBLEM] O Paint diz "Essa imagem é grande demais para abrir aqui".
> Abra uma imagem menor.

> [!PROBLEM] O Paint recusa um arquivo e diz que não é uma imagem.
> Abra um arquivo que termine em .pix, .map ou .png.

## Exceed

O Exceed é uma planilha eletrônica. Ela tem 26 colunas, de A a Z, e 99 linhas, e cada célula tem um nome feito da letra da coluna com o número da linha, como B7. As planilhas são salvas em texto simples separado por vírgulas (.csv).

> [!DEFINE] Célula
> Cada quadradinho da planilha, chamado pela letra da coluna e pelo número da linha.

> [!DEFINE] Fórmula
> O texto de uma célula que começa com um sinal de igual e calcula um valor a partir de outras células.

> [!DEFINE] Célula ativa
> Uma célula cujo número vem da rede, e que por isso aparece em uma cor só dela.

Clique em uma célula e digite: o texto vai para a barra em cima da planilha. [[Enter]] confirma e desce uma célula, e [[Tab]] vai para a da direita. Este exemplo fica de olho no seu ferro:

1. Clique em A1 e digite `Ferro`.
2. Clique em B1, digite `=QTY("iron_ingot")` e aperte [[Enter]].
3. A B1 mostra quantas barras de ferro a rede tem, e o número acompanha o que você guarda e retira.

Uma fórmula usa os quatro sinais da aritmética, parênteses, o sinal de potência, os nomes de outras células e as funções abaixo. Quando ela usa QTY, FREE ou SERVERS, a célula é ativa. Enquanto a planilha tiver alguma célula ativa, o Exceed pergunta de novo à rede a cada 3 segundos, e o botão Atualizar pergunta na hora.

A {{table}} mostra as funções do Exceed:

Table: Funções do Exceed

| Função | O que devolve |
| --- | --- |
| `SUM` | A soma de um intervalo de células, como em =SUM(A1:A9). |
| `MIN` | O menor valor de um intervalo. |
| `MAX` | O maior valor de um intervalo. |
| `AVG` | A média de um intervalo. |
| `COUNT` | Quantos valores tem em um intervalo. |
| `QTY("item_id")` | Quantos de um item a rede tem guardados. O id do item vai entre aspas, e um id sem o nome de um mod na frente é do próprio Minecraft. |
| `FREE()` | Quantos itens ainda cabem nos servidores da rede. |
| `SERVERS()` | Quantos servidores estão na rede. |

Quando não dá para calcular uma célula, ela mostra um destes erros:

Table: Erros em uma célula

| Aparece | O que significa |
| --- | --- |
| `#ERR` | Não dá para calcular a fórmula: ela está mal escrita, cita uma célula que não existe ou usa uma função desconhecida. |
| `#LOOP` | A célula depende dela mesma, direto ou passando por outras células. |
| `#NONE` | A célula pergunta à rede algo que a máquina ainda não respondeu. |

Os botões do Exceed são Abrir, Salvar, Salvar Como, Imprimir e Atualizar. [[Ctrl]] e [[S]] salva, e [[Ctrl]] e [[P]] imprime as células em uso como uma tabela.

## Se algo der errado

> [!PROBLEM] O Exceed diz "Planilha muito grande para salvar".
> Apague as células de que você não precisa e salve de novo.

> [!PROBLEM] O Exceed pergunta se pode abrir outra planilha e perder as suas alterações.
> Responda que não, e salve a planilha antes.

> [!PROBLEM] Uma célula mostra #ERR.
> Confira os parênteses, os nomes das funções e os nomes das células na fórmula.

> [!PROBLEM] Uma célula mostra #LOOP.
> Tire da fórmula a referência que leva de volta à própria célula.

> [!PROBLEM] Uma célula mostra #NONE.
> O computador não está em nenhuma rede, ou a resposta ainda não chegou. Espere alguns segundos e depois confira o cabo de rede dele ([](jsc:first_network)).

> [!PROBLEM] Uma célula com QTY mostra 0, mas você sabe que a rede tem o item.
> O id está errado: um id que ninguém conhece conta como nenhum guardado. Confira a escrita e, se o item for de um mod, coloque o nome do mod na frente, como em `jsc:cd_rom`.

> [!SEE] jsc:programs, jsc:help_on_a_computer
