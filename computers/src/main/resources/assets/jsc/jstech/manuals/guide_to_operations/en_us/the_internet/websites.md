---
section: the_internet
order: 154
icon: jsc:cd_rom
---
# Ready-made websites

A ready-made website is a whole site on a disc: you run its Setup on a server, and a minute later the browsers of your network open it. It is the quickest way to have something to browse ([](jsc:browsers)). Each is a Blazar site whose pages you can change afterwards ([](jsc:blazar_sites)).

You find the discs and sticks in abandoned buildings of their era: software houses, startups, game studios, libraries and hacker's dens ([](jsc:abandoned_buildings)). A Programmer may sell one too ([](jsc:computer_villagers)); no recipe makes them. The tooltip reads Website, and says to run Setup on a server.

Table: The ready-made websites

| Site | Era | What it is |
| --- | --- | --- |
| Steve's Home Page | Vintage | A personal page of the 1990s: a night of stars behind it, a hit counter, a guestbook. |
| Overworld Portal | Legacy | A portal: news, the weather, the network's stock, a poll and a search box. |
| Miners Board | Legacy | A forum: forums, threads and members. |
| Mining Log | Transition | A blog: posts, comments and archives. |
| BlockWiki | Transition | A wiki: pages, their history and a talk page. |
| Overworld Supply | Standard | A shop on the network's stock, read live. Each order is an Operation that brings the items to the site's own computer. |
| Factory Status | Standard | A dashboard of the network's machines and Operations, read live. |
| Mirror Front Page | Standard | What the Mirror Server on the same computer serves, read live ([](jsc:mirror_servers)). |
| TOP500 | Standard | The supercomputers of the Minecraft server, ranked by LINPACK, read live ([](jsc:top500)). |

Each looks as sites did in its day, and shows best in the browsers of its day or newer. The first three need no style, so Netscope and Internet Expedition show them in full. The others look their best from Fireferret on, and an older browser shows their words, pictures and links ([](jsc:styling_a_site)).

> [!DEFINE] Mining Log
> The ready-made blog, with posts, comments and archives.

> [!DEFINE] Miners Board
> The ready-made forum, with forums, threads and members.

> [!DEFINE] Steve's Home Page
> The ready-made personal page, with its ground of stars, hit counter and guestbook.

> [!DEFINE] Mirror Front Page
> The ready-made page that shows what the Mirror Server beside it holds.

> [!DEFINE] Overworld Portal
> The ready-made portal, with news, weather, links and a search box.

> [!DEFINE] Factory Status
> The ready-made dashboard of the network's machines and Operations.

> [!DEFINE] Overworld Supply
> The ready-made shop, which lists the network's stock.

> [!DEFINE] BlockWiki
> The ready-made wiki, with pages, history and a talk page.

## Setting a site up

Setup puts a site on a computer that runs Linux or Frames, which keep services: a server in a rack is best, since it stays on, but any will do. It need not be of the era of the site. Install the site's program from its media on the server, as any program ([](jsc:programs)), and open it there:

1. Check the address. It is the server's name on the network, unless the network's DNS gives the site a name of its own ([](jsc:names_and_domains)).
2. Set the port: 80 for http.
3. Choose the folder its files go in.
4. Leave Run it as a service ticked to have the site start with the server and come back if it falls. Untick it, and it runs until the server stops.
5. Tick Put in the sample content to start with the sample pages, or untick it to start with empty pages to fill. The four sites that read their pages live have no sample.
6. Press Install. Setup writes the site's files, builds them and starts the site at once.

The last page says where the site answers and opens it in the server's browser. Any other computer of the network opens it at the same address. To change the site, edit its files in a text editor, or open its folder as a Blazar project in Virtual Studio.

What visitors write in Steve's Home Page, the Miners Board, the Mining Log and BlockWiki, and their votes in the Overworld Portal's poll, are kept in the kept folder, beside the site's files. They are still there after the site or the server restarts, and after you run Setup again. A site set up before its look was made gets it that way: run its Setup again on the same folder. Pages you changed yourself are written anew, so copy them first. To start over with the sample content, stop the site and delete that folder.

For players of another network to see it, their network must be federated with yours, and your gateway must forward the port to the server ([](jsc:ports_and_forwarding)).

## If something goes wrong

> [!PROBLEM] Setup says it puts a site on a Linux or a Frames server.
> This computer runs neither. Install the site on a server with Linux or Frames.

> [!PROBLEM] Setup stopped.
> Its last page lists what it did and what failed: a folder that will not do, a disk with no room, or a site that did not build.

> [!PROBLEM] The site stops when the server restarts.
> It was set up without Run it as a service. Start it again from the server's services, or set it up again with the box ticked.

> [!PROBLEM] The Mirror Front Page says this mirror holds nothing yet.
> It reads the Mirror Server of its own computer. Set the page up on the computer that runs your Mirror Server.

> [!SEE] jsc:browsers, jsc:blazar_sites, jsc:styling_a_site, jsc:services
