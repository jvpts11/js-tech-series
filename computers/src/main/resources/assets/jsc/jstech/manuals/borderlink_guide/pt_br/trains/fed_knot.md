---
section: fed_train_parts
order: 612
---
# O Knot numa federação

Uma rede que não tem um KnotHub próprio usa o de uma rede federada com ela. Quem decide é a porta da rede do KnotHub, do mesmo jeito que decide para os itens: para ler o repositório, ela precisa deixar a sua rede ver, e para dar push nele, precisa deixar a sua rede enviar.

Assim dá para manter um KnotHub só para a federação inteira, na rede que tem os servidores para isso, e cada vizinha lê ou dá push conforme a porta dela permitir ([](jsc:knot_and_knothub)).

> [!SEE] jsc:knot_and_knothub, jsc:fed_rights_table
