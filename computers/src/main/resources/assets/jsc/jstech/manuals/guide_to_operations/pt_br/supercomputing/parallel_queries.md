---
section: supercomputing
order: 70
icon: jsc:supercomputer_rack
---
# Consultas grandes no supercomputador

Uma consulta IQL que varre um milhão de linhas ou mais corre como um trabalho no supercomputador da rede, repartida por até 32 nós: um plano massivamente paralelo, MPP. O seu prompt espera por ela e diz quanto tempo leva; numa rede sem supercomputador a máquina calcula-a sozinha, o que leva muito mais.

O EXPLAIN mostra o plano: em que máquina, por quantos nós, e quanto tempo aqui contra o Mainframe sozinho.

> [!SEE] jsc:slurry
