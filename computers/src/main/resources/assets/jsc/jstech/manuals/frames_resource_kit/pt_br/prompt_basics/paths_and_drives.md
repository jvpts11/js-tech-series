---
section: prompt_basics
order: 234
---
# Caminhos, unidades e as opções dos comandos

Quase todo comando precisa saber de qual arquivo ou pasta você está falando, e é o caminho que diz isso. Um caminho é o endereço de um arquivo ou de uma pasta: os nomes das pastas separados por barras invertidas, começando pela letra da unidade, como em C:\\DOS\\README.TXT. O que cada letra quer dizer está em [o prompt, as unidades e os caminhos](jsc:dos_prompt); aqui você vê as formas que o prompt entende, no MC-DOS e em todo Frames.

> [!DEFINE] Pasta
> Um lugar com nome dentro de um disco, que guarda arquivos e outras pastas.

> [!DEFINE] Unidade
> Um disco que o computador consegue ler, chamado por uma letra. C: é o disco do sistema.

Leia um caminho da esquerda para a direita. Quando ele não diz a unidade, começa na pasta em que você está: em C:\\WORK, o nome NOTES.TXT quer dizer C:\\WORK\\NOTES.TXT.

A {{table}} mostra as formas de um caminho.

Table: Formas de um caminho

| Forma | O que quer dizer |
| --- | --- |
| `..` | Sobe uma pasta. |
| `\DOS` | Começa na raiz da unidade atual, que é a pasta do topo, e não na pasta em que você está. |
| `D:\WORK` | Começa na raiz da unidade D:, não importa a pasta em que você estava. |
| `D:` | Vai para a raiz da unidade D:, e não para a última pasta que você usou lá. |
| `.` | É ignorado, então não muda nada no caminho. |

O prompt mostra onde você está: a pasta atual e um sinal de maior. No topo da unidade C: aparece C:\\>. Depois de digitar cd C:\\DOS, aparece C:\\DOS>.

## Trocando de unidade

Digite a letra da unidade e dois-pontos, mais nada, e o prompt vai para ela. D: leva para a unidade D:, por exemplo. Você pode usar os discos que estão no computador e as unidades ligadas a ele ([](jsc:drives)).

```session
{"lines": [{"prompt": "C:\\DOS> ", "text": "cd", "typed": true}, {"text": "C:\\DOS"}], "look": "jsc:guide/terminal/dos", "title": "MC-DOS"}
```

Sozinho, o cd mostra a pasta em que você está, como C:\\DOS.

## As opções

Uma opção muda o que o comando faz. Cada comando tem o seu jeito de receber as dele, como o /y, e só lê as que são dele mesmo; o shell não conhece nenhuma.

> [!DEFINE] Opção
> Uma palavra depois do nome do comando que muda o que ele faz, escrita do jeito que aquele comando pede.

A {{table}} mostra as opções da família DOS.

Table: Opções da família DOS

| Opção | Comando, e o que ela faz |
| --- | --- |
| `/y` | format: confirma que você quer mesmo apagar a unidade. copy, move e xcopy: gravam por cima de um arquivo com aquele nome, sem perguntar. |
| `/s` | rmdir: remove a pasta com tudo que está dentro dela. dir e xcopy: levam em conta as pastas de dentro. |
| `/PID` | taskkill: diz qual tarefa parar, pelo número. |
| `/IM` | taskkill: diz qual tarefa parar, pelo nome. |
| `/EVERY:` | at: roda a tarefa só nos dias que vêm depois dela. |
| `/DELETE` | at: tira uma tarefa da lista. |
| `/I` | find: não liga para maiúscula e minúscula. |
| `/V` | find: mostra as linhas que não têm o texto. |
| `/R` | sort: inverte a ordem das linhas. |
| `/LOCAL` | interac: deixa o que ele pega neste computador, e não nas suas mãos. |
| `/S:COUNT` | interac: ordena a lista pela quantidade. |

## Pedindo ajuda

Table: Dois jeitos de pedir ajuda

| Forma | Onde funciona |
| --- | --- |
| `--help` | Depois do nome do comando, em qualquer família: MC-DOS, MC-NET, Frames e os sistemas Unix. |
| `/?` | Depois do nome do comando, só na família DOS: o MC-DOS e as edições do Frames. |

As duas mostram ali no prompt a página do comando, que é a mesma do help <comando>. Ela também está neste livro, nas páginas de comandos.

## Aspas, nomes e asteriscos

O que está entre aspas duplas vale como uma palavra só. Um arquivo com espaço no nome vai entre aspas, então type "lista de compras.txt" mostra esse arquivo. O find recebe o texto do mesmo jeito: find "oak log" procura a frase inteira.

Na família DOS, um nome entre sinais de porcentagem, como %USERNAME%, é trocado pelo valor dele antes de o comando rodar. Para dar valor a um nome, use o set ([](jsc:shell_verbs)). A {{table}} mostra os que já vêm com um.

Table: Os nomes que já vêm com valor

| Nome | O que ele vale |
| --- | --- |
| `COMPUTERNAME` | O hostname do computador. |
| `USERNAME` | Quem você é, que é sempre player. |
| `CD` | A pasta em que você está. |
| `ERRORLEVEL` | O número com que o último comando terminou: 0 quando deu certo. |
| `PATH` | As pastas em que o prompt procura um programa. |
| `OS` | O sistema. |
| `TEMP`, `WINDIR` | No Frames, uma pasta para arquivos de passagem e a pasta do sistema. |
| `USERPROFILE`, `PROGRAMFILES` | Do Frames XP em diante, a sua pasta e a pasta dos programas. |

Do Frames XP em diante, cd %USERPROFILE% leva você para a sua pasta. No Megashell, um til faz o mesmo: cd ~.

Um asterisco (\*) vale por quaisquer letras, e um ponto de interrogação por uma só. O dir, o copy e o move entendem os dois: dir \*.txt lista os arquivos de texto da pasta. O del trabalha com um arquivo por vez, então del \*.txt não apaga nada.

## Uma palavra que não é comando

Se a palavra que você digitou não é um comando, o shell procura um arquivo com esse nome que ele consiga rodar: primeiro um arquivo em lotes (.bat ou .cmd) na pasta em que você está, depois um programa que você construiu, ali ou nas pastas do PATH. O PATH é a lista das pastas em que ele procura, separadas por ponto e vírgula. No MC-DOS ela vem da linha PATH do C:\\AUTOEXEC.BAT, e sem essa linha vale C:\\DOS. No Frames ela começa vazia, até você dar um valor, como em set PATH=C:\\TOOLS.

## Se algo der errado

> [!PROBLEM] O sistema não pode encontrar o caminho especificado.
> Confira o nome da pasta com o dir. E lembre que a letra da unidade sozinha, como C:, leva para a raiz dela, e não para a pasta em que você estava.

> [!PROBLEM] O sistema não pode encontrar o arquivo especificado.
> O arquivo não está na pasta em que você está. Digite o caminho completo, como C:\\DOS\\NAME, ou vá antes até a pasta dele com o cd.

> [!PROBLEM] MYFILE.TXT: arquivo não encontrado
> O nome está errado, ou o arquivo está em outra pasta. Confira com o dir, e coloque o nome entre aspas se ele tem espaço.

> [!PROBLEM] D:\\ O sistema não pode encontrar a unidade especificada.
> Não tem nenhuma unidade D: neste computador. Use uma que ele tenha, ou ligue uma a ele ([](jsc:drives)).

> [!PROBLEM] D:\\ O dispositivo não está pronto.
> A unidade está vazia. Coloque um disco nela e tente de novo.

> [!PROBLEM] Um comando com /? no MC-NET ou num sistema Unix não mostra a ajuda.
> Nesses sistemas, digite --help depois do nome do comando.

> [!SEE] jsc:dos_prompt, jsc:working_with_files, jsc:finding_a_command
