---
section: hal_manager_parts
order: 610
---
# The Neural Manager

The Neural Manager (neuralmgr at a prompt) shows the network's AI, and is where you give it work. It is JSC Technologies' own program, for any system from the Vintage on ([](jsc:programs)).

## Your first model

1. Put a good pile of one item in your network's storage: stone does for a start. {{table}} says how many to spend.
2. On the Datasets page press Sample..., and pick the item, how many, the server they come from and the dataset's file. The items are used up.
3. On the Models page press New Model..., name it, pick what it is built on and how big, and press Create.
4. Press Train..., and pick the model, the dataset and the machine. The Trainings page shows how far it is.
5. Load the trained model on a machine of your network, and press Generate: the item, how many, and the server to put them in.

The items come into that server's storage as they are made, which is how you know it worked.

Table: How good a model gets

| Samples of the item | The most it gets right |
| --- | --- |
| 64 | 50% |
| 256 | 75% |
| 1,024 | 90% |
| 4,096 | 99% |

Every sort of model has a ceiling of its own besides, from the MLP's 80% to the Diffusion's 99.5%. What it gets wrong comes out as AI Slop, and costs as much energy as what it gets right.

## Its pages

Overview has the tokens of the last hour, the models, the trainings and what needs a look. Models lists every model file on the network with its icon and its tile, what it is built on, how big it is, how much of what it learned was made by models, and where it is loaded. Datasets lists what SAMPLE took; Trainings what is training and how far it got; Servers each AI Server with its cards and its heat; This PC, on a computer with a neural processor or a Tallas HX1, what runs on that computer itself.

A new model is not ready at once: its weights are written first, which takes longer the bigger it is, and the window shows how far that is. Load puts a model in a machine's memory, video memory first, with a shorter context window where the whole one does not fit ([](jsc:ai_statements)).

A training writes checkpoints as it goes. If its machine goes off, it goes back to the last checkpoint when the machine comes back; you can pause it, and stopping writes a checkpoint first.

> [!PROBLEM] It says no machine with an AI framework is on the network.
> Install a framework on the computer that is to do the work, and join it to the network ([](jsc:ai_frameworks)).

> [!PROBLEM] The training of my model waits.
> The line on the Overview says for what. A dataset it learned whole already teaches it nothing: sample more into the file.

> [!SEE] jsc:neural_manager, jsc:hal_data_page
