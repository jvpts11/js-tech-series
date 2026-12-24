---
section: examples_intro
order: 501
---
# Rodando os exemplos

Os exemplos deste capítulo são programas inteiros em Sigma#, a linguagem completa. Cada um mostra uma parte da biblioteca funcionando, em um arquivo só, que você pode digitar, compilar e rodar em um computador do mod. Eles foram feitos para ler e desmontar: cada um passa por quase tudo o que o assunto dele tem, e embaixo uma tabela diz o que cada linha faz. Pegue as linhas de que você precisa e leve para o seu programa.

Todo exemplo começa com as linhas using, que trazem os nomes da biblioteca para o arquivo. Depois vem uma classe com um método chamado Main, que é onde o programa começa. Só os dois exemplos com janelas são scripts, que começam no OnInit e continuam rodando, porque uma janela some junto com o programa dela ([](jsc:sigma_entry_points)).

Você precisa de um computador com o Compilador Σ# e o Sigma Runtime ([](jsc:sigma_installing)), ou seja, um Legacy ou mais novo, e de um editor para digitar o programa ([](jsc:sigma_editors)).

## Compilando e rodando um exemplo

1. Salve o programa em um arquivo que termina em .sgs, como Values.sgs.
2. Digite sgsc Values.sgs no prompt e aperte [[Enter]].
3. Leia a resposta. Se ela diz que escreveu Values.asm, o programa está compilado.
4. Digite sigma run Values.asm e aperte [[Enter]] para iniciar o programa.

O compilador grava o programa compilado ao lado do arquivo-fonte, terminando em .asm, e ainda diz o que digitar para rodar ele. O compilador está explicado em [](jsc:sigma_compile). Comece pelos exemplos Valores ou Passos, que não precisam de nada além do computador:

```session
{"lines": [{"prompt": "player@pc:~$ ", "text": "sgsc Values.sgs", "typed": true}, {"text": "Σ# Compiler 3.0"}, {"text": "sgsc: wrote Values.asm"}, {"text": "run it with: sigma run Values.asm"}, {"prompt": "player@pc:~$ ", "text": "sigma run Values.asm", "typed": true}, {"text": "19"}, {"text": "121"}], "look": "jsc:guide/terminal/bash", "title": "Ubuntu"}
```

As outras linhas vêm em seguida, e a página de cada exemplo diz o que ele mostra. Os exemplos juntam os valores com +, sem nada no meio, então "19" é o número 1 e o número 9. No seu programa, coloque palavras entre eles, como em "iron: " + total.

A {{table}} diz do que cada exemplo precisa além do computador. Quase todos procuram as coisas pelo nome, e pulam o que não acham, então dê esses nomes para as suas, ou troque os nomes no programa.

Table: Os exemplos

| Exemplo | Arquivo-fonte | Versão necessária | O que precisa além do computador |
| --- | --- | --- | --- |
| [Valores](jsc:sigma_example_values) | `Values.sgs` | 1 | Nada. |
| [Passos](jsc:sigma_example_steps) | `Steps.sgs` | 1 | Nada. |
| [Nomes antigos](jsc:sigma_example_old_names) | `OldNames.sgs` | 2 | Nada: ele só pede alguns números para você. |
| [Programas](jsc:sigma_example_programs) | `Programs.sgs` | 1 | Outro programa compilado, chamado tool.asm, na unidade C:. |
| [Máquina](jsc:sigma_example_machine) | `Machine.sgs` | 1 | Nada. |
| [Janelas](jsc:sigma_example_windows) | `Ui.sgs` | 1 | Uma área de trabalho. |
| [Widgets](jsc:sigma_example_widgets) | `Widgets.sgs` | 2 | Uma área de trabalho. |
| [Rede](jsc:sigma_example_network) | `Network.sgs` | 1 | Uma rede com um Mainframe ligado. |
| [Barramentos](jsc:sigma_example_buses) | `Buses.sgs` | 2 | Uma rede e barramentos com esses nomes. |
| [Crafting](jsc:sigma_example_crafting) | `Crafting.sgs` | 2 | Uma rede e peças de crafting com esses nomes. |
| [Redstone](jsc:sigma_example_redstone) | `Redstone.sgs` | 2 | Uma Interface de Redstone ligada ao computador. |
| [Som](jsc:sigma_example_sound) | `Sound.sgs` | 2 | Um monitor ligado e músicas no disco. |
| [Gateway](jsc:sigma_example_gateway) | `Gateway.sgs` | 1 | O ComputerCraft e um Gateway de Rede ligado ao computador. |

A versão decide quais nomes um programa pode usar: um que usa um nome da versão 2 precisa de um compilador na versão 2 ou mais novo. O compilador que você instala hoje conhece a versão 3, então todos eles compilam.

## As opções do compilador

Table: As opções do sgsc

| Opção | O que faz |
| --- | --- |
| `-o <out.asm>` | Escolhe o nome do arquivo compilado, em vez do nome do arquivo-fonte com .asm. |
| `--arch <isa>` | Escolhe o conjunto de instruções. Sem ela, é o x86. |
| `--lang <version>` | Prende o programa a uma versão da linguagem, de 1 a 3. |
| `--debug` | Compila para o depurador, para você rodar o exemplo uma linha por vez ([](jsc:sigma_debugging)). |

> [!DEFINE] Versão da linguagem
> Uma etapa numerada do Sigma#. Cada etapa nova traz mais nomes, e um programa que usa um deles precisa dela.

## Se algo der errado

> [!PROBLEM] O compilador mostra um erro e diz que nada foi escrito.
> Corrija o primeiro erro e compile de novo, porque um arquivo com erro não vira .asm. O mais provável é um erro de digitação: um ponto e vírgula, uma aspa ou um parêntese que faltou.

> [!PROBLEM] Aparece "'abc' não é uma versão do Σ#; existem da 1 à 3", porque o que veio depois de --lang não é uma versão.
> Digite 1, 2 ou 3 depois de --lang.

> [!PROBLEM] O compilador recusa um nome que a versão escolhida não tem, com o código S3057.
> Compile com a versão de que o nome precisa, ou tire o nome do programa.

> [!PROBLEM] O compilador diz que um nome está em um namespace e pede uma linha using, com o código S3040.
> Coloque a linha using que ele pede acima da linha namespace, e compile de novo.

> [!PROBLEM] O programa compila, mas para com uma mensagem enquanto roda.
> Ele procurou algo que o seu computador ou a sua rede não tem. Ache a mensagem em [](jsc:sigma_runtime_stops), e veja na página do exemplo do que ele precisa.

> [!SEE] jsc:sigma_compile, jsc:sigma_run, jsc:sigma_errors
