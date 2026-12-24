---
section: sigma_version_three_section
order: 428
---
# O que a versão 3 traz

O Sigma e o Sigma# crescem em versões, e a 3 é a mais nova. Você tem ela quando o compilador instalado no seu computador é o 3.0, e só não é se você instalou ele faz muito tempo: a primeira linha que ele mostra diz qual é ([](jsc:sigma_compile)). Um projeto também pode ficar preso a uma versão mais antiga, que você escolhe nas configurações dele ([](jsc:sigma_projects)).

A versão 3 traz as palavras e as formas da tabela. Uma compilação presa à versão 2 recusa cada uma no lugar em que está escrita, com o código S3057 ou S2014.

A {{table}} mostra o que a versão 3 traz.

Table: O que a versão 3 traz

| O quê | Sigma | Sigma# |
| --- | --- | --- |
| const, rótulos e goto | Sim | Sim |
| comefrom, abstainfrom, reinstate, ignore e remember | Sim | Sim |
| \#if e as outras diretivas | Sim | Sim |
| Ponteiros, sizeof e as chamadas de memória crua | Sim | Sim, em código unsafe |
| Arrays próprios, e texto em arrays de caracteres | Sim | Não precisa: ele sempre teve arrays e string |
| unsafe e stackalloc | Não | Sim |
| try, catch, finally e throw | Não | Sim |
| sealed, classes estáticas, params, funções locais e nameof | Não | Sim |
| Tuplas | Não | Sim |
| Métodos de extensão, operadores e indexadores | Não | Sim |
| Partes novas da biblioteca, como Regex, Json, Queue, Calendar e Power | Não | Sim |

As páginas desta seção explicam um por um.

Um programa escrito para a versão 2 continua compilando na 3, e dá exatamente a mesma listagem. As palavras novas só são especiais onde a linguagem espera por elas, então um programa que tem uma variável chamada unsafe ou um método chamado sizeof continua funcionando. Já try, catch, finally, throw, goto, const, comefrom, abstainfrom e reinstate estavam reservadas desde as versões anteriores, então nenhum programa podia usar essas como nome.

Uma listagem que usa uma instrução da versão 3, como throw ou uma leitura por um ponteiro, é escrita na versão 4 do formato das listagens, que um runtime mais antigo recusa. Um programa que não usa nenhuma delas é escrito no formato de sempre.

> [!DEFINE] Palavra contextual
> Uma palavra que só é especial onde a linguagem espera por ela. No resto do programa, é um nome como outro qualquer.

## Se algo der errado

> [!PROBLEM] O compilador diz que uma palavra precisa da versão 3 da linguagem.
> Coloque o projeto na versão 3 nas configurações dele, ou escreva o programa sem essa palavra.

> [!PROBLEM] O compilador diz que conhece a versão 2 no máximo.
> O pacote do compilador é antigo. Atualize ele com o gerenciador de pacotes do sistema, ou instale de novo por um disco mais novo.

> [!SEE] jsc:sigma_constants_goto, jsc:sigma_exceptions, jsc:sigma_pointers
