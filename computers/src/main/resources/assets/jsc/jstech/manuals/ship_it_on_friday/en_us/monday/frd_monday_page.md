---
section: frd_monday_parts
order: 785
---
# It is Monday

You shipped it on Friday. Here is what people say, and what they mean.

Table: What the browser shows, and where to look

| What it shows | What it means | What to do |
| --- | --- | --- |
| The name was not found | Your server is off, or its name changed | Its -mgmt page |
| The server refused the connection | The server is on and the site is not | `systemctl status ores` |
| The connection timed out | A firewall drops what they send | Let the port in |
| 404 | There is no page at that address | Look at your `@page` lines |
| 500 | Your code stopped with an error | The service's log, which has its words |
| 503 | Every session is taken | Raise the memory limit |

A site that falls is started again, if you ticked the box. One that falls five times in ten seconds is left where it is, by a system that has seen enough. Mend it, build it, install it again.

## Looking at it work

`/_blazar` after your site's address is a page you did not write and cannot get rid of: how many are on it now, the most there were today, its memory part by part, and how many got a 503. Only your own network sees it.

To try one address by hand, as often as you like and with no browser remembering anything, use Postie ([](jsc:blazar_sites)). It shows the number, the time it took, and what really came back.

## Going back

There is no button for that. Before you ship, copy the project's folder and put the date on it. To go back, open the old one, build it, and install it under the same name. It takes a minute, and it feels like a year.

Then write on the wall, in large letters, what this book should have been called.

> [!PROBLEM] It works for you, and for nobody else.
> There is another book for that.

> [!SEE] jsc:services, jsc:server_controller, jsc:blazar_sites
