---
section: operations
order: 132
icon: jsc:mainframe
---
# O que é uma Operação

Em muitos mods de armazenamento, guardar itens é um serviço que está sempre ali: você coloca um disco numa unidade, e pronto, ele entrega o que tiver dentro. Funciona, mas no fim das contas é um baú gigante, em que você põe coisas e tira coisas.

No J's Computers é diferente. Aqui a rede trabalha para você: os computadores dela têm que executar cada pedido, e cada pedido desses é uma Operação.

> [!DEFINE] Operação
> Uma tarefa que a rede executa. Ela entra em uma fila e depois é feita aos poucos, ao longo dos ticks do jogo.

Os nomes delas vêm do SQL (Structured Query Language), a linguagem dos bancos de dados. Por exemplo: quando você tira itens da rede, não é você que vai buscar eles no disco. Você manda um SELECT para a rede, e ela se vira para cumprir.

O pedido entra em uma fila. O Mainframe pega ele de lá, descobre onde estão os itens e leva até você, tão rápido quanto o hardware dele conseguir. É por isso que o hardware do Mainframe importa tanto ([](jsc:mainframes)).

> [!DEFINE] fila
> Uma pista do Mainframe por onde passa uma Operação de cada vez. Com mais filas, mais Operações andam ao mesmo tempo.

Dá para ver uma agora mesmo. Em um computador da sua rede, abra o programa Rede, peça alguns itens e olhe a aba Operations dele: o seu SELECT está lá, primeiro rodando, e logo depois concluído ([](jsc:network_interactor)).

Quase toda Operação segue o mesmo caminho. Ela espera em uma fila, trabalha durante alguns ticks (20 ticks fazem um segundo) e termina em um dos oito estados ([](jsc:operation_states)).

Então ela não fica pronta na hora. Um SELECT, por exemplo, primeiro leva um instante para achar os itens, e só depois vai entregando, tick a tick. Esse instante depende do disco: se ninguém mexeu na configuração, são 10 ticks em um disco rígido, 3 em um SSD e 1 em um NVMe.

> [!DEFINE] índice
> A lista que a rede mantém do que cada servidor guarda. É por ela que a rede sabe onde está cada item.

Algumas terminam na hora mesmo: LOCK, UNLOCK e DROP, e também o ANALYZE e o VACUUM, que cuidam do índice. Já o REINDEX refaz o índice inteiro enquanto a rede continua trabalhando, e só termina quando o novo entra no lugar.

E você não precisa digitar nada disso. O programa Rede manda as Operações quando você clica, os barramentos mandam as deles sozinhos ([](jsc:buses)), e a própria rede começa algumas, como FETCH e STORE, que trazem itens de uma rede federada ou guardam nela o que não coube na sua ([](jsc:wan_gateways)). Quando você quiser dizer exatamente o que deve acontecer, aí sim, digite em IQL ([](jsc:iql)).

Para existir Operação, tem que existir um Mainframe. Todos os computadores da rede se ligam a ele por cabo de dados, e é ele que faz o trabalho andar e guarda a lista do que está acontecendo ([](jsc:what_a_network_is)).

## Se algo der errado

> [!PROBLEM] A resposta diz "a rede não tem um Mainframe em execução".
> O Mainframe está desligado, ou não está nesta rede. Ligue ele, ou conecte ele à rede ([](jsc:first_network)).

> [!PROBLEM] O Mainframe está ligado, e nenhuma Operação começa.
> Ele está sem sistema operacional, e sem um ele recusa todas as Operações. Instale um nele ([](jsc:installing)).

> [!PROBLEM] Uma Operação fez menos do que você pediu, ou não fez nada.
> Veja o estado e o motivo dela no log ([](jsc:operation_states)).

> [!SEE] jsc:operations_catalogue, jsc:iql
