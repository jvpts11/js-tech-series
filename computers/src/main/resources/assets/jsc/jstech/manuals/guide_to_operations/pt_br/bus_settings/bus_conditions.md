---
section: bus_settings
order: 128
---
# Condições

Uma condição é uma regra que o barramento confere antes de trabalhar. Com ela, um Barramento de Exportação só abastece a fornalha à noite, por exemplo, ou um de Importação para de trazer pedregulho quando a rede já tem bastante. Os barramentos do Standard em diante aceitam até 4 condições, e só trabalham quando todas elas estão valendo. Enquanto alguma não vale, o barramento espera, e a aba ATIVIDADE dele avisa.

Ele confere as condições uma vez por segundo, ou seja, a cada 20 ticks, e até a próxima conferida vale a última resposta. Também dá para escrever uma condição em IQL ([](jsc:iql)), com a palavra WHEN.

A {{table}} mostra os três tipos de condição.

Table: Os três tipos de condição

| Tipo | O que a janela diz | Vale quando |
| --- | --- | --- |
| `ESTOQUE` | só enquanto a rede tiver menos de 64 Minério de Ferro | A rede tem menos do que esse número. |
| `HORAS` | só entre 18:00 e 06:00 | O relógio do jogo está entre as duas horas. |
| `DEPOIS` | depois que o barramento Coal in terminar | O barramento com esse nome está há 40 ticks sem levar nada. |

## ESTOQUE

Esta condição olha quanto de um item a rede inteira tem guardado, e vale enquanto o total estiver abaixo do número que você escolher. O número começa em 64 itens e muda de 1 em 1. Com Shift pressionado, muda de 16 em 16.

> [!DEFINE] Estoque
> Quanto de um item existe na rede inteira, e não só em um baú.

No lugar de um item, você pode colocar uma tag depois do sinal #, como #c:ores. Aí ela soma tudo o que a rede tem com essa tag. E não precisa saber o id de cor: pegue o item com o mouse no seu inventário e clique com ele no campo, que o id se escreve sozinho.

## HORAS

Esta condição vale entre duas horas do dia, a do campo DE e a do campo ATÉ. Se a hora de ATÉ vier antes da de DE, o horário passa da meia-noite. Ela já vem de 18:00 a 06:00, que é a noite.

Quem conta é o relógio do jogo, e não o de verdade. Cada dia do jogo começa às 06:00. Se você colocar a mesma hora nos dois campos, a condição vale o dia todo.

Cada barramento aceita um horário só. Se você tentar colocar o segundo, aparece acima da hotbar "Um barramento tem uma só janela de horário. Remova-a antes de pôr outra." Já pelo IQL, o horário novo entra no lugar do antigo.

## DEPOIS

Com esta condição, um barramento espera outro da mesma rede terminar. Ela vale quando o outro está há 40 ticks, ou 2 segundos, sem levar nada. Repare que "terminar" aqui é só isso, ficar parado esse tempo. Não quer dizer que ele já levou tudo o que tinha para levar.

Se não houver nenhum barramento com esse nome, não há quem esperar, então a condição vale. O nome tem até 32 caracteres, e tanto faz escrever com letra maiúscula ou minúscula.

## Colocando e tirando uma condição

1. Abra a janela do barramento e vá para a aba CONFIGURAR.
2. Clique em + condição e escolha ESTOQUE, HORAS ou DEPOIS.
3. Preencha os campos, usando os botões - e + para os números.
4. Clique em ADICIONAR. A condição vira uma linha, escrita como uma frase.
5. Para tirar uma condição, clique no x que fica no fim da linha dela.

Não dá para mudar uma condição que já está lá: tire ela e coloque de novo.

## Se algo der errado

> [!PROBLEM] O barramento espera e não leva nada.
> Abra a aba ATIVIDADE dele. Uma linha que diz "uma condição o segura" quer dizer que alguma condição não está valendo. Leia a frase de cada uma na aba CONFIGURAR ([](jsc:bus_activity)).

> [!PROBLEM] A janela não aceita uma condição ESTOQUE, e acima da hotbar aparece que não há item nem tag com esse nome.
> O id do item ou a tag está escrito errado. Clique no campo com o item no mouse, e o id certo aparece.

> [!PROBLEM] Acima da hotbar aparece "Digite o nome do barramento a esperar".
> A condição DEPOIS precisa do nome do outro barramento. Dê um nome a ele na janela dele, e digite esse nome aqui.

> [!PROBLEM] A janela não tem CONDIÇÕES.
> O barramento é da Vintage, da Legacy ou da Transition, que não têm condições. Use um do Standard em diante.

> [!PROBLEM] O barramento não aceita a quinta condição.
> O máximo é 4. Tire uma antes de colocar a nova.

> [!PROBLEM] A condição HORAS vale o dia inteiro.
> DE e ATÉ estão com a mesma hora. Escolha duas horas diferentes.

> [!SEE] jsc:bus_activity
