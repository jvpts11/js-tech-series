---
section: cryptocurrency
order: 121
icon: jsc:server
---
# OpenSouk: a marketplace for TRC

OpenSouk is a marketplace website you run on a server of your own. Players sell items, files and anything else on it for TRC, and the site holds each payment until the buyer has what they paid for. To buy or sell on it you need a wallet with the Crypto Wallet that opens it ([](jsc:teracoin)). It is a website like any other ([](jsc:websites)): anyone whose network reaches the server opens it in a browser, across federations too.

> [!DEFINE] Escrow
> TRC the site holds between the buyer and the seller: paid in when the buyer pays, paid out to the seller once the buyer has the goods, or back to the buyer.

## Putting the site up

1. Install OpenSouk on a server in a rack, of the Standard or later, as you install any service of a server ([](jsc:network_services)). It starts with the server and runs on its own.
2. Open a browser on any computer that reaches the server and go to the server's name, as `srv-web` or the name you gave it.
3. On that network, make the account named `admin`: it is the site's own. Its page, Site admin, sets the site's fee, from 0 to 100% of each sale, paid into the admin's wallet; it starts at 2%.

The site answers on ports 80 and 443 of its server. A browser draws its pages; curl gets them as plain HTML.

## Your account

Join with a name, a password of four letters at least and the wallet your sales are paid into, one of the computer's wallets. One account buys and sells. On the account's Wallets page, add more of the computer's wallets or a Vaultis Coldkey: the site keeps their addresses only, never their keys. Pick there the one your sales are paid into.

## Selling

Press Sell something, choose what it is, give it a title, a price in TRC and some words, and press Put it up.

Table: What you can sell

| Kind | What the site does |
| --- | --- |
| Items | Picked from your network's storage, they go into the site's network's storage at once, held there until sold. From another network, they go by the federation's send: the site's network must let yours send ([](jsc:wan_gateways)). |
| A file | Up to 64 KB, picked from your documents. Each sale hands the buyer a copy; set how many copies at most, or No limit. |
| Anything else | In words only: a house built, an escort, a favour. The buyer's TRC wait until they confirm it was done. |

## Buying

1. Find the listing on the home page, by kind, or with the search.
2. Press Buy, and on the check-out choose where items go: your own network, or one of the site's Crypto Shop Terminals ([](jsc:crypto_shop_terminal)).
3. Press Pay with Crypto Wallet. Your computer's Crypto Wallet opens on its Pay window: who asks, what for, the amount, the wallet that pays and its balance after.
4. Type the wallet's PIN and press Pay. The first time, you choose it here: four characters at least ([](jsc:teracoin)). A Coldkey signs on its right button instead.

The TRC go to the site's escrow at once, with no network fee. Items reach your network at once when it is the site's, by the federation when your network lets the site send, or wait at the terminal you chose, where the wallet that paid takes them out. A file is saved into the computer's Downloads, and My orders downloads it again any time. For anything else, press Confirm in My orders once it is done; after three game days it is released on its own.

The seller is paid, less the site's fee, as soon as the goods are yours. Items sent to another network are yours once all of them are in it. If your storage fills up halfway, or the line between the networks goes down, what did not arrive goes back to the site and is sent again every few seconds. The order stays paid until the last of it is there. In their Crypto Wallet the payment reads as the order it was sold in. Rate the seller from My orders with one to five stars: the stars show on every card of theirs.

## Disputes

Something went wrong? Press Dispute on the order before it is released, and say why. The site's admin sees it on Site admin and pays the seller or refunds the buyer; a refund goes back to the wallet that paid, and the items that had not reached you go home to the seller.

## If something goes wrong

> [!PROBLEM] The site says it is not up.
> Its server is off, or the OpenSouk service stopped. Start the server, or the service from the server's console.

> [!PROBLEM] Listing items says your network cannot send them.
> The site is on another network, whose federation port does not let yours send. Its owner allows it on the port, or sell from the site's own network.

> [!PROBLEM] My order stays paid and the items do not come.
> Your network has no room for them, or its federation port no longer lets the site send. Make room or allow it: the rest comes on its own, and the seller is not paid before.

> [!PROBLEM] The check-out says none of your wallets is on this computer.
> Add one of this computer's wallets on your account's Wallets page, or buy from the computer that keeps yours.

> [!PROBLEM] The Pay window says that is not the wallet's PIN.
> Type the PIN chosen at the wallet's first payment.

> [!PROBLEM] The admin account cannot be made.
> The account named admin is made from the site's own network only.

> [!SEE] jsc:teracoin, jsc:crypto_shop_terminal
