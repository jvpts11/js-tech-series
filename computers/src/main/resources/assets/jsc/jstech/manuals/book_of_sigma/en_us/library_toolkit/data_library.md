---
section: library_toolkit
order: 463
---
# Json, Csv, Hash and Base64: data in text

Texts often carry data: a JSON document another computer answered with, a CSV table to open in a spreadsheet, a code. These types read them and write them. All live in System.Text: write using System.Text.\*; at the top of the file. They came with Sigma# 3 ([](jsc:sigma_version_three)). Reading costs what its instructions cost.

{{table}} shows the members of Json and JsonValue.

Table: Json and JsonValue members

| Member | What it gives |
| --- | --- |
| `Json.Parse(text)` | The document as a JsonValue. A text that is not JSON stops the program with a FormatException. |
| `Json.Stringify(value)` | The value written as JSON: a map as an object, a list as an array, a record by its fields, texts, numbers, true, false and null. |
| `JsonValue.Get(name)` | An object's member, or null when it has none of that name. You can write value[name] instead. |
| `JsonValue.At(number)` | An array's element, counted from 0. You can write value[number] instead. |
| `JsonValue.Has(name)` | True when the object has that member. |
| `JsonValue.Keys()` | A List with the names of an object's members, in the order they are written. |
| `JsonValue.AsString()` | A text, a number, true or false, or null, written as text. |
| `JsonValue.AsNumber()` | A number, or a text that writes one, as a double. |
| `JsonValue.AsBool()` | true or false. |
| `JsonValue.Kind` | object, array, string, number, bool or null, as text. |
| `JsonValue.Count` | How many members or elements it holds, or the length of a text. |

A JsonValue is read only. To write a document yourself, build its values in maps and lists and give them to Json.Stringify.

These lines read the price of the first item in a file, then write a document of their own:

```sgs Prices.sgs
JsonValue prices = Json.Parse(File.Read("prices.json"));
double iron = prices["items"][0]["price"].AsNumber();
```

```sgs Order.sgs
Map<string, object> order = new Map<string, object>();
order.Put("item", "iron_ingot");
order.Put("amount", 64);
File.Write("order.json", Json.Stringify(order));
```

{{table}} shows the rest: tables, fingerprints and codes.

Table: Csv, Hash, Base64 and Uri members

| Member | What it gives |
| --- | --- |
| `Csv.Parse(text)` | The rows of a CSV table, each a List of its fields, all as text. A field in quotes may hold commas and line breaks. |
| `Csv.Write(rows)` | The rows as CSV, a line each, quoting the fields that need it. |
| `Hash.Sha256(text)` | The text's SHA-256 fingerprint, in hexadecimal. Two texts with the same fingerprint are the same text. |
| `Hash.Crc32(text)` | The text's CRC-32 checksum, as a number. |
| `Base64.Encode(text)` | The text written in Base64. |
| `Base64.Decode(text)` | The text that Base64 holds. What is not Base64 stops the program with a FormatException. |
| `Uri.EscapeDataString(text)` | The text as a web address carries it, each letter outside plain ones written as its UTF-8 bytes, %C3%A3 for ã. |
| `Uri.UnescapeDataString(text)` | The text such an address held, its UTF-8 bytes read back: caf%C3%A9 comes back as café. |

> [!DEFINE] JSON
> A way of writing data as text: objects of named members, arrays, texts, numbers, true, false and null.

> [!DEFINE] CSV
> A table written as text: a row on each line, its fields parted by commas.

A text that comes from outside may be wrong, so catch the FormatException when your program has to go on ([](jsc:sigma_exceptions)).

## If something goes wrong

> [!PROBLEM] The program stops and says "this is not JSON: it stops being JSON at character 12".
> Look at the document at that character. Every text and every name in JSON is written in double quotes, and no comma follows the last member.

> [!PROBLEM] The program stops and says a JSON value is not a text or a number.
> AsString, AsNumber and AsBool read a single value, not a whole object or array. Read Kind first when you are not sure.

> [!PROBLEM] Reading a member gives null.
> The object has no member of that name. Check it with Has, or list them with Keys.

> [!SEE] jsc:text_tools_library, jsc:files_and_file_handles, jsc:http_library
