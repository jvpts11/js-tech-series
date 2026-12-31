---
section: shell_software
order: 262
---
# O Neural Manager, o Slurry e o passwd no prompt

Três tipos de máquina grande podem ser comandados de um terminal: as que rodam a inteligência artificial da sua rede, um supercomputador e um computador quântico. Cada uma tem um programa que você instala antes, pelo nome, a partir do Mirror, ou pelo disco dele ([](jsc:software_commands)). O último comando daqui, o passwd, serve para um servidor que você divide com outras pessoas, e já vem com o sistema.

## O Neural Manager

Digite `neuralmgr` no prompt, e o Neural Manager toma a tela inteira ([](jsc:neural_manager)). Os modelos da sua rede aparecem numa caixa, cada um com o que ele usa de base, o que sabe, o tamanho e onde está carregado; embaixo ficam os treinos, as máquinas e o log. As setas passam pelos modelos. [[F4]], [[F5]] e [[F6]] começam uma linha de TRAIN, de SAMPLE ou de INFER, que você completa e envia com [[Enter]], e [[F10]] devolve o terminal.

```command
id: jsc:command/linux/neuralmgr
```

## Os trabalhos de um supercomputador

Numa rede com supercomputador, o Slurry recebe os trabalhos pelo seu prompt ([](jsc:slurry)). Para isso, o computador em que você digita precisa ter Linux e o pacote slurry. O `sbatch` manda um trabalho, como sbatch weather, que pede uma previsão do tempo; o `squeue` lista a fila; e o `scancel` com o número de um trabalho cancela ele.

```command
id: jsc:command/linux/sbatch
```

```command
id: jsc:command/linux/squeue
```

```command
id: jsc:command/linux/scancel
```

## A senha de um servidor

Num servidor, `passwd --admin` com uma senha define a senha que um Gerenciador de Cluster precisa dar para gerenciar ele, e `passwd --admin` sozinho tira ela ([](jsc:server_groups)). Digitado sem nada, o passwd diz se o servidor tem senha. Sem uma, qualquer um da rede pode gerenciar o servidor.

```command
id: jsc:command/linux/passwd
```

## Computadores quânticos

Num computador da era Exa com o Quizkit instalado, `quizkit backends` lista os computadores quânticos da sua rede, `quizkit jobs` diz em que eles estão trabalhando, e `quizkit shor` com o endereço de uma carteira procura a chave dela ([](jsc:quizkit)).

```command
id: jsc:command/linux/quizkit
```

## Se algo der errado

> [!PROBLEM] O shell não encontra um destes comandos.
> O programa dele não está instalado aqui, ou não roda neste computador: o sbatch e os companheiros dele pedem Linux, e o quizkit, um computador da Exa.

> [!PROBLEM] O sbatch diz que o envio do trabalho falhou.
> O resto da linha diz por quê: de quantos servidores o trabalho precisa e quantos o supercomputador tem, ou um modelo ou dataset que não existe. Ligue mais servidores ou peça menos, e veja a fila com o squeue.

> [!PROBLEM] O passwd diz que só um servidor tem senha de administrador para definir.
> Você digitou num computador que não é servidor. Entre antes no prompt do próprio servidor, com o ssh ([](jsc:remote_access)).

> [!SEE] jsc:neural_manager, jsc:slurry, jsc:server_groups
