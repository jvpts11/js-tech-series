---
section: iql_recipe_list
order: 413
icon: jsc:standard_redstone_interface
---
# Uma porta de redstone

Com esta receita, você abre e fecha uma porta pelo prompt de um computador. Ela usa uma Interface de Redstone, um bloquinho com que o computador lê um sinal de redstone ou manda um. Você coloca ela no lugar, liga no computador com um cabo periférico, e ela lê ou emite um sinal na face para onde está virada ([](jsc:redstone_interfaces)).

> [!DEFINE] Sinal de redstone
> A energia da redstone, que liga e desliga coisas, com uma força de 0 a 15. A força 15 é a mais forte.

Uma linha de SET REDSTONE faz a interface emitir um sinal. A porta que estiver na frente dela recebe o sinal e abre, como abriria com uma alavanca do lado. A força 15 é a maior, e 0 desliga o sinal.

Table: Do que a receita precisa

| O que | Precisa ter |
| --- | --- |
| Interface | Uma Interface de Redstone de qualquer era, feita numa Bancada de Eletrônica |
| Ligação | Um cabo periférico da parte de trás da interface até o computador |
| Rede | O computador numa rede em que o Mainframe rode um motor, que é quem lê a linha |
| Programa | Nenhum: você digita a linha no prompt ([](jsc:where_to_type_iql)) |

1. Olhe para a porta e coloque a Interface de Redstone, como você faria com um observador: a lente fica virada para a porta, e a parte de trás, para você.
2. Ligue a parte de trás dela ao computador com um cabo periférico ([](jsc:peripheral_cables)).
3. Clique na interface para abrir a janela dela, e dê um nome fácil de digitar, como Gate ([](jsc:redstone_interfaces)).
4. Digite iql SET REDSTONE 'Gate' OUT 15 no prompt, para mandar o sinal mais forte. A porta abre.
5. Digite iql SET REDSTONE 'Gate' OUT 0 no prompt, para desligar o sinal. A porta fecha.

A {{table}} mostra as linhas do SET REDSTONE.

Table: Linhas do SET REDSTONE

| Linha | O que faz |
| --- | --- |
| `SET REDSTONE 'Gate' IN` | Lê o sinal que chega na lente. |
| `SET REDSTONE 'Gate' OUT 15` | Emite o sinal mais forte, 15. |
| `SET REDSTONE 'Gate' OUT 0` | Não emite sinal nenhum. |

A resposta diz o nome da interface e o que ela fez, como "Interface de Redstone Gate emite 15". Se o nome tiver um espaço, coloque entre aspas simples. Para testar, a melhor é uma porta de ferro, que ninguém consegue abrir com a mão.

Para abrir a porta em um horário, transforme a linha em um job. Como o job roda no Mainframe, a interface precisa estar ligada no próprio Mainframe: CREATE JOB open_gate AS SET REDSTONE 'Gate' OUT 15 WHEN clock = '06:00' ([](jsc:iql_jobs)). E se você quer que o computador decida o que fazer a partir de um sinal que ele leu, escreva um programa ([](jsc:redstone_programs)).

## Se algo der errado

> [!PROBLEM] A resposta é "nenhuma Interface de Redstone chamada Gate está ligada a esta máquina".
> O nome está escrito de outro jeito, ou a interface não está ligada neste computador. Confira o nome na janela dela, e o cabo.

> [!PROBLEM] A resposta é "SET REDSTONE precisa de IN, ou de OUT e uma força de 0 a 15".
> Faltou a força depois de OUT. Coloque um número de 0 a 15.

> [!PROBLEM] A resposta é "não é uma força de redstone, que vai de 0 a 15: 16".
> Use uma força de 0 a 15.

> [!PROBLEM] A resposta é "SET REDSTONE precisa do nome da interface, entre aspas quando tem espaços".
> Escreva o nome logo depois de SET REDSTONE, entre aspas simples se ele tiver um espaço.

> [!PROBLEM] A resposta diz que ela emite, e a porta não se mexe.
> A lente está virada para outro lado, e só a face para onde ela olha dá o sinal. Quebre a interface, olhe para a porta e coloque ela de novo.

> [!PROBLEM] A interface não lê nem emite nada.
> Não tem nenhum computador na outra ponta do cabo dela. Ligue a interface em um computador.

> [!SEE] jsc:redstone_interfaces, jsc:peripheral_cables, jsc:set_redstone, jsc:where_to_type_iql
