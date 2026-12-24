---
section: cluster_tools
order: 156
icon: jsc:cluster_management_computer
---
# O comando cluster

O comando cluster comanda os seus supercomputadores e datacenters direto do prompt: lista eles, liga e desliga os nós, e instala em todos. É o mesmo trabalho do Gerenciador de Cluster, para quem prefere digitar ou para um sistema sem área de trabalho. Digite cluster e uma das palavras abaixo no prompt de um Computador de Gerenciamento de Cluster ([](jsc:cluster_management_computers)). Não precisa instalar nada.

Por exemplo, para colocar um supercomputador novo para funcionar, digite:

1. cluster list, para ver o nome de cada cluster, como SC-1.
2. cluster power SC-1 on, para ligar todos os nós dele.
3. cluster install SC-1 system, com o disco do sistema em uma unidade ligada ao computador.
4. cluster status, até ele dizer como o trabalho terminou.

> [!DEFINE] R:U
> O endereço de um nó: o número do rack, na ordem do cluster e contando a partir de 1, e a unidade dentro dele, também a partir de 1. R2:U5 é a unidade 5 do segundo rack.

O comando precisa de uma Placa de Interface de Cluster no computador. Sem ela, a resposta é "nenhuma placa de interface de cluster instalada". A linha de uso diz: list | nodes <name> | power <name> [R:U] on|off | install <name> system|program | status | cancel.

A {{table}} explica cada palavra.

Table: Os subcomandos

| Comando | O que faz |
| --- | --- |
| `list` | Lista os supercomputadores e as seções de datacenter que a placa alcança. Digitar ls, ou só cluster, dá no mesmo. |
| `nodes <name>` | Lista os nós de um cluster, com o rack, a unidade, o sistema e a energia de cada um. |
| `power <name> on\|off` | Liga ou desliga todos os nós do cluster, sem instalar nada. |
| `power <name> R:U on\|off` | Liga ou desliga um nó só. |
| `install <name> system\|program` | Começa uma instalação em massa de um sistema ou de um programa no cluster ([](jsc:cluster_installs)). |
| `status` | Mostra a instalação que está rodando, ou a última. |
| `cancel` | Para a instalação depois que os nós que estão sendo gravados terminarem. |

Tanto faz escrever o nome com letra maiúscula ou minúscula. Se ele tiver espaços, coloque entre aspas, como em cluster nodes "Roteador · NORTE". O install responde com o trabalho que começou, quantos nós ele grava ao mesmo tempo, e o lembrete de acompanhar com cluster status. A linha do status diz qual é o trabalho e quantos nós estão concluídos, gravando, na fila e ignorados.

Table: As colunas do list

| Coluna | O que mostra |
| --- | --- |
| `TIPO` | Supercomputador ou datacenter. |
| `NOME` | O nome que o Gerenciador de Cluster mostra para o cluster. |
| `ESTADO` | Online ou offline para um supercomputador, e online ou vazio para uma seção. |
| `CARGA` | Quantos crafts em paralelo o supercomputador está usando, do total dele, ou quantos servidores a seção tem. |

Se a placa não alcança um cluster, a linha dele termina com "(fora do alcance desta placa)".

Table: As colunas do nodes

| Coluna | O que mostra |
| --- | --- |
| `RACK` | O número do rack, na ordem do cluster e a partir de 1. |
| `U` | A unidade dentro do rack, a partir de 1. |
| `NÓ` | O nome do nó. |
| `SISTEMA` | O sistema do nó, ou nenhum. |
| `ENERGIA` | ligado ou desligado. |

## Se algo der errado

> [!PROBLEM] Ele diz "este comando só existe em um Computador de Gerenciamento de Cluster".
> Use o comando em um desses, e não em outro computador.

> [!PROBLEM] Ele diz "nenhuma placa de interface de cluster instalada".
> Coloque uma Placa de Interface de Cluster no computador.

> [!PROBLEM] Ele diz "nenhum cluster chamado" e o nome que você digitou.
> Confira o nome na lista do cluster list.

> [!PROBLEM] Ele diz "nenhum nó em" e um endereço.
> Confira o R:U na lista do cluster nodes.

> [!PROBLEM] Ele só mostra como se usa o power.
> Faltou o R:U, ou o on ou off no fim.

> [!PROBLEM] Ele diz "nenhum cluster alcançado nesta rede".
> O computador não achou supercomputador nem seção de datacenter na rede dele. Confira o cabo de dados, e se os racks estão atrás de um Roteador de Servidores ou na malha de um supercomputador ([](jsc:cluster_management_computers)).

> [!PROBLEM] Ele diz "já ligado" ou "já desligado".
> O nó já está assim, ou a placa não alcança ele.

> [!PROBLEM] Ele diz "nenhum job em execução".
> Comece um com install primeiro.

> [!SEE] jsc:cluster_manager, jsc:cluster_installs
