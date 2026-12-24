---
section: frd_answers_parts
order: 776
---
# Things everybody shares

The orders belong to the shop, not to whoever is looking. For that, add a file to the project, `Orders.sgs`, that has no page in it at all:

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

`namespace` is the project's name, and `@using Ores` at the top of a page brings what is in it to that page. The page before this one already asked for it, in hope.

Anything `static` there is there once, for every visitor. It keeps the last 100 orders, because a list that only grows is a bill that has not come yet.

Now give it a page, `Pages/Orders.blz`:

```listing
@page "/orders"
@using Ores
<title>Orders</title>
<h1>Orders</h1>
<ul>@foreach (string line in Orders.All()) {<li>@line</li>}</ul>
@if (Orders.All().Count == 0) {<p>Nobody yet.</p>}
<p><a href="/">Back to the shop</a></p>
```

Two pages, two addresses, and the link between them is the ordinary kind.

> [!WARNING] The list lives in the server's memory. When the site starts again, it starts with an empty one. What must outlast a restart goes in a file, with `File` ([](jsc:sigma_reference_system_io)), or in a database ([](jsc:sigma_iql_connect)).

> [!WARNING] Every visitor can open `/orders`. There is no secret address on a site, there are only addresses nobody has tried yet.

> [!PROBLEM] The build does not know the name Orders.
> The file is not in the project. Add it there: a file in the folder is only a file in the folder.

> [!SEE] jsc:sigma_iql_connect, jsc:blazar_sites
