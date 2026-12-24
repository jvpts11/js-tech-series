---
section: frd_live_parts
order: 779
---
# The button

Project, Install as Service... You have pressed it once already. These are the questions you skipped.

Table: What the dialog asks

| Question | What to answer |
| --- | --- |
| Server | A machine that stays on. A virtual machine will do: see the book It Works on My Machine. |
| Service name | Short, in letters and digits. You will be typing it on Monday. |
| Listen on | Port 80 with http, port 443 with https, or port 8080 if 80 is taken. |
| Memory limit | How many visitors at once. The dialog does the sum for you. |
| Start with the server | Yes. |
| Restart it when it falls | Yes. It will fall. |

The site is copied to the server, into `/srv/ores` on Linux or `C:\Services\ores` on Frames, and set up as a service there. The output ends with the address it answers at. To ship a new version, build and install again under the same name.

## The sum

A small site takes about 64 MB for itself, and about 4 MB for each browser that is on it. With a limit of 512 MB, a hundred people can be in your shop. The next one gets a page with 503 on it, and tells everybody.

## A better name

`http://rack-07` is not a name, it is a confession. On the DNS page of the Network Manager's Addressing tab, add a domain such as `ores.shop`, and in it a name, `www`, that points to your server ([](jsc:names_and_domains)). It costs nothing, which makes this world better than the other one.

> [!PROBLEM] The port is taken.
> Something else on that server listens there, probably the last site you shipped. Use another port or another server.

> [!PROBLEM] It answers on the server and nowhere else.
> The server's firewall. Let the port in ([](jsc:firewalls)).

> [!SEE] jsc:services, jsc:names_and_domains, jsc:firewalls
