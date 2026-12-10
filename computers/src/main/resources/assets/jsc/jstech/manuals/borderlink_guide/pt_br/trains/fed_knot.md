---
section: fed_train_parts
order: 612
---
# O Knot numa federação

Uma rede que não tem KnotHub próprio usa um numa rede com que está federada. A porta da rede do KnotHub decide, como decide para itens: para ler o repositório, a porta precisa deixar a sua rede ver; para mandar para ele, a porta precisa deixar a sua rede mandar.

Assim você pode manter um só KnotHub para uma federação inteira, na rede que tem os servidores para ele, e deixar cada vizinha ler ou mandar como a sua porta permite ([](jsc:knot_and_knothub)).

> [!SEE] jsc:knot_and_knothub, jsc:fed_rights_table
