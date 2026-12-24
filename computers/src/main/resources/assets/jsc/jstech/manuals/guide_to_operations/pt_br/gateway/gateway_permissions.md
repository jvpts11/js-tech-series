---
section: gateway
order: 166
---
# O que o ComputerCraft pode fazer

Um programa do ComputerCraft pode pedir duas coisas ao Gateway: ver o que a rede guarda, e começar operações que movem ou craftam itens. Quem decide o que ele pode é você, com quatro ajustes no host. Eles ficam na aba Permissões do Gerenciador de Gateway ([](jsc:gateway_manager)), e o comando gateway também muda todos eles ([](jsc:gateway_command)).

Um Gateway novo libera as duas coisas. Ou seja, quem conseguir mexer em um computador do ComputerCraft ligado na frente dele consegue pegar os seus itens. Se você joga em um servidor com outras pessoas, desligue o que não for usar.

A {{table}} mostra os quatro ajustes.

Table: Os quatro ajustes

| Ajuste | O que libera | Padrão |
| --- | --- | --- |
| Ler a rede | As chamadas de leitura: capacity, used, types, total, find, servers, computers, operation, operations e watch. | Ligado |
| Operações | As chamadas pull, push, craft, cancel e run. | Ligado |
| Teto de prioridade | A maior prioridade que um pedido pode ter. Um pedido acima dela é rebaixado. | MÉDIA |
| Chamadas por tick | Quantas chamadas o Gateway atende em um tick do jogo, que é um vigésimo de segundo. | 8 |

As chaves não valem para unwatch, log, send, online, name e host. Mesmo assim, unwatch e log contam no limite de chamadas. Já send, online, name e host não contam.

O programa diz a prioridade do pedido com uma palavra: low, medium ou high. Sem palavra nenhuma, ou com uma que o Gateway não conhece, o pedido fica em medium. Se o teto for menor que isso, o pedido desce até ele. A página das [prioridades](jsc:priorities) explica em que ordem a rede atende os pedidos.

Uma quantidade de 0 ou menos quer dizer tudo: um pull de 0 puxa tudo o que a rede tem daquele item, e um push de 0 manda tudo o que o buffer tem dele. O Gerenciador de Gateway mostra isso como pull all. O que um push não conseguir guardar volta para o buffer.

A chamada run abre um programa compilado em outro computador da rede. O programa do ComputerCraft diz o nome do computador, o nome do programa e os argumentos, se tiver, e recebe o número do processo. Ela não tem prioridade.

## Quando o Gateway recusa

Um pedido recusado volta para o programa como um erro, com um texto que é sempre em inglês. O log do Gateway guarda o mesmo motivo na coluna RESULTADO, em vermelho.

Table: As recusas e o que elas significam

| Recusa | O que significa |
| --- | --- |
| `denied: reading the network is off` | A chave de leitura está desligada. |
| `denied: operations are off` | A chave de operações está desligada. |
| `busy: 8 calls a tick` | O programa passou do limite de chamadas naquele tick. O número é o limite. |
| `which item?` | O pedido não disse qual é o item. |
| `unknown item: <name>` | O jogo não conhece nenhum item com esse nome. Para fluidos e químicos, o texto é unknown fluid ou unknown chemical. |
| `the computer is not on a network` | O host não está em uma rede para atender o pedido. |
| `the network has no running Mainframe` | A rede precisa de um Mainframe ligado. |
| `could not start the <type>` | A rede não aceitou começar a operação, como um SELECT ou um INSERT. |
| `the buffer holds no <name>` | O push pediu um item que não está no buffer. |
| `no pattern crafts <name>` | Nenhum padrão faz esse item, então não há craft para começar. |
| `more than one operation starts with <id>; give more of the id` | O id que você deu serve para duas operações. |
| `<name>: no such computer on this network` | O computador que você disse não está nesta rede. |
| `<name> is powered off` | O computador em que o programa ia rodar está desligado. |
| `<name> does not take programs from other computers` | O computador recusa programas vindos de outros. |
| `<name> cannot run programs` | A máquina que você disse não roda programas, como um rack. |
| `<program>: nothing installed runs a program of this kind` | O computador não tem nada instalado que rode esse programa. |
| `<name>: <n> MB will not fit in <m> MB of free memory` | O computador não tem memória livre para o programa. |
| `a computer watches 32 names at most: stop watching one first` | O computador do ComputerCraft já vigia 32 nomes. |
| `the Gateway is not linked to a computer` | O Gateway está sem host. |
| `the Gateway is disabled on its computer` | O host desativou o Gateway ([](jsc:disable_device)). |

## Se algo der errado

> [!PROBLEM] O programa recebe "denied: reading the network is off".
> Ligue a leitura na aba Permissões, ou digite gateway <nome> set read on no prompt.

> [!PROBLEM] O programa recebe "denied: operations are off".
> Ligue as operações na aba Permissões, ou digite gateway <nome> set operations on no prompt.

> [!PROBLEM] O programa recebe "busy: 8 calls a tick".
> Ele fez mais chamadas do que o limite em um tick só. Suba o limite para 16, ou faça o programa ir mais devagar.

> [!PROBLEM] Um programa pede uma prioridade e recebe uma menor.
> O teto está abaixo do que ele pediu. Suba o teto na aba Permissões.

> [!SEE] jsc:gateway_manager, jsc:states_and_queues
