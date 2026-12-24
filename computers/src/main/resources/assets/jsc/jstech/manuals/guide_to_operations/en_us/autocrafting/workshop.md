---
section: autocrafting
order: 150
icon: jsc:crafting_table_card
---
# The Workshop and the personal-use cards

A Personal Computer can stand in for your crafting table, your furnace, your enchanting table and your anvil. It takes two things: the Workshop program, and the personal-use card of the job you want, the Crafting Table Card, the Furnace Card, the Enchanting Card or the Anvil Card ([](jsc:expansion_cards)). The same cards also change items that lie in the network's storage, with no need to take them out.

The Workshop is Autodeck's, and it does not come with any system. Its CD turns up in the abandoned buildings of the Legacy era, above all in a software house's office ([](jsc:abandoned_buildings)), and a Programmer may sell it from the second level on ([](jsc:computer_villagers)). If your network's Mirror holds it, you install it by name instead. It runs only on a Personal Computer of the Legacy or later, on a system with windows: Frames XP or newer, one of Quince's, or a Linux, BSD or UNIX desktop ([](jsc:programs)).

## Using a card

1. Put the card in the Personal Computer: right-click the case to open its assembly screen, and place the card in a PCI, an AGP or a PCI Express slot ([](jsc:assembly_screen)). Each card draws 15 W from the power supply.
2. Open the Workshop, and choose the tab of that card. A tab whose card is not in the computer is dim, and it reads "no card".
3. Click with your items as you would at the block. Your inventory sits in a band under the station.

Closing the window gives back what you left in the grid, the enchanting slot and the anvil, as a crafting table gives back what was left on it. The Furnace tab keeps smelting while the computer is on, with the window closed too.

{{table}} shows what each tab shows:

Table: What each tab shows

| Tab | What you find there |
| --- | --- |
| Crafting | The grid and its result, how many more your inventory is enough for, and the buttons Craft, Craft all and Clear grid. |
| Furnace | What is smelting, how many are left and done, and the speed against a furnace. It takes no fuel: it runs on the computer. |
| Enchanting | Your experience and the three offers. Click an offer to enchant the item. It takes no lapis. |
| Anvil | The item and what goes with it, a Name field, and Take it to take the result. |

Each tab comes from a card, and each card does this in the Workshop and for the network:

Table: The personal-use cards

| Card | In the Workshop | UPDATE action |
| --- | --- | --- |
| Crafting Table Card | Crafts a 3x3 grid with the game's crafting recipes. | None: a grid filled from the network is what a craft is for. |
| Furnace Card | Smelts with the game's smelting recipes, and no fuel. | SMELT: smelts an item held on the network. |
| Enchanting Card | Gives the three offers of an enchanting table, counting up to 15 bookshelves around it. | ENCHANT: enchants an item. |
| Anvil Card | Repairs, combines and renames with the game's anvil logic. | REPAIR, COMBINE and NAME. |

## Speed and cost

The newer the computer, the faster the Furnace Card smelts, whatever the card's age.

Table: The Furnace Card by era of the computer

| Era | Speed, in times a furnace |
| --- | --- |
| Legacy | 2 |
| Transition | 3 |
| Standard | 4 |
| Advanced and Exa | 6 |

The cards' work costs the computer energy, and no lapis and no levels of yours.

Table: What the cards' work costs

| Work | Energy |
| --- | --- |
| Smelting | 2 kJ an item |
| Enchanting | 10 kJ for every level the enchanting table would take |
| Repairing | 2 kJ for every percent of durability given back |
| Combining | 10 kJ for every level the anvil would ask |
| Naming | 5 kJ |

The computer owes that energy and pays it off as the grid fills its store, and the cards' next paid work waits until it has. An offer still asks that you have the level it needs, as at an enchanting table, though it does not spend it. An offer shows that level and what it costs, and an offer that cannot be made reads "no offer".

A server can choose another price with `update.cost` in `jscomputers-server.toml`: levels instead of energy (half of what the game's own block takes, at least one), both, or nothing.

## Changing items in the network's storage

An UPDATE changes an item that the network stores. You ask for one from the Personal Computer that has the card, in either of two ways:

- In the Network window, select the item and press Update... in its details. A window opens with the tabs Enchant, Smelt and Repair ([](jsc:network_interactor)).
- In IQL, write the statement, as in UPDATE iron_sword SET REPAIR ([](jsc:update_cards)).

It runs in three steps. First, the item leaves the storage servers for the card's drawer, as a SELECT takes it out. Then the card does its work. Last, the result goes back into the item's own server, and what has no room there stays at the card's output, which is the card's tab in the Workshop.

A repair takes a material from storage. Each piece of material mends a quarter of the item's durability, and up to 4 pieces are used.

A smelt of more than one stack runs the three steps again, one stack at a time. A step that cannot be done sends the item back as it was.

An UPDATE belongs to the Personal Computer that asked for it. If that computer stops, loses its card, or the world is closed, the UPDATE is discarded, and what the card held waits for you at its output.

## How to make them

The Electronics Workbenches make the four cards, from the Legacy one on ([](jsc:electronics_workbench)).

```recipes
type: jsc:legacy_electronics
making: jsc:crafting_table_card
```

```recipes
type: jsc:legacy_electronics
making: jsc:furnace_card
```

```recipes
type: jsc:legacy_electronics
making: jsc:enchanting_card
```

```recipes
type: jsc:legacy_electronics
making: jsc:anvil_card
```

## If something goes wrong

> [!PROBLEM] The grid makes nothing.
> Fill the grid with a recipe that the game knows.

> [!PROBLEM] The screen says "Not enough levels for that offer".
> Gain the levels the offer asks for, or choose a lower offer.

> [!PROBLEM] The Workshop says "The computer is still drawing the energy for the last job".
> Wait while the grid fills the computer's store, or bring it more energy.

> [!PROBLEM] The screen says "only a Personal Computer's own cards change items for the network".
> Ask from a Personal Computer that has the card.

> [!PROBLEM] The screen says "this computer has no", then the card's name.
> Put that card in the Personal Computer.

> [!PROBLEM] The screen says "somebody has to ask for it: the card works it for them, as they would at the block".
> Ask through a player: the card enchants and works the anvil as that player would.

> [!PROBLEM] The screen names the item, then says "does not smelt".
> The game has no smelting recipe for it. Smelt something a furnace takes.

> [!PROBLEM] The screen names the item, then says "takes no enchantment".
> Enchant an item that takes enchantments.

> [!PROBLEM] The screen names the item, then says "is not worn".
> Repair only an item that has lost durability.

> [!PROBLEM] The screen says "the network holds nothing that mends", then the item's name.
> Put a material that mends the item into storage on the network.

> [!PROBLEM] The screen says "the card could not do it to", then the item's name, then the reason: nothing to change, too expensive or too few levels.
> Check the item, and give the player who asks enough levels.

> [!PROBLEM] The screen says "the network was not holding", then the item's name.
> Put the item into storage on the network, and ask again.

> [!PROBLEM] The screen says that the enchantments on offer changed before the item was worked.
> Look at the offers again, and choose one.

> [!PROBLEM] The screen says "whoever asked for it was not here".
> Ask again while the player who asked is in the world.

> [!SEE] jsc:expansion_cards, jsc:operations_catalogue, jsc:personal_computers, jsc:when_a_craft_goes_wrong
