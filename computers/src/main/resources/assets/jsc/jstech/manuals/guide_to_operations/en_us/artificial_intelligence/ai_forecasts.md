---
section: artificial_intelligence
order: 60
icon: jsc:ai_rack
---
# Forecasts and the Plan Coach

A forecasting model, an RNN, an LSTM, a Transformer or an SSM trained on a stock dataset, predicts how the item's stock will stand some days ahead; an RNN sees a week ahead, the others a month. With one, your network crafts an item before it runs out.

To get one, sample the stock of an item with SAMPLE STOCK OF, which uses up nothing, train a model of one of those architectures on the file, and load it on a machine of the network ([](jsc:ai_statements)). A stock is read from the Mainframe's log, so the longer your network has held the item, the more there is to learn.

The Automation Manager's Forecast job ([](jsc:automation_manager)) crafts the amount of an item before a loaded forecasting model predicts its stock falls below it, one to three days ahead. In IQL the same job is one line, with the item, the days and the amount you want: `iql CREATE JOB bread_ahead AS CRAFT 64 bread WHEN forecast(bread, 2) < 64` ([](jsc:iql_jobs)). With no forecasting model loaded that knows the item, the job waits until you load one.

The Predictive Cache service ([](jsc:network_services)), in Frames' Services, takes a forecasting model in its Properties: Forecast model. With one loaded on the cache's machine it stages the next half hour of reads as forecast, and reads come 20% sooner instead of 15%.

## The Plan Coach

A model trained on a database's timed plans, sampled with SAMPLE PLANS OF, and loaded on the network is NextgreIQL's Plan Coach: the planner reckons each step from the times the network measured, off by what the model's accuracy leaves; Nextgre Planner Studio marks those steps learned and lists the coach among its statistics ([](jsc:nextgre_planner_studio)).

## If something goes wrong

> [!PROBLEM] SAMPLE STOCK OF an item is refused.
> Your network never held that item, so it has no stock to read. Keep some for a few days first.

> [!PROBLEM] The Forecast job waits.
> No loaded model knows the stock of that item. Train one on it, and load it.

> [!SEE] jsc:ai_datasets, jsc:ai_statements, jsc:automation_manager
