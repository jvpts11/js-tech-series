---
section: sigma_reference_library
order: 201
---
# Kernel

O Kernel é o hardware puro da máquina, para as partes de um sistema que você mesmo escreve: o único tipo dele, Hardware, alcança as portas, o que a máquina tem de memória, disco e rede, os programas que ela roda, e as chamadas para o kernel dela. Um programa comum não precisa dele. O Livro do Sigma ensina a usar ([](jsc:player_os_parts)).

Um arquivo de Sigma# que usa ele começa com `using Kernel.*;`, e um de Sigma, com `use kernel;`.

Na tabela, Devolve é o que a chamada entrega para você. Custa é quanto ela pesa, em créditos, além da instrução que faz a chamada ([](jsc:call_costs)). E Desde é a versão da linguagem em que ela apareceu.

```table
source: jsc:sigma_library_kernel
caption: As chamadas de Kernel
heads: Chamada | Devolve | Custa | Desde
```
