---
section: mod_integrations
order: 159
---
# Visualizadores de receitas: JEI, EMI e REI

Um visualizador de receitas é uma tela que lista como as coisas são feitas. JEI, EMI e REI são três deles, e cada um é opcional. O REI mostra tudo o que o JEI e o EMI mostram da série. Com o JEI ou o EMI instalado, você pode enviar uma receita do visualizador ao Pattern Studio, que escreve os padrões para a autofabricação ([](jsc:pattern_studio)).

No JEI, cada receita que você pode enviar tem um botão de transferência, e no EMI um botão de preencher. Pressioná-lo move os ingredientes da receita para o Pattern Studio. O Studio tem duas abas para isso, e a receita vai para a que couber.

## Onde a receita cai

Table: Onde cai uma receita

| Receita | Cai em | O que você vê |
| --- | --- | --- |
| Uma receita de fabricação | A aba Bancada | Os seus ingredientes preenchem a grade na ordem do visualizador. |
| Qualquer outra receita | A aba Máquina | Uma célula de dados para cada entrada e cada saída. |

A aba Bancada tem uma grade de nove células, três por três. Os ingredientes a preenchem linha por linha, na ordem em que o visualizador os mostra. Qualquer ingrediente além do nono fica de fora.

A aba Máquina recebe as outras receitas, como as das máquinas do J's Industrial. Cada entrada e cada saída vira ali uma célula de dados: um item com a sua quantidade, ou um fluido em milibaldes (mB).

> [!DEFINE] Visualizador de receitas
> Uma tela de um mod que lista receitas: quais ingredientes formam qual resultado.

> [!DEFINE] Botão de transferência
> O botão de um visualizador de receitas que envia os ingredientes de uma receita ao Pattern Studio.

> [!DEFINE] Lista de ingredientes
> O painel lateral de um visualizador de receitas que lista os itens que você pode usar como ingredientes.

> [!DEFINE] Milibalde (mB)
> A unidade de volume de fluidos na rede: um milésimo de balde.

## Antes de a transferência funcionar

O Pattern Studio precisa ser a janela da frente da sua área de trabalho, ou o botão de transferência recusa e o visualizador mostra um erro.

Você também pode arrastar um item da lista de ingredientes do JEI ou do EMI para uma célula do Studio. A célula recebe esse item, como se você o tivesse clicado com o item no cursor.

## EMI, REI e Industrial

O EMI e o REI listam as mesmas receitas e podem mostrar uma das suas categorias. O EMI faz tudo o que o JEI faz: preenche o Pattern Studio, aceita que você arraste para as células dele, lista à parte cada classe de um chip e cada instalador, e diz na página de um instalador quem o vende e onde ele é encontrado. Uma receita não passa do REI para o Pattern Studio, então use o JEI ou o EMI quando quiser uma transferência.

Quando o J's Industrial está instalado, as suas receitas de maceração e de compressão também aparecem no JEI, no EMI e no REI, cada uma na sua própria categoria.

## O que os visualizadores mostram

O JEI, o EMI e o REI desenham as máquinas da série do mesmo jeito.

- Uma máquina com uma face própria, como toda máquina de cadeia do J's Computers, mostra cada receita nessa face em funcionamento: o laço tocando, a lâmpada RUN acesa e a tela dizendo quanto a receita demora. Os itens da receita ficam nas portas da face, e os líquidos e os gases nos visores da face, cada um dizendo na sua dica de ferramenta quanto a receita leva ou faz.
- Um multibloco que pode ser mostrado antes de ser construído tem uma página própria, com uma prévia dele e os seus materiais. Procure os usos de um bloco e você encontra os multiblocos feitos com ele.
- Os passos de uma wafer têm uma página cada: litografia, corrosão a plasma, implantação de íons, deposição e encapsulamento. Cada página mostra o passo rodando na face da própria máquina. Aperte U numa wafer em processo para ver os passos por que ela passa.
- A Air Separation Unit também tem a sua página, na sua face.
- Clique na seta de progresso na tela de uma máquina e o visualizador abre nas receitas que essa máquina trabalha. A dica da seta diz que ela mostra as receitas.

## Pondo uma receita numa máquina

Com a tela de uma máquina aberta, as receitas desse tipo de máquina têm um botão que move uma receita para dentro da máquina: o mais no JEI e no REI, o botão de preencher no EMI. Ele move um conjunto das entradas, ou o equivalente a uma pilha quando você pede mais ao visualizador. As entradas aparecem na aba Principal da máquina.

O botão fica cinza, e diz por quê, quando a máquina não trabalha esse tipo de receita, quando a máquina tem poucos slots de entrada para a receita, ou quando você não tem tudo o que a receita leva.

## Se algo der errado

> [!PROBLEM] O botão de transferência mostra "Abra o Pattern Studio para transferir receitas".
> Abra o Studio na área de trabalho, traga-o para a frente e pressione o botão de novo.

> [!PROBLEM] A receita cai nas células erradas.
> A aba Bancada preenche a grade na ordem do visualizador. Reorganize as células na aba Bancada.

> [!PROBLEM] A aba Máquina diz "O rascunho de máquina precisa de uma entrada e uma saída."
> Uma receita sem itens ou fluidos que possam ser mapeados deixa o rascunho incompleto. Adicione a entrada ou a saída que faltam na aba Máquina.

> [!PROBLEM] O Studio diz "Não é uma receita de máquina: <name>".
> Só as receitas que as máquinas fabricam cabem na aba Máquina. Escolha uma receita que uma máquina fabrique.

> [!SEE] jsc:pattern_studio, jsc:pattern_encoders
