---
section: sigma_start
order: 409
---
# Rodando programas

Com a listagem pronta, dá para rodar o programa de dois jeitos: com o comando sigma, ou digitando o nome dele. O comando sigma vem com o Sigma Runtime ([](jsc:sigma_installing)). Ele inicia o programa, mostra a lista do que está rodando e deixa você parar o que quiser.

A {{table}} mostra o comando sigma.

Table: O comando sigma

| Comando | O que faz |
| --- | --- |
| `sigma run <file> [--heap <n>M] [arguments]` | Inicia um programa. A palavra start faz a mesma coisa. |
| `sigma run [folder] [--heap <n>M] [-- arguments]` | Compila todos os arquivos-fonte de uma pasta como um programa só e inicia ele. Sem nome nenhum, vale a pasta em que você está. |
| `sigma build <source> [--isa <isa>[,<isa>...]]` | Compila um programa para um conjunto de instruções, ou para vários de uma vez ([](jsc:sigma_compile)). |
| `sigma stop <id>` | Para um programa que está rodando. A palavra kill faz a mesma coisa. |
| `sigma log <id>` | Mostra as últimas linhas que um programa rodando escreveu, até 200. |
| `sigma ps` | Lista os programas que estão rodando. A palavra list faz a mesma coisa, e digitar só sigma também. |

## Rodando um programa

1. Compile o arquivo-fonte, ou tenha uma listagem pronta.
2. Digite sigma run hello.asm e aperte [[Enter]]. O que o programa escrever aparece embaixo da sua linha.
3. Se ele continuar rodando, digite sigma ps para ver ele na lista.
4. Para parar, digite sigma stop 3, trocando o 3 pelo id que está na lista.

Um programa que começa em um Main, ou no main do Sigma, fica com o terminal até acabar: tudo que você digita vai para ele, e o prompt só volta quando ele termina. Se ele não terminar nunca, aperte [[Ctrl]]+[[C]] para parar. Já um programa feito para ficar rodando vai para o segundo plano e devolve o prompt na hora ([](jsc:sigma_entry_points)).

Table: Os arquivos que o sigma run aceita

| Final do arquivo | O que acontece |
| --- | --- |
| `.asm` | É uma listagem, e o runtime inicia ela. |
| `.sgs or .sg` | É um arquivo-fonte: o runtime compila primeiro e depois roda. |
| Qualquer outro | É recusado: "hello.txt não é um programa Σ#". |

Quando você manda rodar um arquivo-fonte, o runtime compila ele antes, para o processador deste computador e na versão mais nova da linguagem. Nenhuma listagem é gravada, e as configurações do projeto não valem para essa compilação.

## Um programa em vários arquivos

Um arquivo-fonte é compilado sozinho, então um que usa uma classe de outro arquivo não compila por conta própria, e o runtime avisa. Entre na pasta do programa e digite sigma run, sem mais nada: todos os arquivos-fonte dela são compilados juntos, e o programa começa. Se você está em outro lugar, dê o nome da pasta, como em sigma run game. Como dividir um programa em arquivos está em [](jsc:sigma_namespaces_using).

Para passar argumentos a um programa iniciado assim, escreva eles depois de dois traços: sigma run -- hard night.

## Rodando um programa pelo nome

O computador também roda um programa quando você digita o nome dele, sem runtime e sem o comando sigma. É assim que um Vintage roda o que o scc compilou, e é assim que qualquer computador roda um programa feito com o sigma build ou com o Virtual Studio.

Table: Rodando o hello pelo nome

| Sistema | O que digitar |
| --- | --- |
| MC-DOS, MC-NET e Frames | `hello`, para o hello.exe ou o hello.asm da pasta em que você está |
| Linux, os BSDs e os outros sistemas Unix | `./hello`, para o hello ou o hello.asm da pasta em que você está |
| Quince | `./hello`, para o hello.app ou o hello.asm da pasta em que você está |

As palavras depois do nome são os argumentos do programa. E a memória é sempre a padrão, porque só o sigma run aceita --heap.

## O que é conferido antes de começar

Antes de uma listagem começar, o computador confere três coisas. A primeira é se ela serve para o conjunto de instruções dele, ou se ele tem um tradutor para ela, que roda o programa mais devagar ([](jsc:processors)). A segunda é a versão de assembly da listagem, que é recusada se for antiga ou nova demais. E a terceira é se a memória do programa cabe na memória livre do computador.

Todo programa rodando tem a própria memória, chamada de heap. Ela é medida em megabytes, e você escolhe o tamanho com --heap.

> [!DEFINE] heap
> A memória que um programa recebe enquanto roda, medida em megabytes.

```table
{"caption": "O heap", "heads": ["Configuração", "Valor"], "rows": [[{"words": "Padrão"}, {"amount": 1, "unit": "MB"}], [{"words": "O maior possível"}, {"words": "64 MB. Se você pedir mais, ele fica em 64 MB, sem avisar."}], [{"words": "Como escrever"}, {"words": "Tanto faz --heap 16M, --heap 16MB ou --heap 16: são sempre 16 megabytes."}]]}
```

Um valor que não é número conta como zero, e zero dá o padrão. Se --heap for a última palavra da linha, ele não é uma configuração: vai para o programa como mais um argumento.

Da era Transition em diante, cada programa rodando ocupa ainda alguns megabytes do computador além do heap: 2 MB em um Transition, 4 MB em um Standard e 8 MB em um Advanced.

Tudo o que vem depois do arquivo, tirando --heap e o número dele, vai para o programa, que lê essas palavras com Program.Args ([](jsc:programs_and_processes)). Da versão 2 em diante, um programa em Sigma# também pode receber elas no Main, em um array de strings.

## A lista do que está rodando

A {{table}} explica o que o sigma ps mostra.

Table: O que o sigma ps mostra

| Coluna | O que mostra |
| --- | --- |
| id | O número que você passa para o sigma stop. |
| nome | O nome que o programa se deu, ou o do arquivo dele, cortado em 20 caracteres. Se foi cortado, termina com um ~. |
| estado | running (rodando), parked (esperando por algo fora dele), finished (terminou), halted (parou por causa de um erro) ou input (esperando você digitar). |
| memória | Quanto o programa está usando do heap que recebeu, em KB, ou em bytes quando é menos de 1.024. |

Quando nada está rodando, a lista diz isso. A resposta é esta:

```session
{"lines": [{"prompt": "player@pc:~$ ", "text": "sigma ps", "typed": true}, {"text": "no Σ# programs are running"}], "look": "jsc:guide/terminal/bash", "title": "Ubuntu"}
```

Ao parar um programa, a resposta traz o id dele, como em "parado 3". Se esse id não estiver rodando, a resposta é "sigma: nada está em execução como 3".

A página completa do comando sigma vem a seguir.

```command
id: jsc:command/linux/sigma
```

## Se algo der errado

> [!PROBLEM] Aparece "hello.asm: 16 MB não cabem em 8 MB de memória livre".
> Diminua o valor de --heap, pare outro programa com sigma stop, ou libere memória no computador.

> [!PROBLEM] Aparece "compilado para x86; esta máquina é IA-16".
> Escreva o programa em Sigma e compile com o scc, ou rode a listagem em um computador Legacy ou mais novo.

> [!PROBLEM] Uma mensagem fala da versão de assembly da listagem e da versão que este runtime lê.
> Compile o arquivo-fonte de novo, com o compilador que está instalado.

> [!PROBLEM] Aparece "hello.txt não é um programa Σ#".
> Rode um arquivo que termine em .asm, .sgs ou .sg.

> [!PROBLEM] O sigma run hello.sgs responde com um erro do compilador, e diz quantos outros existem.
> O arquivo-fonte não compila. Compile ele com o sgsc ou o scc para ver todos os erros, e corrija cada um.

> [!PROBLEM] O prompt não encontra o programa, mesmo com o arquivo lá.
> Em um sistema Unix, coloque ./ antes do nome. Em qualquer sistema, entre primeiro na pasta do programa com cd.

> [!SEE] jsc:sigma_running, jsc:sigma_compile
