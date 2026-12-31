---
section: the_internet
order: 159
icon: jsc:advanced_server
---
# A Blazar site on its server

Installing a site takes a minute ([](jsc:blazar_sites)). This page is about what comes after: the choices of that window, how many visitors the site takes, and where to look when it misbehaves.

## The window, choice by choice

Table: Install as Service

| Choice | What to pick |
| --- | --- |
| Server | A computer that stays on, with Linux or Frames. |
| Service name | Short, in letters and digits: you type it to start and stop the site. |
| Listens on | Port 80 with http, port 443 with https, or port 8080 when the others are taken. |
| Memory limit | How much of the server's memory it may use. The window says how many visitors that is. |
| Start with the server | Ticked, the site comes back after the server restarts. |
| Restart it when it falls | Ticked, a site stopped by a mistake starts again by itself. |

The site is copied to `/srv` and its name on Linux, or `C:\Services` and its name on Frames. With https, the browser shows the padlock, by the network's own certificate ([](jsc:web_and_certificates)).

## How many visitors fit

Each browser on the site has a session, which takes memory on the server while the visitor stays and for a minute after. A small site takes about 64 MB for itself and about 4 MB for each session:

Table: Visitors at once, for a small site

| Memory limit | Visitors |
| --- | --- |
| 128 MB | 15 |
| 256 MB | 47 |
| 512 MB | 111 |
| 1024 MB | 239 |

When they are all taken, the next browser is told 503 Service Unavailable until somebody leaves. Raise the limit by installing the site again with a bigger one, or give it a server with more memory.

## Looking at it work

- The site's own page: on a computer of the server's network, open the site's address with `/_blazar` after it. It shows the sessions, the pages kept ready, the requests a second and how many got a 503 today.
- The Task Manager lists it as (Blazar site) with its sessions. Pick it to see its memory part by part.
- On Linux, `systemctl status` and the service's name says whether it runs, and what it wrote last. On Frames, look in Services ([](jsc:services)).

What a page writes with `Console.PrintLine` goes to the service's log, along with each request it answered and what went wrong. It is the best way to see what a page is doing.

## If something goes wrong

> [!PROBLEM] The port is taken.
> Another program of that server listens there, often an older site. Stop it, or choose another port and add it to the address, as in `rack-07:8080`.

> [!PROBLEM] The site opens on the server and nowhere else.
> The server's firewall holds the port shut. Let it in ([](jsc:firewalls)).

> [!PROBLEM] Browsers get 503 Service Unavailable.
> Every session its memory holds is taken. Give it a bigger limit, or wait a minute.

> [!PROBLEM] A federated network cannot open it.
> Your gateway has to forward the port to the server ([](jsc:ports_and_forwarding)).

> [!PROBLEM] The service falls again and again.
> Read its log for the line that stopped it. A site that worked while Virtual Studio ran it may be missing a file, or a folder, on the server.

> [!SEE] jsc:blazar_sites, jsc:services, jsc:firewalls, jsc:postie, jsc:web_and_certificates
