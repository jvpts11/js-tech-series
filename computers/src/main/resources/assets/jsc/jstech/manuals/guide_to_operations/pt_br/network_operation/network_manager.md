---
section: network_operation
order: 104
icon: jsc:monitor
---
# O Gerenciador de Rede

O Gerenciador de Rede é a sala de controle da rede. É um programa de área de trabalho, e só o Mainframe o roda: você o abre no Mainframe, e nenhum outro computador consegue.

Você não o instala: ele vem com as áreas de trabalho do Frames e do Linux. Dê ao Mainframe um desses sistemas, e clique no ícone do Gerenciador de Rede na área de trabalho do monitor ligado à placa de vídeo do Mainframe ([](jsc:monitors)).

Suas oito abas mostram a rede por oito lados. Cada uma é uma forma de perguntar à rede o que ela guarda, o que está fazendo e quão bem está fazendo.

Acima das abas fica a linha da rede: o seu nome, o seu id e quantos nós ela tem. Renomear... dá um nome à rede, pelo qual o Network Interactor, o BorderLink e o Wi-Fi a chamam; digitar net name "um nome" no shell do Mainframe faz o mesmo.

A {{table}} mostra as oito abas.

Table: As oito abas

| Aba | O que mostra |
| --- | --- |
| Dispositivos | Todo nó que a rede conhece, com o seu tipo, se está online ou offline e há quanto tempo está ligado. |
| Processos | As Operações em andamento, uma linha cada. Um clique abre uma, com os botões Fechar e Cancelar. |
| Hardware | A capacidade de orquestração, as filas paralelas, o buffer de RAM e o armazenamento da rede, e quantos computadores de cada tipo existem. |
| Mapa | A rede desenhada: as máquinas como ícones em anéis pelo seu estado, os cabos por família com o seu tráfego, como Hierarquia ou como Planta. |
| Log | Duas vistas no topo. Operations: as Operations registradas, filtradas por tipo, por quem pediu e por período. Eventos: o que aconteceu com cada máquina da rede, das mais recentes para as mais antigas. |
| Estatísticas | Quantas Operations de cada tipo terminaram na última hora, no último dia ou nos últimos 7 dias, quanto tempo esperaram e correram, o pico do dia e a capacidade usada. |
| Serviços | Os motores e serviços do Mainframe, e os passos para trocar um motor ([](jsc:mainframe_services)). |
| Sem fio | O Wi-Fi da rede, o seu nome, a sua senha e se ele a pede, e cada access point da rede ([](jsc:wireless)). |

O Mapa desenha cada máquina como um ícone do seu tipo num anel pelo seu estado: verde no ar, âmbar ocupada, vermelho fora do ar, cinzento desligada, e um anel vermelho para um NAME CONFLICT. Cada uma pende pelo seu cabo daquilo por onde está ligada: o Mainframe, um roteador óptico ou a seção de datacenter onde está o seu rack. Os cabos mantêm a cor da sua família, e pontos correm por eles com o tráfego da máquina, do verde ao vermelho à medida que ela fica mais ocupada. **Hierarquia** dispõe a rede como uma árvore a partir do Mainframe; **Planta** põe cada máquina onde ela está no mundo, vista de cima. As seções de datacenter e os roteadores são grupos: clique num para abri-lo e de novo para fechá-lo. As redes federadas aparecem como nuvens depois dos seus WAN gateways. Arraste para deslocar, gire a roda para dar zoom e aperte **Enquadrar** para ver a rede inteira; o minimapa no canto mostra onde você está.

Clique numa máquina para lê-la no painel lateral: o endereço, o estado, a carga do processador, a memória e a ligação. A caixa de busca escurece cada máquina cujo nome não bate. A legenda abaixo lista os cabos em uso e as cores do tráfego, e a linha de baixo conta as máquinas e os grupos fechados. Um Monitor Holográfico mostra o Mapa como um volume, e uma máquina peça por peça ([](jsc:monitors)).

Pressione Índice sobre o Mapa para ver como o índice da rede está nos seus frames, quando os Subframes lhe emprestam a sua memória. Cada frame mostra a sequência de letras dos tipos de itens que guarda e quantas linhas, e cada ligação a partir do Mainframe o salto que uma consulta paga por ela, em milissegundos do mundo. Clique num frame para ler a parte dele à direita: as suas linhas, a sua memória, os núcleos que acrescenta, a sua ligação e a parte das consultas que caem nele. Um frame no cabo mais lento é nomeado em âmbar ([](jsc:databases_weight)).

A aba Processos lista o trabalho que a rede está fazendo agora. Cada Operação tem a sua própria prioridade e o seu próprio registro de quanto já andou ([](jsc:what_operations_are)).

```drawing jsc:desktop 97 O Network Manager na sua aba Wireless.
{"system":"jsc:frames_10","windows":[{"program":"jsc:network_manager","x":6,"y":6,"w":360,"h":220,"example":"wireless"}],"zoom":1.25}
```

## Os eventos da rede

A vista Eventos da aba Log é o log de eventos da rede, à parte das suas Operações. Cada linha tem a hora, um nível, a máquina e o que aconteceu. INFO é algo que aconteceu, como uma máquina ligada ou desligada. WARN é algo para olhar, como um evento do mundo previsto ou em curso. ERROR é algo que deu errado, como dois Mainframes numa mesma rede.

Três listas acima dela filtram o que ela mostra: o nível, a máquina (ou a própria rede) e até quando atrás, da última hora a tudo o que ela guarda. Imprimir manda o que ela mostra para a impressora do computador. Exportar grava tudo num arquivo de texto num disco do Mainframe, um evento por linha.

A rede guarda os seus últimos sete dias, e no máximo 2.000 eventos. Os mais antigos dão lugar aos novos.

## As Operations e as estatísticas

A vista Operations da aba Log lista as Operations que o Mainframe registrou, com a hora em que cada uma terminou, o seu id, o que era, o seu estado e quem a pediu. Três listas acima dela filtram o que mostra: o tipo (com CRAFT, é o histórico das suas fabricações), quem pediu e até quando no passado. Imprimir manda o que ela mostra para a impressora do computador.

A aba Stats cobre o período que você escolhe: a última hora, o último dia ou os últimos 7 dias do jogo. Cada tipo de Operation tem a sua contagem por hora, quanto tempo esperou e correu em média e quantas falharam. Abaixo da tabela ficam o máximo de Operations que correram ao mesmo tempo hoje, com a hora do dia, e um gráfico da capacidade de orquestração usada nas últimas 2 horas. A aba Dispositivos dá o tempo ligado de cada máquina em dias e horas do jogo.

> [!DEFINE] Nó
> Qualquer bloco que a rede conhece: um Mainframe, um servidor, um Subframe ou um computador.

> [!DEFINE] Serviço
> Um programa instalado em um servidor, ou no Mainframe, que dá à máquina a sua função. Você escolhe os serviços de cada máquina.

## Se algo der errado

> [!PROBLEM] O Gerenciador de Rede não está nos seus programas.
> Ele só roda no Mainframe. Abra o Mainframe, não um Computador Pessoal. Se o Mainframe não tem área de trabalho, dê a ele um sistema que tenha uma, como o Frames ou um Linux com área de trabalho.

> [!PROBLEM] Um nó aparece como offline na aba Dispositivos.
> Ligue o nó e verifique se o trecho de cabos dele chega ao Mainframe ([](jsc:data_cables)).
