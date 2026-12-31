---
section: shell_commands
order: 251
---
# Trabalhando com arquivos e pastas

Quase tudo o que você faz num sistema Unix passa por arquivos e pastas: listar, ir de uma para outra, ler, copiar, renomear e apagar. Todo sistema Unix já vem com estes comandos, sem instalar nada, e eles funcionam no disco do sistema e em qualquer disco que esteja numa unidade ([](jsc:file_tree)).

A maioria não diz nada quando dá certo, e esse silêncio é a resposta boa. Já quando falta alguma coisa, o comando mostra como ele se digita. Aqui o cat ficou sem o nome do arquivo:

```session
{"lines": [{"prompt": "player@ubuntu:~$ ", "text": "cat", "typed": true}, {"text": "usage: cat <file>"}], "look": "jsc:guide/terminal/bash", "title": "Ubuntu"}
```

Para experimentar, faça um arquivo pequeno seu:

1. Digite write notes.txt seguido do texto que você quer no arquivo.
2. Digite cat notes.txt para ler o arquivo de volta.
3. Digite ls para ver ele na pasta.

Para um texto de mais de uma linha, use um editor ([](jsc:editors_overview)).

## Os comandos

Na listagem do ls, o nome de uma pasta termina com uma barra, então dá para separar pasta de arquivo só de olhar. Já o ls -l coloca cada um numa linha, com o tamanho.

```command
id: jsc:command/linux/ls
```

```command
id: jsc:command/linux/cd
```

```command
id: jsc:command/linux/pwd
```

```command
id: jsc:command/linux/cat
```

```command
id: jsc:command/linux/mkdir
```

```command
id: jsc:command/linux/touch
```

```command
id: jsc:command/linux/write
```

O mkdir cria uma pasta, dentro de outra que já existe. Com -p ele cria também todas as que faltam no caminho: mkdir -p notes/2026/june.

O cp copia um arquivo, e o mv move ou renomeia. Se o último nome é o de uma pasta, o arquivo vai para dentro dela com o nome que já tem, e aí dá para indicar vários arquivos de uma vez: cp a.txt b.txt notes. Para copiar uma pasta inteira use -r, que leva junto tudo o que está nela: cp -r notes old_notes.

Os dois gravam por cima de um arquivo que já existe, sem avisar. Olhe com ls antes de repetir um nome, ou use -n, que deixa como está o arquivo que já existe.

```command
id: jsc:command/linux/cp
```

```command
id: jsc:command/linux/mv
```

O rm apaga arquivos de vez: eles não passam pela lixeira da área de trabalho. Com -i ele pergunta antes de cada um. O rmdir remove uma pasta, desde que ela esteja vazia, e o rm -r remove a pasta com tudo o que está nela.

```command
id: jsc:command/linux/rm
```

```command
id: jsc:command/linux/rmdir
```

O run executa um arquivo .iql, que é uma lista de instruções para a rede ([](jsc:iql)). O du diz quanto espaço os arquivos desta pasta ocupam, e o df, o quanto cada unidade está cheia.

```command
id: jsc:command/linux/run
```

```command
id: jsc:command/linux/du
```

```command
id: jsc:command/linux/df
```

## Formatando uma partição no Linux

O mkfs.ext4 cria um sistema de arquivos novo e vazio numa partição, como /dev/sdb1, a primeira do segundo disco. Digite lsblk antes, para ver as partições que existem ([](jsc:disk_commands)).

```command
id: jsc:command/linux/mkfs.ext4
```

> [!WARNING] O mkfs.ext4 apaga a partição inteira. Tudo o que está nela se perde, e não tem como desfazer.

## Pacotes de arquivos e revisões

O 67ark junta vários arquivos num só e depois tira eles de lá, com as mesmas letras do 7-Zip: 67ark a empacota, 67ark x tira e 67ark l lista ([](jsc:archiver)). O Knot guarda as revisões de um arquivo num KnotHub, como o git faz: knot push manda um arquivo com uma mensagem, knot pull grava ele de volta e knot log lista as revisões ([](jsc:knot_and_knothub)). Os dois são programas que você precisa instalar antes, pelo disco deles ou pelo nome, a partir do Mirror ([](jsc:programs)).

```command
id: jsc:command/linux/67ark
```

```command
id: jsc:command/linux/knot
```

## Se algo der errado

> [!PROBLEM] O comando responde com uma linha que começa com "uso".
> Faltou um nome. A própria linha mostra o que vem depois dele: em uso: cat <arquivo>, falta o nome de um arquivo.

> [!PROBLEM] A resposta termina em "Arquivo ou diretório inexistente".
> Não existe nada com esse nome na pasta em que você está. Digite ls para ver os nomes, ou pwd para ver a pasta. Se você estava criando um arquivo ou uma pasta, falta a pasta em que ele ficaria: crie ela antes, com mkdir.

> [!PROBLEM] A resposta termina em "Não há espaço disponível no dispositivo".
> O disco encheu. Digite df para ver o quanto cada um está cheio, e apague arquivos ou leve alguns para outra unidade.

> [!PROBLEM] O cp diz "-r não foi dado; pulando o diretório".
> O nome que você deu é o de uma pasta. Digite cp -r para copiar a pasta com tudo o que está nela.

> [!PROBLEM] A resposta termina em "É um diretório".
> O rm só apaga arquivos, a não ser que você use -r, e o cat só lê arquivos.

> [!PROBLEM] A resposta do rmdir termina em "Diretório não vazio".
> Apague antes os arquivos que estão nela, ou leve eles para outro lugar. O rm -r apaga a pasta e os arquivos juntos.

> [!PROBLEM] O mkfs.ext4 diz que o arquivo que você indicou não existe.
> Indique uma partição, e não um disco, como /dev/sdb1. O lsblk mostra todas.

> [!SEE] jsc:file_tree, jsc:text_tools
