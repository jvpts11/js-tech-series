---
section: gateway
order: 164
---
# O Gateway e o ComputerCraft

Na frente do Gateway fica o ComputerCraft. Para os computadores dele, o Gateway é um periférico do tipo jsc_gateway, e o nome desse periférico é jsc_gateway_ mais o nome do Gateway, com os hifens trocados por sublinhados. Ou seja, o gateway-1 vira jsc_gateway_gateway_1.

O computador do ComputerCraft só acha o Gateway de dois jeitos: encostado na frente dele, ou na mesma rede cabeada. Para usar a rede, coloque um cabo de rede ou um modem com fio do ComputerCraft na frente do Gateway, e leve o cabo até um modem com fio no computador do ComputerCraft. As outras cinco faces não mostram periférico nenhum para ele. E sem o CC: Tweaked instalado, esse lado nem existe.

Para ver se deu certo, digite peripherals no computador do ComputerCraft: a lista que aparece tem que mostrar o jsc_gateway.

> [!DEFINE] Orçamento
> A parte de cada tick do jogo que as chamadas do Gateway tiram dos programas do host, em porcentagem.

## O que dá para fazer desse lado

Um programa do ComputerCraft chama os métodos do periférico, que estão todos na próxima página ([](jsc:computercraft_peripheral)). O Gateway atende cada chamada do mesmo jeito que atenderia um programa seu, dentro das permissões que você deu no host ([](jsc:gateway_permissions)). O custo da chamada sai do orçamento do host.

A tela do Gateway e o comando gateway dizem como esse lado está: "alcançável" quando há um computador do ComputerCraft encostado ou na rede dele, e "nada conectado" quando não há.

## Os eventos que o Gateway manda

Em vez de ficar perguntando a mesma coisa toda hora, um programa do ComputerCraft pode esperar que o Gateway avise. A {{table}} mostra os avisos.

Table: Os eventos que o Gateway manda

| Evento | Quando ele chega |
| --- | --- |
| `jsc_operation(id, status)` | Quando termina uma operação que aquele computador começou. Só ele recebe. |
| `jsc_stock(name, total, previous)` | Quando muda o total de um item vigiado. O Gateway confere cada um a cada 20 ticks. |
| `jsc_test(name)` | Quando você aperta Evento de teste no Gerenciador de Gateway, ou manda o teste pelo comando gateway. |
| `jsc_message(text)` | Quando um programa em Sigma# do seu lado manda uma linha para aquele computador, com Gateway.Send. |

O status de uma operação é um destes: done, partial, failed, running, waiting, locked, pending, discarded ou unknown. O tipo diz que Operação ela é: pull, push e craft são as que um programa do ComputerCraft começa, e as outras, como move, delete ou update, são coisas que a sua rede faz por conta própria.

## Conversando nos dois sentidos

Com send, um programa do ComputerCraft manda uma linha de texto para o host. Quem recebe é um programa do J's Computers que esteja esperando por ela, e o log do Gateway anota que a linha foi dita. Se ninguém estiver esperando, ela se perde.

Do lado do host, um programa em Sigma# ouve com Gateway.OnMessage e responde com Gateway.Send. Ele também pode chamar os periféricos que estão na rede do ComputerCraft, como um monitor ou uma impressora, e ligar e desligar os computadores de lá ([](jsc:gateway_library)).

O progresso Conversando com os Vizinhos sai quando um programa ouve um computador do ComputerCraft por um Gateway de Rede.

## Se algo der errado

> [!PROBLEM] Um programa do ComputerCraft recebe um erro.
> Leia o texto: é o motivo da recusa do Gateway, como "denied: operations are off". Todas as recusas, e o que fazer em cada uma, estão em [](jsc:gateway_permissions).

> [!PROBLEM] Um programa em Sigma# recebe o texto "there is no <name> on this Gateway's wire".
> O periférico que ele chamou não está na rede cabeada do Gateway. Confira o nome e ligue ele na rede.

> [!PROBLEM] Um programa em Sigma# recebe o texto "no such method <name> on <peripheral>".
> Aquele periférico não tem um método com esse nome. Gateway.Peripherals mostra os que ele tem ([](jsc:gateway_library)).

> [!PROBLEM] Um programa em Sigma# recebe qualquer outro texto de um periférico.
> É a mensagem do próprio método do ComputerCraft. Se o método não deu nenhuma, é o nome dele seguido de failed.

> [!PROBLEM] Um computador do ComputerCraft não enxerga o Gateway.
> O Gateway não está na rede dele. Coloque um cabo de rede ou um modem com fio na frente do Gateway, ou encoste o computador ali. Um cabo em qualquer outra face não serve.

> [!SEE] jsc:gateway_manager, jsc:computercraft_peripheral
