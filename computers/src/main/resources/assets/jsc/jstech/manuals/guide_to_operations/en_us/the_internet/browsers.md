---
section: the_internet
order: 152
icon: jsc:personal_computer
---
# Browsing the web

A web browser shows the pages of the network's sites: the ones a Sigma# program serves ([](jsc:web_and_certificates)), the ready-made sites and the Blazar sites a server runs ([](jsc:websites)), and the sites of every network federated with yours. Each system comes with the browser of its day, and opening it shows its start page.

Table: The browsers

| Browser | Comes with | HTTPS |
| --- | --- | --- |
| Mosaik | Frames of the Vintage era, Quince System | No |
| Netscope Navigator | Frames 95, Quince OS 9, CDE | Yes |
| Internet Expedition | Frames 98 to XP, and Frames 8 | Yes |
| Fireferret | Frames 7, Linux, the BSDs, Solarix 10 and later | Yes |
| Chromo | installs from the Standard era on, on any desktop | Yes |
| Safaro | Quince OS X and quinceOS | Yes |
| Ledge | Frames 10 to 12 | Yes |

> [!DEFINE] Mosaik
> The first graphical browser: grey pages of words and links, with no HTTPS.

> [!DEFINE] Netscope Navigator
> The browser of the 1990s, with its Location bar and its Netcenter start page.

> [!DEFINE] Internet Expedition
> Midsoft's browser of Frames 98 to XP, which starts on the Midsoft Network.

> [!DEFINE] Fireferret
> The browser in tabs of Frames 7, Linux, the BSDs and Solarix.

> [!DEFINE] Chromo
> A fast browser with a tab for each site, installed from the Standard era on.

> [!DEFINE] Safaro
> Quince's browser, with the address in the middle of its toolbar.

> [!DEFINE] Ledge
> Midsoft's browser of Frames 10 to 12.

## Going to a page

1. Type the address in the address bar: a computer's hostname, its full name with the network's domain, a name the network's DNS gives, or an address. Add a path after a slash, as in `portal.ores.net/news`.
2. Press Enter, or the browser's Go button.
3. Click an underlined link to follow it. Back and Forward walk the pages you saw, Reload asks for the page again, and Home goes to the start page.

`http://` is taken when you type no scheme. Type `https://` for a secure page. A page with a form sends what you type in it when you press its button, and a site that keeps you signed in or counts your visit does it with a cookie the browser keeps for that site.

The browser fetches the page through the computer it runs on, so the computer must be on a network, and the server must let the page through its firewall and, across federated networks, through its port forwarding ([](jsc:ports_and_forwarding)).

## Secure pages and certificates

On an HTTPS page the browser checks the site's certificate. A page whose certificate is trusted shows its padlock beside the address. A page whose certificate is from an authority you do not trust, is for another name, has expired or was revoked shows a warning page instead, as the browser of its day did: Your connection is not private, This Connection is Untrusted, a Security Alert, or a Certificate Problem. A button on it (Advanced and Continue, I Understand the Risks, Yes) lets you go on to the page anyway, and the address bar then says Not secure. Mosaik knows no HTTPS at all and says so.

A network's own certificate authority makes its sites trusted by the computers of that network ([](jsc:web_and_certificates)).

## Pages that do not open

Each browser has its own page for a site it cannot reach, and each says why:

Table: Why a page does not open

| What it says | What it means |
| --- | --- |
| The name was not found (DNS error, server not found, unable to locate host) | No computer of your network or the federated ones answers to that name. |
| The server refused the connection | The computer exists, but nothing serves that port, or its firewall turns the connection away. |
| The connection timed out | The computer did not answer in time: a firewall drops what you send, or the way is too long. |
| 404 Not Found | The server answered, but it has no page at that path. |
| 503 Service Unavailable | The server is busy: a Blazar site's sessions are full. |

## A server's controller

A server in a rack answers on its management port, at its name with -mgmt after it, as `web01-mgmt`. Type that address, and the browser opens the server's remote access controller even while the server is switched off ([](jsc:server_controller)).

## If something goes wrong

> [!PROBLEM] Every page says the name was not found.
> Check that this computer is on a network, then check the name: the hostname is in the Devices tab of the Network Manager, and names the DNS gives are in its Addressing tab.

> [!PROBLEM] A page of another network times out.
> That network's gateway must forward the port to the server. Ask its owner to forward it in the Network Manager.

> [!PROBLEM] Mosaik will not open an https address.
> Mosaik has no HTTPS. Use the http address, or a later browser.

> [!SEE] jsc:web_and_certificates, jsc:websites, jsc:blazar_sites, jsc:ports_and_forwarding
