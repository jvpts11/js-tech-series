---
section: the_achievements
order: 173
icon: jsc:cd_rom
---
# Conquistas de Sigma

Sigma e Sigma# são as duas linguagens de programação dos computadores, e a aba Sigma premia você por escrever, compilar e rodar programas nelas. Se você nunca programou, tudo bem: O Livro do Sigma ensina as duas do zero ([](jsc:sigma_two_languages)).

Quase todas as conquistas de um programa vão para o operador da máquina em que ele roda. As dos comandos de compilar e de rodar vão para quem digitou o comando.

A {{table}} mostra as conquistas de Sigma.

Table: As conquistas de Sigma

| Conquista | O que pede | Quando você ganha |
| --- | --- | --- |
| Sigma (raiz) | Instale o Compilador Σ#. | O pacote sgsc está instalado ([](jsc:sigma_installing)). |
| Erm, o Que Foi Esse Sigma? (tarefa) | Execute um programa Sigma. | Um programa começa a rodar num terminal. |
| Esperado ';' mas Encontrado '}' (segredo) | Falhe ao compilar um programa. | A compilação falha com erros, e o compilador não gera nada. |
| No Meu Tempo (meta) | Compile um programa Σ no MC-DOS. | Um programa em Sigma, não em Sigma#, compila no MC-DOS. |
| Stack Overflow (segredo) | Faça um programa parar a 1.024 chamadas de profundidade. | As chamadas de um programa passam de 1.024 de profundidade. |
| Comportamento Indefinido (segredo) | Faça um programa parar ao dividir por zero. | Um programa para com um erro de divisão por zero ou de resto por zero. |
| Agora Você Tem Dois Problemas (tarefa) | Inicie uma segunda thread em um programa. | Um programa inicia uma thread. |
| Olha, Mãe, Sem Console! (tarefa) | Abra uma janela a partir de um programa. | Um programa abre uma janela. |
| Stonks (tarefa) | Faça um programa ser despertado por um watch no estoque da rede. | Um watch dispara e acorda um programa. |
| Na Minha Máquina Funciona (tarefa) | Execute o mesmo programa em dois computadores. | Um programa roda numa máquina diferente daquela em que você rodou ele pela primeira vez. |
| Ship It (meta) | Empacote um programa com o sgpack e publique-o no Mirror. | Um pacote é publicado no Mirror. |
| Automatize as Coisas Chatas (meta) | Faça um programa iniciar uma Operação na rede. | Um programa inicia uma Operação. |
| Cinco Noves (desafio) | Mantenha um programa rodando por sete dias sem parar. | Um programa roda por 168.000 ticks sem parar. |
| Depuração com Patinho de Borracha (tarefa) | Pare um programa num breakpoint. | O depurador do Virtual Studio para o seu programa num breakpoint. |

A Cinco Noves conta em ticks. Um dia do jogo tem 24.000, então sete dias são 168.000, o que dá 2 horas e 20 minutos de relógio. Um tick é a batida do jogo, um vigésimo de segundo ([](jsc:units_and_ticks)).

Para a Na Minha Máquina Funciona, o jogo precisa lembrar onde você rodou cada programa: ele guarda até 64 nomes de programa por jogador.

## Se algo der errado

> [!PROBLEM] A conquista Esperado ';' apareceu, mas o meu erro era outro.
> Qualquer compilação que falha dá essa conquista, não importa o erro. O problema de verdade está na linha do erro ([](jsc:sigma_reading_an_error)).

> [!PROBLEM] Um programa parou falando de chamadas.
> As chamadas passaram de 1.024 de profundidade. O mais provável é um método que chama a si mesmo sem nunca parar, então procure por um assim ([](jsc:sigma_runtime_stops)).

> [!PROBLEM] Um programa parou com "dividido por zero".
> Confira o divisor antes de dividir. Um programa que para desse jeito dá a Comportamento Indefinido.

> [!PROBLEM] A Cinco Noves não aparece.
> O programa tem que rodar 168.000 ticks sem parar nenhuma vez. O jogo confere a cada 1.200 ticks, então ela pode levar até um minuto a mais para aparecer.

> [!SEE] jsc:sigma_compile, jsc:sigma_run, jsc:sigma_limits, jsc:book_of_sigma
