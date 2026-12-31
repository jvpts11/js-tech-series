# The internet of the world

How the computers of a network, and of networks far apart, find each other and talk: every computer gets an address
and a name, programs talk to programs through ports, a program can serve an API over HTTP and another call it from
another computer or another network, and players make sites that browsers of every era open. `Process.Send` and
`Channel` stay as shortcuts on top of the ports.

## Addresses

- **Every computer gets an IPv4 and an IPv6 address**, and so does every network device with a system (a Crypto Shop
  Terminal, a Seismic Survey Station). Inside a network, a private IPv4 range, as the real 10.x.x.x: the **Mainframe is
  the DHCP server**, handing out an address to every computer that joins and keeping its lease, and a static address
  can be set in each computer's network screen. The range's second address belongs to whichever machine runs the
  network, since the network's DNS answers there: a Subframe lending its processors and a Mainframe standing by hold
  leases as any computer does, and one that takes the network over answers at that address for as long as it runs it.
  IPv6 addresses are made by each machine itself (SLAAC).
- **Across networks, as the real internet**: inside, IPv4 sits behind the WAN Gateway's NAT, and a server is reached
  from outside by opening a port on the gateway (port forwarding); IPv6 is global, with no NAT, each computer reached
  directly by its global address, its firewall permitting.
- **A network's own address**: without a domain, a network is known from outside by its WAN Gateway's public IPv4, one
  per network and unique on the server, handed out by the server, as an ISP does, when its WAN Gateway first connects
  (203.0.113.24, say). A second WAN Gateway uses the same public IPv4 and the same IPv6 prefix, as VRRP or CARP share
  one: the address belongs to the network; outgoing traffic is spread over the gateways' links, port forwards go
  through any of them, and when one falls the other keeps the address. Each gateway keeps its own port numbers, and
  each federation link the port it was made on. A network with no WAN Gateway has no outside address, and keeps it
  while it has none (unreachable from outside until one returns); the address goes back to the server when the network
  disappears ([Computers](computers.md)).
- The Network Manager's Addresses page lists every computer's given name, hostname, IPv4 and IPv6 and how it got them,
  under a top line with the network's own: "This network: mesa-works.com · 203.0.113.24 · 2001:db8:68:24::/64 · inside
  10.24.0.0/16".

## Names

- **Every computer has a hostname and a description.** The hostname is the short name the network knows it by
  (letters, digits and hyphens, set in its system's settings; by default automatic, as `pc-3ee932`), registered in the
  network's DNS by itself when it joins, as DHCP with dynamic DNS does. The description is the free name the player
  gives it, on an anvil or in its system (spaces and accents, it may repeat), never an address. In every picker a
  computer shows by its description first, with its hostname and address beside it, smaller, so it is easy to tell.
- **Reached by address or name, as in real life**: the short hostname inside its network, the full name across
  networks (`srv-web.mesa-works.com`), for ssh, network paths, IQL, BorderLink, the Cluster Manager, the sites.
- **Every network gets `<network-name>.com` by itself** (lowercase, spaces as hyphens: Mesa Works is `mesa-works.com`).
  Network names are unique on the server, so the server is that domain's registry: creating or renaming a network with
  a taken name is refused, and renaming a network renames its domain.
- **A network's own domains**: in the Network Manager, Addressing, DNS, Add domain, any name and any ending
  (`mesa.shop`) but the `.com` another network has by its name, with no purchase and no registry; the network's
  DNS on its Mainframe answers for it, seen by the network itself and its federated networks only. Its computers are
  named under it one by one, or all at once with "name every computer under this domain"
  (`mine-computer.mesa-works.com` is then also `mine-computer.mesa.shop`); aliases are CNAMEs. The bare own domain
  answers as the network's `<name>.com` until the owner points it elsewhere. `www` is a site's name, a CNAME to the
  server that hosts it; a server holds several sites by name (virtual hosts), and a name opens in a browser only where a
  web server answers.
- **Conflicts.** Two computers with one hostname on one network is a real conflict, as in DNS: the record flips
  between the two, whatever is sent to the name lands on either, and a copy may land half on each and corrupt; the
  systems say "A duplicate name exists on the network", the Map rings both in red (NAME CONFLICT) and the Cluster
  Manager raises an alert, until one is renamed. The same hostname on different networks is fine, and descriptions
  never conflict. Two networks with the same own domain conflict only when federated: the federation comes up, the
  repeated domain stops resolving between the two networks while each keeps it inside, and both networks' event logs
  and DNS screens say "domain conflict with network X" until one renames; nothing breaks meanwhile. A name resolves in
  every network that reaches its owner (federated or by dial-up); an isolated network sees only its own names.

## Ports

- **One model for programs talking**: a program opens a port, others connect to it by address and port, with
  connections both ways and single messages (as TCP and UDP), the same on one machine, on one network, across networks
  and across dimensions. `Process.Send` and `Channel` stay as shortcuts on top of it. Packets ride the data cables as
  today's channels do, priced as they are, with the speed and latency of the cables and of the long-distance links
  ([Σ and Σ#](sigma.md)).
- **Every system gets its firewall** (the Frames Firewall, nftables on Linux, pf on the BSDs), simple allow and deny by
  port, since IPv6 is global. Inside the network it closes what other computers reach: ssh and Courier's playbooks come
  in on port 22, the folders a Frames computer shares on 445 (SMB), and those of a Linux, a BSD or another UNIX on 2049
  (NFS). With 22 closed at either end ssh times out and Courier calls the computer unreachable; with the port of its
  shares closed, nobody sees or opens its folders. BorderLink gets a new right, **call**, beside see, take, send and
  craft, for a federated network's programs to call this network's servers ([The network](network.md)). Deeper security
  comes later.

## HTTP and the web

- **HTTP in Σ#**: a server program serves with `Http.Serve(port)` and its routes (`server.Get("/items/{id}", ...)`), in
  every method (GET, POST, PUT, PATCH, DELETE, HEAD, OPTIONS), each request with its headers and body and each response
  with its status; a client calls with `Http.Get(url)`, `Http.Post(url, body)` and the rest; `Json.Parse` and
  `Json.Stringify` read and write JSON. Calls never hold the machine's tick, and they cost what Σ# costs plus the
  network's latency.
- **HTTPS**: a network may run a certificate authority, and its servers get certificates for their domains (for 90
  days, a year, or with no limit); every system trusts its own network's authority and those the player adds; the
  browser shows the padlock, or "your connection is not private". What encryption does against eavesdroppers comes
  with the attacks of the security cycle.
- **Services**: a program installs as a service (systemd on Linux, OpenRC's scripts on Gentoo, *changed 2026-12-24*,
  Services on Frames, rc.d on the BSDs), which starts
  at boot, restarts when it falls and runs with no window ([Programs](programs.md)).
- **A web browser per era**: Mosaik (Vintage); Netscope Navigator and Midsoft's Internet Expedition (Legacy);
  Fireferret (Transition); Doodle's Chromo (Standard on); Safaro on the Quince; Midsoft's Ledge on Frames 10 and 11;
  every portable its family's (Safaro on qOS, Chromo on Droidix, Internet Expedition on Frames Pocket). Each draws
  pages with its time's look (a grey background and a serif type in the Vintage, clean
  in the modern ones). Pages are a simple HTML (headings, paragraphs, links, images, forms) served by Σ# programs, so
  players make sites for their networks. Each has the menus, the tabs, the history and the bookmarks it had in its day,
  saves a page, prints it and shows its source. Its start page lists only sites that answer, on this network and on
  the federated ones, and **Doodle**, every network's search engine, finds them by their words.
- **A page has a look of its own**, written as on the web: a `.css` file it asks for, a `<style>` in it, or a `style` on
  one element. It gives colours, gradients, pictures behind things, borders, room, widths, sizes of text, rows, grids and
  tables. **What a browser shows of it grows with the years**: Mosaik keeps where things stand and their sizes, with no
  colour; Netscope and Internet Expedition know the colours of the old tags, coloured tables and a repeated ground, and
  read no style sheet; from Fireferret on, and on the portables, everything. A page stays readable in all of them, and one
  that says nothing of how it looks is drawn as its browser draws any.
- **A page's pictures** are an item's or a block's own (`item:`, `block:`), or a `.pix` file of its server. A browser
  fetches the sheets before the page is shown and the pictures after it, and asks only for what it knows. A picture file
  is drawn in the computers' one palette in Paint, or brings a palette of its own, up to 255 colours, as the ready-made
  sites' do; Paint opens both.
- Two of a page's pixels are one point of the screen, so a window as wide as the desktop is about a thousand pixels wide,
  as a real one was. A width counts the border and the room inside it.
- **Midsoft Blazar**, the Blazor of Σ#: components in `.blz` files, the browser's simple HTML mixed with Σ# (`@page
  "/items"`, `@foreach`, `@if`, `@onclick`, form binding, a `@code { }` block). It runs on the server, as Blazor Server
  does: the page lives in the server program, the browser shows its result and sends the clicks back, so the browser
  needs no language of its own. A "Blazar Web App" template in Virtual Studio; `sigma build` compiles the site, which
  installs on the server as a service. A Blazar page sees the network (its stock, its machines, its Operations): a
  factory's dashboard, or a network's shop. A site's style sheets and pictures are built into it and served by their
  names. A new project comes with a `Site.css`; Virtual Studio shows a sample of each colour beside its line, and a preview
  of one of the site's pages as the sheet is written.
- **A site weighs on its server**: the web server is a process whose memory is a base, its cached pages and a session
  for every browser connected (as Blazor Server's circuits), and whose processor time goes by request and by Σ#
  page; past its limit it answers "503 Service Unavailable" ([Programs](programs.md)).
- **What a request makes is Blazar's to free**: the writer a page is rendered through, the form read and every text put
  together on the way go once the request is answered and nothing in the site holds them, so a site answers for as long
  as it is up. It is the one program whose author does not free what it makes; every other frees it with `dispose`
  ([Σ and Σ#](sigma.md)).
- **Ready-made websites**, found in the world on their era's media: a personal homepage with a ground of stars and a
  hit counter (Vintage), a portal and a bulletin board (Legacy), a blog and a wiki (Transition), a shop, a status
  dashboard, a mirror's front page and the TOP500 (Standard on). Each has the look of its time: the first three by the
  tags of their day, the rest by a style sheet. Put on a server, the site comes up at once with sample content to edit
  ([Survival](survival.md)). What visitors write in the homepage, the board, the blog and the wiki, and their votes in
  the portal's poll, are kept in files in the site's folder, and are there when it starts again; Setup run again over a
  site writes it anew and keeps them.

## Tools

`ping`, `tracert` and `traceroute`, `nslookup` and `dig`, `ipconfig` and `ip`, `netstat`, `curl` and `wget`, and `nc`,
each in the systems that have them, and **Postie**, an API explorer (the Postman parody), to try a server's routes
([Operating systems](operating-systems.md)).

## Dial-up

In the Vintage and the Legacy, a modem card ([Peripherals](peripherals.md)) dials over the telephone line, the
Vintage's long-distance line; Frames 95's Dial-Up Networking dials another network's modem at modem speeds, up to
56k: the cheap, slow federation before WAN Gateways.

## Networks in other dimensions

- **The Interdimensional Communication Interface** (ICI), a card for WAN Gateway Computers, links, and so federates,
  two networks in different dimensions. Each end needs a WAN Gateway with an ICI card; they link by address, the other
  gateway's IP or name (its network's name, with `.com` or without, or a domain of that network's own): the gateway
  dials it, even in another dimension. A network's name comes before the domains others gave themselves.
- The link behaves as a long-distance cable: its own speed (512 items a tick, an estimate), a fixed latency per
  Operation, heavy power while linked. BorderLink's rights are unchanged; only the path differs. Both ends must be
  loaded: a gateway in an unloaded Nether chunk is a link down, and the event log says so (which is what the Anchor
  Card is for).
- An Exa card in a PCI Express slot; an older gateway takes it with its slot cut ([Hardware](hardware.md)).
- **Never through J's Space's dimensions.** J's Core has a dimension tag meaning "no interdimensional link here"; J's
  Space tags its dimensions, J's Computers only reads the tag, and a modpack may tag others. J's Computers does not
  depend on J's Space for it ([The series](series.md)).

## To build

- What encryption does against eavesdroppers, and the firewall's deeper rules, come with the attacks and defences of
  network security ([Security](security.md)).
