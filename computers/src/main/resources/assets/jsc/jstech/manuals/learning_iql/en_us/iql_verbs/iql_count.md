---
section: iql_verbs
order: 367
---
# COUNT

COUNT answers how many. Followed by an item, it tells you how many of that item the network holds. Followed by a table, it tells you how many rows of the table match.

```iql count.iql
COUNT iron_ingot
COUNT "Iron Ingot"
COUNT iron_pickaxe WHERE damaged = true
COUNT items WHERE qty > 100
```

## Counting an item

COUNT iron_ingot answers one line, with the item and how many of it there are, even when there are none. Name the item by its id, or in quotes by the name the game shows. Every variant of it is counted together, worn and enchanted ones included, and a WHERE keeps only the ones you ask about: the third line of the listing counts the worn pickaxes.

## Counting the rows of a table

COUNT items WHERE qty > 100 goes over the items table, where each kind of item is a row, so it answers of how many kinds you have more than 100 items. It does not add up the quantities. In the Management Studio, and in a Sigma program, the reply says the number, such as "12 rows" ([](jsc:studio_queries)). The prompt lists the rows themselves instead, as it does for a QUERY.

To get the number alone at any prompt, use the longer form of QUERY, with FROM ([](jsc:databases_tables)). COUNT(*) counts the rows, and SUM(qty) adds the quantities up. The first line below answers the same question, and the second tells you how many items the network holds in all.

```iql numbers.iql
QUERY COUNT(*) FROM items WHERE qty > 100
QUERY SUM(qty) FROM items
```

COUNT reads an IF clause, but it ignores it: you get your answer whatever the IF says.

## If something goes wrong

> [!PROBLEM] expected an item
> COUNT needs an item or a table after it, such as COUNT iron_ingot or COUNT items.

> [!PROBLEM] unknown item: <word>
> No item and no table has that name. Check the id, or write the name the game shows, in quotes.

> [!PROBLEM] COUNT finds none, and you have the item with you.
> COUNT asks the network. What you carry, and what lies in this computer's own storage, is not on it until you INSERT it ([](jsc:insert_delete_move_drop)).

> [!SEE] jsc:query_and_select
