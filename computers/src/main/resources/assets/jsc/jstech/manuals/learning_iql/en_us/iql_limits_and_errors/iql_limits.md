---
section: iql_limits_and_errors
order: 391
---
# Limits

The network sets limits on what one statement can take, so that no statement holds the whole game up. You rarely meet them. When you do, this page says which limit it was and what to do.

Some limits cut a result short, and say nothing about it: the rows you see are the first ones, not all there are. Others refuse the statement, or stop it part way, and show a message ([](jsc:iql_errors)).

## How many rows you see

How many rows a QUERY gives back depends on where you type it ({{table}}).

Table: Rows an answer shows

| Where | Rows | How to see others |
| --- | --- | --- |
| The iql command at a prompt | 64 rows | Write a LIMIT above 64 on a query of the short form, such as QUERY items LIMIT 200, or narrow it with WHERE. |
| The IQL Server Management Studio | 256 rows | Narrow the query with WHERE, or sort it so that the rows you want come first. |
| A Sigma program | 4,096 rows | The same. |
| A job | 64 rows | Nobody sees them: run the query yourself. |

A query is worked out whole before it is cut, so an ORDER BY, a SUM or a COUNT is right even when the answer is cut short.

## What a statement can hold

{{table}} gives each limit of a statement and what happens when you pass it.

Table: The limits of IQL

| Limit | Value | What happens when you pass it |
| --- | --- | --- |
| Length of a line at a prompt | 256 characters on a full screen, 511 in a desktop's window | The prompt takes no more letters. |
| Length of a statement in a studio | 8,192 characters | The studio marks the line and runs nothing. |
| Item types one \* statement covers | 256 item types | The rest are left out. When your LIMIT asked for more, the reply says how many were shown. |
| Levels of NOT and brackets in a condition | 64 levels | The statement is refused. |
| Comparisons in one condition | 256 comparisons | The statement is refused. |
| Length of the name of a saved statement | 64 characters | The statement is refused. |
| Length of the new name an anvil gives | 50 characters | The statement is refused. |
| Enchantment offers, numbered | 1 to 3 | Any other number is refused. |
| Steps of a composed Operation | 8 steps | The statement is refused. |
| Quantity of an item | A whole number of 1 or more, or ALL | A percentage, zero or a negative number is refused. For an action, no number and ALL do the same; a SEND or a RECEIVE with no number moves one. Only LOCK takes a 0, which is all of the item. |
| Row count after LIMIT | A whole number of 1 or more | A percentage or a 0 is refused. Leave LIMIT out for no limit. |
| Redstone strength | 0 to 15 | Any other number is refused. |
| Hour of the day in SET BUS | 0 to 23 | Any other hour is refused. |
| A bus's filter, tags and conditions | 5 items, 4 tags, 4 conditions | The statement is refused. |

## Procedures and jobs

Table: The limits of procedures and jobs

| Limit | Value | What happens when you pass it |
| --- | --- | --- |
| Procedures and views that run one another, and triggers that fire triggers | 32 levels | The network stops with a recursion message. |
| Statements in one request | 4,096 statements | The network stops and says how many it ran. |
| Procedures left at a WAIT on one Mainframe | 256 procedures | The next WAIT stops its procedure. |
| How often the network checks the jobs | every 10 ticks | An interval is exact to about 10 ticks. |

## Queries written in full

These are for the statements that read and write tables, such as QUERY item, price FROM prices ([](jsc:databases_tables)). You only come near them with very large tables, or with a statement that a program writes for you.

Table: The limits of queries in full

| Limit | Value | What happens when you pass it |
| --- | --- | --- |
| Letters in the statement | 65,535 letters | The statement is refused. |
| Brackets one inside another | 64 levels | The statement is refused. |
| Queries one inside another | 16 levels | The statement is refused. |
| Values joined by signs (+ - \* / % and \|\|) | 512 values | The statement is refused. |
| A text the statement works out | 65,535 letters | The statement stops and says so. |
| Rows the query reads, joined ones counted | 100,000 rows | The query stops and says so. Narrow it with WHERE, or join on a column that tells the rows apart. |
| What the query compares | 2,000,000 steps | The same. |

A supercomputer on the network raises the last two: it works a large query in parallel, up to a million rows ([](jsc:parallel_queries)).

> [!SEE] jsc:iql_errors, jsc:query_and_select
