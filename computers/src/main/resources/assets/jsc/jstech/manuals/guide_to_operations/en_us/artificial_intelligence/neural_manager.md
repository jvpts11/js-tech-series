---
section: artificial_intelligence
order: 30
icon: jsc:ai_rack
---
# The Neural Manager

The Neural Manager is where you make models, train them and set them to work: the network's AI in one window, on every desktop, and neuralmgr at a prompt. A model is a file that learned an item from samples of it, and makes that item out of energy.

It is JSC Technologies' program, for every system from the Vintage on, and you get it as any program: on a disc from the abandoned buildings of the Vintage, from a Programmer, or from a Mirror ([](jsc:programs)). It only gives the orders. The work is done by a machine of the network with an AI framework installed, which may be the same computer ([](jsc:ai_frameworks)).

## Your first model

1. Install an AI framework on the computer that is to do the work, and join it to your network.
2. Put a good pile of one item in the network's storage. Stone will do: any era can make it.
3. On the Datasets page, press Sample... and pick the item, how many, the server they come from and the dataset's file. The items are used up.
4. On the Models page, press New Model..., give it a name, pick its architecture and its size, and press Create.
5. Press Train..., and pick the model, the dataset and the machine. The Trainings page shows how far it is.
6. Load the trained model on a machine, press Generate, and say the item, how many, and which server takes them.

It worked when the items come into that server's storage. How many come out right depends on how many samples you spent, and on the architecture: an MLP never passes 80%. Each one that comes out wrong is an AI Slop ([](jsc:ai_datasets)).

Table: How good a model gets

| Samples of the item | The most it gets right |
| --- | --- |
| 64 | 50% |
| 256 | 75% |
| 1,024 | 90% |
| 4,096 | 99% |

{{table}} shows the architectures, and what they reach with the settings a server starts with. A server's list of what can be made is in the [ai] section of jscomputers-server.toml, each item with what it costs in tokens.

Table: What each architecture makes

| Era | Architecture | What it can make, besides what the eras before make |
| --- | --- | --- |
| Vintage | MLP, CNN | Stone, cobblestone, dirt, sand and logs |
| Transition | DBN | Iron, copper, coal and redstone |
| Standard | VAE, GAN | Gold, lapis lazuli and quartz |
| Advanced | Transformer, MoE, SSM, Diffusion | Diamonds and emeralds; the Transformer and the Diffusion also make netherite, ancient debris and shulker shells |

The RNN and the LSTM, both of the Vintage, make no items: they forecast a stock ([](jsc:ai_forecasts)).

## Its pages

The window has a page for each part of the work: Overview (the tokens of the last hour, the models, the trainings, and what needs a look), Models, Datasets, Trainings, Servers, and This PC on a computer that runs models itself.

New Model... creates a model: a name, an icon (an item or a symbol) on a coloured tile, what it is built on and how big. Its weights are written first, which takes a while for a big one; the window shows how far. A trained model can be fine-tuned, or have a next generation made from it, named with -v2 and on. A new model never takes the place of a file that is there: pick another name, as the window suggests. A model file you copied onto a disk yourself is in the list when you open the window.

Train and Sample open their dialogs. Load shows every machine that could take the model, with its memory as a bar, whether the model fits there and how fast it would answer ([](jsc:models_on_the_cards)). A model too big for the machine with its whole window is loaded with one that fits, which the note at the end tells you ([](jsc:ai_statements)). A model's card tells you what it learned, how much of that was made by models, and where it is loaded. A machine that switches off lets go of the models it held. A model you trained further is still served as it was loaded until you load it again, and the Overview tells you so.

A training writes a checkpoint as it goes, every ten minutes unless you choose another time. If its machine loses power, the training goes back to the last checkpoint when the machine is on again. You can pause it, and Stop writes a checkpoint first.

Servers lists your machines rack by rack. Each AI Rack heads its own with a strip: the water its CDU carries away, its Power Shelf's supply units, and how many cards its GPU Interconnect Switch joins into one. Under it each machine shows its heat, its clock, and its cards, each painted by the model in its memory. Press a machine to see its cards from above as they fill and work; This PC shows the same of the computer you sit at ([](jsc:models_on_the_cards)).

At a Mainframe's console, and on any system with no desktop, type `neuralmgr`: it takes the whole screen, your models in a box over the trainings, the machines and the log; [[F4]], [[F5]] and [[F6]] start a TRAIN, a SAMPLE or an INFER line, and [[F10]] gives the terminal back.

```command
id: jsc:command/mc_net/neuralmgr
```

## If something goes wrong

> [!PROBLEM] It says no machine with an AI framework or an inference service is on the network.
> Install a framework on the computer that is to do the work, switch it on, and join it to the network ([](jsc:ai_frameworks)).

> [!PROBLEM] It says a model learned all of a dataset already.
> A model learns each sample once. Sample more into the same file, and train again.

> [!PROBLEM] It says an item is not on the AI's list.
> This server does not let models make it. The Nether Star, the elytra and the heart of the sea are not on the list at first: a 3D printer makes those ([](jsc:printers_3d)).

> [!PROBLEM] It says storage is full, and generation waits.
> Make room in the network's storage. The generation goes on by itself.

> [!SEE] jsc:ai_racks, jsc:ai_frameworks, jsc:ai_datasets, jsc:ai_statements
