---
section: isms_studio
order: 403
---
# O Pesquisador de Objetos

O Pesquisador de Objetos é a árvore que fica do lado do estúdio. No topo está a rede, e embaixo dela, as pastas. Abrindo uma pasta, você vê o que a rede tem. Ele serve para achar as colunas de uma tabela sem digitar nada, e para rodar por um menu as instruções que você mais usa.

Clique na setinha ao lado de um item para abrir, ou clique duas vezes nele. Um clique duplo em uma tabela, uma coluna, uma view ou um procedimento escreve o nome dele na sua consulta. E o botão direito abre o menu daquele tipo de item. Na aparência da Legacy, a árvore se chama Navegador de Objetos.

A {{table}} mostra as pastas.

Table: As pastas da rede

| Pasta | O que tem nela |
| --- | --- |
| Bancos de Dados | Bancos de Dados do Sistema, com o master dentro, e depois cada banco que você criou ([](jsc:databases_master)). |
| Tabelas | As tabelas de um banco. No master, Tabelas do Sistema tem as tabelas da própria rede. As colunas ficam embaixo de cada tabela. |
| Views | As views que você salvou com CREATE VIEW ([](jsc:iql_views)). |
| Procedimentos Armazenados | Os procedimentos que você salvou com CREATE PROCEDURE, dentro de Programação ([](jsc:iql_procedures)). |
| Armazenamento | Um item para cada servidor de armazenamento da rede. |
| Gerenciamento | O Índice, os Travas e o Registro de Operações. Na aparência da Legacy, esta pasta se chama Manutenção. |
| Agente de Automação | A pasta Trabalhos. |
| Trabalhos | Os jobs que você criou com CREATE JOB ([](jsc:iql_jobs)). Um job pausado aparece com (pausado) ao lado do nome. |

A árvore é lida de novo toda vez que você roda alguma coisa. Para ler na hora, escolha Atualizar no menu de qualquer pasta. Ao lado do Índice fica uma palavra que diz como ele está. A {{table}} mostra o que cada uma quer dizer, e a instrução que resolve.

Table: As palavras do Índice

| Palavra | O que significa | Como resolver |
| --- | --- | --- |
| saudável | Está tudo certo. | nada |
| desatualizado | A rede mudou depressa, e o índice ainda não leu de novo algumas entradas. | `REINDEX;` |
| fragmentado | Muita coisa foi tirada de uma vez, e sobraram entradas que apontam para um lugar que não existe mais. | `VACUUM;` |

Em Travas, cada entrada mostra o item e a quantidade, como o nome dele, um x e um número.

> [!DEFINE] Índice
> O registro que a rede tem do que está guardado em cada lugar. ANALYZE, REINDEX e VACUUM mantêm ele em dia.

> [!DEFINE] Trava
> Uma reserva de itens, para nenhuma outra Operação pegar.

A {{table}} mostra o menu de cada tipo de item da árvore.

Table: O menu de cada item da árvore

| Item | Opções do menu | Instrução que ele roda |
| --- | --- | --- |
| Rede (o topo) | Nova Consulta, Atualizar, Iniciar, Parar e Reiniciar o motor, Propriedades | nenhuma |
| Bancos de Dados | Novo Banco de Dados ([](jsc:studio_databases)), Atualizar | nenhuma |
| Um banco de dados | Nova Consulta nesse banco, Atualizar, Propriedades | nenhuma |
| Tabela | Design, numa tabela sua; Consultar as 100 Primeiras Linhas, Contar Linhas, Gerar Script da Tabela como, Propriedades, Atualizar | `QUERY <table> LIMIT 100;` |
| Exibição | Consultar View, Gerar Script da View como, Propriedades | `QUERY <view>;` |
| Procedimento Armazenado | Executar Procedimento Armazenado, Modificar, Gerar Script do Procedimento como, Propriedades | `EXEC <name>;` |
| Servidor | Consultar o Que Ele Guarda, Propriedades | `QUERY items WHERE server = "<name>";` |
| Índice | Analisar | `ANALYZE;` |
| Índice | Recriar | `REINDEX;` |
| Índice | Compactar | `VACUUM;` |
| Bloqueio | Liberar | nenhuma |
| Registro de Operações | Monitor de Atividade, Consultar o Registro | `QUERY operations LIMIT 100;` |
| Trabalho | Iniciar Job, Pausar Job, Excluir | nenhuma |
| Agente de Automação | Novo Trabalho | nenhuma |

Gerar Script da Tabela como e Gerar Script da View como abrem outro menu, e cada opção dele escreve uma instrução em uma aba nova, ou copia para a área de transferência. O Modificar abre o CREATE PROCEDURE que criou o procedimento: mude o que quiser e rode, que o novo entra no lugar do antigo. Excluir um job pergunta antes: "Excluir o trabalho <nome>?" E Novo Trabalho abre um modelo para você preencher ([](jsc:studio_templates)).

Os Detalhes do Pesquisador de Objetos ([[F7]]) listam o que está dentro do item escolhido, com um campo Pesquisar em cima. As colunas mudam conforme a pasta: a de tabelas mostra Nome, Linhas, Colunas, O que guarda e Última alteração, os jobs mostram Estado e Gatilho, e os bloqueios, a Quantidade. Já as Propriedades ([[F4]]) mostram os dados do item escolhido. Um job que não está pausado aparece ali como em execução.

## Se algo der errado

> [!PROBLEM] Os detalhes dizem "Nada está escolhido no pesquisador."
> Clique em um item da árvore e abra os detalhes de novo com [[F7]].

> [!PROBLEM] Quase nada no menu pode ser escolhido.
> O estúdio não está conectado. Para isso, o Mainframe da rede precisa estar ligado e ter o Midsoft IQL Server como motor ([](jsc:studio_overview)).

> [!PROBLEM] O Índice diz indisponível.
> A rede não tem nenhum Mainframe ligado. Ligue ele e escolha Atualizar.

> [!PROBLEM] Consultar o Que Ele Guarda deixa de fora alguns itens do servidor.
> Na grade do estúdio, um item guardado em vários servidores mostra, na coluna server, em quantos ele está, então essa consulta passa direto por ele. Digite a mesma consulta em um prompt, depois de iql: lá aparece tudo o que o servidor tem.

> [!SEE] jsc:maintenance_analyze_vacuum_reindex, jsc:iql_jobs
