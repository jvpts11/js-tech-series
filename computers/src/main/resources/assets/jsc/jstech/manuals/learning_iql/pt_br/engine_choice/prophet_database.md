---
section: engine_choice
order: 399
icon: jsc:mainframe
---
# Prophet Database: mantendo um nível

O Prophet Database é o motor que cuida do estoque por você. Em vez de pedir um craft toda vez, você escreve KEEP steel_ingot >= 10000 uma vez só. Dali em diante, o motor descobre sozinho o que falta craftar para a rede ter sempre pelo menos essa quantidade de barras de aço, e faz os pedidos.

> [!DEFINE] Estado
> Um nível que o motor tem que manter, escrito num KEEP.

> [!DEFINE] Faixa
> O espaço entre um nível mínimo e um máximo, que um estado mantém.

> [!DEFINE] Watch
> Uma instrução que espera uma condição acontecer, e aí faz uma ação.

Você instala ele no Mainframe pelo disquete ([](jsc:engine_services)), e ele roda em todas as eras. É o motor que mais pesa na memória do Mainframe: 96 MB, quatro vezes o que o Midsoft IQL Server ocupa. Para manter um nível, a rede também precisa saber craftar o item ([](jsc:how_autocrafting_works)).

A {{table}} mostra a versão de cada era.

Table: As versões do Prophet Database por era

| Era do Mainframe | Versão do Prophet Database |
| --- | --- |
| Vintage | 7 |
| Legacy | 9i |
| Transition | 11g |
| Standard | 12c |
| Advanced | 23ai |
| Exa | 26ai |

Os programas dele são o Prophet Reactive Console ([](jsc:prophet_console)) e o Prophet IQL Developer ([](jsc:prophet_developer)). Ele também guarda views e procedimentos. Ele conta o que fez numa frase, como "Tabela criada." ou "3 linhas atualizadas.", e numera as recusas com ORA. Os outros recursos, com a versão em que cada um chegou, estão em [](jsc:prophet_features).

## As instruções

Table: As instruções do Prophet Database para estados

| Instrução | O que ela faz |
| --- | --- |
| `KEEP item >= n` | Mantém pelo menos n do item. |
| `KEEP item BETWEEN a AND b` | Mantém o item dentro de uma faixa, de a até b. |
| `WATCH` | Faz uma ação, uma vez, quando uma condição acontece ([](jsc:prophet_watch)). |
| `FORGET item` | Para de manter o item. |
| `FORGET WATCH n` | Apaga o watch com esse número. |
| `SHOW STATES` | Lista os estados e os watches numa tabela. |

Qualquer outra instrução segue para o IQL normal, do jeito que está.

Digite essas no prompt do Prophet Reactive Console, num computador da rede com área de trabalho. Num prompt comum, o iql só conhece o SHOW STATES. Um programa em Sigma consegue mandar todas ([](jsc:iql_library)), então até uma rede sem nenhuma área de trabalho pode manter os níveis dela.

## Mantendo um nível

1. Abra o Prophet Reactive Console.
2. Digite KEEP, o item, >= e um número, e clique em Verificar, que lê a instrução sem mudar nada.
3. Clique em Aplicar. A resposta traz o item e o nível dele.
4. Olhe a aba Estados. Em mais ou menos um segundo, o estado aparece como Mantendo ou Trabalhando.

```iql keep_steel.iql
KEEP steel_ingot >= 10000
KEEP Tin Ingot >= 128
```

A {{table}} mostra os jeitos de dizer qual é o item.

Table: Os jeitos de dizer qual é o item

| Você escreve | Exemplo | Quer dizer |
| --- | --- | --- |
| O id completo | `jscore:tin_ingot` | Exatamente esse item. |
| O nome curto | `tin_ingot` | O item com esse nome, seja de que mod for. |
| O nome que aparece no jogo | `Tin Ingot` ou `"Tin Ingot"` | O item que aparece com esse nome, em maiúsculas ou minúsculas. |

Um nome de várias palavras não precisa de aspas. O jogo mostra os nomes no idioma do servidor, que é o inglês num servidor separado e o seu num mundo em que você joga sozinho.

Dois mods podem ter um item com o mesmo nome, como a barra de aço da série e a do Mekanism. Nesse caso, o motor fica com o que a rede sabe craftar e, se isso não decidir, com o que ela tem guardado. Se ainda sobrar mais de um, a resposta mostra os ids completos, e você escreve o que quer.

O >= tem que ficar separado, com um espaço de cada lado. No BETWEEN, o segundo número não pode ser menor que o primeiro.

Os números são inteiros, escritos em algarismos e sem sinal de menos. A resposta diz que o item foi "mantido em" tanto "ou mais", ou "mantido entre" dois níveis.

Se você der outro KEEP para o mesmo item, a faixa nova fica no lugar da antiga.

## A faixa e o estado Acima

Com KEEP BETWEEN, o motor crafta quando o nível cai abaixo da faixa. O número de cima só marca onde o nível deixa de estar certo. O motor nunca joga nada fora para baixar um nível, então passar da faixa não faz ele tirar itens da rede.

## Como o motor mantém um nível

Cada vez que olha, o motor conta o que a rede tem e o que já está a caminho, que são as Operações que começaram e ainda não terminaram.

Se o nível estiver abaixo da faixa, ele pede para a rede craftar o que falta, um lote de cada vez no máximo, e o tamanho do lote é uma das configurações. O pedido entra na rede como qualquer outro craft, em nome do Prophet Database.

Se nada na rede souber fazer o item, ou se o craft der errado, o estado mostra Não consegue manter. O motor tenta de novo depois de 30 segundos e, a cada vez que falha outra vez, espera o dobro, até no máximo 8 minutos.

## As configurações

O Prophet Reactive Console ajusta três coisas neste motor ({{table}}).

Table: As configurações do Prophet Database

| Configuração | Opções | De fábrica |
| --- | --- | --- |
| De quanto em quanto tempo ele olha | A cada 1, 2, 5 ou 10 segundos | 1 segundo |
| O maior lote por craft | 64, 256, 1.024 ou 4.096 itens | 1.024 itens |
| Reagir | Ligado ou pausado | Ligado |

O motor só reage enquanto está rodando. Parado, ou trocado por outro, ele não faz mais nada.

Os estados e os watches ficam salvos com o Mainframe. O motor guarda 48 amostras de nível para o gráfico de cada estado, as últimas 32 reações e até 4 Operações de cada estado para mostrar no console.

## Se algo der errado

> [!PROBLEM] A resposta é "sintaxe: verbo desconhecido: KEEP".
> Você digitou depois de iql num prompt, ou a rede usa outro motor. Digite no Prophet Reactive Console, numa rede que rode o Prophet Database.

> [!PROBLEM] A resposta é "sintaxe: KEEP item >= n, ou KEEP item BETWEEN a AND b".
> Escreva o KEEP com >= e um número, ou com BETWEEN e os dois números.

> [!PROBLEM] A resposta é "nenhum item se chama" e o nome que você digitou.
> Confira como o nome se escreve. Passe o mouse em cima do item para ver o nome que o jogo mostra.

> [!PROBLEM] A resposta diz que o nome é de várias coisas, e lista os ids delas.
> Escreva o KEEP de novo com o id completo do item que você quer.

> [!PROBLEM] Um estado mostra Não consegue manter.
> Leia na linha dele a última coisa que o motor fez. Ensine para a rede uma receita do item, ou guarde nela os materiais que faltam para o craft, e espere a próxima tentativa.

> [!PROBLEM] Um estado mostra Acima.
> Não tem nada de errado. O motor não tira itens para baixar um nível.

> [!SEE] jsc:prophet_watch, jsc:prophet_console
