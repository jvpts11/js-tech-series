---
section: artificial_intelligence
order: 50
icon: jsc:ai_rack
---
# SAMPLE, TRAIN, INFER e LOAD

As instruções da IA rodam em qualquer prompt de IQL, num script ou num job, e a partir do Sigma.

Table: As instruções da IA

| Instrução | O que faz |
| --- | --- |
| SAMPLE n item [FROM servidor] INTO 'caminho' | Pega n de um item da rede, ou de um servidor, para um dataset. |
| SAMPLE STOCK OF item INTO 'caminho' | Lê o estoque do item, dia a dia, pelo registro do Mainframe. |
| SAMPLE PLANS OF banco INTO 'caminho' | Lê os planos que um banco de dados cronometrou. |
| TRAIN [MODEL] 'modelo' ON 'dataset' [AT máquina] [CHECKPOINT EVERY 10m] | Ensina um dataset a um modelo, na máquina nomeada ou na mais rápida. |
| INFER n item [INTO servidor] [USING [MODEL] 'modelo'] | Gera itens com um modelo carregado. |
| LOAD [MODEL] 'modelo' ON máquina | Põe um modelo na memória de uma máquina. |
| UNLOAD [MODEL] 'modelo' FROM máquina | Tira-o de novo. |

Você pode terminar cada uma com PRIORITY LOW, MEDIUM ou HIGH. TRAIN, INFER e LOAD são Operations no registro do Mainframe, mas não ocupam lugar nas filas dele. A partir do Sigma, Operations.Sample, Train, Infer, Load e Unload.

## Se algo der errado

> [!PROBLEM] O INFER diz que nenhum modelo faz o item.
> Carregue um modelo que aprendeu o item numa máquina da rede, ou nomeie um com USING.
