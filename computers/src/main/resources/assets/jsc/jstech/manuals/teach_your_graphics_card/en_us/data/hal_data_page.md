---
section: hal_data_parts
order: 620
---
# What a model ate

A model is what it was trained on. SAMPLE takes items from a server and reads them into a dataset, and the items are used up: a sample of diamonds teaches a model diamonds and costs you the diamonds. SAMPLE STOCK OF an item reads how its stock went, day by day, from the Mainframe's log, for a forecasting model; SAMPLE PLANS OF a database reads the plans it timed, for the Plan Coach. Neither of those costs you an item, and neither teaches a model to make one.

> [!DEFINE] Dataset
> A file of examples a model learns from. It grows as you sample more into it, and a model learns each example once.

Items a model made are synthetic. Nothing marks them on the item: a generated diamond is a diamond, it stacks with a mined one and every other mod sees it the same. The network keeps the count of how many of a store's items were made by models, and moving them between the network's servers carries the count.

Taking them out does not wash them. The world remembers how many synthetic diamonds left a network, and that many of the next diamonds to come into any network count as synthetic, crafted into blocks and back or not.

Train a model on what models made and it learns their mistakes. A model whose item samples are a quarter synthetic is a little worse; from half on it collapses, whatever stock or plans it learned besides, and then most of what it generates misses. What misses comes out as AI Slop, a melting, glitching blob the composter takes. Keep the synthetic apart: sample from servers that hold mined items, and send what INFER makes into others.

> [!PROBLEM] My model makes nothing but AI Slop.
> It collapsed: half of its samples or more were made by models. The Models page says so. Start another, from a dataset of mined items.

> [!SEE] jsc:ai_datasets, jsc:ai_statements
