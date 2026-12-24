---
section: sigma_reference_library
order: 198
---
# External.ComputerCraft

O External.ComputerCraft são os computadores do ComputerCraft dentro do seu programa: por um Gateway ([](jsc:network_gateway)), ele lista esses computadores e os periféricos deles, chama os métodos, liga e desliga as máquinas e manda mensagens para elas. O Livro do Sigma ensina a usar ([](jsc:gateway_library)).

Um arquivo de Sigma# que usa ele começa com `using External.ComputerCraft.*;`, e um de Sigma, com `use cc;`. `ComputerCraft.Present` diz se o ComputerCraft está instalado neste mundo. Pergunte isso antes de tudo, porque chamar um mod que não está lá interrompe o programa. Os tipos dele, o Gateway e os registros do Gateway, ficavam em System e se mudaram para cá, então coloque a linha `using` num programa escrito antes disso.

Na tabela, Devolve é o que a chamada entrega para você. Custa é quanto ela pesa, em créditos, além da instrução que faz a chamada ([](jsc:call_costs)). E Desde é a versão da linguagem em que ela apareceu.

```table
source: jsc:sigma_library_external_computercraft
caption: As chamadas de External.ComputerCraft
heads: Chamada | Devolve | Custa | Desde
```
