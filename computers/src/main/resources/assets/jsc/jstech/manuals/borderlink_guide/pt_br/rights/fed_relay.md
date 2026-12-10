---
section: fed_rights_parts
order: 606
---
# O relay

Uma rede pode alcançar outra atrás da sua vizinha quando a porta da vizinha faz relay. Marque Relay for other networks numa porta, e as redes atrás do outro lado alcançam através desta, até três linhas de distância, pelo caminho mais curto: assim você junta lugares que nenhuma linha sozinha junta.

O que atravessa um caminho com relay vai na velocidade da linha mais lenta dele, e cada rede no caminho ainda decide pelas suas próprias portas o que a do começo pode fazer lá. Uma Operation que atravessa um relay diz isso nos seus detalhes, com a rede por onde passou e quantas linhas o caminho tem.

> [!SEE] jsc:fed_rights_table, jsc:fed_wan_lines
