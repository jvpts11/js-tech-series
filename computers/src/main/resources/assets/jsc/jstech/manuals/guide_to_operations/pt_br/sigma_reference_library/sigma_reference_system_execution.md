---
section: sigma_reference_library
order: 186
---
# System.Execution

O System.Execution trata dos próprios programas: Program é o que você está escrevendo, e também inicia outros, Process é um que está rodando, e ProcessMessage é uma linha que um programa mandou para outro. O Livro do Sigma ensina a usar ([](jsc:programs_and_processes)).

Um arquivo de Sigma# que usa ele começa com `using System.Execution.*;`. O Sigma alcança só uma parte da biblioteca, com `use standard;` ([](jsc:library_overview)).

Na tabela, Devolve é o que a chamada entrega para você. Custa é quanto ela pesa, em créditos, além da instrução que faz a chamada ([](jsc:call_costs)). E Desde é a versão da linguagem em que ela apareceu.

```table
source: jsc:sigma_library_system_execution
caption: As chamadas de System.Execution
heads: Chamada | Devolve | Custa | Desde
```
