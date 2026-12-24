---
section: hardware
order: 26
icon: jsc:tower_cooler_standard
covers_family: jsc:cooling
---
# Refrigeração e temperatura

Todo watt que uma peça consome vira calor, e o computador precisa se livrar dele. Quando não consegue, ele fica mais lento, e se continuar esquentando, desliga sozinho. O quanto ele consegue tirar é o orçamento de calor: uma parte vem do próprio gabinete, e o resto você acrescenta com coolers em cima dos processadores e ventoinhas no gabinete.

> [!DEFINE] Orçamento de calor
> Quantos watts de calor um computador consegue tirar de si mesmo.

## O que todo computador precisa ter

**Coloque um cooler em cima de cada processador.** Sem ele, o calor do processador não tem para onde ir, e não adianta o gabinete ser bom ou estar cheio de ventoinhas: assim que o computador começa a trabalhar, passa de 90 °C, fica lento e desliga a 100 °C. Se um computador novo morre um minuto depois de ligar, é a primeira coisa para conferir.

Para montar a refrigeração, você deve:

1. Abrir a tela de montagem e ir para REFRIGERAÇÃO, na aba embaixo das luzes ([](jsc:assembly_screen)).
2. Colocar um cooler no encaixe em cima de cada processador.
3. Colocar ventoinhas nos encaixes que o gabinete tiver, atrás, no topo e na frente.
4. Conferir TEMP e CALOR: enquanto o calor não passar do orçamento, a temperatura fica abaixo de 80 °C.

A aba tem uma luz, que fica acesa enquanto falta refrigeração para o que está dentro do computador. O cooler e a ventoinha têm que ser da era do gabinete ou de uma mais antiga, porque os mais novos não entram. Você monta os dois na Bancada de Eletrônica da era deles ([](jsc:electronics_workbench)).

Algumas máquinas já vêm com a refrigeração do processador pronta, e nelas não vai cooler nenhum: as workstations da Sun e da Pakard, e, da Quince, os computadores tudo-em-um e o Russet Studio. Um PowerQ G4 também traz o próprio dissipador, então dispensa o cooler.

## Quanto calor cada peça tira

A {{table}} mostra a parte do gabinete.

Table: Quanto cada gabinete tira

| Gabinete | Tira | Encaixes de ventoinha |
| --- | --- | --- |
| Minitorre AT da Vintage | 60 W | 1 na frente |
| Torre ATX da Legacy | 100 W | 1 atrás, 1 na frente |
| Torre média da Transition | 150 W | 1 atrás, 2 na frente |
| Simples, da Standard à Exa | 200 W | 1 atrás, 2 na frente |
| High Performance, da Standard à Exa | 300 W | 1 atrás, 2 no topo, 3 na frente |
| Aesthetic, da Standard à Exa | 150 W | 1 atrás, 1 no topo, 2 na frente |

O resto vem das peças, que melhoram a cada era:

Table: Quanto cada peça de refrigeração tira

| Peça | Vintage | Legacy | Transition | Standard | Advanced | Exa |
| --- | --- | --- | --- | --- | --- | --- |
| Cooler de Fábrica | 20 W | 60 W | 100 W | 150 W | 200 W | 250 W |
| Cooler Torre | não tem | não tem | não tem | 250 W | 300 W | 350 W |
| MF AquaLoop 240 ou 360 | não tem | não tem | não tem | 300 W | 400 W | 500 W |
| Ventoinha de Gabinete | 20 W | 30 W | 40 W | 50 W | 60 W | 80 W |

O MF AquaLoop é um water cooler. Além do encaixe em cima do processador, ele ocupa dois encaixes de ventoinha com o radiador: os do topo, se o gabinete tiver, ou os da frente. O de 360 mm também ocupa só dois. O radiador já vem com as próprias ventoinhas.

Um exemplo: um Computador Pessoal da Standard com 395 W de peças fica tranquilo num gabinete simples com um cooler de fábrica e três ventoinhas, porque 200 W, 150 W e mais 3 vezes 50 W dão 500 W.

## A temperatura

A conta é a temperatura do ambiente, mais 60 °C vezes o calor dividido pelo orçamento. Então, com o ambiente a 20 °C e o calor igual ao orçamento, o computador fica a 80 °C. O ambiente depende do bioma: uns 20 °C nas planícies, 38 °C no deserto, 8 °C na neve, e no Nether são 10 °C a mais.

O calor acompanha o trabalho. Parado, o computador faz mais ou menos um terço do calor das peças, e só chega ao total trabalhando no máximo. Por isso, um computador que parece frio ainda pode superaquecer quando for exigido.

A {{table}} mostra o que acontece em cada temperatura.

Table: O que a temperatura faz

| Temperatura | O que acontece |
| --- | --- |
| Até 80 °C | Velocidade total |
| De 80 °C a 90 °C | Ele vai perdendo velocidade, até chegar a 85% a 90 °C |
| 90 °C | Ele desacelera só o necessário para não passar de 90 °C, podendo cair até 25% da velocidade |
| 100 °C | Desligamento térmico: se nem com 25% ele segura o calor, desliga na hora |

Além de reduzir a capacidade do computador e os créditos dos programas dele, trabalhar quente gasta a fonte duas vezes mais rápido ([](jsc:power_supplies)). E um desligamento térmico é sempre repentino: os discos são verificados na próxima vez que ele ligar, e parte do que está neles pode se corromper ([](jsc:corruption_and_the_defrag)). O computador só liga de novo quando esfriar abaixo de 60 °C, ou, se o ambiente já passar de 55 °C, quando estiver a 5 °C dele. O autoteste do firmware avisa o que aconteceu e segue em frente.

Quando você muda alguma coisa, a temperatura leva uns trinta segundos para chegar perto do valor novo. Dá para ver ela na janela de montagem, na página de hardware do firmware, em Refrigeração, no Gerenciador de Dispositivos, e no quadro TEMP da aba Local do terminal.

O gabinete de um Mainframe tira 1.500 W sozinho, e o cooler de cada soquete soma a isso. Já um servidor de rack não tem cooler próprio, porque quem refrigera ele é o rack ([](jsc:rack_cooling_and_heat)).

## Se algo der errado

> [!PROBLEM] O computador está mais lento do que deveria, e marca 90 °C.
> Ele faz mais calor do que consegue tirar. Coloque um cooler melhor ou mais ventoinhas, ou tire uma peça.

> [!PROBLEM] O computador apaga logo depois de ligar, mesmo cheio de ventoinhas.
> Algum processador está sem cooler, e a dica do TEMP confirma. Coloque um.

> [!PROBLEM] O computador apagou e não liga mais.
> Ele chegou a 100 °C e se desligou. Espere esfriar abaixo de 60 °C, e melhore a refrigeração antes de ligar de novo.

> [!PROBLEM] Um cooler ou uma ventoinha não entra.
> A peça é de uma era mais nova que a do gabinete, ou o encaixe está embaixo do radiador de um water cooler, ou o water cooler não achou dois encaixes livres para o radiador.

> [!SEE] jsc:power_supplies, jsc:rack_cooling_and_heat, jsc:overclocking
