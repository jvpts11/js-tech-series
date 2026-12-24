---
section: frd_network_parts
order: 777
---
# Your stock, on a page

This is what no ready-made site can do for you, and the reason people put up with braces:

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

`Network.Stock()` is a row for each kind of item, with how many. `item:` in a picture draws the item. The loop says `StockInfo row` and not `var row`, because a button inside it has to remember which row it was on, and only a row with a type can be remembered.

`Operations.Pull` asks your network for 16 of the item, as you would at a prompt. They go to the storage of the computer the site runs on ([](jsc:operations_library)).

> [!WARNING] The button does what your network lets the server do, whoever presses it. A page with a Take button that another network can open is a page that gives things away. Keep that one at home.

## Machines and work

And this is the page to leave open on the big screen, so that visitors think somebody is in charge:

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

It says how things stood when the page was asked for. Reload it to ask again.

> [!PROBLEM] The build says a click inside an @foreach cannot keep its row.
> The loop says var. Name the type, as the listing does.

> [!PROBLEM] The list is empty.
> The server is on no network, or its network holds nothing. The site is fine. It is the shop that has no stock.

> [!SEE] jsc:operations_library, jsc:blazar_sites, jsc:operations
