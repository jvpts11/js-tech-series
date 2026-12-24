---
section: gateway
order: 168
---
# O periférico jsc_gateway

Um programa do ComputerCraft fala com o Gateway pelo periférico dele, que é do tipo jsc_gateway. Esta página lista todos os métodos, para você que vai escrever esse programa em Lua. Primeiro o programa pega o periférico com peripheral.find("jsc_gateway"), e depois chama os métodos. Cada chamada conta no limite de chamadas, menos online, name, host e send ([](jsc:gateway_permissions)).

Quando o Gateway recusa uma chamada, o programa para com um erro, e o texto do erro diz o motivo. Se você quer que ele continue, faça a chamada com pcall, como em qualquer programa em Lua.

Os nomes são os que o jogo usa. Um item é um id como iron_ingot, e para os itens do Minecraft dá para deixar o minecraft: de fora. Um fluido é fluid/ mais o id dele, e um químico é chemical/ mais o id. Os outros estados da matéria seguem a mesma ideia, como gas/jscore:hydrogen.

Este programinha pergunta quanto ferro a rede tem, puxa 16 lingotes de ferro para o buffer do Gateway e espera até eles chegarem:

```lua
local gw = peripheral.find("jsc_gateway")
print(gw.total("iron_ingot"))
local id = gw.pull("iron_ingot", 16)
local _, settled, status = os.pullEvent("jsc_operation")
print(settled, status)
```

Ele precisa das duas chaves ligadas: a leitura, por causa do total, e as operações, por causa do pull ([](jsc:gateway_permissions)). Os lingotes ficam no buffer até alguém tirar eles de lá, você com a mão ou um funil ([](jsc:network_gateway)).

## Métodos de leitura

Table: Métodos de leitura, que precisam da chave de leitura ligada

| Método | O que faz |
| --- | --- |
| `capacity()` | Devolve um número: a capacidade da rede. |
| `used()` | Devolve um número: quanto dessa capacidade está em uso. |
| `types()` | Devolve uma tabela com cada nome e o total dele. |
| `total(name)` | Devolve um número: quanto a rede tem daquele nome. |
| `find(name)` | Devolve uma lista dos servidores que guardam aquele nome, e quanto há em cada um. |
| `servers()` | Devolve a lista dos servidores, com o nome, o uso e a capacidade de cada um, e se ele está online. |
| `computers()` | Devolve a lista dos outros computadores da rede, com o nome, o rótulo, o sistema operacional, o tipo, se está online e as pastas que ele compartilha. |
| `operation(id)` | Devolve a tabela de uma operação, rodando ou terminada na última hora, com id, type, status, item, requested, moved e priority. Se não houver nenhuma, devolve nil. |
| `operations()` | Devolve a lista das operações que estão rodando agora, cada uma como em operation. |
| `watch(name)` | Devolve o total de agora e passa a vigiar o nome: quando o total muda, chega um evento jsc_stock. Um computador vigia no máximo 32 nomes. |
| `unwatch(name)` | Para de vigiar o nome. Devolve true se ele estava sendo vigiado, e false se não estava. |

## Métodos de operação

Table: Métodos de operação, que precisam da chave de operações ligada

| Método | O que faz |
| --- | --- |
| `pull(name, quantity, priority)` | Começa a puxar itens da rede para o buffer, e devolve o id da operação. |
| `push(name, quantity, priority)` | Começa a mandar itens do buffer para a rede, e devolve o id. |
| `craft(name, quantity, priority)` | Começa um craft do item, e devolve o id. |
| `cancel(id)` | Para uma operação que está rodando, e devolve true se ela parou. |
| `run(computer, program, args...)` | Abre um programa em outro computador, e devolve o número do processo. |

A prioridade é opcional. Uma quantidade de 0 quer dizer tudo ([](jsc:gateway_permissions)).

O id de uma operação é comprido, mas você não precisa dele inteiro: bastam as primeiras letras, desde que nenhuma outra operação comece igual.

## Métodos de estado e de log

Table: Métodos de estado e de log

| Método | O que faz |
| --- | --- |
| `online()` | Devolve true quando o Gateway está ligado a um host. |
| `name()` | Devolve o nome do Gateway. |
| `host()` | Devolve o nome do computador host, ou um texto vazio quando não há nenhum. |
| `send(text)` | Manda uma linha para o host, para um programa de lá que esteja esperando, e devolve true. |
| `log(level, text)` | Escreve uma linha no log do Gateway. O nível é info, warn ou error. |

Cada linha do log é cortada em 96 caracteres, e ele guarda 40 linhas.

## Se algo der errado

> [!PROBLEM] Um pull de fluido ou de químico começa, mas não chega nada no buffer.
> O buffer só aceita itens. Use o pull com um item.

> [!PROBLEM] Um push de fluido ou de químico responde "the buffer holds no fluid/<id>" ou "the buffer holds no chemical/<id>".
> Um push só tira itens do buffer. Use o nome de um item.

> [!PROBLEM] O Lua diz que o programa tentou chamar um valor nil.
> Ou o método não é um dos que estão nas tabelas desta página, ou o peripheral.find não achou nenhum Gateway. Confira o nome do método, e digite peripherals para ver se o computador alcança o Gateway ([](jsc:computercraft_side)).

> [!PROBLEM] O texto diz "more than one operation starts with" e as letras que você passou.
> Passe mais letras do id, até só uma operação combinar.

> [!SEE] jsc:operations_catalogue
