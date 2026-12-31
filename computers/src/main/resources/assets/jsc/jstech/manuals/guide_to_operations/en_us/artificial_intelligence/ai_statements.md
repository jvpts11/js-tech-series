---
section: artificial_intelligence
order: 50
icon: jsc:ai_rack
---
# SAMPLE, TRAIN, INFER and LOAD

The AI's statements make datasets, teach models and make items, in words of IQL, the network's language ([](jsc:iql)). They do what the buttons of the Neural Manager do ([](jsc:neural_manager)), and they run at any IQL prompt, in a script or a job, and from Sigma.

Table: The AI's statements

| Statement | What it does |
| --- | --- |
| SAMPLE n item [FROM server] INTO 'path' | Takes n of an item from the network, or one server, into a dataset. |
| SAMPLE STOCK OF item INTO 'path' | Reads the item's stock, day by day, from the Mainframe's log. |
| SAMPLE PLANS OF database INTO 'path' | Reads the plans a database timed. |
| TRAIN [MODEL] 'model' ON 'dataset' [AT machine] [CHECKPOINT EVERY 10m] | Teaches a model a dataset, on the machine named or the fastest. |
| INFER n item [INTO server] [USING [MODEL] 'model'] | Generates items with a loaded model. |
| LOAD [MODEL] 'model' ON machine [WINDOW tokens] | Puts a model in a machine's memory, with the context window you say or the one that suits it. |
| UNLOAD [MODEL] 'model' FROM machine | Takes it out again. |

You can end each with PRIORITY LOW, MEDIUM or HIGH. TRAIN, INFER and LOAD are Operations in the Mainframe's log, but they hold no place in its queues. From Sigma, Operations.Sample, Train, Infer, Load and Unload.

Here is a whole model, from the samples to the items:

```iql forge.iql
SAMPLE 1024 iron_ingot FROM srv-2 INTO 'iron'
TRAIN MODEL 'forge' ON 'iron' AT ai-1
LOAD MODEL 'forge' ON ai-1
INFER 500 iron_ingot INTO srv-3 USING MODEL 'forge'
```

The model has to exist first: New Model in the Neural Manager makes it. You may leave the endings out of the names: a dataset ends in .ds, and a model in .mdl.

LOAD reads the model off the disk its file is on, so a big one loads far sooner from an NVMe drive than from a hard disk; its answer tells you about how long. The copy in memory stays as it was loaded: when you train the model further, LOAD it again to use what it learned since.

> [!DEFINE] Token
> The bite a model works in. Every item costs so many of them: the dearer the item, the more tokens.

## The context window

> [!DEFINE] Context window
> How much a model works on at once, in tokens. An item is made only if its tokens fit in it, and each token of it takes memory beside the model's weights, the more the bigger the model.

A big model's whole window can take far more memory than its weights. LOAD takes the whole window when the machine has room for it; when it has not, it takes what the dearest item the model makes needs, among those that fit, and its answer tells you how many tokens that is. Say WINDOW to choose: `LOAD MODEL 'forge' ON ai-1 WINDOW 600000` is enough for gold, at 600,000 tokens an ingot, and leaves the rest of the memory for other models. What does not fit in the window you chose is not made until you load the model again with a longer one. The model's file keeps its whole window.

## If something goes wrong

> [!PROBLEM] LOAD says the model does not fit.
> Not even its cheapest item fits in that machine's memory. Load it on a machine with more video memory, or join the AI Servers of a rack with a GPU Interconnect Switch, which adds theirs up ([](jsc:ai_racks)).

> [!PROBLEM] INFER says the item takes more tokens than the model's window.
> UNLOAD the model and load it again with a longer WINDOW, or on a machine with more memory.

> [!PROBLEM] INFER says no model can make the item.
> Load a model that learned the item on a machine of the network, or name one with USING.

> [!PROBLEM] INFER is refused: the model you named "does not know" the item.
> SAMPLE the item, TRAIN the model on that dataset, and LOAD it again.

> [!PROBLEM] LOAD says the model "is loading" there already.
> The first LOAD is still at it. Its answer says how far it is and about how long is left.

> [!SEE] jsc:neural_manager, jsc:ai_datasets, jsc:iql
