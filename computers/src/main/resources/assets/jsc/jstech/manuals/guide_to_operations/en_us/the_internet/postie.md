---
section: the_internet
order: 165
icon: minecraft:paper
---
# Postie

A browser hides what goes on between it and a site. Postie shows it: it sends one request to a server, the way you write it, and lays the whole answer in front of you. It is the tool for finding out why a page does not come, and for trying a server of your own before anybody else does ([](jsc:web_and_certificates)).

> [!DEFINE] Postie
> The program that sends a request to a server by hand and shows its answer.

> [!DEFINE] Request
> What a browser or a program asks of a server: a method, an address and, sometimes, something to hand over.

## Get it

Postie runs on a desktop of the Standard era or newer. Install `postie` from your network's Mirror, or from its disc ([](jsc:programs)).

## Send a first request

1. Leave the method on GET, which asks for a page and changes nothing.
2. Type the address of a site of your network, such as `http://rack-07/`.
3. Press Send.

Under Response is what came back: the status, how long it took, how many bytes, which address answered and whether it came over HTTPS. Below it are the body, which for a site is the page's HTML, the headers and the cookies.

Table: The status, in a word

| Status | It means |
| --- | --- |
| 200 | Here it is. |
| 404 | The server has nothing at that address. |
| 500 | The server's program stopped with an error. |
| 503 | The server is full just now. |

## What you can write

Table: The tabs of a request

| Tab | What goes in it |
| --- | --- |
| Params | What the address says after `?`, a name and a value to a line. |
| Headers | What goes along with the request, such as `Accept`. |
| Body | What you hand over, with POST and PUT. |
| Auth | A token, for a server that asks who is calling. |

Every request you send stays in Collections, down the side. Click one to have it back as it was, and send it again after you change the server.

## If something goes wrong

> [!PROBLEM] It says No answer.
> What follows is the reason: no computer of that name, nothing at that port, or a firewall in between ([](jsc:firewalls)).

> [!PROBLEM] The browser shows the page, and Postie gets the code "404".
> Compare the two addresses letter by letter, the port among them.

> [!SEE] jsc:blazar_server, jsc:web_and_certificates, jsc:browsers, jsc:firewalls
