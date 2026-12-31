---
section: prompt_files
order: 236
---
# Trabalhando com arquivos e pastas

Quase tudo que se faz com arquivos no prompt é isto: listar, passear pelas pastas, copiar, renomear e apagar. Cada comando recebe as palavras na ordem que a tabela mostra, e cada um tem a página dele mais abaixo. Para falar de um arquivo de outra pasta ou de outra unidade, veja como em [](jsc:paths_and_drives).

Estes comandos precisam de uma máquina com sistema de arquivos, e funcionam no MC-DOS e em todo Frames. O MC-NET não tem pastas, e os comandos de arquivo dele são outros.

> [!DEFINE] Extensão
> As letras depois do último ponto do nome de um arquivo. É por elas que o sistema sabe de que tipo ele é.

> [!DEFINE] Somente leitura
> Um arquivo que você pode ler, mas não pode mudar nem apagar.

A {{table}} mostra os comandos de arquivo.

Table: Os comandos de arquivo

| Comando | As palavras depois dele, e o que ele faz |
| --- | --- |
| `dir` | Uma pasta, se quiser. Lista os arquivos e as pastas que estão nela. |
| `cd (chdir)` | Uma pasta, se quiser. Mostra a pasta em que você está, ou vai para a que você indicar. |
| `type` | O nome de um arquivo. Mostra as linhas dele. |
| `write (save)` | O nome de um arquivo e depois o texto. Cria o arquivo com esse texto, ou grava por cima dele. |
| `del (erase)` | O nome de um arquivo. Apaga um arquivo. |
| `copy` | A origem e depois o destino. Copia um arquivo, ou uma pasta inteira dentro da mesma unidade. |
| `move` | A origem e depois uma pasta. Move um arquivo ou uma pasta inteira para lá. |
| `ren (rename)` | O nome de um arquivo e depois o nome novo. Troca o nome sem tirar o arquivo do lugar. |
| `mkdir (md)` | O nome de uma pasta. Cria a pasta. |
| `rmdir (rd)` | O nome de uma pasta. Remove a pasta, se estiver vazia; com /s, ela e tudo que tem dentro. |
| `tree` | Nenhuma. Desenha as pastas que estão dentro da pasta atual. |
| `run` | O nome de um arquivo .iql. Roda o arquivo como instruções IQL, a linguagem de consulta da rede. |

Para pegar o jeito, comece no topo do disco e:

1. Digite mkdir WORK, e depois cd WORK. O prompt agora mostra C:\\WORK>.
2. Digite write NOTES.TXT comprar mais discos. Ele responde "gravado NOTES.TXT".
3. Digite dir, e o arquivo está na lista. Digite type NOTES.TXT para ler ele.
4. Digite copy NOTES.TXT C:\\ para colocar uma cópia no topo do disco.
5. Digite del NOTES.TXT, depois cd .. e rmdir WORK para limpar tudo.

Em todos eles, um nome com espaço vai entre aspas duplas.

## Listando

O dir lista a pasta que você indicar, ou a pasta em que você está. Cada linha mostra quando aquilo foi gravado pela última vez, o tamanho e o nome. Uma pasta tem <DIR> no lugar do tamanho, e um arquivo somente leitura tem [RO] depois do nome. A última linha conta os arquivos e as pastas e dá o tamanho total em mB, que é um milésimo do espaço de um item. Uma pasta vazia responde Arquivo Não Encontrado. Com um asterisco, o dir lista só o que combina: dir \*.txt.

A {{table}} mostra as opções que mudam a lista. Elas vão antes ou depois da pasta, e dá para usar várias juntas: dir /S /B \*.txt.

Table: As opções do dir

| Opção | O que faz |
| --- | --- |
| `/S` | Lista também as pastas de dentro, uma depois da outra. |
| `/B` | Mostra os nomes e mais nada. |
| `/W` | Mostra os nomes lado a lado. |
| `/P` | Para a cada tela, até você apertar uma tecla. |
| `/A:D` | Lista só as pastas. Com /A:-D, só os arquivos. |
| `/O:N` | Coloca a lista em ordem de nome. S é para o tamanho, D para a data, E para a extensão e G para as pastas primeiro; um traço antes da letra inverte a ordem. |

```command
id: jsc:command/mc_dos/dir
```

O cd sozinho mostra a pasta em que você está, e com uma pasta ele vai para ela. Só a letra de uma unidade leva para a raiz dela ([](jsc:paths_and_drives)).

```command
id: jsc:command/mc_dos/cd
```

O tree desenha as pastas que estão dentro da atual, um nível abaixo. Se não tem nenhuma, ele diz "Não existem subpastas".

```command
id: jsc:command/mc_dos/tree
```

## Lendo e escrevendo

O type mostra um arquivo linha por linha. Se o arquivo está vazio, aparece "(arquivo vazio)". Um arquivo .dat ele recusa, porque aquilo é só um jeito de ver os itens de um disco. Para um arquivo comprido, o more para a cada tela ([](jsc:dos_text_tools)).

```command
id: jsc:command/mc_dos/type
```

O write recebe o nome do arquivo e grava como texto tudo que vem depois, numa linha só. Quem decide o tipo do arquivo é a extensão, e uma que o sistema não conhece fica como texto. Os tipos que os próprios programas gravam, como log, craft e dat, não podem ser escritos à mão. Quando dá certo, ele diz "gravado" e o nome do arquivo. Para um texto maior, use um editor ([](jsc:prompt_editors_and_sigma)).

```command
id: jsc:command/mc_dos/write
```

## Apagando, copiando e movendo

O del apaga um arquivo e diz "excluído" e o nome dele. No prompt não existe lixeira. Um arquivo .dat não pode ser apagado. Já os arquivos do próprio sistema podem: em C:\\Frames e C:\\DOS está o que o computador usa para iniciar, então não mexa ali.

```command
id: jsc:command/mc_dos/del
```

O copy copia um arquivo, ou uma pasta inteira dentro da mesma unidade. Se o destino é uma pasta, a cópia vai para dentro dela com o mesmo nome. Um asterisco copia todos os arquivos que combinam: copy \*.txt C:\\NOTES. De uma unidade para outra ele só copia arquivos, e quando dá certo diz "1 arquivo(s) copiado(s)." Se já existe um arquivo com aquele nome, o copy e o move perguntam "Substituir NOME? (Sim/Não/Todos)" antes de gravar por cima, e um /Y no fim da linha já responde que sim. Um arquivo que outro computador compartilha pode ser copiado pelo nome de rede dele, mas não movido ([](jsc:shared_folders)).

```command
id: jsc:command/mc_dos/copy
```

O move recebe as mesmas palavras do copy. Ele move um arquivo ou uma pasta inteira para outra pasta, e entre unidades também só move arquivos. Quando dá certo, diz "1 arquivo(s) movido(s)."

```command
id: jsc:command/mc_dos/move
```

O ren troca um nome, e não diz nada quando dá certo. Ele não tira o arquivo do lugar; para isso, use o move.

```command
id: jsc:command/mc_dos/ren
```

## Pastas

O mkdir cria uma pasta, e também não diz nada quando dá certo. Algumas unidades são planas e não têm pastas, e nelas o mkdir se recusa.

```command
id: jsc:command/mc_dos/mkdir
```

O rmdir remove uma pasta, mas só se ela estiver vazia. Já o rmdir /s remove a pasta com todos os arquivos e pastas de dentro, e não pergunta nada, então olhe o que tem lá com o dir antes.

```command
id: jsc:command/mc_dos/rmdir
```

## Rodando um arquivo IQL

O run roda um arquivo .iql, como se você tivesse digitado as instruções dele com o iql ([](jsc:network_verbs)). Só serve para arquivos .iql. O resultado aparece em verde quando dá certo e em vermelho quando não dá. Isso é no MC-DOS: na janela de um Frames, o run abre programas ([](jsc:programs_by_name)), então lá abra o arquivo no IQL Server Management Studio ([](jsc:studio_overview)).

```command
id: jsc:command/mc_dos/run
```

## Pacotes e revisões

O 67ark junta arquivos num pacote só e depois tira eles de lá, com as mesmas letras do 7-Zip: 67ark a empacota, 67ark x tira e 67ark l lista ([](jsc:archiver)). O Knot guarda as revisões de um arquivo num KnotHub: knot push envia o arquivo com uma mensagem, knot pull traz ele de volta e knot log mostra as revisões ([](jsc:knot_and_knothub)). Os dois são programas que você instala antes ([](jsc:software_verbs)).

```command
id: jsc:command/mc_dos/67ark
```

```command
id: jsc:command/mc_dos/knot
```

## Pastas inteiras, no Frames

O xcopy copia os arquivos de uma pasta para outra, e cria a outra se ela não existir. Com /S ele leva também as pastas de dentro, até de uma unidade para outra, onde o copy só levaria arquivos. xcopy C:\\WORK D:\\WORK /S guarda uma segunda cópia de um projeto inteiro. Se já existir um arquivo com o mesmo nome, ele pergunta antes; o /Y responde sim para todos.

```command
id: jsc:command/frames/xcopy
```

O robocopy faz a mesma coisa, do Frames 7 em diante, e troca o que já está lá sem você precisar pedir.

```command
id: jsc:command/frames/robocopy
```

## Se algo der errado

> [!PROBLEM] NOME: arquivos .dat são somente leitura (use o Interator de Rede para acessar itens)
> Um arquivo .dat é só um jeito de ver os itens do disco. Para mexer nos itens, use o interac ([](jsc:network_verbs)).

> [!PROBLEM] NOME: arquivos .log não podem ser editados
> Quem escreve esse tipo de arquivo são os programas. O log da rede tem uma página própria: [](jsc:cancelling_and_the_log).

> [!PROBLEM] NOME: arquivos .craft não podem ser editados
> Um padrão é feito no Estúdio de Patterns, e não à mão ([](jsc:pattern_studio)).

> [!PROBLEM] NOME: não há espaço livre suficiente no disco
> Apague um arquivo que você não usa mais, ou use um disco maior.

> [!PROBLEM] O diretório não está vazio.
> Apague primeiro os arquivos da pasta, ou digite rmdir /s para remover ela com todos eles.

> [!PROBLEM] Diretórios não são suportados nesta unidade.
> Essa unidade é plana e não tem pastas. Crie a pasta em outra.

> [!PROBLEM] O arquivo não pode ser copiado para ele mesmo.
> Os dois nomes da linha são o mesmo arquivo. Dê à cópia outro nome, ou outra pasta.

> [!PROBLEM] NOME: o destino é somente leitura
> Copie ou mova o arquivo para uma pasta em que você possa gravar.

> [!SEE] jsc:paths_and_drives, jsc:dos_text_tools, jsc:storage
