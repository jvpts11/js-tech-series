---
section: engine_choice
order: 397
icon: jsc:mainframe
---
# Dicas: mudando o plano do NextgreIQL

Uma dica muda o jeito como o NextgreIQL planeja um CRAFT. Com ela você escolhe de onde saem as matérias-primas, quantos passos rodam ao mesmo tempo, e se um passo é feito numa máquina ou na crafting table. No dia a dia você não precisa de nenhuma, porque o motor já escolhe o plano mais barato sozinho. Use uma dica quando você souber de algo que ele não sabe, como um servidor em que não é para mexer.

Escreva as dicas depois do CRAFT, uma atrás da outra. O motor procura por elas no fim da instrução.

> [!DEFINE] Fonte
> Um servidor que guarda as matérias-primas de um craft.

A {{table}} mostra as dicas.

Table: As dicas

| Dica | O que vai depois dela | O que ela faz |
| --- | --- | --- |
| `PREFER SOURCE 'server'` | O nome de um servidor | Tira as matérias-primas primeiro desse servidor. |
| `AVOID SOURCE 'server'` | O nome de um servidor | Não tira nada desse servidor enquanto outro tiver. |
| `MAX PARALLEL n` | Um número inteiro | Roda no máximo essa quantidade de passos do craft ao mesmo tempo. |
| `PREFER MACHINE` | Nada | Usa uma máquina em tudo o que tanto ela quanto a crafting table fazem. |
| `PREFER BENCH` | Nada | Usa a crafting table em tudo o que tanto ela quanto uma máquina fazem. |

Um craft com duas dicas fica assim. O servidor chamado Storage B precisa estar na rede.

```iql hints_example.iql
CRAFT 64 iron_ingot PREFER SOURCE 'Storage B' MAX PARALLEL 2
```

1. Digite a instrução no Nextgre Planner Studio ([](jsc:nextgre_planner_studio)).
2. Clique em Explain para ver o plano que as dicas dão, com cada dica marcada nos passos que ela mudou.
3. Clique em Explain Analyze para rodar o craft com esse plano.

O comando iql do prompt recusa uma dica, como se fosse uma palavra fora do lugar, então o lugar delas é o Studio. Um programa em Sigma também consegue mandar dicas, com Iql.Run ([](jsc:iql_library)).

Tanto faz maiúscula ou minúscula. MAX PARALLEL aceita um número inteiro acima de zero. As dicas só vão depois de um CRAFT, porque as outras instruções recusam. Outros mods podem acrescentar as próprias dicas, e a aba Regras do Studio mostra todas.

## Se algo der errado

> [!PROBLEM] A resposta é "sintaxe: token inesperado: PREFER".
> Você digitou a dica depois de iql num prompt, ou a rede usa outro motor. Digite no Nextgre Planner Studio, numa rede que rode o NextgreIQL.

> [!PROBLEM] A resposta é "nenhum servidor da rede se chama" e o nome que você digitou.
> Escreva o nome do servidor como a rede mostra.

> [!PROBLEM] A resposta é "MAX PARALLEL pede um número inteiro acima de zero".
> Depois de MAX PARALLEL vai um número inteiro, de 1 em diante.

> [!PROBLEM] A resposta é "as dicas mudam o plano de um CRAFT".
> Tire a dica, ou troque a instrução por um CRAFT.

> [!SEE] jsc:nextgre_iql, jsc:engine_problems
