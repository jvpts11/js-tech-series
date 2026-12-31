---
section: artificial_intelligence
order: 35
icon: jsc:gpu_tessera_h100
---
# Models on the cards

A model works from the memory of a graphics card. Loading one puts its weights there, every conversation with one that talks takes room beside them as it grows, and the card heats up while they answer. This page says where to see all of that, and what happens when the card is full.

## Loading a model

1. Open the [Neural Manager](jsc:neural_manager) and pick the model on its Models page, or open its This PC page and press Load..
2. Look at the machines. Each one has its memory as a bar: what is on it already, and what your model would take of it.
3. Pick a machine that says Fits, and press Load.

Under the list you see how long the model takes to read, and the drive it is read from. A big one takes seconds from an Exa NVMe and most of an hour from a hard disk.

Table: What a machine says of a model

| It says | What it means |
| --- | --- |
| Fits. A conversation can use its whole ... tokens | There is room for the model and for the longest conversation it can have. |
| Fits, with ... tokens to share | The model fits. The conversations share what is left. |
| ... would spill into its memory | Part of the model would sit in the computer's own memory, where it works ten times slower. |
| Too large | It does not fit on the card and in the memory together. |

{{table}} is what the bars mean. For a model you talk to, you can also say how long a conversation may get: as long as it needs, or at most so many tokens.

> [!DEFINE] Weights
> What a model learned, all of it in numbers. They take the same room from the moment the model is loaded until it is unloaded.

## Conversations take room

> [!DEFINE] Conversation, on a card
> What a model has read of one talk. It takes nothing when the talk begins, and more with every word written in it by either side.

Some models are talked to, as the ones an add-on brings. Each conversation with one has a stretch of the card of its own. Clear the conversation, or delete it, and all of its room comes back.

When the card is full, the conversation left alone the longest waits in the computer's memory. It comes back to the card when you answer it, or when there is room again. If the memory is full too, the model lets go of what it had read of it, and reads it again the next time you write. You never lose a word: what was said is kept by the program you talk in, not by the card.

The same goes for unloading. The conversations stay, and are read in again once the model is loaded.

A conversation nobody writes in for an hour gives its room back by itself. The next time you write in it the model reads it again, which takes a moment. Whoever runs the server can change that hour, with `ai.idle_conversation_minutes` in the file jscomputers-server.toml; with 0 there, no conversation ever lets go of its room.

## The screens come first

A card also draws your monitors and your windows, and those are never put out for a model. Link a monitor, or open a paint program, and it takes its room; whatever no longer fits on the card moves to the computer's memory, the conversations before the weights. Close it, and the models get the room back.

## Watching it work

On the Neural Manager's Servers page, press a machine. You see its cards from above, each one's memory filling from the bottom: a model in its colour, and a conversation in a lighter one with lines on it. The lights at a card's side are its work. Under them is the list of what is on the cards, and how hard they work: the tokens a second, the watts and the heat. While a model is being read you see it rise, with the time left.

This PC is the same for the computer you sit at, on any computer that serves models. Its video memory is one bar, and the conversations are listed with how long ago each was answered.

The Task Manager of your system shows the same on its GPU page: a line for each model's weights and one for each conversation, and the card's Compute going up while one answers.

## At a prompt

The driver of an Envya card brings a command of its own, on Frames, Linux, FreeBSD and Solarix. It exists only on a computer with an Envya card in it.

```command
id: jsc:command/linux/envya-smi
```

`envya-smi -l 1` says it again every second. Press [[Ctrl]]+[[C]] to stop it.

## If something goes wrong

> [!PROBLEM] The model answers very slowly.
> Part of it is in the computer's memory: its page says so in amber. Unload another model, close the windows that draw in 3D, or load it on a machine with a bigger card.

> [!PROBLEM] A conversation says it waits in memory.
> The card is full, and others were answered since. Write in it and it comes back. To make room, clear the conversations you are done with.

> [!PROBLEM] Too large for its video memory and its memory together.
> Join the AI Servers of a rack with a GPU Interconnect Switch, which adds their cards up ([](jsc:ai_racks)), or use a smaller model.

> [!PROBLEM] envya-smi is not a command here.
> The computer has no Envya card in it, or its system is not one of the four that have the driver.

> [!SEE] jsc:neural_manager, jsc:ai_racks, jsc:ai_statements, jsc:tallas_hx1
