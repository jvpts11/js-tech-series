---
section: hardware
order: 19
icon: jsc:cpu_integra_centro_c5_4690k
covers_family: jsc:processors
---
# Processadores

O processador, ou CPU, é quem faz as contas do computador. Qualquer programa que você abre é, no fundo, o processador seguindo uma lista de instruções, uma atrás da outra, muito rápido. Sem um, o computador não liga, e num Mainframe são os processadores que decidem a velocidade da rede inteira.

Dois números dizem do que um processador é capaz: quantos núcleos ele tem e o clock, em GHz. Os núcleos são quantos trabalhos ele faz ao mesmo tempo, e o clock é a velocidade de cada um.

> [!DEFINE] Núcleo
> Uma parte do processador que trabalha sozinha, ao mesmo tempo que os outros núcleos dele.

> [!DEFINE] Clock
> A velocidade de cada núcleo, em GHz (gigahertz): quantos bilhões de batidas ele dá por segundo.

A dica de um processador mostra os núcleos e o clock, a capacidade em itens por tick (it/t), o consumo em watts, o soquete e o conjunto de instruções. Num Mainframe, a capacidade dos processadores se soma, e o total é quantos itens por tick a rede consegue mover ([Mainframes](jsc:mainframes)).

## Escolhendo e colocando

O processador tem que combinar com a placa-mãe: o soquete precisa ser o dela, e a era também. A dica da placa-mãe diz os dois ([](jsc:motherboards)). Você monta um processador na Bancada de Eletrônica da era dele ([](jsc:electronics_workbench)), ou acha um numa construção abandonada ([](jsc:abandoned_buildings)).

Com ele na mão, você deve:

1. Colocar primeiro a placa-mãe no computador, porque é ela que abre os soquetes.
2. Encaixar o processador num soquete. Se a placa-mãe tiver dois ou mais, ela funciona com um só ocupado.
3. Abrir REFRIGERAÇÃO e colocar um cooler em cima do processador. Sem cooler, ele superaquece assim que começa a trabalhar, e o computador desliga ([](jsc:cooling)).

Muitos processadores aguentam um clock mais alto do que aquele com que são vendidos, e o firmware de um computador que você montou deixa você tentar ([](jsc:overclocking)).

## Conjuntos de instruções

Todo processador fala um conjunto de instruções, que é como se fosse o idioma dele. Um programa feito para um conjunto roda nele e nos mais novos da mesma linha, mas nunca num mais antigo, nem numa linha diferente. Por isso dois processadores de conjuntos diferentes não ficam no mesmo computador, e um sistema feito para um conjunto não instala num processador de outro.

A {{table}} mostra os conjuntos de instruções.

Table: Os conjuntos de instruções

| Conjunto de instruções | Tamanho da palavra | Roda programas feitos para |
| --- | --- | --- |
| IA-16 | 16 bits | IA-16 |
| x86 | 32 bits | x86 e IA-16 |
| x86-64 | 64 bits | x86-64, x86 e IA-16 |
| x86-64 APX | 64 bits | x86-64 APX, x86-64, x86 e IA-16 |
| 68k | 32 bits | 68k |
| PowerPC | 32 bits | PowerPC |
| ARM32 | 32 bits | ARM32 |
| ARM64 | 64 bits | ARM64 |
| ARMv9 | 64 bits | ARMv9 e ARM64 |
| SPARC V7 | 32 bits | SPARC V7 |
| SPARC V8 | 32 bits | SPARC V8 e SPARC V7 |
| SPARC V9 | 64 bits | SPARC V9, SPARC V8 e SPARC V7 |
| IA-64 | 64 bits | IA-64 |

Os processadores da Integra e da Velocion acompanham as eras: IA-16 na Vintage, x86 na Legacy, x86-64 da Transition em diante e x86-64 APX na Exa. Já o 68k, o PowerPC e o ARM64 são da Quince: o Motoroller 68000, o PowerQ G3 e o G4 e os Quince Q1 a Q3 só entram nas placas lógicas dela. Os chips Q trazem a memória dentro deles, dividida com o vídeo, então a máquina funciona sem nenhum pente de memória. O SPARC é da Sun e da Prophet, e o IA-64 é o do Itanic, e os dois também só entram nas placas-mãe das próprias casas.

Um programa só passa de uma linha para outra quando é compilado para as duas. O comando sigma build --isa powerpc,x86-64, por exemplo, faz um build universal, que roda em ambas ([](jsc:sigma_compile)). Outra saída é um tradutor, que alguns sistemas trazem: ele faz o programa rodar no processador errado, só que mais devagar. O Champollion roda programas PowerPC em processadores x86-64 com metade da velocidade, o Champollion 2 roda programas x86-64 nos chips da Quince com quatro quintos dela, e o Refract faz isso nos outros chips ARM com três quartos. O Itanic não precisa de tradutor para rodar programas x86: o Merced e o McKinley fazem isso no próprio chip, com 15% da velocidade, e do Madison em diante é uma camada de software, com metade.

O tamanho da palavra muda de era em era, e com ele muda o tamanho de um item. Você vai ver esses mesmos números nos discos ([Unidades e ticks](jsc:units_and_ticks)).

A {{table}} mostra os dois tamanhos em cada era.

Table: Tamanho da palavra e de um item em cada era

| Era | Tamanho da palavra | Tamanho de um item |
| --- | --- | --- |
| Vintage | 16 bits | 1 MB |
| Legacy | 32 bits | 16 MB |
| Transition | 64 bits | 256 MB |
| Standard | 64 bits | 256 MB |
| Advanced | 64 bits | 256 MB |
| Exa | 64 bits | 256 MB |
| Singularity | 64 bits | 256 MB |

## Quais processadores existem

O mod tem 295 processadores: os da Integra e os da Velocion, os da Quince, os da Sun e da Prophet, e a linha Itanic da Integra. Os que vêm com gráficos integrados dizem isso na dica, e acendem um monitor sem precisar de placa de vídeo.

Os **Celer** são os mais baratos de cada soquete da Integra, do 300A da Vintage ao G6900 da Advanced, que foi o último com esse nome; no lugar deles ficou o Processor 300. Um Celer tem só um ou dois núcleos e pouca capacidade, mas leva apenas um ou dois chips embaixo de uma tampa simples de alumínio. Por isso ele é ótimo para um primeiro computador, para um minerador ou para qualquer máquina que só precise ficar ligada.

Os processadores da Exa são feitos de chiplets, vários pedaços de silício no mesmo encapsulamento. Além dos núcleos de desempenho, que são os que a dica conta, eles têm núcleos de eficiência. Cada um também traz um processador neural, para o trabalho de IA: com ele no computador, o Neural Manager mostra quantos trilhões de operações por segundo ele faz ([](jsc:neural_manager)).

Os SPARC da Sun, do SuperSPARK ao UltraSPARK III, são módulos: uma plaquinha com o processador e o cache dele, que fica em pé no conector MBus, UPA ou Fireplane da placa-mãe. As linhas T e M e o Itanic já vão em soquetes. As placas-mãe de todos eles são as da própria Sun, da Prophet e da Pakard.

Os módulos de processador quântico da IMB, do Kookaburra ao Albatross, não entram em computador nenhum. A dica deles mostra quantos qubits lógicos têm, quantas portas um problema pode rodar neles e quanto consomem, quase tudo para se manterem frios. O lugar deles é pendurados no candelabro de um computador quântico ([](jsc:quantum_computer)).

## Se algo der errado

> [!PROBLEM] Ele não encaixa.
> Ou ainda não tem placa-mãe no computador, ou o soquete ou a era dele não são os dela. Use um processador do mesmo soquete e da mesma era.

> [!PROBLEM] O computador esquenta e desliga logo depois de ligar.
> Falta o cooler em cima do processador, ou ele é fraco demais. Coloque um no lado REFRIGERAÇÃO da tela de montagem ([](jsc:cooling)).

> [!PROBLEM] A montagem diz que o conjunto de instruções da CPU não corresponde.
> Use só processadores do mesmo conjunto de instruções.

> [!PROBLEM] Um sistema não instala, ou o firmware não acha nada para iniciar num disco.
> Esse sistema foi feito para outro processador. Use um feito para o desta máquina.

> [!PROBLEM] A montagem diz que há CPUs demais.
> Tire processadores, ou use uma placa-mãe com mais soquetes.

> [!SEE] jsc:motherboards, jsc:cooling, jsc:mainframes, jsc:eras
