---
section: engine_programs
order: 411
---
# YourIQL Workbench

O YourIQL Workbench é a ferramenta do próprio YourIQL: nele você escreve instruções, lê e altera linhas com o mouse e desenha seus bancos de dados como modelos, tabela por tabela.

> [!DEFINE] YourIQL Workbench
> O programa para trabalhar com os bancos de dados de uma rede que roda o Prophet YourIQL.

> [!DEFINE] Schema
> É como o YourIQL chama um banco de dados.

> [!DEFINE] Modelo
> O desenho de um schema: cada tabela é uma caixa com as colunas dela, e há uma linha para cada tabela que pega valores de outra.

## Do que ele precisa

1. De um computador na rede, da era Transition em diante, com um sistema com janelas ([](jsc:the_systems)).
2. Do Prophet YourIQL 5.0 ou mais novo rodando no Mainframe da rede ([](jsc:prophet_youriql)). Um Mainframe Legacy roda o 3.23, que só tem o prompt.
3. Do próprio programa. Você consegue ele como qualquer outro ([](jsc:programs)).

Deu certo quando a página inicial mostra a sua rede em Conexões. Se o Mainframe não tiver um YourIQL em uso, é lá que ele avisa.

## Consultas

1. Na página inicial, clique na sua rede. Abre uma consulta, com os schemas na árvore à esquerda.
2. Digite uma instrução e aperte [[F5]], ou o botão do raio.
3. Leia as linhas na Grade de Resultados. Embaixo, Saída das Ações guarda o que cada instrução fez e quanto demorou.

Para mudar um valor, aperte Editar, clique numa célula, digite e aperte [[Enter]]. Ele escreve o UPDATE por você. Só dá para editar as linhas de uma tabela só, com a chave dela entre as colunas lidas, porque sem a chave o motor não sabe de qual linha você está falando.

A Ajuda de contexto, à direita, explica a instrução em que o cursor está, e Trechos guarda as instruções mais usadas.

## Modelos

1. Na página inicial, aperte Novo modelo para começar um vazio. Para desenhar o que você já tem, aperte Desenhar um banco como modelo... e escolha o schema.
2. Escolha a ferramenta de tabela e clique no desenho para pôr uma tabela ali. Clique nela para criar e mudar as colunas no painel de baixo.
3. Escolha a ferramenta de relação, clique numa coluna e depois na chave da tabela de onde ela pega os valores. Uma linha une as duas.
4. Aperte Enviar ao servidor. Abre um script na aba da rede, e até aqui nada mudou.
5. Leia o script e rode ele como qualquer consulta, com [[F5]].

A {{table}} mostra as ferramentas de um modelo.

Table: As ferramentas de um modelo

| Ferramenta | O que ela faz |
| --- | --- |
| Escolher e mover | Escolhe uma tabela e arrasta. |
| Pôr uma tabela nova | Põe uma onde você clicar. |
| Mostrar só as chaves | Esconde as outras colunas, para um modelo grande. |
| Tirar uma tabela | Tira do desenho. |
| Relação | Liga uma coluna à chave de onde ela pega os valores. |
| Fazer de uma coluna a chave | Marca a coluna que diferencia uma linha da outra. |

O script traz o que falta no servidor: uma tabela nova, uma coluna nova, uma referência nova. Ele nunca apaga uma tabela nem muda uma coluna que já existe, então o que as suas tabelas guardam está seguro. Ler do servidor faz o contrário, e desenha o que o servidor tem.

O triângulo na ponta de uma linha fica na tabela que tem muitas linhas, e o tracinho na que tem uma só: uma pessoa, muitos pedidos. O modelo é salvo num arquivo .mwb, que é texto puro, então dá para mandar para outro jogador ou guardar num repositório do Knot ([](jsc:knot)).

## Cuidando do servidor

A árvore tem uma parte GERENCIAMENTO. Estado do Servidor mostra o quanto cada schema guarda e o que rodou por último. Usuários e Privilégios mostra quem está com uma sessão aberta e o que as redes federadas com a sua podem fazer. O Painel desenha o quanto a rede está ocupada.

Exportar Dados escreve as tabelas de um schema e as linhas delas como um script. Importar Dados roda um script desses neste servidor, e é assim que você leva um schema para outra rede. Os itens de uma tabela de itens ficam onde estão: o script cria a tabela sem eles ([](jsc:databases_items)).

## Se algo der errado

> [!PROBLEM] Ele diz que esta rede não roda nenhum YourIQL.
> O Mainframe roda outro motor, ou nenhum. Instale o YourIQL nele e coloque em uso ([](jsc:engine_services)).

> [!PROBLEM] Editar está apagado.
> As linhas vêm de mais de uma tabela, ou a chave não está entre elas. Leia com QUERY * FROM e uma tabela só.

> [!PROBLEM] Enviar ao servidor diz que ele já tem tudo o que está desenhado.
> Não há nada para acrescentar. Se você tirou alguma coisa do desenho, apague você mesmo com DROP ou ALTER TABLE.

> [!PROBLEM] A referência nova foi recusada.
> Alguma linha já tem um valor que a outra tabela não tem. Leia essas linhas, conserte e envie de novo ([](jsc:databases_tables)).

> [!SEE] jsc:prophet_youriql, jsc:databases_tables, jsc:where_to_type_iql
