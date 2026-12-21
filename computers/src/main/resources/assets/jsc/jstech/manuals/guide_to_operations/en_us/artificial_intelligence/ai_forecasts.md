---
section: artificial_intelligence
order: 60
icon: jsc:ai_rack
---
# Forecasts and the Plan Coach

A forecasting model, an RNN, an LSTM, a Transformer or an SSM trained on a stock dataset, predicts how the item's stock will stand some days ahead; an RNN sees a week ahead, the others a month.

The Automation Manager's Forecast job crafts the amount of an item before a loaded forecasting model predicts its stock falls below it, one to three days ahead; in IQL, CRAFT n item WHEN forecast(item, days) < n. With no forecasting model loaded that knows the item, the job waits until you load one.

The Predictive Cache service, in Frames' Services, takes a forecasting model in its Properties: Forecast model. With one loaded on the cache's machine it stages the next half hour of reads as forecast, and reads come 20% sooner instead of 15%.

A model trained on a database's timed plans and loaded on the network is NextgreIQL's Plan Coach: the planner reckons each step from the times the network measured, off by what the model's accuracy leaves; Nextgre Planner Studio marks those steps learned and lists the coach among its statistics.
