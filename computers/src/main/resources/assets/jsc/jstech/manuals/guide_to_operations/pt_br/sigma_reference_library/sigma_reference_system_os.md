---
section: sigma_reference_library
order: 196
---
# System.OS

É com o System.OS que você escreve um sistema operacional ou uma área de trabalho seus: Kernel, Memory, Disk, Drivers, Services e Processes cuidam da máquina, Boot, Panic, Screen e Input falam com o jogador, Desktop cuida das janelas, e Era e Isa dizem em quais máquinas ele roda. O Livro do Sigma ensina a usar ([](jsc:system_os_library), [](jsc:system_processes_library), [](jsc:system_screen_library), [](jsc:system_desktop_library)).

Um arquivo de Sigma# que usa ele começa com `using System.OS.*;`. O Sigma alcança só uma parte da biblioteca, com `use standard;` ([](jsc:library_overview)).

Na tabela, Devolve é o que a chamada entrega para você. Custa é quanto ela pesa, em créditos, além da instrução que faz a chamada ([](jsc:call_costs)). E Desde é a versão da linguagem em que ela apareceu.

```table
source: jsc:sigma_library_system_os
caption: As chamadas de System.OS
heads: Chamada | Devolve | Custa | Desde
```
