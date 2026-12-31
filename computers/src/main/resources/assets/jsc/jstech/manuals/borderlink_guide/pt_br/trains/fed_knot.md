---
section: fed_train_parts
order: 612
---
# O Knot numa federação

Um KnotHub só pode atender a federação inteira. Deixe ele na rede que tem os servidores para isso, e os jogadores de todas as outras abrem o site e dão push nele como se fosse deles.

Eles chegam lá pelo nome completo: o do servidor, um ponto e o da rede em que ele está, como `http://srv-1.old-iron.com`. É assim também que começa o endereço de um repositório quando você o dá ao Knot como remoto ([](jsc:knothub_service)).

Quem decide o que cada vizinha pode fazer lá é a porta da rede do KnotHub, do mesmo jeito que decide para os itens ({{table}}).

Table: O que uma vizinha pode fazer num KnotHub

| A porta deixa ela | Ela pode |
| --- | --- |
| ver | Abrir o site, clonar e dar pull. |
| ver e enviar | Também dar push, nos repositórios em que o dono deixa aquele jogador escrever. |
| nenhum dos dois | Nada: o site não responde. |

O nome de um jogador é o mesmo em todas as redes, então ninguém precisa de uma segunda conta.

> [!PROBLEM] O site abre, mas o push é recusado.
> A porta deixa a sua rede ver, mas não enviar. Peça ao dono daquela rede para ligar o envio no BorderLink dele. Se já estiver ligado, peça ao dono do repositório para adicionar você.

> [!SEE] jsc:knot_and_knothub, jsc:fed_rights_table
