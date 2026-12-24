---
section: library_toolkit
order: 463
---
# Json, Csv, Hash e Base64: dados dentro de textos

Muitas vezes um texto carrega dados: um documento JSON que outro computador respondeu, uma tabela CSV para abrir em uma planilha, um código. Estes tipos leem e escrevem tudo isso. Eles ficam em System.Text: escreva using System.Text.\*; no topo do arquivo. Existem desde o Sigma# 3 ([](jsc:sigma_version_three)). Ler um texto desses custa o preço das instruções que a leitura gasta.

A {{table}} mostra os membros do Json e do JsonValue.

Table: Os membros do Json e do JsonValue

| Membro | O que devolve |
| --- | --- |
| `Json.Parse(text)` | O documento, como um JsonValue. Um texto que não é JSON para o programa com uma FormatException. |
| `Json.Stringify(value)` | O valor escrito em JSON: um mapa vira um objeto, uma lista vira um array, um record sai pelos campos dele, e textos, números, true, false e null saem como são. |
| `JsonValue.Get(name)` | O membro de um objeto, ou null quando ele não tem nenhum com esse nome. Também dá para escrever value[name]. |
| `JsonValue.At(number)` | O elemento de um array, contando a partir de 0. Também dá para escrever value[number]. |
| `JsonValue.Has(name)` | True quando o objeto tem esse membro. |
| `JsonValue.Keys()` | Uma List com os nomes dos membros de um objeto, na ordem em que estão escritos. |
| `JsonValue.AsString()` | Um texto, um número, true, false ou null, escrito como texto. |
| `JsonValue.AsNumber()` | Um número, ou um texto que é um número, como um double. |
| `JsonValue.AsBool()` | true ou false. |
| `JsonValue.Kind` | O que o valor é, em texto: object, array, string, number, bool ou null. |
| `JsonValue.Count` | Quantos membros ou elementos ele tem, ou o tamanho de um texto. |

Um JsonValue só serve para ler. Para escrever um documento seu, monte os valores em mapas e listas e passe tudo para o Json.Stringify.

As primeiras linhas leem o preço do primeiro item de um arquivo, e as outras escrevem um documento:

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

A {{table}} mostra o resto: tabelas, impressões digitais e códigos.

Table: Os membros do Csv, do Hash, do Base64 e do Uri

| Membro | O que devolve |
| --- | --- |
| `Csv.Parse(text)` | As linhas de uma tabela CSV, cada uma como uma List dos campos, todos em texto. Um campo entre aspas pode ter vírgulas e quebras de linha. |
| `Csv.Write(rows)` | As linhas escritas em CSV, com aspas nos campos que precisam. |
| `Hash.Sha256(text)` | A impressão digital SHA-256 do texto, em hexadecimal. Dois textos com a mesma impressão são o mesmo texto. |
| `Hash.Crc32(text)` | A soma de verificação CRC-32 do texto, como um número. |
| `Base64.Encode(text)` | O texto escrito em Base64. |
| `Base64.Decode(text)` | O texto que está dentro do Base64. Se não for Base64, o programa para com uma FormatException. |
| `Uri.EscapeDataString(text)` | O texto do jeito que vai em um endereço da web: cada letra fora das simples vira os bytes UTF-8 dela, como %C3%A3 no lugar de ã. |
| `Uri.UnescapeDataString(text)` | O texto que estava em um endereço assim, com os bytes UTF-8 lidos de volta: caf%C3%A9 volta a ser café. |

> [!DEFINE] JSON
> Um jeito de escrever dados em texto: objetos com membros que têm nome, arrays, textos, números, true, false e null.

> [!DEFINE] CSV
> Uma tabela escrita em texto: uma linha para cada linha dela, com os campos separados por vírgulas.

Um texto que vem de fora pode vir errado. Se o seu programa não pode parar por causa disso, capture a FormatException ([](jsc:sigma_exceptions)).

## Se algo der errado

> [!PROBLEM] O programa para e diz "isto não é JSON: deixa de ser JSON no caractere 12".
> Olhe o documento nesse caractere. Em JSON, todo texto e todo nome vai entre aspas duplas, e não vai vírgula depois do último membro.

> [!PROBLEM] O programa para e diz que um valor de JSON não é um texto ou um número.
> AsString, AsNumber e AsBool leem um valor só, e não um objeto ou um array inteiro. Se tiver dúvida, leia o Kind antes.

> [!PROBLEM] Um membro devolve null.
> O objeto não tem um membro com esse nome. Confira com Has, ou liste todos com Keys.

> [!SEE] jsc:text_tools_library, jsc:files_and_file_handles, jsc:http_library
