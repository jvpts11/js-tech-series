---
section: frd_answers_parts
order: 775
---
# Buttons and fields

A page that only talks is a poster. This one listens:

```listing
@page "/"
@using Ores
<h1>Ores and More</h1>
<p>Your name: <input @bind="name"></p>
<p>Bags of coal: <input @bind="bags"></p>
<button @onclick="Order">
    Order</button>
<p>@said</p>
@code {
    string name = "";
    int bags = 1;
    string said = "";
    void Order() {
        if (name == "" || bags < 1) {
            said = "A name and a number, please.";
            return;
        }
        Orders.Keep(name + ": " + bags);
        said = "Thank you, " + name + ".";
    }
}
```

`@code` is where the page keeps its own things, in Sigma#. `@bind` ties a field to one of them, so what the visitor types is in `name` by the time `Order` runs. `@onclick` names what a button does. The page then writes itself again, with whatever changed.

None of that happens in the browser. A click sends the page back to the server, the server runs your method, and a new page comes back. It has worked that way since before there was anything else, and it works in browsers old enough to vote.

> [!DEFINE] Session
> What the server remembers of one browser: your page's fields, filled in for that visitor. It is let go a minute after they leave.

So `name` is this visitor's name, and the next visitor has a field of their own. That is what you want for a form, and not at all what you want for the list of orders.

> [!PROBLEM] A number the visitor typed arrives as 0.
> They typed a word. Check it before you believe it, as the listing does.

> [!PROBLEM] What a visitor typed is gone.
> They were away for more than a minute, and the server let them go. It was nothing personal.

> [!SEE] jsc:blazar_sites, jsc:sigma_first_program
