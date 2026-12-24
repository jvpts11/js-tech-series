---
section: frd_answers_parts
order: 776
---
# O que é de todo mundo

Os pedidos são da loja, e não de quem está olhando. Para isso, coloque no projeto um arquivo sem página nenhuma dentro, o `Orders.sgs`:

```sgs
using System.*;
using System.Collections.*;

namespace Ores;

class Orders {
    static List<string> all = new List<string>();
    public static void Keep(string line) {
        all.Add(line);
        if (all.Count > 100) {
            all.RemoveAt(0);
        }
    }
    public static List<string> All() { return all; }
}
```

O `namespace` é o nome do projeto, e o `@using Ores` no começo de uma página traz para ela o que está lá dentro. A página anterior já tinha pedido isso, na esperança.

O que é `static` ali existe uma vez só, para todas as visitas. Ele guarda os últimos 100 pedidos, porque uma lista que só cresce é uma conta que ainda não chegou.

Agora dê uma página para ele, `Pages/Orders.blz`:

```listing
@page "/orders"
@using Ores
<title>Orders</title>
<h1>Orders</h1>
<ul>@foreach (string line in Orders.All()) {<li>@line</li>}</ul>
@if (Orders.All().Count == 0) {<p>Nobody yet.</p>}
<p><a href="/">Back to the shop</a></p>
```

São duas páginas e dois endereços, e o link entre eles é um link comum.

> [!WARNING] A lista mora na memória do servidor. Quando o site reinicia, ela começa vazia. O que precisa sobreviver vai para um arquivo, com o `File` ([](jsc:sigma_reference_system_io)), ou para um banco de dados ([](jsc:sigma_iql_connect)).

> [!WARNING] Qualquer visita pode abrir `/orders`. Em um site não existe endereço secreto. Existe endereço que ninguém tentou ainda.

> [!PROBLEM] A compilação não conhece o nome Orders.
> O arquivo não está no projeto. Coloque ele lá: um arquivo na pasta é só um arquivo na pasta.

> [!SEE] jsc:sigma_iql_connect, jsc:blazar_sites
