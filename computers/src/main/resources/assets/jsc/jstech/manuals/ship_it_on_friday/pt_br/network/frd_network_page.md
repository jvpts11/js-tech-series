---
section: frd_network_parts
order: 777
---
# O seu estoque, em uma página

Isto nenhum site pronto faz por você, e é por causa disto que as pessoas aguentam as chaves:

```listing
@page "/stock"
<h1>In stock</h1>
<ul>@foreach (StockInfo row in Network.Stock()) {
<li><img src="item:@row.Item" alt="@row.Item"> @row.Item, @row.Amount
<button @onclick="() => Take(row.Item)">
    Take 16</button></li>
}</ul>
<p>@said</p>
@code {
    string said = "";
    void Take(string item) {
        AskResult asked = Operations.Pull(item, 16);
        said = asked.Message;
        if (asked.Ok) {
            said = "On its way: 16 of " + item + ".";
        }
    }
}
```

`Network.Stock()` dá uma linha para cada tipo de item, com a quantidade. O `item:` em uma imagem desenha o item. E o laço diz `StockInfo row`, e não `var row`, porque o botão lá dentro precisa lembrar em que linha está, e só dá para lembrar de uma linha que tem tipo.

O `Operations.Pull` pede 16 do item para a rede, como você faria no prompt. Eles vão para o armazenamento do computador em que o site está rodando ([](jsc:operations_library)).

> [!WARNING] O botão faz o que a sua rede deixa o servidor fazer, não importa quem aperte. Uma página com esse botão, aberta para outra rede, é uma página que dá as suas coisas de presente. Deixe essa só em casa.

## Máquinas e trabalho

E esta é a página para deixar aberta na tela grande, para as visitas acharem que tem alguém no comando:

```listing
@page "/machines"
<h1>Machines</h1>
<table><tr><th>Name</th><th>System</th><th>On</th></tr>
@foreach (RemoteComputer pc in Network.Computers()) {
<tr><td>@pc.Name</td><td>@pc.Os</td><td>@pc.Online</td></tr>
}
</table>
<h2>Operations</h2>
<ul>@foreach (OperationInfo op in Operations.List()) {
<li>@op.Type @op.Item: @op.Moved of @op.Requested, @op.Status</li>
}</ul>
```

Ela mostra como tudo estava na hora em que a página foi pedida. Para ver de novo, recarregue.

> [!PROBLEM] A compilação diz que um clique dentro de um @foreach não consegue guardar a linha.
> O laço diz var. Escreva o tipo, como no exemplo.

> [!PROBLEM] A lista está vazia.
> O servidor não está em nenhuma rede, ou a rede dele não tem nada guardado. O site está ótimo. Quem está sem estoque é a loja.

> [!SEE] jsc:operations_library, jsc:blazar_sites, jsc:operations
