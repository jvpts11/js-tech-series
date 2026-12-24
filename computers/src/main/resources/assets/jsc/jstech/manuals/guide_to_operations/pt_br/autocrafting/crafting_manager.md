---
section: autocrafting
order: 147
---
# O Gerenciador de Crafting

O Gerenciador de Crafting é o programa que coloca as receitas nas placas e nas interfaces de um Computador de Crafting, e que mostra o que cada peça do autocrafting está fazendo. Você abre ele no próprio Computador de Crafting: nenhum outro tipo de computador roda o programa, nem carrega receitas ([](jsc:crafting_computers)).

Ele é da Autodeck e não vem com nenhum sistema. O CD aparece nas construções abandonadas da era Legacy, principalmente nos escritórios de software house ([](jsc:abandoned_buildings)), e um Programador pode ter ele para vender a partir do segundo nível ([](jsc:computer_villagers)). Se o Mirror da sua rede tiver o programa, dá para instalar pelo nome, sem disco nenhum. Ele precisa de um sistema com janelas: Frames XP ou mais novo, um dos sistemas da Quince, ou um Linux, BSD ou UNIX com área de trabalho ([](jsc:programs)). O computador também precisa de uma Placa de Crafting, porque sem ela não existe lugar para guardar receita ([](jsc:crafting_cards)).

O programa tem duas abas, "Receitas" e "Interfaces".

## A aba Receitas

No painel da esquerda ficam as pastas e os arquivos .craft de um disco. Para escolher qual, use o botão ao lado de De: pode ser o disco do próprio computador ou uma mídia gravável em uma unidade ligada a ele ([](jsc:drives)). O que você salvou com Salvar no disco, no Estúdio de Patterns, está no disco do computador, na pasta crafts se o disco tiver pastas ([](jsc:pattern_studio)). Um clique duplo abre uma pasta, e um clique duplo em ".." volta para a de cima. Se não houver disco nenhum para ler, o botão diz "nenhum disco" e o painel diz "Insira um disco em uma unidade conectada". Uma pasta sem padrões diz "Nenhum arquivo .craft".

Clique em um arquivo para selecionar. Com Shift+clique você pega uma sequência, com Ctrl+clique adiciona ou tira um, e com Ctrl+A seleciona todos.

No painel da direita ficam os lugares em que o computador guarda receitas: a ROM de cada placa e cada interface, com as receitas da máquina dela. As receitas de crafting table vão para a ROM de uma placa, e as de máquina e de pipeline vão para uma interface. Se a lista estiver grande, digite em Buscar receitas o nome da receita, ou o do lugar em que ela está.

Table: Os botões da aba Receitas

| Botão | O que ele faz |
| --- | --- |
| Carregar | Coloca os arquivos selecionados no lugar escolhido no botão ao lado, ou cada um no primeiro lugar com espaço. |
| Carregar tudo | Carrega todas as receitas da pasta aberta que o computador ainda não tem. |
| Baixar | Salva as receitas selecionadas à direita como arquivos .craft na pasta aberta à esquerda. |
| Remover | Remove as receitas selecionadas à direita. |
| Mover para | Leva a receita selecionada para outro lugar. |

## Carregando uma receita de um disco

1. Colocar o disco com os arquivos .craft em uma unidade ligada ao computador.
2. Apertar o botão ao lado de De e escolher esse disco.
3. Selecionar a receita no painel da esquerda.
4. Escolher o destino no botão que começa com "em", ou deixar em "a primeira com espaço".
5. Apertar Carregar. A receita aparece no painel da direita, embaixo do lugar para onde ela foi.

Uma interface manda para a máquina dela qualquer receita que estiver guardada ali. Então, se você tem várias máquinas, escolha no passo 4 a interface da máquina certa.

Para duas máquinas dividirem o trabalho da mesma receita, carregue ela nas duas interfaces: escolha a segunda interface como destino e aperte Carregar de novo ([](jsc:crafting_interfaces)).

## A aba Interfaces

Aqui aparece uma linha para cada Interface de Crafting que este computador comanda. O resumo, em cima, diz quantas interfaces do cabo as placas estão comandando e quantas Placas de Crafting o computador tem.

Table: As colunas da aba Interfaces

| Coluna | O que ela mostra |
| --- | --- |
| INTERFACE | O nome que você deu para a interface, ou o nome da máquina que ela alimenta. |
| PADRÕES | Dois números: quantas receitas ela tem e quantas cabem. |
| MODO | "Exclusiva" ou "Não exclusiva", os modos da interface ([](jsc:crafting_interfaces)). |
| ESTADO | "Ociosa", "Pausado", "Esvaziando" enquanto ela espera as saídas que faltam, "Não encosta em nenhuma máquina" quando não tem nada na frente dela que ela consiga alimentar, ou o que ela está fazendo no momento. |
| JOBS | O limite de jobs, ou "Auto" quando o limite é 0. |

Clique no modo para trocar, e nos jobs para aumentar de um em um. Eles vão até 16 e depois voltam para Auto, e o botão direito diminui. Na tela da própria interface dá para ir até 64. Os botões Pausar e Retomar param a interface e colocam ela para trabalhar de novo.

Embaixo vem a lista das placas, com quantas interfaces cada uma comanda e o quanto a ROM dela está cheia. Se faltar placa, uma linha avisa: "Mais N no cabo de crafting esperam, sem computador que as comande, até entrar outra placa" ([](jsc:crafting_cards)).

## Se algo der errado

> [!PROBLEM] A tela diz "É necessária uma Placa de Crafting para gerenciar receitas."
> Coloque uma Placa de Crafting no Computador de Crafting.

> [!PROBLEM] A tela diz "Nenhuma Interface de Crafting no cabo de crafting deste computador."
> Coloque uma Interface de Crafting no Cabo de Crafting deste computador.

> [!PROBLEM] A tela diz "Nenhuma placa e nenhuma interface".
> Dê uma Placa de Crafting ao computador e coloque interfaces no cabo dele.

> [!PROBLEM] O painel diz "Insira um disco em uma unidade conectada".
> O programa não tem nenhum disco para ler. Coloque um disco gravável em uma unidade ligada ao computador, ou salve o padrão no disco do próprio computador pelo Estúdio de Patterns.

> [!PROBLEM] A tela diz "Nenhum arquivo .craft".
> Não tem padrão nenhum nessa pasta. Abra a pasta certa, grave o padrão de novo ou coloque a mídia certa.

> [!PROBLEM] A tela diz que carregou menos receitas do que você escolheu, e que "não sobrou espaço onde eles vão".
> As placas ou as interfaces estão cheias. Remova uma receita que você não usa, coloque mais uma placa, se a receita for de crafting table, ou mais uma interface, se for de máquina.

> [!PROBLEM] A tela diz "Já carregado".
> O computador já tem essa receita. Para colocar em uma segunda interface, escolha essa interface como destino antes.

> [!PROBLEM] A tela diz "Nada para carregar".
> Os arquivos não têm nenhuma receita que o jogo conheça. Um padrão de crafting table precisa formar uma receita de verdade, então escreva ele de novo no Estúdio de Patterns.

> [!PROBLEM] A tela diz "Não movido", e depois o nome de um lugar.
> Esse lugar está cheio, já tem a receita, ou é do outro tipo: placa guarda receita de crafting table, e interface guarda receita de máquina e de pipeline.

> [!PROBLEM] A tela diz que o cabo passa de uma quantidade de blocos, e que "as máquinas depois dele ficam fora de alcance".
> O seu Cabo de Crafting é mais comprido do que o computador consegue seguir. Encurte o caminho, trazendo as máquinas para perto do Computador de Crafting ([](jsc:how_autocrafting_works)).

> [!SEE] jsc:crafting_computers, jsc:crafting_interfaces, jsc:crafting_cards, jsc:drives, jsc:pattern_encoders, jsc:input_routers_and_receiving_buses
