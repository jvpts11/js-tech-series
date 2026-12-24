---
section: library_toolkit
order: 462
---
# StringBuilder e Regex: montar e procurar textos

Juntar textos com + cria um texto novo a cada vez. Se você vai montar um texto comprido aos poucos, use um StringBuilder: cada pedaço custa a mesma coisa para acrescentar, por maior que o texto já esteja. E se você quer achar um texto pelo formato dele, e não pelas letras exatas, use o Regex. Os dois ficam em System.Text: escreva using System.Text.\*; no topo do arquivo. Eles existem desde o Sigma# 3 ([](jsc:sigma_version_three)).

A {{table}} mostra os membros do StringBuilder.

Table: Os membros do StringBuilder

| Membro | O que faz |
| --- | --- |
| `new StringBuilder(), StringBuilder.new()` | Cria um vazio. |
| `StringBuilder.Append(text)` | Coloca o texto no fim e devolve o próprio StringBuilder, então dá para emendar uma chamada na outra. |
| `StringBuilder.AppendLine(text)` | Coloca o texto e uma quebra de linha, e devolve o próprio StringBuilder. |
| `StringBuilder.Clear()` | Esvazia ele, e devolve ele mesmo. |
| `StringBuilder.ToString()` | Tudo o que você colocou, em um texto só. |
| `StringBuilder.Length` | Quantos caracteres ele tem. |

Um padrão acha um texto pelo formato: \\d+ é um ou mais dígitos. O Regex entende um padrão escrito como em Java e em C#. A {{table}} mostra os membros dele:

Table: Os membros do Regex

| Membro | O que devolve |
| --- | --- |
| `Regex.IsMatch(text, pattern)` | True quando o padrão aparece em qualquer lugar do texto. |
| `Regex.Match(text, pattern)` | Uma List de textos: o primeiro trecho achado, e depois cada grupo dele. Se não achou nada, a lista vem vazia. |
| `Regex.Matches(text, pattern)` | Uma List com todos os trechos achados, em ordem. |
| `Regex.Replace(text, pattern, with)` | O texto com cada trecho achado trocado pelo novo. No texto novo, $1 é o primeiro grupo. |
| `Regex.Split(text, pattern)` | Uma List com os pedaços que ficam entre os trechos achados. |

Estes são os pedaços de um padrão que você mais vai usar:

Table: Os pedaços de um padrão

| Pedaço | O que acha |
| --- | --- |
| `^`, `$` | O começo e o fim do texto. |
| `.` | Um caractere qualquer. |
| `\d`, `\w`, `\s` | Um dígito; uma letra, um dígito ou um sublinhado; um espaço. |
| `[abc]` | Um dos caracteres entre os colchetes. |
| `+`, `*`, `?` | Um ou mais, nenhum ou mais, e nenhum ou um do que vem antes. |
| `(...)` | Um grupo: uma parte do trecho que você quer separada. |

Um padrão custa um crédito a cada 4096 caracteres que ele lê. Só que alguns padrões leem o mesmo texto muitas vezes. Se um deles passar de 256 vezes, ele para o programa.

Estas linhas pegam as linhas de um arquivo que começam com iron, e juntam tudo em um texto só:

```sgs Builder.sgs
StringBuilder report = new StringBuilder();
foreach (string line in File.Read("stock.txt").Split('\n')) {
    if (Regex.IsMatch(line, "^iron")) {
        report.AppendLine(line);
    }
}
Console.PrintLine(report.ToString());
```

> [!DEFINE] Padrão
> Um texto que descreve o formato do que você procura, como \\d+ para uma sequência de dígitos.

## Se algo der errado

> [!PROBLEM] O programa para e diz que o texto não é um padrão.
> Confira os parênteses, os colchetes e as barras invertidas do padrão. Dentro de um texto, a barra invertida se escreve duas vezes: "\\\\d".

> [!PROBLEM] O programa para e diz que o padrão leu o texto vezes demais.
> Escreva um padrão mais simples. O que lê sem fim é um grupo repetido dentro de outro grupo repetido.

> [!PROBLEM] O compilador diz "'\\d' não é um escape que a linguagem conhece".
> A barra invertida do padrão está escrita uma vez só no texto. Escreva duas: "\\\\d".

> [!SEE] jsc:sigma_strings_chars, jsc:numbers_and_time, jsc:data_library
