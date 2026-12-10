---
section: fed_rights_parts
order: 605
---
# O que uma porta deixa passar

Cada porta decide o que a rede da sua outra ponta pode fazer aqui. Você define os direitos neste gateway, para a porta por onde a rede do outro lado entra: assim é sempre a rede dona dos itens que decide. Uma porta nova deixa o outro lado ver, e nada mais.

A {{table}} mostra os direitos de uma porta.

Table: Os direitos de uma porta

| Na janela | No prompt | O que a rede do outro lado pode fazer aqui |
| --- | --- | --- |
| See our items | `see` | Ler o que esta rede guarda, sem mover nada. |
| Take items | `take` | Tirar itens do armazenamento desta rede. |
| Send items | `send` | Mandar itens para o armazenamento desta rede. |
| Craft here | `craft` | Mandar fabricar itens aqui, que então ficam aqui. |
| Fill its orders | `fill` | Encher os seus pedidos com o estoque desta rede, no que falta a eles. |
| Craft for its orders | `craftfor` | Mandar fabricar aqui para os seus pedidos, o que nenhuma rede guarda. |
| Store its overflow | `store` | Guardar aqui o seu excedente, o que não cabe nela. |

Port on liga a porta inteira: uma porta desligada não leva nada.

> [!SEE] jsc:fed_relay, jsc:fed_orders_across
