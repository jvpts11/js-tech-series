---
section: library_network
order: 446
---
# Iql.Connect: um banco de dados dentro de um programa

Um banco de dados é um conjunto de tabelas suas, que o motor da rede guarda ao lado dos itens: preços, pedidos, os clientes da sua loja ([](jsc:databases_tables)). O Iql.Connect abre uma conexão com um deles, do mesmo jeito que um programa de verdade se conecta a um servidor de banco de dados, com uma string de conexão. Toda instrução que você roda nessa conexão roda naquele banco, e os valores vão separados das palavras dela.

Ele chegou na versão 3, e só existe no Sigma#. Você precisa de uma rede em que o Mainframe rode um motor que guarde bancos de dados, e o banco já tem que existir ([](jsc:databases_master)).

```sgs Shop.sgs
using System.*;
using System.Collections.*;
using System.Network.*;
namespace Corpus;
class Shop {
    static void Main() {
        IqlConnection shop = Iql.Connect("Server=mainframe;Database=shop;User=clerk");
        Map<string, object> values = new Map<string, object>();
        values.Put("@item", "diamond");
        values.Put("@min", 64);
        List<Map<string, object>> rows = shop.Query("QUERY item, price FROM prices WHERE item = @item", values);
        IqlResult done = shop.Exec("restock", values);
        Console.PrintLine("" + rows.Count + done.Ok + shop.Database);
    }
}
```

Este programa abre o banco shop, lê o preço de um diamante na tabela prices dele, e roda o procedimento restock com dois valores.

1. Chame o Iql.Connect com uma string de conexão: chaves e valores, separados por ponto e vírgula.
2. Rode as instruções na conexão com Run, Query e Exec, como você faz com o Iql ([](jsc:iql_library)).
3. Passe os valores em um mapa. Cada chave é o nome de um parâmetro, com ou sem a arroba, e a instrução escreve o parâmetro no lugar em que o valor entra.

A {{table}} mostra as chaves de uma string de conexão.

Table: As chaves de uma string de conexão

| Chave | Também se escreve | O que diz |
| --- | --- | --- |
| `Server` | `Data Source`, `Host` | O Mainframe da rede: a palavra mainframe, o hostname ou o endereço dele, com :porta ou ,porta depois. É a única chave obrigatória. |
| `Port` | | A porta, um número de 1 a 65535. |
| `Database` | `Initial Catalog` | O banco em que as instruções rodam. Sem ela, vale o master. |
| `User` | `User Id`, `UID` | Um nome para quem está conectando, que a conexão guarda. |

`Server=mainframe` é sempre o Mainframe da rede em que o programa está rodando, seja qual for o hostname dele. Assim, o mesmo programa funciona em qualquer rede. Só se algum computador da sua rede tiver mesmo o hostname mainframe é que a palavra passa a ser ele.

As chaves podem vir em qualquer ordem, em maiúsculas ou minúsculas. Como a rede tem um motor só, a porta e o usuário não mudam nada: eles existem para a string de conexão ser igual a uma de verdade.

A conexão chega ao motor da rede em que o seu computador está. Então um Server que indica o Mainframe de outra rede é recusado, e um Database que não existe também.

A {{table}} mostra os membros de uma conexão.

Table: Os membros de um IqlConnection

| Membro | O que faz |
| --- | --- |
| `IqlConnection.Server`, `IqlConnection.Database`, `IqlConnection.User` | O que a string de conexão disse. |
| `IqlConnection.Run(statement)`, `IqlConnection.Run(statement, values)` | Roda uma instrução no banco e devolve um IqlResult. |
| `IqlConnection.Query(statement)`, `IqlConnection.Query(statement, values)` | Roda uma QUERY e devolve as linhas dela, cada uma em um mapa com as colunas da própria tabela. Se ela for recusada, o programa para. |
| `IqlConnection.Exec(name)`, `IqlConnection.Exec(name, values)` | Roda o procedimento com esse nome, com cada valor dado pelo nome do parâmetro. |

Um valor entra sempre como valor, e nunca como parte da instrução: um texto com aspas continua sendo um texto só, então valor nenhum consegue mudar o que a instrução faz. Por isso, nunca monte uma instrução juntando nela algo que um jogador digitou: passe como valor.

Você não precisa fechar uma conexão, porque ela não gasta nada enquanto existe. Abrir uma custa 10 instruções, e cada instrução de IQL custa 100 e mais uma por linha. E ela não muda o banco que um prompt está usando.

## Se algo der errado

> [!PROBLEM] O Iql.Connect para o programa e diz que o servidor não é o Mainframe desta rede.
> Escreva Server=mainframe, ou o hostname que a mensagem mostra, que é o do Mainframe da rede em que o seu computador está. O Network.Computers também lista ele, com o tipo Mainframe ([](jsc:remote_computers)).

> [!PROBLEM] O Iql.Connect para o programa e diz que não é possível ler um pedaço da string.
> Escreva cada pedaço como Chave=valor, separados por ponto e vírgula.

> [!PROBLEM] O Iql.Connect para o programa e diz que o banco de dados não existe.
> Confira o nome, ou crie o banco antes, em um prompt de IQL ([](jsc:databases_master)).

> [!PROBLEM] Uma instrução é recusada porque um parâmetro está sem valor.
> Coloque no mapa todos os parâmetros que a instrução usa, cada chave com o nome igual ao do parâmetro.

> [!SEE] jsc:iql_library, jsc:databases_procedures, jsc:databases_tables
