---
section: launch_operations
order: 1
icon: jsspace:hangar_terminal
covers: [jsspace:hangar_terminal, jsspace:hangar_wall, jsspace:hangar_frame, jsspace:hangar_roof, jsspace:hangar_window, jsspace:hangar_floor, jsspace:hangar_lamp, jsspace:bay_door, jsspace:control_floor, jsspace:control_step, jsspace:step_railing, jsspace:hangar_console, jsspace:door_console, jsspace:console_chair, jsspace:design_table, jsspace:status_board, jsspace:personnel_door, jsspace:ceiling_light, jsspace:loading_dock, jsspace:crane_bridge, jsspace:crane_hoist, jsspace:crane_rail, jsspace:work_platform]
---
# Hangar de Foguetes

## O que é

O Hangar de Foguetes é o prédio onde o seu foguete nasce. Você desenha ele numa tela, e uma ponte rolante monta tudo, já de pé, como acontece no Vehicle Assembly Building de verdade. O prédio tem um tamanho só, com um vão de 29 blocos de largura, 37 de comprimento e 108 de altura, e nele cabem foguetes de até 96 blocos de altura e 17 de largura.

Na parede do fundo fica a porta, em dois degraus: embaixo, uma parte de 25 blocos de largura por 12 de altura, por onde passam o transportador e o deck da plataforma, e em cima uma fenda de 17 blocos de largura que vai até a altura 106, para o foguete e a torre. Encostada numa das paredes compridas está a sala de controle, com uma fileira de consoles de frente para o vão, uma cadeira em cada um e o Terminal do Hangar no meio deles. No fim da fileira fica o Console da Porta do Hangar, no fundo, em cima de um degrau, a Mesa do Projeto de Foguete, e na parede do lado, o Painel de Status. A doca de carga fica do lado de fora da sala, e as Portas de Pessoal abrem com um clique.

## Para que serve

Para montar o foguete em cima da [plataforma móvel](jsspace:launcher) dele. Depois é o [transportador](jsspace:crawler) que leva os dois pela porta até a [base de lançamento](jsspace:launch_pad). O terminal também guarda até 16 projetos seus.

> [!DEFINE] Estágio
> Um pedaço do foguete com motor e tanques próprios. Quando o propelente dele acaba, ele se solta, para o resto do foguete não carregar peso à toa.

> [!DEFINE] Delta-v
> É o quanto o foguete ainda consegue mudar de velocidade, em metros por segundo. Pense nele como o combustível de uma viagem: cada trecho tem um preço em delta-v, e um estágio dá mais quando leva mais propelente e menos peso.

## Como conseguir

No menu criativo, aba J's Space.

## Como usar

```multiblock
id: jsspace:rocket_hangar
caption: O Hangar de Foguetes, pronto
height: 180
yaw: -145
```

1. Monte o prédio seguindo o fantasma de um [Projetor de Estruturas](jscore:structure_projector), ou use um [Construtor de Multiblocos](jscore:multiblock_builder) no projetor, que ele monta para você. O piso fica enterrado no nível do chão, com as duas faixas de cascalho do transportador.
2. Deixe o Terminal do Hangar por último, no lugar dele na fileira de consoles. É aí que o prédio se forma: os consoles e o Painel de Status acendem, e a ponte rolante ganha a forma dela.
3. Clique no terminal ou na Mesa do Projeto de Foguete para abrir o Projeto de Foguete. Arraste as peças das gavetas até os nós verdes e, quando terminar, use Confirmar e montar ([[E]]). Se quiser boosters, ponha o espelho em um, dois ou quatro, arraste um motor até o nó do lado do motor do primeiro estágio, e depois um tanque em cima: ele vai para todos de uma vez.
4. Mande os blocos pela Doca de Carga, com um funil ou um cano, e a ponte rolante vai colocando. Ou coloque você mesmo, seguindo o holograma. A plataforma embaixo do foguete já faz parte do projeto.
5. Ponha Plataformas de Trabalho em volta do foguete para alcançar as partes altas. O guarda-corpo de cada uma fica na borda para onde você estava olhando, se não tiver outra plataforma ali.
6. Para abrir a porta do hangar, clique na parte de cima da tela do Console da Porta do Hangar, e para fechar, na parte de baixo. Ela leva cinco segundos. Quando o transportador passa, ela abre sozinha.

### O primeiro foguete

A {{table}} é um foguete pequeno, com peças de três blocos de largura, que leva um jogador até a órbita e traz ele de volta. A tela dá uns 9.890 m/s de delta-v para ele, e a subida do Overworld até a órbita baixa pede 9.400.

Table: Um primeiro foguete, de cima para baixo

| Peça | Altura |
| --- | --- |
| Cápsula | 3 blocos |
| Tanque | 5 camadas |
| Motor de Vácuo | 3 blocos |
| Anel de Separação | 1 bloco |
| Tanque | 14 camadas |
| Motor de Nível do Mar | 2 blocos |

1. Comece arrastando o Motor de Nível do Mar, porque o foguete é montado de baixo para cima.
2. Arraste um Tanque para cima dele e estique com a ferramenta Esticar até ficar com 14 camadas. Siga a lista do mesmo jeito, subindo.
3. Olhe a placa da direita. Ela mostra o delta-v de cada estágio, se o foguete sai do chão e, em Destinos, quanto sobra ou falta para chegar a cada lugar. O letreiro embaixo muda para Pronto quando dá para montar.
4. Dê um nome ao projeto e salve com [[S]]. Os projetos salvos ficam em [[L]].

Na tela, o botão direito do mouse gira a vista, a rodinha aproxima, e [[Ctrl]]+[[Z]] desfaz.

> [!SEE] jsspace:launcher, jsspace:launch_panel

## O que pode dar errado

> [!PROBLEM] O terminal abre uma tela de máquina em vez do Projeto de Foguete.
> O prédio não está completo. A própria tela diz qual bloco falta, e onde.

> [!PROBLEM] O Projeto de Foguete diz que o foguete é alto ou largo demais.
> O limite é 96 blocos de altura e 17 de largura, que é o que passa pela fenda da porta.

> [!PROBLEM] O Projeto de Foguete não aceita a ordem das peças.
> O motor de cada estágio vai sempre embaixo. Só cabe uma cápsula, e no topo; sem cápsula, quem fica no topo é o módulo lunar, com o estágio de subida em cima do de descida. Um dos dois tem que ter, porque é o computador de voo deles que pilota. Já os boosters só vão do lado do motor do primeiro estágio, cada um com o seu motor e tanques do mesmo tamanho em cima.

> [!PROBLEM] A Doca de Carga não aceita nada.
> Ela só aceita os blocos que ainda faltam no foguete, e só a quantidade que falta.

> [!CAUTION]
> Quebrar o terminal desfaz o hangar: as partes do foguete se desmontam, e os blocos que a ponte rolante segurava caem. Mandar outro projeto também desmonta o foguete que está no vão.
