---
section: iql_verbs
order: 371
---
# LOCK e UNLOCK

O LOCK coloca uma trava nos itens, sem tirar eles do lugar. Se outra Operação pedir os mesmos itens, ela espera, em vez de levar. O UNLOCK tira a trava. Isso serve para guardar um estoque até a hora de usar, como o ferro de uma máquina que você vai montar daqui a pouco.

```iql hold.iql
LOCK 64 iron_ingot
UNLOCK iron_ingot
```

Sem quantidade, ou com ALL, o LOCK segura tudo o que estiver livre daquele item. O UNLOCK com um item tira todas as travas dele. E se a rede tiver menos livre do que você pediu, o LOCK segura o que tem, e a resposta diz quantos foram.

## Uma trava com nome e tempo

> [!DEFINE] trava com nome
> Uma trava que ganhou um nome com AS. Você tira ela pelo nome, e um pedido pode gastar o que ela segura.

O AS dá um nome para a trava, e o FOR, um tempo. Quando o tempo acaba, a trava sai sozinha, e o log de eventos da rede avisa. O UNLOCK com o nome tira só aquela trava.

```iql rails.iql
LOCK 64 iron_ingot AS 'rails' FOR 30m
CRAFT 16 rail USING LOCK 'rails'
UNLOCK 'rails'
```

Com USING LOCK, um pedido pode gastar o que uma trava com nome está segurando, e só quem diz o nome dela pode. O que ele gasta sai da trava, e quando não sobra nada ela deixa de existir. As travas ficam salvas com o mundo, e voltam depois de uma queda de energia com o nome, o dono e o tempo que tinham.

## Uma cópia na memória

> [!DEFINE] cópia quente
> Uma cópia dos itens de uma trava, guardada na memória de uma máquina, para um pedido ler sem esperar pelos discos.

O IN MEMORY guarda uma cópia quente do que a trava segura na memória do Mainframe, ou na da máquina que você disser depois de ON. Os itens continuam nos discos. Cada item gasta 4 MB da memória dessa máquina, e no Gerenciador de Tarefas dela isso aparece como o processo lockcache ([](jsc:system_monitor_and_task_manager)).

```iql export.iql
LOCK 256 iron_ingot IN MEMORY AS 'export'
LOCK 256 iron_ingot IN MEMORY ON 'srv-02' AS 'export2' FOR NETWORK 'Base A'
```

Para aquecer a cópia, a máquina lê os discos na velocidade deles, então este LOCK demora um pouco, com uma SubOperação para cada servidor. O que não couber na memória fica frio, e o LOCK termina parcial. Uma queda de energia esvazia a cópia, e ela aquece de novo depois que a máquina liga. Já o FOR NETWORK deixa a trava separada para uma rede federada, e o RECEIVE dela pega esses itens primeiro ([](jsc:send_receive)).

## O que está travado

QUERY locks mostra todas as travas feitas à mão, uma por linha. As colunas dizem o item e quantos são, o nome da trava, o dono e o tempo que falta. Dizem também quantos estão quentes na memória, e para qual rede ela está separada. WHERE e ORDER BY funcionam como na QUERY items, então QUERY locks WHERE owner = 'Alex' mostra só as travas de um jogador.

No Management Studio, as travas ficam no Pesquisador de Objetos, em Travas, dentro de Gerenciamento ([](jsc:studio_explorer)). E quando nenhum motor está rodando, o IQL é recusado, mas o interac lock, o interac unlock e o interac locks continuam funcionando no prompt.

Table: As respostas do LOCK e do UNLOCK

| Resposta | O que significa |
| --- | --- |
| `LOCK mantido <quantidade> <item> (operações simultâneas vão esperar)` | Os itens estão travados, e as outras Operações esperam por eles. |
| `retendo <quantidade> de <item>, aquecendo uma cópia na memória de <máquina>` | Os itens estão travados, e a cópia está aquecendo. |
| `<nome> já está travado` | Já existe uma trava com esse nome, ou uma sem nome nesse item. |
| `nada para travar: a rede não tem <item> livre` | Está tudo em uso, ou não tem nenhum na rede. |
| `UNLOCK liberou <quantidade> <item>` | A trava saiu. |
| `<item> não está travado` | Não tinha trava nenhuma para tirar. |

## Se algo der errado

> [!PROBLEM] <nome> já está travado
> Dê outro nome para a trava nova, ou tire a antiga primeiro com UNLOCK.

> [!PROBLEM] nada para travar: a rede não tem <item> livre
> Espere a rede ter algum livre, e trave de novo.

> [!PROBLEM] nenhuma trava chamada <nome> retém algo nesta rede
> A trava que você disse depois de USING LOCK não existe mais: foi gasta, tirada, ou o tempo dela acabou. QUERY locks mostra as que existem.

> [!PROBLEM] esta rede não tem máquina chamada <nome> para guardar a cópia na memória
> Confira o nome da máquina no Gerenciador de Rede, ou tire o ON para usar a memória do Mainframe.

> [!PROBLEM] a memória de <máquina> encheu
> O resto é lido dos discos. Libere memória nessa máquina, ou guarde a cópia em outra.

> [!SEE] jsc:held_items, jsc:operation_states, jsc:states_and_queues
