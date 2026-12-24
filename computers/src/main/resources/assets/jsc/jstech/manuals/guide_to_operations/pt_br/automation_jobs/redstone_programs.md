---
section: automation_jobs
order: 154
icon: jsc:standard_redstone_interface
---
# Redstone em programas

Um programa pode ler um sinal de redstone, ou emitir um, por meio de uma Interface de Redstone ([](jsc:redstone_interfaces)). É assim que um computador abre uma porta, liga a máquina de outro mod, ou percebe que alguém puxou uma alavanca.

1. Crafte uma Interface de Redstone e coloque ela com a lente virada para a porta, a lâmpada ou a alavanca.
2. Ligue a parte de trás dela ao seu computador com um cabo periférico ([](jsc:peripheral_cables)).
3. Clique nela e dê um nome na janela, como Gate.
4. No prompt desse computador, digite iql SET REDSTONE 'Gate' OUT 15 e aperte [[Enter]].

Deu certo quando o prompt responde "Interface de Redstone Gate emite 15" e a lâmpada ou a porta na frente da lente reage.

O nome importa, porque é só por ele que um programa conhece a interface. Ele tem até 32 caracteres e não pode se repetir no mesmo computador, nem mudando as maiúsculas. Uma interface sem nome atende por "Redstone Interface".

Se você tentar dar a uma interface o nome de outra, a janela recusa: "Outra interface já tem este nome".

## Pelo IQL

A instrução SET REDSTONE põe uma interface para ler ou para emitir. O livro de IQL explica ela por completo ([](jsc:set_redstone)).

A {{table}} mostra as instruções SET REDSTONE.

Table: As instruções SET REDSTONE

| Instrução | O que faz |
| --- | --- |
| `SET REDSTONE 'Gate' IN` | A interface chamada Gate passa a ler. |
| `SET REDSTONE 'Gate' OUT 15` | A interface chamada Gate passa a emitir com força 15. |
| `SET REDSTONE 'Main Gate' IN` | O mesmo que a primeira, para um nome com espaço, que precisa das aspas. |

A força vai de 0 a 15. Se você digita a instrução em um prompt, a janela da interface passa a mostrar "Definido por IQL".

## Pelo Sigma

Um programa em Sigma chega a uma interface com redstone("Gate"). O livro do Sigma explica essa biblioteca ([](jsc:redstone_library)).

A {{table}} mostra o que o Sigma pode chamar numa interface.

Table: As chamadas Sigma de uma interface

| Chamada | O que faz |
| --- | --- |
| `redstone("Gate")` | Acha a interface chamada Gate no computador em que o programa roda. |
| `.In()` | Põe a interface para ler. |
| `.Out(15)` | Põe a interface para emitir 15. Vai de 0 a 15. |
| `.Level()` | Devolve a força que ela está lendo ou emitindo, ou 0 se ela estiver sem energia. |

```sgs Lamp.sgs
redstone("Gate").Out(15);
```

Cada chamada deixa a marca do programa que mexeu na interface, e a janela mostra o nome dele.

## Limites

Um programa só alcança as interfaces do próprio computador. Se a interface está ligada a outro, ele não acha, mesmo que os dois estejam na mesma rede.

Um SET REDSTONE dentro de um job roda toda vez que o job dispara, então dá para abrir uma porta em uma certa hora do dia ([](jsc:automation_engine)). Só que um job roda no Mainframe. Então, nesse caso, ligue a interface ao Mainframe, e não ao seu computador.

```iql gate_at_night.iql
CREATE JOB gate_at_night AS SET REDSTONE 'Gate' OUT 15 WHEN clock = '18:00'
```

## Se algo der errado

> [!PROBLEM] O IQL diz "nenhuma Interface de Redstone chamada Gate está ligada a esta máquina".
> Confira se o nome está igual ao da janela da interface. Depois confira se o cabo dela chega a este computador, e se ela não está desativada.

> [!PROBLEM] O Sigma para o programa e diz que a interface não está ligada a esta máquina.
> É a mesma coisa: confira o nome, o cabo, e se ela não está desativada.

> [!PROBLEM] O IQL diz "SET REDSTONE precisa de IN, ou de OUT e uma força de 0 a 15".
> Escreva IN, ou OUT e um número de 0 a 15.

> [!PROBLEM] O IQL diz que não é uma força de redstone, que vai de 0 a 15.
> Use um número de 0 a 15.

> [!PROBLEM] O Sigma para o programa porque a força não está entre 0 e 15.
> Passe para Out um número de 0 a 15.

> [!PROBLEM] A janela diz "Sem energia".
> A interface não está funcionando. Confira o cabo periférico dela, e se ela não está desativada.

> [!PROBLEM] A janela recusa um nome com "Outra interface já tem este nome".
> Escolha outro nome para esta interface.

> [!PROBLEM] A instrução funciona no prompt, mas não em um job.
> O job procura a interface no Mainframe. Ligue ela ao Mainframe com o cabo periférico.

> [!SEE] jsc:redstone_interfaces, jsc:set_redstone, jsc:redstone_library, jsc:peripheral_cables
