---
section: sigma_reference_library
order: 189
---
# System.Machine

O System.Machine é o computador em que o seu programa roda: Computer diz do que ele é feito e o que está rodando nele, e Power, Thermal, Wireless, DiskHealth, Sensors e Signals dão as leituras dele. Settings guarda as configurações do seu programa, e Redstone comanda uma Interface de Redstone. O Livro do Sigma ensina a usar ([](jsc:computer_info), [](jsc:library_readings), [](jsc:redstone_library)).

Um arquivo de Sigma# que usa ele começa com `using System.Machine.*;`. O Sigma alcança só uma parte da biblioteca, com `use standard;` ([](jsc:library_overview)).

Na tabela, Devolve é o que a chamada entrega para você. Custa é quanto ela pesa, em créditos, além da instrução que faz a chamada ([](jsc:call_costs)). E Desde é a versão da linguagem em que ela apareceu.

```table
source: jsc:sigma_library_system_machine
caption: As chamadas de System.Machine
heads: Chamada | Devolve | Custa | Desde
```
