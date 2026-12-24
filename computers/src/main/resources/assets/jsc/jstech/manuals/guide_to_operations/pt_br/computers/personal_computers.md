---
section: computers
order: 49
icon: jsc:personal_computer
shows: [jsc:personal_computer]
covers_family: jsc:personal_computers
---
# Computadores Pessoais

O Computador Pessoal (PC) é o seu computador, aquele em que você se senta para usar. Nele você instala um sistema e roda programas, e é por ele que você mexe na rede: guarda e pega itens, acompanha as máquinas trabalhando e pede para a rede craftar.

Ele vem como um gabinete vazio, e quem coloca as peças é você ([](jsc:first_computer)). A {{table}} mostra o que cabe dentro dele.

```table
{"caption": "O que cabe num Computador Pessoal", "rows": [[{"words": "Placa-mãe"}, {"literal": "1"}], [{"words": "Processadores"}, {"literal": "1"}], [{"words": "Memória"}, {"literal": "4"}], [{"words": "Placas de expansão, contando as de vídeo"}, {"literal": "4"}], [{"words": "Discos"}, {"literal": "2"}], [{"words": "Fonte de alimentação"}, {"literal": "1"}], [{"words": "Cooler do processador"}, {"literal": "1"}], [{"words": "Ventoinhas do gabinete"}, {"words": "de 1 a 6, conforme o gabinete"}], [{"words": "Baias de unidades"}, {"words": "até 2, conforme a era"}], [{"words": "Slots de armazenamento"}, {"words": "até 18"}]]}
```

Os quatro slots de expansão servem para tudo: placa de vídeo, placa de som, placa Wi-Fi e placa do Workshop disputam os mesmos lugares ([](jsc:expansion_cards)). O armazenamento dele é o espaço dos próprios discos, e funciona mesmo sem rede nenhuma; as telas contam esse espaço em slots de armazenamento, até 18 ([](jsc:local_storage)).

## Os gabinetes

Cada era tem o seu Computador Pessoal. Da Standard em diante, até a Exa, dá para escolher entre um gabinete simples, um de Alto Desempenho (High Performance) e um Estético (Aesthetic). O de Alto Desempenho é o que mais dissipa calor e o que tem mais lugares para ventoinha, já o Estético é todo de vidro e luz ([](jsc:cooling)). A Vintage, a Legacy e a Transition têm um gabinete só cada uma.

```scene
{"blocks": [{"state": "jsc:vintage_personal_computer[facing=south]", "x": 0, "y": 0, "z": 0}, {"state": "jsc:legacy_personal_computer[facing=south]", "x": 1, "y": 0, "z": 0}, {"state": "jsc:transition_personal_computer[facing=south]", "x": 2, "y": 0, "z": 0}, {"state": "jsc:personal_computer[facing=south]", "x": 3, "y": 0, "z": 0}, {"state": "jsc:advanced_personal_computer[facing=south]", "x": 4, "y": 0, "z": 0}, {"state": "jsc:exa_personal_computer[facing=south]", "x": 5, "y": 0, "z": 0}], "caption": "Os Computadores Pessoais das seis eras, do Vintage, à esquerda, até o da Exa. Arraste para girar.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.35}}
```

## Como colocar e conectar

Quando você coloca o gabinete no chão, a frente dele fica virada para você. É nela que está o botão de energia, e um clique nele liga ou desliga o computador ([](jsc:turning_on)). As baias e as portas USB da frente também funcionam ali mesmo ([](jsc:case_front)). Clicando em qualquer outro lugar, abre a janela dele, que é o lado de dentro ([](jsc:assembly_screen)). E, agachado e de mão vazia, o clique tira a tampa do lado esquerdo para você ver as peças; clique de novo para colocar ela de volta.

O gabinete é só o hardware: você usa o computador mesmo é no monitor. Para ligar tudo, você deve:

1. Levar energia a qualquer face dele, com qualquer cabo que traga energia. Quem recebe é a fonte ([](jsc:power_supplies)).
2. Ligar um monitor a ele com um Cabo Periférico em qualquer face, ou encostar o monitor bem nele. Depois, é só clicar na tela do monitor para se sentar na frente do computador ([](jsc:monitors)).
3. Instalar um sistema em um dos discos dele ([](jsc:installing)).
4. Para entrar na rede, ligar o cabo de acesso da era dele, ou de uma era mais antiga, na traseira dele, e levar esse cabo até um roteador ([](jsc:first_network)). A traseira é a única face que aceita a rede, e o cabo backbone ele não aceita. Da Legacy em diante, uma placa Wi-Fi faz o mesmo sem cabo nenhum ([](jsc:wireless)).

Dá para mudar ele de lugar quando você quiser. Ao ser quebrado, ele volta para você como um item só, com todas as peças no lugar e com o nome que você deu; só o que está nas unidades da frente sai separado.

## As placas do Workshop

Algumas placas são para o programa Workshop, que junta uma crafting table, uma fornalha, uma mesa de encantamento e uma bigorna numa janela só ([](jsc:workshop)). Elas funcionam num Computador Pessoal da era Legacy em diante, e cada uma consome 15 W.

Table: As placas do Workshop

| Placa | O que ela é |
| --- | --- |
| Placa de Crafting Table | Uma crafting table, numa placa |
| Placa de Fornalha | Uma fornalha que não precisa de combustível, numa placa |
| Placa de Encantamento | Uma mesa de encantamento com todas as estantes, numa placa |
| Placa de Bigorna | Uma bigorna que nunca se gasta, numa placa |

Elas trabalham com os seus próprios itens. Ao fechar a janela, você recebe de volta o que deixou na crafting table, na mesa de encantamento e na bigorna, e a fornalha continua trabalhando enquanto o computador estiver ligado. Se o computador for quebrado, o que estava nas placas cai do lado dele.

## Como fazer

A bancada de cada era monta a sua própria versão ([](jsc:electronics_workbench)). O que sai é o gabinete vazio, as peças você faz à parte. Aqui está a receita de cada era, da mais antiga à mais nova.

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

> [!PROBLEM] A dica do botão ENERGIA diz "Ainda não é um computador".
> Um computador precisa de placa-mãe, processador, memória, disco e fonte.

> [!PROBLEM] A janela diz "Este gabinete só aceita uma placa-mãe do seu tamanho e da sua era".
> Use uma placa-mãe da era do gabinete, num formato que ele aceite ([](jsc:motherboards)).

> [!PROBLEM] A janela diz "Este processador precisa de uma placa-mãe do seu soquete e da sua era".
> Escolha um processador com o mesmo soquete da placa-mãe ([](jsc:motherboards)).

> [!PROBLEM] A janela diz "A placa-mãe não aceita memória desta geração e era".
> Use uma memória de um tipo que a placa aceite ([](jsc:memory)).

> [!PROBLEM] A janela diz "O barramento desta placa não serve nos slots da placa-mãe".
> Use uma placa do mesmo barramento da placa-mãe, como PCI ou PCI Express ([](jsc:expansion_cards)).

> [!PROBLEM] O mostrador CONSUMO está vermelho, e o computador não roda.
> As peças consomem mais do que a fonte dá. Use uma de mais watts ([](jsc:power_supplies)).

> [!PROBLEM] O computador continua apagado quando você aperta o botão de energia.
> Ou não está chegando energia na fonte dele, ou falta alguma peça. Leve um cabo que traga energia até qualquer face dele ([](jsc:power_supplies)) e veja na janela o que falta.

> [!PROBLEM] O computador não está na rede, embora um cabo encoste nele.
> Ele só aceita a rede na traseira, e só pelo cabo de acesso da era dele ou de uma mais antiga. Passe o cabo para a traseira e leve ele até um roteador ([](jsc:routers)).

> [!SEE] jsc:first_computer, jsc:firmware
