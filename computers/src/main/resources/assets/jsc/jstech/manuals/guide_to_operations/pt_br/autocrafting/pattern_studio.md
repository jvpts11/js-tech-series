---
section: autocrafting
order: 143
---
# O Pattern Studio

O Pattern Studio é o programa de área de trabalho em que você escreve padrões. Ele guarda três rascunhos no computador, um para cada aba: "Bancada", "Máquina" e "Múltiplos estágios". Um rascunho não é uma receita até estar completo, então você pode deixar um meio escrito e voltar a ele depois.

O Studio não vem com nenhum sistema. Instale-o pelo CD dele, ou, numa área de trabalho Linux, pelo Mirror, em um sistema com janelas: o Frames XP ou mais novo, ou uma área de trabalho Linux, FreeBSD ou UNIX ([](jsc:programs)).

Nada é gasto no Studio. Um clique em uma célula do editor registra uma cópia do que o seu cursor segura, e o seu inventário fica em uma faixa embaixo do editor.

Clique em uma célula preenchida com o cursor vazio para esvaziá-la. O botão Limpar da aba Bancada e da aba Máquina esvazia todo o rascunho daquela aba. Na aba Bancada, clique com o botão direito em uma célula preenchida para passá-la pelas tags do item dela, em ordem de nome, e depois de volta ao item exato.

O botão Carregar funciona somente em um Computador de Fabricação, porque só esse computador carrega receitas ([](jsc:crafting_computers)).

A {{table}} mostra as abas do Studio.

Table: As abas do Studio

| Aba | O que ela grava |
| --- | --- |
| Bancada | Um padrão de bancada: uma grade 3x3 e o seu resultado. |
| Máquina | Um padrão de máquina: as suas entradas, as suas saídas e o seu tempo limite. |
| Múltiplos estágios | Um pipeline de etapas, a partir dos seus rascunhos ou de arquivos em uma mídia. |

À direita, a barra lista os arquivos das unidades do computador e do Codificador de Padrões conectado, nas abas "Arquivos" e "Codificador". As dicas da barra dizem "Clique para adicionar um estágio" e "Clique para abrir o arquivo". Nas abas Bancada e Máquina, um clique em um arquivo o abre no rascunho daquela aba. Na aba Múltiplos estágios, ele adiciona o arquivo como uma etapa.

## Os botões

Table: Os botões do Studio

| Botão | O que faz |
| --- | --- |
| \+ Bancada | Adiciona o rascunho de bancada como uma etapa da aba multietapas. O Studio responde "Estágio de bancada adicionado". |
| \+ Máquina | Adiciona o rascunho de máquina como uma etapa. O Studio responde "Estágio de máquina adicionado". |
| Gravar | Grava o rascunho na mídia do Codificador de Padrões conectado ([](jsc:pattern_encoders)). |
| Salvar no disco | Grava o rascunho no disco do sistema do computador. O Studio responde "Salvo" e o nome do arquivo. |
| Carregar | Carrega o rascunho neste Computador de Fabricação: um padrão de bancada na ROM de uma placa, onde ficam guardadas as receitas de bancada ([](jsc:crafting_cards)), e um padrão de máquina ou de múltiplos estágios na interface escolhida em Para. |

Em um disco com pastas, Salvar no disco grava na pasta crafts. Em um Computador de Fabricação, o Gerenciador de Fabricação também lê esse disco, então você pode carregar um padrão salvo ali sem gravá-lo em uma mídia ([](jsc:crafting_manager)).

## Escrevendo um padrão de bancada

1. Abra a aba Bancada.
2. Segure um item no cursor e clique em uma célula da grade para registrar uma cópia dele.
3. Preencha a grade até ela gerar um resultado. A prévia mostra o que a rede usaria.
4. Digite um nome no campo Nome.
5. Pressione Carregar, ou Salvar no disco, para guardar o rascunho.

Os campos Nome e Nota dão nome ao padrão, com até 64 e 256 caracteres. O campo Tempo limite define quantos ticks um padrão de máquina espera, e ele é de pelo menos 1 tick.

A prévia mostra o que a rede usaria para o rascunho. As suas linhas dizem "A rede usaria:" e "Em estoque:". Uma célula que aceita uma tag mostra "Qualquer #" e a tag.

Enquanto você não adiciona uma etapa, a aba multietapas mostra "Nenhum estágio ainda". Cada etapa então mostra o seu número, o seu tipo entre colchetes, "[bancada]" ou "[máquina]", e o seu nome.

## Escrevendo um padrão de máquina

1. Abra a aba Máquina.
2. Segure um item no cursor e clique em uma célula de entrada ou de saída para registrá-lo.
3. Clique com Shift em uma célula para digitar a quantidade por execução. Em uma saída, digite embaixo, em "Chance, em porcentagem", a chance de ela sair, de 1 a 100.
4. Digite um nome, escolha a interface em Para e pressione Carregar, ou Gravar ou Salvar no disco.

Clique com o botão direito em uma saída para passar a chance por 100, 75, 50, 25 e 10. Para qualquer outra chance, como os 5 de um subproduto raro, clique com Shift na saída e digite-a. Dê a cada subproduto a chance que a receita mostra: a rede planeja com essa chance, e um subproduto escrito como certo faz a rede planejar execuções de menos ([](jsc:patterns)).

Se o Just Enough Items (JEI), o visualizador de receitas, estiver instalado, o botão de transferência de uma receita envia essa receita para o Studio aberto. Uma receita de bancada vai para o rascunho de bancada, e qualquer receita com entradas e saídas vai para o rascunho de máquina. Um subproduto mantém a chance que a receita mostra para ele.

O Studio responde "Receita colocada na bancada" ou "Receita colocada no rascunho de máquina". Se o Studio não estiver aberto, a mensagem é "Abra o Pattern Studio para transferir receitas".

## Escrevendo um padrão de múltiplos estágios

1. Abra a aba Múltiplos estágios.
2. Pressione + Bancada ou + Máquina para adicionar o rascunho daquela aba como a próxima etapa, ou clique em um arquivo .craft na barra.
3. Para tirar uma etapa, selecione-a e pressione Remover.
4. Digite um nome, escolha a interface em Para e pressione Carregar, ou Gravar ou Salvar no disco.

Para só aparece em um Computador de Fabricação. Ele lista as interfaces que o computador comanda, cada uma com o quanto está cheia. Deixe em "a primeira com espaço", e Carregar põe o padrão na primeira interface que tiver espaço para ele.

## A aba Codificador

A aba Codificador da barra mostra o Codificador de Padrões conectado ao computador: a era dele, o que o compartimento guarda e quantas gravações esperam na fila. Cancelar descarta todas as gravações em espera e para a que está rodando. Ejetar devolve a mídia a você, ou abre a bandeja de um codificador que grava discos. Sem codificador conectado, a aba mostra "Nenhum codificador conectado" e pede que você passe um cabo periférico a um Codificador de Padrões ([](jsc:pattern_encoders)).

## Se algo der errado

> [!PROBLEM] A tela diz "O rascunho de bancada não é uma receita".
> A grade não gera resultado. Preencha-a para que exista um.

> [!PROBLEM] A tela diz "O rascunho de máquina precisa de uma entrada e uma saída".
> Adicione pelo menos uma entrada e uma saída.

> [!PROBLEM] O Studio diz "Não é uma receita de máquina" ou "Não é um pipeline".
> O arquivo é do tipo errado para esta aba. Abra um arquivo do tipo que a aba aceita.

> [!PROBLEM] O Studio diz "O rascunho não está completo".
> Termine o rascunho daquela aba antes de gravá-lo ou salvá-lo.

> [!PROBLEM] O Studio diz "Nenhum disco de sistema para salvar".
> O computador não tem um disco de sistema com um sistema de arquivos. Instale um sistema no disco dele primeiro ([](jsc:installing)).

> [!PROBLEM] O Studio diz "Nenhum Codificador de Padrões está conectado a este computador".
> Conecte um Codificador de Padrões ao computador com um Cabo Periférico ([](jsc:pattern_encoders)).

> [!PROBLEM] O Studio diz "A fila do codificador está cheia".
> Espere as gravações terminarem, ou pressione Cancelar na aba Codificador.

> [!PROBLEM] O Studio diz "Nenhuma Interface de Fabricação comandada por este computador tem espaço, ou todas já o guardam".
> Dê ao computador outra Placa de Fabricação para que ele comande mais interfaces, coloque outra interface no cabo de fabricação dele, ou remova uma receita no Gerenciador de Fabricação ([](jsc:crafting_manager)).

> [!PROBLEM] O Studio diz "Não carregado: essa interface não está mais no cabo de fabricação deste computador; escolha outra".
> Escolha outra interface em Para, ou deixe em "a primeira com espaço".

> [!SEE] jsc:patterns, jsc:pattern_encoders, jsc:crafting_manager, jsc:crafting_cards
