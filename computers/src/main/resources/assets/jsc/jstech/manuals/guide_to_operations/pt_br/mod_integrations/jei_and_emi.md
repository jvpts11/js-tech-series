---
section: mod_integrations
order: 159
---
# Visualizadores de receitas: JEI, EMI e REI

Um visualizador de receitas é um mod com uma tela que mostra como cada coisa é feita. JEI, EMI e REI são três deles, e todos são opcionais: instale o que você preferir, e todas as receitas da série vão estar nele. Eles também poupam trabalho, porque no JEI e no EMI basta um clique para uma receita ir direto para o Estúdio de Patterns e virar um padrão do autocrafting ([](jsc:pattern_studio)).

> [!DEFINE] Visualizador de receitas
> A tela de um mod que lista receitas: quais ingredientes fazem qual resultado.

> [!DEFINE] Botão de transferência
> O botão de um visualizador que manda os ingredientes de uma receita para o Estúdio de Patterns.

> [!DEFINE] Lista de ingredientes
> O painel lateral de um visualizador, com os itens que você pode usar como ingrediente.

> [!DEFINE] Milibalde (mB)
> A medida de volume dos fluidos na rede: a milésima parte de um balde.

## Mandando uma receita para o Estúdio de Patterns

1. Abrir o Estúdio de Patterns na área de trabalho do computador e deixar ele como a janela da frente.
2. Procurar a receita no visualizador.
3. Apertar o botão de transferência, que é o de mais, no JEI, ou o botão de preencher, no EMI. O Estúdio passa para a aba certa, com a receita já lá dentro.
4. Conferir o rascunho e carregar ou salvar.

Se você passar o mouse por cima do botão antes de apertar, os ingredientes que a sua rede já sabe craftar ficam marcados de verde.

Table: Para onde vai cada receita

| Receita | Vai para | O que você vê |
| --- | --- | --- |
| Uma receita de crafting table | A aba Crafting | Os ingredientes enchem a grade, na ordem do visualizador. |
| Qualquer outra receita | A aba Máquina | Uma célula para cada entrada e para cada saída. |

A aba Crafting tem uma grade de nove células, três por três, e os ingredientes entram linha por linha, na ordem em que o visualizador mostra. Se a receita tiver mais de nove, o resto fica de fora. E onde ela aceita qualquer item de um tipo, como qualquer tábua, a célula também aceita.

A aba Máquina recebe todas as outras receitas, seja qual for o mod da máquina. Cada entrada e cada saída vira uma célula: um item com a quantidade, ou um fluido em milibaldes (mB). Um subproduto chega com a chance dele.

Também dá para arrastar um item da lista de ingredientes do JEI ou do EMI para uma célula do Estúdio. É como se você tivesse clicado nela com o item no cursor.

E as teclas do visualizador funcionam em cima do que as janelas do computador mostram. Coloque o mouse em um item da janela Rede ou do Planejador de Crafting e aperte a tecla das receitas dele, ou a dos usos.

Com um plano do Visual Paradox na frente, em vez do Estúdio, o mesmo botão põe a receita no plano, como um passo ([](jsc:production_plans)).

## O que cada um faz

O JEI e o EMI fazem as mesmas coisas: mandam receitas para o Estúdio de Patterns, deixam arrastar itens para as células dele, listam separadas cada classe de um chip e cada instalador, e dizem, na página de um instalador, quem vende e onde ele é encontrado. O REI mostra as mesmas receitas, só que elas não vão dele para o Estúdio de Patterns. Se você quer essa transferência, use o JEI ou o EMI.

Com o J's Industrial instalado, as receitas de maceração e de compressão dele também aparecem no JEI, no EMI e no REI, cada uma na sua categoria.

## O que os visualizadores mostram

Os três desenham as máquinas da série do mesmo jeito.

- As máquinas que têm uma tela própria, como todas as da cadeia do J's Computers, mostram a receita nela, funcionando: a animação rodando, a lâmpada RUN acesa e o visor dizendo quanto tempo leva. Os itens ficam nas portas, e os líquidos e gases, nos visores de vidro. Passe o mouse em cima de cada um para ver quanto a receita gasta ou faz.
- Um multibloco que pode ser visto antes de ser construído tem uma página só dele, com uma prévia e a lista de materiais. Se você procurar os usos de um bloco, encontra os multiblocos que levam ele.
- Os passos de um wafer têm uma página cada um: litografia, corrosão a plasma, implantação de íons, deposição e encapsulamento. Cada página mostra o passo na tela da máquina dele. Para ver por quais passos um wafer em processo ainda passa, procure os usos dele.
- A Unidade de Separação de Ar também tem a página dela, na própria tela.
- Clique na seta de progresso da tela de uma máquina, e o visualizador abre nas receitas que ela faz.

## Colocando uma receita em uma máquina

Com a tela de uma máquina aberta, as receitas daquele tipo de máquina ganham um botão que coloca os ingredientes nela: o de mais, no JEI e no REI, e o de preencher, no EMI. Ele coloca o suficiente para uma receita, ou uma pilha inteira se você pedir mais. Os ingredientes aparecem na aba Principal da máquina.

O botão fica cinza, e diz o motivo, se a máquina não faz aquele tipo de receita, se ela tem menos espaços de entrada do que a receita pede, ou se você não tem todos os ingredientes.

## Se algo der errado

> [!PROBLEM] O botão de transferência mostra "Abra o Estúdio de Patterns para transferir receitas".
> Abra o Estúdio na área de trabalho, deixe ele na frente e aperte o botão de novo.

> [!PROBLEM] A receita foi para as células erradas.
> A grade é preenchida na ordem do visualizador. Arrume as células na aba Crafting.

> [!PROBLEM] O Estúdio diz "O rascunho de máquina precisa de uma entrada e uma saída".
> A receita usa itens ou fluidos que o Estúdio não conhece, e o rascunho ficou incompleto. Coloque o que falta na aba Máquina.

> [!PROBLEM] Uma receita da série não aparece no visualizador.
> Ele só mostra as receitas dos mods que você tem. Veja se o mod dela está instalado, e se nenhum modpack tirou a receita.

> [!SEE] jsc:pattern_studio, jsc:pattern_encoders
