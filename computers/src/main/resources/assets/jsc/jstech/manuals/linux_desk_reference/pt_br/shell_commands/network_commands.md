---
section: shell_commands
order: 258
---
# A rede pelo prompt

Estes comandos usam a rede de dados do seu computador: os cabos, os computadores e o armazenamento que eles juntam ([](jsc:what_a_network_is)). Com eles você vê o que a rede guarda, pega itens, pede um craft ou trabalha em outro computador, tudo de um terminal e sem área de trabalho. Todo sistema com prompt já vem com eles.

O computador precisa estar numa rede com o Mainframe ligado. O net diz se está, e o que a rede tem: os servidores, os computadores e quantos tipos de item ela guarda. Os outros três comandos desta página só existem enquanto o computador está numa rede; fora dela, o shell nem encontra eles.

```command
id: jsc:command/linux/net
```

## Os itens, com o interac

O interac mexe nos itens da rede, como a janela Rede faz na área de trabalho ([](jsc:network_interactor)). Sozinho, ele toma o terminal inteiro e mostra a rede em cinco abas: Rede, Servidores, Travados, Ops e Marcados. As setas andam pela lista, o [[Tab]] vai para a próxima aba, digitar procura um item, e o [[F10]] devolve o terminal. Já com palavras depois, ele faz uma coisa só e devolve o prompt.

A {{table}} mostra o que você mais vai usar.

Table: O que o interac faz

| Digite | O que acontece |
| --- | --- |
| `interac list oak` | Lista o que a rede guarda com oak no nome. |
| `interac get 42 cobblestone` | Coloca 42 pedregulhos na sua mão. |
| `interac put hand` | Guarda o que você está segurando. |
| `interac craft 8 chest` | Pede para a rede craftar 8 baús ([](jsc:asking_for_a_craft)). |
| `interac where diamond` | Diz quais servidores têm diamante, e quantos cada um tem. |
| `interac ops` | Lista o trabalho em andamento. interac cancel com o número para um deles. |

Escreva o item pelo nome dele em inglês: cobblestone, minecraft:cobblestone ou "oak log", entre aspas. Se o nome serve para mais de uma coisa, o interac mostra todas e pergunta qual você quer.

Duas opções vão no fim da linha:

Table: As opções do interac

| Opção | O que faz |
| --- | --- |
| `--to local` | Deixa o que você pegar neste computador, e não na sua mão. |
| `--sort name` | Ordena as linhas pelo nome. O normal é pela quantidade. |

```command
id: jsc:command/linux/interac
```

## As perguntas, com o iql

A rede responde a consultas em IQL, a linguagem dela ([](jsc:iql)). O comando iql roda a instrução que você digita depois dele e mostra a resposta, com até 64 linhas. Por exemplo, iql SELECT 64 Cobblestone traz 64 pedregulhos para este computador.

```command
id: jsc:command/linux/iql
```

## Outro computador, com o ssh

O ssh abre um shell em outro computador da rede: daí em diante, o que você digita roda lá. Sozinho, ele lista os computadores que consegue alcançar. Enquanto você está dentro, o prompt começa pelo nome do outro computador entre colchetes, e o exit fecha esse shell e traz você de volta ([](jsc:remote_access)).

Para um comando só, escreva ele depois do nome: ssh srv-web df -h roda o comando lá, mostra a resposta aqui e deixa você onde está. Com aspas em volta do comando, um > ou um | fica para o outro computador ler.

```command
id: jsc:command/linux/ssh
```

```command
id: jsc:command/linux/exit
```

## Arquivos de um computador para outro, com o scp

O scp copia arquivos pelo mesmo caminho do ssh. O arquivo do outro computador se escreve com o nome dele, dois-pontos e o caminho lá: scp shop.asm srv-web: coloca o arquivo na pasta pessoal do srv-web, e scp srv-web:/var/log/syslog . traz um de lá para cá. O -r leva uma pasta inteira. Se já existir um arquivo com o mesmo nome, ele escreve por cima. Ele também alcança um computador de uma rede federada, pelo nome completo, quando aquela rede deixa a sua entrar.

```command
id: jsc:command/linux/scp
```

## Se algo der errado

> [!PROBLEM] O net diz que o computador não está em uma rede.
> Ligue o computador na rede com um cabo de dados ([](jsc:data_cables)) ou pelo Wi-Fi ([](jsc:wireless)).

> [!PROBLEM] O shell não encontra o interac, o iql nem o ssh.
> O computador não está em rede nenhuma. Digite net para ter certeza, e veja o cabo dele.

> [!PROBLEM] O iql diz "sintaxe", seguido de uma mensagem.
> A mensagem diz o que está errado na instrução. Compare com as páginas de IQL ([](jsc:iql)).

> [!PROBLEM] O interac diz que nada aqui se chama pelo nome que você digitou.
> A rede não tem nada com esse nome. Digite interac list e um pedaço do nome.

> [!PROBLEM] O ssh diz "nenhum outro computador alcançável nesta rede".
> Ligue o outro computador, e veja se ele está na mesma rede.

> [!SEE] jsc:internet_commands, jsc:wifi_commands, jsc:remote_access
