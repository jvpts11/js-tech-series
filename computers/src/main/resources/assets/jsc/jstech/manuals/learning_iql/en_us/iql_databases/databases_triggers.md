---
section: iql_databases
order: 384
---
# Triggers and transactions

A trigger runs statements of yours each time rows of a table are written, changed or taken out. A transaction holds several changes of rows together, so they all stay or all go.

```iql trigger.iql
CREATE TRIGGER log_sales AFTER INSERT ON sales AS { INSERT INTO history QUERY item, qty FROM inserted };
DROP TRIGGER log_sales;
```

1. Type CREATE TRIGGER, a name, AFTER INSERT, UPDATE or DELETE, ON and the table.
2. Write AS and the statements in braces.
3. In those statements, the table inserted holds the rows just written or changed, and deleted the rows taken out or as they were.

When a statement of the trigger fails, the statement that fired it is undone, and the answer says why. A trigger that fires another goes at most 32 levels deep. A table of items fires its triggers when items come in or go out.

## Transactions

```iql transaction.iql
BEGIN TRANSACTION;
UPDATE prices SET price = price * 2;
ROLLBACK;
```

BEGIN TRANSACTION opens a transaction for you; COMMIT keeps every change since, and ROLLBACK puts every row back as it was. A transaction holds rows only: an item verb inside one is refused, as items moved for real cannot be put back.

> [!PROBLEM] The answer is "The request has no corresponding BEGIN TRANSACTION".
> You have no transaction open. Type BEGIN TRANSACTION first.

> [!SEE] jsc:databases_tables, jsc:databases_procedures
