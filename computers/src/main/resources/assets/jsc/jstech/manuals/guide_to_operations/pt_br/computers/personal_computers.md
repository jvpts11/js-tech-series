---
section: computers
order: 49
icon: jsc:personal_computer
shows: [jsc:personal_computer]
covers_family: jsc:personal_computers
---
# Computadores Pessoais

O Computador Pessoal (PC) é o seu próprio computador, aquele em que você se senta. Você instala um sistema nele e roda programas, e a partir dele acessa a rede: armazena e retira itens, acompanha o funcionamento das máquinas e pede à rede que fabrique itens.

Por dentro, ele comporta uma placa-mãe, um processador (CPU), quatro módulos de memória (memória de acesso aleatório, ou RAM), quatro placas de vídeo (unidades de processamento gráfico, ou GPUs), dois discos e uma fonte de alimentação.

```table
{"caption": "O que um Computador Pessoal comporta", "rows": [[{"words": "Placa-mãe"}, {"literal": "1"}], [{"words": "Processadores"}, {"literal": "1"}], [{"words": "Memória"}, {"literal": "4"}], [{"words": "Placas de vídeo"}, {"literal": "4"}], [{"words": "Discos"}, {"literal": "2"}], [{"words": "Fonte de alimentação"}, {"literal": "1"}], [{"words": "Slots de armazenamento"}, {"literal": "up to 18"}]]}
```

O armazenamento é o espaço dos próprios discos, contado em slots de armazenamento: até 18 slots.

Cada era tem o seu próprio Computador Pessoal. A partir da era Standard, a Exa incluída, você pode escolher um gabinete simples, um gabinete de Alto Desempenho ou um gabinete Estético. As eras Vintage, Legacy e Transition têm um gabinete cada.

```scene
{"blocks": [{"state": "jsc:vintage_personal_computer[facing=south]", "x": 0, "y": 0, "z": 0}, {"state": "jsc:legacy_personal_computer[facing=south]", "x": 1, "y": 0, "z": 0}, {"state": "jsc:transition_personal_computer[facing=south]", "x": 2, "y": 0, "z": 0}, {"state": "jsc:personal_computer[facing=south]", "x": 3, "y": 0, "z": 0}, {"state": "jsc:advanced_personal_computer[facing=south]", "x": 4, "y": 0, "z": 0}, {"state": "jsc:exa_personal_computer[facing=south]", "x": 5, "y": 0, "z": 0}], "caption": "Os Computadores Pessoais das seis eras, da Vintage, à esquerda, à Exa. Arraste-os para girá-los.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.35}}
```

Algumas placas servem ao programa Workshop, que oferece uma bancada de trabalho, uma fornalha, uma mesa de encantamento e uma bigorna em uma só janela. Cada placa funciona em um Computador Pessoal a partir da era Legacy, e cada uma consome 15 W de energia.

Table: As placas do Workshop

| Placa | O que é |
| --- | --- |
| Placa de Bancada de Trabalho | Uma bancada de trabalho, em uma placa |
| Placa de Fornalha | Uma fornalha que não precisa de combustível, em uma placa |
| Placa de Encantamento | Uma mesa de encantamento com todas as estantes, em uma placa |
| Placa de Bigorna | Uma bigorna que nunca se desgasta, em uma placa |

O Workshop guarda no computador o que você coloca na janela dele: a grade de fabricação, a entrada e a saída da fornalha, o item a encantar e os itens na bigorna. Tudo isso se perde quando o computador quebra.

## Como colocar e conectar

Coloque o gabinete, e a frente dele se vira para você. O botão de energia fica na frente, e um clique nele liga ou desliga o computador ([](jsc:turning_on)). As baias para unidades e as portas USB da frente também funcionam dali ([](jsc:case_front)). Um clique em qualquer outro ponto do gabinete abre a janela dele, o interior do gabinete ([](jsc:assembly_screen)). Agache e use o gabinete com a mão vazia para tirar a tampa lateral esquerda e ver as peças, e de novo para recolocá-la.

O gabinete é só o hardware: você usa o computador num monitor. Conecte-o nesta ordem:

1. Leve energia a qualquer face dele, com qualquer cabo que traga energia. A fonte de alimentação dele a recebe ([](jsc:power_supplies)).
2. Ligue um monitor a ele com um Cabo Periférico em qualquer face, ou encoste o monitor bem nele, e use o vidro do monitor para se sentar diante do computador ([](jsc:monitors)).
3. Para alcançar a rede, ligue o cabo de acesso da era dele, ou de uma era mais antiga, na traseira dele, e leve esse cabo até um roteador ([](jsc:first_network)). A traseira é a única face que aceita a rede, e um Computador Pessoal não aceita cabo backbone.

## Como fazer

A bancada de cada era monta a sua própria versão ([](jsc:electronics_workbench)). Aqui está a receita de cada era, da mais antiga à mais nova.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_personal_computer
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_personal_computer
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_personal_computer
```

```recipes
type: jsc:standard_electronics
making: jsc:personal_computer
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_personal_computer
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_personal_computer
```

## Se algo der errado

> [!PROBLEM] A tela de montagem diz "Ainda não é um computador".
> Um computador precisa de uma placa-mãe, um processador, memória, um disco e uma fonte de alimentação.

> [!PROBLEM] A tela diz que o soquete do processador não combina com o soquete da placa-mãe.
> Escolha um processador com o soquete que a placa-mãe aceita ([](jsc:motherboards)).

> [!PROBLEM] A tela diz que há placas PCI Express demais para a placa-mãe.
> Retire uma placa, ou use uma placa-mãe com mais slots PCI Express.

> [!PROBLEM] A tela diz que a fonte de alimentação é insuficiente.
> Use uma fonte de alimentação que forneça mais watts do que as peças consomem ([](jsc:power_supplies)).

> [!PROBLEM] A tela diz que a placa-mãe não aceita esse tipo de memória.
> Use memória do tipo que a placa-mãe aceita ([](jsc:memory)).

> [!PROBLEM] O computador fica apagado quando você aperta o botão de energia.
> Nenhuma energia chega à fonte de alimentação dele, ou a montagem dele não está completa. Leve um cabo que traga energia a qualquer face dele ([](jsc:power_supplies)), e veja na janela dele o que falta.

> [!PROBLEM] O computador não está na rede, embora um cabo encoste nele.
> Ele só aceita a rede na traseira, e só o cabo de acesso da era dele ou de uma mais antiga. Mude o cabo para a traseira dele e leve-o até um roteador ([](jsc:routers)).

> [!SEE] jsc:first_computer, jsc:firmware
