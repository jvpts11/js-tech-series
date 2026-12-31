---
section: supercomputing
order: 70
icon: jsc:supercomputer_rack
---
# Consultas gigantes no supercomputador

Uma consulta em IQL que passa por um milhão de linhas ou mais já é serviço para um supercomputador. Contam as linhas de todas as tabelas que ela lê, e também as que ela cria ao combinar as tabelas: três tabelas de 100 linhas, combinadas sem nada em comum, já dão um milhão. Se a sua rede tem um, a consulta é dividida entre até 32 nós dele, que trabalham ao mesmo tempo, e a resposta que uma máquina sozinha levaria minutos para dar sai em segundos. O nome disso é plano massivamente paralelo, ou MPP. Você não precisa fazer nada: escreva a consulta como sempre ([](jsc:iql)).

Enquanto ela roda, o prompt espera e conta em qual supercomputador ela está, em quantos nós, qual é o número do trabalho e mais ou menos quanto vai demorar. Ela é um trabalho IQL na fila do Slurry, igual aos outros ([](jsc:slurry)).

Table: O que acontece com uma consulta gigante

| A sua rede | O que acontece |
| --- | --- |
| Tem um supercomputador com algum nó pronto | A consulta roda nos nós dele, e se houver mais de um supercomputador, no que tiver mais nós livres. Ela pode ler até um milhão de linhas de tabelas combinadas. |
| Não tem | A máquina em que ela roda faz tudo sozinha, e demora muito mais. Ela lê no máximo 100.000 linhas de tabelas combinadas. |

Uma consulta menor responde na hora, em qualquer rede.

Quer saber onde uma consulta rodaria? Coloque EXPLAIN na frente, como em `iql EXPLAIN QUERY COUNT(*) FROM shop.sales`. O NextgreIQL e o Prophet Database têm essa palavra, no prompt e nos studios deles. O Midsoft IQL Server e o Prophet YourIQL não têm. O plano diz o supercomputador, os nós, e quanto tempo levaria ali e quanto levaria só no Mainframe.

## Se algo der errado

> [!PROBLEM] A consulta diz que está varrendo as linhas só nesta máquina.
> Nenhum supercomputador da rede tem um nó pronto. Ligue os nós, cada um com um sistema ([](jsc:supercomputers)).

> [!PROBLEM] O prompt demora mais do que disse.
> Outros trabalhos estão com os nós, e a consulta está esperando a vez. Digite squeue para ver quais são, ou cancele algum ([](jsc:slurry)).

> [!SEE] jsc:slurry
