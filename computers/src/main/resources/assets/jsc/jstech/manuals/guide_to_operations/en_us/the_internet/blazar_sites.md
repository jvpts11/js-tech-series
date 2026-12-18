---
section: the_internet
order: 156
icon: jsc:mainframe
---
# Writing a site with Blazar

Midsoft Blazar writes a website as components: files ending in .blz that mix the page's HTML with Sigma#. A server runs the built site as a service, and every browser of the network, and of the federated ones, can open it ([](jsc:browsers)).

> [!DEFINE] Midsoft Blazar
> The way of writing a website in Sigma# components, .blz files that a server runs as a service.

## A new site

In Virtual Studio, File, New Project offers two Blazar templates under Sigma#: Blazar Web App, a site with its Pages/Index.blz and the Site.sgs that starts it, and Blazar Component Library, components other sites share. Build builds the site into one file, and its output says how many components it read and how much of the server's memory a session of it takes.

## The parts of a component

Table: What a .blz component says

| Line | What it does |
| --- | --- |
| `@page "/items"` | The address the component answers at. Every site needs at least one. |
| `@inject Network` | Lets the page read the network: its stock, its machines, its Operations. |
| `@foreach (StockInfo row in Network.Stock()) { ... }` | Repeats the HTML inside for each row. Name the row's type when a click inside needs its row. |
| `@if (count > 0) { ... }` | Shows the HTML inside only when the condition holds. |
| `<button @onclick="Add">` | A button that runs a method of the component when pressed. |
| `<input @bind="name">` | A field whose text goes into a field of the component. |
| `@code { ... }` | The component's fields and methods, in Sigma#. |
| `<Counter Start="5" />` | Puts another component in, with its public fields as parameters. |

A page works with no script in the browser: a button or a field sends the page back to the server, which runs the method and sends the new page. Each browser that opens the site keeps a session on the server, with its own fields, while it stays; the session is let go a minute after the browser leaves.

## Putting it on a server

Project, Install as Service... puts the built site on a Linux or a Frames server of the network:

1. Pick the server, and type the service's name and the name it is shown as.
2. Choose where it listens: port 80 with http, port 443 with https and the network's certificate, or port 8080.
3. Set its memory limit. The dialog says how many sessions it holds.
4. Tick Start with the server and Restart it when it falls, as you want.
5. Press Install. The output says where the site answers.

## How much a site weighs

A site takes the server's memory for its program, for its cached pages and for each session. When its sessions reach the memory limit, the next browser gets 503 Service Unavailable until a session is let go: raise the limit in the service's settings, or give the site a bigger server. The Task Manager lists the site as (Blazar site), with its sessions, and picking it shows its memory part by part; `systemctl status` shows its memory and its limit. Computers of the server's own network can open the site's status page at `/_blazar`: its sessions, its cached pages, its requests a second and its 503s today.

## Trying a server's routes with Postie

Postie sends one request by hand and shows the answer, to try a site's or a Sigma# server's routes. Choose the method, type the address and press Send. Params reads the query of the address, Headers sets the request's headers, Body its body and Auth a bearer token. The answer shows its status, how long it took, its size and whether it came over HTTPS, with its body, its headers and its cookies. Each request you sent stays in Collections, and a click sends it again. Postie installs from the Standard era on.

> [!DEFINE] Postie
> The program that sends a request to a server by hand and shows its answer.

## If something goes wrong

> [!PROBLEM] The build says the site has no page.
> Give a component an `@page` line.

> [!PROBLEM] The build says a block is never closed.
> An `@if` or an `@foreach` lacks its closing brace.

> [!PROBLEM] The build says a click inside an @foreach cannot keep its row.
> The loop uses var. Name the row's type, as in `@foreach (StockInfo row in Network.Stock())`.

> [!PROBLEM] Browsers get 503 Service Unavailable.
> Every session the site's memory holds is taken. Raise the memory limit, or wait a minute for sessions to be let go.

> [!SEE] jsc:browsers, jsc:websites, jsc:web_and_certificates, jsc:services
