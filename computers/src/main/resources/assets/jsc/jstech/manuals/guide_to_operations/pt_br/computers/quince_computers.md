---
section: computers
order: 50
icon: jsc:russet_128k
covers_family: jsc:quince_computers
---
# Os computadores da Quince

A Quince faz os próprios computadores, do Russet 128K da Vintage até o qRusset colorido da Advanced. Eles são Computadores Pessoais em tudo, menos no gabinete: você instala um sistema, roda programas e mexe na rede por eles ([](jsc:personal_computers)). Já as máquinas Pro da Quince, a Russet Power G4 e as duas Russet Pro, são Computadores Workstation, cada uma com o seu gabinete e a sua placa lógica ([](jsc:workstation_computers)).

```scene
{"blocks": [{"state": "jsc:russet_128k[facing=south]", "x": 0, "y": 0, "z": 0}], "caption": "O Russet 128K, o primeiro all-in-one da Quince. Arraste para girar.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

A {{table}} mostra as máquinas de cada era e os sistemas que a Quince fez para elas.

Table: Os computadores da Quince por era

| Era | All-in-ones | Torres e o Studio | Sistemas |
| --- | --- | --- | --- |
| Vintage | Russet 128K | Nenhuma | Quince System |
| Legacy | qRusset G3, em seis sabores | Russet Power G4 | Quince OS 9, Quince OS X |
| Transition | qRusset (Branco) | Russet Pro (Transition) | Quince OS X |
| Standard | qRusset (Fino) | Russet Pro (Standard) | Quince OS X |
| Advanced | qRusset, em sete cores | Russet Studio | quinceOS |

Uma máquina da Quince vem sem sistema, como todo computador. E nenhuma delas tem baia para unidade, então, para instalar um, ligue uma unidade nela e coloque a mídia do sistema ([](jsc:drives), [](jsc:installing)).

## As peças

O hardware da Quince é fechado. Cada máquina só aceita a Placa Lógica Quince dela, e essa placa não entra em nenhum outro gabinete. A memória, os discos e as placas de expansão são os de sempre. As Russet Pro levam o Dissipador Quince da era delas em cima do processador.

O all-in-one já traz a tela no próprio bloco, e ela funciona como a de um monitor: clique na tela para se sentar na frente dele, e em qualquer outro lugar do gabinete para abrir as peças. O som também sai dele mesmo.

As torres precisam de um monitor, e a Quince faz um para cada era, da Legacy em diante: o de tubo, em plástico grafite transparente, depois a tela plana com moldura de alumínio, a de vidro preto até a borda e a de moldura fininha. Eles funcionam como qualquer monitor da era, só que os planos só se juntam numa tela grande com outros iguais a eles.

## Os cabos e o botão

Os all-in-ones e o Studio só recebem cabos por trás, e o botão de energia também fica atrás. As torres recebem cabos como um Computador Pessoal, têm o botão na frente, e se você clicar nelas agachado a tampa do lado esquerdo sai.

Se você ligar uma máquina da Quince agachado, ela para nas opções de inicialização antes de começar. Na Legacy é o prompt do Open Firmware (digite quince-boot para continuar ou shut-down para desligar), na Transition e na Standard é o Startup Manager, e na Advanced são as Startup Options. Escolha um disco com as setas e aperte Enter. O Russet 128K não tem essas opções.

## As outras máquinas dela

A Quince também faz três Computadores de Crafting, nos gabinetes do Russet Pro (Transition), do Russet Pro (Standard) e do Russet Studio ([](jsc:crafting_computers)). A receita leva a máquina vazia e a Placa de Crafting da era dela. Cada um usa uma Placa Lógica Quince própria, que é a da máquina com quatro slots para as Placas de Crafting: você faz ela com a placa da máquina e os Slots PCIe x16 que faltam, no gabarito daquela placa.

Da Transition em diante, a Quince faz ainda um Computador Gateway WAN, em alumínio escovado ([](jsc:wan_gateways)). Ele usa a Placa Lógica Quince do Mainframe da era dele, a mesma do Quince Mainframe ([](jsc:mainframes)), e roda os sistemas da Quince.

## Como fazer

Cada máquina e a placa lógica dela são feitas na bancada da era delas ([](jsc:electronics_workbench)). Aqui está a receita da primeira, e o visualizador de receitas mostra as outras.

```recipes
type: jsc:vintage_electronics
making: jsc:russet_128k
```

As máquinas de várias cores são feitas sempre na primeira cor, e as outras você consegue tingindo a máquina vazia numa crafting table: o qRusset G3 sai em Azul Bondi, e o qRusset colorido, em azul.

## Se algo der errado

> [!PROBLEM] Uma placa-mãe não entra.
> A máquina da Quince só aceita a Placa Lógica Quince dela.

> [!PROBLEM] A tela mostra o Sad Quince.
> As peças não formam um computador, e a linha embaixo dele diz o que falta, como um processador ou memória. Desligue a máquina e coloque a peça.

> [!PROBLEM] A máquina fica parada no Startup Manager.
> Você ligou ela agachado. Escolha um disco e aperte Enter.

> [!PROBLEM] Você não acha o botão de energia.
> Nos all-in-ones e no Studio ele fica atrás, perto dos cabos.

> [!SEE] jsc:personal_computers, jsc:firmware
