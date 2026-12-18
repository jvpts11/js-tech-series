---
section: the_internet
order: 150
icon: jsc:mainframe
---
# The web and certificates

A Sigma# program you write can be a web server. `Http.Serve(8080)` opens one on a port and `Http.ServeSecure(443)` one that speaks HTTPS; its routes answer requests by method and path, `server.Get("/items/{name}", request => ...)`, and each route answers with `request.Respond(200, body)`. A request it has no route for is answered with status code 404 (Not Found), and a path served only for other methods with status code 405 (Method Not Allowed). `Http.Get`, `Http.Post` and the other methods call a URL from a program, and `Json.Stringify` writes any value as JSON for a body. The Book of Sigma tells every call.

> [!DEFINE] Route
> The answer a web server gives to one method and path, as GET /items.

From a shell, `curl` calls a URL and prints the answer: `-X` names the method, `-d` sends a body, `-H` adds a header, `-i` prints the status and headers first, and `-o` saves the body to a file. `wget` saves what a URL answers to a file. Both are programs of their own and hold the terminal until the answer comes. curl comes with Linux, the BSDs, Frames 10 on and Prophet Solarix 11 on; wget with Linux, FreeBSD and NetBSD.

## Certificates

HTTPS needs a certificate: a server proves it is the one its name says, and a computer trusts it only when an authority it trusts issued it. Each network can run its own certificate authority.

> [!DEFINE] Certificate authority
> The part of a network that issues certificates for the names its servers answer to, and that other computers trust.

On the Certificates page of the Addressing tab, Set up a certificate authority... puts one on a server of the network; it is called after the network, as Ores Network Root CA. Issue... makes a certificate: the name it is for, a second name it also covers, and how long it lasts, 90 days, 365 days, or with no limit. The page lists each certificate with the days it was issued and runs out, and whether it is valid, expired or revoked. Renew issues the one picked again from today; Revoke ends it for good.

Every computer of the network trusts its own authority. Another network's computers trust it once they hold its root certificate: Export root certificate saves it on the Mainframe's disk (as `/root/ores-network-root-ca.crt`, or `C:\` on Frames). Copy it to the other computer, then trust it there:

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
