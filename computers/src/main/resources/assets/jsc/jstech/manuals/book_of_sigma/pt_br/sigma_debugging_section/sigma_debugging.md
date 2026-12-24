---
section: sigma_debugging_section
order: 485
---
# Depurando um programa

O programa compila, roda e dá a resposta errada. É para isso que serve um depurador: ele roda o programa e para onde você pedir, em um ponto de parada, que é uma linha do seu código, ou uma linha de cada vez. Com o programa parado, você vê em que lugar ele está, quais chamadas estão abertas e o que cada variável guarda. Dá para depurar no Virtual Studio, no Virtual Studio Code e no terminal, com o sgdb.

O depurador precisa de umas linhas que só entram em uma compilação feita para ele. No prompt, use sgsc --debug, ou scc --debug para o Sigma. No Virtual Studio, use a configuração Debug, e no Virtual Studio Code, Iniciar Depuração. Uma compilação dessas também define DEBUG, então o que estiver dentro de #if DEBUG entra no programa ([](jsc:sigma_directives)).

## Nos estúdios

1. Abra o programa e coloque o cursor na linha em que você quer parar.
2. Aperte [[F9]]. Uma marca na margem mostra o ponto de parada.
3. Aperte [[F5]]. O programa é compilado, começa a rodar e para quando chega naquela linha, antes de rodar ela.
4. Olhe as variáveis. Depois aperte [[F10]] para andar uma linha de cada vez, ou [[F5]] para seguir até o próximo ponto de parada.

A {{table}} mostra como depurar nos dois estúdios.

Table: Depurando nos estúdios

| Tecla | O que faz |
| --- | --- |
| `F9` | Coloca ou tira um ponto de parada na linha do cursor. Clicar na margem faz a mesma coisa. |
| `F5` | Compila para o depurador e começa a depurar, ou segue até o próximo ponto de parada. |
| `Ctrl+F5` | Roda o programa sem o depurador. |
| `F10` | Passar por cima: vai para a próxima linha, rodando inteira a chamada que houver nesta. |
| `F11` | Entrar: vai para a próxima linha, entrando na chamada. |
| `Shift+F11` | Sair: segue até a chamada atual retornar. |
| `Shift+F5` | Parar Depuração: encerra o programa na hora. |
| `Ctrl+Shift+F5` | Reiniciar: encerra o programa e começa a depurar ele de novo. |

O Virtual Studio mostra as variáveis em Locais e em Inspeção, as chamadas em Pilha de Chamadas, e o que o programa escreveu em Saída. As Ferramentas de Diagnóstico dele mostram os créditos gastos, separados entre as chamadas que o programa fez e os próprios passos. O Virtual Studio Code mostra o mesmo em Executar e Depurar e no Console de Depuração. Enquanto você depura, a barra de status fica laranja. Se o programa esperar uma linha, digite na caixa embaixo do que ele escreveu. E só dá para depurar um programa por vez.

## No terminal, com o sgdb

O sgdb vem junto com o Compilador Σ#, o sgsc, e depura programas das duas linguagens. Primeiro compile com --debug, e depois digite sgdb com o nome da listagem.

1. Digite sgsc --debug hello.sgs e aperte [[Enter]].
2. Digite sgdb hello.asm e aperte [[Enter]].
3. Digite break e o número de uma linha, como break 11.
4. Digite run. O programa para naquela linha.
5. Digite print e o nome de uma variável para ver o que ela guarda, ou next para andar uma linha.

A {{table}} mostra os comandos do sgdb, cada um com a forma curta.

Table: Os comandos do sgdb

| Comando | Forma curta | O que faz |
| --- | --- | --- |
| `break 11` | `b 11` | Para o programa na linha 11 do arquivo em que ele começa. Para outro arquivo, coloque o nome dele e dois-pontos antes do número. |
| `run` | `r` | Inicia o programa, ou começa ele de novo. |
| `continue` | `c` | Segue até o próximo ponto de parada. |
| `step` | `s` | Vai para a próxima linha, entrando na chamada. |
| `next` | `n` | Vai para a próxima linha, passando por cima da chamada. |
| `finish` | `fin` | Segue até a chamada retornar. |
| `print logs` | `p logs` | Mostra o que a variável logs guarda, e o tipo dela. |
| `info locals` | `i locals` | Mostra as variáveis da chamada em que ele parou. |
| `info args` | `i args` | Mostra o que essa chamada recebeu. |
| `backtrace` | `bt` | Mostra as chamadas em que o programa está. |
| `info credits` | `i credits` | Mostra quantos créditos o programa gastou. |
| `info breakpoints` | `i b` | Lista os pontos de parada, cada um com o número dele. |
| `delete 1` | `d 1` | Tira o ponto de parada 1. Sem número, tira todos. |
| `kill` | `k` | Encerra o programa, mas continua no sgdb. |
| `quit` | `q` | Encerra o programa e sai do sgdb. |
| `help` | `h` | Lista os comandos. |

Com o programa rodando, [[Ctrl]]+[[C]] para ele onde estiver. E um ponto de parada em uma linha sem código para na próxima que tiver.

Cada passo gasta o mesmo que gastaria rodando: o depurador não cobra nada a mais, e um programa parado não gasta nada. Um programa iniciado pelo depurador é dele, então acaba quando você para de depurar ou sai do sgdb, e não é salvo com o mundo.

> [!DEFINE] Ponto de parada
> Uma linha do código em que o depurador para o programa, antes de rodar ela.

> [!DEFINE] Pilha de chamadas
> As chamadas em que o programa está, começando pela que está rodando agora.

## Se algo der errado

> [!PROBLEM] O programa passa direto pelo ponto de parada.
> Compile para o depurador, com sgsc --debug ou na configuração Debug. Sem as linhas dele, o depurador não tem onde parar.

> [!PROBLEM] Aparece "hello.asm não tem as linhas do depurador: compile com sgsc --debug".
> A listagem foi compilada sem --debug. Compile de novo com ele, usando o scc se o programa for em Sigma.

> [!PROBLEM] O sgdb diz que o programa não está executando.
> Digite run primeiro, para iniciar ele.

> [!PROBLEM] O sgdb diz que não há essa linha no arquivo.
> Não existe código nessa linha nem depois dela. Confira o número no arquivo-fonte e, se o programa tiver vários arquivos, diga qual é.

> [!SEE] jsc:sigma_compile, jsc:call_costs, jsc:sigma_directives
