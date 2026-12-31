---
section: prompt_files
order: 239
---
# Texto: find, sort, more e o pipe

A família DOS tem três comandos para lidar com texto, no MC-DOS e em todo Frames. O find mostra as linhas que têm um certo texto, o sort coloca as linhas em ordem, e o more mostra um arquivo uma tela de cada vez. Eles rendem mais atrás de outro comando: uma lista enorme vira as duas linhas que você queria.

O find e o sort pegam o texto de um arquivo que você indica ou de um pipe.

> [!DEFINE] Pipe
> Uma linha com dois ou mais comandos ligados por uma barra vertical, em que a saída do primeiro vira a entrada do próximo.

Por exemplo, tasklist | find /I "editor" mostra só as tarefas que têm editor na linha, e dir | sort lista a pasta com as linhas em ordem. Cada barra precisa de um comando de cada lado. De um para o outro passam no máximo 4.096 linhas.

> [!DEFINE] Redirecionamento
> Mandar a saída de um comando para um arquivo, ou ler a entrada dele de um arquivo, com uma seta.

Table: Os símbolos que ligam e redirecionam

| Símbolo | O que faz |
| --- | --- |
| `\|` | Manda a saída do comando da esquerda para o da direita. |
| `>` | Grava a saída num arquivo, no lugar do que ele tinha. |
| `>>` | Acrescenta a saída no fim de um arquivo. |
| `<` | Lê a entrada de um arquivo. |

Então dir > LIST.TXT guarda a lista no arquivo LIST.TXT, e não aparece nada na tela.

Um comando que toma a tela inteira, como um editor, não pode entrar num pipe. Os sistemas Unix têm ferramentas do mesmo tipo, com nomes e regras próprios ([](jsc:text_tools)).

## find

O find mostra as linhas que têm o texto entre aspas duplas. Maiúscula e minúscula fazem diferença, a não ser que você coloque /I. Já o /V mostra as linhas que não têm o texto.

```command
id: jsc:command/mc_dos/find
```

## sort

O sort coloca as linhas em ordem comparando elas como texto, sem ligar para maiúscula e minúscula. O /R inverte a ordem. Ele lê de um pipe ou do arquivo que você indicar.

```command
id: jsc:command/mc_dos/sort
```

## more

O more mostra um arquivo uma tela de cada vez. É o que se chama de paginador: ele espera você entre uma tela e outra. As teclas são estas.

> [!DEFINE] Paginador
> Um programa que mostra um arquivo uma tela de cada vez e espera você mandar seguir.

Table: As teclas do more

| Tecla | O que faz |
| --- | --- |
| `Espaço` | Vai para a próxima tela. |
| `Page Down` | Vai para a próxima tela. |
| `b` | Volta uma tela. |
| `Page Up` | Volta uma tela. |
| Setas para cima e para baixo | Andam uma linha. |
| `/` | Procura o texto que você digitar, depois do Enter. |
| `n` | Vai para o próximo lugar em que o texto aparece. |
| `q` | Devolve o prompt. |

O more só faz as pausas com um arquivo que você indica. No fim de um pipe ele mostra tudo de uma vez, então para ler uma lista comprida aos poucos, grave ela num arquivo antes e abra esse arquivo com o more.

```command
id: jsc:command/mc_dos/more
```

## findstr, no Frames

O findstr procura várias palavras de uma vez, e em vários arquivos. findstr /I /N "iron gold" C:\\LOGS\\\*.txt mostra cada linha que tem iron ou gold, com o arquivo em que ela está e o número dela. O /C: na frente das aspas procura tudo o que está dentro delas como uma frase só, e o /M mostra só os nomes dos arquivos.

```command
id: jsc:command/frames/findstr
```

## Se algo der errado

> [!PROBLEM] O find não mostra nada.
> Nenhuma linha tem aquele texto. Sem o /I, maiúscula e minúscula fazem diferença, então confira isso também, e deixe o texto entre aspas duplas.

> [!PROBLEM] O sort não coloca os números em ordem.
> Ele compara as linhas como texto, então "10" vem antes de "9". O sort do DOS não tem opção para números.

> [!PROBLEM] A linha diz erro de sintaxe próximo ao token inesperado, e cita um símbolo ou newline.
> Falta um pedaço da linha: um comando de um dos lados da barra, ou o nome do arquivo depois de uma seta, como em > RESULT.TXT.

> [!PROBLEM] A linha diz que um comando toma o terminal inteiro, então não pode ser encadeado com pipe nem redirecionado.
> Esse comando desenha na tela toda. Rode ele sozinho numa linha.

> [!SEE] jsc:working_with_files, jsc:pipes_and_variables, jsc:text_tools
