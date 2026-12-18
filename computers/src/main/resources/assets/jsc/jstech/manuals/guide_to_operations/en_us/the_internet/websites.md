---
section: the_internet
order: 154
icon: jsc:cd_rom
---
# Ready-made websites

A ready-made website comes on install media, as a program does. You find its disc or stick in abandoned buildings of its era; no recipe makes it. Its tooltip reads Website, and says to run Setup on a server. Each is a Blazar site ([](jsc:blazar_sites)) whose pages you can change afterwards.

Table: The ready-made websites

| Site | What it is |
| --- | --- |
| Mining Log | A blog: posts, comments and archives. |
| Miners Board | A forum: forums, threads and members. |
| Steve's Home Page | A personal page of the 1990s: animated pictures, a hit counter, a guestbook. |
| Mirror Front Page | What the network's Mirror Servers serve and how full they are, read live. |
| Ores Portal | A portal: news, weather, links and a search box. |
| Factory Status | A dashboard of the network's machines and Operations, read live. |
| Ores Supply | A shop on the network's stock, read live. |
| OresWiki | A wiki: pages, their history and a talk page. |

> [!DEFINE] Mining Log
> The ready-made blog, with posts, comments and archives.

> [!DEFINE] Miners Board
> The ready-made forum, with forums, threads and members.

> [!DEFINE] Steve's Home Page
> The ready-made personal page, with its animated pictures, hit counter and guestbook.

> [!DEFINE] Mirror Front Page
> The ready-made page that shows the network's Mirror Servers, their repositories and how full each is.

> [!DEFINE] Ores Portal
> The ready-made portal, with news, weather, links and a search box.

> [!DEFINE] Factory Status
> The ready-made dashboard of the network's machines and Operations.

> [!DEFINE] Ores Supply
> The ready-made shop, which lists the network's stock.

> [!DEFINE] OresWiki
> The ready-made wiki, with pages, history and a talk page.

## Setting a site up

Setup puts a site on a Linux or a Frames server, which keep services. Install the site's program from its media on the server, as any program ([](jsc:programs)), and open it there:

1. Check the address. It is the server's name on the network, unless the network's DNS gives the site a name of its own (Network Manager, Addressing, DNS).
2. Set the port: 80 for http.
3. Choose the folder its files go in.
4. Leave Run it as a service ticked to have the site start with the server and come back if it falls. Untick it, and it runs until the server stops.
5. Tick Put in the sample content to start with the sample pages, or untick it to start with empty pages to fill. The shop and the dashboard read the network, so they have no sample.
6. Press Install. Setup writes the site's files, builds them and starts the site at once.

The last page says where the site answers and opens it in the server's browser. To change the site, edit its files in a text editor, or open its folder as a Blazar project in Virtual Studio.

## If something goes wrong

> [!PROBLEM] Setup says it puts a site on a Linux or a Frames server.
> This computer runs neither. Install the site on a server with Linux or Frames.

> [!PROBLEM] Setup stopped.
> Its last page lists what it did and what failed: a folder that will not do, a disk with no room, or a site that did not build.

> [!PROBLEM] The site stops when the server restarts.
> It was set up without Run it as a service. Start it again from the server's services, or set it up again with the box ticked.

> [!SEE] jsc:browsers, jsc:blazar_sites, jsc:services
