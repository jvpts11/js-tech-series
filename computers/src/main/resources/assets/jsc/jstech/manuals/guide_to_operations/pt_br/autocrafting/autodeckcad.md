---
section: autocrafting
order: 152
---
# AutodeckCAD

O AutodeckCAD é o programa de projeto da Autodeck. Nele você desenha uma construção bloco por bloco, em 3D, vê quanto material ela leva e quanto a rede tem, pede para a rede o que falta e manda o desenho para um Projetor de Estruturas, que mostra tudo no mundo para você construir por cima ([](jscore:structure_projector)).

É um programa profissional, e por isso exige dois núcleos de processador. Nas eras mais antigas cada processador tem um núcleo só, então ele vai em um Computador Workstation, que aceita dois processadores ([](jsc:workstation_computers)). Já um computador comum de uma era mais nova dá conta sozinho, como na vida real. Ele roda no MC-DOS e em qualquer Frames, e em nenhuma outra família de sistemas.

Como é um programa da era Vintage, ele vem em disquete. O disquete aparece nas construções abandonadas dessa era ([](jsc:abandoned_buildings)), e um Programador pode ter ele para vender já no primeiro nível ([](jsc:computer_villagers)). Os desenhos são salvos em arquivos `.adk`.

## A cara dele em cada era

O AutodeckCAD vai mudando com o tempo, como o programa de verdade mudou.

| Era | Sistema | Como ele é |
| --- | --- | --- |
| Vintage | MC-DOS | A tela inteira em verde, o desenho só em linhas e o menu à direita ([](jsc:dos_autodeck)) |
| Legacy | Frames 95 e XP | AutodeckCAD 2002: menus, barras de ferramentas, fundo preto e a paleta de ferramentas à direita |
| Transition | Frames 7 | AutodeckCAD 2010: a faixa de opções clara |
| Standard | Frames 10 | A faixa de opções escura |
| Advanced | Frames 11 | Visual plano, azul-acinzentado, com a linha de comando flutuando sobre o desenho |
| Exa | Frames 12 | Uma barra de ferramentas em volta de um volume de vidro, e o Assist |

## Seu primeiro desenho

1. Colocar no inventário os blocos que você quer usar e abrir o AutodeckCAD.
2. Clicar em um bloco na lista da esquerda, que passa a ser o bloco do desenho.
3. Escolher Preencher e clicar em dois cantos do piso. A área entre eles se enche com o seu bloco.
4. Escolher Parede e clicar onde ela começa e onde ela termina.
5. Olhar a lista de materiais, à direita, e apertar Pedir o que falta.
6. Apertar Enviar ao projetor e construir onde os fantasmas aparecem.

## Desenhando

Na esquerda da janela ficam os blocos do seu inventário. Clique em um para desenhar com ele. O que vai para o desenho é uma cópia, então nada sai do seu inventário.

- **Bloco** coloca um bloco onde você clicar: no piso da camada em que você está, ou encostado na face de outro bloco.
- **Preencher** pede dois cantos e enche a caixa entre eles. Para uma caixa oca, digite `FILL` e depois `H` no primeiro canto.
- **Parede** pede dois pontos e levanta uma parede entre eles, na camada em que você está.
- Shift-clique seleciona blocos. **Mover**, **Copiar**, **Espelhar**, **Girar** e **Apagar** mexem nos que estão selecionados.
- O botão direito apaga o bloco que está embaixo do mouse.
- Arraste para girar a vista, arraste com o botão direito ou o do meio para mover ela, e use a roda do mouse para chegar mais perto. Um clique duplo volta a vista para o começo.

No grupo **Camadas** você escolhe em qual camada trabalha. **Ocultar acima** esconde as que estão por cima dela, e **Fantasma abaixo** mostra as de baixo bem claras.

## A linha de comando

Tudo também pode ser digitado na linha de comando, como nos programas de projeto da época. Um ponto é `x,y,z`, ou só `x,z`, na camada em que você está. Se você digitar um comando sem os pontos, ele pergunta, e um clique no desenho já responde. `HELP` mostra todos os comandos.

| Comando | O que ele faz |
| --- | --- |
| `BLOCK x,y,z` | Coloca um bloco |
| `FILL x,y,z x,y,z [HOLLOW]` | Faz uma caixa, cheia ou oca |
| `WALL x,z x,z [altura]` | Faz uma parede na camada em que você está |
| `ERASE x,y,z x,y,z`, `ERASE PICKED` | Esvazia uma caixa, ou apaga os blocos selecionados |
| `SELECT x,y,z x,y,z`, `SELECT ALL`, `SELECT NONE` | Seleciona os blocos de uma caixa, todos os blocos, ou nenhum |
| `MOVE dx,dy,dz`, `COPY dx,dy,dz` | Move ou copia os blocos selecionados |
| `MIRROR X`, `MIRROR Z` | Espelha os blocos selecionados |
| `ROTATE 90` | Gira os blocos selecionados em 90, 180 ou 270 graus |
| `LAYER n` | Muda de camada |
| `USE stone_bricks` | Passa a desenhar com um bloco, pelo id ou pelo nome |
| `UNDO` | Desfaz a última ação |
| `BOM`, `REQUEST` | Mostra a lista de materiais, e pede o que falta |
| `PROJECT`, `SAVE`, `EXPORT`, `ZOOM` | Envia ao projetor, salva, exporta e mostra o desenho inteiro |

## A lista de materiais

Na direita da janela você vê o que o desenho leva, comparado com o estoque da rede: em verde o que a rede tem, em vermelho o que falta. **Pedir o que falta** manda uma Operação para cada bloco que está faltando. A rede crafta o bloco, ou busca em uma rede federada que crafta para os pedidos dela, e guarda no armazenamento. Só lembre que, para craftar um bloco, ela precisa do padrão dele ([](jsc:patterns)).

## Enviando ao projetor

Passe um cabo periférico do computador até um dos lados de um Projetor de Estruturas. **Enviar ao projetor** lista os projetores que estão nesse cabo e onde cada um está. Você escolhe como ele vai mostrar o desenho: girado, espelhado, com todas as camadas ou camada por camada, e se mostra só o que falta. Ele continua mostrando até você enviar outro desenho ou desligar, com o nome do desenho e o do AutodeckCAD por cima.

## Salvando e exportando

**Gravar** salva o desenho em um arquivo `.adk`, com a vista do jeito que você deixou. Para abrir de novo, basta abrir o arquivo na janela Arquivos.

Na aba **Saída** você tem **Plotar**, que salva a lista de materiais em um arquivo de texto, e **Exportar**, com três formatos:

- **Desenho (.adk)**, para abrir em outro AutodeckCAD.
- **Esquema do Create, impresso**: com o Create instalado, a impressora da rede imprime um Schematic em um Empty Schematic que esteja na bandeja dela, pronto para um Schematicannon.
- **Esquema do Create, salvo**: com o Create instalado, o esquema vai para a sua pasta de esquemas, de onde uma Schematic Table pode pegar.

Um Schematicannon encostado na face de itens de um Uplink Logístico pega os blocos direto do armazenamento da rede, como um Packager faria ([](jsc:create)). Então peça antes o que estiver faltando.

## O Assist, na Exa

No Frames 12, com um processador neural forte o bastante para o Autopilot, o AutodeckCAD tem o **Assist**. Você diz na linha de comando, em inglês, o que quer, como "a gatehouse, nine by seven, battlements, a spruce floor, the stone I have in storage", que pede uma guarita de nove por sete, com ameias, piso de pinheiro e a pedra que a rede tiver. Ele faz três versões, cada uma com uma pedra diferente, e diz o que falta na rede para cada uma. Escolha uma, aperte **Usar este rascunho** e envie ao projetor.

## Se algo der errado

> [!PROBLEM] O AutodeckCAD não instala.
> Ele exige dois núcleos de processador. Instale em um Computador Workstation com os dois processadores no lugar, ou em um computador de uma era mais nova, com um processador de vários núcleos.

> [!PROBLEM] A lista de materiais não tem estoque para comparar.
> O computador não está em rede nenhuma. Ligue ele a uma ([](jsc:first_network)).

> [!PROBLEM] Ele diz "A rede não consegue craftar nem buscar o que falta".
> A rede não tem padrão para esses blocos. Dê os padrões a ela, ou coloque você mesmo os blocos no armazenamento.

> [!PROBLEM] Enviar ao projetor não lista nenhum projetor.
> Passe um cabo periférico deste computador até um dos lados do Projetor de Estruturas, e não até a frente ou a traseira.

> [!PROBLEM] Os formatos do Create estão apagados.
> Eles só funcionam com o Create instalado.

> [!PROBLEM] O Assist diz que não roda aqui.
> Ele precisa do Frames 12 e de um processador neural de 40 TOPS ou mais.
