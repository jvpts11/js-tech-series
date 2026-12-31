---
section: shell_basics
order: 251
---
# Vários comandos numa linha só

Dá para digitar vários comandos numa linha e dizer quando cada um roda: um depois do outro, só se o anterior funcionou, ou só se ele deu errado. Assim você digita uma tarefa inteira de uma vez e deixa a máquina trabalhar.

Todo comando termina com um número pequeno, que diz como ele foi. O número é 0 quando deu certo, e 1 ou mais quando algo deu errado. Você só vê esse número se perguntar, mas é para ele que os sinais da {{table}} olham.

Table: Os sinais entre comandos

| Sinal | O comando depois dele roda |
| --- | --- |
| `;` | Sempre, quando o anterior acaba. |
| `&&` | Só se o anterior deu certo. |
| `\|\|` | Só se o anterior deu errado. |
| `&` | Na hora, enquanto o anterior continua em segundo plano ([](jsc:pipes_and_variables)). |

Aqui a pasta é criada e, como deu certo, o terminal entra nela. A segunda linha tenta ler um arquivo que não existe, então aparecem as palavras depois das duas barras:

```session
{"lines": [{"prompt": "player@ubuntu:~$ ", "text": "mkdir box && cd box", "typed": true}, {"prompt": "player@ubuntu:~/box$ ", "text": "cat list.txt || echo sem lista ainda", "typed": true}, {"text": "cat: list.txt: Arquivo ou diretório inexistente"}, {"text": "sem lista ainda"}], "look": "jsc:guide/terminal/bash", "title": "Ubuntu"}
```

Entre aspas, um sinal vira texto comum, então echo "sal; pimenta" mostra uma linha só. Coloque entre aspas toda palavra que tiver um ponto e vírgula, senão o shell acaba o comando ali.

> [!DEFINE] Status de saída
> O número com que um comando termina: 0 quando deu certo, 1 ou mais quando não. Para ler o último, digite echo $?.

## Fazendo uma pergunta

O test responde a uma pergunta com o status de saída dele, sem mostrar nada. Você usa ele antes de um && ou de um ||. A forma curta é um colchete, com um espaço depois dele e outro antes do que fecha: [ -f list.txt ] && cat list.txt.

A {{table}} mostra as perguntas que ele responde.

Table: O que o test pode perguntar

| Você digita | É verdade quando |
| --- | --- |
| `test -e box` | Existe um arquivo ou uma pasta com esse nome. |
| `test -f list.txt` | É um arquivo. |
| `test -d box` | É uma pasta. |
| `test -s list.txt` | É um arquivo com alguma coisa dentro. |
| `test -n "$BASE"` | O texto não está vazio. Com -z, quando está. |
| `test "$USER" = player` | Os dois textos são iguais. Com !=, quando são diferentes. |
| `test $COUNT -gt 10` | O primeiro número é maior. |

Os outros jeitos de comparar dois números são -lt para menor, -eq para igual, -ne para diferente, -le para no máximo e -ge para no mínimo. Um ! antes de qualquer pergunta inverte a resposta.

```command
id: jsc:command/linux/test
```

```command
id: jsc:command/linux/[
```

O true sempre dá certo e o false nunca dá. Os dois servem para experimentar uma linha antes de colocar nela o comando de verdade.

```command
id: jsc:command/linux/true
```

```command
id: jsc:command/linux/false
```

## Aquilo de que um comando reclama

O que dá errado vai para a tela separado da resposta, então uma seta ou um pipe não pega isso. Para pegar, coloque um 2 grudado na seta: cat a.txt b.txt 2> wrong.txt mostra os arquivos que deu para ler e guarda as reclamações no wrong.txt.

A {{table}} mostra os três jeitos.

Table: Para onde vão as reclamações

| Você digita | O que acontece |
| --- | --- |
| `2> wrong.txt` | As reclamações vão para esse arquivo, no lugar do que ele tinha. |
| `2>> wrong.txt` | Elas entram no fim dele. |
| `2>&1` | Elas vão para onde vai a resposta, no mesmo arquivo ou no mesmo pipe. |

## Se algo der errado

> [!PROBLEM] O shell diz "erro de sintaxe próximo ao token inesperado".
> Um sinal ficou sem comando de um dos lados, como em && ls. O final da mensagem mostra o sinal em que ele parou.

> [!PROBLEM] A linha para no primeiro comando.
> Ele não deu certo, e o && só continua depois de um que deu. Digite echo $? para ver o número dele, ou use um ponto e vírgula para continuar de qualquer jeito.

> [!PROBLEM] O [ responde "comando não encontrado".
> O colchete precisa de espaço em volta do que está dentro dele: [ -f list.txt ], e não [-f list.txt].

> [!SEE] jsc:pipes_and_variables, jsc:shell_prompt, jsc:text_tools
