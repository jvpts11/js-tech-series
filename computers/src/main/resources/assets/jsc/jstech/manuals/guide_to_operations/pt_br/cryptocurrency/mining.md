---
section: cryptocurrency
order: 115
icon: jsc:mining_computer_standard
shows: [jsc:mining_computer_standard]
covers: [jsc:mining_computer_transition, jsc:mining_computer_standard, jsc:mining_computer_advanced, jsc:mining_computer_exa, jsc:motherboard_mng_exa, jsc:mining_riser_exa, jsc:motherboard_mng_transition, jsc:motherboard_mng_standard, jsc:motherboard_mng_advanced, jsc:mining_riser_transition, jsc:mining_riser_standard, jsc:mining_riser_advanced, jsc:asic_forge_s1, jsc:asic_forge_a2]
---
# Mineração: o minerador, o Computador de Mineração e os ASICs

É da mineração que saem os TRC. Um minerador usa o hashrate dele para procurar o próximo bloco, e quem acha ganha a recompensa, que vai para o endereço de pagamento do minerador: o endereço da sua carteira, que fica na aba Receber. O custo de verdade é a energia, porque minerar puxa os watts de todas as peças que estão minerando.

Dá para minerar com três coisas: qualquer computador da era Transition em diante com o minerador instalado, um Computador de Mineração, feito para carregar várias placas de vídeo, ou um ASIC, um bloco que não faz mais nada além disso. Então, antes de tudo, faça uma carteira ([](jsc:teracoin)), e depois escolha uma das três.

> [!DEFINE] Hashrate
> Quantos hashes por segundo um minerador consegue tentar. Um processador minera com a capacidade dele, e uma placa de vídeo com dez vezes a potência dela.

> [!DEFINE] Minerador Blockwright
> O programa que minera num computador, no prompt ou em segundo plano.

## O minerador no prompt

O Minerador Blockwright é um programa da era Transition que roda em todos os sistemas. Você consegue ele do mesmo jeito que a Carteira Cripto: num DVD achado nas construções abandonadas dessa era, com um Programador, ou num Mirror ([](jsc:programs)).

Depois de instalar, passe o seu endereço para ele: miner --address e o endereço. Digite miner para ver ele minerar, e Q para parar. Já miner start deixa o minerador em segundo plano, trabalhando sempre que o computador estiver ligado, e miner stop encerra. Para saber como ele está indo, use miner status. Com miner --pool e o nome de um pool, ele minera para esse pool, e com miner --alone, só para você. Se você não disser nenhum dos dois, ele minera para o primeiro pool da rede ([](jsc:mining_pools)), ou sozinho, se a rede não tiver nenhum. E para minerar sozinho o computador nem precisa estar numa rede.

O computador lembra do endereço: rode miner de novo e ele paga para o mesmo, e ainda mostra qual é, por extenso. Para trocar, use miner --address outra vez. Se você deixar o minerador rodando no prompt e sair do mundo, ele continua em segundo plano quando o mundo carregar de novo, e aí é o miner stop que para ele.

Com miner --coin eta ele minera Ethera em vez de Teracoin, só com as placas de vídeo, e só até o Merge do Ethera. Para voltar ao Teracoin, use miner --coin trc. Cada moeda guarda o seu próprio endereço ([](jsc:ethera)).

```command
id: jsc:command/mc_net/miner
```

## O Computador de Mineração

O Computador de Mineração é um rig: uma estrutura aberta de três andares, com tudo à mostra. Embaixo ficam as fontes, até quatro. No meio, a placa de mineração, com o processador e a memória, e o disco. E em cima, em pé nos risers, as placas de vídeo. O da era Transition ocupa um bloco só e leva 4 placas de vídeo. Os da Standard, da Advanced e da Exa têm dois blocos de largura e levam 6, 8 e 8. Ele é um computador de verdade, mas não precisa de um monitor para trabalhar: você entra nele por ssh ([](jsc:remote_access)) ou acompanha ele pelo Painel de Mineração.

```scene
{"blocks": [{"state": "jsc:mining_computer_transition[facing=south]", "x": 0, "y": 0, "z": 0}, {"state": "jsc:mining_computer_standard[facing=south]", "x": 3, "y": 0, "z": 0}, {"state": "jsc:mining_computer_advanced[facing=south]", "x": 6, "y": 0, "z": 0}, {"state": "jsc:mining_computer_exa[facing=south]", "x": 9, "y": 0, "z": 0}], "caption": "Os Computadores de Mineração da Transition, da Standard, da Advanced e da Exa. Arraste para girar.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.4}}
```

Quando você coloca o rig, a frente dele fica virada para você. Da era Standard em diante, o segundo bloco dele fica à sua esquerda, olhando de frente, então deixe esse espaço livre: se tiver qualquer coisa no caminho, nada é colocado, e umas partículas mostram o que está atrapalhando. Todos os blocos do rig aceitam energia, o cabo de acesso da era dele ou de uma mais antiga, e um cabo periférico, em qualquer face ([](jsc:power_supplies)).

1. Coloque o Computador de Mineração e abra ele.
2. Ponha a placa de mineração da era dele, um processador, memória, um disco, um riser da mesma era para cada placa de vídeo que ele vai levar, e uma fonte no primeiro lugar, o da esquerda. Se as placas pedirem mais, coloque outras fontes ao lado.
3. Com o rig desligado e uma placa de vídeo na mão, mire num riser livre e clique para encaixar a placa. Para tirar uma, agache com a mão vazia e clique nela.
4. Ligue o rig, com um monitor e a unidade de onde você vai instalar no cabo periférico dele, e instale um sistema e o minerador ([](jsc:installing)).
5. Defina o endereço de pagamento no prompt dele, com miner --address.
6. Na tela de montagem, ative MINERAR AO LIGAR, para ele minerar toda vez que ligar, e INÍCIO AUTO, para ele ligar sozinho.

Deu certo quando a tela diz MINERANDO no lugar de RODANDO, e HASHRATE mostra o quanto as placas estão fazendo. Daí em diante, pode até tirar o monitor.

Um riser aceita placas de vídeo da era dele ou de uma mais antiga. E, num riser, a placa minera com toda a potência: a mineração não sofre com o corte do slot.

O resto sofre. Um rig com um framework de IA instalado treina modelos para a rede dele ([](jsc:ai_statements)), mas o riser tem uma linha só, e ali cada placa rende um oitavo do que rende num slot x16. Se é para treinar de verdade, leve as placas para um computador com slots x16 ou para um Servidor de IA ([](jsc:ai_racks)).

### As quatro fontes

Um rig funciona com uma fonte só, mas tem lugar para mais três, para quando as placas pedem mais watts do que uma consegue dar. A potência delas se soma. O rig divide as placas entre as fontes que estão nele, na ordem, da esquerda para a direita: com quatro fontes e oito placas, a primeira alimenta as placas 1 e 2, a segunda as placas 3 e 4, e assim por diante. A primeira também alimenta a placa-mãe, com o processador, a memória e o disco.

Cada fonte tem uma cor: laranja, azul, vermelho e verde, da esquerda para a direita. Os cabos que saem dela levam essa cor, no rig e na tela de montagem, e a luz dos risers das placas dela também.

Table: O que acontece com as placas

| Quando | O que para |
| --- | --- |
| Uma fonte é tirada ou falha | Só as placas que ela alimenta |
| As placas pedem mais watts do que a fonte delas dá | Só as placas que ela alimenta |
| A primeira fonte é tirada, falha ou não aguenta | O rig inteiro |
| Você põe de volta uma fonte no lugar | Nada: as placas dela voltam a trabalhar |

Se você tira uma fonte com o rig ligado, as placas dela não passam para as outras, e assim nenhuma fica sobrecarregada. Desligue o rig, e ele divide as placas de novo entre as fontes que sobraram.

Na tela de montagem, cada fonte mostra quantos watts ela tem e quanto está dando, e FONTES diz quantas das quatro estão trabalhando. Deixe o mouse ali em cima para ver quanto sai de cada uma. Quando uma não dá nada, a palavra no canto de cima, à direita, diz qual é, como em FONTE 3. A telinha dos rigs Standard, Advanced e Exa também avisa.

E as fontes se gastam uma por uma, cada uma pelos watts que ela dá ([](jsc:power_supplies)).

## Os ASICs

Um ASIC é um bloco da Blockwright que só sabe minerar. Ele não tem sistema: é na janela dele que você escolhe o endereço de pagamento e o pool. Basta levar energia até ele e colocar ele na rede com um cabo de dados, e ele minera enquanto receber os watts de que precisa.

```scene
{"blocks": [{"state": "jsc:asic_forge_s1[facing=south]", "x": 0, "y": 0, "z": 0}, {"state": "jsc:asic_forge_a2[facing=south]", "x": 2, "y": 0, "z": 0}], "caption": "O Blockwright Forge S1 e o Forge A2. Arraste para girar.", "height": 110, "view": {"pitch": 20.0, "yaw": -25.0, "zoom": 1.3}}
```

1. Coloque o ASIC, e leve energia e o cabo de acesso da era dele, ou de uma mais antiga, até qualquer face dele.
2. Clique nele para abrir a janela.
3. Digite o endereço da sua carteira no campo embaixo de PAGA PARA, e aperte DEFINIR.
4. Aperte o botão embaixo de POOL para passar para o próximo pool da rede, ou aperte Sozinho para minerar só para você ([](jsc:mining_pools)). Um ASIC novo procura o pool da rede, então, se a rede não tiver nenhum, ele não faz nada até você apertar Sozinho.

No topo da janela aparece o que o ASIC está fazendo: MINERANDO, ou o motivo de ele não estar. SEM ENERGIA quer dizer que não chega energia nele. SEM ENDEREÇO, que falta o endereço de pagamento. SEM POOL, que o pool dele não está na rede. E AGUARDANDO, que o dono do pool ainda não aceitou ele.

Table: Quanto cada um minera

| Minerador | Hashrate | Consumo |
| --- | --- | --- |
| Um rig Transition com quatro placas | uns 13.600 H/s | os watts das peças dele |
| Um rig Standard com seis GTX 1060 | uns 157.000 H/s | os watts das peças dele |
| Um rig Advanced com oito RX 6600 | uns 467.000 H/s | os watts das peças dele |
| Forge S1 (Standard) | 1.000.000 H/s | 1.400 W |
| Forge A2 (Advanced) | 10.000.000 H/s | 3.200 W |

O que um rig minera é a soma das placas dele, então o mesmo rig rende mais ou menos com outras placas: com oito RX 580, por exemplo, são uns 233.000 H/s.

## Como fazer

A bancada de cada era monta o seu próprio Computador de Mineração ([](jsc:electronics_workbench)), e também a Placa de Mineração MF e os Risers de Mineração que vão nele. Aqui está a receita de cada era, da mais antiga à mais nova.

```recipes
type: jsc:transition_electronics
making: jsc:mining_computer_transition
```

```recipes
type: jsc:standard_electronics
making: jsc:mining_computer_standard
```

```recipes
type: jsc:advanced_electronics
making: jsc:mining_computer_advanced
```

```recipes
type: jsc:exa_electronics
making: jsc:mining_computer_exa
```

Já os ASICs são feitos na bancada Standard e na Advanced:

```recipes
type: jsc:standard_electronics
making: jsc:asic_forge_s1
```

```recipes
type: jsc:advanced_electronics
making: jsc:asic_forge_a2
```

## Se algo der errado

> [!PROBLEM] Uma placa de vídeo não encaixa num riser.
> Desligue o rig, mire num riser livre, e veja se a placa é da era do riser ou de uma mais antiga.

> [!PROBLEM] A tela do rig diz FONTE 2, e algumas placas estão paradas.
> Essa fonte saiu do lugar, falhou, ou as placas dela pedem mais watts do que ela dá. Deixe o mouse em cima de FONTES para ver qual é o caso. Coloque uma fonte nova ali, ou tire uma das placas que ela alimenta.

> [!PROBLEM] O rig não liga, e o consumo dele passa do que a fonte dá.
> A primeira fonte alimenta a placa-mãe e a parte dela das placas de vídeo. Coloque mais uma fonte, para ela ficar com menos placas, ou uma mais forte no primeiro lugar.

> [!PROBLEM] O minerador diz que não tem endereço de pagamento.
> Passe um para ele: miner --address e o endereço da sua carteira. No ASIC, é na janela dele.

> [!PROBLEM] O minerador diz que nada nesta máquina faz hashes.
> Coloque um processador nela, ou encaixe placas de vídeo nos risers do rig.

> [!PROBLEM] Aparece "Desligue o rig primeiro" em cima da hotbar.
> As placas só entram e saem com o rig desligado. Desligue ele, e aí encaixe ou tire a placa.

> [!PROBLEM] Aparece "Ponha um riser aqui primeiro, na tela do rig" em cima da hotbar.
> Não tem riser nesse lugar. Abra a tela de montagem do rig e coloque um ali.

> [!PROBLEM] Um rig da era Standard ou mais novo não é colocado.
> Ele tem dois blocos de largura, e o bloco à esquerda dele, olhando de frente, não está livre. Libere o espaço e coloque de novo.

> [!PROBLEM] A janela de um ASIC diz SEM ENERGIA.
> Não chega energia nele. Leve até qualquer face dele um cabo que traga energia.

> [!PROBLEM] A janela de um ASIC diz SEM POOL.
> O pool que ele escolheu não está na rede. Aperte o botão embaixo de POOL para outro pool da rede, ou Sozinho para minerar só para você. Um ASIC novo também diz isso numa rede sem nenhum pool.

> [!SEE] jsc:teracoin, jsc:mining_pools
