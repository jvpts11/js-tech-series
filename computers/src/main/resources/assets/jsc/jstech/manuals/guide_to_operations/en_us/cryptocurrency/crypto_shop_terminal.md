---
section: cryptocurrency
order: 122
icon: jsc:crypto_shop_terminal
covers: [jsc:crypto_shop_terminal, jsc:payment_terminal]
---
# The Crypto Shop Terminal and Shop Manager

The Crypto Shop Terminal is a shop's kiosk, from the Standard. It sells what your network keeps for TRC, buys items from players if you want it to, and hands out what OpenSouk's buyers paid for ([](jsc:opensouk)). Its stock is the storage of the network it is on.

```scene
{"blocks": [{"state": "jsc:crypto_shop_terminal[facing=south,half=lower]", "x": 0, "y": 0, "z": 0}, {"state": "jsc:crypto_shop_terminal[facing=south,half=upper]", "x": 0, "y": 1, "z": 0}], "caption": "The Crypto Shop Terminal. Drag it to turn it.", "height": 130, "view": {"pitch": 15.0, "yaw": -30.0, "zoom": 1.1}}
```

It stands two blocks tall and turns its screen to you as you place it. Lay a data cable against the back of its lower block, from your network: the terminal is that network's. Place as many as you like; each has a name, `terminal` at first, then `terminal 2` and on, shown on the little screen on its top.

## Buying at the terminal

1. Click the terminal. The Buy tab lists what the shop sells, its price in TRC, and how many are left in the network's storage.
2. Click an item to put one in the basket; click it again for more.
3. Pay with a wallet: a USB stick holding a wallet file in the stick slot, a Vaultis Coldkey in the stick slot, or, with the slot empty, a phone in your hand with the Crypto Wallet ([](jsc:portables)).
4. Press Pay. The items come out of the network's storage into the tray; take them from its slots. With a Coldkey, press its right button to sign.

The TRC go at once to the wallet the shop is paid into. The Sell to us tab works the other way round: put what you sell in the tray, and the shop pays the wallet on the stick from its buying wallet, the items going into the network's storage. The Collect tab lists the OpenSouk orders that wait at this terminal for the wallet on the stick; press one to take it out.

## Running the shop

Shop Manager, Blockwright's program, runs the shop from any computer of the Standard or later on the network, with a desktop. Install it as you install any program ([](jsc:programs)), on the computer that keeps your wallets ([](jsc:teracoin)). To open your shop:

1. Place a terminal and lay the data cable to it.
2. In Shop Manager, open Settings, name the shop, and pick the wallet its sales are paid into. Pick the one it buys with only if you want to buy from players.
3. On Listings, press Add listing, pick an item of the network's storage, and give its price in TRC. It goes on every terminal, or on the ones you name.
4. Look at the terminal: the item is on its Buy tab, with its price and how many are left.

Table: Shop Manager's tabs

| Tab | What it does |
| --- | --- |
| Listings | What the terminals sell: each item, its price, how many the storage keeps, how many sold and on which terminals. Amber is under 16 left. |
| We buy | What the terminals buy, and at what price. |
| Sales | Everything the terminals sold and bought, the newest on top, with today's totals. |
| Terminals | Each terminal, where it stands, what it sells, its TRC today and whether it is out of stock; rename them here. |
| Settings | The shop's name, the wallet its sales are paid into, and the one it buys with. |

Both wallets are this computer's. The shop keeps the address of the first, and the key of the second, so the terminals can pay sellers by themselves. A name is unique on its network: OpenSouk's buyers pick a terminal by it.

## How to make it

The Standard's bench makes the Payment Terminal, its card reader, and then the terminal itself ([](jsc:electronics_workbench)).

```recipes
type: jsc:standard_electronics
making: jsc:payment_terminal
```

```recipes
type: jsc:standard_electronics
making: jsc:crypto_shop_terminal
```

## If something goes wrong

> [!PROBLEM] The terminal says it is on no network.
> Lay a data cable against the back of its lower block, from your network.

> [!PROBLEM] The terminal says the shop is not set up.
> Open Shop Manager's Settings and pick the wallet the shop is paid into.

> [!PROBLEM] The terminal says there is no wallet.
> Put a USB stick with a wallet file, or a Coldkey, in the stick slot, or hold a phone with the Crypto Wallet.

> [!PROBLEM] An item shows SOLD OUT.
> The network's storage has none left. Put more in, or take the listing off in Shop Manager.

> [!PROBLEM] The terminal says the shop's wallet holds too little.
> The wallet the shop buys with is short. Send it TRC.

> [!SEE] jsc:opensouk, jsc:teracoin
