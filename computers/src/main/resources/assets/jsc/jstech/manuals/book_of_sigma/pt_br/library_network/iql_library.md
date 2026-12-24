---
section: library_network
order: 446
---
# Iql: a linguagem da rede dentro de um programa

O IQL é a linguagem da própria rede. Uma instrução de IQL pede alguma coisa, ou muda o que a rede tem e faz. A linguagem está explicada em [](jsc:iql), e o livro Aprendendo IQL ensina tudo do zero, a partir de [](jsc:what_iql_is).

Com o Iql, quem manda as instruções é o seu programa, em vez de você digitar cada uma em um prompt. Então ele consegue fazer tudo que a rede faz, até o que não tem chamada própria no resto desta biblioteca. Ele fica em System.Network, só existe no Sigma#, e toda chamada precisa de uma rede com um Mainframe.

```sgs Big.sgs
using System.*;
using System.IO.*;
using System.Collections.*;
using System.Network.*;

namespace Garage;

class Big
{
    static void Main()
    {
        foreach (Map<string, object> row in Iql.Query("QUERY items WHERE qty > 1000"))
        {
            Console.PrintLine(row.Get("name") + ": " + row.Get("quantity"));
        }
        IqlResult asked = Iql.Run("SELECT 64 iron_ingot");
        Console.PrintLine(asked.Message);
    }
}
```

Este programa mostra todo item de que a rede tem mais de 1.000, e depois pede 64 barras de ferro e mostra a resposta da rede.

A {{table}} mostra os membros do Iql.

Table: Os membros do Iql

| Membro | O que faz |
| --- | --- |
| `Iql.Run(statement)` | Roda uma instrução e devolve um IqlResult. Se ela for recusada, o programa continua. |
| `Iql.Query(statement)` | Roda uma instrução e devolve as linhas dela, em uma lista de mapas. Se ela for recusada, o programa para. |
| `Iql.Exec(procedure)` | Roda o procedimento com esse nome e devolve um IqlResult. |
| `Iql.Exec(procedure, values)` | O mesmo, com uma lista de textos que traz o valor do parâmetro dele. |
| `Iql.RunFile(path)` | Roda cada instrução do arquivo e devolve um IqlResult. |
| `Iql.Connect(text)` | Abre uma conexão com um dos bancos de dados da rede ([](jsc:sigma_iql_connect)). Chegou na versão 3. |

O Exec coloca a palavra EXEC na frente do que você passar, então dá para escrever os valores ali mesmo, como em um prompt: Iql.Exec("restock 64, 'diamond'"). Faça assim quando o procedimento recebe mais de um. O que é um procedimento, e como salvar um, está em [](jsc:iql_procedures).

O RunFile lê um arquivo do jeito que o estúdio salva: o ponto e vírgula termina uma instrução, e se o arquivo não tiver nenhum, cada linha é uma. Ele confere o arquivo inteiro antes de rodar, e para na primeira instrução recusada. O que ele devolve é a resposta da última que rodou. Se não der para ler o arquivo, o programa para com a mensagem dele.

Cada instrução custa 100, e mais uma por linha que ela trouxer. Uma leitura traz no máximo 4.096 linhas.

Uma instrução comum só precisa do Mainframe. Já as views e os procedimentos quem guarda é um motor, então eles precisam de um instalado nele ([](jsc:iql_engines_overview)), e os jobs precisam do Motor de Automação lá ([](jsc:iql_jobs)).

## O que há em cada resposta

Table: Os records do Iql

| Record | Campos | O que há em cada campo |
| --- | --- | --- |
| `IqlResult` | `IqlResult.Ok, IqlResult.Message, IqlResult.Rows` | Ok: verdadeiro se a rede aceitou a instrução. Message: a resposta da rede, em inglês. Rows: as linhas do resultado. |

Cada linha é um mapa, e você lê cada valor dela com o Get e a chave. A forma curta, QUERY items, ou qualquer outra tabela escrita sozinha, devolve linhas com três chaves: name, quantity e detail. O name é o item ou a coisa de que a linha fala, o quantity é quantos são, e o detail conta mais alguma coisa sobre ele.

Uma consulta escrita por inteiro, como QUERY item, qty FROM items, devolve linhas em que as chaves são as colunas que ela pediu, e cada valor é um texto. Para transformar um em número, use o Convert, como em Convert.ToLong("" + row.Get("qty")).

> [!DEFINE] Linha
> Uma linha de um resultado, em um mapa: um valor para cada chave dela.

## Se algo der errado

> [!PROBLEM] O programa para e diz que este computador não está em uma rede com um Mainframe.
> Monte uma rede com um Mainframe, e confira o Mainframe.Online antes de usar o Iql.

> [!PROBLEM] O Query para o programa com uma mensagem da própria rede.
> A instrução foi recusada, e a mensagem diz por quê. Se você prefere que o programa continue, use o Run: ele devolve o Ok falso e a mensagem.

> [!PROBLEM] O Ok vem falso, e a mensagem diz que a instrução foi recusada.
> Leia a mensagem, que é a resposta da rede. Os verbos estão explicados em [](jsc:iql). Para conferir, digite a mesma instrução em um prompt de IQL.

> [!PROBLEM] A mensagem diz que o motor da rede não guarda views nem procedimentos.
> O motor do Mainframe é um que não guarda, ou não há nenhum rodando. Instale um que guarde ([](jsc:iql_engines_overview)).

> [!PROBLEM] O RunFile para o programa com a mensagem do arquivo.
> Confira o caminho com o File.Exists antes de chamar o RunFile.

> [!SEE] jsc:iql, jsc:what_iql_is, jsc:sigma_iql_connect
