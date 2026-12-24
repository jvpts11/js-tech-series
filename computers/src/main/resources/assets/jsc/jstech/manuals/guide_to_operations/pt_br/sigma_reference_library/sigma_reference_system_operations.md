---
section: sigma_reference_library
order: 193
---
# System.Operations

É pelo System.Operations que o seu programa dá trabalho para a rede: Operations move itens, crafta e cancela, OperationInfo diz como uma Operação está indo, e AskResult é a resposta da rede ao que você pediu. O Livro do Sigma ensina a usar ([](jsc:operations_library)).

Um arquivo de Sigma# que usa ele começa com `using System.Operations.*;`. O Sigma alcança só uma parte da biblioteca, com `use standard;` ([](jsc:library_overview)).

Na tabela, Devolve é o que a chamada entrega para você. Custa é quanto ela pesa, em créditos, além da instrução que faz a chamada ([](jsc:call_costs)). E Desde é a versão da linguagem em que ela apareceu.

```table
source: jsc:sigma_library_system_operations
caption: As chamadas de System.Operations
heads: Chamada | Devolve | Custa | Desde
```
