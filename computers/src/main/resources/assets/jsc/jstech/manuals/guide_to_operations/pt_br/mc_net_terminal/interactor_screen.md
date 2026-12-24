---
section: mc_net_terminal
order: 112
icon: jsc:monitor
---
# O Interactor

O Interactor é o jeito de usar a rede em um computador sem área de trabalho: nele você vê o que a rede tem, tira itens, guarda itens e pede crafts. Ele tem duas formas. No MC-NET, ele é a própria tela, e você usa com o mouse ([](jsc:mc_net)). E no prompt de qualquer sistema, ele é o comando interac, que você usa com o teclado. Já um computador com área de trabalho tem uma janela para isso, o programa Rede ([](jsc:network_interactor)).

## A tela do MC-NET

À esquerda fica uma lista de títulos, e cada um abre com um clique. Quais aparecem depende da máquina.

Table: Os títulos da tela

| Título | O que mostra |
| --- | --- |
| Local | Este computador: as peças, a energia, e se ele está em uma rede. |
| Armazenamento | Os itens guardados neste computador, e um controle por disco que diz quanto dele a rede pode usar. |
| Rede | Tudo o que a rede tem, em uma grade. |
| Federated | O que têm as redes federadas com a sua ([](jsc:wan_gateways)). |
| Craftar | O que a rede sabe craftar, e os crafts em andamento. Só aparece numa rede com um Computador de Crafting. |
| Padrões | Os padrões que esta máquina já sabe, e os que dá para ensinar a ela. Só aparece num Computador de Crafting com uma Placa de Crafting. |
| Ops | As Operações, as de agora e as do log. Clique em uma para ver as partes dela ([](jsc:what_operations_are)). |
| Tarefas | O estado da rede inteira. Só aparece no Mainframe. |
| Manutenção | O índice e os cuidados com ele: ANALYZE, VACUUM e REINDEX. Também tem DROP DADOS..., que destrói itens. Só aparece no Mainframe. |
| Programas | O motor e os jobs do Mainframe, que você para e inicia aqui ([](jsc:automation_engine)). |
| Console | O prompt ([](jsc:mc_net_commands)). |

Para tirar itens da rede:

1. Clique em Rede e depois no item, na grade. O painel ao lado mostra onde ele está guardado e como ele é feito.
2. Clique em Pegar, escolha a quantidade e clique em SOLICITAR. Os itens vêm para o armazenamento deste computador, então ele precisa de um disco com espaço.
3. Clique em Armazenamento e depois no item, para passar ele para o seu inventário.

Para guardar itens, pegue um pack no seu inventário e clique com ele na barra de depósito, que fica entre a grade e o inventário. Ou então clique no pack com Shift pressionado.

## O comando interac

Digite interac no prompt e aperte [[Enter]], e a rede ocupa o terminal inteiro. Os títulos dela são Network (a rede), Servers (os servidores), Locked (o que está reservado), Ops (as Operações) e Starred (os favoritos), e embaixo deles fica uma lista.

As setas andam pela lista, e Page Up e Page Down andam uma tela de cada vez. Tab passa para o próximo título, e, se você começar a digitar, ele procura. No pé da tela ficam dez teclas, com os números de 1 a 10. Cada uma é a tecla de função do mesmo número: [[F1]] para a 1, até [[F10]] para a 10.

Table: As teclas do interac

| Tecla | O que faz |
| --- | --- |
| `F1` | Help: explica o que cada tecla faz. |
| `F2` | Get: tira itens da rede e coloca na sua mão. Antes, pergunta quantos. Enter faz o mesmo. |
| `F3` | Put: guarda na rede o que está na sua mão. |
| `F4` | Craft: pergunta quantos, e manda craftar o item. |
| `F5` | Lock: pergunta quantos daquele item reservar. Ele passa a aparecer em Locked. |
| `F6` | Free: solta o item selecionado que estava reservado. |
| `F7` | Fav: marca o item selecionado com uma estrela, para ele aparecer em Starred, ou tira a estrela. |
| `F8` | Stop: para a Operação selecionada, no título Ops. |
| `F9` | Find: começa a busca de novo. |
| `F10` | Quit: devolve o terminal para você. |

Tudo isso também funciona com palavras, direto no prompt:

Table: As palavras no prompt

| Palavras | O que fazem |
| --- | --- |
| `interac` | Abre a rede na tela inteira. |
| `interac status` | Diz em poucas linhas de quem é a rede e quanto ela tem. |
| `interac list stone` | Lista o que tem stone no nome, começando pelo que há mais. |
| `interac get 42 cobblestone` | Coloca 42 pedregulhos na sua mão. |
| `interac put hand` | Guarda na rede o que está na sua mão. |
| `interac craft 64 torch` | Pede à rede para craftar 64 tochas. |
| `interac where diamond` | Diz quais servidores têm diamante, e quanto cada um tem. |
| `interac ops` | Lista as Operações em andamento, com os ids. |

Com a opção --to local, o que você pega fica neste computador, em vez de ir para a sua mão. Com --sort name, a lista vem em ordem de nome, e com --sort count, que é o normal, em ordem de quantidade. Todas as palavras e opções estão na página do comando ([](jsc:mc_net_commands)).

Escreva o nome do item do jeito que for mais fácil: cobblestone, minecraft:cobblestone ou "oak log". Se o nome servir para mais de uma coisa, ele responde com todas, e você escolhe na próxima linha.

Com palavras, o interac faz só o que você pediu e devolve o prompt. Se for uma Operação demorada, ele mostra o número dela, e o resultado aparece antes do próximo prompt.

## Se algo der errado

> [!PROBLEM] Ele diz que nada aqui tem o nome que você digitou.
> Confira se está escrito certo, ou escreva o item de outro jeito, como minecraft:cobblestone.

> [!PROBLEM] A rede não tem nada.
> Guarde itens nela primeiro, com put ou pela barra de depósito.

> [!PROBLEM] O prompt não oferece o interac.
> A máquina está sem rede. Sem uma, o prompt não oferece interac, ssh nem mirror ([](jsc:network_members)).

> [!PROBLEM] A tecla Stop avisa que só uma Operação pode ser cancelada.
> Ela só funciona no título Ops. Vá até lá e selecione uma Operação primeiro.

> [!PROBLEM] O MC-NET não mostra título nenhum, só um prompt.
> O Interactor não está instalado nele ([](jsc:mc_net)).
