---
section: cryptocurrency
order: 116
icon: jsc:server
---
# Pools de Mineração e o Painel de Mineração

Minerando sozinho, você acha um bloco de vez em quando e, até lá, não ganha nada. Um Pool de Mineração junta todos os mineradores da rede que escolherem ele, minera com a força de todos ao mesmo tempo e, quando acha um bloco, paga a parte de cada um. Assim você ganha um pouco sempre, em vez de muito de vez em quando. Os pools são só do Teracoin: o Ethera é sempre minerado sozinho ([](jsc:ethera)).

> [!DEFINE] Pool de Mineração
> Um serviço num servidor de rack que minera com todos os seus mineradores juntos, e divide a recompensa de cada bloco de acordo com o trabalho de cada um.

> [!DEFINE] Painel de Mineração
> Um programa de área de trabalho que mostra os pools de uma rede: o hashrate, os mineradores e os blocos que eles acharam.

O Pool de Mineração é instalado num servidor, dentro de um rack da rede, da era Transition em diante ([](jsc:network_services)). Quem vai minerar escolhe o pool pelo nome, com miner --pool e o nome dele, ou pelo botão de pool na janela de um ASIC.

Depois de instalado ele já funciona, sem precisar configurar nada: aceita qualquer minerador da rede, e quem não disser o nome de nenhum pool minera para o primeiro da rede. O dono do pool é quem usa o servidor dele: a aba Configurações do Painel de Mineração só aparece lá, então, se quiser mudar alguma coisa, instale o painel nesse servidor também. É nela que você define o nome do pool, a taxa, quem pode entrar, e o endereço do dono, que é para onde vai a taxa. Enquanto esse endereço estiver em branco, o pool não cobra nada.

Quando o pool acha um bloco, ele tira a taxa e divide o resto pelo trabalho que cada minerador fez desde o bloco anterior, ou seja, o hashrate dele vezes o tempo que ele minerou. A taxa vai para o endereço do dono, que escolhe quanto cobrar, de 0 a 100%. Ela começa em 1%. Cada pagamento aparece na aba Transações da sua carteira, como pagamento do pool ([](jsc:teracoin)).

A {{table}} mostra as abas do Painel de Mineração.

Table: As abas do Painel de Mineração

| Aba | O que mostra |
| --- | --- |
| Pool | O hashrate do pool, quanto ele rende por hora, por dia e por semana, os blocos que ele achou e a dificuldade. |
| Mineradores | Cada minerador, o tipo dele, o endereço para onde ele paga, o hashrate e a parte dele. |
| Blocos | Os blocos que o pool achou, e quem achou cada um. |
| Configurações | Só no próprio servidor do pool: o nome, a taxa, o endereço do dono, quem pode entrar, e os mineradores que estão pedindo para entrar. |

O Painel de Mineração é um programa da Blockwright para sistemas com área de trabalho, da era Transition em diante. Você pode instalar ele em qualquer computador da rede, como qualquer outro programa ([](jsc:programs)).

Na aba Configurações, em Quem pode entrar, você escolhe entre "Qualquer minerador da rede" e "Mineradores que eu aceito". Na segunda opção, cada minerador que quiser entrar fica esperando na lista "Pedindo para entrar": escolha ele e aperte Aceitar ou Recusar.

## Se algo der errado

> [!PROBLEM] Um minerador diz que o pool dele não está na rede.
> Veja no Painel de Mineração qual é o nome certo do pool, e passe de novo com miner --pool.

> [!PROBLEM] Um minerador diz que está esperando o dono.
> Esse pool só aceita os mineradores que o dono aprovar. Quem aprova é ele, na aba Configurações, no próprio servidor do pool.

> [!PROBLEM] O Painel de Mineração não tem a aba Configurações.
> Você abriu ele em outro computador. Abra no próprio servidor do pool, pelo monitor do rack ou pelo Controle Remoto ([](jsc:network_services)).

> [!PROBLEM] O Painel de Mineração diz "Nenhum Pool de Mineração nesta rede".
> Nenhum servidor da rede está rodando o pool. Instale o Pool de Mineração num servidor de um dos racks dela.

> [!SEE] jsc:mining, jsc:network_services
