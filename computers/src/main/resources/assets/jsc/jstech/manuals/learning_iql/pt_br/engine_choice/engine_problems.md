---
section: engine_choice
order: 405
icon: jsc:mainframe
---
# Quando um motor recusa

Quando um motor não pode fazer o que você pediu, ele responde com uma mensagem curta, e a aba Serviços tem as mensagens dela. Ache a sua na {{table}} ou na {{table:+2}}, veja quando ela aparece e o que fazer.

Table: As mensagens dos motores e da aba Serviços

| Mensagem | Quando ela aparece | O que fazer |
| --- | --- | --- |
| `Network Operations Service indisponível` | Alguém pede um craft ou digita uma instrução em IQL sem nenhum motor rodando, ou no meio de uma troca. | Inicie um motor na aba Serviços, ou espere a troca acabar. Para o Midsoft IQL Server, iqlengine start também resolve. |
| `Nenhum motor da rede rodando` | Na aba Serviços, quando nenhum motor está rodando. | Clique em Iniciar... e escolha um motor. |
| `Nenhum motor instalado neste Mainframe. Instale um pelo disco para planejar o trabalho da rede.` | Na aba Serviços, quando não tem nada instalado. | Instale um motor pelo disco dele, numa unidade ligada ao Mainframe ([](jsc:engine_services)). |
| `Nenhum <nome do motor> compatível foi encontrado nesta rede.` | Um programa precisa de um motor que a rede não está rodando. | Se ele não estiver instalado, instale. Depois inicie ele, para a rede passar a usar. |
| `<programa> precisa de um motor que ofereça <capacidade>.` | Um programa precisa de uma coisa que o motor da rede não sabe fazer. | Use um motor que saiba. As capacidades têm nomes como EXPLAIN e PLANNER_HINTS. |
| `Nenhum outro motor instalado neste Mainframe. Instale um pelo disco para trocar este.` | Na janela Trocar, quando só tem um motor instalado. | Instale outro motor pelo disco dele. |
| `o Midsoft IQL Server já está em execução` | No iqlengine start, quando ele já estava rodando. Se não tiver o que parar, ele diz que já está parado. | Olhe antes o que iqlengine status responde. |
| `a rede não tem um Mainframe em execução para hospedar o Midsoft IQL Server` | No iqlengine, quando a rede está sem Mainframe. | Monte um Mainframe na rede e ligue ele. |
| `iqlengine precisa do disco de instalação em uma unidade conectada` | Você pediu para instalar, e o disco não está em nenhuma unidade ligada. A primeira palavra é o programa que você pediu. | Coloque o disco numa unidade ligada ao Mainframe. |

Algumas recusas não têm mensagem. Se o servidor não aceitar um clique num botão da aba Serviços, não acontece nada, e a aba continua mostrando o estado de verdade. Então olhe o estado antes de clicar de novo.

Table: As mensagens do NextgreIQL, do Prophet YourIQL e do Prophet Database

| Mensagem | Quando ela aparece | O que fazer |
| --- | --- | --- |
| `EXPLAIN precisa de uma instrução para explicar` | Não tem nada depois de EXPLAIN. | Escreva o CRAFT ou o SELECT depois dele. |
| `O EXPLAIN mostra os planos de CRAFT, SELECT e de uma QUERY com FROM` | O EXPLAIN está na frente de outra instrução. | Use EXPLAIN só com uma dessas três. |
| `as dicas mudam o plano de um CRAFT` | Tem uma dica depois de outra instrução. | Tire a dica, ou troque a instrução por um CRAFT. |
| `MAX PARALLEL pede um número inteiro acima de zero` | Depois de MAX PARALLEL tem uma palavra, ou 0. | Escreva um número inteiro, de 1 em diante. |
| `nenhum servidor da rede se chama <nome>` | Um PREFER SOURCE ou AVOID SOURCE fala de um servidor que não está na rede. | Escreva o nome do servidor como a rede mostra. |
| `nenhum item se chama <nome>` | O motor não conhece esse item. | Confira como o nome se escreve, como em iron_ingot. |
| `<nome> é o nome de várias coisas: <ids>; escreva o id da que você quer` | Um KEEP ou um WATCH usa o nome de um item que existe em dois mods. | Escreva de novo com o id completo. |
| `a rede não conseguiu começar o craft de <item>` | O craft foi planejado, mas não dá para começar. | Confira o armazenamento e as máquinas da rede. |
| `nada na rede sabe fazer <item>` | Nenhuma receita faz esse item. | Escolha um item que alguma receita faça. |
| `todo plano para <item> foi posto de lado` | As regras do planejador não aceitaram nenhum dos planos. | Olhe a aba Regras do Nextgre Planner Studio ([](jsc:nextgre_planner_studio)). |
| `o motor da rede não guarda views nem procedimentos` | Num CREATE, DROP ou EXEC de uma view ou de um procedimento, no NextgreIQL ou num Prophet YourIQL anterior ao 5.0. | Para ter views e procedimentos, use o Midsoft IQL Server, o YourIQL 5.0 ou mais novo, ou o Prophet Database. |
| `os jobs ficam com o Motor de Automação; instale-o primeiro no Mainframe` | Num CREATE JOB, quando o Motor de Automação não está instalado. | Instale o Motor de Automação no Mainframe ([](jsc:automation_engine)). |
| `sintaxe: <a mensagem da linguagem>` | O motor não conseguiu ler a instrução. A mensagem mostra a palavra em que ele parou. | Corrija essa palavra ([](jsc:iql_errors)). |
| `sintaxe: verbo desconhecido: KEEP` | Num KEEP, WATCH, FORGET ou EXPLAIN com um motor que não tem essa palavra, ou digitado depois de iql num prompt. | Use o motor que tem a palavra, e digite no programa próprio dele. |
| `sintaxe: KEEP item >= n, ou KEEP item BETWEEN a AND b` | Um KEEP está mal escrito. | Veja ([](jsc:prophet_database)). |
| `sintaxe: WATCH item < n DO instrução (a comparação uma de <, <=, >, >=)` | Um WATCH está mal escrito. | Veja ([](jsc:prophet_watch)). |
| `sintaxe: FORGET item, ou FORGET WATCH n` | Um FORGET está mal escrito. | Veja ([](jsc:prophet_watch)). |
| `<nome> não é mantido, ou nenhum watch tem o número <n>` | O FORGET fala de um item ou de um watch que não existe. | Confira os nomes e os números com SHOW STATES. |
| `ORA-00439: recurso não ativado: <recurso>` | O Prophet Database deste Mainframe é mais antigo que o recurso. | Veja em qual versão ele chegou ([](jsc:prophet_features)). |

> [!SEE] jsc:engine_services, jsc:nextgre_hints, jsc:prophet_youriql
