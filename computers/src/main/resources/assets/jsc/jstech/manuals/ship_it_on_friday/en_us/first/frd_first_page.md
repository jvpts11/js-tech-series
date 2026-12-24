---
section: frd_first_parts
order: 773
---
# A page by lunch

This is all of it:

```listing
@page "/"
<title>Ores and More</title>
<h1>Ores and More</h1>
<p>The network holds @Network.Stock().Count kinds of item.</p>
```

1. In Virtual Studio, open File, New Project, and pick Blazar Web App. Call it Ores.
2. Look at what it made, in {{table}}.
3. Open `Pages/Index.blz`, take out what is there, and type the page above.
4. Press Build. The output says how many components it read, and how much of a server's memory a visitor will take.
5. Open the Project menu, and then Install as Service... Pick a server, name the service ores, listen on port 80, and press Install.
6. Walk to another computer, open its browser, and type the server's name.

Table: What is in the folder

| File | What it is |
| --- | --- |
| `Pages/Index.blz` | The first page. The rest of your pages go beside it. |
| `Site.sgs` | What starts the site and stops it. You will not need to touch it, and will be asked to one day. |

> [!DEFINE] Component
> A file ending in .blz: the words and boxes of a page, in HTML, with Sigma# in among them.

You have just read your network's stock on a page. Look at the listing again: `@page` says the address, and `@` before anything else means work this out and write the answer here. That is most of Blazar. The rest is finding out where you forgot a brace.

If you want a page with an @ on it, as in an address, type it as it is: Blazar knows an address when it sees one. Where it does not, type @@.

> [!PROBLEM] The build says the site has no page.
> No file begins with an `@page` line. Its address goes in quotes and starts with a slash.

> [!PROBLEM] The build says a block is never closed.
> Count your braces. There is one fewer than you think.

> [!PROBLEM] Install as Service lists no server.
> No computer of this network with Linux or Frames is on. Your own counts.

> [!SEE] jsc:blazar_sites, jsc:virtual_studio, jsc:sigma_first_program
