---
section: sigma_data
order: 423
---
# Texto e caracteres

Um texto é uma string: uma fila de caracteres entre aspas duplas. Ela é um tipo de referência, então também pode ser null. Já um char é um caractere só, entre aspas simples, e para a máquina ele é o número desse caractere. Esta página é sobre o texto do Sigma#. O Sigma guarda texto em arrays de caracteres, como mostra a página [texto e memória](jsc:sigma_c_text_memory).

Você junta textos com +. Se um dos lados for texto, o resultado é texto, então "n = " + 5 dá n = 5. É assim também que um número vira texto: "" + n. Quando forem muitos pedaços, escreva os valores dentro do próprio texto: com um cifrão antes das aspas, $"{count} of {name}" coloca cada valor no lugar do nome dele.

Dois textos são iguais com == quando têm os mesmos caracteres. Mas < e > não funcionam com texto. Para saber qual vem primeiro, use string.Compare, que precisa do projeto na versão 2 ou mais nova. Ele devolve um número abaixo de zero, zero ou acima de zero.

Um texto nunca muda. Os membros da tabela que alteram alguma coisa devolvem um texto novo e deixam o antigo como estava. Por isso, para ficar com o resultado, escreva name = name.Trim();

A {{table}} mostra os membros de um texto.

Table: Os membros de um texto

| Membro | Devolve | O que faz |
| --- | --- | --- |
| `Length` | Um int | Diz quantos caracteres o texto tem. É uma propriedade, então vai sem parênteses. |
| `Substring(start)` | Texto | O texto da posição start até o fim. |
| `Substring(start, length)` | Texto | Um pedaço do texto, com o tamanho que você der. |
| `IndexOf(text)` | Um int | A posição da primeira vez que o pedaço aparece, contando de 0, ou -1 se não aparecer. |
| `Contains, StartsWith, EndsWith` | Um bool | Diz se o texto tem, começa ou termina com o pedaço que você der. |
| `ToUpper(), ToLower(), Trim()` | Texto | Um texto novo em maiúsculas, em minúsculas, ou sem os espaços das pontas. |
| `Replace(old, new)` | Texto | Um texto novo, com cada pedaço antigo trocado pelo novo. |
| `Split(char)` | Uma List de textos | Os pedaços separados pelo caractere que você der, como em "a,b".Split(','). |
| `string.Format(format, value)` | Texto | Monta um texto com um formato e um ou dois valores: string.Format("{0} of {1}", 3, 4) dá 3 of 4. |
| `string.Compare(a, b)` | Um int | Diz qual dos dois textos vem primeiro: abaixo de zero, zero ou acima de zero. |

Não dá para usar índice em um texto como em um array: text[0] é recusado. Para pegar o primeiro caractere como texto, use Substring(0, 1). E pedir um pedaço que passa do fim do texto para o programa, então confira o Length antes.

Para transformar um texto em número, use o Convert: Convert.ToInt("42") dá 42, e para o programa se o texto não for um número. O Convert.TryInt, em vez de parar, avisa você ([](jsc:sigma_no_exceptions)).

O char tem os testes dele: char.IsDigit(c), char.IsLetter(c), char.IsWhiteSpace(c), char.ToUpper(c) e char.ToLower(c). Eles precisam do projeto na versão 2 ou mais nova. Os nomes mais antigos, como toupper, estão na [página dos nomes antigos](jsc:sigma_printf_old_names).

Em uma conta, um char vira número: 'A' + 1 é o int 66, e não um caractere. Para voltar, use um cast: (char) ('A' + 1) é 'B'.

```sgs Names.sgs
string name = "Ada Lovelace";
int first = name.IndexOf(" ");
string given = name.Substring(0, first);     // "Ada"
bool long_name = name.Length > 8;
string shout = given.ToUpper();              // "ADA"
int order = string.Compare("apple", "banana"); // below zero
```

Essas linhas vão dentro de um método. Para montar um texto longo aos poucos, ou para procurar um padrão nele, a versão 3 tem o StringBuilder e o Regex ([](jsc:text_tools_library)).

> [!DEFINE] Índice
> A posição de um item em uma fila, contando de 0. Então o primeiro item está na posição 0.

## Se algo der errado

> [!PROBLEM] O compilador diz que 'string' não pode ser indexado por 'int'.
> Use Substring para pegar um pedaço do texto.

> [!PROBLEM] O compilador diz que não é possível converter 'char' para 'string'.
> Junte ele a um texto vazio, como em "" + c, ou escreva entre aspas duplas.

> [!PROBLEM] O programa para e diz que não há 5 caracteres a partir da posição 1 em uma string de 3.
> O Substring pediu mais do que o texto tem. Compare com o Length antes de pedir.

> [!PROBLEM] O programa para e diz que não há nada aqui para acessar, em um texto.
> O texto é null. Dê um texto para a variável, nem que seja vazio, ou teste com text != null.

> [!SEE] jsc:sigma_list_map, jsc:sigma_printf_old_names
