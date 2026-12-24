---
section: network_tools
order: 86
icon: jsc:personal_computer
---
# A janela Rede

A janela Rede é o lugar onde você mais vai mexer na rede: é nela que você guarda os seus itens, pede eles de volta e manda craftar coisas, tudo sem sair do computador. O ícone dela na área de trabalho se chama Rede, e no título da janela está escrito Interator de Rede. Ela já vem em toda área de trabalho, então não precisa instalar nada, e faz o mesmo que o terminal do MC-NET ([](jsc:mc_net)).

O computador precisa estar em uma rede com o Mainframe ligado, e essa rede precisa de servidores com discos, que é onde os itens ficam ([](jsc:first_network)).

```drawing jsc:desktop 97 A janela Rede no Frames 10: o armazenamento de uma rede de dois servidores, na grade dela.
{"system":"jsc:frames_10","windows":[{"program":"jsc:network","x":6,"y":6,"w":340,"h":210,"example":"storage"}],"zoom":1.5,"zoom_x":0,"zoom_y":0}
```

Os itens andam em duas etapas. O que você pede à rede chega primeiro no armazenamento local deste computador, que são os discos dele, e de lá vai para o seu inventário. Por isso o computador precisa ter um disco com espaço livre ([](jsc:local_storage)).

> [!DEFINE] Armazenamento local
> O espaço nos discos deste computador, que é separado do armazenamento da rede.

> [!DEFINE] Pedir
> Mandar a rede colocar itens no armazenamento local deste computador.

> [!DEFINE] Favorito
> Um item que você marcou com a estrela, para ele ficar em uma aba só dos favoritos.

## Guardando e pegando itens

1. Na aba Rede, pegue uma pilha no inventário que fica no pé da janela e clique com ela na grade, ou segure [[Shift]] e clique na pilha. Ela vai para a rede e aparece na grade. O botão direito coloca um item só, em vez da pilha toda.
2. Para pegar algo de volta, dê um clique duplo no item, digite quantos quer e aperte Pedir. Ele chega no armazenamento local deste computador.
3. Na aba Local, dê um clique duplo nele e aperte Para o Inventário. Pronto, está com você.

Na aba Local, a pilha que você solta na grade fica nos discos deste computador, e não na rede. E um recipiente vazio funciona como no mundo: com um balde vazio na mão, clique com o botão direito em um fluido da grade para encher ele.

## A janela

Table: Partes da janela Rede

| Parte | O que faz |
| --- | --- |
| Barra de ferramentas | O campo de busca, e os botões Ordenar, Mod, Categoria e Imprimir. |
| Abas | Seis abas, e a aba Favoritos no fim. |
| Grade | Os itens da aba, com uma legenda em cima. |
| Painel de detalhes | O item que você escolheu: onde ele está, o que faz ele, no que ele é usado, e os botões Pedir, Craftar e Atualizar.... |
| Faixa do inventário | Os slots do seu inventário, no pé da janela. |
| Alças | Duas alças que mudam a janela por dentro: uma acrescenta colunas à grade, e a outra mostra de 1 a 4 linhas do seu inventário. |
| Barra de status | O estado do Mainframe, as contagens e um medidor de armazenamento. |

Arraste uma alça para mudar o tamanho. A janela lembra do tamanho, e abre de novo na aba em que você estava. O botão Imprimir manda a lista, do jeito que ela está na tela, para uma impressora ligada ao computador ([](jsc:printers)).

## As abas

Table: Abas da janela Rede

| Aba | O que mostra | Quando está vazia |
| --- | --- | --- |
| Status | O cartão da rede. | Nunca fica vazia. |
| Local | Os itens nos discos deste computador. | Nada nos discos deste computador. |
| Rede | Todos os itens que a rede guarda. | Nada na rede. |
| Federated | Os itens das redes federadas com esta. | Nenhuma rede está federada com esta. |
| Crafting | O que a rede sabe craftar, pelos padrões dela. | Nenhum padrão na rede. |
| Operations | As Operações da rede, com as que estão rodando primeiro. | Nenhuma operação na rede. |
| Favoritos | Os itens que você marcou com a estrela. | Nada marcado com estrela ainda. |

Para marcar um favorito, aperte [[F]] com o item escolhido, ou clique na estrela dele nos detalhes. Já a aba Status mostra o cartão da rede. No alto dele está escrito Esta rede, seguido de Mainframe online ou Mainframe offline. Embaixo, o medidor ARMAZENAMENTO mostra quanto do espaço em disco está em uso e quantos itens estão guardados. Depois vêm quantos tipos de item, servidores, itens que dá para craftar e favoritos existem, e quantas Operações estão rodando.

## A janelinha do pedido

Um clique escolhe o item, e dois cliques abrem a janelinha dele; [[Enter]] também abre. Para escolher vários, segure [[Ctrl]] ou [[Shift]], ou arraste uma caixa pela grade. Na aba Rede, o botão Pedir traz os itens para o armazenamento local deste computador. Na aba Local, Para o Inventário passa os itens dos discos para o seu inventário, até onde couber, e Para a Rede manda eles para a rede. O que a rede não aceitar volta para os discos.

Os botões de quantidade somam ou tiram 1, 10, 100 ou 1.000, e Máx coloca o máximo possível. Você também pode digitar o número, e [[Backspace]] apaga o último número. Com vários itens escolhidos, a quantidade vale para cada um deles, ou o que a rede tiver, se for menos.

Em PRIORIDADE, as setas mudam a [prioridade](jsc:priorities) do pedido um nível por vez: BAIXA, MÉD-, MÉD, MÉD+ e ALTA. O normal é MÉD.

Fluidos e químicos não cabem no inventário. Quando você pede um fluido, a rede enche primeiro os recipientes vazios que estão no armazenamento local deste computador, então um balde vazio vira um cheio, e aí você tira ele como qualquer item.

O botão Avanç. abre um painel em que você escolhe de onde os itens vêm e para onde vão. Para um item só, PULL DE mostra onde ele está: cada linha é uma tabela de um banco de dados em um servidor, como master.items · srv-1, com quantos há ali. Desmarque as linhas que você não quer usar, e a linha de baixo conta quantos sobram e quantos podem vir. Se o item pertence a uma tabela de itens, ele sai dela quando o pedido pega ele ([](jsc:databases_items)). Em ENVIAR PARA, você escolhe este computador ou outro da rede, e aí os itens chegam no armazenamento local daquele.

## Buscando, filtrando e ordenando

Aperte [[/]] na grade para ir para o campo de busca. Digite um pedaço do nome, e só os itens que combinam ficam na lista. [[Esc]] sai do campo. O botão Ordenar passa por A-Z, MAIS e MENOS: ordem alfabética, o que tem mais primeiro ou o que tem menos primeiro. Os botões Mod e Categoria mostram só os itens de um mod, ou só os de um tipo.

A busca e os filtros valem para a aba em que você está, menos nas abas Status e Operations. A {{table}} mostra o que dá para fazer pelo teclado.

Table: Teclas na grade

| Tecla | O que faz |
| --- | --- |
| `Setas` | Movem a célula pontilhada. |
| `Shift` | Com uma seta, aumenta a seleção. |
| `Enter` | Abre a janelinha dos itens selecionados. |
| `C` | Abre a janelinha de craft do item, se der para craftar ele. |
| `F` | Marca ou desmarca a seleção como favorita. Se todos já forem favoritos, desmarca todos. |
| `Ctrl+A` | Seleciona todos os itens da aba. |
| `/` | Vai para o campo de busca. |

## Craftando

A aba Crafting mostra tudo o que a rede sabe craftar com os [padrões](jsc:pattern_encoders) dela. Um padrão é uma receita que a rede conhece, e quem carrega os padrões é um [Computador de Crafting](jsc:crafting_computers).

Aperte [[C]], ou [[Enter]] em um item que dá para craftar, para abrir a janelinha do craft. Ela mostra um plano: a receita, as máquinas e os estágios, e quanto de cada ingrediente há em estoque. Craftar faz a quantidade toda, igual ao [[Enter]], e Parcial faz só o que dá agora. O botão Prio muda a prioridade. O que ficar pronto vai para o armazenamento da rede, e de lá você pede ([](jsc:asking_for_a_craft)).

Se existe mais de um jeito de fazer o item, até três receitas ficam lado a lado. [[Left]] e [[Right]] trocam de receita, e o computador lembra da sua escolha para cada item. A estimativa, marcada com EST, mostra um tempo, ou EST -- enquanto o plano ainda está sendo calculado.

## Melhorando um item

A janelinha de um item só também tem o botão Atualizar..., que abre uma janela com três abas: Encantar, Fundir e Consertar. Uma aba fica apagada quando este computador não tem a placa dela, ou quando o item não aceita aquilo. Essas placas são as de uso pessoal, as mesmas do [Workshop](jsc:workshop). A janela fecha quando a rede aceita a mudança.

## As Operações

A aba Operations mostra as [Operações](jsc:what_operations_are) da rede: primeiro as que estão rodando, depois o log, que guarda as últimas 256 Operações. O cabeçalho conta os dois grupos. Cada linha traz o estado abreviado:

Table: Estados na aba Operations

| Abreviado | Nome completo |
| --- | --- |
| `feito` | Concluída |
| `parc` | Concluída (parcial) |
| `falha` | Falhou |
| `exec` | Processando |
| `esper` | Aguardando |
| `bloq` | Recurso travado |
| `pend` | Pendente |
| `pausa` | Pausada |
| `desc` | Descartada |

Abra uma linha para ver a instrução que deu origem a ela, em QUERY, de onde os itens saíram e para onde foram, quanto já andou, e as partes dela: uma sub-operação para cada máquina que trabalha nela, ou as fontes. Se a rede tem um Supercomputador, a legenda também mostra quantos crafts em paralelo estão rodando, do total que ele aguenta.

Ali mesmo ficam os botões que mexem naquela Operação:

Table: Botões de uma Operação

| Botão | O que faz |
| --- | --- |
| Pausar | Segura um craft: nada novo começa até você apertar Retomar. Só dá para pausar crafts. |
| Cancelar | Para uma Operação que está rodando. O que ela tinha pego volta para a rede. |
| Repetir | Roda de novo uma que falhou ou que não fez tudo. |
| Copiar consulta | Copia a instrução dela, para você colar onde quiser. |
| Abrir no estúdio | Abre a instrução dela no IQL Server Management Studio. |

## Redes federadas

Quando a sua rede está federada com outra por [Computadores Gateway WAN](jsc:wan_gateways), a aba Federated mostra os itens da outra rede, sempre separados dos seus. O cartão dela diz por qual porta e por qual linha você chega lá, o que a sua rede pode fazer e o que há guardado. Se forem várias redes, uma lista na barra de ferramentas escolhe uma delas, ou Todas as redes juntas, e aí os detalhes do item dizem em qual rede ele está.

Pedir traz os itens de lá para o armazenamento local deste computador. Craftar lá manda a outra rede fazer o craft, e o resultado fica com ela. Para mandar itens seus, solte a pilha na grade. Quem decide o que pode é a outra rede, no BorderLink do gateway dela. Cada uma dessas coisas atravessa a linha como uma Operação, e na aba Operations você vê para qual rede ela foi e até onde já chegou.

Os pedidos também usam as redes federadas sozinhos. Se faltar item para um pedido, a sua rede completa com o das redes que deixam ela fazer isso, manda craftar em uma que aceite craftar para ela o que nenhuma tem, e guarda o que sobra em uma que deixe. Essas linhas aparecem como FETCH e STORE na aba Operations ([](jsc:wan_gateways)). Se a outra rede não tiver espaço para o que você mandou, só vai o que couber, e a linha explica o motivo quando não dá certo.

## Se algo der errado

> [!PROBLEM] O cartão de status diz Mainframe offline.
> A janela não consegue chegar à rede. Coloque o computador em uma rede com o Mainframe ligado.

> [!PROBLEM] A aba Rede diz Nada na rede.
> Os discos da rede ainda estão vazios. Guarde alguma coisa nela primeiro.

> [!PROBLEM] Você apertou Pedir, e não chegou nada no seu inventário.
> O que você pede para no armazenamento local deste computador. Abra a aba Local e tire de lá com Para o Inventário.

> [!PROBLEM] A aba Crafting diz Nenhum padrão na rede.
> Nenhum Computador de Crafting tem padrões ainda. Carregue arquivos .craft em um.

> [!PROBLEM] A aba Crafting mostra menos itens do que você esperava.
> Ela só mostra o que os padrões ensinam. Carregue mais padrões em um Computador de Crafting.

> [!PROBLEM] A janelinha de craft mostra EST --.
> O plano ainda está sendo calculado, ou não existe um jeito de fazer o item. Espere um pouco e olhe de novo.

> [!PROBLEM] A aba Federated diz que a outra rede não deixa esta ver os itens dela.
> Quem decide isso é o gateway de lá. No BorderLink dele, ligue Ver os nossos itens na porta da sua rede.

> [!SEE] jsc:mc_net, jsc:what_a_network_is, jsc:states_and_queues, jsc:crafting_computers
