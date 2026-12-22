---
section: iql_verbs
order: 371
---
# LOCK e UNLOCK

LOCK retém os itens onde estão. Outra Operação que peça os mesmos itens então espera, em vez de pegá-los. UNLOCK os libera de novo. Use LOCK para manter o estoque no lugar enquanto você precisa dele.

```iql hold.iql
LOCK 64 iron_ingot
UNLOCK iron_ingot
```

Sem quantidade, ou com ALL, LOCK retém cada item livre daquele tipo. UNLOCK com um item libera todas as travas sobre ele.

## Uma trava com nome e tempo

> [!DEFINE] trava com nome
> Uma trava a que você dá um nome com AS. Você a libera pelo nome, e um pedido pode gastar o que ela retém.

AS dá um nome à trava, e FOR dá um tempo. Quando o tempo acaba, a trava se solta sozinha, e o log de eventos da rede avisa. UNLOCK com o nome libera só aquela trava.

```iql rocket.iql
LOCK 64 iron_ingot AS 'rocket' FOR 30m
CRAFT 1 rocket USING LOCK 'rocket'
UNLOCK 'rocket'
```

USING LOCK deixa um pedido gastar o que uma trava com nome retém, e só um pedido que nomeia a trava pode. O que ele gasta sai da trava, e uma trava gasta até o fim deixa de existir. As travas são salvas com o mundo e voltam depois de uma queda de energia com seus nomes, donos e tempos.

## Uma cópia na memória

> [!DEFINE] cópia quente
> Uma cópia dos itens de uma trava guardada na memória de uma máquina, para que um pedido os leia sem esperar pelos discos.

IN MEMORY guarda uma cópia quente do que a trava retém na memória do Mainframe, ou na memória da máquina nomeada depois de ON. Os itens continuam nos discos. Cada item ocupa 4 MB da memória dessa máquina, e o Gerenciador de Tarefas dela mostra isso como o processo lockcache.

```iql export.iql
LOCK 256 iron_ingot IN MEMORY AS 'export'
LOCK 256 iron_ingot IN MEMORY ON 'srv-02' AS 'export2' FOR NETWORK 'Base A'
```

Aquecer a cópia lê os discos na velocidade deles, então este LOCK leva seu tempo, com uma SubOperação para cada servidor. O que não cabe na memória fica frio, e o LOCK termina parcial. Uma queda de energia esvazia a cópia, que volta a aquecer depois do boot. FOR NETWORK reserva a trava para uma rede federada, cujo RECEIVE a pega primeiro ([](jsc:send_receive)).

## O que está travado

O QUERY locks lista todas as travas feitas à mão, uma linha cada: o item e quantos, o nome, o dono, o tempo que falta, quantos estão quentes na memória e a rede para a qual está reservada. Um WHERE e um ORDER BY funcionam nele como no QUERY items, então QUERY locks WHERE owner = 'Alex' mostra as travas de um jogador.

LOCK e UNLOCK funcionam sem motor. O Gerenciador de Tarefas mostra o que está bloqueado ([](jsc:system_monitor_and_task_manager)).

Table: As respostas de LOCK e UNLOCK

| Resposta | O que significa |
| --- | --- |
| `LOCK held <quantity> <item> (concurrent operations will wait)` | Os itens ficam retidos, e outras Operações esperam por eles. |
| `holding <quantity> of <item>, warming a copy in the memory of <machine>` | Os itens ficam retidos, e a cópia aquece. |
| `<name> is already locked` | Já existe uma trava com esse nome, ou uma trava sem nome sobre esse item. |
| `nothing to lock: the network holds no free <item>` | Todas as cópias estão em uso, ou nenhuma está na rede. |
| `UNLOCK released <quantity> <item>` | A retenção acabou. |
| `<item> is not locked` | Não havia retenção a liberar. |

## Se algo der errado

> [!PROBLEM] <nome> já está bloqueado
> Dê outro nome à nova trava, ou faça UNLOCK da antiga primeiro.

> [!PROBLEM] nada para lock: the network holds no free <item>
> Espere até que a rede tenha estoque livre, e então bloqueie de novo.

> [!PROBLEM] esta rede não tem máquina chamada <nome> para guardar a cópia na memória
> Confira o nome da máquina no Network Manager, ou tire o ON para usar a memória do Mainframe.

> [!PROBLEM] a memória de <máquina> encheu
> O resto é lido dos discos. Libere memória nessa máquina, ou guarde a cópia em outra.

> [!SEE] jsc:held_items, jsc:operation_states, jsc:states_and_queues
