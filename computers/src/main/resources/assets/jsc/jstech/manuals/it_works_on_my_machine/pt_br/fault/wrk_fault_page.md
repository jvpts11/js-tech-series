---
section: wrk_fault_parts
order: 763
---
# Nunca foi a máquina

Você colocou em um convidado, em uma zona, em um contêiner e em três pods, e continua sem funcionar. Parabéns: agora ele falha do mesmo jeito em todo lugar. Isso se chama bug e, ao contrário da máquina, dá para consertar.

Desça esta lista e pare na primeira linha que for verdade.

Table: De quem é a culpa

| O que você vê | De quem é a culpa |
| --- | --- |
| Nada responde, nem ao ssh | O hospedeiro reiniciou, e os convidados ficaram desligados. |
| O código 137 | Do limite. Dê um maior. |
| O último convidado não cabe | Da conta em [O primeiro convidado](jsc:wrk_guest_page). Você esqueceu a parte do hospedeiro. |
| A porta já está atribuída | Do outro contêiner, que diz o mesmo do seu. |
| Funciona pelo endereço, e não pelo nome | Do nome. Procure duas máquinas com o mesmo. |
| Funciona por dentro, e não de outro computador | Do firewall, de um lado ou do outro. |
| Nenhuma dessas | Sua. |

Se for a última linha, leia o log. O `harborer logs` tem o de um contêiner, e o `systemctl status` com o nome tem o de um serviço ([](jsc:services)). A resposta quase sempre está nas últimas dez linhas.

Depois anote o que era. Ano que vem alguém vai dizer que na máquina dele funciona, e você já vai saber em que capítulo abrir.

> [!SEE] jsc:services, jsc:firewalls, jsc:addresses
