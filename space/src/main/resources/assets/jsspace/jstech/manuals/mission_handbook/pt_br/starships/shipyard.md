---
section: starships
order: 1
icon: jsspace:shipyard_terminal
covers: [jsspace:shipyard_terminal, jsspace:booth_panel, jsspace:cradle_clamp, jsspace:dock_feeder, jsspace:dock_floodlight, jsspace:dock_gantry, jsspace:dock_girder, jsspace:dock_rail, jsspace:dock_stairs, jsspace:dock_tower, jsspace:dock_walkway, jsspace:pit_rim, jsspace:item_port]
---
# Estaleiro Pequeno

## O que é

O Estaleiro Pequeno é a doca onde você constrói uma nave pequena. No meio dele tem um poço de dezesseis blocos de largura, vinte e quatro de comprimento e três de profundidade, cercado de Borda do Poço, com Garras do Berço no fundo para segurar a nave. Dos lados ficam as Torres de Treliça, as Vigas da Doca, as Passarelas da Doca e os Trilhos do Pórtico Rolante, e em cima de tudo a Ponte do Pórtico Rolante e quatro Holofotes da Doca. Uma Escada da Doca sobe por um lado. No fundo do outro, na altura da passarela, fica uma cabine feita de Painéis da Cabine de Controle, com uma mesa de trabalho e o Terminal do Estaleiro de frente para o poço. Embaixo dela está a Porta de Itens, e em cada passarela de baixo tem um Alimentador de Blocos.

## Para que serve

Para montar uma nave a partir de um projeto seu, soltar ela para voar e receber de volta quando você quiser mudar ou consertar alguma coisa. Diferente do foguete, a nave você pilota na mão, sem precisar de base nem de depósito de propelente, e ela não larga nenhum pedaço pelo caminho.

## Como conseguir

No menu criativo, aba J's Space. A Porta de Itens está na mesma aba.

## Como usar

```multiblock
id: jsspace:small_shipyard
caption: O Estaleiro Pequeno, pronto
height: 120
```

1. Monte a doca completa, com o poço cavado e nada em cima dele até o guindaste. O [Projetor de Estruturas](jscore:structure_projector) mostra tudo bloco por bloco, e o [Construtor de Multiblocos](jscore:multiblock_builder) usado nele cava o poço e monta a doca para você, deixando o terminal por último.
2. Clique no terminal para abrir o Projeto da Nave. Arraste as peças dos cartões até o nó verde em que elas encaixam. O botão direito do mouse gira a vista.
3. Fique de olho na checagem de voo. A nave precisa de uma cabine, uma eclusa, um reator, um motor principal, trem de pouso e uma espinha sem buracos, e ainda tem que caber na doca.
4. Aperte [[S]] para salvar o projeto e [[E]] para mandar para a doca, que se fecha para construir, se estiver aberta. Em [[L]] ficam os projetos salvos: Abrir põe um deles na tela, Apagar joga fora, e Ctrl e Z desfaz qualquer mudança, até essa.
5. Monte a nave você mesmo, em cima dos fantasmas do holograma, ou deixe com os quatro braços robóticos, que pegam os blocos da Porta de Itens. Coloque os blocos pela tela dela, ou traga por funil ou cano. Ela só aceita o que ainda falta, e mostra a lista. Cada peça ganha a forma final quando o último bloco dela entra.
6. Com tudo pronto, clique no Console de Voo, dentro da nave, com a mão vazia, ou use Largar a nave na tela do projeto. O guindaste recua, um piso sobe embaixo da nave e o berço se dobra. Uns dez segundos depois ela está de pé no próprio trem de pouso, pronta para você [pilotar](jsspace:flying_a_ship).

Quando não tem nada para construir, a doca fica aberta, com o piso levantado, esperando uma nave entrar.

Se quiser mudar a nave, consertar ou encher o reator, pouse no piso de uma doca aberta, vá até o terminal e use Recolher a nave. Só quem é piloto daquela nave pode pedir isso. A doca se fecha em volta dela, enche o reator e guarda o projeto, para você mudar e mandar de novo com [[E]].

### A primeira nave

A {{table}} é uma nave de quinze blocos de comprimento que decola na vertical, chega à órbita e pousa tanto na Lua quanto em Marte. As peças da espinha vão uma atrás da outra, do nariz até a cauda, e as outras você pendura onde os nós verdes aparecerem.

Table: Uma primeira nave

| Onde | Peça |
| --- | --- |
| Espinha, no nariz | Cabine Orbiter |
| Espinha | Eclusa |
| Espinha | Alojamento |
| Espinha | Oficina |
| Espinha, no fim | Reator, Radiadores Embutidos |
| Na cauda | Sinos Gêmeos |
| Na cauda | Derivas Gêmeas Inclinadas |
| Nos lados | Entradas Laterais |
| Na raiz das asas | Delta Integrada |
| Em volta da nave | Propulsores em Bolha |
| Embaixo da nave | Rodas |

## O que pode dar errado

> [!PROBLEM] O terminal abre uma tela de máquina comum.
> A doca não está completa, e a tela diz o que falta. Lembre que o poço e o espaço em cima dele precisam estar vazios.

> [!PROBLEM] "A nave ainda não está inteira: construa todas as partes dela na doca"
> Falta terminar uma peça. A etiqueta de cada uma no holograma mostra quantos blocos já estão no lugar.

> [!PROBLEM] A doca avisa que algo está no caminho do guindaste ou do piso.
> O aviso diz o lugar. Tire o que estiver lá, e ela continua sozinha. E ela nunca mexe o piso embaixo de uma nave.

> [!PROBLEM] "Nenhuma nave está no vão da doca"
> A nave não está em cima do piso da doca. Pouse entre as torres e use Recolher a nave de novo.

> [!CAUTION]
> O piso da doca machuca quem estiver no poço enquanto ele se mexe. Espere na passarela ou na cabine.

> [!CAUTION]
> Quebrar o terminal desmancha todas as peças prontas, e os braços largam os blocos que estavam segurando.
