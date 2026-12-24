---
section: iql_databases
order: 384
---
# Triggers and transactions

A trigger runs statements of yours each time rows of a table are written, changed or taken out, such as noting every sale in a second table. A transaction holds several changes of rows together, so they all stay or all go. Both work on tables you made ([](jsc:databases_tables)), and never on the network's own.

> [!DEFINE] transaction
> A group of changes to rows that you keep or take back as one.

```iql trigger.iql
CREATE TRIGGER log_sales AFTER INSERT ON sales AS { INSERT INTO history QUERY item, qty FROM inserted };
DROP TRIGGER log_sales;
```

1. Type CREATE TRIGGER, a name, AFTER INSERT, UPDATE or DELETE, ON and the table. A trigger answers to one of the three; make another trigger for another.
2. Write AS and the statements in braces, with a semicolon between them.
3. In those statements, the table inserted holds the rows just written or changed, and deleted the rows taken out or as they were.

The reply names the trigger and its table. When a statement of the trigger fails, the statement that fired it is undone, and the answer says why. A trigger that fires another goes at most 32 levels deep. A table of items fires its triggers when items come in or go out: coming in is an INSERT, and going out is a DELETE. Items that moved stay moved even when the trigger fails.

## Transactions

```iql transaction.iql
BEGIN TRANSACTION;
UPDATE prices SET price = price * 2;
ROLLBACK;
```

BEGIN TRANSACTION opens a transaction for you; COMMIT keeps every change since, and ROLLBACK takes back what you did since. Use one when you are not sure of a change: make it, read the table, then keep it or take it back. You have one transaction open at a time on a network, and each job has its own. {{table}} shows what a ROLLBACK does.

Table: What a ROLLBACK takes back

| What was done in the transaction | After ROLLBACK |
| --- | --- |
| You wrote, changed or took out rows | They are as they were. |
| You made a table | It is gone, unless somebody else put something in it. |
| You dropped a table | It is back, with its indexes and its triggers. |
| You made a database, an index or a trigger | It stays. |
| Somebody else changed a row you had changed | It stays as they left it, and the answer counts it. |

A transaction holds rows only. An item verb inside one is refused, as items moved for real cannot be put back, and items you moved before it began stay where you put them. DROP DATABASE, TRUNCATE DATABASE and ALTER TABLE are refused inside one too.

Others read your rows as you write them, before the COMMIT. A transaction you leave open is rolled back when you leave the world, and a job's when the job has run. A line with GO; in a script only ends a batch of statements, so the transaction is still open after it.

## If something goes wrong

> [!PROBLEM] The answer is "The request has no corresponding BEGIN TRANSACTION".
> You have no transaction open. Type BEGIN TRANSACTION first.

> [!PROBLEM] The answer is "A transaction is open already: COMMIT or ROLLBACK it first".
> You began one and never ended it. Type COMMIT to keep its changes, or ROLLBACK to take them back.

> [!PROBLEM] The answer says a verb "moves items for real and cannot be rolled back".
> You asked for items while a transaction is open. Type COMMIT or ROLLBACK, then ask again.

> [!PROBLEM] The answer is "write CREATE TRIGGER name AFTER INSERT, UPDATE or DELETE ON table AS { statements }".
> A word is missing, or you wrote more than one event. Give the trigger one of the three words.

> [!PROBLEM] The answer says the statement was undone, as a trigger stopped.
> The trigger on that table fails. Fix the statement it names, or take the trigger off with DROP TRIGGER.

> [!SEE] jsc:databases_tables, jsc:databases_procedures
