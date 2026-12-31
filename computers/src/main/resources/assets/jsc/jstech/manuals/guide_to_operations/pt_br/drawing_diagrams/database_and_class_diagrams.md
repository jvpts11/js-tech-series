---
section: drawing_diagrams
order: 704
---
# Diagramas de bancos de dados e de programas

Dois tipos de diagrama do Visual Paradox ([](jsc:visual_paradox)) são para quem escreve: um desenha as tabelas de um banco de dados, o outro as classes de um programa em Sigma#. Os dois leem o que você tem e só escrevem de volta o que você mudou.

> [!DEFINE] Ligação
> Uma linha entre duas tabelas que diz quais registros de uma vão com quais da outra ([](jsc:databases_tables)).

> [!DEFINE] Classe
> A descrição de um tipo de objeto num programa: o que ele guarda e o que sabe fazer.

## Um banco de dados

```drawing jsc:desktop 97 O banco de dados de uma loja. Uma tabela é nova, outra tem uma coluna que falta no servidor, e goods guarda itens de verdade.
{"system":"jsc:frames_11","windows":[{"program":"jsc:visual_paradox","x":4,"y":3,"w":504,"h":311,"example":"shop,pick.4,column.2"}]}
```

1. Na primeira página, aperte Banco de dados, depois Ler servidor para desenhar um que você tem. Para começar outro, aperte Tabela.
2. Escolha uma tabela para dar nome a ela e pôr as colunas. Clique numa coluna para mudá-la no painel.
3. Aperte Ligar, depois a tabela com muitos registros, depois a de onde vêm os valores. Uma linha que você só quer ver vai entre duas quaisquer.
4. Aperte Enviar ao servidor. A janela mostra o que muda e o IQL que faz isso.
5. Aperte Enviar.

Uma marca verde numa tabela diz que o servidor ainda não a tem, e uma laranja que falta uma coluna lá. Enviar cria o que falta. Ele nunca apaga uma tabela nem muda uma coluna que já está lá, então nenhum registro se perde. Uma ligação que você desenha entre duas colunas que o servidor já tem também é enviada. Se algum registro tiver um valor que não existe na outra tabela, o servidor recusa e diz qual é. Copiar o banco antes guarda uma cópia com o mesmo nome e _before no fim.

Tabela de itens desenha uma tabela que guarda os itens de verdade da rede ([](jsc:databases_items)). Visão desenha uma pergunta cuja resposta se lê como tabela.

Funciona com qualquer um dos motores de IQL, numa rede que tenha um rodando ([](jsc:engine_services)).

## Um programa

```drawing jsc:desktop 97 As classes de um programa que cuida de uma estufa, e o código da que está escolhida.
{"system":"jsc:frames_11","windows":[{"program":"jsc:visual_paradox","x":4,"y":3,"w":504,"h":311,"example":"greenhouse,files,pick.2"}]}
```

1. Na primeira página, aperte Classes, depois Ler projeto, e escolha a pasta do projeto.
2. Escolha uma classe. Código mostra a fonte dela, e Membros os campos e métodos em linhas que você pode mudar.
3. Aperte Classe, Interface ou Enum para desenhar uma nova.
4. Aperte Ligar para dizer que uma estende outra, ou que tem uma ou muitas dela.
5. Aperte Escrever projeto.

A {{table}} mostra o que os sinais querem dizer.

Table: Os sinais de um diagrama de classes

| Sinal | O que quer dizer |
| --- | --- |
| Um mais verde | Qualquer um pode usar esse membro. |
| Uma cerquilha laranja | Só a classe e as que a estendem podem. |
| Um menos vermelho | Só a própria classe pode. |
| Uma linha que termina em triângulo | Ela estende a que está no triângulo. Uma tracejada faz o que uma interface diz. |
| Uma linha que começa em losango | A classe no losango tem a outra. 0..* quer dizer quantas forem. |

O que você escreveu dentro de um método fica como está. No código, essas linhas têm o fundo verde. Um método que você põe pelo diagrama é escrito vazio, para você preencher no Virtual Studio ([](jsc:virtual_studio)).

## Se algo der errado

> [!PROBLEM] O Ler servidor diz que não achou nenhum servidor.
> O Mainframe da rede não tem um motor de IQL rodando, ou nenhum banco de dados tem tabela ainda ([](jsc:engine_services)).

> [!PROBLEM] Uma tabela está marcada em vermelho.
> Ela tem uma coluna de um tipo diferente do que está no servidor. O programa não muda isso para você. Mude com ALTER TABLE, ou desenhe como está lá.

> [!PROBLEM] A pasta não tem nenhum código em Sigma#.
> Escolha a pasta que tem os arquivos .sgs, não a de cima.

> [!SEE] jsc:visual_paradox, jsc:databases_tables, jsc:virtual_studio
