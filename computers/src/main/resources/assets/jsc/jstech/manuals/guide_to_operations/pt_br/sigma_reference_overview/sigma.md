---
section: sigma_reference_overview
order: 183
---
# Sigma e Sigma#

Sigma e Sigma# são as linguagens em que os programas dos seus computadores são escritos, por você ou por outros jogadores. Este capítulo é a referência delas: cada página depois desta é um namespace da biblioteca, com todos os tipos e todas as chamadas dele, o que cada chamada devolve, quanto ela custa em créditos além da própria instrução, e em que versão da linguagem ela apareceu.

Aqui é lugar de consultar, e não de aprender. Quem ensina as linguagens é O Livro do Sigma, e é por ele que você deve começar se nunca escreveu um programa ([](jsc:sigma_two_languages)). Ele mostra como instalar os compiladores ([](jsc:sigma_installing)), de que arquivos um programa é feito e que formas ele pode ter ([](jsc:sigma_first_program), [](jsc:sigma_entry_points)), todos os erros que o compilador dá ([](jsc:sigma_reading_an_error)), quanto custa rodar um programa ([](jsc:call_costs)), o depurador ([](jsc:sigma_debugging)) e o que cada versão trouxe ([](jsc:sigma_version_three)).

Você pode ler este capítulo no fichário ou em qualquer computador seu, pela ajuda do sistema: info sigma num Linux, a Ajuda de uma área de trabalho, ou os manuais do terminal ([](jsc:help_on_a_computer)). As páginas saem da própria biblioteca, então elas dizem exatamente o que as suas máquinas rodam.

## Como ler uma página

Cada página tem uma tabela com uma linha para cada chamada, escrita do jeito que você digita: `Console.PrintLine(string)` recebe um texto, `Time.Tick` não tem parênteses porque é um valor que você só lê, e `new Label(string)` cria um objeto novo. Para usar um namespace no Sigma#, comece o seu arquivo com a linha using dele, que está em cada página.

> [!DEFINE] Namespace
> Uma parte da biblioteca, com nome próprio. Uma linha using no começo de um arquivo de Sigma# traz tudo o que tem nela.

Já as listas, os mapas e as outras coleções de System.Collections têm as páginas delas no Livro do Sigma ([](jsc:sigma_list_map), [](jsc:more_collections_library)).

## Se algo der errado

> [!PROBLEM] O compilador diz que um nome está num namespace, e pede uma linha using.
> Copie a linha que ele mostra para o começo do seu arquivo. É a mesma linha using da página em que esse tipo está.

> [!PROBLEM] O compilador recusa uma chamada que está na tabela.
> Olhe a coluna Desde: o seu compilador pode ser de uma versão mais antiga. Atualize ele, ou passe sem essa chamada.

> [!SEE] jsc:sigma_first_program, jsc:call_costs, jsc:sigma_debugging
