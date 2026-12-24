---
section: sigma_data
order: 424
---
# Listas e mapas

Muitas vezes o programa precisa guardar vários valores do mesmo tipo: todos os itens da rede, os nomes de dez barramentos. Para isso existem três formas: o array, a List e o Map.

## Arrays

Um array guarda uma quantidade fixa de valores do mesmo tipo, numerados a partir de 0. Você cria um com new e o tamanho: new int[4] faz um array de quatro ints, com os índices de 0 a 3, todos começando em 0. Para ler ou escrever em uma posição, coloque o índice entre colchetes, como em marks[2] = 7;. O Length diz quantas posições ele tem. Um índice fora do array para o programa com uma mensagem, como explica a [página das paradas durante a execução](jsc:sigma_runtime_stops).

O Sigma também tem arrays, só que lá o tamanho vai depois do nome, como em int marks[4]; ([](jsc:sigma_c_programs)). Eles não têm Length, então quem guarda a contagem é você.

## Listas

Uma List é uma fila de valores do mesmo tipo que cresce conforme você precisa. Uma lista de ints se escreve List<int>. Você cria ela com new List<int>(), e cada Add coloca mais um item no fim. Para ler ou trocar um item, use o índice entre colchetes, como em um array. Só existe no Sigma#.

A {{table}} mostra os membros de List.

Table: Os membros de List

| Membro | Devolve | O que faz |
| --- | --- | --- |
| `Count` | Um int | Diz quantos itens a lista tem. |
| `Add(item)` | Nada | Coloca o item no fim. |
| `Insert(index, item)` | Nada | Coloca o item na posição index e empurra os seguintes. |
| `RemoveAt(index)` | Nada | Tira o item da posição index. |
| `Remove(item)` | Um bool | Tira o primeiro item igual, e diz se achou algum. |
| `Clear()` | Nada | Tira todos os itens. |
| `Contains(item)` | Um bool | Diz se o item está na lista. |
| `IndexOf(item)` | Um int | A posição do item, ou -1 se ele não estiver lá. |
| `Get(index), Set(index, item)` | Um item, ou nada | Lê ou troca o item da posição index. |
| `Sort()` | Nada | Coloca os itens em ordem: números do menor para o maior, textos pelas letras. |

Da versão 3 em diante, uma lista também procura um item e se ordena com uma função sua. E existem mais três coleções: Queue, Stack e Set ([](jsc:more_collections_library)).

## Mapas

Um Map guarda pares: uma chave e o valor dela. Map<string, int> faz um mapa em que a chave é um texto e o valor é um int. O Put coloca um par, e depois você acha o valor de novo pela chave. Um mapa não tem Clear. Só existe no Sigma#.

> [!DEFINE] Chave
> A parte de um par que serve para achar o valor em um mapa, como o nome de uma fruta.

> [!DEFINE] Mapa
> Uma coleção de pares, em que cada chave leva a um valor. No Sigma# se escreve Map<K, V>.

A {{table}} mostra os membros de Map.

Table: Os membros de Map

| Membro | Devolve | O que faz |
| --- | --- | --- |
| `Count` | Um int | Diz quantos pares o mapa tem. |
| `Put(key, value)` | Nada | Coloca o par, ou troca o valor, se a chave já estiver lá. |
| `Get(key)` | O valor | O valor da chave. Se ela não existir, devolve null, sem parar o programa. |
| `ContainsKey(key)` | Um bool | Diz se a chave está no mapa. |
| `TryGet(key, out value)` | Um bool | Diz se a chave está lá, e entrega o valor pelo out. |
| `Remove(key)` | Um bool | Tira o par, e diz se a chave estava lá. |
| `Keys(), Values()` | Uma List | Todas as chaves, ou todos os valores, em uma List, na ordem em que entraram pela primeira vez. |

Para saber se uma chave existe antes de ler, use ContainsKey. Ou então TryGet, que já responde e entrega o valor pelo out, tudo em uma chamada só. Um mapa também aceita a chave entre colchetes, como em count["apple"], tanto para ler quanto para colocar um valor.

```sgs Stock.sgs
using System.*;
using System.Collections.*;
using System.IO.*;

namespace Inventory;

class Stock
{
    static void Main()
    {
        Map<string, int> count = new Map<string, int>();
        count.Put("apple", 3);
        int got;
        if (count.TryGet("apple", out got))
        {
            Console.PrintLine("" + got);
        }
        List<string> names = count.Keys();
        foreach (string name in names)
        {
            Console.PrintLine(name);
        }
    }
}
```

Este programa escreve 3, e depois apple.

O foreach percorre uma List ou um array, um item de cada vez. Um mapa ele não percorre: use os Keys() ou os Values() dele, que são Lists.

O Sigma não aceita List, Map nem qualquer tipo escrito com < e >. Lá, use um array com uma contagem sua do lado. Para guardar pares, faça um array de uma struct, com um campo para a chave e outro para o valor.

## Se algo der errado

> [!PROBLEM] O programa para e diz "não há posição 3 em uma list de 3".
> O índice vai de 0 até um a menos que o Count. Confira ele antes de ler o item.

> [!PROBLEM] O programa para e diz "não há posição 4 em um array de 4".
> Use os índices de 0 até o tamanho menos um.

> [!PROBLEM] O compilador diz que foreach percorre um array ou uma list, não um Map.
> Percorra os Keys() ou os Values(), como em foreach (string name in count.Keys()).

> [!PROBLEM] O compilador diz que 'List' está em System.Collections.
> Escreva using System.Collections.\*; ou using System.\*; no topo do arquivo.

> [!PROBLEM] O compilador recusa List no Sigma, e manda usar um array e uma contagem própria ao lado dele.
> É isso mesmo: use um array, e guarde você a quantidade de itens em uma variável.

> [!SEE] jsc:sigma_control_flow, jsc:sigma_no_exceptions
