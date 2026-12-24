---
section: library_toolkit
order: 465
---
# Queue, Stack, Set, e Find e Sort com uma função

O Sigma# 3 traz mais três coleções, além de List e Map, para quando o que importa é a ordem ou não repetir nada: uma Queue, que é uma fila, para tarefas feitas na ordem em que chegaram; uma Stack, que é uma pilha, para voltar pelos passos que você deu; e um Set, que é um conjunto, para o que você já viu. Elas ficam em System.Collections: escreva using System.Collections.\*; no topo do arquivo. Além disso, uma lista ganhou duas chamadas que recebem uma função, escrita com => ([](jsc:sigma_version_three)).

Você cria cada uma com new e o tipo do que ela guarda, como new Queue<string>(). A {{table}} mostra o que elas fazem:

Table: As novas coleções

| Membro | O que faz |
| --- | --- |
| `Queue<T>.Enqueue(value), Dequeue(), Peek()` | Uma fila devolve primeiro o que entrou primeiro. O Dequeue tira o valor, já o Peek só olha. |
| `Stack<T>.Push(value), Pop(), Peek()` | Uma pilha devolve primeiro o que entrou por último. O Pop tira o valor, já o Peek só olha. |
| `Set<T>.Add(value), Remove(value), Items()` | Um conjunto guarda cada valor uma vez só. O Add devolve false quando o valor já estava lá, e o Remove quando ele não estava. O Items devolve uma List com todos, na ordem em que entraram. |
| `Count, Contains(value), Clear()` | Nas três, como em uma lista. |

Nenhuma das três aceita foreach. Em uma fila ou pilha, vá tirando enquanto o Count for maior que 0. Em um conjunto, percorra o Items().

As duas chamadas de uma lista que recebem uma função escrita com => são estas:

Table: Uma lista com uma função

| Membro | O que faz |
| --- | --- |
| `List<T>.Find(test)` | O primeiro elemento em que o teste dá true. Se não tiver nenhum, o valor vazio do tipo: 0, false ou null. |
| `List<T>.Sort(compare)` | Ordena a lista comparando dois elementos por vez. A sua função devolve um número menor que 0 quando o primeiro vem antes. Os que ela considera iguais ficam na ordem em que estavam. |

Find e Sort chamam a sua função várias e várias vezes, e cada chamada custa o preço das instruções dela. Uma lista comprida e muito fora de ordem precisa de muitas chamadas.

As primeiras linhas ordenam uma lista do menor número para o maior e acham o primeiro acima de 16. As outras escrevem as tarefas de uma fila na ordem em que chegaram:

```sgs Sorting.sgs
List<int> counts = new List<int>();
counts.Add(64); counts.Add(8); counts.Add(32);
counts.Sort((a, b) => a - b);
int big = counts.Find(n => n > 16);
```

```sgs Jobs.sgs
Queue<string> jobs = new Queue<string>();
jobs.Enqueue("smelt iron");
jobs.Enqueue("craft torches");
while (jobs.Count > 0) {
    Console.PrintLine(jobs.Dequeue());
}
```

> [!DEFINE] Fila
> Uma coleção que devolve primeiro o que entrou primeiro, como uma fila de pessoas. Em Sigma#, é uma Queue.

> [!DEFINE] Pilha
> Uma coleção que devolve primeiro o que entrou por último, como uma pilha de pratos. Em Sigma#, é uma Stack.

## Se algo der errado

> [!PROBLEM] O programa para e diz que a fila está vazia, ou que a pilha está vazia.
> Confira o Count antes de usar Dequeue, Pop ou Peek.

> [!PROBLEM] O compilador diz que o foreach percorre um array ou uma lista, e não um Set.
> Percorra o Items() dele, como em foreach (string name in seen.Items()).

> [!PROBLEM] O Find devolve 0, e não dá para saber se ele achou alguma coisa.
> O 0 também é o valor vazio de um número. Procure com um laço seu, ou guarde objetos na lista, porque o valor vazio deles é null.

> [!SEE] jsc:sigma_list_map
