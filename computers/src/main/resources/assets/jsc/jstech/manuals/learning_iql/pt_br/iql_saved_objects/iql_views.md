---
section: iql_saved_objects
order: 378
---
# Views

> [!DEFINE] view
> Uma instrução salva com um nome. Toda vez que você digita o nome, a rede roda a instrução de novo.

Sabe aquela pergunta que você vive fazendo para a rede, como o que está quase acabando? Você pode salvar ela com um nome, e isso é uma view. Você escreve a instrução uma vez, com CREATE VIEW, e depois só digita o nome. A rede roda tudo de novo a cada vez, então a resposta é sempre a de agora.

A instrução fica guardada do jeito que você digitou. Pode ser qualquer uma, mas quase sempre é um QUERY.

```iql views.iql
CREATE VIEW low_iron AS QUERY items WHERE item = iron_ingot AND qty < 100
```

1. Digite CREATE VIEW, um nome, AS e a instrução, tudo na mesma linha. No prompt, coloque iql na frente, como em qualquer instrução ([](jsc:where_to_type_iql)).
2. Aperte [[Enter]] para salvar. A resposta é "view low_iron criado".
3. Para rodar, digite QUERY e o nome, como QUERY low_iron.

As views ficam no Mainframe, então qualquer computador da rede pode usar. O nome é uma palavra só, com até 64 caracteres, e tanto faz maiúscula ou minúscula. Se já existir uma view com aquele nome, a nova entra no lugar dela. Já uma view, um procedimento e um job podem ter o mesmo nome sem problema. Só não dê a uma view o nome de uma tabela, como items: a partir daí, QUERY items passaria a rodar a sua view.

O que você escreve depois do nome mexe nas linhas que a view devolve. QUERY low_iron WHERE qty < 20 ORDER BY qty LIMIT 5 roda a view, fica só com as linhas com menos de 20 barras, coloca em ordem e mostra as cinco primeiras. Você usa as colunas que a própria view mostra. E se a view já tiver um LIMIT dela, ele vem primeiro: o seu WHERE só olha as linhas que sobraram. Uma view também vai depois do FROM, como uma tabela: QUERY item, qty FROM low_iron WHERE qty < 20, ou junto com uma tabela sua num JOIN ([](jsc:databases_tables)). Só não dá com uma view que não lê nada, como a de um CRAFT.

Para guardar a view dentro de um banco de dados, coloque o nome dele na frente, como em CREATE VIEW scores.best AS QUERY MAX(points) FROM plays. Aí a instrução acha as tabelas desse banco só pelo nome delas. Você lê a view como scores.best de qualquer lugar, ou só como best quando está usando aquele banco, e ela some junto quando o banco é apagado.

Para ter views, você precisa de um motor que guarde elas: o Midsoft IQL Server, o Prophet Database, ou o Prophet YourIQL da versão 5.0 em diante. O NextgreIQL não aceita ([](jsc:iql_engines_overview)).

O QUERY views lista as views que existem, com a instrução de cada uma. O estúdio também mostra, na pasta Views do Pesquisador de Objetos ([](jsc:studio_explorer)). Para apagar uma, digite DROP VIEW e o nome, como DROP VIEW low_iron.

Table: As respostas para views

| Resposta | O que significa |
| --- | --- |
| `view <nome> criado` | A view foi salva. |
| `view <nome> removido` | A view foi apagada. |
| `nenhum view chamado <nome>` | Nenhuma view tem esse nome. |

## Se algo der errado

> [!PROBLEM] A resposta começa com "CREATE cria um DATABASE, uma TABLE, uma VIEW".
> A palavra depois de CREATE não é nenhuma das que a mensagem lista. Para uma view, escreva VIEW.

> [!PROBLEM] CREATE VIEW precisa de um nome e de um corpo AS
> Escreva um nome depois de VIEW, e então AS e a instrução. Vale o mesmo para PROCEDURE e JOB.

> [!PROBLEM] esperava AS depois do nome de VIEW
> Faltou a palavra AS depois do nome. O nome é uma palavra só: se tiver um espaço, ele termina ali.

> [!PROBLEM] CREATE VIEW precisa de um corpo depois de AS
> Faltou a instrução depois de AS.

> [!PROBLEM] um nome tem no máximo 64 caracteres
> Escolha um nome mais curto.

> [!PROBLEM] DROP VIEW precisa de um nome
> Faltou o nome depois de DROP VIEW.

> [!PROBLEM] o motor da rede não guarda views nem procedimentos
> Use um motor que guarde views, como o Midsoft IQL Server ([](jsc:midsoft_iql_server)).

> [!PROBLEM] A view foi criada, e dá erro quando roda.
> A instrução não é conferida na hora de salvar, só na hora de rodar. Digite ela sozinha para ver o que está errado, e crie a view de novo.

> [!SEE] jsc:iql_procedures, jsc:iql_jobs, jsc:midsoft_iql_server
