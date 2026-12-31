---
section: hal_uses_parts
order: 640
---
# Besides diamonds

A model that makes diamonds pays for itself. Yours can do four other things that nobody boasts about.

## It foretells

A forecasting model (an RNN, an LSTM, a Transformer or an SSM trained on a stock) predicts an item's stock days ahead. The Automation Manager's Forecast job crafts before a stock runs out: CRAFT n item WHEN forecast(item, days) < n. The Predictive Cache service, given a forecasting model in Frames' Services, stages the reads it predicts, and they come 20% sooner instead of 15% ([](jsc:ai_forecasts)).

## It plans

A model trained on a database's timed plans becomes NextgreIQL's Plan Coach: loaded, it reckons each step's cost from what it learned, and Nextgre Planner Studio marks those steps learned ([](jsc:ai_forecasts)).

## It finds what is alike

The Prophet Database searches by vector: CREATE VECTOR INDEX items_vec ON items (item) USING MODEL 'items-embed', then QUERY item, qty FROM items ORDER BY VECTOR_DISTANCE(item, 'diamond_pickaxe') FETCH FIRST 6 ROWS ONLY finds the items most like one by their recipes and tags, with what made them alike. With no model loaded, the query is refused ([](jsc:vector_search)).

## It turns to stone

The Tallas HX1 is a card with one model cast into its silicon, up to nine billion parameters: the lithography program's Models tab writes the mask set from the model's file on an Exa station. It serves you that model fast and on little power, and never trains nor changes ([](jsc:tallas_hx1)).

A supercomputer trains too, when an AI Rack is not enough: sbatch train, the model's name and the path of the dataset's file ([](jsc:slurry)).

> [!SEE] jsc:ai_forecasts, jsc:vector_search, jsc:tallas_hx1
