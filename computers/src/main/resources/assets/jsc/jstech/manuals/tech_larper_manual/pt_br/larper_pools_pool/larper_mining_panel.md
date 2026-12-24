---
section: larper_pools_pool
order: 2
icon: jsc:monitor
---
# Lendo o Painel de Mineração

O Painel de Mineração é um programa de desktop, da era Transition em diante, que mostra os pools da sua rede: quanto eles fazem de hash, quem minera para eles e os blocos que já acharam. Instale em qualquer computador da rede, como qualquer outro programa ([](jsc:programs)). No próprio servidor do pool, ele ganha uma aba a mais, que é onde você manda no pool.

Se a rede tiver mais de um pool, escolha na lista do topo qual deles você quer ver. A {{table}} mostra o que tem em cada aba.

Table: As abas do Painel de Mineração

| Aba | O que ela mostra |
| --- | --- |
| Pool | O hashrate do pool, quanto ele rende por hora, por dia e por semana, os blocos que já achou e a dificuldade. |
| Mineradores | Cada minerador: o tipo, o endereço que ele paga, o hashrate e a parte dele. |
| Blocos | Os blocos que o pool achou, e quem achou cada um. |
| Configurações | Só no servidor do pool: o nome, a taxa, o endereço do dono, quem pode entrar e os mineradores esperando na porta. |

## Quem pode entrar

Na aba Configurações, a opção Quem pode entrar tem duas escolhas: "Qualquer minerador da rede", que é como um pool novo começa, e "Mineradores que eu aceito". Com a segunda, cada minerador que quiser entrar fica esperando na lista "Pedindo para entrar" e avisa que está aguardando. Aí você faz o papel de segurança de balada: escolhe um deles e aperta Aceitar ou Recusar.

> [!PROBLEM] A aba Configurações não aparece.
> Você abriu o painel em outro computador. Abra no servidor que roda o pool, pelo monitor do próprio rack ([](jsc:kvm_switch)).

> [!SEE] jsc:larper_mining_pool, jsc:larper_when_it_fails
