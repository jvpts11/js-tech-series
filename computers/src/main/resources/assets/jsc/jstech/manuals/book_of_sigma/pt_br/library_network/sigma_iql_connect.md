---
section: library_network
order: 446
---
# Iql.Connect: um banco de dados a partir de um programa

Iql.Connect abre uma conexão a um banco de dados do motor da rede, como um programa se conecta a um servidor de banco de dados com uma string de conexão. Toda instrução que você roda nela roda nesse banco de dados, e você dá a uma instrução os seus valores separados das suas palavras.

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

1. Chame Iql.Connect com uma string de conexão: chaves e valores separados por ponto e vírgula.
2. Rode instruções na conexão com Run, Query e Exec, como faz com Iql.
3. Dê valores num mapa, cada chave o nome de um parâmetro com a sua arroba; a instrução nomeia o parâmetro onde vai o valor.

A {{table}} mostra as chaves que uma string de conexão aceita.

Table: Chaves de uma string de conexão

| Chave | Também escrita | O que diz |
| --- | --- | --- |
| `Server` | `Data Source`, `Host` | O Mainframe da rede, pelo seu nome ou pelo seu endereço, com :porta ou ,porta depois. |
| `Port` | | A porta, um número de 1 a 65535. |
| `Database` | `Initial Catalog` | O banco de dados em que as instruções rodam; o master quando fica de fora. |
| `User` | `User Id`, `UID` | Para quem a conexão roda, como o registro do motor o nomeia. |

Uma conexão alcança o motor da rede em que o seu computador está: um Server que nomeia o Mainframe de outra rede é recusado, e um Database que não existe também.

A {{table}} mostra os membros de uma conexão.

Table: Membros de IqlConnection

| Membro | O que faz |
| --- | --- |
| `IqlConnection.Server`, `IqlConnection.Database`, `IqlConnection.User` | O que a string de conexão nomeou. |
| `IqlConnection.Run(statement)`, `IqlConnection.Run(statement, values)` | Roda uma instrução no banco de dados e dá um IqlResult. |
| `IqlConnection.Query(statement)`, `IqlConnection.Query(statement, values)` | Roda uma QUERY e dá as suas linhas, um mapa para cada, pelas próprias colunas da tabela. |
| `IqlConnection.Exec(name)`, `IqlConnection.Exec(name, values)` | Roda o procedimento desse nome, cada valor dado pelo nome do seu parâmetro. |

Um valor entra como valor, nunca como palavras da instrução: um texto com aspas continua um texto só, então nenhum valor pode mudar o que uma instrução faz.

> [!PROBLEM] Iql.Connect para o programa, dizendo que o servidor não é o Mainframe desta rede.
> Escreva o nome ou o endereço do Mainframe da rede em que o seu computador está.

> [!PROBLEM] Iql.Connect para o programa, dizendo que não consegue ler um pedaço da string.
> Escreva cada pedaço como Chave=valor, separados por ponto e vírgula.

> [!SEE] jsc:iql_library, jsc:databases_procedures
