---
section: engine_choice
order: 394
icon: jsc:mainframe
---
# Iniciando, parando e trocando de motor

Você inicia, para e troca de motor na aba Serviços do Gerenciador de Rede, no próprio Mainframe ([](jsc:network_manager)). O cartão no alto da aba mostra o motor e como ele está, numa palavra: Rodando ou Trocando. Quando não tem nenhum rodando, é isso que o cartão diz. Os botões embaixo mudam conforme o estado.

```drawing jsc:desktop 97 A aba Serviços: o Midsoft IQL Server rodando no Mainframe dele, e dois Subframes emprestando a parte deles.
{"system":"jsc:frames_10","windows":[{"program":"jsc:network_manager","x":6,"y":6,"w":340,"h":210,"example":"services"}],"zoom":1.5,"zoom_x":0,"zoom_y":0}
```

## Os botões

A {{table}} mostra quais botões aparecem, e em quais dá para clicar.

Table: Os botões da aba Serviços

| Estado | Botões | Em quais dá para clicar |
| --- | --- | --- |
| Rodando | Configurar..., Parar, Trocar... | Em Parar e em Trocar. Configurar... está sempre apagado. |
| Trocando | Configurar..., Parar, Trocar... | Em nenhum: os três ficam apagados. |
| Parado, ou nenhum escolhido | Iniciar... | Em Iniciar..., se tiver algum motor instalado. |

Um botão ou faz o que diz, ou não faz nada. Se o servidor recusar o clique, nada acontece, e a aba volta a mostrar o estado de verdade.

## Parando um motor

O botão Parar não pergunta nada. Ele para o motor ativo, que continua instalado e escolhido, e a rede fica sem motor até você iniciar um.

A aba então diz "Nenhum motor da rede rodando". O que está guardado continua guardado, e as Operações em andamento seguem até o fim. Você ainda pode pegar e guardar itens, mas os crafts e tudo o que se digita em IQL são recusados até um motor rodar.

Um motor só roda com o Mainframe ligado. Se você desliga o Mainframe, o motor para junto, e quando liga de novo, ele volta sozinho.

## Iniciando um motor

1. Clique em Iniciar... na aba Serviços.
2. Escolha o motor na lista "Iniciar um motor da rede".
3. Clique em Iniciar para confirmar.

A lista já vem com o primeiro motor parado selecionado. A nota dele diz "O motor inicia na hora e planeja todo pedido novo."

Se você escolher um motor instalado que não é o ativo, a rede passa para ele na hora, sem as etapas demoradas de uma troca.

## Trocando de motor

Uma troca passa a rede do motor que está rodando para outro que já está instalado. Ela leva um tempo, e a aba mostra Trocando até acabar. O motor novo só começa no fim.

> [!DEFINE] troca de motor
> A passagem, que leva um tempo, de um motor instalado para outro. Enquanto ela dura, nenhum motor planeja.

1. Instale o motor novo, como explicado mais embaixo, se ele ainda não estiver na lista da aba.
2. Clique em Trocar... na aba Serviços.
3. Escolha o motor na lista "Trocar o motor da rede".
4. Leia o que a janela diz, e clique em Trocar para confirmar.

Deu certo quando o cartão mostra o nome do motor novo e a palavra Rodando. Na janela, o botão Trocar fica apagado se você escolher o motor que já está ativo ({{table}}).

Table: O que a janela Trocar diz

| A linha da janela | O que ela quer dizer |
| --- | --- |
| Os pedidos novos vão para <motor novo>. | Daqui para a frente, quem planeja é o motor novo. |
| As <número> Operações em andamento terminam nos planos com que começaram. | O que já está rodando não é planejado de novo. |
| Scripts escritos nos comandos próprios do <fabricante do motor antigo> podem parar de funcionar; o núcleo do IQL funciona em todo motor. | Instruções que usam os extras do motor antigo podem falhar, mas o básico do IQL continua funcionando. |
| <Subframe> não vai receber trabalho até rodar <motor novo> também. | Um Subframe só recebe trabalho quando roda o mesmo motor que o Mainframe. |
| Nenhum outro motor instalado neste Mainframe. Instale um pelo disco para trocar este. | Ainda não existe outro motor para colocar no lugar. |

> [!DEFINE] Subframe
> Um segundo Mainframe na rede, que empresta a força dele para o primeiro quando os dois rodam o mesmo motor.

## Quanto tempo leva uma troca

Uma troca leva 40 ticks, mais um tick para cada quatro tipos de item guardados na rede, até no máximo 2.400 ticks. Um tick é o passo do relógio do jogo: 20 ticks dão um segundo.

> [!DEFINE] Tick
> Um vigésimo de segundo no jogo.

> [!DEFINE] Tipo de item
> Um dos itens diferentes que a rede guarda, como o lingote de ferro.

Table: Quanto tempo leva uma troca

| Tipos de item guardados | Tempo |
| --- | --- |
| 0 | 40 ticks, 2 segundos |
| 400 | 140 ticks, 7 segundos |
| 9.440 ou mais | 2.400 ticks, 2 minutos |

A janela de progresso passa pelas etapas da troca, uma por uma. Na etapa Manter, o N é quantas Operações ainda estão rodando.

Table: As etapas de uma troca

| Etapa na janela de progresso | Parte do tempo |
| --- | --- |
| Parar de aceitar planos novos | 2% |
| Manter N Operações em andamento nos seus planos | 2% |
| Parar <motor antigo>, ou Nada a parar, se a rede não tinha nenhum | 2% |
| Iniciar <motor novo> | 2% |
| Descobrir armazenamento e máquinas | 22% |
| Construir os índices | 60% |
| Publicar as capacidades | 10% |

A parte mais demorada é a dos índices, porque a rede passa por cada tipo de item que guarda. No fim, a janela diz Pronto.

Durante a troca, nenhum motor planeja. As Operações que já estavam andando continuam, mas um pedido novo que precise de um plano é recusado até o motor novo estar pronto. Quando o tempo acaba, ele vira o motor ativo e começa a rodar.

## Instalando um motor

Um motor é um programa, e você instala ele no Mainframe como qualquer outro ([](jsc:programs)). O disco dele aparece nos baús das construções abandonadas da era dele, e um Programador também vende ([](jsc:abandoned_buildings), [](jsc:computer_villagers)). Coloque o disco em uma unidade ligada ao Mainframe e digite o comando no prompt dele. Se a sua rede tem um Mirror, ele instala o motor pelo mesmo nome ([](jsc:mirror)).

A {{table}} mostra o disco de cada motor e o que digitar.

Table: Como instalar cada motor

| Motor | O disco dele | No prompt |
| --- | --- | --- |
| Midsoft IQL Server | Era Legacy, um CD | `install iqlengine` |
| NextgreIQL | Era Legacy, um CD | `install nextgreiql` |
| Prophet YourIQL | Era Legacy, um CD | `install youriql` |
| Prophet Database | Era Vintage, um disquete | `install prophetdb` |

A instalação coloca o motor na lista do Mainframe, na versão da era dele. Se nenhum motor estava escolhido, o novo já vira o ativo e começa na hora. Se já tinha um, o novo fica esperando na lista até você clicar em Trocar... ou em Iniciar...

A instalação é recusada se o motor já estiver instalado, ou se ele não existir para a era desse Mainframe.

> [!WARNING] Formatar o disco do Mainframe apaga todos os motores instalados nele.

Se você remover o motor que está rodando, a rede fica sem motor, como se você tivesse parado ele.

## O comando iqlengine

O Midsoft IQL Server também tem um comando só dele, o iqlengine, que você digita no prompt do Mainframe. O motor roda lá, então o comando só existe lá: num PC, o prompt responde que não conhece a palavra. E um Mainframe sem o Midsoft IQL Server instalado também não conhece.

A {{table}} mostra os verbos do iqlengine.

Table: Os verbos do iqlengine

| Verbo | O que ele faz |
| --- | --- |
| `start` | Inicia o Midsoft IQL Server. Se outro motor estiver ativo, a rede passa para o Midsoft na hora. |
| `stop` | Para o Midsoft IQL Server, mas só se ele for o motor ativo e estiver rodando. |
| `status` | Diz se o Midsoft IQL Server está rodando ou parado. |
| `role` | Diz qual é o papel do motor deste Mainframe. Com orchestrator ou subframe depois, muda o papel ([](jsc:subframes)). |

Numa rede que roda o NextgreIQL, iqlengine stop responde que o Midsoft IQL Server já está parado, porque ele não é o motor ativo.

## Se algo der errado

> [!PROBLEM] Você clica em Trocar e nada acontece.
> O botão fica apagado durante uma troca, quando o motor escolhido já está rodando, ou quando o Mainframe está desligado. Olhe primeiro a palavra do estado.

> [!PROBLEM] Você clica em Iniciar, e a aba continua dizendo que nenhum motor está rodando.
> Faltou memória no Mainframe, e o sistema dele encerrou o motor. Feche alguns programas ou coloque mais memória, e clique em Iniciar de novo.

> [!PROBLEM] A janela Trocar diz que nenhum outro motor está instalado.
> Instale outro motor pelo disco dele, numa unidade ligada ao Mainframe.

> [!PROBLEM] A aba Serviços diz que nenhum motor está instalado.
> Coloque o disco de um motor numa unidade ligada ao Mainframe e instale ele.

> [!PROBLEM] A troca está demorando mais do que você esperava.
> Ela demora mais quanto mais tipos de item a rede guarda, até 2 minutos.

> [!SEE] jsc:engine_problems, jsc:midsoft_iql_server
