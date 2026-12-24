---
section: sigma_reference_library
order: 185
---
# System.IO

É pelo System.IO que o seu programa escreve na tela, lê o que você digita e mexe com arquivos: Console, File, Path e Directory, o FILE de um arquivo que você abriu, e o FileEvent de uma pasta que você está vigiando. O Livro do Sigma ensina a usar ([](jsc:sigma_console), [](jsc:files_and_file_handles), [](jsc:folders_library)).

Um arquivo de Sigma# que usa ele começa com `using System.IO.*;`. O Sigma alcança só uma parte da biblioteca, com `use standard;` ([](jsc:library_overview)).

Na tabela, Devolve é o que a chamada entrega para você. Custa é quanto ela pesa, em créditos, além da instrução que faz a chamada ([](jsc:call_costs)). E Desde é a versão da linguagem em que ela apareceu.

```table
source: jsc:sigma_library_system_io
caption: As chamadas de System.IO
heads: Chamada | Devolve | Custa | Desde
```
