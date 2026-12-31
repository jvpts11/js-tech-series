---
section: iql_verbs
order: 381
---
# TELL

TELL has the network say something in its Messenger, for everybody who reads it to see. Put one in a job, and the network lets you know when the iron runs low or the backup is done, on your computer or on your phone.

```iql low.iql
TELL 'The iron is running out'
TELL 'Backup done' IN 'Workshop'
CREATE JOB iron_low AS TELL 'The iron is running out' WHEN qty(iron_ingot) < 64
```

The words go between quotes. With no room named, they go to the first open room of the service, which a new service calls Everybody. IN names another room, by its name.

It needs a Messenger Service running on one of the network's servers ([](jsc:messenger)). The words are the network's own, so nobody can answer them, and they take no Operation.

## If something goes wrong

> [!PROBLEM] The reply says the network has no Messenger Service running.
> Install the Messenger Service on a server and start it.

> [!PROBLEM] The reply says there is no room of that name.
> Write the room's name as the Messenger shows it, between quotes.

> [!SEE] jsc:iql_jobs, jsc:messenger, jsc:automation_diagrams
