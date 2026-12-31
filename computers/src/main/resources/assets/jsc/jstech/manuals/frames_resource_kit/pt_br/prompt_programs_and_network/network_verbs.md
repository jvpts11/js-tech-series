---
section: prompt_programs_and_network
order: 245
---
# Comandos de rede: net, iql, interac e ssh

Uma rede são os computadores ligados por cabos de dados, com um Mainframe que coordena todos ([](jsc:what_a_network_is)). Quatro comandos trabalham com ela pelo prompt. O net descreve a rede, o iql faz perguntas para ela, o interac mexe nos itens dela, e o ssh abre um shell em outro computador dela.

Para isso o computador precisa estar numa rede. Fora dela, o net responde "não está em uma rede", e os outros três o prompt nem conhece.

> [!DEFINE] Mainframe
> O computador que coordena uma rede. Cada rede tem um.

Table: Os comandos de rede

| Comando | As palavras depois dele, e o que ele faz |
| --- | --- |
| `net (network)` | Nenhuma. Resume a rede: o id, o nome, se tem um Mainframe, e quantos servidores, computadores e subframes existem nela. |
| `iql (operation, op, sql)` | Uma instrução. Roda uma instrução IQL na rede e mostra a resposta. |
| `interac` | Palavras, se quiser. Mexe nos itens da rede: acha, pega, devolve e crafta. |
| `ssh` | O nome de um computador. Abre um shell em outro computador da rede. |

## net

O net mostra as linhas rede, mainframe, servidores, computadores, subframes e tipos indexados. A linha do mainframe diz presente, ou FALTANDO quando não tem nenhum.

O net name mostra o nome da rede. No Mainframe, net name "Casa" dá um nome para ela, que as outras redes veem quando as duas são ligadas.

O net view lista os computadores da rede que estão ligados, cada um com duas barras invertidas antes do nome. Coloque um desses nomes depois, como em net view \\srv-web, e ele lista as pastas que aquele computador compartilha.

```command
id: jsc:command/mc_dos/net
```

## iql

O IQL é a linguagem da rede: uma frase diz o que você quer, e a rede faz. O iql roda uma instrução. Digite iql, um espaço e a instrução, como iql QUERY items ORDER BY qty DESC. Um QUERY mostra cada coisa que achou numa linha, até 64 linhas, e não muda nada. Se nada combina, ele diz nenhuma linha. Um SELECT tira os itens da rede e traz para você, então o iql SELECT 64 Cobblestone é para quando você quer o pedregulho. Uma mudança, como um INSERT, mostra em verde a resposta do motor.

Uma instrução que define uma visão, um procedimento ou um job é respondida como no IQL Server Management Studio ([](jsc:studio_overview)). Existe um livro inteiro que ensina a linguagem, e ele começa em [](jsc:iql).

```command
id: jsc:command/mc_dos/iql
```

## interac

O interac é o jeito mais rápido de chegar nos itens da rede pelo prompt. Ele acha o que a rede guarda, coloca um item na sua mão, devolve itens e crafta, sem você escrever IQL. Sozinho, ele toma a tela inteira, e o [[F10]] devolve o terminal. Com palavras, ele faz uma coisa só:

Table: O que digitar depois de interac

| Palavras | O que faz |
| --- | --- |
| `list stone` | Lista o que a rede guarda com stone no nome. |
| `get 42 cobblestone` | Coloca 42 cobblestone na sua mão, por meio deste computador. |
| `put hand` | Manda para a rede o que você está segurando. |
| `craft 16 chest` | Pede para a rede craftar 16 baús. |
| `where iron_ingot` | Diz em quais servidores ele está, e quanto tem em cada um. |
| `info iron_ingot` | Mostra quanto tem, do que ele é feito e em que ele é usado. |
| `ops` | Lista o que está em andamento. cancel com um id cancela uma delas. |

Duas opções mudam o que ele faz:

Table: Opções do interac

| Opção | O que faz |
| --- | --- |
| `/LOCAL` | Deixa neste computador o que o interac pega, e não na sua mão. |
| `/S:COUNT` | Ordena a lista pela quantidade. --sort name ordena pelo nome. |

O nome do item pode ser curto, como cobblestone, ou completo, como minecraft:cobblestone. Quando ele serve para mais de uma coisa, o interac mostra quais são e pede para você dizer qual. As Operações que fazem esse trabalho por trás estão em [](jsc:operations_catalogue).

```command
id: jsc:command/mc_dos/interac
```

## ssh

O ssh, o shell seguro, abre um shell em outro computador desta rede, para você digitar comandos lá sem precisar ir até ele.

1. Digite ssh sozinho. Ele lista os computadores da rede, com o endereço e o número do nó de cada um, e (offline) ao lado do que está desligado.
2. Digite ssh e um deles, pelo nome, pelo endereço ou pelo número.
3. Trabalhe lá como se estivesse no prompt dele. O próprio prompt mostra em qual computador você está.
4. Digite exit para voltar ([](jsc:shell_verbs)).

O outro computador pode ter outro sistema, e aí valem os comandos do sistema dele. Ele deixa você entrar, a não ser que a configuração remote dele esteja desligada ([](jsc:machine_verbs)).

Para um comando só, você nem precisa entrar. Escreva ele depois do nome, como em ssh srv-web dir: ele roda lá, a resposta aparece aqui, e você continua onde está. Se o comando tiver um > ou um | que é para o outro computador ler, coloque ele entre aspas.

```command
id: jsc:command/mc_dos/ssh
```

## scp

O scp copia arquivos de e para um computador que o ssh alcança. O arquivo do outro computador se escreve com o nome dele, dois-pontos e o caminho lá. scp SHOP.ASM srv-web: coloca o arquivo na pasta pessoal do srv-web, e scp srv-web:day.log . traz um de lá para cá. O -r leva uma pasta inteira. Se já existir um arquivo com o mesmo nome, ele escreve por cima.

```command
id: jsc:command/mc_dos/scp
```

## Se algo der errado

> [!PROBLEM] O net diz "não está em uma rede", ou o prompt não conhece iql, interac ou ssh.
> O computador precisa estar numa rede de dados: com um cabo de dados até um roteador ou até o Mainframe ([](jsc:data_cables)), ou com uma placa wireless no wi-fi dela ([](jsc:wireless)).

> [!PROBLEM] O iql diz sintaxe: e mais algumas palavras.
> A mensagem mostra a palavra em que ele se perdeu. Conserte essa palavra. A gramática está em [](jsc:iql).

> [!PROBLEM] O SELECT do iql diz nenhuma linha.
> Nada tem esse nome. Use interac list com um pedaço do nome para ver como ele se escreve.

> [!PROBLEM] ssh: nenhum outro computador alcançável nesta rede
> Este computador está sozinho na rede dele. Ligue outro a ela.

> [!PROBLEM] ssh: conectar ao host NOME: a máquina está desligada
> Ligue aquele computador primeiro.

> [!PROBLEM] ssh: connect to host NOME port 22: Conexão recusada
> Aquele computador não aceita shells remotos. No prompt dele, digite config remote on.

> [!PROBLEM] ssh: connect to host NOME port 22: Tempo de conexão esgotado
> Um firewall no caminho está barrando a conexão. Libere a porta 22 ([](jsc:firewalls)).

> [!SEE] jsc:what_a_network_is, jsc:first_network, jsc:iql, jsc:network_interactor
