---
section: hal_uses_parts
order: 640
---
# Besides diamonds

A forecasting model (an RNN, an LSTM, a Transformer or an SSM trained on a stock) predicts an item's stock days ahead. The Automation Manager's Forecast job crafts before a stock runs out: CRAFT n item WHEN forecast(item, days) < n. The Predictive Cache service, given a forecasting model in Frames' Services, stages the reads it predicts, a fifth sooner instead of 15%.

A model trained on a database's timed plans becomes NextgreIQL's Plan Coach: loaded, it reckons each step's cost from what it learned, and Nextgre Planner Studio marks those steps learned.

The Prophet Database searches by vector: CREATE VECTOR INDEX items_vec ON items (item) USING MODEL 'items-embed', then QUERY item, qty FROM items ORDER BY VECTOR_DISTANCE(item, 'diamond_pickaxe') FETCH FIRST 6 finds the items most like one by their recipes and tags, with what made them alike. With no model loaded, the query waits.

The Tallas HX1 is a card with one model cast into its silicon, up to nine billion parameters: the lithography program's Models tab writes the mask set from the model's file on an Exa station. It serves you that model fast and on little power, and never trains nor changes. A supercomputer trains too: sbatch train model dataset.
