---
section: autocrafting
order: 146
icon: jsc:crafting_input_router
---
# Roteadores de Entrada e Barramentos de Recepção

São duas peças pequenas, que vão no cabo e trabalham junto com uma Interface de Crafting ([](jsc:crafting_interfaces)). O Barramento de Recepção de Crafting fica na saída da máquina e recolhe o que ela faz, por isso toda linha de máquina precisa de um. Já o Roteador de Entrada de Crafting leva um ingrediente até uma face de entrada, então ele só faz falta em máquinas que têm várias dessas faces.

```scene
{"balloons": [{"detail": "Fica encostado em uma face de entrada da máquina.", "number": 1, "part": {"box": [6, 2, 2, 16, 14, 14], "x": 0, "y": 0, "z": 1}, "text": "O Roteador de Entrada de Crafting"}, {"detail": "Fica encostado na saída da máquina.", "number": 2, "part": {"box": [0, 2, 2, 10, 14, 14], "x": 2, "y": 0, "z": 1}, "text": "O Barramento de Recepção de Crafting"}, {"number": 3, "part": {"x": 1, "y": 0, "z": 1}, "text": "A máquina"}, {"number": 4, "part": {"x": 0, "y": 0, "z": 2}, "text": "O Cabo de Crafting"}], "blocks": [{"state": "minecraft:furnace[facing=south]", "x": 1, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:crafting_cable\"}],Links:[I;0,0,0,0,0,8,0,0,0],Parts:[{Face:5b,Type:\"jsc:crafting_input_router\",Data:{}}]}", "state": "jscore:cable", "x": 0, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:crafting_cable\"}],Links:[I;0,0,0,0,0,4,0,0,0]}", "state": "jscore:cable", "x": 0, "y": 0, "z": 2}, {"data": "{Wires:[{cable:\"jsc:crafting_cable\"}],Links:[I;0,0,0,0,0,8,0,0,0],Parts:[{Face:4b,Type:\"jsc:receiving_bus\",Data:{}}]}", "state": "jscore:cable", "x": 2, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:crafting_cable\"}],Links:[I;0,0,0,0,0,4,0,0,0]}", "state": "jscore:cable", "x": 2, "y": 0, "z": 2}], "caption": "Um Roteador de Entrada e um Barramento de Recepção no Cabo de Crafting, cada um em uma face de uma fornalha. Arraste para ver os dois por trás.", "height": 110, "view": {"zoom": 1.2}}
```

Os dois são colocados como a interface: com a peça na mão, clique com o botão direito no cabo, na face que encosta na máquina, ou direto naquela face da máquina. Depois de colocada, o botão direito abre a janela dela. E o modelo é um só para todas as eras, tanto do roteador quanto do barramento.

## O Roteador de Entrada de Crafting

O roteador vai no cabo que sai de uma Interface de Crafting, nunca no cabo principal. O cabo próprio da interface tem uma cor diferente, justamente para os dois não se juntarem ([](jsc:data_cables)). A interface manda cada entrada de um padrão pelo roteador escolhido para ela. Sozinho, o roteador não move nada: quem alimenta a máquina é a interface, que mede e contabiliza cada item que passa por ele.

Na janela do roteador tem um filtro com cinco espaços. Clique em um espaço com um item para listar ele ali, e clique de mão vazia para limpar. Um balde lista o fluido que está dentro. Se o filtro de um roteador tem uma certa entrada, é por ele que ela vai. Já um roteador com o filtro vazio aceita qualquer coisa. Se houver vários assim no mesmo cabo, a interface usa um que esteja em uma face que aceite aquele tipo de ingrediente, porque líquido não entra por uma entrada de itens.

Então, na maioria das máquinas, basta listar em cada roteador o que a face dele recebe. Se preferir escolher à mão, abra a janela da interface e clique em um padrão, na aba CONFIGURAR. Depois, clique no roteador que aparece ao lado de uma entrada para passar para o próximo do cabo, ou use o botão direito para voltar ao que o filtro escolhe. Cada entrada mostra como foi decidida: "escolhido à mão", "o filtro dele aceita" ou "ele aceita qualquer coisa".

Table: O que a interface diz sobre um roteador

| O que a tela diz | O que isso quer dizer |
| --- | --- |
| aceita aqui | O roteador leva essa entrada para a máquina por essa face. |
| não aceita nada aqui | O roteador não leva nenhuma entrada para essa face. |
| nenhuma máquina nessa face | Não tem nada na frente do roteador. |
| também é aceito por outro roteador | Dois roteadores aceitam a mesma entrada, e a tela diz qual deles a interface usa. |
| Lingote de Cobre x3 para Lingote de Bronze | Uma rota: três Lingotes de Cobre para o padrão do Lingote de Bronze. |

## O Barramento de Recepção de Crafting

O Barramento de Recepção de Crafting fica no cabo principal, encostado na saída da máquina. Ele recolhe o que sai dela e credita ao craft que colocou os ingredientes. A janela dele também tem um filtro, igual ao do roteador: se você listar alguma coisa, ele só recolhe aquilo, e vazio ele recolhe tudo.

Ele se vincula sozinho à Interface de Crafting que alimenta a máquina, esteja ela encostada na máquina ou usando os roteadores do próprio cabo, então quase nunca precisa configurar nada. Mas você também pode vincular à mão, a uma interface ou a várias, até 8. É assim que se resolve uma saída que cai em um baú ao lado da máquina: encoste o barramento no baú e vincule ele à interface.

Table: Os textos de vínculo de um barramento

| O texto | O que ele quer dizer |
| --- | --- |
| sozinho: a interface que alimenta esta máquina | O barramento achou a interface por conta própria. |
| à mão | Foi você que vinculou o barramento à interface. |
| VINCULAR A INTERFACE... | O botão que vincula o barramento a uma interface à mão. |

Para vincular à mão, você deve:

1. Clicar com o botão direito no barramento para abrir a janela dele.
2. Apertar o botão VINCULAR A INTERFACE..., que abre uma lista com as interfaces do Cabo de Crafting dele.
3. Clicar em uma interface para vincular. A caixa dela passa a mostrar "[x]", e outro clique desfaz o vínculo.

Se você tirar todos os vínculos, o barramento volta a se vincular sozinho. E se ele estiver vinculado a várias interfaces, o que chega é creditado na ordem de chegada.

Enquanto um job das interfaces dele está rodando, o que sai da máquina conta para esse job, até o limite do que o job colocou nela. O que já estava na máquina antes do job começar fica lá até ele acabar. Um fluido ou um químico que não está em nenhum padrão também fica, porque é a reserva da própria máquina. E quando nenhuma interface está trabalhando, o barramento manda para a rede tudo o que sair da máquina, como faz um Barramento de Importação ([](jsc:buses)): se você colocar um minério nela à mão, ele sai triturado e vai para a rede.

Table: Os estados de um barramento

| Estado | O que ele quer dizer |
| --- | --- |
| CREDITED | A saída contou para o craft que alimentou a máquina. |
| UNEXPECTED | A saída não está no padrão, então foi para a rede. |
| LATE | O job já tinha acabado, então a saída foi para onde vão as saídas daquele job. |
| SEM TAREFA | A máquina fez isso fora de um job, com o que você ou um funil colocou nela, e foi para a rede. |

## Como fazer

As Bancadas de Eletrônica fazem os dois, da Vintage em diante ([](jsc:electronics_workbench)).

```recipes
type: jsc:vintage_electronics
making: jsc:crafting_input_router
```

```recipes
type: jsc:vintage_electronics
making: jsc:receiving_bus
```

## Se algo der errado

> [!PROBLEM] A interface diz "nenhum roteador do cabo aceita: este padrão não pode rodar".
> Coloque um Roteador de Entrada de Crafting no cabo da interface, na face que recebe aquela entrada, e liste ela no filtro.

> [!PROBLEM] A tela diz "Não está no cabo de nenhuma interface: nada o usa."
> Coloque o roteador no cabo que sai de uma interface.

> [!PROBLEM] A tela diz que uma entrada é roteada aqui, mas o filtro não aceita ela.
> Mude o filtro para ele aceitar essa entrada, ou escolha outro roteador.

> [!PROBLEM] Um ingrediente entra pela face errada da máquina.
> Um roteador com o filtro vazio aceita qualquer coisa. Liste em cada roteador só o que a face dele recebe, ou escolha o roteador à mão na interface.

> [!PROBLEM] O barramento diz "em nenhuma rede".
> Coloque o barramento no Cabo de Crafting de uma rede, perto de uma interface.

> [!PROBLEM] O barramento diz "Não vinculado: nenhuma interface alimenta esta máquina. Vincule-o a uma à mão."
> Vincule ele a uma interface com o botão VINCULAR A INTERFACE... da janela dele.

> [!SEE] jsc:crafting_interfaces, jsc:buses, jsc:data_cables, jsc:when_a_craft_goes_wrong
