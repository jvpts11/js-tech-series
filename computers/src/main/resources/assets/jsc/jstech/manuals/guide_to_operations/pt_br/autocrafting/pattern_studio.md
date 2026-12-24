---
section: autocrafting
order: 143
---
# O Estúdio de Patterns

O Estúdio de Patterns é o programa em que você escreve os padrões, as receitas que a rede usa para craftar ([](jsc:patterns)). Ele escreve os três tipos, um em cada aba: "Crafting", "Máquina" e "Múltiplos estágios". Cada aba guarda um rascunho no computador. Enquanto o rascunho não está completo ele ainda não é uma receita, então você pode parar no meio e continuar outra hora.

O programa é da Autodeck e não vem com nenhum sistema. O CD dele aparece nas construções abandonadas da era Legacy, principalmente nos escritórios de software house ([](jsc:abandoned_buildings)), e um Programador pode ter ele para vender a partir do segundo nível ([](jsc:computer_villagers)). Se o Mirror da sua rede tiver o programa, dá para instalar pelo nome, sem disco nenhum. Ele precisa de um sistema com janelas: Frames XP ou mais novo, um dos sistemas da Quince, ou um Linux, BSD ou UNIX com área de trabalho ([](jsc:programs)).

Ele roda em qualquer computador, mas só um Computador de Crafting consegue carregar um padrão direto dali. Em outro computador, você grava o padrão em uma mídia e leva até ele ([](jsc:pattern_encoders)).

A {{table}} mostra as abas do Estúdio.

Table: As abas do Estúdio

| Aba | O que ela escreve |
| --- | --- |
| Crafting | Um padrão de crafting table: a grade 3x3 e o resultado. |
| Máquina | Um padrão de máquina: as entradas, as saídas e o tempo que o craft espera. |
| Múltiplos estágios | Um pipeline de estágios, montado com os seus rascunhos ou com arquivos de uma mídia. |

Pode mexer à vontade, porque nada é gasto ali. Quando você clica em uma célula, ela registra uma cópia do item que está no cursor, e o seu inventário fica em uma faixa embaixo do editor. Para esvaziar uma célula, clique nela com o cursor vazio. Para esvaziar o rascunho inteiro, use o botão Limpar das abas Crafting e Máquina.

Na lateral direita ficam mais duas abas, "Arquivos" e "Codificador". Em Arquivos você vê os arquivos .craft das unidades do computador e da pasta crafts do disco dele. Nas abas Crafting e Máquina, um clique abre o arquivo, e o Estúdio já passa para a aba certa. Na aba Múltiplos estágios, o clique adiciona o arquivo como estágio.

## Os botões

Table: Os botões do Estúdio

| Botão | O que ele faz |
| --- | --- |
| \+ Crafting | Na aba Múltiplos estágios, adiciona o rascunho de crafting table como estágio. O Estúdio responde "Estágio de crafting table adicionado". |
| \+ Máquina | Na aba Múltiplos estágios, adiciona o rascunho de máquina como estágio. O Estúdio responde "Estágio de máquina adicionado". |
| Gravar | Grava o rascunho na mídia do Codificador de Padrões ligado ao computador ([](jsc:pattern_encoders)). |
| Salvar no disco | Salva o rascunho no disco de sistema do computador. O Estúdio responde com o nome do arquivo e "salvo". |
| Carregar | Carrega o rascunho neste Computador de Crafting: um padrão de crafting table vai para a ROM de uma placa ([](jsc:crafting_cards)), e um de máquina ou de múltiplos estágios vai para a interface escolhida em Para. |

Se o disco tem pastas, Salvar no disco usa a pasta crafts. Em um Computador de Crafting, o Gerenciador de Crafting também lê esse disco, então dá para carregar o que você salvou ali sem gravar mídia nenhuma ([](jsc:crafting_manager)).

## Escrevendo um padrão de crafting table

1. Abrir a aba Crafting.
2. Pegar um item no cursor e clicar em uma célula da grade, que registra uma cópia dele.
3. Preencher a grade até a receita formar um resultado, que aparece ao lado.
4. Digitar um nome no campo Nome, ou deixar em branco.
5. Apertar Carregar, se for um Computador de Crafting, ou Salvar no disco ou Gravar, em qualquer outro.

Se a receita aceita qualquer item de um tipo, como qualquer tábua, clique com o botão direito na célula. Cada clique passa para a próxima tag do item, em ordem alfabética, e no fim volta para o item exato. Passe o mouse por cima da célula para ler a tag, depois de "Qualquer #", e ver o que a rede usaria agora e quanto ela tem, em "A rede usaria:" e "Em estoque:".

Os campos Nome e Nota aceitam até 64 e 256 caracteres.

## Escrevendo um padrão de máquina

1. Abrir a aba Máquina.
2. Pegar um item no cursor e clicar em uma célula de entrada ou de saída. Um balde ou um tanque registra o fluido que tem dentro.
3. Dar Shift-clique na célula para digitar a quantidade por execução. Em uma saída, digitar também, em "Chance, em porcentagem", a chance de ela sair, de 1 a 100.
4. Colocar em "Tempo esgotado" quantos ticks o craft espera quando nada se move, no mínimo 1. Os 200 que já vêm ali são 10 segundos.
5. Digitar um nome, escolher a interface em Para e apertar Carregar, ou então Gravar ou Salvar no disco.

O botão direito em uma saída troca a chance entre 100, 75, 50, 25 e 10. Para outro valor, como os 5 por cento de um subproduto raro, dê Shift-clique e digite. Vale a pena copiar a chance que a receita mostra: a rede faz o plano com ela, e um subproduto marcado como certo faz a rede planejar execuções de menos ([](jsc:patterns)).

Coloque em primeiro lugar a saída que interessa: é esse item que você vai pedir para a rede depois.

## Puxando a receita do visualizador de receitas

Você não precisa copiar receita na mão. Com o Just Enough Items (JEI) ou o EMI instalado, o botão da receita manda ela direto para o Estúdio aberto. Uma receita de crafting table vai para o rascunho de crafting table, já aceitando qualquer tábua onde a receita aceita, e qualquer outra vai para o rascunho de máquina. Um subproduto chega com a chance que a receita mostra ([](jsc:jei_and_emi)).

O Estúdio responde "Receita colocada na crafting table" ou "Receita colocada no rascunho de máquina". Se ele não estiver aberto, a mensagem é "Abra o Estúdio de Patterns para transferir receitas".

## Escrevendo um padrão de múltiplos estágios

1. Abrir a aba Múltiplos estágios. Enquanto ela está vazia, diz "Nenhum estágio ainda".
2. Apertar + Crafting ou + Máquina para adicionar o rascunho daquela aba como próximo estágio, ou clicar em um arquivo .craft na lateral.
3. Para tirar um estágio, selecionar ele e apertar Remover.
4. Digitar um nome, escolher a interface em Para e apertar Carregar, ou então Gravar ou Salvar no disco.

Cada estágio mostra o número, o tipo entre colchetes, "[crafting]" ou "[máquina]", e o nome.

O campo Para só aparece em um Computador de Crafting. Ele lista as interfaces que o computador comanda e o quanto cada uma está cheia. Se você deixar em "a primeira com espaço", o padrão vai para a primeira interface que tiver lugar. Quem tem várias máquinas deve escolher a interface, para a receita cair na máquina que sabe fazer aquilo.

## A aba Codificador

A aba Codificador, na lateral, mostra o Codificador de Padrões ligado ao computador: a era dele, o que tem no compartimento e quantas gravações estão na fila. Cancelar esvazia a fila e para a gravação que está rodando. Ejetar devolve a mídia, ou abre a bandeja se o codificador for dos que gravam discos. Sem codificador, a aba diz "Nenhum codificador conectado" e manda passar um cabo periférico até um ([](jsc:pattern_encoders)).

## Se algo der errado

> [!PROBLEM] A tela diz "O rascunho de crafting table não é uma receita".
> A grade não forma nada. Preencha ela até aparecer um resultado.

> [!PROBLEM] A tela diz "O rascunho de máquina precisa de uma entrada e uma saída".
> Coloque pelo menos uma entrada e uma saída.

> [!PROBLEM] O Estúdio diz "Não é um arquivo de receita", "Não é uma receita de máquina" ou "Não é um pipeline".
> O arquivo está estragado, ou fala de um item que não existe mais no jogo, como quando você tira o mod dele. Escreva o padrão de novo.

> [!PROBLEM] O Estúdio diz "O rascunho não está completo".
> Termine o rascunho daquela aba antes de gravar ou salvar.

> [!PROBLEM] O Estúdio diz "Nenhum disco de sistema para salvar".
> O computador não tem um disco de sistema formatado. Instale um sistema nele primeiro ([](jsc:installing)).

> [!PROBLEM] O Estúdio diz "Nenhum Codificador de Padrões está conectado a este computador".
> Ligue um Codificador de Padrões ao computador com um Cabo Periférico ([](jsc:pattern_encoders)).

> [!PROBLEM] O Estúdio diz "A fila do codificador está cheia".
> Espere as gravações terminarem, ou aperte Cancelar na aba Codificador.

> [!PROBLEM] O Estúdio diz "Somente um Computador de Crafting carrega receitas".
> O botão Carregar só serve em um Computador de Crafting. Grave o padrão em uma mídia e leve até um ([](jsc:crafting_computers)).

> [!PROBLEM] O Estúdio diz "Nenhuma Interface de Crafting comandada por este computador tem espaço, ou todas já o guardam".
> Coloque mais uma Placa de Crafting, para o computador comandar mais interfaces, coloque outra interface no Cabo de Crafting dele, ou remova uma receita no Gerenciador de Crafting ([](jsc:crafting_manager)).

> [!PROBLEM] O Estúdio diz "Não carregado", e depois que a interface não tem espaço para ele, ou já o guarda.
> A interface escolhida em Para está cheia, ou já tem essa receita. Escolha outra.

> [!PROBLEM] O Estúdio diz "Não carregado: essa interface não está mais no cabo de crafting deste computador; escolha outra".
> Escolha outra interface em Para, ou deixe em "a primeira com espaço".

> [!SEE] jsc:patterns, jsc:pattern_encoders, jsc:crafting_manager, jsc:crafting_cards
