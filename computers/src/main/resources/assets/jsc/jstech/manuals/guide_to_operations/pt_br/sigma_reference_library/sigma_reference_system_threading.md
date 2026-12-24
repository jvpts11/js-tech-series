---
section: sigma_reference_library
order: 187
---
# System.Threading

Com o System.Threading, o seu programa faz duas coisas ao mesmo tempo: o único tipo dele, Thread, inicia uma thread, espera por ela e coloca ela para dormir. O Livro do Sigma ensina a usar, junto com o lock, que impede duas threads de se atropelarem ([](jsc:threads_and_locks)).

Um arquivo de Sigma# que usa ele começa com `using System.Threading.*;`. O Sigma alcança só uma parte da biblioteca, com `use standard;` ([](jsc:library_overview)).

Na tabela, Devolve é o que a chamada entrega para você. Custa é quanto ela pesa, em créditos, além da instrução que faz a chamada ([](jsc:call_costs)). E Desde é a versão da linguagem em que ela apareceu.

```table
source: jsc:sigma_library_system_threading
caption: As chamadas de System.Threading
heads: Chamada | Devolve | Custa | Desde
```
