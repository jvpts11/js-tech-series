---
section: artificial_intelligence
order: 40
icon: jsc:ai_slop
covers: [jsc:ai_slop]
---
# Datasets and synthetic items

A dataset is a file of examples that a model learns from. SAMPLE makes it, from the Sample... button of the Neural Manager ([](jsc:neural_manager)) or from a prompt ([](jsc:ai_statements)): it takes items out of your storage, reads them into the file, and the items are used up. A dataset of an item teaches a model to make that item; a stock dataset teaches a forecasting model how a stock goes, and nothing of making the item; a plans dataset teaches the Plan Coach. An item your network never held has no stock to teach, and a SAMPLE STOCK OF it is refused.

A model learns each sample once. Train it on the same dataset again and it learns only what you sampled into the file since; a dataset it learned whole is refused until it grows. If a SAMPLE cannot write its dataset, the items it read go back to storage; what no longer fits there goes back by itself once you make room.

> [!DEFINE] Synthetic
> Made by a model. A synthetic item is the same item as any other; the network counts, for each of its stores, how many of the items there were made by models.

Moving items between the network's servers carries that count, and crafting them passes it on to what they make. Taking them out does not wash them: the world remembers how many synthetic items of a kind left a network, and that many of the next ones to enter any network count as synthetic, made into blocks and back or not. A dataset sampled from a store keeps the share of synthetic items it took.

## Model collapse

A model trained on synthetic items learns their mistakes. The most it gets right falls with the synthetic share of its samples: a quarter synthetic takes it to 85% of what it would reach, and half takes it to 70%. From half on it has collapsed, and the Neural Manager marks it. What counts is the share of the item samples it learned: a stock or plans it learned besides do not make it better. You earn the challenge Model Collapse by training such a model.

So keep the two apart. Send what INFER makes into a server of its own, with INTO, and sample from a server that holds mined items.

> [!DEFINE] AI Slop
> What comes out of a model in place of an item it got wrong: a glitching blob that no recipe wants. A composter takes it.

Every model gets some items wrong, and each wrong one is an AI Slop in your storage, made with as much energy as a right one. The better the model, the less of it: at 90%, one in ten. A server can turn it off in the [ai] section of jscomputers-server.toml, with slop = false, and a wrong item then gives nothing.

## If something goes wrong

> [!PROBLEM] A model says it collapsed.
> Half of its samples or more were made by models. Make a new one, from a dataset of mined items.

> [!PROBLEM] The storage fills with AI Slop.
> The model has learned too few samples, or it collapsed. Sample more of the item and train it again, and empty the slop into a composter.

> [!PROBLEM] Training says the model learned all of the dataset already.
> Sample more into the same file first: a model learns each sample once.

> [!SEE] jsc:neural_manager, jsc:ai_statements
