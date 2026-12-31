---
section: the_internet
order: 155
icon: jsc:mainframe
---
# Your first site with Blazar

This page goes from an empty project to a site that every browser of your network can open. It takes about ten minutes. You type everything yourself, and you need to know nothing about programming to begin. If you only want a forum or a shop up and running, a ready-made site is quicker ([](jsc:websites)).

## What a site is

A site is a program that waits on a computer. Somebody types its address in a browser ([](jsc:browsers)), the browser asks that computer for a page, and the program answers with one. With Blazar you write the pages, and Blazar writes the rest of the program.

> [!DEFINE] Midsoft Blazar
> The way of writing a site in pages of HTML with Sigma# among them, which a server runs as a service.

> [!DEFINE] HTML
> The language of web pages: words between marks that say what each is, such as `<h1>` for a title and `<p>` for a paragraph.

## What you need

- A computer with Frames XP or newer and Virtual Studio, with Blazar sites ticked in its Installer ([](jsc:virtual_studio)). You write the site on it.
- A computer or a server on the same network, with Linux or Frames, that stays switched on. The site will live there. While you learn, it can be the same computer.

## 1. Make the project

In Virtual Studio, open File, New Project. Under Sigma#, choose Blazar Web App, call it `OurStock` and create it. The Solution Explorer now shows three files:

Table: What a new site has in it

| File | What it is |
| --- | --- |
| `Pages/Index.blz` | The first page. All your pages are files like this one. |
| `Site.css` | The colours and the sizes. |
| `Site.sgs` | What starts the site. You can leave it alone. |

## 2. Write the page

Open `Pages/Index.blz`, delete what is in it and type this:

```listing
@page "/"
<title>Our stock</title>
<link rel="stylesheet"
  href="/Site.css">
<div class="bar">
  Our stock
</div>
<div class="card">
<h1>Hello!</h1>
<p>We keep
@Network.Stock().Count
kinds of item.</p>
</div>
```

Now read it from the top:

Table: What each line says

| Line | What it does |
| --- | --- |
| `@page "/"` | The address of the page. `/` is the one a browser opens first. |
| `<title>` | The name on the browser's tab. |
| `<link ...>` | Dresses the page with Site.css. |
| `<div class="bar">` | A box. Site.css says how a `bar` and a `card` look. |
| `<h1>`, `<p>` | A title and a paragraph. |
| `@Network.Stock().Count` | How many kinds of item your network holds. |

The last one is the whole idea of Blazar. An `@` in the page means: work out what comes next, and write the answer here. It is worked out again for every visitor, so the number is always today's.

## 3. See it

1. Press [[Ctrl]]+[[Shift]]+[[B]] to build. The Output pane says how many components it read, or which line has a mistake.
2. Press [[Ctrl]]+[[F5]] to start it. The site runs on this computer for now.
3. Open a browser on this computer and type `localhost`, which means this very computer. There is your page.

To change something, stop the site, change it, build it and start it again. Then reload the page.

## 4. Show every item

A number is a start. Put this in place of the `<p>`, inside the card:

```listing
<ul>
@foreach (StockInfo row
  in Network.Stock()) {
<li>
<img src="item:@row.Id"
  alt="*">
@row.Item: @row.Amount
</li>
}
</ul>
```

`@foreach` goes through the stock one item at a time, calls each one `row`, and writes what is between its braces for every one of them. `row.Item` is the item's name, `row.Amount` how many there are, and `item:` followed by `row.Id` draws its picture. Build it, start it and reload: your storage is on a web page.

## 5. Put it on a server

So far the site lives only while Virtual Studio runs it. As a service on a server it stays up day and night ([](jsc:services)):

1. Build the site.
2. Open Project, Install as Service...
3. Choose the server, and name the service `ourstock`.
4. Leave it on port 80 with http, the port browsers use when nobody names another.
5. Tick Start with the server and Restart it when it falls.
6. Press Install. The Output pane ends with the address of the site.

Go to another computer, open its browser and type that address. For a new version, build and install again under the same service name.

> [!TIP] An address such as `rack-07` is hard to remember. The network's DNS can give the site a name of its own ([](jsc:names_and_domains)).

## Where to go from here

Table: What to read next

| To... | Read |
| --- | --- |
| Add buttons, fields, more pages | [](jsc:blazar_pages) |
| Copy a shop, a search or a guestbook | [](jsc:blazar_examples) |
| Change the colours and the layout | [](jsc:styling_a_site) |
| Know how many visitors it takes | [](jsc:blazar_server) |

## If something goes wrong

> [!PROBLEM] The build says the site has no page.
> No file begins with `@page` and an address in quotes that starts with `/`.

> [!PROBLEM] The build says a block is never closed.
> An `@foreach` or an `@if` lacks its closing brace. Count them: each `{` has its `}`.

> [!PROBLEM] New Project offers no Blazar Web App.
> Virtual Studio was installed without it. Open its Installer, tick Blazar sites and press Modify.

> [!PROBLEM] The browser finds nothing at localhost.
> The site is not running, or the browser is on another computer. Start it again, and look at the Output pane.

> [!PROBLEM] The page says 0 kinds of item.
> The computer the site runs on is on no network, or its network is empty.

> [!PROBLEM] Install as Service lists no server.
> It lists the computers of this network that run Linux or Frames and are on.

> [!SEE] jsc:blazar_pages, jsc:blazar_examples, jsc:blazar_server, jsc:styling_a_site, jsc:virtual_studio
