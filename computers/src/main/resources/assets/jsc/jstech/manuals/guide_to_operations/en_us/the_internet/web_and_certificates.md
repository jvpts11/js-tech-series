---
section: the_internet
order: 150
icon: jsc:mainframe
---
# The web and certificates

A web server is a program that answers when somebody asks for a page. You can put up a ready-made one ([](jsc:websites)), write a site with Blazar ([](jsc:blazar_sites)), or write the whole server in Sigma#, which is what this page is about. Its second half is about certificates, which make any of them safe to visit.

`Http.Serve(8080)` opens a server on a port and `Http.ServeSecure(443)` one that speaks HTTPS; its routes answer requests by method and path, `server.Get("/items/{name}", request => ...)`, and each route answers with `request.Respond(200, body)`. A request it has no route for is answered with status code 404 (Not Found), and a path served only for other methods with status code 405 (Method Not Allowed).

`Http.Get`, `Http.Post` and the other methods call a URL from a program, and `Json.Stringify` writes any value as JSON for a body. The library's reference tells every call ([](jsc:sigma_reference_system_network)). To keep the server running after you leave, make it a service ([](jsc:services)).

> [!DEFINE] Route
> The answer a web server gives to one method and path, as GET /items.

From a shell, `curl` calls a URL and prints the answer: `-X` names the method, `-d` sends a body, `-H` adds a header, `-i` prints the status and headers first, and `-o` saves the body to a file. `wget` saves what a URL answers to a file. Both are programs of their own and hold the terminal until the answer comes. curl comes with Linux, the BSDs, Frames 10 on and Prophet Solarix 11 on; wget with Linux, FreeBSD and NetBSD.

## Certificates

HTTPS needs a certificate: a server proves it is the one its name says, and a computer trusts it only when an authority it trusts issued it. Without one, a browser shows a warning in place of the page ([](jsc:browsers)). Each network can run its own certificate authority.

> [!DEFINE] Certificate authority
> The part of a network that issues certificates for the names its servers answer to, and that other computers trust.

You set it up once, on the Certificates page of the Addressing tab of the Network Manager:

1. Press Set up a certificate authority... and pick a server of the network to run it. It is called after the network, as Iron Works Root CA.
2. Press Issue... to make a certificate.
3. Type the name it is for, the one people write in the browser, and in Also for the site's other names, with commas between them.
4. Choose how long it lasts: 90 days, 365 days, or with no limit. Then press Issue.
5. Open the site with `https://` before its name. It works when the browser shows the padlock.

The page lists each certificate with the days it was issued and runs out, and whether it is valid, expired or revoked. Renew issues the one picked again from today; Revoke ends it for good.

Every computer of the network trusts its own authority. Another network's computers trust it once they hold its root certificate: Export root certificate saves it on the Mainframe's disk (in your own folder, as `/home/player/iron-works-root-ca.crt`, or in `C:\` on Frames). Copy it to the other computer, then trust it there:

Table: Trusting another network's authority

| System | How |
| --- | --- |
| Linux | put the `.crt` in `/usr/local/share/ca-certificates` and run `update-ca-certificates` |
| Frames | `certutil -addstore Root file.crt` |
| FreeBSD | `certctl trust file.crt` |

A connection to a server whose certificate is not trusted, has expired, was revoked or is for another name is refused; curl says why in its own words. `curl -k` and `wget --no-check-certificate` take the certificate whoever issued it.

## If something goes wrong

> [!PROBLEM] curl says "unable to get local issuer certificate".
> The computer does not trust the authority that issued the server's certificate. Trust its root certificate as the table says.

> [!PROBLEM] curl says the certificate has expired.
> Renew it on the Certificates page of the network that issued it.

> [!PROBLEM] The browser says the certificate is for another name.
> You opened the site by a name its certificate does not cover, such as its address in numbers. Use the name on the certificate, or issue one for the name you want.

> [!PROBLEM] Export root certificate says this network runs no certificate authority.
> Set one up first, with Set up a certificate authority...

> [!SEE] jsc:browsers, jsc:services, jsc:websites
