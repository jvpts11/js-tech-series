---
section: autocrafting
order: 152
---
# AutodeckCAD

O AutodeckCAD é o programa de desenho técnico da Autodeck. Você desenha uma estrutura bloco a bloco numa vista 3D, vê o que ela leva contra o estoque da rede, pede à rede o que falta e envia o desenho a um Structure Projector, que o mostra no mundo como guia de construção.

É um programa profissional: pede dois processadores, como os de um Workstation Computer, por isso se instala num Workstation Computer da sua era. Um computador comum de uma era posterior alcança uma versão antiga, como acontece com um de verdade. Ele grava seus desenhos como arquivos `.adk`.

## A cara em cada era

O AutodeckCAD muda com o seu tempo, como o seu equivalente de verdade mudou.

| Era | Sistema | Como ele é |
| --- | --- | --- |
| Vintage | MC-DOS | A tela inteira em verde, o desenho em wireframe, o menu de tela à direita ([](jsc:dos_autodeck)) |
| Legacy | Frames XP | AutodeckCAD 2002: menus, barras de ferramentas, área de desenho preta, a paleta de ferramentas à direita |
| Transition | Frames 7 | AutodeckCAD 2010: a faixa de opções clara |
| Standard | Frames 10 | A faixa de opções escura |
| Advanced | Frames 11 | Plano e azul-acinzentado, a linha de comando flutuando sobre o desenho |
| Exa | Frames 12 | Um trilho de ferramentas em volta de um volume de vidro, e o Assist |

## Desenhar

À esquerda da janela estão os blocos do seu inventário. Clique num para desenhar com ele. Um clique no desenho desenha uma cópia: nada sai do seu inventário.

- **Bloco** desenha um bloco onde você clica: no chão da camada em que você trabalha, ou encostado à face de um bloco clicado.
- **Preencher** pede dois cantos e preenche a caixa entre eles. Digite `FILL` e depois `H` no primeiro canto para uma caixa oca.
- **Parede** pede dois pontos e levanta uma parede entre eles na camada em que você trabalha.
- Clique com Shift nos blocos para escolhê-los. **Mover**, **Copiar**, **Espelhar**, **Girar** e **Apagar** agem sobre os blocos escolhidos.
- Um clique com o botão direito apaga o bloco sob o ponteiro.
- Arraste para girar a vista, arraste com o botão direito ou do meio para deslocá-la, e use a roda para aproximá-la. Um clique duplo devolve a vista ao início.

O grupo **Camadas** diz em que camada você trabalha. **Ocultar acima** esconde as camadas acima dela, e **Fantasma abaixo** mostra as de baixo em tom pálido.

## A linha de comando

Tudo pode ser digitado na linha de comando, como num programa de desenho técnico da época. Um ponto é `x,y,z`, ou `x,z` na camada em que você trabalha. Um comando digitado sem os seus pontos pede por eles, e um clique no desenho responde.

| Comando | O que faz |
| --- | --- |
| `BLOCK x,y,z` | Um bloco |
| `FILL x,y,z x,y,z [HOLLOW]` | Uma caixa, cheia ou oca |
| `WALL x,z x,z [altura]` | Uma parede na camada em que você trabalha |
| `ERASE x,y,z x,y,z`, `ERASE PICKED` | Esvazia uma caixa, ou os blocos escolhidos |
| `MOVE dx,dy,dz`, `COPY dx,dy,dz` | Move ou copia os blocos escolhidos |
| `MIRROR X`, `MIRROR Z` | Espelha os blocos escolhidos |
| `ROTATE 90` | Gira os blocos escolhidos, 90, 180 ou 270 graus |
| `LAYER n` | Passa a trabalhar noutra camada |
| `USE stone_bricks` | Desenha com um bloco, pelo id ou pelo nome |
| `UNDO` | Desfaz a última ação |
| `BOM`, `REQUEST` | A lista de materiais, e Pedir o que falta |
| `PROJECT`, `SAVE`, `EXPORT`, `ZOOM` | Enviar ao projetor, gravar, exportar, ver o desenho inteiro |

## A lista de materiais

À direita da janela está o que o desenho leva contra o estoque da rede: verde onde o estoque cobre, vermelho onde falta. **Pedir o que falta** envia uma Operation para cada bloco em falta. A rede fabrica-o, ou busca-o numa rede federada que fabrica para as suas encomendas, para o seu armazenamento.

## Enviar ao projetor

Passe um cabo periférico do Workstation Computer até um dos lados de um Structure Projector. **Enviar ao projetor** lista os projetores no cabo e onde cada um está. Escolha como ele mostra o desenho: a rotação, espelhado ou não, todas as camadas ou camada por camada, e só o que falta. O projetor mostra o desenho até outro ser enviado ou ele ser desligado, com o nome do desenho e o do AutodeckCAD por cima.

## Gravar e exportar

**Gravar** escreve o desenho num arquivo `.adk`, com a vista como você a deixou. Abrir o arquivo na janela Arquivos abre o AutodeckCAD.

A aba **Saída** tem **Plotar**, que escreve a lista de materiais num arquivo de texto, e **Exportar**:

- **Desenho (.adk)**, para outro AutodeckCAD.
- **Esquema do Create, impresso**: com o Create instalado, a impressora da rede imprime um Schematic num Empty Schematic da sua bandeja, pronto para um Schematicannon.
- **Esquema do Create, gravado**: com o Create instalado, o esquema vai para a sua própria pasta de esquemas, para uma Schematic Table enviar.

Um Schematicannon encostado à face de itens de um Logistics Uplink tira os blocos diretamente do armazenamento da rede, como faz um Packager. Peça o que falta primeiro.

## O Assist, no Exa

No Frames 12, com um processador neural forte o bastante para o Autopilot, o AutodeckCAD tem o **Assist**. Diga-lhe o que rascunhar na linha de comando, como "a gatehouse, nine by seven, battlements, a spruce floor, the stone I have in storage". Ele faz três variantes, cada uma noutra pedra, e diz o que falta a cada uma no estoque da rede. Escolha uma, aperte **Usar este rascunho** e envie-a ao projetor.

## Se algo der errado

> [!PROBLEM] O AutodeckCAD não instala.
> Ele pede dois processadores. Instale-o num Workstation Computer, ou num computador de uma era posterior.

> [!PROBLEM] Enviar ao projetor não lista nenhum projetor.
> Passe um cabo periférico deste computador até um lado do Structure Projector, não a frente nem a traseira.

> [!PROBLEM] Os formatos do Create estão apagados.
> Eles precisam do Create instalado.

> [!PROBLEM] O Assist diz que não roda aqui.
> Ele roda no Frames 12 com um processador neural de 40 TOPS ou mais.
