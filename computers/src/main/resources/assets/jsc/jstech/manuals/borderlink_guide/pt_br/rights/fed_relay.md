---
section: fed_rights_parts
order: 606
---
# Retransmissão

Uma rede pode alcançar outra que está atrás da vizinha, desde que a porta da vizinha retransmita. Marque Retransmitir para outras redes numa porta, e as redes que estão atrás da outra ponta passam por dentro da sua, até três linhas de distância, sempre pelo caminho mais curto. Assim você junta lugares que nenhuma linha sozinha juntaria.

> [!DEFINE] Retransmissão
> Quando uma porta deixa o que vem de uma rede passar, por dentro desta, para uma terceira.

Imagine que a sua rede fica no meio, com uma linha para o leste e outra para o oeste. Marque a opção nas duas portas, e as redes do leste e do oeste trabalham juntas através da sua, mesmo sem cabo nenhum entre elas.

O que passa por uma retransmissão anda na velocidade da linha mais lenta do caminho, e cada rede no trajeto continua decidindo, pelas próprias portas, o que a primeira pode fazer lá. Uma Operation que passa por uma retransmissão avisa nos detalhes, com a rede por onde passou e quantas linhas o caminho tem.

> [!SEE] jsc:fed_rights_table, jsc:fed_wan_lines
