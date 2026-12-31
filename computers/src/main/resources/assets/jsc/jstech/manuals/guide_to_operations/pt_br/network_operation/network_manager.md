---
section: network_operation
order: 104
icon: jsc:monitor
---
# O Gerenciador de Rede

O Gerenciador de Rede é a sala de controle da rede: ele mostra todas as máquinas dela, o que a rede está fazendo e o que precisa da sua atenção. Só o Mainframe roda ele, então é lá que você abre. Em nenhum outro computador ele funciona.

Não precisa instalar nada. Ele vem com todo sistema que tem área de trabalho: o Frames do 95 em diante, o Linux com uma área de trabalho, o CDE e os sistemas da Quince. O MC-NET não tem. Coloque no Mainframe um dos outros, e clique no ícone do Gerenciador de Rede no monitor ligado à placa de vídeo dele ([](jsc:monitors)).

```drawing jsc:desktop 97 O Gerenciador de Rede na página Sem fio.
{"system":"jsc:frames_10","windows":[{"program":"jsc:network_manager","x":6,"y":6,"w":360,"h":220,"example":"wireless"}],"zoom":1.25}
```

## As páginas

As páginas ficam do lado da janela, em três grupos. Cada sistema desenha do seu jeito: uma árvore no Frames 95, um painel azul no XP, uma lista nos mais novos. A {{table}} diz para que serve cada uma.

Table: As dez páginas

| Página | O que você faz nela |
| --- | --- |
| Visão geral | Vê, num relance, se a rede está funcionando bem. |
| Dispositivos | Acha uma máquina, vê como ela está e fixa o endereço dela. |
| Mapa | Vê como as máquinas estão ligadas, e o que passa por cada cabo. |
| Operations | Acompanha o trabalho em andamento, muda a prioridade ou cancela. |
| Log | Lê o que aconteceu, com as máquinas e com os seus itens. |
| Estatísticas | Conta as Operações da última hora, do último dia ou dos últimos 7 dias. |
| Serviços | Inicia, para e troca o motor e os serviços da rede ([](jsc:mainframe_services)). |
| Hardware | Vê tudo o que as suas máquinas somam, e quanto disso está em uso. |
| Endereçamento | Dá nomes aos computadores, abre portas e cuida dos certificados ([](jsc:addresses)). |
| Sem fio | Define o nome e a senha do Wi-Fi, e vê quem está nele ([](jsc:wireless)). |

## Visão geral

A janela abre aqui. A primeira linha diz como a rede está: que está funcionando bem, ou que precisa de uma mão e quantas coisas há para ver. Essas coisas ficam em Para ver: uma máquina que caiu, um servidor quase cheio, um certificado para expirar, duas máquinas com o mesmo nome. Clique em uma para ir direto aonde se resolve.

Quatro medidores mostram quanto da rede está em uso: Orquestração, Armazenamento, Tráfego e Energia. O gráfico é o tráfego da última hora, com o crafting e os arquivos separados. Embaixo dele ficam as Operações que estão rodando e as máquinas com mais trabalho.

Renomear dá outro nome à rede. Digitar net name "um nome" no prompt do Mainframe dá no mesmo ([](jsc:network_identity)).

## Dispositivos

Todas as máquinas estão aqui, separadas por tipo, as que estão no ar e as que caíram. No ar e Caídas, em cima da lista, deixam só um dos dois grupos, e Achar uma máquina procura pelo nome.

Clique em uma máquina para ver o resto do lado: o sistema, o lugar dela no mundo, o endereço, o processador e a memória. Fixar IP mantém o mesmo endereço para sempre, e Conectar abre a tela dela daqui mesmo ([](jsc:remote_access)).

Uma máquina sem ligação explica o motivo: o cabo passou do alcance, e ela diz de quanto, ou a fibra dobra, e ela diz em que bloco. Sumiu uma máquina da rede? É aqui que você olha primeiro ([](jsc:data_cables)).

## O Mapa

Cada máquina é um desenho pequeno dela mesma, ligado pela linha do cabo. Uma marca avisa quando ela está ocupada, quando caiu, e quando dois computadores atendem pelo mesmo nome. Arraste para andar pelo Mapa, use a roda do mouse para chegar mais perto e aperte Ajustar para ver tudo. Há três jeitos de olhar para ele.

Em Hierarquia, o Mainframe fica no meio e as outras em volta, em pilhas por tipo. Clique numa pilha para abri-la. As redes federadas aparecem depois do gateway que leva até elas.

Em Planta, cada máquina fica onde ela está no mundo, vista de cima.

Em Índice, você vê o que a rede sabe dos seus itens, como uma prateleira comprida que vai da primeira letra à última. Quando há Subframes emprestando memória, a prateleira é dividida entre eles e o Mainframe, e cada parte diz o quanto está cheia e quanto tempo uma consulta espera por ela. Se uma delas estiver lenta, a página explica por que e o que ajudaria ([](jsc:databases_weight)).

Se você tiver óculos AR com você, escolha uma máquina e aperte Levar meus óculos AR até aqui: eles mostram o caminho até ela ([](jsc:ar_glasses)). Em um Monitor Holográfico, o Mapa fica no ar, e uma máquina pode ser vista peça por peça.

## Operations

Cada linha é uma Operação: em que ponto ela está, quanto falta e quem pediu. Esperando, Falharam e Feitas hoje, em cima da lista, mostram as outras.

Clique em uma para abri-la. Ali você muda a prioridade ou cancela ([](jsc:cancelling_and_the_log)). Embaixo da lista ficam as filas: o processador do Mainframe e cada placa de vídeo dele fazem uma Operação de cada vez ([](jsc:states_and_queues)).

## O log

O log guarda dois tipos de linha, juntos: o que aconteceu com as máquinas e as Operações que terminaram. Tudo, Operations e Problemas, em cima da lista, escolhem o que aparece, e Procurar no log acha uma palavra. Clique em uma linha comprida para lê-la inteira.

Table: Os níveis de um evento

| Nível | O que significa |
| --- | --- |
| `INFO` | Algo que aconteceu, como uma máquina ligada. |
| `WARN` | Algo que merece atenção, como uma tempestade a caminho. |
| `ERROR` | Algo que deu errado, como uma máquina que ficou sem energia. |

Imprimir manda a página para a impressora do computador, e Salvar como.. grava em um arquivo. Ficam guardados os últimos sete dias, até 2.000 eventos.

## Hardware e Estatísticas

Hardware soma as suas máquinas: a orquestração, a memória para mover itens, o armazenamento, quantos crafts cabem ao mesmo tempo e a ligação mais lenta em uso.

Estatísticas cobre a última hora, o último dia ou os últimos 7 dias do jogo. Para cada tipo de Operação, diz quantas terminaram, quanto esperaram e quanto levaram em média, e quantas falharam. Do lado ficam os itens mais pedidos e a hora em que mais Operações rodaram ao mesmo tempo.

> [!DEFINE] Nó
> Qualquer bloco que a rede conhece: um Mainframe, um servidor, um Subframe ou um computador.

> [!DEFINE] Serviço
> Um programa instalado em um servidor, ou no Mainframe, que dá uma função para aquela máquina. É você que escolhe os serviços de cada uma.

## Se algo der errado

> [!PROBLEM] O Gerenciador de Rede não aparece nos seus programas.
> Ele só roda no Mainframe, então procure lá, e não em um Computador Pessoal. Se o Mainframe não tem área de trabalho, instale nele um sistema que tenha, como o Frames XP ou um Linux com área de trabalho ([](jsc:installing)).

> [!PROBLEM] Uma máquina está Caída em Dispositivos.
> Ligue ela, e confira se o cabo chega até o Mainframe ([](jsc:data_cables)).

> [!PROBLEM] O Mapa diz que um Subframe está lento.
> Ele está num cabo mais lento que os outros, então toda consulta à parte dele espera pela ida e volta. Ligue ele com fibra, ou deixe essa memória com uma máquina que esteja mais perto.

> [!SEE] jsc:network_identity, jsc:mainframe_services, jsc:addresses, jsc:cancelling_and_the_log
