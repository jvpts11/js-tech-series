---
section: frd_padlock_parts
order: 781
---
# The padlock

On http, anybody along the way may read what goes by. On https it goes locked, and the browser shows a padlock, which visitors have been taught to look for and never to think about.

You need a certificate, and somebody whom browsers trust to sign it. Your network can sign its own:

1. In the Network Manager, open Addressing, then Certificates, and press Set up a certificate authority... Do it once in the life of the network.
2. Press Issue..., and type the name people will write, `www.ores.shop`. A certificate is for a name, and for no other.
3. Install the site again, and listen on port 443, https.

Type `https://www.ores.shop` in a browser of your network. If the padlock is there, you are done.

> [!DEFINE] Certificate
> A card that says this server is the one its name says, signed by an authority the browser trusts.

## Visitors from outside

For another network to open your shop, the two must be joined ([](jsc:wan_gateways)), and your gateway must send port 80 or port 443 on to your server ([](jsc:ports_and_forwarding)). Their browsers do not know your authority, and will say so at length. Give them your root certificate, or teach them to press Continue, as the rest of the world did.

> [!WARNING] A visitor from outside can press everything on the page. Walk through your site once as somebody who does not like you.

> [!PROBLEM] The browser says the certificate is for another name.
> You typed the address in numbers, or the server's own name. Type the one on the certificate.

> [!PROBLEM] The browser says the certificate has expired.
> Renew it on the same page where you made it. It was on a Friday, as I recall.

> [!SEE] jsc:web_and_certificates, jsc:ports_and_forwarding, jsc:firewalls
