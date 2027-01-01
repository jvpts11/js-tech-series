---
section: machines
order: 0
icon: jscore:copper_pipe
---
# Entradas e saídas: o que entra por onde

## O que é

> [!DEFINE] Porta
> O lugar na parede da máquina por onde um tipo de coisa entra ou sai.

Uma máquina de vários blocos tem uma porta para cada coisa que recebe e que entrega, e nada passa por outro lugar.

Todos os mods da série desenham as portas do mesmo jeito. A abertura diz o que passa ali. As luzes em volta dizem para que lado: verde entra, vermelho sai, e âmbar é de cabo, ou vale para os dois lados.

![Na esquerda entra, na direita sai](jscore:gui/guide/port/way "72x32")

<!-- page -->

![1 itens, 2 líquidos, 3 gases, 4 energia, 5 uma tensão só, 6 rede, 7 computador, 8 calor, 9 pesquisa](jscore:gui/guide/port/plate "142x104")

<!-- page -->

## Para que serve

Olhando para a porta, você já sabe que cano ou cabo levar até ali, e se a coisa entra ou sai.

Table: As portas pelo número

| Porta | O que chega nela |
| --- | --- |
| 1. Itens | Funil, cano de itens, barramento |
| 2. Líquidos | Cano de Cobre, balde |
| 3. Gases e químicos | Cano de Gás de Ferro, Cilindro de Gás |
| 4. Energia | Cabo de Cobre Isolado, qualquer cabo de FE |
| 5. Energia de uma tensão só | Uma linha daquela tensão |
| 6. A rede | Cabo de dados |
| 7. Um computador | Cabo periférico |
| 8. Calor | Linha de calor |
| 9. Um grupo de pesquisa | Cabo de Ligação de Pesquisa |

Para reconhecer de longe, repare no desenho: ripas são itens, uma boca azul pela metade é líquido, uma tampa cheia de furinhos é gás, e um anel quadrado dourado é energia.

Um líquido muito abaixo de zero, como o nitrogênio líquido, pede o Cano com Camisa de Vácuo no lugar do de cobre ([](jscore:basic_pipes)). Já o pino da porta de uma tensão só tem a cor da linha dela: amarelo é baixa, laranja é média, vermelho é alta, roxo é extra-alta e azul é ultra-alta ([](jscore:fe_converters)).

## Como conseguir

Quase toda porta é um bloco da própria máquina, como a Entrada de Líquido e a Saída de Gás. Você crafta elas junto com os outros blocos e coloca no lugar que o desenho da máquina pede. O Projetor de Estruturas mostra cada uma no lugar certo ([](jscore:structure_projector)).

## Como usar

Para levar um líquido ou um gás de uma máquina para outra:

1. Ache a saída da máquina que produz: a abertura de líquido ou de gás com as luzes vermelhas.
2. Coloque um cano saindo dessa face: Cano de Cobre para líquido, Cano de Gás de Ferro para gás ou químico.
3. Leve o cano até a abertura do mesmo tipo, mas com as luzes verdes, na máquina que vai usar.
4. Pronto. A máquina empurra sozinha para o cano o que ela produz, e você vê a coisa passando pelo vidro.

Se for pouca coisa, nem precisa de cano. Um balde usado numa porta de líquido enche ou esvazia ela. O Cilindro de Gás faz o mesmo com os gases: use ele numa porta vermelha para encher o cilindro, e agache e use numa verde para esvaziar ([](jscore:gas_cylinder)).

Para saber o que uma máquina entrega e o que ela pede, procure ela no JEI ou no EMI: os gases aparecem lá pelo nome, junto com os itens. As máquinas do J's Computers estão todas numa tabela só, com quantas portas de cada tipo elas têm ([](jsc:building_chain_machines)).

## As letras numa porta

Uma máquina que usa dois gases diferentes tem duas portas de gás, e cada uma só aceita o seu. Essas portas têm uma faixinha com as letras do gás na química e uma seta que mostra para que lado ele vai: HCl é cloreto de hidrogênio, H2 é hidrogênio, N2 é nitrogênio, O2 é oxigênio. A cor da faixa é a do cilindro daquele gás.

Já quando o que passa depende da receita, como no Reator Químico, duas portas do mesmo tipo dividem o que a receita pede. Com a máquina parada, qualquer uma aceita o que você levar. Com ela trabalhando, cada uma fica só com um dos dois.

## Blocos sem porta desenhada

Uma máquina de um bloco só recebe as coisas pelas faces, e você escolhe o que cada face faz com a Chave Inglesa Básica ([](jscore:basic_wrench)). Com a chave na mão, as faces aparecem coloridas: azul deixa entrar, âmbar deixa sair, verde faz as duas coisas.

Computadores, racks e monitores recebem os cabos por trás.

## O que pode dar errado

> [!PROBLEM] A máquina diz "Energia na TRASEIRA: não há porta ali. Use a porta da PARTE DE CIMA."
> O cabo encostou numa face que não tem porta. Leve ele até a face que a mensagem diz. Ela avisa a mesma coisa para itens e líquidos.

> [!PROBLEM] O cano encosta na máquina, mas não se liga nela.
> O cano é de outro tipo, ou aquela face não tem porta. O cano de líquido só se liga na boca azul, e o de gás, na tampa cheia de furinhos.

> [!PROBLEM] O gás chega na porta e não entra.
> A porta é de outro gás: leia a faixinha dela e leve o cano para a porta do lado. Também pode ser que o tanque esteja cheio, porque está faltando outra coisa para a máquina trabalhar.

> [!PROBLEM] Entrou o líquido errado.
> Use um balde vazio na porta para tirar ele de lá.

> [!SEE] jscore:basic_pipes, jscore:gas_cylinder, jscore:mekanism_and_gas_lines
